package com.cookie.runecore.systems.ui;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
    void unregisteredEffectIconsReturnNullForFallback() {
        Set<String> unregistered = Set.of(
                "healing_aura", "spore_blight", "rooted", "lightning_shock",
                "vulnerable_mark", "corruption_orb", "ice_lance", "ventania");
        for (String id : unregistered) {
            assertNull(RuneCoreHud.iconNameFor(id), id);
            String label = RuneCoreHud.fallbackLabel(id);
            assertNotNull(label);
            assertFalse(label.isBlank(), id);
        }
        assertNull(RuneCoreHud.iconNameFor(null));
        assertNull(RuneCoreHud.iconNameFor(""));
    }

    @Test
    void fallbackLabelIsReadable() {
        assertEquals("Healing Aura", RuneCoreHud.fallbackLabel("healing_aura"));
        assertEquals("Spore Blight", RuneCoreHud.fallbackLabel("spore_blight"));
        assertEquals("?", RuneCoreHud.fallbackLabel(""));
        assertTrue(RuneCoreHud.iconNameFor("haste").equals("Haste"));
    }
}
