package com.cookie.runecore.systems;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.item.config.CraftingRecipe;
import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import com.hypixel.hytale.server.core.asset.type.item.config.ItemItemization;
import com.hypixel.hytale.server.core.asset.type.item.config.itemization.RollProfile;
import com.hypixel.hytale.server.core.asset.type.item.config.metadata.ItemizationMetadata;
import com.hypixel.hytale.server.core.event.events.player.PlayerCraftEvent;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.MaterialQuantity;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.modules.item.itemization.ItemRoller;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * Applies RuneAlchemy {@link RollProfile} assets to newly crafted Itemization equipment.
 * <p>
 * Hytale's native {@link ItemRoller} handles tier and affix rolling; this listener runs after
 * {@link PlayerCraftEvent} (which fires immediately after the crafted output is placed in the
 * player's inventory) and rolls new, still non-itemized stacks matching the recipe's primary
 * output. Items that already carry {@code Itemization} metadata (for example crafted before this
 * hook existed or given with {@code /itemization give}) are left untouched.
 */
@SuppressWarnings("removal")
public final class RuneAlchemyCraftingListener {

    private RuneAlchemyCraftingListener() {}

    public static void onPlayerCraft(PlayerCraftEvent event) {
        if (event == null) return;
        Ref<EntityStore> playerRef = event.getPlayerRef();
        if (playerRef == null || !playerRef.isValid()) return;
        Store<EntityStore> store = playerRef.getStore();
        if (store == null) return;

        CraftingRecipe recipe = event.getCraftedRecipe();
        if (recipe == null) return;
        MaterialQuantity primary = recipe.getPrimaryOutput();
        if (primary == null || primary.getItemId() == null) return;
        String itemId = primary.getItemId();

        Item item = Item.getAssetMap().getAsset(itemId);
        if (item == null) return;
        ItemItemization itemization = item.getItemization();
        if (itemization == null || itemization.getDefaultItemTierId() == null) return;
        if (itemization.getAffixPoolIds() == null || itemization.getAffixPoolIds().length == 0) return;

        String profileId = RuneAlchemyRolls.profileIdFor(itemId, itemization.getDefaultItemTierId());
        RollProfile profile = RollProfile.getAssetMap().getAsset(profileId);
        if (profile == null) return;

        int expected = Math.max(1, event.getQuantity()) * Math.max(1, primary.getQuantity());
        int rolled = rollUnrolledStacks(store, playerRef, itemId, profile, expected, ThreadLocalRandom.current());
        if (rolled <= 0) return;

        PlayerRef player = store.getComponent(playerRef, PlayerRef.getComponentType());
        if (player != null) {
            player.sendMessage(Message.translation("runecore.runealchemy.rolled")
                    .param("item", item.getTranslationMessage())
                    .param("profile", profile.getId())
                    .param("count", rolled));
        }
    }

    /**
     * Scans the player's hotbar/storage/backpack/utility containers and rolls up to
     * {@code limit} matching unrolled stacks. Package-private for deterministic tests.
     */
    static int rollUnrolledStacks(Store<EntityStore> store, Ref<EntityStore> ref, String itemId,
                                  RollProfile profile, int limit, Random random) {
        if (store == null || ref == null || itemId == null || profile == null || random == null) return 0;
        int remaining = Math.max(1, limit);
        int rolled = 0;
        for (ItemContainer container : playerContainers(store, ref)) {
            if (rolled >= remaining) break;
            for (short slot = 0; slot < container.getCapacity(); slot++) {
                if (rolled >= remaining) break;
                ItemStack stack = container.getItemStack(slot);
                if (stack == null || stack.isEmpty() || !itemId.equals(stack.getItemId())) continue;
                if (hasItemizationMetadata(stack)) continue;

                ItemStack result = ItemRoller.roll(stack, profile, random);
                if (result == null || result.isEmpty() || result.equals(stack)) continue;
                container.setItemStackForSlot(slot, result);
                rolled++;
            }
        }
        return rolled;
    }

    static boolean hasItemizationMetadata(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        try {
            return stack.getFromMetadataOrNull(ItemizationMetadata.KEYED_CODEC) != null;
        } catch (RuntimeException ignored) {
            return stack.getItemTierId() != null;
        }
    }

    /** Summary of the affixes rolled onto a stack, for tooltips, commands and tests. */
    public static List<String> rolledAffixSummary(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return List.of();
        try {
            ItemizationMetadata metadata = stack.getFromMetadataOrNull(ItemizationMetadata.KEYED_CODEC);
            if (metadata == null || metadata.getAffixes() == null) return List.of();
            return Arrays.stream(metadata.getAffixes())
                    .map(affix -> affix.getAffixId() + " R" + affix.getRank())
                    .collect(Collectors.toList());
        } catch (RuntimeException ignored) {
            return List.of();
        }
    }

    private static List<ItemContainer> playerContainers(Store<EntityStore> store, Ref<EntityStore> ref) {
        List<ItemContainer> containers = new ArrayList<>();
        addContainer(containers, store.getComponent(ref, InventoryComponent.Hotbar.getComponentType()));
        addContainer(containers, store.getComponent(ref, InventoryComponent.Storage.getComponentType()));
        addContainer(containers, store.getComponent(ref, InventoryComponent.Backpack.getComponentType()));
        addContainer(containers, store.getComponent(ref, InventoryComponent.Utility.getComponentType()));
        return containers;
    }

    private static void addContainer(List<ItemContainer> containers, InventoryComponent component) {
        if (component != null && component.getInventory() != null) {
            containers.add(component.getInventory());
        }
    }
}
