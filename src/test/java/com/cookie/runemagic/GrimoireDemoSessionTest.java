package com.cookie.runemagic;

import com.cookie.runecore.content.CoreSpells;
import com.cookie.runecore.system.RuneCore;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GrimoireDemoSessionTest {

    @BeforeAll
    static void registerSpells() {
        CoreSpells.init();
    }

    @Test
    void cyclesAll25GrimoireSpellsInOrderAtOneSecondEach() {
        List<String> spells = RuneCore.get().getGrimoireSpells("runecore_grimoire");
        assertEquals(25, spells.size());
        GrimoireDemoSession session = new GrimoireDemoSession(spells);

        for (int i = 0; i < spells.size(); i++) {
            assertEquals(spells.get(i), session.currentSpellId(), "spell order at " + i);
            assertEquals(i + 1, session.spellNumber());
            assertEquals(25, session.totalSpells());
            assertEquals(20, session.remainingTicksInSpell());
            assertTrue(session.tryConsumeCast());

            for (int tick = 1; tick < GrimoireDemoSession.TICKS_PER_SPELL; tick++) {
                assertFalse(session.tick(), "no transition before 20 ticks");
                assertEquals(spells.get(i), session.currentSpellId());
            }
            assertTrue(session.tick(), "transition at exactly 20 ticks");
        }

        assertTrue(session.isFinished());
        assertNull(session.currentSpellId());
        assertEquals(25, session.totalCasts());
        assertFalse(session.tick());
        assertFalse(session.tryConsumeCast());
    }

    @Test
    void phaseCastBudgetResetsPerSpellAndRollbackReleasesReservation() {
        GrimoireDemoSession session = new GrimoireDemoSession(List.of("a", "b"));

        for (int i = 0; i < GrimoireDemoSession.MAX_CASTS_PER_SPELL; i++) {
            assertTrue(session.tryConsumeCast(), "cast " + i);
        }
        assertEquals(GrimoireDemoSession.MAX_CASTS_PER_SPELL, session.castsThisSpell());
        assertFalse(session.tryConsumeCast());
        assertEquals(GrimoireDemoSession.MAX_CASTS_PER_SPELL, session.totalCasts());

        session.rollbackCast();
        assertEquals(3, session.castsThisSpell());
        assertTrue(session.tryConsumeCast());
        assertEquals(4, session.castsThisSpell());

        for (int i = 0; i < GrimoireDemoSession.TICKS_PER_SPELL; i++) session.tick();
        assertEquals("b", session.currentSpellId());
        assertEquals(0, session.castsThisSpell());
        assertTrue(session.canCast(), "new spell phase resets the cast budget");
        assertEquals(GrimoireDemoSession.MAX_CASTS_PER_SPELL, session.totalCasts());
        assertEquals(1, session.remainingSecondsInSpell());
    }

    @Test
    void emptySpellListsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new GrimoireDemoSession(List.of()));
        assertThrows(IllegalArgumentException.class, () -> new GrimoireDemoSession(null));
    }
}
