package com.cookie.runecore.commands;

import com.cookie.runecore.api.PlayerDataComponent;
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

/**
 * Switches between the base Hytale UI and the RuneCore custom UI and persists the choice.
 * Usage: /rcui base | /rcui mod | /rcui status
 */
public class UiModeCommand extends AbstractPlayerCommand {

    public UiModeCommand() {
        super("rcui", "runecore.ui.command.description");
        addAliases("runecoreui");
    }

    @Override
    protected void execute(@Nonnull CommandContext ctx,
                            @Nonnull Store<EntityStore> store,
                            @Nonnull Ref<EntityStore> ref,
                            @Nonnull PlayerRef playerRef,
                            @Nonnull World world) {
        String arg = firstArgument(ctx.getInputString());
        PlayerDataComponent data = store.getComponent(ref, PlayerDataComponent.TYPE);
        RuneCoreHudManager manager = RuneCoreHudManager.get();
        boolean current = data == null || data.isCustomUiEnabled();

        if (arg.equals("base") || arg.equals("vanilla") || arg.equals("default")
                || arg.equals("off") || arg.equals("0")) {
            if (data == null) data = store.ensureAndGetComponent(ref, PlayerDataComponent.TYPE);
            data.setCustomUiEnabled(false);
            if (manager != null) manager.applyCustomUiPreference(ref, store, playerRef, false);
            playerRef.sendMessage(Message.translation("runecore.ui.mode.base"));
            return;
        }
        if (arg.equals("mod") || arg.equals("on") || arg.equals("runeCore") || arg.equals("runecore")
                || arg.equals("1")) {
            if (data == null) data = store.ensureAndGetComponent(ref, PlayerDataComponent.TYPE);
            data.setCustomUiEnabled(true);
            if (manager != null) manager.applyCustomUiPreference(ref, store, playerRef, true);
            playerRef.sendMessage(Message.translation("runecore.ui.mode.mod"));
            return;
        }
        if (arg.isEmpty() || arg.equals("status")) {
            playerRef.sendMessage(Message.translation(current
                    ? "runecore.ui.mode.status.mod"
                    : "runecore.ui.mode.status.base"));
            return;
        }
        playerRef.sendMessage(Message.translation("runecore.ui.mode.unknown"));
    }

    private static String firstArgument(String input) {
        if (input == null || input.isBlank()) return "";
        String[] parts = input.trim().split("\\s+");
        for (int i = 1; i < parts.length; i++) {
            String token = parts[i].trim().toLowerCase(Locale.ROOT);
            while (token.endsWith(":")) token = token.substring(0, token.length() - 1);
            if (!token.isEmpty()) return token;
        }
        return "";
    }
}
