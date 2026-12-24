package com.cookie.runemagic;

import com.cookie.runecore.api.CastContext;
import com.cookie.runecore.api.CastResult;
import com.cookie.runecore.api.PlayerDataComponent;
import com.cookie.runecore.api.Spell;
import com.cookie.runecore.api.SpellTargeting;
import com.cookie.runecore.pages.GrimoireSelectionPage;
import com.cookie.runecore.system.RuneCore;
import com.cookie.runecore.systems.GrimoireDemoService;
import com.cookie.runecore.systems.SpellCastQueue;
import com.cookie.runecore.systems.SpellFirstPersonAnimations;
import com.cookie.runecore.systems.SpellCameraImpulse;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.protocol.MouseButtonState;
import com.hypixel.hytale.protocol.MouseButtonType;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.player.PlayerInputActionEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerMouseButtonEvent;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Handles spell casting from the mouse and the custom RuneCore input actions:
 * <ul>
 *   <li>Right-click with an unlocked grimoire selected (or a non-native spellbook);</li>
 *   <li>{@code RuneCore_CastSpell} (R) — casts the selected spell through {@link SpellCastQueue};</li>
 *   <li>{@code RuneCore_PrevSpell}/{@code RuneCore_NextSpell} — cycle available spells;</li>
 *   <li>{@code RuneCore_OpenGrimoire} — opens the spell selector.</li>
 * </ul>
 */
public class MagicListener {

    public static final String ACTION_CAST = "RuneCore_CastSpell";
    public static final String ACTION_PREV = "RuneCore_PrevSpell";
    public static final String ACTION_NEXT = "RuneCore_NextSpell";
    public static final String ACTION_OPEN = "RuneCore_OpenGrimoire";

    public MagicListener(EventRegistry eventRegistry) {
        eventRegistry.registerGlobal(PlayerMouseButtonEvent.class, this::onMouseClick);
        eventRegistry.registerGlobal(PlayerInputActionEvent.Started.class, this::onInputAction);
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
        String itemId = itemType == null ? null : itemType.getId().toString();
        String normalizedItemId = itemId == null ? "" : itemId.toLowerCase(Locale.ROOT);
        // RuneCore's own grimoires use the native RuneCore_CastGrimoire interaction, which
        // provides an InteractionContext/CommandBuffer directly.
        if (normalizedItemId.contains("runecore_grimoire")) return;

        // Third-party spellbooks keep their own held-book selection path.
        if (itemId != null) {
            List<String> spells = RuneCore.get().getGrimoireSpells(itemId);
            if (!spells.isEmpty()) {
                Ref<EntityStore> entityRef = playerRef.getReference();
                if (entityRef == null || !entityRef.isValid()) return;
                Store<EntityStore> store = entityRef.getStore();
                if (store == null) return;
                PlayerDataComponent data = getOrCreateData(store, entityRef);
                castLegacyBook(playerRef, entityRef, store, data, spells);
                return;
            }
        }

        // Non-grimoire item (sword, tool, empty hand): cast the unlocked spellbook selection.
        // Silent when nothing is selected so normal right-clicks never spam chat.
        castSelected(playerRef, true);
    }

    private void onInputAction(PlayerInputActionEvent event) {
        if (event == null || event.getActionId() == null) return;
        PlayerRef playerRef = event.getPlayerRefComponent();
        if (playerRef == null) return;
        String actionId = event.getActionId();
        switch (actionId) {
            case ACTION_CAST -> castSelected(playerRef, false);
            case ACTION_PREV -> cycleSpell(playerRef, false);
            case ACTION_NEXT -> cycleSpell(playerRef, true);
            case ACTION_OPEN -> openSelector(playerRef);
            default -> {
            }
        }
    }

