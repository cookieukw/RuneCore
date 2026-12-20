package com.cookie.runecore.commands;

import com.hypixel.hytale.server.core.Constants;
import com.hypixel.hytale.server.core.command.system.CommandSender;
import com.hypixel.hytale.server.core.modules.singleplayer.SingleplayerModule;
import com.hypixel.hytale.server.core.permissions.PermissionsModule;
import com.hypixel.hytale.server.core.universe.PlayerRef;

import java.util.Set;
import java.util.UUID;

/** Admin gate for the grimoire demo command. */
public final class GrimoireDemoAccess {

    public static final String ADMIN_GROUP = "hytale:Admin";
    public static final String DEMO_PERMISSION = "runecore.grimoire.demo";

    private GrimoireDemoAccess() {}

    public static boolean isAdmin(CommandSender sender) {
        if (sender == null) return false;

        boolean singleplayerOwner = false;
        try {
            if (Constants.SINGLEPLAYER && sender instanceof PlayerRef player) {
                singleplayerOwner = SingleplayerModule.isOwner(player);
            }
        } catch (RuntimeException | LinkageError ignored) {
            // Fall through to group/permission checks.
        }

        Set<String> groups = Set.of();
        try {
            PermissionsModule module = PermissionsModule.get();
            UUID uuid = sender.getUuid();
            if (module != null && uuid != null) {
                Set<String> userGroups = module.getGroupsForUser(uuid);
                if (userGroups != null) groups = userGroups;
            }
        } catch (RuntimeException | LinkageError ignored) {
            // Fall through to permission checks.
        }

        boolean explicitPermission = false;
        try {
            explicitPermission = sender.hasPermission(DEMO_PERMISSION);
        } catch (RuntimeException | LinkageError ignored) {
            // Treat unavailable permission queries as no explicit grant.
        }

        return hasAdminAccess(singleplayerOwner, groups, explicitPermission);
    }

    /** Pure policy helper: admin group, singleplayer owner or explicit demo permission. */
    static boolean hasAdminAccess(boolean singleplayerOwner, Set<String> groups, boolean explicitPermission) {
        return singleplayerOwner
                || explicitPermission
                || (groups != null && groups.contains(ADMIN_GROUP));
    }
}
