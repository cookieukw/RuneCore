package com.cookie.runecore.system;

import com.cookie.runecore.api.*;
import com.cookie.runecore.content.CoreEffects;
import com.cookie.runecore.content.CoreEssences;
import com.cookie.runecore.content.CoreSpells;
import com.cookie.runecore.content.EquipmentRegistry;
import com.cookie.runecore.content.SpellArt;
import com.cookie.runecore.systems.PlayerModelGuard;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.modules.entitystats.EntityStatMap;
import com.hypixel.hytale.server.core.modules.entitystats.EntityStatValue;
import com.hypixel.hytale.server.core.modules.entitystats.asset.DefaultEntityStatTypes;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.logging.Logger;

public class RuneCore {

    private static final Logger LOG = Logger.getLogger("RuneCore");
    private static final RuneCore INSTANCE = new RuneCore();

    private final Map<String, Essence> essenceRegistry = new HashMap<>();
    private final Map<RuneElement, List<Essence>> essencesByElement = new EnumMap<>(RuneElement.class);
    private final Map<String, GameResource> resourceRegistry = new HashMap<>();
    private final Map<String, RuneEffect> effectRegistry = new HashMap<>();
    private final Map<String, String> assetToEffectId = new HashMap<>();
    private final Map<String, Spell> spellRegistry = new HashMap<>();
    private final Map<String, List<String>> grimoireRegistry = new HashMap<>();
    private final Map<UUID, Map<String, Long>> spellCooldowns = new ConcurrentHashMap<>();

    private final Map<String, List<Consumer<CastContext>>> eventListeners = new HashMap<>();

    private RuneCore() {
    }

    public static RuneCore get() {
        return INSTANCE;
    }

    public void registerEssence(Essence essence) {
        essenceRegistry.put(essence.id(), essence);
        essencesByElement.computeIfAbsent(essence.element(), k -> new ArrayList<>()).add(essence);
    }

    public void registerResource(GameResource res) {
        resourceRegistry.put(res.id(), res);
    }

    public void registerEffect(RuneEffect effect) {
        effectRegistry.put(effect.getId(), effect);
        if (effect.getAssetPath() != null) {
            assetToEffectId.put(effect.getAssetPath().toLowerCase(Locale.ROOT), effect.getId());
        }
    }

    public void registerSpell(Spell spell) {
        spellRegistry.put(spell.getId(), spell);
    }

    public Spell getSpell(String id) {
        return id == null ? null : spellRegistry.get(id);
    }

    public Collection<Spell> getSpells() {
        return Collections.unmodifiableCollection(spellRegistry.values());
    }

    public void registerGrimoire(String itemId, List<String> spellIds) {
        if (itemId == null || spellIds == null) return;
        grimoireRegistry.put(itemId.toLowerCase(Locale.ROOT), List.copyOf(spellIds));
    }

    /**
     * Resolves the spell list for a held grimoire item. Unregistered books/spellbooks fall back
     * to the default RuneCore grimoire so other mods' books still work.
     */
    public List<String> getGrimoireSpells(String itemId) {
        if (itemId == null) return List.of();
        List<String> exact = grimoireRegistry.get(itemId.toLowerCase(Locale.ROOT));
        if (exact != null) return exact;
        String lower = itemId.toLowerCase(Locale.ROOT);
        if (lower.contains("grimoire") || lower.contains("spellbook")) {
            return grimoireRegistry.getOrDefault("runecore_grimoire", List.of());
        }
        return List.of();
    }

    public boolean hasGrimoire(String itemId) {
        return !getGrimoireSpells(itemId).isEmpty();
    }

    public RuneEffect getEffect(String id) {
        return effectRegistry.get(id);
    }

    public Collection<String> getEffectIds() {
        return Collections.unmodifiableSet(effectRegistry.keySet());
    }

    public List<Essence> getEssencesForElement(RuneElement element) {
        return Collections.unmodifiableList(essencesByElement.getOrDefault(element, List.of()));
    }

    public String getEffectIdByAsset(String assetName) {
        return assetToEffectId.get(assetName.toLowerCase(Locale.ROOT));
    }

    public void on(String eventType, Consumer<CastContext> listener) {
        eventListeners.computeIfAbsent(eventType, k -> new ArrayList<>()).add(listener);
    }

    private void emit(String eventType, CastContext ctx) {
        if (eventListeners.containsKey(eventType)) {
            for (Consumer<CastContext> listener : eventListeners.get(eventType)) {
                listener.accept(ctx);
            }
        }
    }

