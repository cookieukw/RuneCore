package com.cookie.runecore.systems;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RuneCoreCastSpellInteractionTest {

    @Test
    void resolvesDefaultHytaleAbilityAttributeBindings() {
        assertEquals(List.of("Damage", "Duration", "AoeScale"),
                AbilityAttributeBindings.resolve(null, null, null));
        assertEquals(List.of("Damage", "Duration", "AoeScale"),
                AbilityAttributeBindings.resolve("", "  ", null));
    }

    @Test
    void preservesCustomAttributeNamesForRootOverrides() {
        assertEquals(List.of("SpellPower", "EffectDuration", "Radius"),
                AbilityAttributeBindings.resolve("SpellPower", "EffectDuration", "Radius"));
        assertEquals("Damage",
                AbilityAttributeBindings.attributeOrDefault(" ", "Damage"));
    }

    @Test
    void usesHytaleDefaultAttributeNames() {
        assertEquals("Damage", AbilityAttributeBindings.DEFAULT_DAMAGE_ATTRIBUTE);
        assertEquals("Duration", AbilityAttributeBindings.DEFAULT_DURATION_ATTRIBUTE);
        assertEquals("AoeScale", AbilityAttributeBindings.DEFAULT_AOE_SCALE_ATTRIBUTE);
    }

    @Test
    void implementsAbilityAttributeBinding() {
        assertTrue(com.hypixel.hytale.server.core.modules.interaction.interaction.config.data.AbilityAttributeBinding.class
                .isAssignableFrom(RuneCoreCastSpellInteraction.class));
        assertEquals("Damage", RuneCoreCastSpellInteraction.DEFAULT_DAMAGE_ATTRIBUTE);
        assertEquals("Duration", RuneCoreCastSpellInteraction.DEFAULT_DURATION_ATTRIBUTE);
        assertEquals("AoeScale", RuneCoreCastSpellInteraction.DEFAULT_AOE_SCALE_ATTRIBUTE);
    }
}
