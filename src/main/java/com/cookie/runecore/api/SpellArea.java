package com.cookie.runecore.api;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.TargetUtil;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Shared world-space query helpers for area spells and altar rituals. All queries filter out
 * the caster and allies through {@link CombatRelations}, and sort victims nearest-first.
 */
public final class SpellArea {

    private SpellArea() {}

    public static List<Ref<EntityStore>> enemiesInSphere(Ref<EntityStore> casterRef, Vector3d center,
                                                         double radius, int maxTargets,
                                                         Store<EntityStore> store) {
        return enemiesInSphere(casterRef, center, radius, maxTargets, store, Set.of());
    }

    public static List<Ref<EntityStore>> enemiesInSphere(Ref<EntityStore> casterRef, Vector3d center,
                                                         double radius, int maxTargets,
                                                         Store<EntityStore> store,
                                                         Set<Ref<EntityStore>> excluded) {
        List<Ref<EntityStore>> result = new ArrayList<>();
        if (center == null || store == null || radius <= 0 || maxTargets <= 0) return result;
        List<Ref<EntityStore>> candidates;
        try {
            candidates = TargetUtil.getTargetableEntitiesInSphere(center, radius, casterRef, store);
        } catch (RuntimeException ignored) {
            return result;
        }
        Set<Ref<EntityStore>> skip = excluded == null ? Set.of() : new HashSet<>(excluded);
        List<Ref<EntityStore>> filtered = new ArrayList<>();
        for (Ref<EntityStore> ref : candidates) {
            if (ref == null || !ref.isValid()) continue;
            if (ref.equals(casterRef) || skip.contains(ref)) continue;
            if (CombatRelations.isAlly(casterRef, ref, store)) continue;
            filtered.add(ref);
        }
        filtered.sort(Comparator.comparingDouble(ref -> distanceSquared(ref, center, store)));
        for (Ref<EntityStore> ref : filtered) {
            if (result.size() >= maxTargets) break;
            result.add(ref);
        }
        return result;
    }

    /** Nearby entities that count as allies (including the caster when in range), nearest first. */
    public static List<Ref<EntityStore>> alliesInSphere(Ref<EntityStore> casterRef, Vector3d center,
                                                        double radius, int maxAllies,
                                                        Store<EntityStore> store) {
        List<Ref<EntityStore>> result = new ArrayList<>();
        if (center == null || store == null || radius <= 0 || maxAllies <= 0) return result;
        List<Ref<EntityStore>> candidates;
        try {
            candidates = TargetUtil.getAllEntitiesInSphere(center, radius, store);
        } catch (RuntimeException ignored) {
            return result;
        }
        List<Ref<EntityStore>> filtered = new ArrayList<>();
        for (Ref<EntityStore> ref : candidates) {
            if (ref == null || !ref.isValid()) continue;
            if (!ref.equals(casterRef) && !CombatRelations.isAlly(casterRef, ref, store)) continue;
            // Only entities with a transform are real world actors (skip item/effect entities without position).
            if (store.getComponent(ref, TransformComponent.getComponentType()) == null) continue;
            filtered.add(ref);
        }
        filtered.sort(Comparator.comparingDouble(ref -> distanceSquared(ref, center, store)));
        for (Ref<EntityStore> ref : filtered) {
            if (result.size() >= maxAllies) break;
            result.add(ref);
        }
        return result;
    }

    public static double distanceSquared(Ref<EntityStore> ref, Vector3d center, Store<EntityStore> store) {
        Vector3d pos = SpellVisuals.positionOf(ref, store);
        if (pos == null) return Double.MAX_VALUE;
        double dx = pos.x - center.x;
        double dy = pos.y - center.y;
        double dz = pos.z - center.z;
        return dx * dx + dy * dy + dz * dz;
    }
}
