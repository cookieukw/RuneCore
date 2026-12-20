package com.cookie.runecore.systems;

import com.cookie.runecore.api.ActiveBuff;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class EffectCancellationTest {
    private final EffectTickSystem system = EffectTickSystem.getInstance();
    private final String owner = UUID.randomUUID().toString();

    @AfterEach
    void cleanUp() {
        system.cancelAllBuffs(owner);
    }

    @Test
    void cancellingOneEffectRunsItsRevertExactlyOnce() {
        AtomicInteger reverted = new AtomicInteger();
        system.applyBuff(ActiveBuff.builder(owner, "haste", 1200)
                .onExpire(ref -> reverted.incrementAndGet()).build(), null);
        system.cancelBuff(owner, "haste");
        system.cancelBuff(owner, "haste");
        assertEquals(1, reverted.get());
        assertFalse(system.hasBuff(owner, "haste"));
    }

    @Test
    void cancellingHasteDoesNotRemoveTheOtherActiveEffect() {
        AtomicInteger fatigueReverted = new AtomicInteger();
        system.applyBuff(ActiveBuff.builder(owner, "haste", 1200).build(), null);
        system.applyBuff(ActiveBuff.builder(owner, "mining_fatigue", 1200)
                .onExpire(ref -> fatigueReverted.incrementAndGet()).build(), null);
        system.cancelBuff(owner, "haste");
        assertTrue(system.hasBuff(owner, "mining_fatigue"));
        assertEquals(0, fatigueReverted.get());
    }

    @Test
    void cleanupStillRunsWhenTheEntityReferenceHasGoneAway() {
        AtomicInteger reverted = new AtomicInteger();
        system.applyBuff(ActiveBuff.builder(owner, "strength", 1200)
                .onExpire(ref -> { assertNull(ref); reverted.incrementAndGet(); }).build(), null);
        system.cancelBuff(owner, "strength");
        assertEquals(1, reverted.get());
    }

    @Test
    void aFailingRevertDoesNotLeaveTheBuffRegistered() {
        system.applyBuff(ActiveBuff.builder(owner, "resistance", 1200)
                .onExpire(ref -> { throw new IllegalStateException("test cleanup failure"); }).build(), null);
        assertDoesNotThrow(() -> system.cancelBuff(owner, "resistance"));
        assertFalse(system.hasBuff(owner, "resistance"));
    }

    @Test
    void aNaturalExpirationAlsoRunsTheRevert() {
        AtomicInteger reverted = new AtomicInteger();
        ActiveBuff buff = ActiveBuff.builder(owner, "weakness", 1)
                .onExpire(ref -> reverted.incrementAndGet()).build();
        assertFalse(buff.tick(null));
        assertEquals(1, reverted.get());
    }

    @Test
    void cancellationAndAnAlreadyRunningTickCannotRunRevertTwice() {
        AtomicInteger reverted = new AtomicInteger();
        ActiveBuff buff = ActiveBuff.builder(owner, "strength", 1)
                .onExpire(ref -> reverted.incrementAndGet()).build();
        system.applyBuff(buff, null);
        system.cancelBuff(owner, "strength");
        assertFalse(buff.tick(null));
        buff.expire(null);
        assertEquals(1, reverted.get());
    }
}
