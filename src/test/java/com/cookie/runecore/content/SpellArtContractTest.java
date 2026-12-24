package com.cookie.runecore.content;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Static contracts for the approved per-spell presentation and custom projectile assets. */
class SpellArtContractTest {

    private static String read(String relative) throws Exception {
        return Files.readString(Path.of("src/main/resources", relative));
    }

    private static String readSource(String relative) throws Exception {
        return Files.readString(Path.of("src/main/java/com/cookie/runecore", relative));
    }

    @Test
    void customProjectileModelsExistAndAreWiredToConfigs() throws Exception {
        List<String> projectiles = List.of(
                "Fireball", "Toxic_Bolt", "Frost_Bolt", "Ice_Lance", "Wind_Blade", "Corruption_Orb");
        for (String shortName : projectiles) {
            String config = read("Server/ProjectileConfigs/RuneCore/RuneCore_" + shortName + ".json");
            String modelId = "RuneCore_" + shortName;
            assertTrue(config.contains("\"Model\": \"" + modelId + "\""), modelId + " model not wired");
            assertTrue(config.contains("\"LaunchWorldSoundEventId\""), modelId + " missing launch sound");

            String model = read("Server/Models/Projectiles/RuneCore/" + modelId + ".json");
            assertTrue(model.contains("\"Model\": \"VFX/Projectiles/" + modelId + ".blockymodel\""));
            assertTrue(model.contains("\"Texture\": \"VFX/Projectiles/" + modelId + ".png\""));
            assertTrue(model.contains("\"SystemId\""));
            assertTrue(Files.exists(Path.of("src/main/resources/Common/VFX/Projectiles/" + modelId + ".blockymodel")));
            BufferedImage texture = ImageIO.read(
                    Path.of("src/main/resources/Common/VFX/Projectiles/" + modelId + ".png").toFile());
            assertNotNull(texture, modelId + " texture unreadable");
            assertTrue(texture.getWidth() >= 64 && texture.getHeight() >= 64);
        }
    }

    @Test
    void runeVariantIdsMapToTheirBaseSpellArt() {
        assertEquals("entangling_roots", SpellArt.baseSpellId("rune_entangling_roots"));
        assertEquals("lightning_shock", SpellArt.baseSpellId("rune_lightning_shock"));
        assertEquals("lightning_shock", SpellArt.baseSpellId("rune_storm"));
        assertEquals("chain_lightning", SpellArt.baseSpellId("rune_chain_lightning"));
        assertEquals("healing_totem", SpellArt.baseSpellId("rune_healing_totem"));
        assertEquals("slowness_totem", SpellArt.baseSpellId("rune_slowness_totem"));
        assertEquals("void_portal", SpellArt.baseSpellId("rune_void_portal"));
        assertEquals("purify", SpellArt.baseSpellId("rune_purify"));
        assertEquals("fireball", SpellArt.baseSpellId("fireball"));
        assertTrue(SpellArt.usesCasterCenter("mend"));
        assertTrue(SpellArt.usesCasterCenter("healing_aura"));
        assertFalse(SpellArt.usesCasterCenter("lightning_shock"));
    }