    public void initDefaults() {
        // 1. Register Resource
        GameResource mana = new GameResource("arcane_mana", 100.0, 5.0, "burnout");
        registerResource(mana);

        // Initialize Core Content
        CoreEssences.init();
        CoreEffects.init();
        CoreSpells.init();
        EquipmentRegistry.init();
    }

    /**
     * Backwards-compatible boolean cast entry point. Prefer {@link #castSpellResult(String, CastContext)}
     * when you want to show the player why a cast failed.
     */
    public boolean castSpell(String spellId, CastContext ctx) {
        return castSpellResult(spellId, ctx).success();
    }

    public CastResult castSpellResult(String spellId, CastContext ctx) {
        Spell spell = spellRegistry.get(spellId);
        if (spell == null) {
            LOG.warning("Spell not found: " + spellId);
            return CastResult.failure(
                    Message.translation("runecore.cast.unknown_spell").param("spell", spellId),
                    "Unknown spell: " + spellId);
        }

        if (!spell.checkConditions(ctx)) {
            LOG.fine("Spell condition failed: " + spellId);
            return CastResult.failure(
                    Message.translation("runecore.cast.conditions_not_met"),
                    "Spell conditions not met.");
        }

        boolean freeCast = isFreeCast(ctx);
        Ref<EntityStore> casterRef = ctx.source != null ? ctx.source.getReference() : null;
        UUID casterId = ctx.source != null ? ctx.source.getUuid() : null;

        if (!freeCast && ctx.source != null) {
            CastResult resourceFailure = validateAndConsumeResources(spell, casterRef, casterId);
            if (resourceFailure != null) {
                return resourceFailure;
            }
        }

        if (casterRef != null) {
            PlayerModelGuard.watch(casterRef, spellId);
        }
        SpellArt.cast(spellId, ctx);
        emit("spell:pre_cast", ctx);
        emit("resource:consume", ctx);

        for (String effectId : spell.getEffectIds()) {
            RuneEffect effect = effectRegistry.get(effectId);
            if (effect == null) continue;

            Integer durationOverride = spell.getEffectDurationTicks(effectId);
            if (durationOverride != null) {
                ctx.metadata.put("durationOverrideTicks", durationOverride);
            } else {
                ctx.metadata.remove("durationOverrideTicks");
            }

            try {
                effect.execute(ctx);
                emit("effect:applied", ctx);
            } finally {
                ctx.metadata.remove("durationOverrideTicks");
            }
        }

        if (!freeCast && casterId != null && spell.getCooldownTicks() > 0) {
            long readyAt = System.currentTimeMillis() + spell.getCooldownTicks() * 50L;
            spellCooldowns.computeIfAbsent(casterId, k -> new ConcurrentHashMap<>())
                    .put(spellId, readyAt);
        }

        emit("spell:post_cast", ctx);
        return CastResult.ok("Cast " + spellId);
    }

    /**
     * Free casts bypass RuneCore resource validation and cooldown bookkeeping. Native ability
     * runes are paid by Hytale's ability chain; grimoire demo casts are explicitly flagged by the
     * temporary admin test cycle. Neither touches normal cooldown entries.
     */
    static boolean isFreeCast(CastContext ctx) {
        return ctx != null && (Boolean.TRUE.equals(ctx.metadata.get("nativeAbility"))
                || Boolean.TRUE.equals(ctx.metadata.get("demoCast")));
    }

    /** Remaining cooldown in ticks, for commands/UIs. */
    public int getRemainingCooldownTicks(UUID playerId, String spellId) {
        if (playerId == null || spellId == null) return 0;
        Map<String, Long> cooldowns = spellCooldowns.get(playerId);
        if (cooldowns == null) return 0;
        Long readyAt = cooldowns.get(spellId);
        if (readyAt == null) return 0;
        long remainingMs = readyAt - System.currentTimeMillis();
        return remainingMs <= 0 ? 0 : (int) Math.ceil(remainingMs / 50.0);
    }

    public void clearCooldowns(UUID playerId) {
        if (playerId != null) spellCooldowns.remove(playerId);
    }

