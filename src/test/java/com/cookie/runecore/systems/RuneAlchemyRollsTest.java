package com.cookie.runecore.systems;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RuneAlchemyRollsTest {

    @Test
    void mapsArcaneStaffAndCompatibilityFamiliesToTheirRollProfiles() {
        assertEquals("RuneCore_Roll_Arcane_T1",
                RuneAlchemyRolls.profileIdFor("RuneCore_Weapon_Arcane_Staff", "RuneCore_Tier_I"));
        assertEquals("RuneCore_Roll_Arcane_T2",
                RuneAlchemyRolls.profileIdFor("RuneCore_Weapon_Arcane_Staff", "RuneCore_Tier_II"));
        assertEquals("RuneCore_Roll_Arcane_T3",
                RuneAlchemyRolls.profileIdFor("RuneCore_Weapon_Arcane_Staff", "RuneCore_Tier_III"));
        assertEquals("RuneCore_Roll_Ember_T3",
                RuneAlchemyRolls.profileIdFor("RuneCore_Ember_Test_Gear", "RuneCore_Tier_III"));
    }

    @Test
    void acceptsShortTierFormsAndUnknownSetsDefaultToArcane() {
        assertEquals("T2", RuneAlchemyRolls.tierSuffix("RuneCore_Tier_II"));
        assertEquals("T3", RuneAlchemyRolls.tierSuffix("tier3"));
        assertEquals("T1", RuneAlchemyRolls.tierSuffix("unknown"));
        assertEquals("Arcane", RuneAlchemyRolls.setForItem("RuneCore_Weapon_Arcane_Staff"));
        assertEquals("Ember", RuneAlchemyRolls.setForItem("RuneCore_Ember_Test_Gear"));
        assertEquals("Arcane", RuneAlchemyRolls.setForItem(null));
    }
}
