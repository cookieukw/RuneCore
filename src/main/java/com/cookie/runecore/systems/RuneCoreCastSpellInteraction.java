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
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.data.AbilityAttributeBinding;
import com.hypixel.hytale.server.core.modules.projectile.component.ImpactModifiers;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.asset.type.entityeffect.config.EntityEffect;

import javax.annotation.Nonnull;
import java.util.function.Consumer;

/**
 * Casts a RuneCore spell from a native Hytale Ability core rune. Hytale's ability chain already
 * pays mana, checks cooldowns and folds support runes into an {@link ImpactModifiers} snapshot;
 * this interaction executes the RuneCore effects, forwards support on-hit effects and declares
 * real {@link AbilityAttributeBinding} bindings for the keywords carried by RuneCore core runes.
 * <p>
 * The codec fields {@code DamageAttribute}, {@code DurationAttribute} and
 * {@code AoeScaleAttribute} default to Hytale's standard {@code Damage}, {@code Duration} and
 * {@code AoeScale} names. Both the keyword auditor (through {@link #collectAbilityAttributes})
 * and the runtime modifier reads use these exact names, so support-rune modifiers keep applying.
 */
public class RuneCoreCastSpellInteraction extends SimpleInstantInteraction implements AbilityAttributeBinding {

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
                    .append(new KeyedCodec<String>("DamageAttribute", Codec.STRING),
                            (interaction, value) -> interaction.damageAttribute = value,
                            interaction -> interaction.damageAttribute)
                    .add()
                    .append(new KeyedCodec<String>("DurationAttribute", Codec.STRING),
                            (interaction, value) -> interaction.durationAttribute = value,
                            interaction -> interaction.durationAttribute)
                    .add()
                    .append(new KeyedCodec<String>("AoeScaleAttribute", Codec.STRING),
                            (interaction, value) -> interaction.aoeScaleAttribute = value,
                            interaction -> interaction.aoeScaleAttribute)
                    .add()
                    .build();

    public static final String DEFAULT_DAMAGE_ATTRIBUTE = AbilityAttributeBindings.DEFAULT_DAMAGE_ATTRIBUTE;
    public static final String DEFAULT_DURATION_ATTRIBUTE = AbilityAttributeBindings.DEFAULT_DURATION_ATTRIBUTE;
    public static final String DEFAULT_AOE_SCALE_ATTRIBUTE = AbilityAttributeBindings.DEFAULT_AOE_SCALE_ATTRIBUTE;

    private String spellId;
    private String damageAttribute = DEFAULT_DAMAGE_ATTRIBUTE;
    private String durationAttribute = DEFAULT_DURATION_ATTRIBUTE;
    private String aoeScaleAttribute = DEFAULT_AOE_SCALE_ATTRIBUTE;

    public RuneCoreCastSpellInteraction() {
        super();
    }

    public RuneCoreCastSpellInteraction(String id) {
        super(id);
    }

    @Override
    public void collectAbilityAttributes(Consumer<String> consumer) {
        for (String attribute : AbilityAttributeBindings.resolve(
                damageAttribute, durationAttribute, aoeScaleAttribute)) {
            AbilityAttributeBinding.collect(consumer, attribute);
        }
    }

    private static String attributeOrDefault(String value, String fallback) {
        return AbilityAttributeBindings.attributeOrDefault(value, fallback);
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
        if (!SpellHands.mainHandEmpty(store, casterRef)) {
            context.getState().state = InteractionState.Failed;
            return;
        }
        Spell spell = RuneCore.get().getSpell(spellId);
        if (spell == null) {
            if (playerRef != null) {
                playerRef.sendMessage(Message.translation("runecore.cast.unknown_spell")
                        .param("spell", spellId));
            }
            context.getState().state = InteractionState.Failed;
            return;
        }

        ImpactModifiers modifiers = null;
        try {
            modifiers = ImpactModifiers.resolve(context, casterRef, store);
        } catch (RuntimeException ignored) {
            // Fall back to base power if a native snapshot is unavailable.
        }

        float damageMultiplier = modifiers != null
                ? modifiers.getAttribute(attributeOrDefault(damageAttribute, DEFAULT_DAMAGE_ATTRIBUTE), 1f)
                : 1f;
        float durationMultiplier = modifiers != null
                ? modifiers.getAttribute(attributeOrDefault(durationAttribute, DEFAULT_DURATION_ATTRIBUTE), 1f)
                : 1f;
        float aoeScale = modifiers != null
                ? modifiers.getAttribute(attributeOrDefault(aoeScaleAttribute, DEFAULT_AOE_SCALE_ATTRIBUTE), 1f)
                : 1f;

        float range = spell.getRange();
        World world = store.getExternalData() != null ? store.getExternalData().getWorld() : null;
        CastContext ctx;
        Ref<EntityStore> targetRef;
        if (spell.getProjectileConfigId() != null) {
            // Projectile core runes can be cast at open air; the launch effect drives the hit
            // through the interaction CommandBuffer and the aimed target is only a fallback.
            targetRef = SpellTargeting.resolve(
                    casterRef, context.getTargetEntity(), range, store, false);
            ctx = new CastContext(playerRef, targetRef, world, Math.max(0.05, damageMultiplier));
            if (context.getCommandBuffer() != null) {
                ctx.metadata.put("commandBuffer", context.getCommandBuffer());
            }
        } else {
            targetRef = SpellTargeting.resolve(
                    casterRef, context.getTargetEntity(), range, store, spell.isSelfTargeted());
            if (targetRef == null) {
                if (playerRef != null) playerRef.sendMessage(Message.translation("runecore.cast.no_target"));
                context.getState().state = InteractionState.Failed;
                return;
            }
            ctx = new CastContext(playerRef, targetRef, world, Math.max(0.05, damageMultiplier));
            if (context.getCommandBuffer() != null) {
                ctx.metadata.put("commandBuffer", context.getCommandBuffer());
            }
        }
        ctx.metadata.put("nativeAbility", Boolean.TRUE);
        ctx.metadata.put("durationMultiplier", durationMultiplier);
        ctx.metadata.put("aoeScale", aoeScale);
        if (modifiers != null && modifiers.getElementalCauseId() != null) {
            ctx.metadata.put("elementalCause", modifiers.getElementalCauseId());
        }

        CastResult result = RuneCore.get().castSpellResult(spellId, ctx);
        if (!result.success()) {
            if (playerRef != null) playerRef.sendMessage(result.toMessage());
            context.getState().state = InteractionState.Failed;
            return;
        }

        // Support runes see their OnHitEffects applied to the struck target. RuneCore damage
        // currently goes through the stat map rather than a native Damage event, so this bridge
        // is what keeps the native support-rune contract working.
        if (targetRef != null && modifiers != null && modifiers.getOnHitEffectIds() != null) {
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
