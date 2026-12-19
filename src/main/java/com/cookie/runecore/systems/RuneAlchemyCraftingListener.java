package com.cookie.runecore.systems;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.EntityEventSystem;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.item.config.CraftingRecipe;
import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import com.hypixel.hytale.server.core.asset.type.item.config.ItemItemization;
import com.hypixel.hytale.server.core.asset.type.item.config.itemization.RollProfile;
import com.hypixel.hytale.server.core.asset.type.item.config.metadata.ItemizationMetadata;
import com.hypixel.hytale.server.core.event.events.ecs.CraftRecipeEvent;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.MaterialQuantity;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.modules.item.itemization.ItemRoller;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * Applies RuneAlchemy {@link RollProfile} assets to newly crafted Itemization equipment without
 * ever guessing from missing metadata alone.
 * <p>
 * Hytale's crafting flow dispatches {@link CraftRecipeEvent.Post} <b>before</b> {@code giveOutput}
 * and then places the recipe output in the player's inventory synchronously. This system captures
 * a per-slot inventory snapshot when {@code Post} fires, schedules the completion on the world
 * task queue, and on the next tick rolls only slots that changed from an empty/other item to the
 * recipe's primary output. A pre-existing un-itemized item sitting in another slot is unchanged
 * in the snapshot diff and is therefore never touched. Stacks that already carry
 * {@code Itemization} metadata are also skipped, preserving {@code /itemization give} results.
 */
public final class RuneAlchemyCraftingListener extends EntityEventSystem<EntityStore, CraftRecipeEvent.Post> {

    public RuneAlchemyCraftingListener() {
        super(CraftRecipeEvent.Post.class);
    }

    @Nullable
    @Override
    public Query<EntityStore> getQuery() {
        return PlayerRef.getComponentType();
    }

    @Override
    public void handle(int index, @Nonnull ArchetypeChunk<EntityStore> chunk,
                       @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer,
                       @Nonnull CraftRecipeEvent.Post event) {
        Ref<EntityStore> playerRef = chunk.getReferenceTo(index);
        if (playerRef == null || !playerRef.isValid()) return;

        PlannedRoll planned = planRoll(event.getCraftedRecipe(), event.getQuantity());
        if (planned == null) return;

        InventorySnapshot snapshot = InventorySnapshot.capture(store, playerRef);
        if (snapshot.isEmpty()) return;

        World world = store.getExternalData() != null ? store.getExternalData().getWorld() : null;
        Runnable task = () -> completeRoll(store, playerRef, planned, snapshot);
        if (world != null) {
            world.execute(task);
        } else {
            task.run();
        }
    }

    static PlannedRoll planRoll(CraftingRecipe recipe, int quantity) {
        if (recipe == null) return null;
        MaterialQuantity primary = recipe.getPrimaryOutput();
        if (primary == null || primary.getItemId() == null) return null;
        String itemId = primary.getItemId();

        Item item = Item.getAssetMap().getAsset(itemId);
        if (item == null) return null;
        ItemItemization itemization = item.getItemization();
        if (itemization == null || itemization.getDefaultItemTierId() == null) return null;
        if (itemization.getAffixPoolIds() == null || itemization.getAffixPoolIds().length == 0) return null;

        String profileId = RuneAlchemyRolls.profileIdFor(itemId, itemization.getDefaultItemTierId());
        RollProfile profile = RollProfile.getAssetMap().getAsset(profileId);
        if (profile == null) return null;
        int expected = Math.max(1, quantity) * Math.max(1, primary.getQuantity());
        return new PlannedRoll(itemId, item, profile, expected);
    }

    private static void completeRoll(Store<EntityStore> store, Ref<EntityStore> playerRef,
                                     PlannedRoll planned, InventorySnapshot snapshot) {
        if (store == null || playerRef == null || !playerRef.isValid()) return;
        int rolled = rollNewOutput(store, playerRef, planned, snapshot, ThreadLocalRandom.current());
        if (rolled <= 0) return;
        PlayerRef player = store.getComponent(playerRef, PlayerRef.getComponentType());
        if (player != null) {
            player.sendMessage(Message.translation("runecore.runealchemy.rolled")
                    .param("item", planned.item().getTranslationMessage())
                    .param("profile", planned.profile().getId())
                    .param("count", rolled));
        }
    }

