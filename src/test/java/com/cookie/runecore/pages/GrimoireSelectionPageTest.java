package com.cookie.runecore.pages;

import com.hypixel.hytale.codec.ExtraInfo;
import com.hypixel.hytale.codec.util.RawJsonReader;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class GrimoireSelectionPageTest {

    private static GrimoireSelectionPage.PageEvent decode(String json) throws Exception {
        return GrimoireSelectionPage.PageEvent.CODEC.decodeJson(
                new RawJsonReader(json.toCharArray()), new ExtraInfo());
    }

    @Test
    void rowEventCarriesIndexForPersistentSelection() throws Exception {
        GrimoireSelectionPage.PageEvent event = decode("{\"Index\":\"7\"}");
        assertEquals("7", event.getIndex());
        assertNull(event.getAction());
    }

    @Test
    void closeEventCarriesActionWithoutIndex() throws Exception {
        GrimoireSelectionPage.PageEvent event = decode("{\"Action\":\"close\"}");
        assertEquals("close", event.getAction());
        assertNull(event.getIndex());
    }
}
