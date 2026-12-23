package com.cookie.runemagic;

import com.cookie.runecore.api.PlayerDataComponent;

import java.util.List;

/**
 * Shared navigation state for the grimoire commands and both cast paths. A player starts with no
 * selected spell; {@code next} and {@code /switchspell} start at the first spell, while {@code prev}
 * starts at the last one. Explicit selections (including index 0) are marked in the component.
 */
public final class GrimoireSpellState {

    public static final String NO_SELECTION_KEY = "runecore.grimoire.no_spell_selected";

    private GrimoireSpellState() {}

    public static boolean hasSelection(PlayerDataComponent data) {
        return data != null && data.hasActiveSpell();
    }

    /** 1-based spells resolved to a zero-based index, or -1 when there is no explicit selection. */
    public static int selectedIndex(PlayerDataComponent data, int spellCount) {
        if (data == null || !data.hasActiveSpell() || spellCount <= 0) return -1;
        return Math.floorMod(data.getActiveSpellIndex(), spellCount);
    }

    /** Selected spell id or null when this player has not chosen a spell yet. */
    public static String selectedSpellId(PlayerDataComponent data, List<String> spells) {
        if (data == null || spells == null || spells.isEmpty()) return null;
        String explicitId = data.getSelectedSpellId();
        if (explicitId != null && spells.contains(explicitId)) {
            return explicitId;
        }
        int index = selectedIndex(data, spells.size());
        return index < 0 ? null : spells.get(index);
    }

    /** Persists both the index (legacy/selector) and the canonical spell id. */
    public static boolean selectSpell(PlayerDataComponent data, List<String> spells, int index) {
        if (data == null || spells == null || index < 0 || index >= spells.size()) return false;
        data.setActiveSpellIndex(index);
        data.setSelectedSpellId(spells.get(index));
        return true;
    }

    /** Validates and persists an explicit selection, used by commands and the visual selector. */
    public static boolean selectIndex(PlayerDataComponent data, int index, int spellCount) {
        if (data == null || spellCount <= 0 || index < 0 || index >= spellCount) return false;
        data.setActiveSpellIndex(index);
        return true;
    }

    /**
     * Advances or starts at the first spell. Returns the selected index, or -1 when unavailable.
     */
    public static int selectNext(PlayerDataComponent data, int spellCount) {
        if (data == null || spellCount <= 0) return -1;
        int current = selectedIndex(data, spellCount);
        int next = current < 0 ? 0 : (current + 1) % spellCount;
        data.setActiveSpellIndex(next);
        return next;
    }

    /**
     * Goes back or starts at the last spell. Returns the selected index, or -1 when unavailable.
     */
    public static int selectPrevious(PlayerDataComponent data, int spellCount) {
        if (data == null || spellCount <= 0) return -1;
        int current = selectedIndex(data, spellCount);
        int previous = current < 0 ? spellCount - 1 : Math.floorMod(current - 1, spellCount);
        data.setActiveSpellIndex(previous);
        return previous;
    }
}
