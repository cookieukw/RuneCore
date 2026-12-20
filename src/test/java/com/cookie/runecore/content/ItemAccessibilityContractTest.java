package com.cookie.runecore.content;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemAccessibilityContractTest {

    private static final Path ITEM_ROOT = Path.of("src/main/resources/Server/Item/Items");
    private static final Path COMMON_ROOT = Path.of("src/main/resources/Common");

    /** Vanilla Hytale ingredients/items intentionally referenced by RuneCore recipes. */
    private static final Set<String> NATIVE_INGREDIENTS = Set.of(
            "Ingredient_Bar_Cobalt", "Ingredient_Bone_Fragment", "Ingredient_Charcoal",
            "Ingredient_Crystal_Blue", "Ingredient_Crystal_Cyan", "Ingredient_Crystal_Purple",
            "Ingredient_Crystal_Red", "Ingredient_Crystal_White", "Ingredient_Crystal_Yellow",
            "Ingredient_Feathers_Blue", "Ingredient_Feathers_Dark", "Ingredient_Feathers_Light",
            "Ingredient_Feathers_Red", "Ingredient_Powder_Boom", "Plant_Bramble_Moss_Twisted",
            "Plant_Coral_Bush_Blue", "Plant_Crop_Mushroom_Cap_Green",
            "Plant_Crop_Mushroom_Cap_Poison", "Plant_Crop_Mushroom_Glowing_Blue",
            "Plant_Crop_Mushroom_Glowing_Orange", "Plant_Flower_Common_Grey",
            "Plant_Flower_Common_Pink", "Plant_Flower_Common_Red", "Potion_Empty");

    /** Vanilla bench id -> valid crafting category ids. Farmingbench is shared by two vanilla benches. */
    private static final Map<String, Set<String>> VALID_BENCH_CATEGORIES = Map.of(
            "Workbench", Set.of("Workbench_Survival", "Workbench_Tools", "Workbench_Crafting", "Workbench_Tinkering"),
            "Alchemybench", Set.of("Alchemy_Potions", "Alchemy_Potions_Misc", "Alchemy_Seeds", "Alchemy_Bombs"),
            "Farmingbench", Set.of("All", "Farming", "Seeds", "Saplings", "Essence", "Planters", "Decorative"),
            "Arcanebench", Set.of("Arcane_Portals", "Arcane_Misc"));

    /** Asset paths resolved from the vanilla Hytale pack instead of this mod. */
    private static final Set<String> NATIVE_ASSETS = Set.of(
            "Icons/ItemsGenerated/Food_Egg_DarkGreen.png",
            "Icons/ItemsGenerated/Food_Egg_LightBlue.png",
            "Icons/ItemsGenerated/Food_Egg_White.png",
            "Icons/ItemsGenerated/Ingredient_Life_Essence_Concentrated.png",
            "Icons/ItemsGenerated/Ingredient_Voidheart.png",
            "Icons/ItemsGenerated/Weapon_Spellbook_Grimoire_Purple.png",
            "Icons/ItemsGenerated/Weapon_Staff_Thorium.png",
            "Items/Consumables/Food/Egg.blockymodel",
            "Items/Consumables/Food/Egg_DarkGreen_Texture.png",
            "Items/Consumables/Food/Egg_LightBlue_Texture.png",
            "Items/Consumables/Food/Egg_White_Texture.png",
            "Items/Consumables/Potions/Potion.blockymodel",
            "Items/Consumables/Potions/Potion_Normal.blockymodel",
            "Items/Consumables/Potions/Potion_Small.blockymodel",
            "Items/Consumables/Potions/Potion_Textures/Blue.png",
            "Items/Consumables/Potions/Potion_Textures/Cyan.png",
            "Items/Consumables/Potions/Potion_Textures/Green.png",
            "Items/Consumables/Potions/Potion_Textures/Iridescent.png",
            "Items/Consumables/Potions/Potion_Textures/Orange.png",
            "Items/Consumables/Potions/Potion_Textures/Pink.png",
            "Items/Consumables/Potions/Potion_Textures/Purple.png",
            "Items/Consumables/Potions/Potion_Textures/Red.png",
            "Items/Consumables/Potions/Potion_Textures/White.png",
            "Items/Consumables/Potions/Potion_Textures/Yellow.png",
            "Items/Runes/Rune_Ability.blockymodel",
            "Items/Runes/Rune_Modifier.blockymodel",
            "Items/Weapons/Spellbook/Grimoire.blockymodel",
            "Items/Weapons/Spellbook/Grimoire_Purple_Texture.png",
            "Items/Weapons/Staff/Thorium.blockymodel",
            "Items/Weapons/Staff/Thorium_Texture.png",
            "Resources/Ingredients/Essence_Concentrated.blockymodel",
            "Resources/Ingredients/Voidheart.blockymodel",
            "Resources/Ingredients/Voidheart_Texture.png");

    @Test
    void everyRunecoreItemHasValidRecipeAndBenchContract() throws Exception {
        Map<String, JsonObject> items = loadItems();
        List<String> failures = new ArrayList<>();
        for (var entry : items.entrySet()) {
            String stem = entry.getKey();
            JsonObject json = entry.getValue();
            if (!stem.startsWith("RuneCore_")) continue;
            if (stem.equals("RuneCore_Grimoire")) {
                assertFalse(json.has("Recipe"), "legacy omni-grimoire is intentionally uncraftable");
                continue;
            }
            JsonObject recipe = json.getAsJsonObject("Recipe");
            assertNotNull(recipe, stem + " must have a recipe");
            JsonArray inputs = recipe.getAsJsonArray("Input");
            assertNotNull(inputs, stem + " Input");
            assertTrue(inputs.size() > 0, stem + " must have at least one ingredient");
            assertTrue(recipe.get("TimeSeconds").getAsDouble() > 0, stem + " craft time");
            assertTrue(recipe.has("KnowledgeRequired"), stem + " knowledge flag");
            for (JsonElement inputEl : inputs) {
                JsonObject input = inputEl.getAsJsonObject();
                String id = input.get("ItemId").getAsString();
                int qty = input.get("Quantity").getAsInt();
                if (qty <= 0) failures.add(stem + " has non-positive quantity for " + id);
                if (!items.containsKey(id) && !NATIVE_INGREDIENTS.contains(id)) {
                    failures.add(stem + " references unresolved ingredient " + id);
                }
            }
            JsonArray requirements = recipe.getAsJsonArray("BenchRequirement");
            assertNotNull(requirements, stem + " BenchRequirement");
            assertTrue(requirements.size() > 0, stem + " BenchRequirement must not be empty");
            for (JsonElement reqEl : requirements) {
                JsonObject req = reqEl.getAsJsonObject();
                String benchId = req.get("Id").getAsString();
                assertTrue(VALID_BENCH_CATEGORIES.containsKey(benchId), stem + " uses unknown bench " + benchId);
                Set<String> validCats = VALID_BENCH_CATEGORIES.get(benchId);
                for (JsonElement catEl : req.getAsJsonArray("Categories")) {
                    String cat = catEl.getAsString();
                    assertTrue(validCats.contains(cat), stem + " uses invalid bench category " + benchId + "/" + cat);
                }
            }
        }
        assertTrue(failures.isEmpty(), String.join("\n", failures));
    }

    @Test
    void everyModItemReferencesResolvableLocalOrAllowedNativeAssets() throws Exception {
        Map<String, JsonObject> items = loadItems();
        List<String> missing = new ArrayList<>();
        for (var entry : items.entrySet()) {
            String stem = entry.getKey();
            JsonObject json = entry.getValue();
            List<String> paths = new ArrayList<>();
            for (String key : List.of("Model", "Texture", "Icon")) {
                if (json.has(key) && !json.get(key).isJsonNull()) paths.add(json.get(key).getAsString());
            }
            if (json.has("BlockType") && json.get("BlockType").isJsonObject()) {
                JsonObject block = json.getAsJsonObject("BlockType");
                if (block.has("CustomModel")) paths.add(block.get("CustomModel").getAsString());
                if (block.has("CustomModelTexture")) {
                    for (JsonElement texEl : block.getAsJsonArray("CustomModelTexture")) {
                        if (texEl.isJsonObject() && texEl.getAsJsonObject().has("Texture")) {
                            paths.add(texEl.getAsJsonObject().get("Texture").getAsString());
                        }
                    }
                }
            }
            for (String path : paths) {
                if (Files.exists(COMMON_ROOT.resolve(path)) || NATIVE_ASSETS.contains(path)) continue;
                missing.add(stem + " -> " + path);
            }
        }
        assertTrue(missing.isEmpty(), "Missing asset references:\n" + String.join("\n", missing));
    }

    @Test
    void timeAndAcidEssencesHaveAccessibleWorkbenchRecipes() throws Exception {
        Map<String, JsonObject> items = loadItems();
        assertEssenceRecipe(items.get("Ingredient_Time_Essence"),
                List.of("Ingredient_Aether_Essence", "Ingredient_Mind_Essence", "Ingredient_Crystal_Essence"));
        assertEssenceRecipe(items.get("Ingredient_Acid_Essence"),
                List.of("Ingredient_Poison_Essence", "Ingredient_Water_Essence"));
        // Both are also registered player-drop essences with creature sources in MobDropSystem.
        String drops = Files.readString(Path.of("src/main/java/com/cookie/runecore/systems/MobDropSystem.java"));
        for (String essence : List.of("Ingredient_Aether_Essence", "Ingredient_Mind_Essence",
                "Ingredient_Crystal_Essence", "Ingredient_Poison_Essence", "Ingredient_Water_Essence")) {
            assertTrue(drops.contains(essence), "source essence must stay obtainable: " + essence);
        }
    }

    @Test
    void recipesHaveNoDuplicateIngredientsOrInvalidOutputQuantities() throws Exception {
        Map<String, JsonObject> items = loadItems();
        int recipeCount = 0;
        for (var entry : items.entrySet()) {
            JsonObject recipe = entry.getValue().getAsJsonObject("Recipe");
            if (recipe == null) continue;
            recipeCount++;
            Set<String> ingredientIds = new LinkedHashSet<>();
            for (JsonElement input : recipe.getAsJsonArray("Input")) {
                JsonObject obj = input.getAsJsonObject();
                String id = obj.has("ItemId") ? obj.get("ItemId").getAsString() : obj.get("ResourceTypeId").getAsString();
                assertTrue(ingredientIds.add(id), entry.getKey() + " lists duplicate ingredient " + id);
            }
            if (recipe.has("OutputQuantity")) {
                assertTrue(recipe.get("OutputQuantity").getAsInt() > 0,
                        entry.getKey() + " output quantity must be positive");
            }
            if (recipe.has("Output")) {
                assertTrue(recipe.getAsJsonArray("Output").size() > 0,
                        entry.getKey() + " explicit output list must not be empty");
            }
        }
        assertTrue(recipeCount >= 120, "all mod recipes should be audited (found " + recipeCount + ")");
    }

    private static void assertEssenceRecipe(JsonObject json, List<String> expectedInputs) {
        assertNotNull(json);
        JsonObject recipe = json.getAsJsonObject("Recipe");
        assertNotNull(recipe, "essence recipe");
        Set<String> actual = new LinkedHashSet<>();
        for (JsonElement el : recipe.getAsJsonArray("Input")) {
            actual.add(el.getAsJsonObject().get("ItemId").getAsString());
            assertEquals(1, el.getAsJsonObject().get("Quantity").getAsInt());
        }
        assertEquals(new LinkedHashSet<>(expectedInputs), actual);
        JsonObject req = recipe.getAsJsonArray("BenchRequirement").get(0).getAsJsonObject();
        assertEquals("Workbench", req.get("Id").getAsString());
        assertEquals("Workbench_Crafting", req.getAsJsonArray("Categories").get(0).getAsString());
    }

    private static String stringify(JsonElement element) {
        return element.toString();
    }

    private static Map<String, JsonObject> loadItems() throws Exception {
        Map<String, JsonObject> items = new LinkedHashMap<>();
        try (var stream = Files.walk(ITEM_ROOT)) {
            for (Path path : stream.filter(p -> p.toString().endsWith(".json")).sorted().toList()) {
                String stem = path.getFileName().toString().replaceFirst("\\.json$", "");
                items.put(stem, JsonParser.parseString(Files.readString(path)).getAsJsonObject());
            }
        }
        return items;
    }
}
