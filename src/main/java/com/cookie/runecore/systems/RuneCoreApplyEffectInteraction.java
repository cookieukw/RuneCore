package com.cookie.runecore.systems;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.InteractionState;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.server.core.asset.type.entityeffect.config.EntityEffect;
import com.hypixel.hytale.server.core.asset.type.entityeffect.config.OverlapBehavior;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.entity.effect.EffectControllerComponent;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.SimpleInstantInteraction;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;

/**
 * Native projectile interactions (such as ApplyEffect) silently return when the hit entity has no
 * EffectControllerComponent, which makes poison/corruption DoTs disappear on NPCs and other
 * controller-less targets. This interaction ensures the controller exists before applying the
 * RuneCore status effect on the world thread, without changing the status asset itself.
 */
public class RuneCoreApplyEffectInteraction extends SimpleInstantInteraction {

    public static final BuilderCodec<RuneCoreApplyEffectInteraction> CODEC =
            BuilderCodec.builder(
                    RuneCoreApplyEffectInteraction.class,
                    RuneCoreApplyEffectInteraction::new,
                    SimpleInstantInteraction.CODEC
            )
                    .append(new KeyedCodec<String>("EffectId", Codec.STRING),
                            (interaction, value) -> interaction.effectId = value,
                            interaction -> interaction.effectId)
                    .add()
                    .append(new KeyedCodec<Float>("Duration", Codec.FLOAT),
                            (interaction, value) -> interaction.duration = value == null ? 0f : value,
                            interaction -> interaction.duration)
                    .add()
                    .build();

    private String effectId;
    private float duration;

    public RuneCoreApplyEffectInteraction() {
        super();
    }

    public RuneCoreApplyEffectInteraction(String id) {
        super(id);
    }

    public String getEffectId() {
        return effectId;
    }

    public float getDuration() {
        return duration;
    }

    @Override
    protected void firstRun(@Nonnull InteractionType type,
                            @Nonnull InteractionContext context,
                            @Nonnull CooldownHandler cooldownHandler) {
        if (effectId == null || effectId.isBlank()) return;
        Ref<EntityStore> targetRef = context.getTargetEntity();
        if (targetRef == null || !targetRef.isValid()) return;
        Ref<EntityStore> ownerRef = context.getOwningEntity();
        if (ownerRef != null && ownerRef.equals(targetRef)) {
            // Projectile hit effects are meant for the struck entity only. Never let a
            // server-owned projectile (or a point-blank hit) apply its burn/poison back to
            // the caster.
            return;
        }
        Store<EntityStore> store = targetRef.getStore();
        if (store == null) return;
        World world = store.getExternalData() != null ? store.getExternalData().getWorld() : null;
        if (world == null) {
            context.getState().state = InteractionState.Failed;
            return;
        }
        String id = effectId;
        float requestedDuration = duration;
        world.execute(() -> applyToTarget(targetRef, store, id, requestedDuration));
    }

    static void applyToTarget(Ref<EntityStore> targetRef, Store<EntityStore> store,
                              String effectId, float requestedDuration) {
        if (targetRef == null || !targetRef.isValid() || store == null) return;
        EntityEffect effect = EntityEffect.getAssetMap().getAsset(effectId);
        int index = EntityEffect.getAssetMap().getIndex(effectId);
        if (effect == null || index < 0) {
            String namespaced = "runecore:" + effectId;
            effect = EntityEffect.getAssetMap().getAsset(namespaced);
            index = EntityEffect.getAssetMap().getIndex(namespaced);
        }
        if (effect == null || index < 0) return;

        EffectControllerComponent controller =
                store.getComponent(targetRef, EffectControllerComponent.getComponentType());
        if (controller == null) {
            controller = new EffectControllerComponent();
            store.putComponent(targetRef, EffectControllerComponent.getComponentType(), controller);
        }
        if (requestedDuration > 0f) {
            controller.addEffect(targetRef, index, effect, requestedDuration,
                    OverlapBehavior.OVERWRITE, store);
        } else {
            controller.addEffect(targetRef, index, effect, store);
        }
    }
}
