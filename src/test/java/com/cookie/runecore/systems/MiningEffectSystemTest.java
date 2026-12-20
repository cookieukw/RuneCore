package com.cookie.runecore.systems;

import com.hypixel.hytale.server.core.event.events.ecs.DamageBlockEvent;
import org.joml.Vector3i;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MiningEffectSystemTest {
    private static final float EPS = 0.00001f;

    private static DamageBlockEvent hit(float damage) {
        // These tests only exercise the event's damage/cancellation contract, not block lookup.
        return new DamageBlockEvent(null, null, new Vector3i(1, 2, 3), null, 0.25f, damage);
    }

    @Test
    void noEffectLeavesBlockDamageAlone() {
        DamageBlockEvent event = hit(0.2f);
        MiningEffectSystem.applyMiningDamage(event, false, false);
        assertEquals(0.2f, event.getDamage(), EPS);
    }

    @Test
    void hasteActuallyIncreasesDamageToTheBlockByHalf() {
        DamageBlockEvent event = hit(0.2f);
        MiningEffectSystem.applyMiningDamage(event, true, false);
        assertEquals(0.3f, event.getDamage(), EPS);
        assertEquals(0.25f, event.getCurrentDamage(), EPS, "existing block damage is not rewritten");
        assertEquals(new Vector3i(1, 2, 3), event.getTargetBlock());
    }

    @Test
    void fatigueReducesDamageToThirtyPercent() {
        DamageBlockEvent event = hit(0.2f);
        MiningEffectSystem.applyMiningDamage(event, false, true);
        assertEquals(0.06f, event.getDamage(), EPS);
    }

    @Test
    void simultaneousEffectsComposeWithoutOverwritingEachOther() {
        DamageBlockEvent event = hit(0.2f);
        MiningEffectSystem.applyMiningDamage(event, true, true);
        assertEquals(0.09f, event.getDamage(), EPS);
    }

    @Test
    void cancelledProtectedBlocksRemainCancelledAndUnchanged() {
        DamageBlockEvent event = hit(0.2f);
        event.setCancelled(true);
        MiningEffectSystem.applyMiningDamage(event, true, false);
        assertTrue(event.isCancelled());
        assertEquals(0.2f, event.getDamage(), EPS);
    }

    @Test
    void aWrongToolOrZeroDamageDoesNotBecomeAbleToBreakTheBlock() {
        DamageBlockEvent event = hit(0f);
        MiningEffectSystem.applyMiningDamage(event, true, false);
        assertEquals(0f, event.getDamage());
    }

    @Test
    void malformedDamageAndOverflowAreNotPropagatedByTheModifier() {
        for (float raw : new float[]{Float.NaN, Float.POSITIVE_INFINITY, -1f, Float.MAX_VALUE}) {
            DamageBlockEvent event = hit(raw);
            MiningEffectSystem.applyMiningDamage(event, true, false);
            assertEquals(raw, event.getDamage());
        }
    }

    @Test
    void onlyTheEntityWithTheEffectGetsTheMultiplier() {
        DamageBlockEvent buffedPlayer = hit(0.2f);
        DamageBlockEvent otherPlayer = hit(0.2f);
        MiningEffectSystem.applyMiningDamage(buffedPlayer, true, false);
        MiningEffectSystem.applyMiningDamage(otherPlayer, false, false);
        assertEquals(0.3f, buffedPlayer.getDamage(), EPS);
        assertEquals(0.2f, otherPlayer.getDamage(), EPS);
    }
}
