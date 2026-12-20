package com.cookie.runecore.world;

import com.cookie.runecore.world.WorldMagicItems.Artifact;
import com.cookie.runecore.world.WorldMagicItems.WorldRune;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WorldMagicItemsTest {

    @Test
    void resolvesArtifactsAndWorldRunesCaseInsensitively() {
        assertEquals(Artifact.EMBER_HEART, WorldMagicItems.artifactOf("RuneCore_Artifact_EmberHeart"));
        assertEquals(Artifact.FROST_SIGIL, WorldMagicItems.artifactOf("runecore:runecore_artifact_frostsigil"));
        assertEquals(Artifact.GALE_FEATHER, WorldMagicItems.artifactOf(" RUNECORE_ARTIFACT_GALEFEATHER "));
        assertEquals(Artifact.VOID_EYE, WorldMagicItems.artifactOf("runecore_artifact_voideye"));

        assertEquals(WorldRune.EMBER, WorldMagicItems.worldRuneOf("RuneCore_WorldRune_Ember"));
        assertEquals(WorldRune.FROST, WorldMagicItems.worldRuneOf("runecore:runecore_worldrune_frost"));
        assertEquals(WorldRune.STORM, WorldMagicItems.worldRuneOf("RuneCore_WorldRune_Storm"));
        assertEquals(WorldRune.VOID, WorldMagicItems.worldRuneOf("runecore_worldrune_void"));
    }

    @Test
    void ignoresUnknownOrMissingItemIds() {
        assertNull(WorldMagicItems.artifactOf(null));
        assertNull(WorldMagicItems.artifactOf(""));
        assertNull(WorldMagicItems.artifactOf("RuneCore_Rune_Tempest"));
        assertNull(WorldMagicItems.worldRuneOf(null));
        assertNull(WorldMagicItems.worldRuneOf("RuneCore_Weapon_Arcane_Staff"));
        assertNull(WorldMagicItems.worldRuneOf("RuneCore_WorldRune_Unknown"));
    }

    @Test
    void cooldownMathRoundsUpAndClampsAtZero() {
        assertTrue(WorldMagicItems.isReady(1000L, 1000L));
        assertTrue(WorldMagicItems.isReady(1500L, 1000L));
        assertFalse(WorldMagicItems.isReady(500L, 1000L));
        assertEquals(0, WorldMagicItems.remainingSeconds(1500L, 1000L));
        assertEquals(1, WorldMagicItems.remainingSeconds(999L, 1000L));
        assertEquals(3, WorldMagicItems.remainingSeconds(6500L, 8501L));
        assertEquals(8000L, Artifact.EMBER_HEART.cooldownMs);
        assertTrue(WorldMagicService.ALTAR_COOLDOWN_MS > 0);
    }

    @Test
    void altarKeyIncludesWorldAndCoordinates() {
        assertEquals("world|1|2|3", WorldMagicService.altarKey("world", 1, 2, 3));
        assertNull(WorldMagicService.altarKey((String) null, 1, 2, 3));
        assertNull(WorldMagicService.altarKey((com.hypixel.hytale.server.core.universe.world.World) null, null));
    }
}
