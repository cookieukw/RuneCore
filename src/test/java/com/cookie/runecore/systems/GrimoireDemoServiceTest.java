package com.cookie.runecore.systems;

import com.cookie.runecore.api.CastContext;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GrimoireDemoServiceTest {

    @Test
    void enforcesOneActiveCyclePerPlayerAndCleanStop() {
        UUID playerId = UUID.randomUUID();
        GrimoireDemoService service = GrimoireDemoService.getInstance();
        List<String> spells = List.of("fireball", "toxic_bolt", "mend");

        assertEquals(GrimoireDemoService.StartResult.NO_SPELLS,
                service.start(playerId, null, null, List.of()));
        assertEquals(GrimoireDemoService.StartResult.STARTED,
                service.start(playerId, null, null, spells));
        assertEquals(GrimoireDemoService.StartResult.ALREADY_ACTIVE,
                service.start(playerId, null, null, spells));
        assertTrue(service.isActive(playerId));
        assertEquals("fireball", service.currentSpellId(playerId));
        assertEquals(new GrimoireDemoService.HudView("fireball", 1, 3), service.hudView(playerId));

        assertTrue(service.stop(playerId));
        assertFalse(service.stop(playerId));
        assertFalse(service.isActive(playerId));
        assertNull(service.currentSpellId(playerId));
        assertNull(service.hudView(playerId));
    }

    @Test
    void beginCastFlagsContextAndConsumesPerSpellDemoBudget() {
        UUID playerId = UUID.randomUUID();
        GrimoireDemoService service = GrimoireDemoService.getInstance();
        assertEquals(GrimoireDemoService.StartResult.STARTED,
                service.start(playerId, null, null, List.of("fireball")));
        try {
            for (int i = 0; i < 4; i++) {
                CastContext ctx = new CastContext(null, null, null, 1.0);
                assertTrue(service.beginCast(playerId, ctx), "demo cast " + i);
                assertEquals(Boolean.TRUE, ctx.metadata.get("demoCast"));
                assertNotNull(ctx.metadata.get("demoEntitySink"));
                assertEquals(i + 1, service.snapshot(playerId).casts());
            }
            CastContext fifth = new CastContext(null, null, null, 1.0);
            assertFalse(service.beginCast(playerId, fifth));
            assertNull(fifth.metadata.get("demoCast"));

            service.rollbackCast(playerId);
            assertEquals(3, service.snapshot(playerId).casts());
            assertTrue(service.beginCast(playerId, new CastContext(null, null, null, 1.0)));
        } finally {
            service.stop(playerId);
        }
    }

    @Test
    void disconnectedOrStoppedDemoNoLongerResolvesSpells() {
        UUID playerId = UUID.randomUUID();
        GrimoireDemoService service = GrimoireDemoService.getInstance();
        assertEquals(GrimoireDemoService.StartResult.STARTED,
                service.start(playerId, null, null, List.of("fireball", "mend")));
        service.handleDisconnect(playerId);
        assertNull(service.currentSpellId(playerId));
        assertFalse(service.beginCast(playerId, new CastContext(null, null, null, 1.0)));
    }
}