    /** Third-party spellbook path kept compatible with the admin grimoire demo. */
    private static void castLegacyBook(PlayerRef playerRef, Ref<EntityStore> entityRef,
                                       Store<EntityStore> store, PlayerDataComponent data,
                                       List<String> spells) {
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
        Ref<EntityStore> targetRef = SpellTargeting.resolve(
                entityRef, null, spell.getRange(), store, spell.isSelfTargeted());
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
            SpellFirstPersonAnimations.play(entityRef, store, spellId);
            SpellCameraImpulse.trigger(entityRef, spellId);
            if (demoCast) demos.sendCastFeedback(playerRef, playerId);
            else playerRef.sendMessage(Message.translation("runecore.cast.success").param("spell", spellId));
        } else {
            if (demoCast) demos.rollbackCast(playerId);
            playerRef.sendMessage(result.toMessage());
        }
    }

    private static void castSelected(PlayerRef playerRef, boolean silentWhenMissing) {
        Ref<EntityStore> entityRef = playerRef.getReference();
        if (entityRef == null || !entityRef.isValid()) return;
        Store<EntityStore> store = entityRef.getStore();
        if (store == null) return;
        PlayerDataComponent data = getOrCreateData(store, entityRef);
        String spellId = GrimoireUnlocks.selectedSpellId(store, entityRef, data);
        if (spellId == null) {
            if (!silentWhenMissing) {
                List<String> unlocked = GrimoireUnlocks.unlockedSpells(data);
                playerRef.sendMessage(Message.translation(unlocked.isEmpty()
                        ? "runecore.grimoire.no_unlocked"
                        : GrimoireSpellState.NO_SELECTION_KEY));
            }
            return;
        }
        enqueueCast(playerRef, entityRef, store, spellId);
    }

    private static void enqueueCast(PlayerRef playerRef, Ref<EntityStore> entityRef,
                                    Store<EntityStore> store, String spellId) {
        if (spellId == null || spellId.isBlank()) return;
        Spell spell = RuneCore.get().getSpell(spellId);
        if (spell == null) {
            playerRef.sendMessage(Message.translation("runecore.cast.unknown_spell").param("spell", spellId));
            return;
        }
        World world = store.getExternalData() != null ? store.getExternalData().getWorld() : null;
        if (world == null) return;
        SpellCastQueue.getInstance().enqueue(world, playerRef, entityRef, spellId);
    }

    private static void cycleSpell(PlayerRef playerRef, boolean next) {
        Ref<EntityStore> entityRef = playerRef.getReference();
        if (entityRef == null || !entityRef.isValid()) return;
        Store<EntityStore> store = entityRef.getStore();
        if (store == null) return;
        PlayerDataComponent data = getOrCreateData(store, entityRef);
        List<String> spells = GrimoireUnlocks.availableSpells(store, entityRef, data);
        if (spells.isEmpty()) {
            playerRef.sendMessage(Message.translation("runecore.grimoire.no_unlocked"));
            return;
        }
        int current = spells.indexOf(data.getSelectedSpellId());
        if (current < 0) current = GrimoireSpellState.selectedIndex(data, spells.size());
        int index = next
                ? (current < 0 ? 0 : (current + 1) % spells.size())
                : (current < 0 ? spells.size() - 1 : Math.floorMod(current - 1, spells.size()));
        GrimoireSpellState.selectSpell(data, spells, index);
        ItemStack held = InventoryComponent.getItemInHand(store, entityRef);
        if (held != null && !held.isEmpty() && held.getItemId() != null) {
            List<String> heldSpells = RuneCore.get().getGrimoireSpells(held.getItemId());
            if (heldSpells != null && !heldSpells.isEmpty()) data.setActiveGrimoireId(held.getItemId());
        }
        GrimoireFeedback.sendSelected(playerRef, spells, index);
    }

    private static void openSelector(PlayerRef playerRef) {
        Ref<EntityStore> entityRef = playerRef.getReference();
        if (entityRef == null || !entityRef.isValid()) return;
        Store<EntityStore> store = entityRef.getStore();
        if (store == null) return;
        Player player = store.getComponent(entityRef, Player.getComponentType());
        if (player == null || player.getPageManager() == null) {
            playerRef.sendMessage(Message.translation("runecore.grimoire.ui_unavailable"));
            return;
        }
        PlayerDataComponent data = getOrCreateData(store, entityRef);
        String heldItemId = null;
        ItemStack held = InventoryComponent.getItemInHand(store, entityRef);
        if (held != null && !held.isEmpty() && held.getItemId() != null) {
            List<String> heldSpells = RuneCore.get().getGrimoireSpells(held.getItemId());
            if (heldSpells != null && !heldSpells.isEmpty()) heldItemId = held.getItemId();
        }
        List<String> spells = heldItemId != null
                ? RuneCore.get().getGrimoireSpells(heldItemId)
                : GrimoireUnlocks.unlockedSpells(data);
        if (spells.isEmpty()) {
            playerRef.sendMessage(Message.translation("runecore.grimoire.no_unlocked"));
            return;
        }
        player.getPageManager().openCustomPage(entityRef, store,
                new GrimoireSelectionPage(playerRef, heldItemId, spells));
    }

    private static PlayerDataComponent getOrCreateData(Store<EntityStore> store, Ref<EntityStore> ref) {
        PlayerDataComponent data = store.getComponent(ref, PlayerDataComponent.TYPE);
        if (data == null) {
            data = store.ensureAndGetComponent(ref, PlayerDataComponent.TYPE);
        }
        return data;
    }
}
