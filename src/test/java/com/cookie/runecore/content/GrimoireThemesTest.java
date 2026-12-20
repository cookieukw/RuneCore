package com.cookie.runecore.content;

import com.cookie.runecore.system.RuneCore;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GrimoireThemesTest {

    private static final Map<String, String[]> EXPECTED_RECIPES = new LinkedHashMap<>();
    static {
        EXPECTED_RECIPES.put("RuneCore_Grimoire_Fire",
                new String[]{"Ingredient_Fire_Essence", "Ingredient_Chaos_Essence"});
        EXPECTED_RECIPES.put("RuneCore_Grimoire_Ice",
                new String[]{"Ingredient_Ice_Essence", "Ingredient_Water_Essence"});
        EXPECTED_RECIPES.put("RuneCore_Grimoire_Lightning",
                new String[]{"Ingredient_Lightning_Essence", "Ingredient_Crystal_Essence"});
        EXPECTED_RECIPES.put("RuneCore_Grimoire_Poison",
                new String[]{"Ingredient_Poison_Essence", "Ingredient_Death_Essence"});
        EXPECTED_RECIPES.put("RuneCore_Grimoire_Wind",
                new String[]{"Ingredient_Wind_Essence", "Ingredient_Aether_Essence"});
        EXPECTED_RECIPES.put("RuneCore_Grimoire_Earth",
                new String[]{"Ingredient_Earth_Essence", "Ingredient_Life_Essence"});
        EXPECTED_RECIPES.put("RuneCore_Grimoire_Life",
                new String[]{"Ingredient_Life_Essence", "Ingredient_Light_Essence"});
        EXPECTED_RECIPES.put("RuneCore_Grimoire_Void",
                new String[]{"Ingredient_Void_Essence", "Ingredient_Shadow_Essence"});
        EXPECTED_RECIPES.put("RuneCore_Grimoire_Shadow",
                new String[]{"Ingredient_Shadow_Essence", "Ingredient_Void_Essence"});
    }

    @BeforeAll
    static void registerContent() {
        CoreSpells.init();
    }

    @Test
    void themedGrimoiresCoverAll25SpellsWithNoLossOrDuplication() {
        assertEquals(25, GrimoireThemes.ALL_SPELLS.size());
        assertEquals(9, GrimoireThemes.THEMED.size());
        Set<String> seen = new HashSet<>();
        for (Map.Entry<String, List<String>> entry : GrimoireThemes.THEMED.entrySet()) {
            assertFalse(entry.getValue().isEmpty(), entry.getKey());
            for (String spell : entry.getValue()) {
                assertTrue(GrimoireThemes.ALL_SPELLS.contains(spell), spell);
                assertTrue(seen.add(spell), "duplicate spell " + spell);
            }
            assertEquals(entry.getValue(), RuneCore.get().getGrimoireSpells(entry.getKey()), entry.getKey());
        }
        assertEquals(new HashSet<>(GrimoireThemes.ALL_SPELLS), seen);
        assertEquals(GrimoireThemes.ALL_SPELLS, RuneCore.get().getGrimoireSpells("runecore_grimoire"));
        assertEquals(GrimoireThemes.ALL_SPELLS, RuneCore.get().getGrimoireSpells("RuneCore_Grimoire"));
        for (String spell : GrimoireThemes.ALL_SPELLS) {
            assertNotNull(RuneCore.get().getSpell(spell), "missing registered spell " + spell);
        }
    }

    @Test
    void everyThemedItemIsCraftableLocalizedAndUsesNativeGrimoireFlow() throws Exception {
        for (String itemId : EXPECTED_RECIPES.keySet()) {
            Path itemPath = Path.of("src/main/resources/Server/Item/Items/Custom/Grimoires", itemId + ".json");
            assertTrue(Files.exists(itemPath), itemPath.toString());
            JsonObject json = JsonParser.parseString(Files.readString(itemPath)).getAsJsonObject();

            JsonObject translation = json.getAsJsonObject("TranslationProperties");
            assertEquals("server.items." + itemId + ".name", translation.get("Name").getAsString());
            assertEquals("server.items." + itemId + ".description", translation.get("Description").getAsString());

            JsonObject interactions = json.getAsJsonObject("Interactions");
            assertEquals("Root_RuneCore_Grimoire_Cast", interactions.get("Primary").getAsString());
            assertEquals("Root_RuneCore_Grimoire_Cast", interactions.get("Secondary").getAsString());
            assertEquals("Items/Weapons/Spellbook/Grimoire.blockymodel", json.get("Model").getAsString());

            String icon = json.get("Icon").getAsString();
            String texture = json.get("Texture").getAsString();
            assertTrue(Files.exists(Path.of("src/main/resources/Common", icon)), icon);
            assertTrue(Files.exists(Path.of("src/main/resources/Common", texture)), texture);
            BufferedImage iconImage = ImageIO.read(Path.of("src/main/resources/Common", icon).toFile());
            BufferedImage textureImage = ImageIO.read(Path.of("src/main/resources/Common", texture).toFile());
            assertNotNull(iconImage, icon);
            assertNotNull(textureImage, texture);
            assertEquals(64, iconImage.getWidth());
            assertEquals(64, iconImage.getHeight());
            assertEquals(64, textureImage.getWidth());
            assertEquals(64, textureImage.getHeight());
            assertTrue(Files.exists(Path.of("icons/grimoires", itemId + ".png")));
            String svg = Files.readString(Path.of("icons/grimoires", itemId + ".svg"));
            assertTrue(svg.contains("<svg"));
            assertTrue(svg.contains("</svg>"));

            JsonObject recipe = json.getAsJsonObject("Recipe");
            assertNotNull(recipe, "missing recipe for " + itemId);
            assertEquals(3.0, recipe.get("TimeSeconds").getAsDouble(), 0.0001);
            assertFalse(recipe.get("KnowledgeRequired").getAsBoolean());
            JsonArray inputs = recipe.getAsJsonArray("Input");
            Map<String, Integer> quantities = new HashMap<>();
            int total = 0;
            for (var element : inputs) {
                JsonObject input = element.getAsJsonObject();
                int quantity = input.get("Quantity").getAsInt();
                quantities.put(input.get("ItemId").getAsString(), quantity);
                total += quantity;
            }
            assertEquals(4, total, itemId + " recipe essence total");
            String[] expected = EXPECTED_RECIPES.get(itemId);
            assertEquals(2, quantities.get(expected[0]), itemId + " primary essence");
            assertEquals(1, quantities.get("Ingredient_Mind_Essence"), itemId + " mind essence");
            assertEquals(1, quantities.get(expected[1]), itemId + " secondary essence");
            assertEquals(3, inputs.size());

            JsonObject bench = recipe.getAsJsonArray("BenchRequirement").get(0).getAsJsonObject();
            assertEquals("Workbench", bench.get("Id").getAsString());
            assertEquals("Crafting", bench.get("Type").getAsString());
            assertEquals("Workbench_Crafting", bench.getAsJsonArray("Categories").get(0).getAsString());
        }
        assertEquals(EXPECTED_RECIPES.keySet(), GrimoireThemes.THEMED.keySet());
    }

    @Test
    void legacyGlobalGrimoireRemainsFunctionalButUncraftableByDefault() throws Exception {
        Path global = Path.of("src/main/resources/Server/Item/Items/Custom/RuneCore_Grimoire.json");
        assertTrue(Files.exists(global), "legacy global item must stay for existing saves");
        JsonObject json = JsonParser.parseString(Files.readString(global)).getAsJsonObject();
        assertFalse(json.has("Recipe"), "default global mode must disable the legacy recipe");
        assertEquals("Root_RuneCore_Grimoire_Cast",
                json.getAsJsonObject("Interactions").get("Primary").getAsString());
        assertEquals("server.items.RuneCore_Grimoire.name",
                json.getAsJsonObject("TranslationProperties").get("Name").getAsString());
        assertEquals("Weapon_Spellbook_Grimoire_Purple.png",
                Path.of(json.get("Icon").getAsString()).getFileName().toString());
    }

    @Test
    void localizedNamesAndDescriptionsExistForAllThemesInBothLanguages() throws Exception {
        Map<String, List<String>> required = new LinkedHashMap<>();
        for (String locale : List.of("en-US", "pt-BR")) {
            Map<String, String> lang = new LinkedHashMap<>();
            for (String line : Files.readAllLines(Path.of(
                    "src/main/resources/Server/Languages", locale, "server.lang"))) {
                int eq = line.indexOf('=');
                if (eq > 0) lang.put(line.substring(0, eq).trim(), line.substring(eq + 1).trim());
            }
            for (String itemId : EXPECTED_RECIPES.keySet()) {
                String name = lang.get("items." + itemId + ".name");
                String description = lang.get("items." + itemId + ".description");
                assertNotNull(name, locale + " missing name for " + itemId);
                assertNotNull(description, locale + " missing description for " + itemId);
                assertFalse(name.isBlank());
                assertFalse(description.isBlank());
                assertTrue(description.contains("Workbench") || description.contains("craftado"), description);
            }
            assertNotNull(lang.get("items.RuneCore_Grimoire.name"));
            assertNotNull(lang.get("items.RuneCore_Grimoire.description"));
            required.put(locale, List.copyOf(lang.keySet()));
        }
        assertEquals(required.get("en-US"), required.get("pt-BR"));
    }

    @Test
    void generatedImagesAreDistinctAndGeneratorSupportsCheckAndGlobalModes() throws Exception {
        Set<String> iconHashes = new HashSet<>();
        Set<String> textureHashes = new HashSet<>();
        for (String itemId : EXPECTED_RECIPES.keySet()) {
            Path icon = Path.of("src/main/resources/Common/Icons/Items/RuneCore/Grimoires", itemId + ".png");
            Path texture = Path.of("src/main/resources/Common/Items/Grimoires", itemId + "_Texture.png");
            iconHashes.add(java.util.Arrays.toString(java.security.MessageDigest.getInstance("SHA-256")
                    .digest(Files.readAllBytes(icon))));
            textureHashes.add(java.util.Arrays.toString(java.security.MessageDigest.getInstance("SHA-256")
                    .digest(Files.readAllBytes(texture))));
            assertArrayEquals(Files.readAllBytes(icon),
                    Files.readAllBytes(Path.of("icons/grimoires", itemId + ".png")));
        }
        assertEquals(EXPECTED_RECIPES.size(), iconHashes.size(), "theme icons must be distinct");
        assertEquals(EXPECTED_RECIPES.size(), textureHashes.size(), "theme textures must be distinct");
        String script = Files.readString(Path.of("scripts/generate_grimoires.py"));
        assertTrue(script.contains("--check"));
        assertTrue(script.contains("--global-mode"));
        assertTrue(script.contains("\"uncraftable\""));
        assertTrue(script.contains("\"delete\""));
        assertTrue(Files.exists(Path.of("icons/gallery/gallery_grimoires.png")));
    }
}
