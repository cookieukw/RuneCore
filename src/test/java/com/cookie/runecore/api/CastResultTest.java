package com.cookie.runecore.api;

import com.hypixel.hytale.protocol.FormattedMessage;
import com.hypixel.hytale.server.core.Message;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CastResultTest {

    @Test
    void plainFallbackRemainsBackwardsCompatible() {
        CastResult result = CastResult.failure("Missing essence: fire (0/1).");

        assertFalse(result.success());
        assertEquals("Missing essence: fire (0/1).", result.message());
        assertEquals("Missing essence: fire (0/1).", result.toMessage().getRawText());
    }

    @Test
    void localizedMissingEssenceCarriesNameKeyAndCounts() {
        Message localized = Message.translation("runecore.cast.missing_essence")
                .param("essence", Message.translation("server.items.Ingredient_Fire_Essence.name"))
                .param("have", 0)
                .param("needed", 2);

        CastResult result = CastResult.failure(localized, "Missing essence: fire (0/2).");

        assertFalse(result.success());
        assertEquals("Missing essence: fire (0/2).", result.message());
        Message rendered = result.toMessage();
        assertEquals("runecore.cast.missing_essence", rendered.getMessageId());
        FormattedMessage formatted = rendered.getFormattedMessage();
        assertTrue(formatted.params.containsKey("have"));
        assertTrue(formatted.params.containsKey("needed"));
        assertEquals("server.items.Ingredient_Fire_Essence.name",
                formatted.messageParams.get("essence").messageId);
    }
}
