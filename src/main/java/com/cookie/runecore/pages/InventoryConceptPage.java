package com.cookie.runecore.pages;

import com.cookie.runecore.systems.ui.RuneCoreHud;
import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.ExtraInfo;
import com.hypixel.hytale.codec.schema.SchemaContext;
import com.hypixel.hytale.codec.schema.config.Schema;
import org.bson.BsonString;
import org.bson.BsonValue;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.builtin.crafting.component.CraftingManager;
import com.hypixel.hytale.protocol.BenchRequirement;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.item.config.Item;
import com.hypixel.hytale.server.core.asset.type.item.config.CraftingRecipe;
import com.cookie.runecore.api.CombatStats;
import com.cookie.runecore.systems.CombatStatsManager;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.MaterialQuantity;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.modules.entitystats.EntityStatMap;
import com.hypixel.hytale.server.core.modules.entitystats.EntityStatValue;
import com.hypixel.hytale.server.core.modules.entitystats.asset.DefaultEntityStatTypes;
import com.hypixel.hytale.server.core.ui.ItemGridSlot;
import com.hypixel.hytale.server.core.ui.PatchStyle;
import com.hypixel.hytale.server.core.ui.Value;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

/**
 * Inventário concept do RuneCore (Fase 2): grades nativas {@code ItemGrid} com
 * {@code InventorySectionId} + {@code AreItemsDraggable}, permitindo arrastar e soltar itens
 * como no inventário vanilla, além de clique para selecionar/trocar, clique direito para
 * transferência rápida e duplo clique para mover entre armazenamento e hotbar.
 * <p>
 * O servidor escuta os eventos de slot ({@code SlotClicking}, {@code SlotClickReleaseWhileDragging},
 * {@code SlotDoubleClicking}, {@code DragCancelled}) e aplica as transações via {@link ItemContainer},
 * atualizando as listas {@code .Slots} de cada grade.
 */
public class InventoryConceptPage extends InteractiveCustomUIPage<InventoryConceptPage.PageEvent> {

    private static final String UI = "Pages/InventoryConcept.ui";
    private static final Logger LOG = Logger.getLogger("RuneCore");
    private static final Value<String> TAB_STYLE = Value.ref(UI, "TabButtonStyle");
    private static final Value<String> TAB_ACTIVE_STYLE = Value.ref(UI, "TabButtonActiveStyle");
    private static final Value<String> BUTTON_LABEL_STYLE = Value.ref(UI, "ButtonLabelStyle");
    private static final Value<String> BUTTON_LABEL_DISABLED_STYLE = Value.ref(UI, "ButtonLabelDisabledStyle");
    private static final Value<String> INGREDIENT_OK_STYLE = Value.ref(UI, "IngredientOkStyle");
    private static final Value<String> INGREDIENT_MISSING_STYLE = Value.ref(UI, "IngredientMissingStyle");
    private static final Value<PatchStyle> RECIPE_SELECTED_OVERLAY = Value.ref(UI, "RecipeSelectedOverlay");
    private static final Value<PatchStyle> RECIPE_SELECTED_BACKGROUND = Value.ref(UI, "RecipeSelectedBackground");
    /** Aceita string OU número (o cliente manda PressedMouseButton como int: 1=esquerdo, 3=direito). */
    private static final Codec<String> FLEX_STRING = new Codec<>() {
        @Override
        public String decode(BsonValue value, ExtraInfo extraInfo) {
            if (value == null || value.isNull()) return null;
            if (value.isString()) return value.asString().getValue();
            if (value.isNumber()) return Integer.toString(value.asNumber().intValue());
            if (value.isBoolean()) return Boolean.toString(value.asBoolean().getValue());
            return value.toString();
        }

        @Override
        public BsonValue encode(String value, ExtraInfo extraInfo) {
            return new BsonString(value == null ? "" : value);
        }

        @Override
        public Schema toSchema(SchemaContext context) {
            return Codec.STRING.toSchema(context);
        }
    };
    public static final String STORAGE = "storage";
    public static final String HOTBAR = "hotbar";
    public static final String ARMOR = "armor";
    public static final String UTILITY = "utility";
    public static final String TOOL = "tool";
    public static final String BACKPACK = "backpack";
    public static final String RUNEBAG = "runebag";
    public static final int STORAGE_SLOTS = 36;
    public static final int HOTBAR_SLOTS = 9;
    public static final int ARMOR_SLOTS = 4;
    public static final int UTILITY_SLOTS = 4;
    /** Synthetic section ids for 1x1 card grids so a native drag identifies its exact slot. */
    public static final int HOTBAR_CARD_SECTION_BASE = -1001;
    public static final int UTILITY_ACTIVE_CARD_SECTION = -1100;
    public static final int TOOL_ACTIVE_CARD_SECTION = -1200;

    /** Section id used by HotbarGrid(1..9) (slot0 0..8). */
    public static int hotbarCardSection(int slot0) {
        return HOTBAR_CARD_SECTION_BASE - slot0;
    }

    private ItemStack inspected = ItemStack.EMPTY;
    /** Click-selected slot (for click-to-move/swap), empty when none. */
    private String selectedKey = null;
    private int selectedIndex = -1;
    /** Origin of an in-progress drag gesture (SlotClickPressWhileDragging). */
    private String dragOriginKey = null;
    private int dragOriginIndex = -1;
    /** Deduplicates Dropped + SlotClickReleaseWhileDragging emitted for the same drop. */
    private String lastDropSignature = "";
    private long lastDropHandledAt = 0L;
    /** Last slot lists sent to the client, keyed by grid selector (command reduction). */
    private final Map<String, String> lastGridState = new HashMap<>();
    private String activeTab = "craft";
    private String lastTab = null;
    private String selectedRecipeId = null;
    private static volatile List<CraftingRecipe> pocketRecipes;

    public InventoryConceptPage(@Nonnull PlayerRef playerRef) {
        super(playerRef, CustomPageLifetime.CanDismiss, PageEvent.CODEC);
    }

    /** Opens (or toggles) the custom inventory page for the player. */
    public static void toggle(PlayerRef playerRef) {
        if (playerRef == null || !playerRef.isValid()) return;
        Ref<EntityStore> ref = playerRef.getReference();
        if (ref == null || !ref.isValid()) return;
        Store<EntityStore> store = ref.getStore();
        if (store == null) return;
        Player player = store.getComponent(ref, Player.getComponentType());
        if (player == null || player.getPageManager() == null) return;
        World world = store.getExternalData() != null ? store.getExternalData().getWorld() : null;
        if (world == null) return;
        world.execute(() -> {
            if (!ref.isValid()) return;
            if (player.getPageManager().getCustomPage() instanceof InventoryConceptPage) {
                player.getPageManager().closePage(ref, store);
                return;
            }
            player.getPageManager().openCustomPage(ref, store, new InventoryConceptPage(playerRef));
        });
    }

    @Override
    public void build(@Nonnull Ref<EntityStore> ref,
                      @Nonnull UICommandBuilder builder,
                      @Nonnull UIEventBuilder events,
                      @Nonnull Store<EntityStore> store) {
        builder.append(UI);
        events.addEventBinding(CustomUIEventBindingType.Activating, "#CloseButton",
                EventData.of("Action", "close"));

        // Grades de vários slots: alvo vem de SlotIndex (posição da grade).
        bindGrid(events, "#StorageGrid", STORAGE, "");
        bindGrid(events, "#ArmorGrid", ARMOR, "");
        bindGrid(events, "#UtilityGrid", UTILITY, "");
        // Cada losango da hotbar é uma grade 1x1: alvo fixo no EventData.
        for (int i = 0; i < HOTBAR_SLOTS; i++) {
            bindGrid(events, "#HotbarGrid" + (i + 1), HOTBAR, String.valueOf(i));
        }
        bindGrid(events, "#UtilityGridActive", UTILITY, "active");
        bindGrid(events, "#ToolGridActive", TOOL, "active");
        bindGrid(events, "#BackpackGrid", BACKPACK, "");
        bindGrid(events, "#RuneBagGrid", RUNEBAG, "");

        events.addEventBinding(CustomUIEventBindingType.Activating, "#TabCraft",
                EventData.of("Action", "tab").append("Tab", "craft"));
        events.addEventBinding(CustomUIEventBindingType.Activating, "#TabBackpack",
                EventData.of("Action", "tab").append("Tab", "backpack"));
        events.addEventBinding(CustomUIEventBindingType.Activating, "#TabRuneBag",
                EventData.of("Action", "tab").append("Tab", "runebag"));
        events.addEventBinding(CustomUIEventBindingType.Activating, "#TabMemories",
                EventData.of("Action", "tab").append("Tab", "memories"));
        events.addEventBinding(CustomUIEventBindingType.Activating, "#CraftButton",
                EventData.of("Action", "craft").append("Amount", "1"));
        events.addEventBinding(CustomUIEventBindingType.Activating, "#Craft10Button",
                EventData.of("Action", "craft").append("Amount", "10"));
        events.addEventBinding(CustomUIEventBindingType.Activating, "#CraftAllButton",
                EventData.of("Action", "craft").append("Amount", "all"));
        events.addEventBinding(CustomUIEventBindingType.SlotClicking, "#RecipeGrid",
                EventData.of("Action", "recipe"), false);

        lastGridState.clear();
        lastTab = null;
        applyStaticTexts(builder);
        refreshAll(ref, store, builder);
    }