    /**
     * Rolls only slots that were absent (or held a different item id) before crafting and now hold
     * the planned primary output. Package-private for deterministic tests.
     */
    static int rollNewOutput(Store<EntityStore> store, Ref<EntityStore> ref,
                             PlannedRoll planned, InventorySnapshot snapshot, Random random) {
        if (store == null || ref == null || planned == null || snapshot == null || random == null) return 0;
        int remaining = Math.max(1, planned.expectedCount());
        int rolled = 0;
        for (ItemContainer container : playerContainers(store, ref)) {
            if (rolled >= remaining) break;
            List<Short> slots = newOutputSlots(container, snapshot.beforeFor(container), planned.itemId(), remaining - rolled);
            for (short slot : slots) {
                if (rolled >= remaining) break;
                ItemStack current = container.getItemStack(slot);
                if (current == null || current.isEmpty() || hasItemizationMetadata(current)) continue;
                ItemStack result = ItemRoller.roll(current, planned.profile(), random);
                if (result == null || result.isEmpty() || result.equals(current)) continue;
                container.setItemStackForSlot(slot, result);
                rolled++;
            }
        }
        return rolled;
    }

    /**
     * Returns slots whose current stack is the crafted output and whose pre-craft snapshot was
     * empty or a different item id. Slots that already held the same item id (even without
     * metadata) are never selected, so old un-itemized gear stays untouched.
     */
    static List<Short> newOutputSlots(ItemContainer container, ItemStack[] before, String outputItemId, int limit) {
        List<Short> selected = new ArrayList<>();
        if (container == null || outputItemId == null || limit <= 0) return selected;
        short capacity = container.getCapacity();
        List<SlotCandidate> candidates = new ArrayList<>(capacity);
        for (short slot = 0; slot < capacity; slot++) {
            ItemStack current = container.getItemStack(slot);
            ItemStack previous = before != null && slot < before.length ? before[slot] : null;
            candidates.add(new SlotCandidate(
                    previous == null || previous.isEmpty() ? null : previous.getItemId(),
                    current == null || current.isEmpty() ? null : current.getItemId(),
                    hasItemizationMetadata(current)));
        }
        for (int index : selectNewOutputSlots(candidates, outputItemId, limit)) {
            selected.add((short) index);
        }
        return selected;
    }

    /** One inventory slot viewed as before/after item ids plus whether it is already itemized. */
    public record SlotCandidate(String beforeItemId, String afterItemId, boolean itemized) {}

    /**
     * Pure selection over slots: returns slot indexes where the output newly appeared (absent or
     * different item id before crafting) and no itemization metadata is present. Pre-existing
     * slots holding the same item id, even without metadata, are never returned.
     */
    public static List<Integer> selectNewOutputSlots(List<SlotCandidate> slots, String outputItemId, int limit) {
        List<Integer> selected = new ArrayList<>();
        if (slots == null || outputItemId == null || limit <= 0) return selected;
        for (int i = 0; i < slots.size() && selected.size() < limit; i++) {
            SlotCandidate candidate = slots.get(i);
            if (candidate == null || candidate.itemized()) continue;
            if (isNewlyCreatedSlot(outputItemId, candidate.beforeItemId(), candidate.afterItemId())) {
                selected.add(i);
            }
        }
        return selected;
    }

    /** Pure slot decision: only an absent/other pre-craft item becoming the output counts as new. */
    public static boolean isNewlyCreatedSlot(String outputItemId, String beforeItemId, String afterItemId) {
        if (outputItemId == null || afterItemId == null) return false;
        if (!outputItemId.equals(afterItemId)) return false;
        return beforeItemId == null || !outputItemId.equals(beforeItemId);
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

    static List<ItemContainer> playerContainers(Store<EntityStore> store, Ref<EntityStore> ref) {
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

    record PlannedRoll(String itemId, Item item, RollProfile profile, int expectedCount) {}

    /** Pre-craft per-slot snapshot keyed by container identity. */
    static final class InventorySnapshot {
        private final Map<ItemContainer, ItemStack[]> before = new IdentityHashMap<>();

        static InventorySnapshot capture(Store<EntityStore> store, Ref<EntityStore> ref) {
            InventorySnapshot snapshot = new InventorySnapshot();
            for (ItemContainer container : playerContainers(store, ref)) {
                snapshot.before.put(container, snapshotSlots(container));
            }
            return snapshot;
        }

        static ItemStack[] snapshotSlots(ItemContainer container) {
            short capacity = container.getCapacity();
            ItemStack[] slots = new ItemStack[capacity];
            for (short slot = 0; slot < capacity; slot++) {
                slots[slot] = container.getItemStack(slot);
            }
            return slots;
        }

        ItemStack[] beforeFor(ItemContainer container) {
            return before.get(container);
        }

        boolean isEmpty() {
            return before.isEmpty();
        }
    }
}
