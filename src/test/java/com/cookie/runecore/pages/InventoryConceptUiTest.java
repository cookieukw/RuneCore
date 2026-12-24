package com.cookie.runecore.pages;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertTrue;

class InventoryConceptUiTest {

    private static final Path UI_DIR = Path.of("src/main/resources/Common/UI/Custom/Pages");
    private static final Path UI = UI_DIR.resolve("InventoryConcept.ui");

    @Test
    void uiDeclaresEveryGridAndPanel() throws Exception {
        String ui = Files.readString(UI);
        for (String id : new String[]{"InventoryRoot", "CharacterPanel", "CharacterPreview", "StoragePanel",
                "ArmorGrid", "UtilityGrid", "StorageGrid", "HotbarHoneycomb",
                "UtilityGridActive", "ToolGridActive",
                "ItemInfoPanel", "InfoPreviewSlot",
                "InfoName", "InfoDesc", "InfoMeta", "StatsBox",
                "StatHealthBar", "StatManaBar", "StatStaminaBar",
                "StatArmor", "StatMagicResist", "StatDamageReduction", "StatShield",
                "StatPhysicalDamage", "StatMagicDamage",
                "TabCraft", "TabBackpack", "TabRuneBag", "TabMemories",
                "CraftingPanel", "RecipeGrid", "RecipeOutputIcon", "RecipeName", "RecipeDesc",
                "RecipeIngredients", "CraftButton", "Craft10Button", "CraftAllButton",
                "BackpackPanel", "BackpackGrid", "BackpackLocked",
                "RuneBagPanel", "RuneBagGrid", "MemoriesPanel", "MemoriesLocked",
                "CursorInfo", "CloseButton", "ActiveHotbar1", "ActiveHotbar9"}) {
            assertTrue(ui.contains("#" + id), "missing #" + id);
        }
        for (int i = 0; i < InventoryConceptPage.HOTBAR_SLOTS; i++) {
            assertTrue(ui.contains("ItemGrid #HotbarGrid" + (i + 1)), "missing hotbar grid " + (i + 1));
        }
        assertTrue(ui.contains("InventorySectionId: -2"), "storage grid must bind to section -2");
        assertTrue(ui.contains("InventorySectionId: -3"), "armor grid must bind to section -3");
        assertTrue(ui.contains("InventorySectionId: -5"), "utility grid must bind to section -5");
        assertTrue(ui.contains("InventorySectionId: -9"), "backpack grid must bind to section -9");
        assertTrue(ui.contains("InventorySectionId: -12"), "rune bag grid must bind to section -12");
        for (int i = 0; i < InventoryConceptPage.HOTBAR_SLOTS; i++) {
            assertTrue(ui.contains("InventorySectionId: " + InventoryConceptPage.hotbarCardSection(i)),
                    "hotbar card " + i + " needs a unique synthetic section id");
        }
        assertTrue(ui.contains("InventorySectionId: " + InventoryConceptPage.UTILITY_ACTIVE_CARD_SECTION));
        assertTrue(ui.contains("InventorySectionId: " + InventoryConceptPage.TOOL_ACTIVE_CARD_SECTION));
        assertTrue(InventoryConceptPage.keyForSection(InventoryConceptPage.hotbarCardSection(4)).equals("hotbar"));
        assertTrue(InventoryConceptPage.keyForSection(InventoryConceptPage.UTILITY_ACTIVE_CARD_SECTION).equals("utility"));
        assertTrue(InventoryConceptPage.keyForSection(InventoryConceptPage.TOOL_ACTIVE_CARD_SECTION).equals("tool"));
        assertTrue(ui.contains("AreItemsDraggable: true"), "grids must allow native drag");
    }

    @Test
    void referencedInventoryTexturesExist() throws Exception {
        String ui = Files.readString(UI);
        Matcher m = Pattern.compile("\\b(?:TexturePath|Background|SlotBackground)\\s*:\\s*\"([^\"]+)\"").matcher(ui);
        while (m.find()) {
            String rel = m.group(1);
            if (!rel.endsWith(".png")) continue;
            assertTrue(Files.isRegularFile(UI_DIR.resolve(rel).normalize()), "missing texture " + rel);
        }
    }

    @Test
    void inputActionAndPageWireNativeDragEvents() throws Exception {
        String action = Files.readString(Path.of("src/main/resources/Server/InputActions/RuneCore_OpenInventory.json"));
        assertTrue(action.contains("\"I\""));
        String page = Files.readString(Path.of("src/main/java/com/cookie/runecore/pages/InventoryConceptPage.java"));
        assertTrue(!page.contains("CustomUIEventBindingType.MouseEntered"), "MouseEntered nos slots causa crash de hover no cliente");
        for (String ev : new String[]{"Activating", "SlotClicking", "SlotClickPressWhileDragging",
                "SlotClickReleaseWhileDragging", "Dropped", "SlotMouseDragCompleted",
                "SlotDoubleClicking", "DragCancelled"}) {
            assertTrue(page.contains("CustomUIEventBindingType." + ev), "missing " + ev);
        }
        assertTrue(!page.contains("nativeAlreadyMoved"),
                "the client does not move custom-page containers; server must perform every drop");
        assertTrue(page.contains("case \"release\", \"dropped\" ->"),
                "only Dropped/target release may move the stack");
        assertTrue(page.contains("case \"dragcomplete\" ->"),
                "SlotMouseDragCompleted is a source-slot completion notification and must not move");
        assertTrue(!page.contains("case \"release\", \"dropped\", \"dragcomplete\""),
                "dragcomplete must not run handleRelease or it sends the item back to source");
        String ui = Files.readString(UI);
        assertTrue(!ui.contains("ItemSlotButton"), "não usar ItemSlotButton (bug de hover no cliente)");
    }

    @Test
    void everyDeclaredUiIdIsAlphanumeric() throws Exception {
        Pattern idPattern = Pattern.compile("#([A-Za-z0-9_]+)\\s*\\{");
        try (var stream = Files.walk(Path.of("src/main/resources/Common/UI/Custom"))) {
            for (Path file : stream.filter(p -> p.toString().endsWith(".ui")).toList()) {
                String ui = Files.readString(file);
                Matcher m = idPattern.matcher(ui);
                while (m.find()) {
                    assertTrue(m.group(1).matches("[A-Za-z0-9]+"),
                            "ID com underscore/quebra de parser em " + file + ": #" + m.group(1));
                }
            }
        }
    }
    @Test
    void sourceChangeDetectionDoesNotUseEmptyStackQuantity() throws Exception {
        // ItemStack.EMPTY reports quantity 1 in Hytale, so comparing quantities alone missed
        // single-item moves (armor/tools/unique items) and duplicated them. Keep the explicit
        // emptiness-aware helper in place and prevent the old comparison from coming back.
        String page = Files.readString(Path.of("src/main/java/com/cookie/runecore/pages/InventoryConceptPage.java"));
        assertTrue(page.contains("sourceChanged(slot, remaining)"), "right/double click must use sourceChanged");
        assertTrue(page.contains("static boolean sourceChanged(ItemStack before, ItemStack remaining)"));
        assertTrue(!page.contains("remaining.getQuantity() != slot.getQuantity()"),
                "ItemStack.EMPTY has quantity 1; this comparison duplicates single items");
        assertTrue(page.contains("armorSlotFor("), "armor items should route to their matching armor slot");
        assertTrue(page.contains("removeFromSlot(srcC, srcIndex, source.getQuantity())"),
                "moving armor out must remove the native armor slot, not only replace it with EMPTY");
    }

}
