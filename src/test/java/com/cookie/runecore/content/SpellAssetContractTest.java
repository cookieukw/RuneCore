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
    void sporeBlightHasDedicatedEffectAsset() throws Exception {
        String effect = read("Server/Entity/Effects/RuneCore_SporeBlight.json");
        assertTrue(effect.contains("Dungeon_Goblin_Spores_Orange"));
        assertTrue(effect.contains("Effect_Poison"));
        assertTrue(effect.contains("\"Debuff\": true"));
    }
}
