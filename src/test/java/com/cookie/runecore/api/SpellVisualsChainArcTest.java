package com.cookie.runecore.api;

import org.joml.Vector3d;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpellVisualsChainArcTest {

    @Test
    void singleTargetGetsCasterToTargetArc() {
        Vector3d caster = new Vector3d(0, 1, 0);
        Vector3d target = new Vector3d(0, 1, 6);
        List<SpellVisuals.ArcPath> arcs = SpellVisuals.planChainArcs(caster, target, List.of());
        assertEquals(1, arcs.size());
        assertEquals(caster, arcs.get(0).from());
        assertEquals(target, arcs.get(0).to());
        assertFalse(arcs.get(0).jump());
    }

    @Test
    void jumpsAreSeparatePrimaryToJumpSegments() {
        Vector3d caster = new Vector3d(0, 1, 0);
        Vector3d primary = new Vector3d(0, 1, 6);
        Vector3d jump1 = new Vector3d(2, 1, 7);
        Vector3d jump2 = new Vector3d(4, 1, 9);
        List<SpellVisuals.ArcPath> arcs = SpellVisuals.planChainArcs(caster, primary, List.of(jump1, jump2));
        assertEquals(3, arcs.size());
        assertEquals(primary, arcs.get(1).from());
        assertEquals(jump1, arcs.get(1).to());
        assertEquals(jump1, arcs.get(2).from());
        assertEquals(jump2, arcs.get(2).to());
        assertTrue(arcs.get(1).jump());
        assertTrue(arcs.get(2).jump());
    }

    @Test
    void arcHasVisibleIntermediatePoints() {
        List<Vector3d> points = SpellVisuals.sampleArcPoints(
                new Vector3d(0, 1, 0), new Vector3d(0, 1, 6), 0.55);
        assertTrue(points.size() >= 8);
        assertTrue(points.size() <= 32);
    }
}
