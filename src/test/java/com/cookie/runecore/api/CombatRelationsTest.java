package com.cookie.runecore.api;

import com.hypixel.hytale.server.core.asset.type.attitude.Attitude;
import org.joml.Vector3d;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CombatRelationsTest {

    @Test
    void friendlyAndReveredAttitudesAreAllies() {
        assertTrue(CombatRelations.isAlliedAttitude(Attitude.FRIENDLY));
        assertTrue(CombatRelations.isAlliedAttitude(Attitude.REVERED));
        assertFalse(CombatRelations.isAlliedAttitude(Attitude.NEUTRAL));
        assertFalse(CombatRelations.isAlliedAttitude(Attitude.HOSTILE));
        assertFalse(CombatRelations.isAlliedAttitude(Attitude.IGNORE));
        assertFalse(CombatRelations.isAlliedAttitude(null));
    }

    @Test
    void arcPointsSpanBothEndpointsAndStayBounded() {
        Vector3d from = new Vector3d(0, 1, 0);
        Vector3d to = new Vector3d(10, 1, 0);
        List<Vector3d> points = SpellVisuals.sampleArcPoints(from, to, 1.0);
        assertTrue(points.size() >= 3);
        Vector3d first = points.get(0);
        Vector3d last = points.get(points.size() - 1);
        assertEquals(0.0, first.x, 1e-6);
        assertEquals(1.0, first.y, 1e-6);
        assertEquals(0.0, first.z, 1e-6);
        assertEquals(10.0, last.x, 1e-6);
        assertEquals(1.0, last.y, 1e-6);
        assertEquals(0.0, last.z, 1e-6);
        int bowed = 0;
        for (Vector3d point : points) {
            assertTrue(point.z >= -1.0 && point.z <= 1.0);
            if (Math.abs(point.z) > 1e-4) bowed++;
        }
        assertTrue(bowed > 0, "arc should bow off the straight line");
    }

    @Test
    void arcWithCoincidentPointsStillSpawnsOneMarker() {
        List<Vector3d> points = SpellVisuals.sampleArcPoints(
                new Vector3d(2, 3, 4), new Vector3d(2, 3, 4), 0.5);
        assertEquals(1, points.size());
    }
}
