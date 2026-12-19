package com.cookie.runecore.api;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.asset.type.attitude.Attitude;
import com.hypixel.hytale.server.core.entity.UUIDComponent;
import com.hypixel.hytale.server.core.entity.group.EntityGroup;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.npc.components.NPCOwner;
import com.hypixel.hytale.server.npc.role.support.WorldSupport;

import java.util.UUID;

/**
 * Party/ally checks used by area spells, chain lightning jumps and world magic.
 * <p>
 * Hytale exposes several independent notions of "friend": players are treated as allies of
 * each other for friendly-fire filtering, NPCs owned by the caster ({@link NPCOwner}) are allies,
 * entities in the same {@link EntityGroup} are allies, and NPCs whose attitude to the caster is
 * {@link Attitude#FRIENDLY} or {@link Attitude#REVERED} are allies. All component reads are
 * defensive because entities in the world are heterogeneous (players, NPCs, items, projectiles).
 */
public final class CombatRelations {

    private CombatRelations() {}

    /** Pure attitude rule, exposed for tests and other combat systems. */
    public static boolean isAlliedAttitude(Attitude attitude) {
        return attitude == Attitude.FRIENDLY || attitude == Attitude.REVERED;
    }

    /**
     * @return true when {@code targetRef} should be treated as an ally of {@code casterRef}
     *         (or is the caster itself) and must be skipped by hostile area effects.
     */
    public static boolean isAlly(Ref<EntityStore> casterRef, Ref<EntityStore> targetRef,
                                 Store<EntityStore> store) {
        if (casterRef == null || targetRef == null || !casterRef.isValid() || !targetRef.isValid()) {
            return false;
        }
        if (casterRef.equals(targetRef)) return true;
        if (store == null) return false;

        PlayerRef casterPlayer = store.getComponent(casterRef, PlayerRef.getComponentType());
        PlayerRef targetPlayer = store.getComponent(targetRef, PlayerRef.getComponentType());

        // Players do not friendly-fire each other with RuneCore area spells and chains.
        if (casterPlayer != null && targetPlayer != null) return true;

        UUID casterUuid = casterPlayer != null ? casterPlayer.getUuid() : uuidOf(casterRef, store);
        if (targetPlayer == null) {
            UUID targetOwner = ownerOf(targetRef, store);
            if (targetOwner != null && casterUuid != null && targetOwner.equals(casterUuid)) {
                return true;
            }
        }

        if (shareEntityGroup(casterRef, targetRef, store)) return true;

        Attitude targetAttitude = attitudeToward(targetRef, casterRef, store);
        if (isAlliedAttitude(targetAttitude)) return true;

        Attitude casterAttitude = attitudeToward(casterRef, targetRef, store);
        return isAlliedAttitude(casterAttitude);
    }

    private static UUID uuidOf(Ref<EntityStore> ref, Store<EntityStore> store) {
        try {
            UUIDComponent component = store.getComponent(ref, UUIDComponent.getComponentType());
            return component != null ? component.getUuid() : null;
        } catch (RuntimeException | LinkageError ignored) {
            return null;
        }
    }

    private static UUID ownerOf(Ref<EntityStore> ref, Store<EntityStore> store) {
        try {
            NPCOwner owner = store.getComponent(ref, NPCOwner.getComponentType());
            return owner != null ? owner.getOwner() : null;
        } catch (RuntimeException | LinkageError ignored) {
            return null;
        }
    }

    private static boolean shareEntityGroup(Ref<EntityStore> casterRef, Ref<EntityStore> targetRef,
                                            Store<EntityStore> store) {
        try {
            EntityGroup casterGroup = store.getComponent(casterRef, EntityGroup.getComponentType());
            if (casterGroup != null && !casterGroup.isDissolved() && casterGroup.isMember(targetRef)) {
                return true;
            }
            EntityGroup targetGroup = store.getComponent(targetRef, EntityGroup.getComponentType());
            return targetGroup != null && !targetGroup.isDissolved() && targetGroup.isMember(casterRef);
        } catch (RuntimeException | LinkageError ignored) {
            return false;
        }
    }

    private static Attitude attitudeToward(Ref<EntityStore> observerRef, Ref<EntityStore> otherRef,
                                           Store<EntityStore> store) {
        try {
            WorldSupport support = WorldSupport.get(observerRef, store);
            return support != null ? support.getAttitude(observerRef, otherRef, store) : null;
        } catch (RuntimeException | LinkageError ignored) {
            return null;
        }
    }
}
