package com.cookie.runecore.api;

import com.hypixel.hytale.codec.ExtraInfo;
import org.bson.BsonDocument;
import org.bson.BsonInt32;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerDataComponentSelectionTest {

    private static PlayerDataComponent decode(BsonDocument document) {
        return PlayerDataComponent.CODEC.decode(document, new ExtraInfo());
    }

    @Test
    void freshComponentHasNoSelectedSpell() {
        PlayerDataComponent data = new PlayerDataComponent();

        assertFalse(data.hasActiveSpell());
        assertFalse(data.isExplicitSpellSelection());
        assertEquals(0, data.getActiveSpellIndex());
    }

    @Test
    void legacyIndexZeroIsAmbiguousAndDoesNotSelectFireball() {
        BsonDocument legacy = new BsonDocument("ActiveSpellIndex", new BsonInt32(0));

        PlayerDataComponent decoded = decode(legacy);

        assertFalse(decoded.hasActiveSpell());
        assertFalse(decoded.isExplicitSpellSelection());
        assertEquals(0, decoded.getActiveSpellIndex());
    }

    @Test
    void legacyNonZeroIndexIsPreservedAndMigratedToExplicitSelection() {
        BsonDocument legacy = new BsonDocument("ActiveSpellIndex", new BsonInt32(7));

        PlayerDataComponent decoded = decode(legacy);

        assertTrue(decoded.hasActiveSpell());
        assertTrue(decoded.isExplicitSpellSelection());
        assertEquals(7, decoded.getActiveSpellIndex());

        BsonDocument reencoded = PlayerDataComponent.CODEC.encode(decoded, new ExtraInfo());
        assertEquals(7, reencoded.getInt32("ActiveSpellIndex").getValue());
        assertTrue(reencoded.getBoolean("ExplicitSpellSelection").getValue());
        PlayerDataComponent roundTripped = decode(reencoded);
        assertTrue(roundTripped.hasActiveSpell());
        assertEquals(7, roundTripped.getActiveSpellIndex());
    }

    @Test
    void explicitFirstSpellRoundTripsThroughCodec() {
        PlayerDataComponent data = new PlayerDataComponent();
        data.setActiveSpellIndex(0);

        assertTrue(data.hasActiveSpell());
        assertTrue(data.isExplicitSpellSelection());

        BsonDocument encoded = PlayerDataComponent.CODEC.encode(data, new ExtraInfo());
        assertEquals(0, encoded.getInt32("ActiveSpellIndex").getValue());
        assertTrue(encoded.getBoolean("ExplicitSpellSelection").getValue());
        PlayerDataComponent decoded = decode(encoded);
        assertTrue(decoded.hasActiveSpell());
        assertEquals(0, decoded.getActiveSpellIndex());
    }

    @Test
    void noSelectionRoundTripsWithoutInventingASelection() {
        PlayerDataComponent data = new PlayerDataComponent();

        BsonDocument encoded = PlayerDataComponent.CODEC.encode(data, new ExtraInfo());
        assertFalse(encoded.getBoolean("ExplicitSpellSelection").getValue());
        PlayerDataComponent decoded = decode(encoded);
        assertFalse(decoded.hasActiveSpell());
        assertEquals(0, decoded.getActiveSpellIndex());
    }

    @Test
    void cloneKeepsExplicitSelectionState() {
        PlayerDataComponent data = new PlayerDataComponent();
        data.setActiveSpellIndex(0);
        data.setActiveGrimoireId("runecore_grimoire");

        PlayerDataComponent copy = (PlayerDataComponent) data.clone();

        assertTrue(copy.hasActiveSpell());
        assertEquals(0, copy.getActiveSpellIndex());
        assertEquals("runecore_grimoire", copy.getActiveGrimoireId());
    }
}
