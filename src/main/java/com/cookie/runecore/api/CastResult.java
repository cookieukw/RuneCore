package com.cookie.runecore.api;

/**
 * Outcome of a spell cast, including a player-facing reason when it fails.
 */
public record CastResult(boolean success, String message) {

    public static CastResult ok(String message) {
        return new CastResult(true, message);
    }

    public static CastResult failure(String message) {
        return new CastResult(false, message);
    }
}