    private static void bindGrid(UIEventBuilder events, String selector, String container, String fixedIndex) {
        events.addEventBinding(CustomUIEventBindingType.SlotClicking, selector,
                gridEvent("press", container, fixedIndex), false);
        events.addEventBinding(CustomUIEventBindingType.SlotClickPressWhileDragging, selector,
                gridEvent("dragpress", container, fixedIndex), false);
        events.addEventBinding(CustomUIEventBindingType.SlotClickReleaseWhileDragging, selector,
                gridEvent("release", container, fixedIndex), false);
        // ModernStorage/CustomInventory show the native drop callback can arrive as Dropped or
        // SlotMouseDragCompleted depending on the gesture; both must lead to the same move.
        events.addEventBinding(CustomUIEventBindingType.Dropped, selector,
                gridEvent("dropped", container, fixedIndex), false);
        events.addEventBinding(CustomUIEventBindingType.SlotMouseDragCompleted, selector,
                gridEvent("dragcomplete", container, fixedIndex), false);
        events.addEventBinding(CustomUIEventBindingType.SlotDoubleClicking, selector,
                gridEvent("double", container, fixedIndex), false);
        events.addEventBinding(CustomUIEventBindingType.DragCancelled, selector,
                EventData.of("Action", "cancel"), false);
    }

    private static EventData gridEvent(String action, String container, String fixedIndex) {
        return EventData.of("Action", action)
                .append("Container", container)
                .append("Index", fixedIndex == null ? "" : fixedIndex);
    }

    private String tr(String key, Object... keyValues) {
        return UiText.tr(playerRef, key, keyValues);
    }

    /** Textos fixos da página, sempre resolvidos no idioma do jogador (nada hardcoded no .ui). */
    private void applyStaticTexts(UICommandBuilder b) {
        b.set("#CharacterTitle.Text", tr("runecore.inventory.title.character"));
        b.set("#StorageTitle.Text", tr("runecore.inventory.title.inventory"));
        b.set("#ItemInfoTitle.Text", tr("runecore.inventory.title.item_info"));
        b.set("#CraftingTitle.Text", tr("runecore.inventory.title.crafting"));
        b.set("#BackpackTitle.Text", tr("runecore.inventory.title.backpack"));
        b.set("#RuneBagTitle.Text", tr("runecore.inventory.title.runebag"));
        b.set("#MemoriesTitle.Text", tr("runecore.inventory.title.memories"));
        b.set("#ArmorLabel.Text", tr("runecore.inventory.label.armor"));
        b.set("#UtilityLabel.Text", tr("runecore.inventory.label.utility"));
        b.set("#StatHealthLabel.Text", tr("runecore.inventory.stat.health"));
        b.set("#StatManaLabel.Text", tr("runecore.inventory.stat.mana"));
        b.set("#StatStaminaLabel.Text", tr("runecore.inventory.stat.stamina"));
        b.set("#CaptionArmor.Text", tr("runecore.inventory.stat.armor"));
        b.set("#CaptionMagicResist.Text", tr("runecore.inventory.stat.magic_resist"));
        b.set("#CaptionDamageReduction.Text", tr("runecore.inventory.stat.damage_reduction"));
        b.set("#CaptionShield.Text", tr("runecore.inventory.stat.shield"));
        b.set("#CaptionPhysicalDamage.Text", tr("runecore.inventory.stat.physical_damage"));
        b.set("#CaptionMagicDamage.Text", tr("runecore.inventory.stat.magic_damage"));
        b.set("#InfoEmpty.Text", tr("runecore.inventory.info.empty"));
        b.set("#BackpackLocked.Text", tr("runecore.inventory.backpack.locked"));
        b.set("#MemoriesLocked.Text", tr("runecore.inventory.memories.locked"));
        b.set("#CloseLabel.Text", tr("runecore.inventory.button.close"));
        b.set("#CraftLabel.Text", tr("runecore.inventory.button.craft"));
        b.set("#Craft10Label.Text", tr("runecore.inventory.button.craft10"));
        b.set("#CraftAllLabel.Text", tr("runecore.inventory.button.craft_all"));
        b.set("#TabCraft.TooltipText", tr("runecore.inventory.tab.craft"));
        b.set("#TabBackpack.TooltipText", tr("runecore.inventory.tab.backpack"));
        b.set("#TabRuneBag.TooltipText", tr("runecore.inventory.tab.runebag"));
        b.set("#TabMemories.TooltipText", tr("runecore.inventory.tab.memories"));
        for (int i = 0; i < 4; i++) {
            b.set("#Ingredient" + i + ".Text", "");
        }
    }

    @Override
    public void handleDataEvent(@Nonnull Ref<EntityStore> ref,
                                @Nonnull Store<EntityStore> store,
                                @Nonnull String data) {
        LOG.info("[RuneCore-Inv] event " + data);
        super.handleDataEvent(ref, store, data);
    }

    @Override
    public void handleDataEvent(@Nonnull Ref<EntityStore> ref,
                                @Nonnull Store<EntityStore> store,
                                @Nonnull PageEvent event) {
        if (event == null) return;
        String action = event.action == null ? "" : event.action.toLowerCase(Locale.ROOT);
        if ("close".equals(action)) {
            clearSelection();
            close();
            return;
        }
        if ("cancel".equals(action)) {
            clearSelection();
            return;
        }
        if ("tab".equals(action)) {
            String tab = event.tab == null ? "craft" : event.tab.toLowerCase(Locale.ROOT);
            if (tab.equals("craft") || tab.equals("backpack") || tab.equals("runebag") || tab.equals("memories")) {
                activeTab = tab;
            }
            UICommandBuilder update = new UICommandBuilder();
            refreshAll(ref, store, update);
            sendUpdate(update, false);
            return;
        }
        if ("recipe".equals(action)) {
            List<CraftingRecipe> recipes = pocketRecipes();
            if (event.slotIndex != null && event.slotIndex >= 0 && event.slotIndex < recipes.size()) {
                selectedRecipeId = recipes.get(event.slotIndex).getId();
            }
            UICommandBuilder update = new UICommandBuilder();
            refreshAll(ref, store, update);
            sendUpdate(update, false);
            return;
        }
        if ("craft".equals(action)) {
            handleCraft(store, ref, event.amount);
            UICommandBuilder update = new UICommandBuilder();
            refreshAll(ref, store, update);
            sendUpdate(update, false);
            return;
        }
        String key = event.container == null ? "" : event.container.toLowerCase(Locale.ROOT);
        ItemContainer container = container(store, ref, key);
        if (container == null) return;

        String fixed = event.fixedIndex == null ? "" : event.fixedIndex.trim();
        int index;
        if (!fixed.isEmpty()) {
            index = resolveIndex(store, ref, key, container, fixed);
        } else if (event.slotIndex != null) {
            index = event.slotIndex;
        } else if (event.targetSlotIndex != null) {
            index = event.targetSlotIndex;
        } else if (event.sourceSlotId != null) {
            index = event.sourceSlotId;
        } else if (event.dragSourceSlotId != null) {
            index = event.dragSourceSlotId;
        } else {
            index = resolveIndex(store, ref, key, container, "-1");
        }

        if ("dragpress".equals(action)) {
            // The client sends the drag origin here for real drag gestures (which do not emit
            // SlotClicking on the source). The grid binding identifies 1x1 hotbar/utility/tool
            // slots via its fixed Index, so remember it before the drop callback arrives.
            Integer section = dragSectionId(event);
            Integer slot = dragSlotId(event);
            String originKey = key;
            int originIndex = index;
            if (section != null && slot != null) {
                String fromSection = keyForSection(section);
                if (fromSection != null) {
                    originKey = fromSection;
                    if (!(fixed.isEmpty() && sameSectionContainer(fromSection, key))) {
                        originIndex = slot;
                    }
                }
            }
            if (originKey != null && !originKey.isEmpty() && originIndex >= 0) {
                dragOriginKey = originKey;
                dragOriginIndex = originIndex;
            }
            return;
        }
        if (index < 0 || index >= container.getCapacity()) {
            if ("release".equals(action) || "dropped".equals(action) || "dragcomplete".equals(action)) {
                clearSelection();
            }
            return;
        }

        boolean refresh = true;
        switch (action) {
            case "press" -> {
                boolean changed = handlePress(store, ref, key, container, index, event);
                if (!changed) {
                    // Selection-only press: do not rewrite .Slots while a drag may start.
                    UICommandBuilder update = new UICommandBuilder();
                    refreshSelection(update);
                    sendUpdate(update, false);
                    return;
                }
            }
            case "release", "dropped" ->
                    handleRelease(store, ref, key, container, index, event);
            case "dragcomplete" -> {
                // SlotMouseDragCompleted is a completion notification emitted on the SOURCE
                // grid with the SOURCE SlotIndex after Dropped already handled the target.
                // Moving here would immediately send the item back to where it started.
                dragOriginKey = null;
                dragOriginIndex = -1;
                clearSelection();
                return;
            }
            case "double" -> {
                handleDoubleClick(store, ref, key, container, index);
                clearSelection();
            }
            default -> {
                return;
            }
        }

        if (refresh) {
            UICommandBuilder update = new UICommandBuilder();
            refreshAll(ref, store, update);
            sendUpdate(update, false);
        }
    }

    private static boolean sameSectionContainer(String container, String sectionKey) {
        // Fixed 1x1 grids (hotbar diamonds / active utility / active tool) already know the exact
        // slot through the EventData "Index", so keep it when the section matches the grid key.
        return sectionKey != null && sectionKey.equals(container);
    }

    @Override
    public void onDismiss(@Nonnull Ref<EntityStore> ref, @Nonnull Store<EntityStore> store) {
        clearSelection();
        dragOriginKey = null;
        dragOriginIndex = -1;
        super.onDismiss(ref, store);
    }

    // ------------------------------------------------------------------ //
    // Interactions
    // ------------------------------------------------------------------ //

    /** Returns true when the press changed inventory and the full page needs a refresh. */
    private boolean handlePress(Store<EntityStore> store, Ref<EntityStore> ref,
                                String key, ItemContainer container, int index, PageEvent event) {
        dragOriginKey = null;
        dragOriginIndex = -1;
        if (isRightButton(event)) {
            handleRightClick(store, ref, key, container, index);
            return true;
        }
        return handleLeftClick(store, ref, key, container, index);
    }

