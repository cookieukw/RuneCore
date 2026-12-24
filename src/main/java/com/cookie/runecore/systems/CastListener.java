package com.cookie.runecore.systems;

import com.cookie.runecore.api.CastContext;
import com.cookie.runecore.api.CastResult;
import com.cookie.runecore.api.PlayerDataComponent;
import com.cookie.runecore.api.Spell;
import com.cookie.runecore.api.SpellTargeting;
import com.cookie.runecore.system.RuneCore;
import com.cookie.runemagic.GrimoireUnlocks;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.protocol.MouseButtonState;
import com.hypixel.hytale.protocol.MouseButtonType;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import com.hypixel.hytale.server.core.event.events.player.PlayerMouseButtonEvent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.Locale;

public class CastListener {

    public CastListener(EventRegistry eventRegistry) {
        eventRegistry.registerGlobal(PlayerMouseButtonEvent.class, this::onMouseClick);
    }

    private void onMouseClick(PlayerMouseButtonEvent event) {
        if (event.getMouseButton() == null
                || event.getMouseButton().mouseButtonType != MouseButtonType.Right
                || event.getMouseButton().state != MouseButtonState.Pressed) {
            return;
        }

        PlayerRef playerRef = event.getPlayerRefComponent();
        if (playerRef == null) return;

        Item itemType = event.getItemInHand();
        if (itemType == null) return;

        String itemId = itemType.getId().toString().toLowerCase(Locale.ROOT);
        if (!itemId.contains("stick")) return;

        Ref<EntityStore> entityRef = playerRef.getReference();
        if (entityRef == null || !entityRef.isValid()) return;
        Store<EntityStore> store = entityRef.getStore();
        if (store == null) return;

        // MagicListener already casts the selected grimoire spell (including fireball) through
        // SpellCastQueue on every right-click. Only use this legacy stick shortcut when the
        // player has no selected spell yet, otherwise the same click casts twice (and the
        // fallback path applies burn directly without a projectile).
        PlayerDataComponent data = store.getComponent(entityRef, PlayerDataComponent.TYPE);
        if (data != null && GrimoireUnlocks.selectedSpellId(store, entityRef, data) != null) {
            return;
        }

        Spell spell = RuneCore.get().getSpell("fireball");
        if (spell == null) return;
        Ref<EntityStore> targetRef = SpellTargeting.resolve(
                entityRef, event.getTargetEntityRef(), SpellTargeting.DEFAULT_RANGE, store, spell.isSelfTargeted());
        if (targetRef == null) {
            playerRef.sendMessage(Message.translation("runecore.cast.no_target"));
            return;
        }

        World world = store.getExternalData() != null ? store.getExternalData().getWorld() : null;
        CastContext ctx = new CastContext(playerRef, targetRef, world, 1.0);
        CastResult result = RuneCore.get().castSpellResult("fireball", ctx);
        if (!result.success()) {
            playerRef.sendMessage(result.toMessage());
        }
    }
}
