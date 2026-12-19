package com.cookie.runemagic;

import com.cookie.runecore.api.PlayerDataComponent;
import com.cookie.runecore.system.RuneCore;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class SwitchSpellCommand extends AbstractCommand {
    public SwitchSpellCommand() {
        super("switchspell", "Switch active spell for RuneMagic");
    }

    @Override
    protected CompletableFuture<Void> execute(@Nonnull CommandContext ctx) {
        Ref<EntityStore> playerEntityRef = null;
        try {
            playerEntityRef = ctx.senderAsPlayerRef();
        } catch (Exception ignored) {
            // Console/command-block sender; handled below.
        }
        if (playerEntityRef == null || !playerEntityRef.isValid()) {
            ctx.sendMessage(Message.raw("You must be a player to use this command."));
            return CompletableFuture.completedFuture(null);
        }

        Store<EntityStore> store = playerEntityRef.getStore();
        if (store == null) return CompletableFuture.completedFuture(null);

        PlayerRef player = store.getComponent(playerEntityRef, PlayerRef.getComponentType());
        PlayerDataComponent data = store.getComponent(playerEntityRef, PlayerDataComponent.TYPE);
        if (player == null || data == null) return CompletableFuture.completedFuture(null);

        ItemStack held = InventoryComponent.getItemInHand(store, playerEntityRef);
        String itemId = held != null && !held.isEmpty() ? held.getItemId() : null;
        List<String> spells = RuneCore.get().getGrimoireSpells(itemId);
        if (spells.isEmpty()) {
            player.sendMessage(Message.raw("[RuneMagic] Hold a grimoire to choose a spell."));
            return CompletableFuture.completedFuture(null);
        }

        int newIndex = GrimoireSpellState.selectNext(data, spells.size());
        if (newIndex < 0) return CompletableFuture.completedFuture(null);
        player.sendMessage(Message.raw("[RuneMagic] Active spell: " + spells.get(newIndex)));

        return CompletableFuture.completedFuture(null);
    }
}