    /** Resolves the handedness of the native drag gesture and moves the dragged quantity. */
    private void handleRelease(Store<EntityStore> store, Ref<EntityStore> ref,
                               String key, ItemContainer container, int index, PageEvent event) {
        String originKey = dragOriginKey;
        int originIndex = dragOriginIndex;
        dragOriginKey = null;
        dragOriginIndex = -1;
        clearSelection();

        Integer section = dragSectionId(event);
        Integer slot = dragSlotId(event);
        String srcKey = section == null ? null : keyForSection(section);
        int srcIndex = slot == null ? -1 : slot;

        // Prefer the origin captured on SlotClickPressWhileDragging for 1x1 fixed grids
        // (hotbar diamonds, active utility/tool) where the native section slot id can collapse
        // to 0. For ordinary grids the event's own source fields are authoritative.
        if (originKey != null && originIndex >= 0) {
            if (srcKey == null) {
                srcKey = originKey;
                srcIndex = originIndex;
            } else if (originKey.equals(srcKey) && isFixedSlotCard(srcKey)) {
                srcIndex = originIndex;
            }
        }
        if (srcKey == null || (srcIndex < 0 && !isCardSection(section))) return;

        ItemContainer srcContainer = container(store, ref, srcKey);
        if (srcContainer == null) return;
        if (section != null) {
            int cardSlot = -1;
            if (section <= HOTBAR_CARD_SECTION_BASE && section >= HOTBAR_CARD_SECTION_BASE - 8) {
                cardSlot = HOTBAR_CARD_SECTION_BASE - section;
            } else if (section == UTILITY_ACTIVE_CARD_SECTION) {
                cardSlot = resolveIndex(store, ref, UTILITY, srcContainer, "active");
            } else if (section == TOOL_ACTIVE_CARD_SECTION) {
                cardSlot = resolveIndex(store, ref, TOOL, srcContainer, "active");
            }
            if (cardSlot >= 0 && cardSlot < srcContainer.getCapacity()) srcIndex = cardSlot;
        }
        ItemStack currentSource = stackAt(srcContainer, srcIndex);
        String dragItemId = dragItemId(event);
        int dragQuantity = dragQuantity(event);
        String rawSignature = srcKey + ":" + srcIndex + ">" + key + ":" + index
                + ":" + dragItemId + "x" + dragQuantity;
        if (rawSignature.equals(lastDropSignature)
                && System.currentTimeMillis() - lastDropHandledAt < 400L) {
            return;
        }
        boolean ambiguousSource = isCardSection(section)
                || (originKey != null && originIndex >= 0 && !isCardSection(section));
        if (ambiguousSource && (currentSource.isEmpty()
                || (dragItemId != null && currentSource.getItemId() != null
                    && !dragItemId.equals(currentSource.getItemId())))) {
            int matched = uniqueMatchingSlot(srcContainer, dragItemId, dragQuantity);
            if (matched >= 0) {
                srcIndex = matched;
                currentSource = stackAt(srcContainer, matched);
            }
        }
        if (currentSource.isEmpty()) {
            LOG.warning("[RuneCore-Inv] drag drop ignored: source empty section=" + section
                    + " slot=" + slot + " item=" + dragItemId);
            inspected = stackAt(container, index);
            return;
        }
        if (srcKey.equals(key) && srcIndex == index) {
            inspected = currentSource;
            return;
        }

        int dstIndex = index;
        if (ARMOR.equals(key)) {
            int armorSlot = armorSlotFor(currentSource);
            if (armorSlot < 0) return;
            dstIndex = armorSlot;
        }

        lastDropSignature = rawSignature;
        lastDropHandledAt = System.currentTimeMillis();
        ItemStack result;
        if (dragQuantity > 0 && dragQuantity < currentSource.getQuantity()) {
            result = moveQuantity(store, ref, srcKey, srcIndex, key, dstIndex, dragQuantity);
        } else {
            result = moveOrSwap(store, ref, srcKey, srcIndex, key, dstIndex);
        }
        inspected = result == null || result.isEmpty() ? currentSource : result;
    }

    private static Integer dragSectionId(PageEvent event) {
        if (event.dragSourceInventorySectionId != null) return event.dragSourceInventorySectionId;
        if (event.sourceInventorySectionId != null) return event.sourceInventorySectionId;
        return null;
    }

    private static Integer dragSlotId(PageEvent event) {
        if (event.dragSourceSlotId != null) return event.dragSourceSlotId;
        if (event.sourceSlotId != null) return event.sourceSlotId;
        if (event.dragSourceItemGridIndex != null) return event.dragSourceItemGridIndex;
        if (event.sourceItemGridIndex != null) return event.sourceItemGridIndex;
        return null;
    }

    private static String dragItemId(PageEvent event) {
        if (event.dragItemStackId != null && !event.dragItemStackId.isBlank()) return event.dragItemStackId;
        if (event.itemStackId != null && !event.itemStackId.isBlank()) return event.itemStackId;
        return null;
    }

    private static int dragQuantity(PageEvent event) {
        if (event.dragItemStackQuantity != null && event.dragItemStackQuantity > 0) {
            return event.dragItemStackQuantity;
        }
        if (event.itemStackQuantity != null && event.itemStackQuantity > 0) {
            return event.itemStackQuantity;
        }
        return 0;
    }

    /** Sections whose 1x1 cards can collapse DragSourceSlotId to the card-local index. */
    private static boolean isFixedSlotCard(String container) {
        return HOTBAR.equals(container) || UTILITY.equals(container) || TOOL.equals(container);
    }

    private static boolean isCardSection(Integer section) {
        if (section == null) return false;
        return (section <= HOTBAR_CARD_SECTION_BASE && section >= HOTBAR_CARD_SECTION_BASE - 8)
                || section == UTILITY_ACTIVE_CARD_SECTION
                || section == TOOL_ACTIVE_CARD_SECTION;
    }

    /** Finds a unique source slot when the event's slot id was ambiguous (1x1 cards). */
    private static int uniqueMatchingSlot(ItemContainer container, String itemId, int quantity) {
        if (container == null || itemId == null || itemId.isBlank()) return -1;
        int found = -1;
        for (int i = 0; i < container.getCapacity(); i++) {
            ItemStack stack = stackAt(container, i);
            if (stack.isEmpty() || !itemId.equals(stack.getItemId())) continue;
            if (quantity > 0 && stack.getQuantity() < quantity) continue;
            if (found >= 0) return -1;
            found = i;
        }
        return found;
    }

    /** Moves only {@code quantity} items, merging into the destination when possible. */
    private ItemStack moveQuantity(Store<EntityStore> store, Ref<EntityStore> ref,
                                   String srcKey, int srcIndex, String dstKey, int dstIndex, int quantity) {
        ItemContainer srcC = container(store, ref, srcKey);
        ItemContainer dstC = container(store, ref, dstKey);
        if (srcC == null || dstC == null) return ItemStack.EMPTY;
        if (srcKey.equals(dstKey) && srcIndex == dstIndex) return stackAt(dstC, dstIndex);
        if (srcIndex < 0 || srcIndex >= srcC.getCapacity() || dstIndex < 0 || dstIndex >= dstC.getCapacity()) {
            return stackAt(dstC, dstIndex);
        }
        ItemStack source = stackAt(srcC, srcIndex);
        if (source.isEmpty() || quantity <= 0) return source;
        if (quantity >= source.getQuantity()) {
            return moveOrSwap(store, ref, srcKey, srcIndex, dstKey, dstIndex);
        }
        ItemStack target = stackAt(dstC, dstIndex);
        if (!target.isEmpty() && !canMerge(target, source)) return source;
        int space = target.isEmpty()
                ? maxStack(source)
                : maxStack(target) - target.getQuantity();
        int moving = Math.min(space, quantity);
        if (moving <= 0) return source;
        ItemStack nextTarget = target.isEmpty()
                ? source.withQuantity(moving)
                : target.withQuantity(target.getQuantity() + moving);
        if (!setSlot(dstC, dstIndex, nextTarget)) return source;
        int left = source.getQuantity() - moving;
        if (!setSlot(srcC, srcIndex, left > 0 ? source.withQuantity(left) : ItemStack.EMPTY)) {
            setSlot(dstC, dstIndex, target);
            return source;
        }
        return stackAt(dstC, dstIndex);
    }

    static String keyForSection(int sectionId) {
        if (sectionId <= HOTBAR_CARD_SECTION_BASE && sectionId >= HOTBAR_CARD_SECTION_BASE - 8) {
            return HOTBAR;
        }
        if (sectionId == UTILITY_ACTIVE_CARD_SECTION) return UTILITY;
        if (sectionId == TOOL_ACTIVE_CARD_SECTION) return TOOL;
        return switch (sectionId) {
            case -1 -> HOTBAR;
            case -2 -> STORAGE;
            case -3 -> ARMOR;
            case -5 -> UTILITY;
            case -8 -> TOOL;
            case -9 -> BACKPACK;
            case -12 -> RUNEBAG;
            default -> null;
        };
    }

    /** Returns the native armor slot (0..3) for an armor item, or -1 for other items. */
    private static int armorSlotFor(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return -1;
        try {
            Item item = stack.getItem();
            if (item == null || item.getArmor() == null || item.getArmor().getArmorSlot() == null) {
                return -1;
            }
            return item.getArmor().getArmorSlot().ordinal();
        } catch (RuntimeException e) {
            return -1;
        }
    }

    /** True when a source stack was emptied or reduced by a move into another container. */
    static boolean sourceChanged(ItemStack before, ItemStack remaining) {
        if (before == null || before.isEmpty()) return false;
        if (remaining == null || remaining.isEmpty()) return true;
        if (before.getItemId() == null || !before.getItemId().equals(remaining.getItemId())) return true;
        return remaining.getQuantity() < before.getQuantity();
    }

