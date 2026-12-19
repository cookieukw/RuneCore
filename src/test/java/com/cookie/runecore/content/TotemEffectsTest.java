package com.cookie.runecore.content;

import com.cookie.runecore.api.CastContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TotemEffectsTest {

    @Test
    void totemDurationHonorsDurationAttributeOverrideAndMultiplier() {
        CastContext ctx = new CastContext(null, null, null, 1.0);
        assertEquals(TotemEffects.DEFAULT_DURATION_TICKS, TotemEffects.durationTicks(ctx));
        ctx.metadata.put("durationOverrideTicks", 160);
        assertEquals(160, TotemEffects.durationTicks(ctx));
        ctx.metadata.put("durationMultiplier", 1.5f);
        assertEquals(240, TotemEffects.durationTicks(ctx));
        ctx.metadata.put("durationMultiplier", 0f);
        assertEquals(1, TotemEffects.durationTicks(ctx));
    }

    @Test
    void totemRadiusHonorsAoeScaleClamp() {
        CastContext ctx = new CastContext(null, null, null, 1.0);
        assertEquals(TotemEffects.BASE_RADIUS, TotemEffects.radius(ctx));
        ctx.metadata.put("aoeScale", 1.5);
        assertEquals(TotemEffects.BASE_RADIUS * 1.5, TotemEffects.radius(ctx));
        ctx.metadata.put("aoeScale", 99.0);
        assertEquals(TotemEffects.BASE_RADIUS * 3.0, TotemEffects.radius(ctx));
        ctx.metadata.put("aoeScale", 0.01);
        assertEquals(TotemEffects.BASE_RADIUS * 0.25, TotemEffects.radius(ctx));
    }

    @Test
    void totemEffectKeysArePersistentServerFields() {
        assertEquals("deploy_healing_totem", TotemEffects.effectKey(true));
        assertEquals("deploy_slowness_totem", TotemEffects.effectKey(false));
    }
}
