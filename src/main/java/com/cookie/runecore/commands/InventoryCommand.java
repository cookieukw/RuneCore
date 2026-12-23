package com.cookie.runecore.commands;

import com.cookie.runecore.api.PlayerDataComponent;
import com.cookie.runecore.pages.InventoryConceptPage;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;

/** Opens the RuneCore concept inventory page. Fallback to the custom inventory input action. */
public class InventoryCommand extends AbstractPlayerCommand {

    public InventoryCommand() {
        super("rcinv", "runecore.inventory.command.description");
        addAliases("inventoryconcept");
    }

    @Override
    protected void execute(@Nonnull CommandContext ctx,
                            @Nonnull Store<EntityStore> store,
                            @Nonnull Ref<EntityStore> ref,
                            @Nonnull PlayerRef playerRef,
                            @Nonnull World world) {
        PlayerDataComponent data = store.getComponent(ref, PlayerDataComponent.TYPE);
        if (data != null && !data.isCustomUiEnabled()) {
            playerRef.sendMessage(Message.translation("runecore.ui.mode.inventory_disabled"));
            return;
        }
        InventoryConceptPage.toggle(playerRef);
    }
}