    private boolean handleLeftClick(Store<EntityStore> store, Ref<EntityStore> ref,
                                    String key, ItemContainer container, int index) {
        ItemStack slot = stackAt(container, index);
        boolean hasSelection = selectedKey != null && selectedIndex >= 0;
        if (!hasSelection) {
            if (slot.isEmpty()) {
                clearSelection();
                inspected = ItemStack.EMPTY;
                return false;
            }
            selectedKey = key;
            selectedIndex = index;
            inspected = slot;
            return false;
        }
        if (key.equals(selectedKey) && index == selectedIndex) {
            clearSelection();
            inspected = slot;
            return false;
        }
        String dstKey = key;
        int dstIndex = index;
        if (ARMOR.equals(dstKey)) {
            ItemContainer selectedContainer = container(store, ref, selectedKey);
            int armorSlot = armorSlotFor(selectedContainer == null ? ItemStack.EMPTY
                    : stackAt(selectedContainer, selectedIndex));
            if (armorSlot >= 0) dstIndex = armorSlot;
        }
        inspected = moveOrSwap(store, ref, selectedKey, selectedIndex, dstKey, dstIndex);
        clearSelection();
        return true;
    }

    /** Moves/merges/swaps the stack at (srcKey, srcIndex) into (dstKey, dstIndex). */
    private ItemStack moveOrSwap(Store<EntityStore> store, Ref<EntityStore> ref,
                                 String srcKey, int srcIndex, String dstKey, int dstIndex) {
        ItemContainer srcC = container(store, ref, srcKey);
        ItemContainer dstC = container(store, ref, dstKey);
        if (srcC == null || dstC == null) return ItemStack.EMPTY;
        if (srcKey.equals(dstKey) && srcIndex == dstIndex) return stackAt(dstC, dstIndex);
        if (srcIndex < 0 || srcIndex >= srcC.getCapacity() || dstIndex < 0 || dstIndex >= dstC.getCapacity()) {
            return stackAt(dstC, dstIndex);
        }
        ItemStack source = stackAt(srcC, srcIndex);
        if (source.isEmpty()) return stackAt(dstC, dstIndex);
        ItemStack target = stackAt(dstC, dstIndex);
        if (target.isEmpty()) {
            if (setSlot(dstC, dstIndex, source)) {
                // Armor slots are backed by a native equipment container.  Replacing that
                // slot with ItemStack.EMPTY can be rejected by the container, leaving the
                // newly-added storage copy in place and duplicating the equipped item.
                // Remove the exact source stack and only keep the destination when the
                // source really changed.
                if (!removeFromSlot(srcC, srcIndex, source.getQuantity())) {
                    setSlot(dstC, dstIndex, target);
                }
            }
            return stackAt(dstC, dstIndex);
        }
        if (canMerge(target, source)) {
            int space = maxStack(target) - target.getQuantity();
            if (space > 0) {
                int move = Math.min(space, source.getQuantity());
                if (setSlot(dstC, dstIndex, target.withQuantity(target.getQuantity() + move))) {
                    int left = source.getQuantity() - move;
                    setSlot(srcC, srcIndex, left > 0 ? source.withQuantity(left) : ItemStack.EMPTY);
                }
                return stackAt(dstC, dstIndex);
            }
        }
        if (setSlot(dstC, dstIndex, source)) {
            if (setSlot(srcC, srcIndex, target)) {
                return stackAt(dstC, dstIndex);
            }
            // Rollback destination if source could not receive the previous item.
            setSlot(dstC, dstIndex, target);
        }
        return stackAt(dstC, dstIndex);
    }

    private void handleRightClick(Store<EntityStore> store, Ref<EntityStore> ref,
                                  String key, ItemContainer container, int index) {
        ItemStack slot = stackAt(container, index);
        clearSelection();
        if (slot.isEmpty()) {
            inspected = ItemStack.EMPTY;
            return;
        }
        inspected = slot;

        // Right-click armor pieces to equip them into their matching armor slot.
        if (!ARMOR.equals(key)) {
            int armorSlot = armorSlotFor(slot);
            if (armorSlot >= 0) {
                ItemStack equipped = moveOrSwap(store, ref, key, index, ARMOR, armorSlot);
                if (equipped != null && !equipped.isEmpty()) inspected = equipped;
                return;
            }
        }

        String targetKey = STORAGE.equals(key) ? HOTBAR : STORAGE;
        ItemContainer target = container(store, ref, targetKey);
        if (target == null) return;
        ItemStack remaining = moveInto(target, slot);
        if (sourceChanged(slot, remaining)) {
            setSlot(container, index, remaining);
        }
    }

    private void handleDoubleClick(Store<EntityStore> store, Ref<EntityStore> ref,
                                   String key, ItemContainer container, int index) {
        ItemStack slot = stackAt(container, index);
        clearSelection();
        if (slot.isEmpty()) {
            inspected = ItemStack.EMPTY;
            return;
        }
        inspected = slot;

        if (!ARMOR.equals(key)) {
            int armorSlot = armorSlotFor(slot);
            if (armorSlot >= 0) {
                ItemStack equipped = moveOrSwap(store, ref, key, index, ARMOR, armorSlot);
                if (equipped != null && !equipped.isEmpty()) inspected = equipped;
                return;
            }
        }

        String targetKey = switch (key) {
            case STORAGE -> HOTBAR;
            case HOTBAR, ARMOR, UTILITY, TOOL -> STORAGE;
            default -> STORAGE;
        };
        ItemContainer target = container(store, ref, targetKey);
        if (target == null) return;
        ItemStack remaining = moveInto(target, slot);
        if (sourceChanged(slot, remaining)) {
            setSlot(container, index, remaining);
        }
    }

    private static boolean isRightButton(PageEvent event) {
        for (String value : new String[]{event.mouseButton, event.pressedMouseButton,
                event.dragPressedMouseButton, event.clickMouseButton, event.button}) {
            if (value == null) continue;
            String v = value.trim().toLowerCase(Locale.ROOT);
            if (v.contains("right") || "3".equals(v)) return true;
        }
        return false;
    }

    private void clearSelection() {
        selectedKey = null;
        selectedIndex = -1;
    }

