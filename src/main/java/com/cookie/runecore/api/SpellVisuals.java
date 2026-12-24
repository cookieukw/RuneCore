package com.cookie.runecore.api;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.spatial.SpatialResource;
import com.hypixel.hytale.protocol.BlockMaterial;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.asset.type.particle.config.ParticleSystem;
import com.hypixel.hytale.server.core.universe.world.chunk.section.BlockSection;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.modules.entity.EntityModule;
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

    /**
     * Fallback lifetime for one-shot particle emitters whose asset has no {@code LifeSpan}.
     * The simple {@link ParticleUtil#spawnParticleEffect(String, Vector3d, Store)} overload sends
     * {@code maxDuration = 0}, which clients interpret as "life forever": every world-anchored
     * emitter (Aura_Heal, Lightning, Magic_Hit, ...) stayed on the ground/sky for the rest of the
     * session. Every RuneCore particle call therefore goes through the bounded overload below.
     */
    public static final float DEFAULT_PARTICLE_MAX_DURATION = 2.5f;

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

    /** Spawns a single bounded particle effect immediately. Caller must be on the world thread. */
    public static void spawnParticleNow(Store<EntityStore> store, String particleId, Vector3d position) {
        spawnParticleNow(store, particleId, position, -1f);
    }

    /**
     * Spawns a single particle effect immediately with an explicit emitter lifetime in seconds.
     * {@code maxDuration <= 0} derives a finite lifetime from the particle system asset (or the
     * safe fallback when the asset has none). Caller must be on the world thread.
     */
    public static void spawnParticleNow(Store<EntityStore> store, String particleId, Vector3d position,
                                        float maxDuration) {
        if (store == null || particleId == null || particleId.isBlank() || position == null) return;
        try {
            float duration = maxDuration > 0f ? maxDuration : finiteParticleDuration(particleId);
            List<Ref<EntityStore>> viewers = SpatialResource.getThreadLocalReferenceList();
            try {
                SpatialResource<Ref<EntityStore>, EntityStore> spatial = store.getResource(
                        EntityModule.get().getPlayerSpatialResourceType());
                if (spatial != null && spatial.getSpatialStructure() != null) {
                    spatial.getSpatialStructure().collect(position, 75.0, viewers);
                }
            } catch (RuntimeException | LinkageError ignored) {
                // Fall back to an empty viewer list rather than leaking the emitter.
            }
            ParticleUtil.spawnParticleEffect(particleId, position.x(), position.y(), position.z(),
                    0f, 0f, 0f, 1f, null, null, viewers, store, duration);
        } catch (RuntimeException | LinkageError ignored) {
            // Visual failures must never abort gameplay effects.
        }
    }

    /** Computes a finite emitter lifetime for a particle system id. */
    public static float finiteParticleDuration(String particleId) {
        if (particleId == null || particleId.isBlank()) return DEFAULT_PARTICLE_MAX_DURATION;
        try {
            ParticleSystem system = ParticleSystem.getAssetMap().getAsset(particleId);
            if (system == null) system = ParticleSystem.getAssetMap().getAsset("runecore:" + particleId);
            if (system != null && system.getLifeSpan() > 0f) {
                return Math.max(0.5f, Math.min(8.0f, system.getLifeSpan() + 0.25f));
            }
        } catch (RuntimeException | LinkageError ignored) {
            // Asset map unavailable; use the safe default.
        }
        return DEFAULT_PARTICLE_MAX_DURATION;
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

    // ── Safe teleport destinations ────────────────────────────────────────────

    /**
     * Finds a safe standing position near {@code desired} for a blink/portal.
     * <p>
     * A raw offset forward can land inside a hill or over the void; the player then sits
     * inside blocks or falls out of the world, which reads as the character model vanishing.
     * This scans the destination column (then nearby columns and finally positions toward
     * {@code origin}) for loaded solid ground with two passable blocks of headroom and never
     * drops more than a small distance below the origin. Falls back to the origin itself when
     * nothing safe is found, so the caster simply does not move.
     */
    public static Vector3d safeGroundDestination(World world, Vector3d origin, Vector3d desired) {
        if (origin == null) return desired;
        if (world == null || desired == null) return new Vector3d(origin);
        int minY = (int) Math.floor(origin.y) - 16;
        int startY = (int) Math.floor(Math.max(desired.y, origin.y) + 1.5);

        Vector3d direct = scanSafeColumn(world, desired.x, desired.z, startY, minY);
        if (direct != null) return direct;

        // Try adjacent columns around the desired point (radius 1 and 2) before giving ground.
        double[] radii = {1.0, 2.0};
        for (double radius : radii) {
            for (int i = 0; i < 8; i++) {
                double angle = (Math.PI * 2.0 * i) / 8.0;
                double x = desired.x + Math.cos(angle) * radius;
                double z = desired.z + Math.sin(angle) * radius;
                Vector3d candidate = scanSafeColumn(world, x, z, startY, minY);
                if (candidate != null) return candidate;
            }
        }

        // Last resort: step back along the path toward the origin (whose chunk is loaded).
        double[] fractions = {0.75, 0.5, 0.25};
        for (double fraction : fractions) {
            double x = origin.x + (desired.x - origin.x) * fraction;
            double z = origin.z + (desired.z - origin.z) * fraction;
            Vector3d candidate = scanSafeColumn(world, x, z, startY, minY);
            if (candidate != null) return candidate;
        }
        return new Vector3d(origin);
    }

    private static Vector3d scanSafeColumn(World world, double x, double z, int startY, int minY) {
        int bx = (int) Math.floor(x);
        int bz = (int) Math.floor(z);
        for (int y = startY; y >= minY; y--) {
            BlockType ground = blockAt(world, bx, y, bz);
            BlockType feet = blockAt(world, bx, y + 1, bz);
            BlockType head = blockAt(world, bx, y + 2, bz);
            if (ground == null || feet == null || head == null) {
                // Unloaded chunk/section: never teleport into unknown terrain.
                continue;
            }
            if (isSolid(ground) && !isSolid(feet) && !isSolid(head)) {
                return new Vector3d(bx + 0.5, y + 1.0, bz + 0.5);
            }
        }
        return null;
    }

    private static BlockType blockAt(World world, int x, int y, int z) {
        try {
            ChunkStore chunkStore = world.getChunkStore();
            if (chunkStore == null) return null;
            Ref<ChunkStore> sectionRef = chunkStore.getChunkSectionReferenceAtBlock(x, y, z);
            if (sectionRef == null || !sectionRef.isValid()) return null;
            Store<ChunkStore> sectionStore = sectionRef.getStore();
            if (sectionStore == null) return null;
            BlockSection section = sectionStore.getComponent(sectionRef, BlockSection.getComponentType());
            if (section == null) return null;
            int blockId = section.get(x, y, z);
            if (blockId == 0) return BlockType.EMPTY;
            BlockType type = BlockType.getAssetMap().getAsset(blockId);
            return type == null ? BlockType.EMPTY : type;
        } catch (RuntimeException | LinkageError ignored) {
            return null;
        }
    }

    private static boolean isSolid(BlockType type) {
        return type != null && type.getMaterial() == BlockMaterial.Solid;
    }

}
