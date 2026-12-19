package com.cookie.runecore.api;

import com.hypixel.hytale.server.core.Message;

/**
 * Outcome of a spell cast, including a player-facing reason when it fails.
 * <p>
 * {@link #message()} remains the backwards-compatible plain fallback text; callers that show
 * feedback to a player should use {@link #toMessage()} so the client localizes the result and
 * its parameters (including the missing essence name and counts).
 */
public record CastResult(boolean success, String message, Message localizedMessage) {

    public CastResult(boolean success, String message) {
        this(success, message, null);
    }

    public static CastResult ok(String message) {
        return new CastResult(true, message, null);
    }

    public static CastResult failure(String message) {
        return new CastResult(false, message, null);
    }

    public static CastResult failure(Message localizedMessage, String fallbackMessage) {
        return new CastResult(false, fallbackMessage, localizedMessage);
    }

    public Message toMessage() {
        return localizedMessage != null ? localizedMessage : Message.raw(message);
    }
}
