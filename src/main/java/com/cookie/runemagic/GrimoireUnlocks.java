package com.cookie.runemagic;

import com.cookie.runecore.api.PlayerDataComponent;
import com.cookie.runecore.system.RuneCore;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

/**
 * Persistent grimoire absorption and the resulting unlocked spellbook.
 * <p>
 * Absorbing a held grimoire consumes one item and permanently adds its spells to the player's
 * sword spellbook. Selection is stored by spell id so it stays stable across held books and
 * multiple unlocked grimoires.
 */
public final class GrimoireUnlocks {

    public enum AbsorbStatus { ABSORBED, NO_GRIMOIRE, ALREADY_UNLOCKED, EMPTY }

    public record AbsorbResult(AbsorbStatus status, String itemId, String spellId) {}

    private GrimoireUnlocks() {}

    public static List<String> unlockedIds(PlayerDataComponent data) {
        List<String> ids = new ArrayList<>();
        if (data == null) return ids;
        String[] rawIds = data.getUnlockedGrimoires();
        if (rawIds == null) return ids;
        for (String raw : rawIds) {
            if (raw == null) continue;
            String id = raw.trim().toLowerCase(Locale.ROOT);
            if (!id.isEmpty() && !ids.contains(id)) ids.add(id);
        }
        return ids;
    }

    public static boolean isUnlocked(PlayerDataComponent data, String itemId) {
        if (itemId == null) return false;
        return unlockedIds(data).contains(itemId.trim().toLowerCase(Locale.ROOT));
    }

    /** Adds a grimoire id to the persistent unlocked list. Returns false if invalid/duplicate. */
    public static boolean unlock(PlayerDataComponent data, String itemId) {
        if (data == null || itemId == null) return false;
        String id = itemId.trim().toLowerCase(Locale.ROOT);
        if (id.isEmpty()) return false;
        List<String> spells = RuneCore.get().getGrimoireSpells(id);
        if (spells == null || spells.isEmpty()) return false;
        List<String> ids = unlockedIds(data);
        if (ids.contains(id)) return false;
        ids.add(id);
        data.setUnlockedGrimoires(ids.toArray(new String[0]));
        return true;
    }

    /** Union of every spell from unlocked grimoires, preserving unlock/spell order without duplicates. */
    public static List<String> unlockedSpells(PlayerDataComponent data) {
        LinkedHashSet<String> spells = new LinkedHashSet<>();
        for (String id : unlockedIds(data)) {
            List<String> grimoireSpells = RuneCore.get().getGrimoireSpells(id);
            if (grimoireSpells == null) continue;
            for (String spell : grimoireSpells) {
                if (spell != null && !spell.isBlank()) spells.add(spell);
            }
        }
        return new ArrayList<>(spells);
    }

    public static List<String> heldGrimoireSpells(Store<EntityStore> store, Ref<EntityStore> ref) {
        if (store == null || ref == null) return List.of();
        ItemStack held = InventoryComponent.getItemInHand(store, ref);
        if (held == null || held.isEmpty() || held.getItemId() == null) return List.of();
        List<String> spells = RuneCore.get().getGrimoireSpells(held.getItemId());
        return spells == null ? List.of() : spells;
    }

    /** Spells available for commands/selector: the held grimoire, otherwise the unlocked spellbook. */
    public static List<String> availableSpells(Store<EntityStore> store, Ref<EntityStore> ref, PlayerDataComponent data) {
        List<String> held = heldGrimoireSpells(store, ref);
        if (!held.isEmpty()) return held;
        return unlockedSpells(data);
    }

    /** Spell that the sword/key cast would use right now, or null when nothing is selected. */
    public static String selectedSpellId(Store<EntityStore> store, Ref<EntityStore> ref, PlayerDataComponent data) {
        if (data == null) return null;
        List<String> unlocked = unlockedSpells(data);
        String explicit = data.getSelectedSpellId();
        if (explicit != null && unlocked.contains(explicit)) {
            return explicit;
        }
        List<String> held = heldGrimoireSpells(store, ref);
        if (!held.isEmpty()) {
            return GrimoireSpellState.selectedSpellId(data, held);
        }
        return null;
    }

    /** Consumes the held grimoire (one item) and permanently unlocks its spells. */
    public static AbsorbResult absorbHeld(Store<EntityStore> store, Ref<EntityStore> ref, PlayerDataComponent data) {
        if (store == null || ref == null || data == null) {
            return new AbsorbResult(AbsorbStatus.EMPTY, null, null);
        }
        ItemStack held = InventoryComponent.getItemInHand(store, ref);
        if (held == null || held.isEmpty() || held.getItemId() == null) {
            return new AbsorbResult(AbsorbStatus.NO_GRIMOIRE, null, null);
        }
        String itemId = held.getItemId();
        List<String> spells = RuneCore.get().getGrimoireSpells(itemId);
        if (spells == null || spells.isEmpty()) {
            return new AbsorbResult(AbsorbStatus.NO_GRIMOIRE, itemId, null);
        }
        if (isUnlocked(data, itemId)) {
            return new AbsorbResult(AbsorbStatus.ALREADY_UNLOCKED, itemId, null);
        }
        if (!unlock(data, itemId)) {
            return new AbsorbResult(AbsorbStatus.EMPTY, itemId, null);
        }

        InventoryComponent.Hotbar hotbar = store.getComponent(ref, InventoryComponent.Hotbar.getComponentType());
        if (hotbar != null && hotbar.getInventory() != null) {
            int slot = hotbar.getActiveSlot();
            if (slot >= 0 && slot < hotbar.getInventory().getCapacity()) {
                hotbar.getInventory().removeItemStackFromSlot((short) slot, 1);
            }
        }

        data.setActiveGrimoireId(itemId);
        List<String> allUnlocked = unlockedSpells(data);
        String current = data.getSelectedSpellId();
        if (current == null || !allUnlocked.contains(current)) {
            String first = spells.get(0);
            data.setSelectedSpellId(first);
            data.setActiveSpellIndex(0);
        }
        return new AbsorbResult(AbsorbStatus.ABSORBED, itemId, data.getSelectedSpellId());
    }
}
