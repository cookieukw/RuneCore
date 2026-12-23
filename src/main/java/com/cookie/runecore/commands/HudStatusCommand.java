package com.cookie.runecore.commands;

import com.cookie.runecore.systems.ui.RuneCoreHudManager;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;
import java.util.Locale;
import java.util.UUID;

/**
 * Debug/preview command for the status effects HUD: fills all eight slots with sample icons.
 * Usage: /hudstatus [1-4|next|off]
 */
public class HudStatusCommand extends AbstractPlayerCommand {

    public HudStatusCommand() {
        super("hudstatus", "runecore.hudstatus.command.description");
    }

    @Override
    protected void execute(@Nonnull CommandContext ctx,
                            @Nonnull Store<EntityStore> store,
                            @Nonnull Ref<EntityStore> ref,
                            @Nonnull PlayerRef playerRef,
                            @Nonnull World world) {
        RuneCoreHudManager manager = RuneCoreHudManager.get();
        if (manager == null) {
            playerRef.sendMessage(Message.translation("runecore.hudstatus.unavailable"));
            return;
        }
        UUID uuid = playerRef.getUuid();
        String arg = firstArgument(ctx.getInputString());
        int pages = RuneCoreHudManager.statusPreviewPageCount();
        if (arg.equals("off") || arg.equals("stop") || arg.equals("clear") || arg.equals("0")) {
            manager.clearStatusPreview(uuid);
            playerRef.sendMessage(Message.translation("runecore.hudstatus.off"));
            return;
        }
        int page;
        if (arg.equals("next")) {
            int current = manager.getStatusPreviewPage(uuid);
            page = current <= 0 ? 1 : (current % pages) + 1;
        } else {
            try {
                page = Integer.parseInt(arg);
            } catch (NumberFormatException ignored) {
                page = 1;
            }
        }
        page = Math.max(1, Math.min(page, pages));
        manager.setStatusPreview(uuid, page);
        playerRef.sendMessage(Message.translation("runecore.hudstatus.on")
                .param("page", page)
                .param("pages", pages));
    }

    private static String firstArgument(String input) {
        if (input == null || input.isBlank()) return "1";
        String[] parts = input.trim().split("\\s+");
        for (int i = 0; i < parts.length; i++) {
            if (i == 0) continue;
            String token = parts[i].trim().toLowerCase(Locale.ROOT);
            while (token.endsWith(":")) {
                token = token.substring(0, token.length() - 1);
            }
            if (!token.isEmpty()) return token;
        }
        return "1";
    }
}