    private CastResult validateAndConsumeResources(Spell spell, Ref<EntityStore> casterRef, UUID casterId) {
        if (casterId != null) {
            int remaining = getRemainingCooldownTicks(casterId, spell.getId());
            if (remaining > 0) {
                String seconds = String.format(Locale.ROOT, "%.1f", remaining / 20.0);
                return CastResult.failure(
                        Message.translation("runecore.cast.on_cooldown").param("seconds", seconds),
                        "On cooldown (" + seconds + "s).");
            }
        }

        if (casterRef == null || !casterRef.isValid()) {
            return null;
        }
        Store<EntityStore> store = casterRef.getStore();
        if (store == null) return null;

        int manaCost = 0;
        for (Map.Entry<String, Integer> entry : spell.getResourceCost().entrySet()) {
            if (entry.getKey().equalsIgnoreCase("mana") || entry.getKey().equalsIgnoreCase("arcane_mana")) {
                manaCost += Math.max(0, entry.getValue());
            }
        }

        EntityStatMap statMap = store.getComponent(casterRef, EntityStatMap.getComponentType());
        EntityStatValue manaValue = statMap != null ? statMap.get(DefaultEntityStatTypes.getMana()) : null;
        if (manaCost > 0) {
            if (manaValue == null || manaValue.get() < manaCost) {
                float current = manaValue != null ? manaValue.get() : 0f;
                String currentText = String.format(Locale.ROOT, "%.0f", current);
                String costText = String.format(Locale.ROOT, "%.0f", (float) manaCost);
                return CastResult.failure(
                        Message.translation("runecore.cast.not_enough_mana")
                                .param("current", currentText)
                                .param("cost", costText),
                        "Not enough mana (" + currentText + "/" + costText + ").");
            }
        }

        Map<RuneElement, Integer> remainingEssences = new EnumMap<>(RuneElement.class);
        for (Map.Entry<RuneElement, Integer> entry : spell.getEssenceCost().entrySet()) {
            if (entry.getValue() != null && entry.getValue() > 0) {
                remainingEssences.put(entry.getKey(), entry.getValue());
            }
        }

        List<ItemContainer> containers = inventoryContainers(store, casterRef);
        if (!remainingEssences.isEmpty()) {
            Map<RuneElement, Integer> found = new EnumMap<>(RuneElement.class);
            for (ItemContainer container : containers) {
                for (short slot = 0; slot < container.getCapacity(); slot++) {
                    ItemStack stack = container.getItemStack(slot);
                    if (stack == null || stack.isEmpty()) continue;
                    RuneElement element = essenceElementOf(stack.getItemId());
                    if (element == null || !remainingEssences.containsKey(element)) continue;
                    found.merge(element, stack.getQuantity(), Integer::sum);
                }
            }
            for (Map.Entry<RuneElement, Integer> entry : remainingEssences.entrySet()) {
                int have = found.getOrDefault(entry.getKey(), 0);
                int needed = entry.getValue();
                if (have < needed) {
                    RuneElement element = entry.getKey();
                    Message localized = Message.translation("runecore.cast.missing_essence")
                            .param("essence", Message.translation(essenceNameKey(element)))
                            .param("have", have)
                            .param("needed", needed);
                    return CastResult.failure(localized,
                            "Missing essence: " + element.name().toLowerCase(Locale.ROOT)
                                    + " (" + have + "/" + needed + ").");
                }
            }
        }

        // All checks passed: consume mana and essences.
        if (manaCost > 0 && statMap != null && manaValue != null) {
            statMap.setStatValue(DefaultEntityStatTypes.getMana(), manaValue.get() - manaCost);
        }

        if (!remainingEssences.isEmpty()) {
            for (ItemContainer container : containers) {
                for (short slot = 0; slot < container.getCapacity(); slot++) {
                    ItemStack stack = container.getItemStack(slot);
                    if (stack == null || stack.isEmpty()) continue;
                    RuneElement element = essenceElementOf(stack.getItemId());
                    if (element == null) continue;
                    Integer needed = remainingEssences.get(element);
                    if (needed == null || needed <= 0) continue;

                    int take = Math.min(needed, stack.getQuantity());
                    int left = stack.getQuantity() - take;
                    container.setItemStackForSlot(slot, left > 0 ? stack.withQuantity(left) : ItemStack.EMPTY);
                    remainingEssences.put(element, needed - take);
                }
            }
        }
        return null;
    }

    private RuneElement essenceElementOf(String itemId) {
        if (itemId == null) return null;
        Essence essence = essenceRegistry.get(itemId);
        return essence != null ? essence.element() : null;
    }

    /** Localized item-name translation key for an element's registered essence. */
    String essenceNameKey(RuneElement element) {
        if (element != null) {
            List<Essence> essences = essencesByElement.get(element);
            if (essences != null && !essences.isEmpty()) {
                return "server.items." + essences.get(0).id() + ".name";
            }
            String name = element.name();
            String pascal = name.charAt(0) + name.substring(1).toLowerCase(Locale.ROOT);
            return "server.items.Ingredient_" + pascal + "_Essence.name";
        }
        return "server.items.Ingredient_Fire_Essence.name";
    }

    private static List<ItemContainer> inventoryContainers(Store<EntityStore> store, Ref<EntityStore> ref) {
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
}
