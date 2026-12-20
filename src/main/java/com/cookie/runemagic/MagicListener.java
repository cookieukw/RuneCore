package com.cookie.runemagic;

import com.cookie.runecore.api.CastContext;
import com.cookie.runecore.api.CastResult;
import com.cookie.runecore.api.PlayerDataComponent;
import com.cookie.runecore.api.Spell;
import com.cookie.runecore.api.SpellTargeting;
import com.cookie.runecore.system.RuneCore;
import com.cookie.runecore.systems.GrimoireDemoService;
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

import java.util.List;
import java.util.UUID;

public class MagicListener {

    public MagicListener(EventRegistry eventRegistry) {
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

        String itemId = itemType.getId().toString();
        String normalizedItemId = itemId.toLowerCase(java.util.Locale.ROOT);
        // The built-in grimoire uses the native RuneCore_CastGrimoire interaction so projectile
        // spells get an InteractionContext/CommandBuffer. Other books keep using this listener.
        if (normalizedItemId.contains("runecore_grimoire")) return;
        List<String> spells = RuneCore.get().getGrimoireSpells(itemId);
        if (spells.isEmpty()) return;

        Ref<EntityStore> entityRef = playerRef.getReference();
        if (entityRef == null || !entityRef.isValid()) return;
        Store<EntityStore> store = entityRef.getStore();
        if (store == null) return;

        PlayerDataComponent data = store.getComponent(entityRef, PlayerDataComponent.TYPE);
        UUID playerId = playerRef.getUuid();
        GrimoireDemoService demos = GrimoireDemoService.getInstance();
        String demoSpellId = demos.currentSpellId(playerId);
        boolean demoCast = demoSpellId != null;
        if (demoCast && !demos.canCast(playerId)) {
            demos.sendCastLimit(playerRef, playerId);
            return;
        }
        String spellId = demoCast ? demoSpellId : GrimoireSpellState.selectedSpellId(data, spells);
        if (spellId == null) {
            playerRef.sendMessage(Message.translation(GrimoireSpellState.NO_SELECTION_KEY));
            return;
        }
        Spell spell = RuneCore.get().getSpell(spellId);
        if (spell == null) {
            playerRef.sendMessage(Message.translation("runecore.cast.unknown_spell").param("spell", spellId));
            return;
        }

        float range = spell.getRange();
        Ref<EntityStore> targetRef = SpellTargeting.resolve(
                entityRef, event.getTargetEntityRef(), range, store, spell.isSelfTargeted());
        if (targetRef == null) {
            playerRef.sendMessage(Message.translation("runecore.cast.no_target"));
            return;
        }

        World world = store.getExternalData() != null ? store.getExternalData().getWorld() : null;
        CastContext ctx = new CastContext(playerRef, targetRef, world, 1.0);
        if (demoCast && !demos.beginCast(playerId, ctx)) {
            demos.sendCastLimit(playerRef, playerId);
            return;
        }
        CastResult result = RuneCore.get().castSpellResult(spellId, ctx);
        if (result.success()) {
            if (demoCast) demos.sendCastFeedback(playerRef, playerId);
            else playerRef.sendMessage(Message.translation("runecore.cast.success").param("spell", spellId));
        } else {
            if (demoCast) demos.rollbackCast(playerId);
            playerRef.sendMessage(result.toMessage());
        }
    }
}
