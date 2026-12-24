package com.cookie.runecore.content;

import com.hypixel.hytale.codec.ExtraInfo;
import com.hypixel.hytale.codec.util.RawJsonReader;
import com.cookie.runecore.systems.RuneCoreApplyEffectInteraction;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpellAssetContractTest {

    private static String read(String relative) throws Exception {
        return Files.readString(Path.of("src/main/resources", relative));
    }

    @Test
    void toxicBoltAndCorruptionOrbUseControllerSafeNativeEffectInteraction() throws Exception {
        String toxic = read("Server/ProjectileConfigs/RuneCore/RuneCore_Toxic_Bolt.json");
        assertTrue(toxic.contains("\"RuneCore_ApplyEffect\""));
        assertTrue(toxic.contains("\"Poison_T1\""));
        assertFalse(toxic.contains("\"Type\": \"ApplyEffect\""));

        String corruption = read("Server/ProjectileConfigs/RuneCore/RuneCore_Corruption_Orb.json");
        assertTrue(corruption.contains("\"RuneCore_ApplyEffect\""));
        assertTrue(corruption.contains("\"RuneCore_Corruption\""));
        assertFalse(corruption.contains("\"Type\": \"ApplyEffect\""));
    }

    @Test
    void fireballUsesOwnerSafeBurnWithoutHurtAnimation() throws Exception {
        String fireball = read("Server/ProjectileConfigs/RuneCore/RuneCore_Fireball.json");
        assertTrue(fireball.contains("\"Type\": \"RuneCore_ApplyEffect\""));
        assertTrue(fireball.contains("\"EffectId\": \"RuneCore_FlameBurn\""));
        assertFalse(fireball.contains("Flame_Staff_Burn"));
        assertFalse(fireball.contains("DamageEntityParent_Hit_Interrupt"));

        String burn = read("Server/Entity/Effects/RuneCore_FlameBurn.json");
        assertTrue(burn.contains("\"ModelVFXId\": \"Burn\""));
        assertTrue(burn.contains("\"Fire\": 1"));
        assertFalse(burn.contains("EntityAnimationId"), "burn must not force the Hurt animation");
        assertFalse(burn.contains("Hurt"));

        String interaction = Files.readString(Path.of(
                "src/main/java/com/cookie/runecore/systems/RuneCoreApplyEffectInteraction.java"));
        assertTrue(interaction.contains("context.getOwningEntity()"));
        assertTrue(interaction.contains("ownerRef.equals(targetRef)"),
                "projectile effects must never be applied back to the owner");
    }

    @Test
    void customEffectInteractionDecodesEffectAndDuration() throws Exception {
        String json = "{\"EffectId\":\"RuneCore_Corruption\",\"Duration\":8.0}";
        RuneCoreApplyEffectInteraction interaction = RuneCoreApplyEffectInteraction.CODEC.decodeJson(
                new RawJsonReader(json.toCharArray()), new ExtraInfo());
        assertEquals("RuneCore_Corruption", interaction.getEffectId());
        assertEquals(8.0f, interaction.getDuration(), 0.0001f);
    }

    @Test
    void removedSimplifiedOverridesDoNotShadowVanillaPoisonAndBurn() {
        assertFalse(Files.exists(Path.of("src/main/resources/Server/Entity/Effects/Poison.json")));
        assertFalse(Files.exists(Path.of("src/main/resources/Server/Entity/Effects/Burn.json")));
    }

    @Test
    void rootedEffectDoesNotOverrideOrFollowTheEnemyModel() throws Exception {
        String rooted = read("Server/Entity/Effects/RuneCore_Rooted.json");
        assertFalse(rooted.contains("ModelOverride"), "rooted must not replace the enemy model");
        assertTrue(rooted.contains("\"HorizontalSpeedMultiplier\": 0.0"));
        assertTrue(rooted.contains("\"DisableAll\": true"));
        String lock = Files.readString(Path.of("src/main/java/com/cookie/runecore/api/MobilityLock.java"));
        assertTrue(lock.contains("Frozen.getComponentType()"));
        assertTrue(lock.contains("transform.setPosition(new Vector3d(state.anchor))"));
        String fantasy = Files.readString(Path.of("src/main/java/com/cookie/runecore/content/FantasySpellEffects.java"));
        assertFalse(fantasy.contains("applyVisualEffect(enemy, \"Root\""));
    }

    @Test
    void electrifiedCarriesDotVisualsAndDisappearModelVfxIsAvoided() throws Exception {
        String electrified = read("Server/Entity/Effects/Electrified.json");
        assertTrue(electrified.contains("\"Debuff\": true"));
        assertTrue(electrified.contains("Hazard_Electric_Stun"));
        for (String effect : new String[]{"Invisibility.json", "Ratatuia.json", "Haste.json", "Levitation.json"}) {
            String json = read("Server/Entity/Effects/" + effect);
            assertFalse(json.contains("\"Erosion_Test\""), effect + " uses a Disappear-by-default model VFX");
            assertFalse(json.contains("\"Creative_Tool\""), effect + " uses a Disappear model VFX");
        }
    }

    @Test
    void worldParticleHelpersAlwaysRequestFiniteEmitters() throws Exception {
        String visuals = Files.readString(Path.of("src/main/java/com/cookie/runecore/api/SpellVisuals.java"));
        assertTrue(visuals.contains("spawnParticleEffect(particleId, position.x()"));
        assertTrue(visuals.contains("finiteParticleDuration"));
        assertTrue(visuals.contains("safeGroundDestination"));
        String helper = Files.readString(Path.of("src/main/java/com/cookie/runecore/api/EffectHelper.java"));
        assertTrue(helper.contains("SpellVisuals.spawnParticleNow(store, particleId, finalPos, 1.0f)"));
        assertFalse(helper.contains("ParticleUtil.spawnParticleEffect("));
    }

    @Test
    void sporeBlightHasDedicatedEffectAsset() throws Exception {
        String effect = read("Server/Entity/Effects/RuneCore_SporeBlight.json");
        assertTrue(effect.contains("Dungeon_Goblin_Spores_Orange"));
        assertTrue(effect.contains("Effect_Poison"));
        assertTrue(effect.contains("\"Debuff\": true"));
    }
}
