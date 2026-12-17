package com.cookie.runecore.commands;

import com.cookie.runecore.api.CastContext;
import com.cookie.runecore.api.RuneEffect;
import com.cookie.runecore.system.RuneCore;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.OptionalArg;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.entityeffect.config.EntityEffect;

import java.util.Map;

import javax.annotation.Nonnull;
import java.util.logging.Logger;

public class RuneCommand extends AbstractPlayerCommand {

    private static final Logger LOG = Logger.getLogger("RuneCore");
    private final RequiredArg<String> subCommandArg;
    private final RequiredArg<String> effectIdArg;
    private final OptionalArg<Integer> durationArg;

    public RuneCommand() {
        super("rune", "RuneCore administrative commands");
        this.subCommandArg = this.withRequiredArg("subcommand", "Subcommand (effect|dump|stats)", ArgTypes.STRING);
        this.effectIdArg = this.withRequiredArg("id", "Effect identifier or Stat", ArgTypes.STRING);
        this.durationArg = this.withOptionalArg("duration", "Duration in ticks (for effects)", ArgTypes.INTEGER);
    }

    @Override
    protected void execute(
        @Nonnull CommandContext ctx,
        @Nonnull Store<EntityStore> store,
        @Nonnull Ref<EntityStore> ref,
        @Nonnull PlayerRef playerRef,
        @Nonnull World world
    ) {
        String subCommand = ctx.get(this.subCommandArg);
        
        if ("effect".equalsIgnoreCase(subCommand)) {
            handleEffect(ctx, ref, playerRef, world);
        } else if ("dump".equalsIgnoreCase(subCommand)) {
            ctx.sendMessage(Message.raw("Dumped keys to console!"));
            LOG.fine("=== ENTITY EFFECT ASSETS ===");
            Map<String, EntityEffect> map = EntityEffect.getAssetMap().getAssetMap();
            for (Object key : map.keySet()) {
                LOG.fine(key.toString());
            }
        } else {
            ctx.sendMessage(Message.raw("Unknown subcommand: " + subCommand + ". Use 'effect' or 'dump'."));
        }
    }

    private void handleEffect(CommandContext ctx, Ref<EntityStore> ref, PlayerRef playerRef, World world) {
        String effectId = ctx.get(this.effectIdArg);
        Integer duration = ctx.get(this.durationArg);

        RuneEffect effect = RuneCore.get().getEffect(effectId);
        if (effect != null) {
            CastContext castCtx = new CastContext(playerRef, ref, world, 1.0);
            if (duration != null) {
                castCtx.metadata.put("durationOverrideTicks", Math.max(1, duration));
            }
            effect.execute(castCtx);

            String msg = "Effect '" + effectId + "' applied!";
            if (duration != null) {
                msg += " (duration: " + duration + " ticks)";
            }
            ctx.sendMessage(Message.raw(msg));
        } else {
            ctx.sendMessage(Message.raw("Effect not found: " + effectId));
        }
    }
}
