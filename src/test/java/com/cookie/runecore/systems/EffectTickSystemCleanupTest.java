package com.cookie.runecore.systems;

import com.cookie.runecore.api.ActiveBuff;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class EffectTickSystemCleanupTest {

    @Test
    void refreshingActiveBuffKeepsPhaseAndLongerRemainingDuration() {
        EffectTickSystem ticks = EffectTickSystem.getInstance();
        String owner = "refresh-test-" + System.nanoTime();
        ActiveBuff first = ActiveBuff.builder(owner, "regeneration", 100).interval(20).build();
        first.ticksSinceLastApply = 7;
        ticks.applyBuff(first, null);

        ActiveBuff second = ActiveBuff.builder(owner, "regeneration", 80).interval(20).build();
        ticks.applyBuff(second, null);
        ActiveBuff stored = ticks.getBuff(owner, "regeneration");
        assertEquals(7, stored.ticksSinceLastApply, "recast must keep the HoT phase");
        assertEquals(100, stored.remainingTicks, "refresh must not shorten the remaining duration");
        ticks.cancelBuff(owner, "regeneration");
    }

    @Test
    void demoCleanupCancelsBuffAndRunsExpiryCallback() {
        EffectTickSystem ticks = EffectTickSystem.getInstance();
        String owner = "cleanup-test-" + System.nanoTime();
        AtomicInteger expired = new AtomicInteger();
        ActiveBuff buff = ActiveBuff.builder(owner, "thorns", 200)
                .onExpire(ref -> expired.incrementAndGet())
                .build();
        ticks.applyBuff(buff, null);

        ticks.cancelBuffAndExpire(owner, "thorns");

        assertEquals(1, expired.get());
        assertFalse(ticks.hasBuff(owner, "thorns"));
        // Safe when called again for a missing buff.
        ticks.cancelBuffAndExpire(owner, "thorns");
        assertEquals(1, expired.get());
    }
}
