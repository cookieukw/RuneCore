package com.cookie.runecore.pages;

import com.hypixel.hytale.server.core.asset.type.item.config.CraftingRecipe;
import com.hypixel.hytale.server.core.inventory.MaterialQuantity;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InventoryCraftingTest {

    private static MaterialQuantity item(String id, int qty) {
        return new MaterialQuantity(id, null, null, qty, null);
    }

    private static MaterialQuantity resource(String id, int qty) {
        return new MaterialQuantity(null, id, null, qty, null);
    }

    private static CraftingRecipe recipe(MaterialQuantity... inputs) {
        MaterialQuantity out = item("Out_Item", 1);
        return new CraftingRecipe(inputs, out, new MaterialQuantity[]{out}, 1, null, 0f, false, 0);
    }

    @Test
    void supportsItemAndResourceInputsButNotTags() {
        assertTrue(InventoryConceptPage.hasCraftableInputs(
                recipe(item("Ingredient_Stick", 2), resource("Rubble", 2))));
        assertFalse(InventoryConceptPage.hasCraftableInputs(
                recipe(item("Ingredient_Stick", 1), new MaterialQuantity(null, null, "SomeTag", 1, null))),
                "tag-only inputs are not supported by the pocket craft transaction");
        assertFalse(InventoryConceptPage.hasCraftableInputs(recipe()),
                "a recipe without inputs must not be craftable");
        assertFalse(InventoryConceptPage.isSupportedInput(null));
        assertFalse(InventoryConceptPage.isSupportedInput(new MaterialQuantity(null, null, "SomeTag", 1, null)));
    }

    @Test
    void scalesInputsAndConsumesExactItemsBeforeResourceTypes() {
        CraftingRecipe r = recipe(resource("Wood_Trunk", 2), item("Ingredient_Stick", 1));
        List<MaterialQuantity> requirements = InventoryConceptPage.requirementsFor(r, 3);
        assertNotNull(requirements);
        assertEquals(2, requirements.size());
        assertEquals("Ingredient_Stick", requirements.get(0).getItemId());
        assertEquals(3, requirements.get(0).getQuantity());
        assertNull(requirements.get(0).getResourceTypeId());
        assertNull(requirements.get(1).getItemId());
        assertEquals("Wood_Trunk", requirements.get(1).getResourceTypeId());
        assertEquals(6, requirements.get(1).getQuantity());
    }

    @Test
    void duplicateInputsStayAsSeparateRequirementsToConsume() {
        // Recipe JSONs like HouseBlueprint list the same item twice (Deco_Scroll x1 + x1).
        // Both entries must be consumed, so requirementsFor must keep both scaled entries.
        CraftingRecipe r = recipe(item("Deco_Scroll", 1), item("Deco_Scroll", 1));
        List<MaterialQuantity> requirements = InventoryConceptPage.requirementsFor(r, 2);
        assertNotNull(requirements);
        assertEquals(2, requirements.size());
        int total = requirements.stream().mapToInt(MaterialQuantity::getQuantity).sum();
        assertEquals(4, total, "2 crafts of two scroll entries must require 4 scrolls total");
    }
}
