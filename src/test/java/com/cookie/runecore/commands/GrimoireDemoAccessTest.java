package com.cookie.runecore.commands;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GrimoireDemoAccessTest {

    @Test
    void adminGroupSingleplayerOwnerOrExplicitPermissionAllowsDemo() {
        assertTrue(GrimoireDemoAccess.hasAdminAccess(false, Set.of("hytale:Admin"), false));
        assertTrue(GrimoireDemoAccess.hasAdminAccess(false, Set.of("hytale:Member", "hytale:Admin"), false));
        assertTrue(GrimoireDemoAccess.hasAdminAccess(true, Set.of(), false));
        assertTrue(GrimoireDemoAccess.hasAdminAccess(false, Set.of(), true));
    }

    @Test
    void regularPlayersAreRejected() {
        assertFalse(GrimoireDemoAccess.hasAdminAccess(false, Set.of("hytale:Member"), false));
        assertFalse(GrimoireDemoAccess.hasAdminAccess(false, Set.of(), false));
        assertFalse(GrimoireDemoAccess.hasAdminAccess(false, null, false));
    }
}
