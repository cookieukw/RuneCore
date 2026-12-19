package com.cookie.runecore.world;

import java.util.Locale;

/**
 * Pure item-id and cooldown rules for RuneCore's world magic layer (artifacts and world runes).
 */
public final class WorldMagicItems {

    public enum Artifact {
        EMBER_HEART("RuneCore_Artifact_EmberHeart", "runecore.world.artifact.ember_heart", 8000L),
        FROST_SIGIL("RuneCore_Artifact_FrostSigil", "runecore.world.artifact.frost_sigil", 10000L),
        GALE_FEATHER("RuneCore_Artifact_GaleFeather", "runecore.world.artifact.gale_feather", 7000L),
        VOID_EYE("RuneCore_Artifact_VoidEye", "runecore.world.artifact.void_eye", 11000L);

        public final String itemId;
        public final String nameKey;
        public final long cooldownMs;

        Artifact(String itemId, String nameKey, long cooldownMs) {
            this.itemId = itemId;
            this.nameKey = nameKey;
            this.cooldownMs = cooldownMs;
        }

        public String usageKey() {
            return switch (this) {
                case EMBER_HEART -> "runecore.world.artifact.ember_used";
                case FROST_SIGIL -> "runecore.world.artifact.frost_used";
                case GALE_FEATHER -> "runecore.world.artifact.gale_used";
                case VOID_EYE -> "runecore.world.artifact.void_used";
            };
        }
    }

    public enum WorldRune {
        EMBER("RuneCore_WorldRune_Ember", "runecore.world.rune.ember", "runecore.world.rune.ember_name"),
        FROST("RuneCore_WorldRune_Frost", "runecore.world.rune.frost", "runecore.world.rune.frost_name"),
        STORM("RuneCore_WorldRune_Storm", "runecore.world.rune.storm", "runecore.world.rune.storm_name"),
        VOID("RuneCore_WorldRune_Void", "runecore.world.rune.void", "runecore.world.rune.void_name");

        public final String itemId;
        public final String ritualKey;
        public final String nameKey;

        WorldRune(String itemId, String ritualKey, String nameKey) {
            this.itemId = itemId;
            this.ritualKey = ritualKey;
            this.nameKey = nameKey;
        }
    }

    private WorldMagicItems() {}

    public static Artifact artifactOf(String itemId) {
        String normalized = normalize(itemId);
        if (normalized.isEmpty()) return null;
        for (Artifact artifact : Artifact.values()) {
            if (normalize(artifact.itemId).equals(normalized)) return artifact;
        }
        return null;
    }

    public static WorldRune worldRuneOf(String itemId) {
        String normalized = normalize(itemId);
        if (normalized.isEmpty()) return null;
        for (WorldRune rune : WorldRune.values()) {
            if (normalize(rune.itemId).equals(normalized)) return rune;
        }
        return null;
    }

    /** Whether a cooldown timestamp has elapsed at {@code nowMillis}. */
    public static boolean isReady(long nowMillis, long readyAtMillis) {
        return readyAtMillis <= nowMillis;
    }

    /** Remaining whole/rounded-up seconds for a cooldown timestamp, never negative. */
    public static int remainingSeconds(long nowMillis, long readyAtMillis) {
        long remainingMs = readyAtMillis - nowMillis;
        if (remainingMs <= 0) return 0;
        return (int) Math.ceil(remainingMs / 1000.0);
    }

    static String normalize(String value) {
        if (value == null) return "";
        String lower = value.toLowerCase(Locale.ROOT).trim();
        if (lower.startsWith("runecore:")) lower = lower.substring("runecore:".length());
        return lower;
    }
}
