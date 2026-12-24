package com.cookie.runecore.systems;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

/** Main-hand casting rule. The off-hand is intentionally not inspected. */
public final class SpellHands {
    private SpellHands() {}

    public static boolean mainHandEmpty(Store<EntityStore> store, Ref<EntityStore> ref) {
        ItemStack held = InventoryComponent.getItemInHand(store, ref);
        return held == null || held.isEmpty();
    }
}
