package com.cookie.runecore.systems;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.EntityEventSystem;
import com.hypixel.hytale.server.core.asset.type.entityeffect.config.EntityEffect;
import com.hypixel.hytale.server.core.entity.effect.EffectControllerComponent;
import com.hypixel.hytale.server.core.event.events.ecs.DamageBlockEvent;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;

/** Scales real block damage without changing movement, stamina or global tool assets. */
public final class MiningEffectSystem extends EntityEventSystem<EntityStore, DamageBlockEvent> {

    public static final float HASTE_MULTIPLIER = 1.5f;
    public static final float FATIGUE_MULTIPLIER = 0.3f;

    public MiningEffectSystem() {
        super(DamageBlockEvent.class);
    }

    @Nonnull
    @Override
    public Query<EntityStore> getQuery() {
        return EffectControllerComponent.getComponentType();
    }

    @Override
    public void handle(int index, @Nonnull ArchetypeChunk<EntityStore> chunk,
                       @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer,
                       @Nonnull DamageBlockEvent event) {
        if (event.isCancelled()) return;
        EffectControllerComponent controller = chunk.getComponent(index, EffectControllerComponent.getComponentType());
        if (controller == null) return;
        applyMiningDamage(event, hasEffect(controller, "Haste"), hasEffect(controller, "Mining_Fatigue"));
    }

    private static boolean hasEffect(EffectControllerComponent controller, String id) {
        int index = EntityEffect.getAssetMap().getIndex(id);
        if (index >= 0 && controller.hasEffect(index)) return true;
        index = EntityEffect.getAssetMap().getIndex("runecore:" + id);
        return index >= 0 && controller.hasEffect(index);
    }

    static void applyMiningDamage(DamageBlockEvent event, boolean haste, boolean fatigue) {
        if (event.isCancelled() || (!haste && !fatigue)) return;
        float damage = event.getDamage();
        // Do not turn zero-damage/wrong-tool hits into successful mining, or propagate NaN/overflow.
        if (!Float.isFinite(damage) || damage <= 0f) return;
        float multiplier = (haste ? HASTE_MULTIPLIER : 1f) * (fatigue ? FATIGUE_MULTIPLIER : 1f);
        float result = damage * multiplier;
        if (Float.isFinite(result)) event.setDamage(result);
    }
}
