package com.cookie.runecore.world;

import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.modules.interaction.interaction.CooldownHandler;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.client.SimpleBlockInteraction;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkGrid;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.joml.Vector3i;

import javax.annotation.Nonnull;

/**
 * Native block interaction ({@code RuneCore_UseAltar}) for the Rune Altar. Delegates world
 * magic to {@link WorldMagicService} and consumes one held world rune when a ritual activates.
 */
public class RuneCoreAltarInteraction extends SimpleBlockInteraction {

    public static final BuilderCodec<RuneCoreAltarInteraction> CODEC =
            BuilderCodec.builder(
                    RuneCoreAltarInteraction.class,
                    RuneCoreAltarInteraction::new,
                    SimpleBlockInteraction.CODEC
            ).build();

    public RuneCoreAltarInteraction() {
        super();
    }

    public RuneCoreAltarInteraction(String id) {
        super(id);
    }

    @Override
    protected void interactWithBlock(@Nonnull World world,
                                     @Nonnull CommandBuffer<EntityStore> commandBuffer,
                                     @Nonnull InteractionType type,
                                     @Nonnull InteractionContext context,
                                     ItemStack heldItem,
                                     @Nonnull ChunkGrid chunkGrid,
                                     @Nonnull Vector3i targetBlock,
                                     @Nonnull CooldownHandler cooldownHandler) {
        Ref<EntityStore> entityRef = context.getEntity();
        if (entityRef == null || !entityRef.isValid()) {
            entityRef = context.getOwningEntity();
        }
        if (entityRef == null || !entityRef.isValid()) return;
        Store<EntityStore> store = entityRef.getStore();
        if (store == null) return;
        PlayerRef playerRef = store.getComponent(entityRef, PlayerRef.getComponentType());
        if (playerRef == null) return;

        ItemStack held = heldItem;
        if (held == null || held.isEmpty()) held = context.getHeldItem();
        if (held == null || held.isEmpty()) held = InventoryComponent.getItemInHand(store, entityRef);

        WorldMagicService.AltarResult result = WorldMagicService.useAltar(
                playerRef, entityRef, world, store, targetBlock, held);
        if (result == WorldMagicService.AltarResult.ACTIVATED) {
            consumeHeldItem(context, held);
        }
    }

    @Override
    protected void simulateInteractWithBlock(@Nonnull InteractionType type,
                                             @Nonnull InteractionContext context,
                                             ItemStack heldItem,
                                             @Nonnull World world,
                                             @Nonnull ChunkGrid chunkGrid,
                                             @Nonnull Vector3i targetBlock) {
        // Server-authoritative ritual; nothing to predict on the client.
    }

    private static void consumeHeldItem(InteractionContext context, ItemStack held) {
        ItemContainer container = context.getHeldItemContainer();
        if (container == null) return;
        ItemStack current = context.getHeldItem();
        if (current == null || current.isEmpty()) current = held;
        if (current == null || current.isEmpty()) return;
        int left = current.getQuantity() - 1;
        ItemStack updated = left > 0 ? current.withQuantity(left) : ItemStack.EMPTY;
        short slot = (short) context.getHeldItemSlot();
        container.setItemStackForSlot(slot, updated);
        context.setHeldItem(updated);
    }
}