    private static ItemStack moveInto(ItemContainer target, ItemStack stack) {
        if (stack == null || stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack remaining = stack;
        short capacity = target.getCapacity();
        for (int i = 0; i < capacity && !remaining.isEmpty(); i++) {
            ItemStack existing = stackAt(target, i);
            if (existing.isEmpty() || !canMerge(existing, remaining)) continue;
            int space = maxStack(existing) - existing.getQuantity();
            if (space <= 0) continue;
            int move = Math.min(space, remaining.getQuantity());
            if (setSlot(target, i, existing.withQuantity(existing.getQuantity() + move))) {
                int left = remaining.getQuantity() - move;
                remaining = left > 0 ? remaining.withQuantity(left) : ItemStack.EMPTY;
            }
        }
        for (int i = 0; i < capacity && !remaining.isEmpty(); i++) {
            if (!stackAt(target, i).isEmpty()) continue;
            if (setSlot(target, i, remaining)) {
                remaining = ItemStack.EMPTY;
            }
        }
        return remaining;
    }

    // ------------------------------------------------------------------ //
    // UI sync
    // ------------------------------------------------------------------ //

    private void refreshAll(Ref<EntityStore> ref, Store<EntityStore> store, UICommandBuilder builder) {
        syncGrid(builder, "#StorageGrid", container(store, ref, STORAGE), STORAGE_SLOTS);
        ItemContainer armor = container(store, ref, ARMOR);
        syncGrid(builder, "#ArmorGrid", armor, ARMOR_SLOTS);
        for (int i = 0; i < ARMOR_SLOTS; i++) {
            boolean empty = armor == null || stackAt(armor, i).isEmpty();
            builder.set("#ArmorEmpty" + i + ".Visible", empty);
        }
        syncGrid(builder, "#UtilityGrid", container(store, ref, UTILITY), UTILITY_SLOTS);

        ItemContainer backpack = container(store, ref, BACKPACK);
        int backpackCapacity = backpack == null ? 0 : backpack.getCapacity();
        builder.set("#BackpackGrid.Visible", backpackCapacity > 0);
        builder.set("#BackpackLocked.Visible", backpackCapacity <= 0);
        if (backpackCapacity > 0) {
            syncGrid(builder, "#BackpackGrid", backpack, backpackCapacity);
        }
        ItemContainer runeBag = container(store, ref, RUNEBAG);
        int runeBagCapacity = runeBag == null ? 0 : runeBag.getCapacity();
        if (runeBagCapacity > 0) {
            syncGrid(builder, "#RuneBagGrid", runeBag, runeBagCapacity);
        }

        ItemContainer hotbar = container(store, ref, HOTBAR);
        for (int i = 0; i < HOTBAR_SLOTS; i++) {
            ItemStack stack = hotbar == null ? ItemStack.EMPTY : stackAt(hotbar, i);
            syncSingleGrid(builder, "#HotbarGrid" + (i + 1), stack);
        }
        ItemContainer utility = container(store, ref, UTILITY);
        int uIdx = utility == null ? -1 : resolveIndex(store, ref, UTILITY, utility, "active");
        syncSingleGrid(builder, "#UtilityGridActive",
                utility == null || uIdx < 0 ? ItemStack.EMPTY : stackAt(utility, uIdx));
        ItemContainer tool = container(store, ref, TOOL);
        int tIdx = tool == null ? -1 : resolveIndex(store, ref, TOOL, tool, "active");
        syncSingleGrid(builder, "#ToolGridActive",
                tool == null || tIdx < 0 ? ItemStack.EMPTY : stackAt(tool, tIdx));

        syncActiveHotbar(store, ref, builder);
        updateTabs(builder, store, ref);
        updateCrafting(builder, store, ref);
        updateStats(store, ref, builder);
        updateInfo(builder);
        builder.set("#CursorInfo.Text", selectionHint());
    }

    private void updateTabs(UICommandBuilder builder, Store<EntityStore> store, Ref<EntityStore> ref) {
        boolean craft = "craft".equals(activeTab);
        boolean backpack = "backpack".equals(activeTab);
        boolean runebag = "runebag".equals(activeTab);
        boolean memories = "memories".equals(activeTab);
        builder.set("#CraftingPanel.Visible", craft);
        builder.set("#BackpackPanel.Visible", backpack);
        builder.set("#RuneBagPanel.Visible", runebag);
        builder.set("#MemoriesPanel.Visible", memories);
        builder.set("#TabCraftNormal.Visible", !craft);
        builder.set("#TabCraftActive.Visible", craft);
        ItemContainer backpackContainer = container(store, ref, BACKPACK);
        boolean backpackUnlocked = backpackContainer != null && backpackContainer.getCapacity() > 0;
        builder.set("#TabBackpackLocked.Visible", !backpackUnlocked);
        builder.set("#TabBackpackUnlocked.Visible", backpackUnlocked);
        if (!activeTab.equals(lastTab)) {
            builder.set("#TabCraft.Style", craft ? TAB_ACTIVE_STYLE : TAB_STYLE);
            builder.set("#TabBackpack.Style", backpack ? TAB_ACTIVE_STYLE : TAB_STYLE);
            builder.set("#TabRuneBag.Style", runebag ? TAB_ACTIVE_STYLE : TAB_STYLE);
            builder.set("#TabMemories.Style", memories ? TAB_ACTIVE_STYLE : TAB_STYLE);
            lastTab = activeTab;
        }
    }

    // ------------------------------------------------------------------ //
    // Pocket crafting
    // ------------------------------------------------------------------ //

    private static List<CraftingRecipe> pocketRecipes() {
        List<CraftingRecipe> cached = pocketRecipes;
        if (cached != null) return cached;
        synchronized (InventoryConceptPage.class) {
            if (pocketRecipes != null) return pocketRecipes;
            List<CraftingRecipe> list = new ArrayList<>();
            try {
                var map = CraftingRecipe.getAssetMap();
                if (map != null) {
                    for (CraftingRecipe recipe : map.getAssetMap().values()) {
                        if (recipe == null || recipe.getPrimaryOutput() == null) continue;
                        boolean fieldcraft = false;
                        BenchRequirement[] reqs = recipe.getBenchRequirement();
                        if (reqs != null) {
                            for (BenchRequirement req : reqs) {
                                if (req != null && req.id != null
                                        && req.id.equalsIgnoreCase(CraftingRecipe.FIELDCRAFT_REQUIREMENT)) {
                                    fieldcraft = true;
                                    break;
                                }
                            }
                        }
                        if (!fieldcraft || !hasCraftableInputs(recipe)) continue;
                        list.add(recipe);
                    }
                }
            } catch (Throwable t) {
                LOG.warning("[RuneCore-Inv] failed to load pocket recipes: " + t);
            }
            if (list.isEmpty()) {
                // Asset map may still be loading; do not poison the cache with an empty list.
                return List.of();
            }
            list.sort(Comparator.comparing(r -> {
                MaterialQuantity out = r.getPrimaryOutput();
                return out == null || out.getItemId() == null ? "" : out.getItemId();
            }));
            pocketRecipes = List.copyOf(list);
            LOG.info("[RuneCore-Inv] pocket recipes loaded: " + pocketRecipes.size());
            return pocketRecipes;
        }
    }

    /**
     * True when every input can be matched and consumed from player inventory stacks.
     * Supports exact item ids and resource type requirements (e.g. Wood_Trunk, Rock).
     */
    static boolean hasCraftableInputs(CraftingRecipe recipe) {
        if (recipe == null) return false;
        MaterialQuantity[] inputs = recipe.getInput();
        if (inputs == null || inputs.length == 0) return false;
        for (MaterialQuantity input : inputs) {
            if (!isSupportedInput(input) || input.getQuantity() <= 0) return false;
        }
        return true;
    }

    static boolean isSupportedInput(MaterialQuantity input) {
        if (input == null) return false;
        boolean hasItem = input.getItemId() != null && !input.getItemId().isBlank();
        boolean hasResource = input.getResourceTypeId() != null && !input.getResourceTypeId().isBlank();
        return hasItem || hasResource;
    }

    private CraftingRecipe selectedRecipe() {
        List<CraftingRecipe> recipes = pocketRecipes();
        if (recipes.isEmpty()) return null;
        if (selectedRecipeId != null) {
            for (CraftingRecipe recipe : recipes) {
                if (selectedRecipeId.equals(recipe.getId())) return recipe;
            }
        }
        selectedRecipeId = recipes.get(0).getId();
        return recipes.get(0);
    }

    private void updateCrafting(UICommandBuilder builder, Store<EntityStore> store, Ref<EntityStore> ref) {
        List<CraftingRecipe> recipes = pocketRecipes();
        List<ItemGridSlot> slots = new ArrayList<>();
        int limit = Math.min(recipes.size(), CRAFT_RECIPE_LIMIT);
        StringBuilder fingerprint = new StringBuilder();
        CraftingRecipe selected = selectedRecipe();
        for (int i = 0; i < limit; i++) {
            CraftingRecipe recipe = recipes.get(i);
            ItemStack output = outputStack(recipe, 1);
            ItemGridSlot slot = new ItemGridSlot();
            slot.setActivatable(true);
            boolean isSelected = selected != null && recipe.getId() != null && recipe.getId().equals(selected.getId());
            if (isSelected) {
                slot.setBackground(RECIPE_SELECTED_BACKGROUND);
                slot.setOverlay(RECIPE_SELECTED_OVERLAY);
                fingerprint.append('*');
            }
            if (output != null && !output.isEmpty()) {
                slot.setItemStack(output);
                fingerprint.append(output.getItemId()).append(';');
            } else {
                fingerprint.append("-;");
            }
            slots.add(slot);
        }
        String fp = fingerprint.toString();
        if (!fp.equals(lastGridState.get("#RecipeGrid"))) {
            lastGridState.put("#RecipeGrid", fp);
            builder.set("#RecipeGrid.Slots", slots);
        }

        if (selected == null) {
            builder.set("#RecipeOutputIcon.Visible", false);
            builder.set("#RecipeName.Text", tr("runecore.inventory.craft.none"));
            builder.set("#RecipeDesc.Text", "");
            for (int i = 0; i < 4; i++) {
                builder.set("#Ingredient" + i + ".Text", "");
            }
            setCraftButtonState(builder, "#CraftButton", "#CraftLabel", true);
            setCraftButtonState(builder, "#Craft10Button", "#Craft10Label", true);
            setCraftButtonState(builder, "#CraftAllButton", "#CraftAllLabel", true);
            return;
        }
        ItemStack output = outputStack(selected, 1);
        if (output != null && !output.isEmpty()) {
            builder.set("#RecipeOutputIcon.Visible", true);
            builder.set("#RecipeOutputIcon.ItemId", output.getItemId());
            builder.set("#RecipeName.Text", UiText.raw(output.getDisplayName(), playerRef));
            builder.set("#RecipeDesc.Text", UiText.raw(output.getDisplayDescription(), playerRef));
        } else {
            builder.set("#RecipeOutputIcon.Visible", false);
            builder.set("#RecipeName.Text", selected.getId() == null ? "" : selected.getId());
            builder.set("#RecipeDesc.Text", "");
        }
        MaterialQuantity[] inputs = selected.getInput();
        Map<String, ItemStack[]> snapshot = snapshotInventory(store, ref);
        for (int i = 0; i < 4; i++) {
            if (inputs != null && i < inputs.length && isSupportedInput(inputs[i])) {
                MaterialQuantity input = inputs[i];
                int have = countAvailable(snapshot, input);
                int need = input.getQuantity();
                boolean enough = have >= need;
                builder.set("#Ingredient" + i + ".Text", tr("runecore.inventory.craft.ingredient_line",
                        "item", materialName(playerRef, input), "have", have, "need", need));
                builder.set("#Ingredient" + i + ".Style", enough ? INGREDIENT_OK_STYLE : INGREDIENT_MISSING_STYLE);
            } else {
                builder.set("#Ingredient" + i + ".Text", "");
            }
        }
        boolean can1 = canConsume(selected, 1, snapshot);
        boolean can10 = canConsume(selected, 10, snapshot);
        int max = maxCraftable(selected, snapshot);
        setCraftButtonState(builder, "#CraftButton", "#CraftLabel", !can1);
        setCraftButtonState(builder, "#Craft10Button", "#Craft10Label", !can10);
        setCraftButtonState(builder, "#CraftAllButton", "#CraftAllLabel", max <= 0);
    }

    private static void setCraftButtonState(UICommandBuilder builder, String buttonId, String labelId, boolean disabled) {
        builder.set(buttonId + ".Disabled", disabled);
        builder.set(labelId + ".Style", disabled ? BUTTON_LABEL_DISABLED_STYLE : BUTTON_LABEL_STYLE);
    }

    private static ItemStack outputStack(CraftingRecipe recipe, int times) {
        try {
            List<ItemStack> outputs = CraftingManager.getOutputItemStacks(recipe, times);
            if (outputs != null && !outputs.isEmpty() && outputs.get(0) != null) return outputs.get(0);
        } catch (Throwable ignored) {
        }
        try {
            MaterialQuantity out = recipe.getPrimaryOutput();
            if (out != null) {
                ItemStack stack = out.toItemStack();
                if (stack != null && !stack.isEmpty() && times > 1) return stack.withQuantity(stack.getQuantity() * times);
                return stack;
            }
        } catch (Throwable ignored) {
        }
        return ItemStack.EMPTY;
    }

    private static String itemName(PlayerRef playerRef, String itemId) {
        try {
            ItemStack stack = new ItemStack(itemId, 1);
            String name = UiText.raw(stack.getDisplayName(), playerRef);
            if (name != null && !name.isBlank()) return name;
        } catch (Throwable ignored) {
        }
        return itemId;
    }

    private static final String[] CRAFT_CONTAINERS = {STORAGE, HOTBAR, BACKPACK, RUNEBAG};
    private static final int CRAFT_RECIPE_LIMIT = 20;

    private static String materialName(PlayerRef playerRef, MaterialQuantity input) {
        if (input == null) return "";
        String itemId = input.getItemId();
        if (itemId != null && !itemId.isBlank()) return itemName(playerRef, itemId);
        String resourceId = input.getResourceTypeId();
        if (resourceId == null || resourceId.isBlank()) return "";
        String key = "resourceType." + resourceId + ".name";
        String localized = UiText.tr(playerRef, key);
        if (localized == null || localized.isBlank() || localized.equals(key)) {
            return resourceId.replace('_', ' ');
        }
        return localized;
    }

    /** Copies every craftable container to a per-slot snapshot, preserving container order. */
    private static Map<String, ItemStack[]> snapshotInventory(Store<EntityStore> store, Ref<EntityStore> ref) {
        Map<String, ItemStack[]> snapshots = new java.util.LinkedHashMap<>();
        for (String key : CRAFT_CONTAINERS) {
            ItemContainer c = container(store, ref, key);
            if (c == null) continue;
            int capacity = c.getCapacity();
            ItemStack[] slots = new ItemStack[capacity];
            for (int i = 0; i < capacity; i++) slots[i] = stackAt(c, i);
            snapshots.put(key, slots);
        }
        return snapshots;
    }

    private static Map<String, ItemStack[]> copySnapshot(Map<String, ItemStack[]> snapshot) {
        Map<String, ItemStack[]> copy = new java.util.LinkedHashMap<>();
        for (Map.Entry<String, ItemStack[]> entry : snapshot.entrySet()) {
            copy.put(entry.getKey(), entry.getValue().clone());
        }
        return copy;
    }

    private static boolean matchesMaterial(MaterialQuantity requirement, ItemStack stack) {
        if (requirement == null || stack == null || stack.isEmpty()) return false;
        if (requirement.getItemId() == null && requirement.getResourceTypeId() == null) return false;
        try {
            return CraftingManager.matches(requirement, stack);
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    static List<MaterialQuantity> requirementsFor(CraftingRecipe recipe, int times) {
        if (recipe == null || times <= 0) return null;
        MaterialQuantity[] inputs = recipe.getInput();
        if (inputs == null || inputs.length == 0) return null;
        List<MaterialQuantity> exact = new ArrayList<>();
        List<MaterialQuantity> generic = new ArrayList<>();
        for (MaterialQuantity input : inputs) {
            if (!isSupportedInput(input) || input.getQuantity() <= 0) return null;
            MaterialQuantity scaled = input.clone(input.getQuantity() * times);
            if (scaled.getItemId() != null && !scaled.getItemId().isBlank()) exact.add(scaled);
            else generic.add(scaled);
        }
        // Consume exact item requirements before generic resource-type ones so a stack that
        // matches both (e.g. a specific log for Wood_Trunk) is not stolen from the exact input.
        exact.addAll(generic);
        return exact;
    }

    /** Returns true if all inputs for {@code times} crafts can be removed from the snapshot. */
    static boolean consumeFromSnapshot(Map<String, ItemStack[]> snapshot,
                                       CraftingRecipe recipe, int times) {
        List<MaterialQuantity> requirements = requirementsFor(recipe, times);
        if (requirements == null) return false;
        for (MaterialQuantity requirement : requirements) {
            int remaining = requirement.getQuantity();
            for (ItemStack[] slots : snapshot.values()) {
                for (int i = 0; i < slots.length && remaining > 0; i++) {
                    ItemStack stack = slots[i];
                    if (!matchesMaterial(requirement, stack)) continue;
                    int take = Math.min(remaining, stack.getQuantity());
                    int left = stack.getQuantity() - take;
                    slots[i] = left > 0 ? stack.withQuantity(left) : ItemStack.EMPTY;
                    remaining -= take;
                }
                if (remaining <= 0) break;
            }
            if (remaining > 0) return false;
        }
        return true;
    }

    private static boolean canConsume(CraftingRecipe recipe, int times, Map<String, ItemStack[]> base) {
        if (recipe == null || times <= 0) return false;
        return consumeFromSnapshot(copySnapshot(base), recipe, times);
    }

    /** Simulates giving output stacks to the snapshot; mirrors giveItem's merge-then-empty order. */
    private static boolean distributeOutputs(Map<String, ItemStack[]> snapshot, List<ItemStack> outputs) {
        if (outputs == null || outputs.isEmpty()) return true;
        for (ItemStack output : outputs) {
            if (output == null || output.isEmpty()) continue;
            ItemStack remaining = output;
            for (ItemStack[] slots : snapshot.values()) {
                for (int i = 0; i < slots.length && !remaining.isEmpty(); i++) {
                    ItemStack existing = slots[i];
                    if (existing == null || existing.isEmpty() || !canMerge(existing, remaining)) continue;
                    int space = maxStack(existing) - existing.getQuantity();
                    if (space <= 0) continue;
                    int move = Math.min(space, remaining.getQuantity());
                    slots[i] = existing.withQuantity(existing.getQuantity() + move);
                    int left = remaining.getQuantity() - move;
                    remaining = left > 0 ? remaining.withQuantity(left) : ItemStack.EMPTY;
                }
                for (int i = 0; i < slots.length && !remaining.isEmpty(); i++) {
                    ItemStack existing = slots[i];
                    if (existing != null && !existing.isEmpty()) continue;
                    slots[i] = remaining;
                    remaining = ItemStack.EMPTY;
                }
                if (remaining.isEmpty()) break;
            }
            if (!remaining.isEmpty()) return false;
        }
        return true;
    }

    private static int countAvailable(Map<String, ItemStack[]> snapshot, MaterialQuantity requirement) {
        int total = 0;
        if (requirement == null) return 0;
        for (ItemStack[] slots : snapshot.values()) {
            for (ItemStack stack : slots) {
                if (matchesMaterial(requirement, stack)) total += stack.getQuantity();
            }
        }
        return total;
    }

    private static boolean canCraft(Store<EntityStore> store, Ref<EntityStore> ref, CraftingRecipe recipe, int times) {
        if (recipe == null || times <= 0) return false;
        return canConsume(recipe, times, snapshotInventory(store, ref));
    }

    private static int maxCraftable(Store<EntityStore> store, Ref<EntityStore> ref, CraftingRecipe recipe) {
        if (recipe == null) return 0;
        return maxCraftable(recipe, snapshotInventory(store, ref));
    }

    private static int maxCraftable(CraftingRecipe recipe, Map<String, ItemStack[]> snapshot) {
        if (recipe == null || requirementsFor(recipe, 1) == null) return 0;
        if (!consumeFromSnapshot(copySnapshot(snapshot), recipe, 1)) return 0;
        int lo = 1, hi = 999;
        while (lo < hi) {
            int mid = (lo + hi + 1) / 2;
            if (consumeFromSnapshot(copySnapshot(snapshot), recipe, mid)) lo = mid;
            else hi = mid - 1;
        }
        return lo;
    }

    private static boolean sameStack(ItemStack a, ItemStack b) {
        boolean emptyA = a == null || a.isEmpty();
        boolean emptyB = b == null || b.isEmpty();
        if (emptyA || emptyB) return emptyA == emptyB;
        if (a.getQuantity() != b.getQuantity()) return false;
        if (a.getItemId() == null ? b.getItemId() != null : !a.getItemId().equals(b.getItemId())) return false;
        try {
            return a.equals(b);
        } catch (RuntimeException ignored) {
            return true;
        }
    }

    /**
     * Applies only the slots that changed between the two snapshots, rolling back on failure.
     * Inputs and outputs are committed together so a failed craft cannot eat materials or dupe.
     */
    private boolean applySnapshotDiff(Store<EntityStore> store, Ref<EntityStore> ref,
                                      Map<String, ItemStack[]> before, Map<String, ItemStack[]> after) {
        List<String> changedKeys = new ArrayList<>();
        List<Integer> changedSlots = new ArrayList<>();
        List<ItemStack> oldStacks = new ArrayList<>();
        for (Map.Entry<String, ItemStack[]> entry : after.entrySet()) {
            String key = entry.getKey();
            ItemContainer container = container(store, ref, key);
            if (container == null) {
                rollback(store, ref, changedKeys, changedSlots, oldStacks);
                return false;
            }
            ItemStack[] previous = before.get(key);
            ItemStack[] next = entry.getValue();
            int capacity = Math.min(container.getCapacity(), next.length);
            for (int i = 0; i < capacity; i++) {
                ItemStack oldStack = previous != null && i < previous.length
                        ? previous[i] : stackAt(container, i);
                if (sameStack(oldStack, next[i])) continue;
                if (!setSlot(container, i, next[i])) {
                    rollback(store, ref, changedKeys, changedSlots, oldStacks);
                    return false;
                }
                changedKeys.add(key);
                changedSlots.add(i);
                oldStacks.add(oldStack);
            }
        }
        return true;
    }

    private void rollback(Store<EntityStore> store, Ref<EntityStore> ref,
                          List<String> keys, List<Integer> slots, List<ItemStack> oldStacks) {
        for (int i = keys.size() - 1; i >= 0; i--) {
            ItemContainer c = container(store, ref, keys.get(i));
            if (c != null) setSlot(c, slots.get(i), oldStacks.get(i));
        }
    }

    private List<ItemStack> outputStacks(CraftingRecipe recipe, int times) {
        List<ItemStack> outputs = null;
        try {
            outputs = CraftingManager.getOutputItemStacks(recipe, times);
        } catch (Throwable ignored) {
        }
        if (outputs == null || outputs.isEmpty()) {
            ItemStack fallback = outputStack(recipe, times);
            outputs = fallback == null || fallback.isEmpty() ? List.of() : List.of(fallback);
        }
        return outputs;
    }

    private void handleCraft(Store<EntityStore> store, Ref<EntityStore> ref, String amount) {
        CraftingRecipe recipe = selectedRecipe();
        if (recipe == null) return;
        Map<String, ItemStack[]> before = snapshotInventory(store, ref);
        int times;
        if ("all".equalsIgnoreCase(amount)) {
            times = maxCraftable(recipe, before);
        } else {
            try {
                times = Integer.parseInt(amount == null ? "1" : amount.trim());
            } catch (NumberFormatException e) {
                times = 1;
            }
        }
        if (times <= 0 || !canConsume(recipe, times, before)) {
            playerRef.sendMessage(Message.raw(tr("runecore.inventory.craft.ingredients_missing")));
            return;
        }
        List<ItemStack> outputs = outputStacks(recipe, times);
        if (outputs.isEmpty()) {
            playerRef.sendMessage(Message.raw(tr("runecore.inventory.craft.ingredients_missing")));
            return;
        }
        Player player = store.getComponent(ref, Player.getComponentType());
        boolean creative = player != null && player.getGameMode() == GameMode.Creative;
        Map<String, ItemStack[]> after = copySnapshot(before);
        if (!creative && !consumeFromSnapshot(after, recipe, times)) {
            playerRef.sendMessage(Message.raw(tr("runecore.inventory.craft.ingredients_missing")));
            return;
        }
        if (!distributeOutputs(after, outputs)) {
            String blocked = outputs.isEmpty() || outputs.get(0) == null
                    ? recipe.getId() : outputs.get(0).getItemId();
            playerRef.sendMessage(Message.raw(tr("runecore.inventory.error.inventory_full",
                    "item", blocked == null ? recipe.getId() : blocked)));
            return;
        }
        if (!applySnapshotDiff(store, ref, before, after)) {
            playerRef.sendMessage(Message.raw(tr("runecore.inventory.error.inventory_full",
                    "item", recipe.getId() == null ? "" : recipe.getId())));
            return;
        }
        ItemStack first = outputs.get(0);
        if (first != null && !first.isEmpty()) inspected = first;
        String name = first == null || first.isEmpty() ? recipe.getId() : itemName(playerRef, first.getItemId());
        playerRef.sendMessage(Message.raw(tr("runecore.inventory.craft.crafted", "item", name, "amount", times)));
    }

    private void syncGrid(UICommandBuilder builder, String selector, ItemContainer container, int count) {
        StringBuilder fingerprint = new StringBuilder();
        List<ItemGridSlot> slots = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            ItemStack stack = container == null ? ItemStack.EMPTY : stackAt(container, i);
            slots.add(toGridSlot(stack));
            fingerprint.append(stack.isEmpty() ? "-" : stack.getItemId() + ":" + stack.getQuantity()).append(';');
        }
        sendGridIfChanged(builder, selector, slots, fingerprint.toString());
    }

    private void syncSingleGrid(UICommandBuilder builder, String selector, ItemStack stack) {
        String fingerprint = stack == null || stack.isEmpty() ? "-" : stack.getItemId() + ":" + stack.getQuantity();
        List<ItemGridSlot> slots = List.of(toGridSlot(stack));
        sendGridIfChanged(builder, selector, slots, fingerprint);
    }

    private void sendGridIfChanged(UICommandBuilder builder, String selector,
                                   List<ItemGridSlot> slots, String fingerprint) {
        if (fingerprint.equals(lastGridState.get(selector))) return;
        lastGridState.put(selector, fingerprint);
        builder.set(selector + ".Slots", slots);
    }

    private static ItemGridSlot toGridSlot(ItemStack stack) {
        ItemGridSlot slot = new ItemGridSlot();
        slot.setActivatable(true);
        if (stack != null && !stack.isEmpty()) {
            slot.setItemStack(RuneCoreHud.displayStack(stack));
        }
        return slot;
    }

    private String selectionHint() {
        if (selectedKey == null || selectedIndex < 0) return "";
        if (inspected != null && !inspected.isEmpty()) {
            return tr("runecore.inventory.hint.selected",
                    "item", itemName(playerRef, inspected.getItemId()),
                    "quantity", inspected.getQuantity());
        }
        return tr("runecore.inventory.hint.selected_slot");
    }

    private void syncActiveHotbar(Store<EntityStore> store, Ref<EntityStore> ref, UICommandBuilder builder) {
        int active = -1;
        try {
            InventoryComponent.Hotbar hotbar = store.getComponent(ref, InventoryComponent.Hotbar.getComponentType());
            if (hotbar != null) active = hotbar.getActiveSlot();
        } catch (RuntimeException ignored) {
        }
        for (int i = 0; i < HOTBAR_SLOTS; i++) {
            builder.set("#ActiveHotbar" + (i + 1) + ".Visible", i == active);
        }
    }

    /** Selection-only refresh: safe to send while the player may be about to start a drag. */
    private void refreshSelection(UICommandBuilder builder) {
        updateInfo(builder);
        builder.set("#CursorInfo.Text", selectionHint());
    }

    private void updateInfo(UICommandBuilder builder) {
        if (inspected == null || inspected.isEmpty()) {
            builder.set("#InfoPreviewSlot.Visible", false);
            builder.set("#InfoEmpty.Visible", true);
            builder.set("#InfoName.Text", "");
            builder.set("#InfoDesc.Text", "");
            builder.set("#InfoMeta.Text", "");
            return;
        }
        String itemId = inspected.getItemId() == null ? "" : inspected.getItemId();
        String name = displayName(inspected);
        String desc = displayDescription(inspected);
        StringBuilder meta = new StringBuilder();
        meta.append("x").append(inspected.getQuantity());
        try {
            if (inspected.getMaxDurability() > 0) {
                meta.append("  |  ").append(tr("runecore.inventory.info.durability",
                        "value", Math.round(inspected.getDurability()),
                        "max", Math.round(inspected.getMaxDurability())));
            }
        } catch (RuntimeException ignored) {
        }
        try {
            if (inspected.getQualityIndex() > 0) {
                meta.append("  |  ").append(tr("runecore.inventory.info.quality",
                        "value", inspected.getQualityIndex()));
            }
        } catch (RuntimeException ignored) {
        }
        if (!itemId.isBlank()) {
            meta.append("  |  ").append(itemId);
        }
        if (!itemId.isBlank()) {
            builder.set("#InfoPreviewSlot.ItemId", itemId);
        }
        builder.set("#InfoPreviewSlot.Visible", true);
        builder.set("#InfoEmpty.Visible", false);
        builder.set("#InfoName.Text", name);
        builder.set("#InfoDesc.Text", desc);
        builder.set("#InfoMeta.Text", meta.toString());
    }

    /** Resolves a safe plain-text item name (never returns null or an unresolved key). */
    private String displayName(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return "";
        try {
            var message = stack.getDisplayName();
            String raw = UiText.raw(message, playerRef);
            if (raw != null && !raw.isBlank()) {
                String messageId = message == null ? null : message.getMessageId();
                if (messageId == null || !raw.equals(messageId)) return raw;
            }
        } catch (Throwable ignored) {
        }
        String id = stack.getItemId();
        if (id == null || id.isBlank()) return "";
        return id.replace('_', ' ');
    }

    /** Resolves a safe plain-text item description (never returns null or an unresolved key). */
    private String displayDescription(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return "";
        try {
            var message = stack.getDisplayDescription();
            String raw = UiText.raw(message, playerRef);
            if (raw != null && !raw.isBlank()) {
                String messageId = message == null ? null : message.getMessageId();
                if (messageId == null || !raw.equals(messageId)) return raw;
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    private void updateStats(Store<EntityStore> store, Ref<EntityStore> ref, UICommandBuilder builder) {
        EntityStatMap statMap = store.getComponent(ref, EntityStatMap.getComponentType());
        builder.set("#StatHealthBar.Value", statRatio(statMap, DefaultEntityStatTypes.getHealth()));
        builder.set("#StatManaBar.Value", statRatio(statMap, DefaultEntityStatTypes.getMana()));
        builder.set("#StatStaminaBar.Value", statRatio(statMap, DefaultEntityStatTypes.getStamina()));

        CombatStats stats = null;
        try {
            CombatStatsManager manager = CombatStatsManager.get();
            UUID uuid = playerRef.getUuid();
            if (manager != null && uuid != null) stats = manager.getStats(uuid);
        } catch (Throwable ignored) {
        }
        float armor = stats == null ? 0f : stats.getArmor();
        float magicResist = stats == null ? 0f : stats.getMagicResist();
        float reduction = stats == null ? 0f : stats.getDamageReduction();
        float shield = stats == null ? 0f : stats.getShieldHP();
        float maxShield = stats == null ? 0f : stats.getMaxShieldHP();
        float physDamage = stats == null ? 0f : stats.getPhysicalDamage();
        float magicDamage = stats == null ? 0f : stats.getMagicDamage();
        builder.set("#StatArmor.Text", String.valueOf(Math.round(armor)));
        builder.set("#StatMagicResist.Text", String.valueOf(Math.round(magicResist)));
        builder.set("#StatDamageReduction.Text", Math.round(reduction * 100f) + "%");
        builder.set("#StatShield.Text", Math.round(shield) + "/" + Math.round(maxShield));
        builder.set("#StatPhysicalDamage.Text", String.valueOf(Math.round(physDamage)));
        builder.set("#StatMagicDamage.Text", String.valueOf(Math.round(magicDamage)));
    }

    /** Current/max ratio clamped to 0..1 for the progress bars (same feel as the HUD bars). */
    static float statRatio(EntityStatMap statMap, int statIndex) {
        if (statMap == null) return 0f;
        EntityStatValue value = statMap.get(statIndex);
        if (value == null) return 0f;
        float max = value.getMax();
        if (!(max > 0f)) return 0f;
        float ratio = value.get() / max;
        if (Float.isNaN(ratio)) return 0f;
        return Math.max(0f, Math.min(1f, ratio));
    }

    // ------------------------------------------------------------------ //
    // Helpers
    // ------------------------------------------------------------------ //

    public static ItemContainer container(Store<EntityStore> store, Ref<EntityStore> ref, String key) {
        if (store == null || ref == null || key == null) return null;
        return switch (key) {
            case STORAGE -> {
                InventoryComponent.Storage c = store.getComponent(ref, InventoryComponent.Storage.getComponentType());
                yield c == null ? null : c.getInventory();
            }
            case HOTBAR -> {
                InventoryComponent.Hotbar c = store.getComponent(ref, InventoryComponent.Hotbar.getComponentType());
                yield c == null ? null : c.getInventory();
            }
            case ARMOR -> {
                InventoryComponent.Armor c = store.getComponent(ref, InventoryComponent.Armor.getComponentType());
                yield c == null ? null : c.getInventory();
            }
            case UTILITY -> {
                InventoryComponent.Utility c = store.getComponent(ref, InventoryComponent.Utility.getComponentType());
                yield c == null ? null : c.getInventory();
            }
            case TOOL -> {
                InventoryComponent.Tool c = store.getComponent(ref, InventoryComponent.Tool.getComponentType());
                yield c == null ? null : c.getInventory();
            }
            case BACKPACK -> {
                InventoryComponent.Backpack c = store.getComponent(ref, InventoryComponent.Backpack.getComponentType());
                yield c == null ? null : c.getInventory();
            }
            case RUNEBAG -> {
                InventoryComponent.RuneBag c = store.getComponent(ref, InventoryComponent.RuneBag.getComponentType());
                yield c == null ? null : c.getInventory();
            }
            default -> null;
        };
    }

    /**
     * Resolves an event index: either a numeric slot or {@code "active"} (active slot of the
     * Utility/Tools container, falling back to 0 when none is selected).
     */
    public static int resolveIndex(Store<EntityStore> store, Ref<EntityStore> ref, String key,
                                   ItemContainer container, String indexText) {
        if (container == null) return -1;
        if ("active".equalsIgnoreCase(indexText)) {
            int active = -1;
            try {
                if (UTILITY.equals(key)) {
                    InventoryComponent.Utility c = store.getComponent(ref, InventoryComponent.Utility.getComponentType());
                    if (c != null) active = c.getActiveSlot();
                } else if (TOOL.equals(key)) {
                    InventoryComponent.Tool c = store.getComponent(ref, InventoryComponent.Tool.getComponentType());
                    if (c != null) active = c.getActiveSlot();
                }
            } catch (RuntimeException ignored) {
            }
            if (active < 0 || active >= container.getCapacity()) return 0;
            return active;
        }
        try {
            return Integer.parseInt(indexText);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static ItemStack stackAt(ItemContainer container, int index) {
        if (container == null || index < 0 || index >= container.getCapacity()) return ItemStack.EMPTY;
        ItemStack stack = container.getItemStack((short) index);
        return stack == null ? ItemStack.EMPTY : stack;
    }

    private static boolean setSlot(ItemContainer container, int index, ItemStack stack) {
        if (container == null || index < 0 || index >= container.getCapacity()) return false;
        try {
            return container.setItemStackForSlot((short) index,
                    stack == null ? ItemStack.EMPTY : stack).succeeded();
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static boolean removeFromSlot(ItemContainer container, int index, int quantity) {
        if (container == null || index < 0 || index >= container.getCapacity() || quantity <= 0) {
            return false;
        }
        try {
            container.removeItemStackFromSlot((short) index, quantity);
            return stackAt(container, index).isEmpty()
                    || stackAt(container, index).getQuantity() < quantity;
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static boolean canMerge(ItemStack a, ItemStack b) {
        if (a == null || b == null || a.isEmpty() || b.isEmpty()) return false;
        if (a.getItemId() == null || !a.getItemId().equals(b.getItemId())) return false;
        try {
            return a.isStackableWith(b);
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static int maxStack(ItemStack stack) {
        try {
            var item = stack.getItem();
            if (item != null && item.getMaxStack() > 0) return item.getMaxStack();
        } catch (RuntimeException ignored) {
        }
        return 64;
    }

    /** Event payload sent by the ItemGrid slot bindings and the close button. */
    public static final class PageEvent {
        public static final BuilderCodec<PageEvent> CODEC = BuilderCodec
                .builder(PageEvent.class, PageEvent::new)
                .append(new KeyedCodec<String>("Action", Codec.STRING),
                        (e, v) -> e.action = v, e -> e.action)
                .add()
                .append(new KeyedCodec<String>("Container", Codec.STRING),
                        (e, v) -> e.container = v, e -> e.container)
                .add()
                .append(new KeyedCodec<String>("Index", Codec.STRING),
                        (e, v) -> e.fixedIndex = v, e -> e.fixedIndex)
                .add()
                .append(new KeyedCodec<Integer>("SlotIndex", Codec.INTEGER),
                        (e, v) -> e.slotIndex = v, e -> e.slotIndex)
                .add()
                .append(new KeyedCodec<String>("MouseButton", FLEX_STRING),
                        (e, v) -> e.mouseButton = v, e -> e.mouseButton)
                .add()
                .append(new KeyedCodec<String>("PressedMouseButton", FLEX_STRING),
                        (e, v) -> e.pressedMouseButton = v, e -> e.pressedMouseButton)
                .add()
                .append(new KeyedCodec<String>("DragPressedMouseButton", FLEX_STRING),
                        (e, v) -> e.dragPressedMouseButton = v, e -> e.dragPressedMouseButton)
                .add()
                .append(new KeyedCodec<String>("ClickMouseButton", FLEX_STRING),
                        (e, v) -> e.clickMouseButton = v, e -> e.clickMouseButton)
                .add()
                .append(new KeyedCodec<String>("Button", FLEX_STRING),
                        (e, v) -> e.button = v, e -> e.button)
                .add()
                .append(new KeyedCodec<Boolean>("ShiftHeld", Codec.BOOLEAN),
                        (e, v) -> e.shiftHeld = v, e -> e.shiftHeld)
                .add()
                .append(new KeyedCodec<Integer>("SourceInventorySectionId", Codec.INTEGER),
                        (e, v) -> e.sourceInventorySectionId = v, e -> e.sourceInventorySectionId)
                .add()
                .append(new KeyedCodec<Integer>("SourceSlotId", Codec.INTEGER),
                        (e, v) -> e.sourceSlotId = v, e -> e.sourceSlotId)
                .add()
                .append(new KeyedCodec<Integer>("DragSourceInventorySectionId", Codec.INTEGER),
                        (e, v) -> e.dragSourceInventorySectionId = v, e -> e.dragSourceInventorySectionId)
                .add()
                .append(new KeyedCodec<Integer>("DragSourceSlotId", Codec.INTEGER),
                        (e, v) -> e.dragSourceSlotId = v, e -> e.dragSourceSlotId)
                .add()
                .append(new KeyedCodec<String>("DragItemStackId", Codec.STRING),
                        (e, v) -> e.dragItemStackId = v, e -> e.dragItemStackId)
                .add()
                .append(new KeyedCodec<Integer>("DragItemStackQuantity", Codec.INTEGER),
                        (e, v) -> e.dragItemStackQuantity = v, e -> e.dragItemStackQuantity)
                .add()
                .append(new KeyedCodec<Integer>("DragSourceItemGridIndex", Codec.INTEGER),
                        (e, v) -> e.dragSourceItemGridIndex = v, e -> e.dragSourceItemGridIndex)
                .add()
                .append(new KeyedCodec<Integer>("SourceItemGridIndex", Codec.INTEGER),
                        (e, v) -> e.sourceItemGridIndex = v, e -> e.sourceItemGridIndex)
                .add()
                .append(new KeyedCodec<String>("ItemStackId", Codec.STRING),
                        (e, v) -> e.itemStackId = v, e -> e.itemStackId)
                .add()
                .append(new KeyedCodec<Integer>("ItemStackQuantity", Codec.INTEGER),
                        (e, v) -> e.itemStackQuantity = v, e -> e.itemStackQuantity)
                .add()
                .append(new KeyedCodec<Integer>("TargetSlotIndex", Codec.INTEGER),
                        (e, v) -> e.targetSlotIndex = v, e -> e.targetSlotIndex)
                .add()
                .append(new KeyedCodec<Integer>("MouseOverIndex", Codec.INTEGER),
                        (e, v) -> e.mouseOverIndex = v, e -> e.mouseOverIndex)
                .add()
                .append(new KeyedCodec<Integer>("ClickCount", Codec.INTEGER),
                        (e, v) -> e.clickCount = v, e -> e.clickCount)
                .add()
                .append(new KeyedCodec<String>("Amount", Codec.STRING),
                        (e, v) -> e.amount = v, e -> e.amount)
                .add()
                .append(new KeyedCodec<String>("Tab", Codec.STRING),
                        (e, v) -> e.tab = v, e -> e.tab)
                .add()
                .build();

        private String action;
        private String container;
        private String fixedIndex;
        private Integer slotIndex;
        private String mouseButton;
        private String pressedMouseButton;
        private String dragPressedMouseButton;
        private String clickMouseButton;
        private String button;
        private Boolean shiftHeld;
        private Integer sourceInventorySectionId;
        private Integer sourceSlotId;
        private Integer dragSourceInventorySectionId;
        private Integer dragSourceSlotId;
        private String dragItemStackId;
        private Integer dragItemStackQuantity;
        private Integer dragSourceItemGridIndex;
        private Integer sourceItemGridIndex;
        private String itemStackId;
        private Integer itemStackQuantity;
        private Integer targetSlotIndex;
        private Integer mouseOverIndex;
        private Integer clickCount;
        private String amount;
        private String tab;

        public PageEvent() {}
    }
}
