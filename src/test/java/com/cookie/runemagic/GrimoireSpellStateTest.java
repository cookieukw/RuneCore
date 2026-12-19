package com.cookie.runemagic;

import com.cookie.runecore.api.PlayerDataComponent;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GrimoireSpellStateTest {

    private static final List<String> SPELLS = List.of(
            "fireball", "toxic_bolt", "frost_bolt", "mend", "chain_lightning");

    @Test
    void freshPlayerHasNoSelectedSpellAndCastsNothing() {
        PlayerDataComponent data = new PlayerDataComponent();

        assertFalse(GrimoireSpellState.hasSelection(data));
        assertEquals(-1, GrimoireSpellState.selectedIndex(data, SPELLS.size()));
        assertNull(GrimoireSpellState.selectedSpellId(data, SPELLS));
        assertNull(GrimoireSpellState.selectedSpellId(null, SPELLS));
    }

    @Test
    void nextAndSwitchStartAtFirstSpellWhenNoneSelected() {
        PlayerDataComponent data = new PlayerDataComponent();

        int selected = GrimoireSpellState.selectNext(data, SPELLS.size());

        assertEquals(0, selected);
        assertTrue(data.hasActiveSpell());
        assertEquals("fireball", GrimoireSpellState.selectedSpellId(data, SPELLS));
    }

    @Test
    void previousStartsAtLastSpellWhenNoneSelected() {
        PlayerDataComponent data = new PlayerDataComponent();

        int selected = GrimoireSpellState.selectPrevious(data, SPELLS.size());

        assertEquals(SPELLS.size() - 1, selected);
        assertTrue(data.hasActiveSpell());
        assertEquals("chain_lightning", GrimoireSpellState.selectedSpellId(data, SPELLS));
    }

    @Test
    void navigationWrapsAroundFromExplicitFirstSpell() {
        PlayerDataComponent data = new PlayerDataComponent();
        data.setActiveSpellIndex(0);
        assertTrue(data.isExplicitSpellSelection());

        assertEquals(1, GrimoireSpellState.selectNext(data, SPELLS.size()));
        assertEquals(0, GrimoireSpellState.selectPrevious(data, SPELLS.size()));
        assertEquals(SPELLS.size() - 1, GrimoireSpellState.selectPrevious(data, SPELLS.size()));
        assertEquals(0, GrimoireSpellState.selectNext(data, SPELLS.size()));
    }

    @Test
    void navigationKeepsExplicitNonZeroSelection() {
        PlayerDataComponent data = new PlayerDataComponent();
        data.setActiveSpellIndex(3);
        assertEquals("mend", GrimoireSpellState.selectedSpellId(data, SPELLS));

        assertEquals(4, GrimoireSpellState.selectNext(data, SPELLS.size()));
        assertEquals("chain_lightning", GrimoireSpellState.selectedSpellId(data, SPELLS));
        assertEquals(3, GrimoireSpellState.selectPrevious(data, SPELLS.size()));
        assertEquals("mend", GrimoireSpellState.selectedSpellId(data, SPELLS));
    }

    @Test
    void emptySpellListAndNullDataStayInert() {
        PlayerDataComponent data = new PlayerDataComponent();
        assertNull(GrimoireSpellState.selectedSpellId(data, List.of()));
        assertEquals(-1, GrimoireSpellState.selectNext(data, 0));
        assertEquals(-1, GrimoireSpellState.selectPrevious(data, 0));
        assertEquals(-1, GrimoireSpellState.selectNext(null, SPELLS.size()));
        assertFalse(data.hasActiveSpell());
    }

    @Test
    void selectIndexValidatesAndMarksExplicitSelection() {
        PlayerDataComponent data = new PlayerDataComponent();
        assertFalse(GrimoireSpellState.selectIndex(data, -1, SPELLS.size()));
        assertFalse(GrimoireSpellState.selectIndex(data, SPELLS.size(), SPELLS.size()));
        assertFalse(data.hasActiveSpell());

        assertTrue(GrimoireSpellState.selectIndex(data, 0, SPELLS.size()));
        assertTrue(data.hasActiveSpell());
        assertTrue(data.isExplicitSpellSelection());
        assertEquals("fireball", GrimoireSpellState.selectedSpellId(data, SPELLS));

        assertTrue(GrimoireSpellState.selectIndex(data, 3, SPELLS.size()));
        assertEquals("mend", GrimoireSpellState.selectedSpellId(data, SPELLS));
    }

    @Test
    void noSelectionMessageKeyIsStable() {
        assertEquals("runecore.grimoire.no_spell_selected", GrimoireSpellState.NO_SELECTION_KEY);
    }
}
