package com.cookie.runecore.api;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.universe.world.ParticleUtil;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.List;

/**
 * Small world-space visual helpers used by RuneCore spells, chain arcs and altar rituals.
 * <p>
 * Particle ids are Hytale primitive particle system ids (the asset file name without extension,
 * for example {@code Lightning} or {@code Example_Tornado}).
 */
public final class SpellVisuals {

    /** One visible chain-lightning segment; jumps use a distinct arcing style. */
    public record ArcPath(Vector3d from, Vector3d to, boolean jump) {}

    private SpellVisuals() {}

    /**
     * Plans visible chain-lightning arcs: always caster->primary when the caster position is
     * available, then primary->jump1->jump2 for every secondary target.
     */
    public static List<ArcPath> planChainArcs(Vector3d caster, Vector3d primary, List<Vector3d> jumps) {
        List<ArcPath> arcs = new ArrayList<>();
        if (primary == null) return arcs;
        if (caster != null) arcs.add(new ArcPath(new Vector3d(caster), new Vector3d(primary), false));
        Vector3d previous = new Vector3d(primary);
        if (jumps != null) {
            for (Vector3d jump : jumps) {
                if (jump == null) continue;
                arcs.add(new ArcPath(new Vector3d(previous), new Vector3d(jump), true));
                previous = new Vector3d(jump);
            }
        }
        return arcs;
    }

    /** Current position of an entity, or null when the ref/transform is unavailable. */
    public static Vector3d positionOf(Ref<EntityStore> ref, Store<EntityStore> store) {
        if (ref == null || !ref.isValid() || store == null) return null;
        try {
            TransformComponent transform = store.getComponent(ref, TransformComponent.getComponentType());
            if (transform == null) return null;
            Vector3d position = transform.getPosition();
            return position == null ? null : new Vector3d(position);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    /** Spawns a single particle effect immediately. Caller must be on the world thread. */
    public static void spawnParticleNow(Store<EntityStore> store, String particleId, Vector3d position) {
        if (store == null || particleId == null || particleId.isBlank() || position == null) return;
        try {
            ParticleUtil.spawnParticleEffect(particleId, position, store);
        } catch (RuntimeException ignored) {
            // Visual failures must never abort gameplay effects.
        }
    }

    /** Spawns a particle effect on the world thread. */
    public static void spawnParticle(World world, Store<EntityStore> store, String particleId, Vector3d position) {
        if (world == null || store == null || particleId == null || position == null) return;
        Vector3d copy = new Vector3d(position);
        world.execute(() -> spawnParticleNow(store, particleId, copy));
    }

    /**
     * Builds a short visible arc between two world positions. The points are evenly spaced
     * (about one every {@code spacing} blocks, capped) and bowed sideways by a deterministic
     * sine wave so the chain reads as a crackling lightning line instead of a straight row.
     */
    public static List<Vector3d> sampleArcPoints(Vector3d from, Vector3d to, double spacing) {
        List<Vector3d> points = new ArrayList<>();
        if (from == null || to == null) return points;
        double dx = to.x - from.x;
        double dy = to.y - from.y;
        double dz = to.z - from.z;
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < 1.0e-6) {
            points.add(new Vector3d(from));
            return points;
        }
        double safeSpacing = spacing <= 0.05 ? 1.0 : spacing;
        int segments = (int) Math.ceil(length / safeSpacing);
        segments = Math.max(2, Math.min(segments, 32));
        double mag = 0.22 + Math.min(0.35, length * 0.03);
        // Perpendicular horizontal vector.
        double px = -dz;
        double pz = dx;
        double horizontal = Math.sqrt(px * px + pz * pz);
        if (horizontal < 1.0e-6) {
            px = 1.0;
            pz = 0.0;
            horizontal = 1.0;
        }
        px /= horizontal;
        pz /= horizontal;
        for (int i = 0; i <= segments; i++) {
            double t = (double) i / segments;
            double bow = Math.sin(t * Math.PI * 3.0) * mag;
            double x = from.x + dx * t + px * bow;
            double y = from.y + dy * t + Math.sin(t * Math.PI) * 0.12;
            double z = from.z + dz * t + pz * bow;
            points.add(new Vector3d(x, y, z));
        }
        return points;
    }

    /** Spawns arc particles along a line. Caller must be on the world thread. */
    public static void spawnArcNow(Store<EntityStore> store, Vector3d from, Vector3d to,
                                   String particleId, double spacing) {
        for (Vector3d point : sampleArcPoints(from, to, spacing)) {
            spawnParticleNow(store, particleId, point);
        }
    }

    /** Schedules an arc on the world thread. */
    public static void spawnArc(World world, Store<EntityStore> store, Vector3d from, Vector3d to,
                                String particleId, double spacing) {
        if (world == null || store == null || from == null || to == null) return;
        Vector3d start = new Vector3d(from);
        Vector3d end = new Vector3d(to);
        world.execute(() -> spawnArcNow(store, start, end, particleId, spacing));
    }

    /** Spawns a horizontal ring of particles around {@code center}. Caller must be on the world thread. */
    public static void spawnRingNow(Store<EntityStore> store, Vector3d center, String particleId,
                                    double radius, int points) {
        if (center == null || radius <= 0) return;
        int count = Math.max(4, Math.min(points, 48));
        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2.0 * i) / count;
            Vector3d position = new Vector3d(
                    center.x + Math.cos(angle) * radius,
                    center.y + 0.15,
                    center.z + Math.sin(angle) * radius);
            spawnParticleNow(store, particleId, position);
        }
    }

    public static void spawnRing(World world, Store<EntityStore> store, Vector3d center, String particleId,
                                 double radius, int points) {
        if (world == null || store == null || center == null) return;
        Vector3d copy = new Vector3d(center);
        world.execute(() -> spawnRingNow(store, copy, particleId, radius, points));
    }
}
