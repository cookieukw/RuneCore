package com.cookie.runecore.systems;

import com.cookie.runecore.api.CombatStats;
import com.cookie.runecore.config.PassiveRuneConfig;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.EntityEventSystem;
import com.hypixel.hytale.server.core.event.events.ecs.InventoryChangeEvent;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Applies RuneCore passive runes from the player's AbilitySlots and RuneBag.
 * <p>
 * Passive runes are ordinary Support ability items whose item id starts with
 * {@code RuneCore_Passive_}. AbilitySlots passives take priority; remaining capacity is filled
 * from the RuneBag up to {@code maxPassiveRunes} in {@code runecore-config.json}. Each passive
 * item id counts once even if the player carries duplicates.
 */
public class PassiveRuneSystem extends EntityEventSystem<EntityStore, InventoryChangeEvent> {

    public static final String PASSIVE_PREFIX = "RuneCore_Passive_";

    private static final Map<String, Map<String, Float>> PASSIVES = new LinkedHashMap<>();

    static {
        Map<String, Float> arcane = new LinkedHashMap<>();
        arcane.put("magicDamage", 10f);
        PASSIVES.put(PASSIVE_PREFIX + "Arcane", arcane);

        Map<String, Float> guardian = new LinkedHashMap<>();
        guardian.put("armor", 8f);
        guardian.put("magicResist", 4f);
        PASSIVES.put(PASSIVE_PREFIX + "Guardian", guardian);

        Map<String, Float> battle = new LinkedHashMap<>();
        battle.put("physicalDamage", 6f);
        PASSIVES.put(PASSIVE_PREFIX + "Battle", battle);

        Map<String, Float> aegis = new LinkedHashMap<>();
        aegis.put("damageReduction", 0.05f);
        PASSIVES.put(PASSIVE_PREFIX + "Aegis", aegis);

        Map<String, Float> piercing = new LinkedHashMap<>();
        piercing.put("armorPenetration", 8f);
        PASSIVES.put(PASSIVE_PREFIX + "Piercing", piercing);

        Map<String, Float> bulwark = new LinkedHashMap<>();
        bulwark.put("armor", 4f);
        bulwark.put("damageReduction", 0.03f);
        PASSIVES.put(PASSIVE_PREFIX + "Bulwark", bulwark);

        Map<String, Float> sorcery = new LinkedHashMap<>();
        sorcery.put("magicPenetration", 8f);
        PASSIVES.put(PASSIVE_PREFIX + "Sorcery", sorcery);

        Map<String, Float> executioner = new LinkedHashMap<>();
        executioner.put("trueDamage", 5f);
        PASSIVES.put(PASSIVE_PREFIX + "Executioner", executioner);
    }

    public PassiveRuneSystem() {
        super(InventoryChangeEvent.class);
    }

    @Nullable
    @Override
    public Query<EntityStore> getQuery() {
        return PlayerRef.getComponentType();
    }

    @Override
    public void handle(int index, @Nonnull ArchetypeChunk<EntityStore> chunk,
                       @Nonnull Store<EntityStore> store, @Nonnull CommandBuffer<EntityStore> commandBuffer,
                       @Nonnull InventoryChangeEvent event) {
        var changedType = event.getComponentType();
        boolean abilitySlotsChanged = changedType == InventoryComponent.AbilitySlots.getComponentType();
        boolean runeBagChanged = changedType == InventoryComponent.RuneBag.getComponentType();
        if (!abilitySlotsChanged && !runeBagChanged) return;

        PlayerRef playerRef = chunk.getComponent(index, PlayerRef.getComponentType());
        if (playerRef == null || playerRef.getUuid() == null) return;

        InventoryComponent.AbilitySlots slots = chunk.getComponent(
                index, InventoryComponent.AbilitySlots.getComponentType());
        InventoryComponent.RuneBag bag = chunk.getComponent(
                index, InventoryComponent.RuneBag.getComponentType());

        ItemContainer abilityContainer = abilitySlotsChanged && event.getItemContainer() != null
                ? event.getItemContainer()
                : (slots != null ? slots.getInventory() : null);
        ItemContainer bagContainer = runeBagChanged && event.getItemContainer() != null
                ? event.getItemContainer()
                : (bag != null ? bag.getInventory() : null);

        applyPassives(playerRef.getUuid(), abilityContainer, bagContainer);
    }

    /** Recomputes passives from the player's current AbilitySlots and RuneBag. */
    public static void recompute(Ref<EntityStore> playerEntityRef, Store<EntityStore> store) {
        if (playerEntityRef == null || store == null || !playerEntityRef.isValid()) return;
        PlayerRef playerRef = store.getComponent(playerEntityRef, PlayerRef.getComponentType());
        if (playerRef == null || playerRef.getUuid() == null) return;

        InventoryComponent.AbilitySlots slots = store.getComponent(
                playerEntityRef, InventoryComponent.AbilitySlots.getComponentType());
        InventoryComponent.RuneBag bag = store.getComponent(
                playerEntityRef, InventoryComponent.RuneBag.getComponentType());
        applyPassives(playerRef.getUuid(),
                slots != null ? slots.getInventory() : null,
                bag != null ? bag.getInventory() : null);
    }

    public static void applyPassives(UUID playerUuid, ItemContainer abilitySlots, ItemContainer runeBag) {
        if (playerUuid == null) return;
        CombatStatsManager manager = CombatStatsManager.get();
        if (manager == null) return;

        CombatStats stats = manager.getOrCreate(playerUuid);

        // Clear previously applied passive modifiers before rebuilding the list.
        for (String passiveId : PASSIVES.keySet()) {
            stats.removeModifier(modifierId(passiveId));
        }

        Set<String> active = selectPassiveRuneIds(
                itemIds(abilitySlots), itemIds(runeBag), PassiveRuneConfig.getMaxPassiveRunes());

        for (String itemId : active) {
            Map<String, Float> modifiers = PASSIVES.get(itemId);
            if (modifiers == null) continue;
            for (Map.Entry<String, Float> entry : modifiers.entrySet()) {
                stats.addModifier(modifierId(itemId), entry.getKey(), entry.getValue());
            }
        }
    }

    /**
     * Picks distinct known passive rune ids in priority order: AbilitySlots first, then RuneBag,
     * capped by {@code limit}.
     */
    static Set<String> selectPassiveRuneIds(Iterable<String> abilitySlotItemIds,
                                            Iterable<String> runeBagItemIds,
                                            int limit) {
        int max = Math.max(0, limit);
        Set<String> selected = new LinkedHashSet<>();
        if (max == 0) return selected;

        addPassives(abilitySlotItemIds, max, selected);
        addPassives(runeBagItemIds, max, selected);
        return selected;
    }

    private static void addPassives(Iterable<String> itemIds, int max, Set<String> selected) {
        if (itemIds == null) return;
        for (String itemId : itemIds) {
            if (selected.size() >= max) return;
            if (itemId == null || !PASSIVES.containsKey(itemId)) continue;
            selected.add(itemId);
        }
    }

    private static List<String> itemIds(ItemContainer container) {
        List<String> ids = new ArrayList<>();
        if (container == null) return ids;
        for (short slot = 0; slot < container.getCapacity(); slot++) {
            ItemStack item = container.getItemStack(slot);
            if (item == null || item.isEmpty() || item.getItemId() == null) continue;
            ids.add(item.getItemId());
        }
        return ids;
    }

    private static String modifierId(String itemId) {
        return "rune_" + itemId;
    }
}
