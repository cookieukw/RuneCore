package com.cookie.runecore.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SpellTest {

    @Test
    void spellConfigurationIsChainable() {
        Spell spell = new Spell("test", ctx -> true)
                .addCost("mana", 20)
                .addEssenceRequirement(RuneElement.FIRE, 2)
                .addEffect("burn", 120)
                .cooldown(40)
                .selfTarget();

        assertEquals("test", spell.getId());
        assertEquals(20, spell.getResourceCost().get("mana"));
        assertEquals(2, spell.getEssenceCost().get(RuneElement.FIRE));
        assertEquals(120, spell.getEffectDurationTicks("burn"));
        assertEquals(40, spell.getCooldownTicks());
        assertTrue(spell.isSelfTargeted());
        assertTrue(spell.getEffectIds().contains("burn"));
    }

    @Test
    void effectDurationOverrideIsOptionalAndSeparateFromDefault() {
        Spell spell = new Spell("test", ctx -> true)
                .addEffect("poison")
                .addEffect("decay", 160);

        assertNull(spell.getEffectDurationTicks("poison"));
        assertEquals(160, spell.getEffectDurationTicks("decay"));
    }

    @Test
    void negativeCooldownIsClampedToZero() {
        Spell spell = new Spell("test", ctx -> true).cooldown(-10);
        assertEquals(0, spell.getCooldownTicks());
    }
}
