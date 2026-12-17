package com.cookie.runecore.api;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.TargetUtil;

/**
 * Small shared target-resolution helper for spells cast from grimoires, commands and abilities.
 */
public final class SpellTargeting {

    public static final float DEFAULT_RANGE = 20.0f;

    private SpellTargeting() {}

    /**
     * Returns the caster for self-targeted spells, or the requested/aimed entity for offensive
     * spells. Never returns the caster as a fallback target for an offensive spell.
     */
    public static Ref<EntityStore> resolve(Ref<EntityStore> casterRef,
                                           Ref<EntityStore> requested,
                                           float range,
                                           Store<EntityStore> store,
                                           boolean selfTargeted) {
        if (casterRef == null || !casterRef.isValid()) return null;
        if (selfTargeted) return casterRef;

        if (requested != null && requested.isValid() && !requested.equals(casterRef)) {
            return requested;
        }

        try {
            Ref<EntityStore> lookedAt = TargetUtil.getTargetEntity(casterRef, range, store);
            if (lookedAt != null && lookedAt.isValid() && !lookedAt.equals(casterRef)) {
                return lookedAt;
            }
        } catch (RuntimeException ignored) {
            // Raycast can fail while chunks/entities are loading; treat it as "no target".
        }
        return null;
    }
}
