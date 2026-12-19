package com.cookie.runecore.systems;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PassiveRuneSystemTest {

    private static final String ARCANE = PassiveRuneSystem.PASSIVE_PREFIX + "Arcane";
    private static final String GUARDIAN = PassiveRuneSystem.PASSIVE_PREFIX + "Guardian";
    private static final String BATTLE = PassiveRuneSystem.PASSIVE_PREFIX + "Battle";
    private static final String AEGIS = PassiveRuneSystem.PASSIVE_PREFIX + "Aegis";
    private static final String PIERCING = PassiveRuneSystem.PASSIVE_PREFIX + "Piercing";

    @Test
    void abilitySlotsTakePriorityOverRuneBag() {
        Set<String> selected = PassiveRuneSystem.selectPassiveRuneIds(
                List.of(ARCANE), List.of(GUARDIAN, BATTLE), 2);
        assertEquals(List.of(ARCANE, GUARDIAN), List.copyOf(selected));
    }

    @Test
    void runeBagFillsRemainingSlots() {
        Set<String> selected = PassiveRuneSystem.selectPassiveRuneIds(
                List.of(ARCANE), List.of(GUARDIAN, BATTLE), 8);
        assertEquals(List.of(ARCANE, GUARDIAN, BATTLE), List.copyOf(selected));
    }

    @Test
    void duplicatePassiveIdsAreCountedOnlyOnce() {
        Set<String> selected = PassiveRuneSystem.selectPassiveRuneIds(
                List.of(ARCANE, ARCANE), List.of(ARCANE, GUARDIAN), 8);
        assertEquals(List.of(ARCANE, GUARDIAN), List.copyOf(selected));
    }

    @Test
    void nonPassiveAndUnknownItemsAreIgnored() {
        Set<String> selected = PassiveRuneSystem.selectPassiveRuneIds(
                List.of("RuneCore_Rune_Ember", "NotARune"), List.of(GUARDIAN, "Other"), 8);
        assertEquals(List.of(GUARDIAN), List.copyOf(selected));
    }

    @Test
    void zeroLimitDisablesPassiveRunes() {
        Set<String> selected = PassiveRuneSystem.selectPassiveRuneIds(
                List.of(ARCANE), List.of(GUARDIAN), 0);
        assertTrue(selected.isEmpty());
    }

    @Test
    void newPassivesAreRecognized() {
        Set<String> selected = PassiveRuneSystem.selectPassiveRuneIds(
                List.of(AEGIS), List.of(PIERCING), 8);
        assertEquals(List.of(AEGIS, PIERCING), List.copyOf(selected));

        String bulwark = PassiveRuneSystem.PASSIVE_PREFIX + "Bulwark";
        String sorcery = PassiveRuneSystem.PASSIVE_PREFIX + "Sorcery";
        String executioner = PassiveRuneSystem.PASSIVE_PREFIX + "Executioner";
        Set<String> expansion = PassiveRuneSystem.selectPassiveRuneIds(
                List.of(bulwark, sorcery), List.of(executioner, "RuneCore_Rune_Tempest"), 8);
        assertEquals(List.of(bulwark, sorcery, executioner), List.copyOf(expansion));
    }
}
