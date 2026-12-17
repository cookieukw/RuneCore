package com.cookie.runecore.systems;

import com.cookie.runecore.api.CombatStats;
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
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Applies RuneCore passive runes while they sit in the player's native AbilitySlots.
 * <p>
 * Passive runes are ordinary Support ability items whose item id starts with
 * {@code RuneCore_Passive_}. They still occupy a support slot and are valid for the native
 * ability bench, but their RuneCore bonus lives in {@code CombatStats} rather than in the
 * ability attribute snapshot.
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
        if (event.getComponentType() != InventoryComponent.AbilitySlots.getComponentType()) return;

        PlayerRef playerRef = chunk.getComponent(index, PlayerRef.getComponentType());
        if (playerRef == null || playerRef.getUuid() == null) return;

        applyPassives(playerRef.getUuid(), event.getItemContainer());
    }

    /** Recomputes passives from the player's current AbilitySlots; safe to call on join and after changes. */
    public static void recompute(Ref<EntityStore> playerEntityRef, Store<EntityStore> store) {
        if (playerEntityRef == null || store == null || !playerEntityRef.isValid()) return;
        PlayerRef playerRef = store.getComponent(playerEntityRef, PlayerRef.getComponentType());
        if (playerRef == null || playerRef.getUuid() == null) return;

        InventoryComponent.AbilitySlots slots = store.getComponent(
                playerEntityRef, InventoryComponent.AbilitySlots.getComponentType());
        applyPassives(playerRef.getUuid(), slots != null ? slots.getInventory() : null);
    }

    public static void applyPassives(UUID playerUuid, ItemContainer abilitySlots) {
        if (playerUuid == null) return;
        CombatStatsManager manager = CombatStatsManager.get();
        if (manager == null) return;

        CombatStats stats = manager.getOrCreate(playerUuid);

        // Clear previously applied passive modifiers before rebuilding the list.
        for (String passiveId : PASSIVES.keySet()) {
            stats.removeModifier(modifierId(passiveId));
        }
        if (abilitySlots == null) return;

        for (short slot = 0; slot < abilitySlots.getCapacity(); slot++) {
            ItemStack item = abilitySlots.getItemStack(slot);
            if (item == null || item.isEmpty() || item.getItemId() == null) continue;
            String itemId = item.getItemId();
            if (!itemId.startsWith(PASSIVE_PREFIX)) continue;

            Map<String, Float> modifiers = PASSIVES.get(itemId);
            if (modifiers == null) continue;
            for (Map.Entry<String, Float> entry : modifiers.entrySet()) {
                stats.addModifier(modifierId(itemId), entry.getKey(), entry.getValue());
            }
        }
    }

    private static String modifierId(String itemId) {
        return "rune_" + itemId;
    }
}