    @Test
    void all25SpellsHavePresentationHooks() throws Exception {
        String art = readSource("content/SpellArt.java");
        for (String id : List.of("mend", "entangling_roots", "toxic_spores", "lightning_shock",
                "healing_aura", "vulnerable_mark", "purify", "frost_nova")) {
            assertTrue(art.contains("\"" + id + "\""), "SpellArt missing " + id);
        }
        assertTrue(art.contains("spawnArcNow(store, top, pos, \"Lightning\""));
        assertTrue(art.contains("SFX_Emit_Dungeon_Goblin_Void_Thunder_Deep"));
        assertTrue(art.contains("Hearts_Subtle"));
        assertTrue(art.contains("Block_Break_Branches"));
        assertTrue(art.contains("Dungeon_Goblin_Spores_Orange"));
        assertTrue(art.contains("Ability_Ice_Explosion"));
        assertTrue(art.contains("Ash"));

        String fantasy = readSource("content/FantasySpellEffects.java");
        for (String method : List.of("tornado", "blizzard", "thorns", "vinePrison", "fireTrap",
                "flamethrower", "summon", "voidPortal")) {
            assertTrue(fantasy.contains("static void " + method + "("), "FantasySpellEffects missing " + method);
        }
        assertTrue(fantasy.contains("SFX_Gobliterator_Flamethrower_Ignite"));
        assertTrue(fantasy.contains("SFX_Dungeon_Goblin_Portal_Void_Teleport_Cinematic"));
        assertTrue(fantasy.contains("SFX_Emit_Void_Whispers"));
        assertTrue(fantasy.contains("SFX_Staff_Flame_Flamethrower_Impact"));

        String totems = readSource("content/TotemEffects.java");
        assertTrue(totems.contains("Totem_Heal_Simple_Test"));
        assertTrue(totems.contains("Totem_Slow_Simple_Test"));
        assertTrue(totems.contains("Totem_Slow_Extra"));
        assertTrue(totems.contains("Aura_Heal"));
        assertTrue(totems.contains("Dungeon_Goblin_Void_Glow"));

        assertFalse(fantasy.contains("applyVisualEffect(enemy, \"Root\""));
        assertTrue(fantasy.contains("MobilityLock.root(enemy, \"thorns\""));
        assertTrue(fantasy.contains("MobilityLock.root(enemy, \"vine_prison\""));

        String core = readSource("content/CoreEffects.java");
        assertTrue(core.contains("MobilityLock.root(ref, \"rooted\""));
        assertTrue(core.contains("MobilityLock.stun(ref, \"lightning_shock\""));
        assertTrue(core.contains("MobilityLock.stun(ref, \"chain_lightning\""));
        assertTrue(core.contains("applyElectrified"));
        assertTrue(core.contains("sampleArcPoints(arc.from(), arc.to(), 0.55)"));
        assertTrue(core.contains("Dungeon_Goblin_Void_Glow"));
        assertTrue(core.contains("SFX_Emit_Dungeon_Goblin_Void_Strike"));
        assertTrue(core.contains("SFX_Emit_Goblin_Electric_Sparks"));
    }

    @Test
    void loopingOrStereoWorldSoundsAreNotUsedForOneShotSpellCues() throws Exception {
        String art = readSource("content/SpellArt.java");
        String fantasy = readSource("content/FantasySpellEffects.java");
        String totems = readSource("content/TotemEffects.java");
        String core = readSource("content/CoreEffects.java");
        for (String looping : List.of("SFX_Tornado", "SFX_Portal_Void",
                "SFX_Deployable_Totem_Heal_Effect_Local", "SFX_Deployable_Totem_Slowing_Effect_Local",
                "SFX_Staff_Flame_Flamethrower_Local", "SFX_Goblin_Flamethrower_Burn")) {
            assertFalse(art.contains(looping), "SpellArt uses looping sound " + looping);
            assertFalse(fantasy.contains(looping), "FantasySpellEffects uses looping sound " + looping);
            assertFalse(totems.contains(looping), "TotemEffects uses looping sound " + looping);
            assertFalse(core.contains(looping), "CoreEffects uses looping sound " + looping);
        }

        String mark = read("Server/Entity/Effects/RuneCore_Mark.json");
        assertTrue(mark.contains("\"WorldSoundEventId\": \"SFX_Ability_Charged_Shot_Crack\""));
        assertFalse(mark.contains("SFX_Ability_Charged_Shot_Crack_Local\""));
        String corruption = read("Server/Entity/Effects/RuneCore_Corruption.json");
        assertTrue(corruption.contains("\"DamageEffects\""));
        assertTrue(corruption.contains("Dungeon_Goblin_Void_Rift"));
    }
}
