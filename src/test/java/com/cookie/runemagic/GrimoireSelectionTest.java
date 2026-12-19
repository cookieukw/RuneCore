package com.cookie.runemagic;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GrimoireSelectionTest {

    private static final List<String> SPELLS = List.of(
            "fireball", "toxic_bolt", "frost_bolt", "mend",
            "chain_lightning", "frost_nova", "void_portal");

    @Test
    void resolvesExactIdCaseInsensitively() {
        GrimoireSelection.Result result = GrimoireSelection.resolve(SPELLS, "Frost_Nova");
        assertEquals(GrimoireSelection.Status.OK, result.status());
        assertEquals(5, result.index());
        assertEquals("frost_nova", result.spellId());
    }

    @Test
    void resolvesOneBasedIndex() {
        GrimoireSelection.Result result = GrimoireSelection.resolve(SPELLS, "7");
        assertTrue(result.ok());
        assertEquals(6, result.index());
        assertEquals("void_portal", result.spellId());

        assertEquals(GrimoireSelection.Status.OUT_OF_RANGE,
                GrimoireSelection.resolve(SPELLS, "8").status());
        assertEquals(GrimoireSelection.Status.OUT_OF_RANGE,
                GrimoireSelection.resolve(SPELLS, "0").status());
    }

    @Test
    void resolvesUniqueNormalizedFragment() {
        GrimoireSelection.Result result = GrimoireSelection.resolve(SPELLS, "frost nova");
        assertTrue(result.ok());
        assertEquals("frost_nova", result.spellId());

        assertEquals("void_portal",
                GrimoireSelection.resolve(SPELLS, "void-portal").spellId());
        assertEquals("chain_lightning",
                GrimoireSelection.resolve(SPELLS, "chain").spellId());
    }

    @Test
    void reportsAmbiguousAndMissingInputs() {
        GrimoireSelection.Result ambiguous = GrimoireSelection.resolve(SPELLS, "frost");
        assertEquals(GrimoireSelection.Status.AMBIGUOUS, ambiguous.status());
        assertEquals(List.of("frost_bolt", "frost_nova"), ambiguous.matches());

        assertEquals(GrimoireSelection.Status.NOT_FOUND,
                GrimoireSelection.resolve(SPELLS, "meteor").status());
        assertEquals(GrimoireSelection.Status.EMPTY_QUERY,
                GrimoireSelection.resolve(SPELLS, "  ").status());
    }

    @Test
    void filtersAndSuggestsMatchingSpells() {
        assertEquals(List.of("frost_bolt", "frost_nova"), GrimoireSelection.filter(SPELLS, "frost"));
        assertEquals(List.of("void_portal"), GrimoireSelection.filter(SPELLS, "void portal"));
        assertEquals(SPELLS, GrimoireSelection.filter(SPELLS, ""));
        assertEquals(List.of("frost_bolt", "frost_nova"), GrimoireSelection.suggest(SPELLS, "frost"));
        assertEquals(List.of("toxic_bolt", "frost_bolt"), GrimoireSelection.suggest(SPELLS, "bolt"));
    }
}
