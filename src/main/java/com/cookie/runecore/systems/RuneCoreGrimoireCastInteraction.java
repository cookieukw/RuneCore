package com.cookie.runecore.systems;

import com.cookie.runecore.api.CastContext;
import com.cookie.runecore.api.CastResult;
import com.cookie.runecore.api.PlayerDataComponent;
import com.cookie.runecore.api.Spell;
import com.cookie.runecore.api.SpellTargeting;
import com.cookie.runecore.system.RuneCore;
import com.cookie.runemagic.GrimoireSpellState;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.InteractionState;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.SimpleInstantInteraction;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.UUID;

/**
 * Native interaction used by {@code RuneCore_Grimoire}. Mirrors the MagicListener cast flow but
 * runs inside an InteractionContext, which gives projectile spells access to the world
 * CommandBuffer needed by {@code ProjectileModule.spawnProjectile}.
 */
public class RuneCoreGrimoireCastInteraction extends SimpleInstantInteraction {

    public static final BuilderCodec<RuneCoreGrimoireCastInteraction> CODEC =
            BuilderCodec.builder(
                    RuneCoreGrimoireCastInteraction.class,
                    RuneCoreGrimoireCastInteraction::new,
                    SimpleInstantInteraction.CODEC
            ).build();

    public RuneCoreGrimoireCastInteraction() {
        super();
    }

    public RuneCoreGrimoireCastInteraction(String id) {
        super(id);
    }

    @Override
    protected void firstRun(@Nonnull InteractionType type,
                            @Nonnull InteractionContext context,
                            @Nonnull CooldownHandler cooldownHandler) {
        Ref<EntityStore> casterRef = context.getOwningEntity();
        if (casterRef == null || !casterRef.isValid()) {
            casterRef = context.getEntity();
        }
        if (casterRef == null || !casterRef.isValid()) {
            context.getState().state = InteractionState.Failed;
            return;
        }

        Store<EntityStore> store = casterRef.getStore();
        if (store == null) {
            context.getState().state = InteractionState.Failed;
            return;
        }

        PlayerRef playerRef = store.getComponent(casterRef, PlayerRef.getComponentType());
        PlayerDataComponent data = store.getComponent(casterRef, PlayerDataComponent.TYPE);
        if (playerRef == null) {
            context.getState().state = InteractionState.Failed;
            return;
        }

        String itemId = "runecore_grimoire";
        ItemStack held = context.getHeldItem();
        if (held != null && !held.isEmpty() && held.getItemId() != null) {
            itemId = held.getItemId();
        }
        List<String> spells = RuneCore.get().getGrimoireSpells(itemId);
        if (spells.isEmpty()) {
            spells = RuneCore.get().getGrimoireSpells("runecore_grimoire");
        }
        if (spells.isEmpty()) {
            context.getState().state = InteractionState.Failed;
            return;
        }

        UUID playerId = playerRef.getUuid();
        GrimoireDemoService demos = GrimoireDemoService.getInstance();
        String demoSpellId = demos.currentSpellId(playerId);
        boolean demoCast = demoSpellId != null;
        if (demoCast && !demos.canCast(playerId)) {
            demos.sendCastLimit(playerRef, playerId);
            context.getState().state = InteractionState.Failed;
            return;
        }

        String spellId = demoCast ? demoSpellId : GrimoireSpellState.selectedSpellId(data, spells);
        if (spellId == null) {
            playerRef.sendMessage(Message.translation(GrimoireSpellState.NO_SELECTION_KEY));
            context.getState().state = InteractionState.Failed;
            return;
        }
        Spell spell = RuneCore.get().getSpell(spellId);
        if (spell == null) {
            playerRef.sendMessage(Message.translation("runecore.cast.unknown_spell").param("spell", spellId));
            context.getState().state = InteractionState.Failed;
            return;
        }

        float range = spell.getRange();
        World world = store.getExternalData() != null ? store.getExternalData().getWorld() : null;

        CastContext ctx;
        if (spell.getProjectileConfigId() != null) {
            // Projectile spells can be fired at open air; keep an aimed target only for the
            // direct-effect fallback when no interaction CommandBuffer is available.
            Ref<EntityStore> aimed = SpellTargeting.resolve(
                    casterRef, context.getTargetEntity(), range, store, false);
            ctx = new CastContext(playerRef, aimed, world, 1.0);
            ctx.metadata.put("commandBuffer", context.getCommandBuffer());
        } else {
            Ref<EntityStore> targetRef = SpellTargeting.resolve(
                    casterRef, context.getTargetEntity(), range, store, spell.isSelfTargeted());
            if (targetRef == null) {
                playerRef.sendMessage(Message.translation("runecore.cast.no_target"));
                context.getState().state = InteractionState.Failed;
                return;
            }
            ctx = new CastContext(playerRef, targetRef, world, 1.0);
            ctx.metadata.put("commandBuffer", context.getCommandBuffer());
        }

        if (demoCast && !demos.beginCast(playerId, ctx)) {
            demos.sendCastLimit(playerRef, playerId);
            context.getState().state = InteractionState.Failed;
            return;
        }
        CastResult result = RuneCore.get().castSpellResult(spellId, ctx);
        if (!result.success()) {
            if (demoCast) demos.rollbackCast(playerId);
            playerRef.sendMessage(result.toMessage());
            context.getState().state = InteractionState.Failed;
            return;
        }
        if (demoCast) {
            demos.sendCastFeedback(playerRef, playerId);
        } else {
            playerRef.sendMessage(Message.translation("runecore.cast.success").param("spell", spellId));
        }
    }
}
