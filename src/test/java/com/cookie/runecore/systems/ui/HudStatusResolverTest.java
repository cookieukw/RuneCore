package com.cookie.runecore.systems.ui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class HudStatusResolverTest {

    @Test
    void frostNovaUsesNativeFrozenIconInsteadOfSpellName() {
        assertEquals("frozen", HudStatusResolver.resolve("RuneCore_FrostNova"));
        assertEquals("frozen", HudStatusResolver.resolve("runecore:RuneCore_FrostNova"));
        assertEquals("frozen", HudStatusResolver.resolve("Frozen"));
        assertEquals("frozen", HudStatusResolver.resolve("Freeze"));
        assertEquals("frozen", HudStatusResolver.resolve("Freezing"));
        assertEquals("frozen", HudStatusResolver.resolve("Ability_Frost_Freeze"));
    }

    @Test
    void internalSpellMarkersAreSuppressedOrMappedToNativeEquivalents() {
        assertNull(HudStatusResolver.resolve("RuneCore_Purify"));
        assertNull(HudStatusResolver.resolve("RuneCore_Mark"));
        assertNull(HudStatusResolver.resolve("RuneCore_Windstrike"));
        assertNull(HudStatusResolver.resolve("Root"));
        assertNull(HudStatusResolver.resolve("rooted"));
        assertNull(HudStatusResolver.resolve("RuneCore_Rooted"));
        assertNull(HudStatusResolver.resolve("mobility_rooted"));
        assertNull(HudStatusResolver.resolve("mobility_thorns"));
        assertNull(HudStatusResolver.resolve("Some_Internal_Spell_Effect"));

        assertEquals("regeneration", HudStatusResolver.resolve("RuneCore_HealingAura"));
        assertEquals("regeneration", HudStatusResolver.resolve("healing_aura"));
        assertEquals("poison", HudStatusResolver.resolve("RuneCore_SporeBlight"));
        assertEquals("poison", HudStatusResolver.resolve("RuneCore_Corruption"));
        assertEquals("poison", HudStatusResolver.resolve("spore_blight"));
        assertEquals("electrified", HudStatusResolver.resolve("Hazard_Electric_Stun"));
        assertEquals("electrified", HudStatusResolver.resolve("lightning_shock"));
        assertEquals("slowness", HudStatusResolver.resolve("Ability_Frost_Slow"));
        assertEquals("slowness", HudStatusResolver.resolve("Slow"));
        assertEquals("slowness", HudStatusResolver.resolve("Slowness_Totem_Slow"));
        assertEquals("burn", HudStatusResolver.resolve("Flame_Staff_Burn"));
        assertEquals("burn", HudStatusResolver.resolve("RuneCore_FlameBurn"));
        assertEquals("burn", HudStatusResolver.resolve("Burn"));
        assertEquals("poison", HudStatusResolver.resolve("Poison_T1"));
        assertEquals("resistance", HudStatusResolver.resolve("Resistance"));
        assertEquals("slow_falling", HudStatusResolver.resolve("Slow_Falling"));
        assertEquals("regeneration", HudStatusResolver.resolve("Regeneration"));
        assertEquals("weakness", HudStatusResolver.resolve("Weakness"));
    }

    @Test
    void unknownNativeEffectsCanUseRecognizedIconBasenameOrStayHidden() {
        assertEquals("slowness", HudStatusResolver.resolve("Some_Future_Slow", "UI/StatusEffects/Icon_Slow.png"));
        assertEquals("regeneration", HudStatusResolver.resolve("Some_Heal", "UI/StatusEffects/HealthRegen.png"));
        assertEquals("burn", HudStatusResolver.resolve("Future_Burn", "UI/StatusEffects/Burn.png"));
        assertNull(HudStatusResolver.resolve("Some_Future_Effect", "UI/StatusEffects/Unknown.png"));
        assertNull(HudStatusResolver.resolve(null));
        assertNull(HudStatusResolver.resolve(""));
    }
}
