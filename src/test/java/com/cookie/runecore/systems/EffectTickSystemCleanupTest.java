package com.cookie.runecore.systems;

import com.cookie.runecore.api.ActiveBuff;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class EffectTickSystemCleanupTest {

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
