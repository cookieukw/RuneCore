package com.cookie.runecore.systems.ui;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class RuneCoreHudIconTest {

    @Test
    void mapsKnownStatusEffectsToExistingUiIcons() {
        assertEquals("Poison", RuneCoreHud.iconNameFor("poison"));
        assertEquals("Regeneration", RuneCoreHud.iconNameFor("regeneration"));
        assertEquals("NightVision", RuneCoreHud.iconNameFor("night_vision"));
        assertEquals("FireResistance", RuneCoreHud.iconNameFor("fire_resistance"));
        assertEquals("MiningFatigue", RuneCoreHud.iconNameFor("mining_fatigue"));
    }

    @Test
    void unregisteredEffectIconsReturnNullSoHudSuppressesThemInsteadOfShowingNames() {
        Set<String> unregistered = Set.of(
                "healing_aura", "spore_blight", "rooted", "lightning_shock",
                "vulnerable_mark", "corruption_orb", "ice_lance", "ventania");
        for (String id : unregistered) {
            assertNull(RuneCoreHud.iconNameFor(id), id);
        }
        assertNull(RuneCoreHud.iconNameFor(null));
        assertNull(RuneCoreHud.iconNameFor(""));
    }

    @Test
    void canonicalNativeStatusIdsMapToIcons() {
        assertEquals("Haste", RuneCoreHud.iconNameFor("haste"));
        assertEquals("Frozen", RuneCoreHud.iconNameFor("frozen"));
        assertEquals("SlowFalling", RuneCoreHud.iconNameFor("slow_falling"));
        assertEquals("Regeneration", RuneCoreHud.iconNameFor("regeneration"));
    }
}
