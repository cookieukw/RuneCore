package com.cookie.runecore.systems;

import com.cookie.runecore.api.CastContext;
import com.cookie.runecore.api.CastResult;
import com.cookie.runecore.api.EffectHelper;
import com.cookie.runecore.api.Spell;
import com.cookie.runecore.api.SpellTargeting;
import com.cookie.runecore.system.RuneCore;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.InteractionState;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.SimpleInstantInteraction;
import com.hypixel.hytale.server.core.modules.projectile.component.ImpactModifiers;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.asset.type.entityeffect.config.EntityEffect;

import javax.annotation.Nonnull;

/**
 * Casts a RuneCore spell from a native Hytale Ability core rune. Hytale's ability chain already
 * pays mana, checks cooldowns and folds support runes into an {@link ImpactModifiers} snapshot;
 * this interaction only executes the RuneCore effects and forwards support on-hit effects.
 */
public class RuneCoreCastSpellInteraction extends SimpleInstantInteraction {

    public static final BuilderCodec<RuneCoreCastSpellInteraction> CODEC =
            BuilderCodec.builder(
                    RuneCoreCastSpellInteraction.class,
                    RuneCoreCastSpellInteraction::new,
                    SimpleInstantInteraction.CODEC
            )
                    .append(new KeyedCodec<String>("SpellId", Codec.STRING),
                            (interaction, value) -> interaction.spellId = value,
                            interaction -> interaction.spellId)
                    .add()
                    .build();

    private String spellId;

    public RuneCoreCastSpellInteraction() {
        super();
    }

    public RuneCoreCastSpellInteraction(String id) {
        super(id);
    }

    @Override
    protected void firstRun(@Nonnull InteractionType type,
                            @Nonnull InteractionContext context,
                            @Nonnull CooldownHandler cooldownHandler) {
        Ref<EntityStore> casterRef = context.getEntity();
        if (casterRef == null || !casterRef.isValid() || spellId == null) {
            context.getState().state = InteractionState.Failed;
            return;
        }

        Store<EntityStore> store = casterRef.getStore();
        if (store == null) {
            context.getState().state = InteractionState.Failed;
            return;
        }

        PlayerRef playerRef = store.getComponent(casterRef, PlayerRef.getComponentType());
        Spell spell = RuneCore.get().getSpell(spellId);
        if (spell == null) {
            if (playerRef != null) playerRef.sendMessage(Message.raw("[RuneCore] Unknown rune spell: " + spellId));
            context.getState().state = InteractionState.Failed;
            return;
        }

        float range = spell instanceof com.cookie.runemagic.CombatSpell combat
                ? combat.getRange()
                : SpellTargeting.DEFAULT_RANGE;
        Ref<EntityStore> targetRef = SpellTargeting.resolve(
                casterRef, context.getTargetEntity(), range, store, spell.isSelfTargeted());
        if (targetRef == null) {
            if (playerRef != null) playerRef.sendMessage(Message.raw("[RuneCore] No target in sight."));
            context.getState().state = InteractionState.Failed;
            return;
        }

        ImpactModifiers modifiers = null;
        try {
            modifiers = ImpactModifiers.resolve(context, casterRef, store);
        } catch (RuntimeException ignored) {
            // Fall back to base power if a native snapshot is unavailable.
        }

        float damageMultiplier = modifiers != null ? modifiers.getAttribute("Damage", 1f) : 1f;
        float durationMultiplier = modifiers != null ? modifiers.getAttribute("Duration", 1f) : 1f;
        float aoeScale = modifiers != null ? modifiers.getAttribute("AoeScale", 1f) : 1f;

        World world = store.getExternalData() != null ? store.getExternalData().getWorld() : null;
        CastContext ctx = new CastContext(playerRef, targetRef, world, Math.max(0.05, damageMultiplier));
        ctx.metadata.put("nativeAbility", Boolean.TRUE);
        ctx.metadata.put("durationMultiplier", durationMultiplier);
        ctx.metadata.put("aoeScale", aoeScale);
        if (modifiers != null && modifiers.getElementalCauseId() != null) {
            ctx.metadata.put("elementalCause", modifiers.getElementalCauseId());
        }

        CastResult result = RuneCore.get().castSpellResult(spellId, ctx);
        if (!result.success()) {
            if (playerRef != null) playerRef.sendMessage(Message.raw("[RuneCore] " + result.message()));
            context.getState().state = InteractionState.Failed;
            return;
        }

        // Support runes see their OnHitEffects applied to the struck target. RuneCore damage
        // currently goes through the stat map rather than a native Damage event, so this bridge
        // is what keeps the native support-rune contract working.
        if (modifiers != null && modifiers.getOnHitEffectIds() != null) {
            for (String effectId : modifiers.getOnHitEffectIds()) {
                if (effectId == null || effectId.isBlank()) continue;
                float baseDuration = 5f;
                EntityEffect effect = EntityEffect.getAssetMap().getAsset(effectId);
                if (effect != null && effect.getDuration() > 0f) baseDuration = effect.getDuration();
                EffectHelper.applyVisualEffect(targetRef, effectId, Math.max(0.05f, baseDuration * durationMultiplier));
            }
        }
    }
}
