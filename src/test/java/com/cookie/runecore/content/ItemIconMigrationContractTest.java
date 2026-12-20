package com.cookie.runecore.content;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Guards the organized RuneCore icon tree and every item icon reference. */
class ItemIconMigrationContractTest {

    private static final Path RES = Path.of("src/main/resources");
    private static final Path COMMON = RES.resolve("Common");
    // Hytale Item.Icon requires roots [Icons/ItemsGenerated/, Icons/Items/]; RuneCore nests its organized tree under Icons/Items/.
    private static final Path ICON_ROOT = COMMON.resolve("Icons/Items/RuneCore");
    private static final Path LEGACY_ICON_DIR = COMMON.resolve("Icons/ItemsGenerated");
    private static final Path ITEMS = RES.resolve("Server/Item/Items");

    private static final Map<String, Integer> EXPECTED_DIR_COUNTS = new LinkedHashMap<>();
    static {
        EXPECTED_DIR_COUNTS.put("Essences", 20);
        EXPECTED_DIR_COUNTS.put("Potions/Drinkable", 26);
        EXPECTED_DIR_COUNTS.put("Potions/Throwable", 26);
        EXPECTED_DIR_COUNTS.put("Potions/Base", 2);
        EXPECTED_DIR_COUNTS.put("Runes/Core", 27);
        EXPECTED_DIR_COUNTS.put("Runes/Support", 11);
        EXPECTED_DIR_COUNTS.put("Passives", 8);
        EXPECTED_DIR_COUNTS.put("Grimoires", 9);
        EXPECTED_DIR_COUNTS.put("RuneAlchemy", 7);
        EXPECTED_DIR_COUNTS.put("WorldMagic", 9);
    }

    /** Native or vanilla-override icon paths that intentionally stay in Icons/ItemsGenerated. */
    private static final Set<String> NATIVE_ICON_REFS = Set.of(
            "Icons/ItemsGenerated/Food_Egg_DarkGreen.png",
            "Icons/ItemsGenerated/Food_Egg_LightBlue.png",
            "Icons/ItemsGenerated/Food_Egg_White.png",
            "Icons/ItemsGenerated/Ingredient_Life_Essence_Concentrated.png",
            "Icons/ItemsGenerated/Ingredient_Voidheart.png",
            "Icons/ItemsGenerated/Weapon_Spellbook_Grimoire_Purple.png",
            "Icons/ItemsGenerated/Weapon_Staff_Thorium.png");

    @Test
    void allRuneCoreIconsLiveUnderTheOrganizedTreeAndLegacyFolderIsGone() throws Exception {
        assertFalse(Files.exists(LEGACY_ICON_DIR),
                "Common/Icons/ItemsGenerated must not keep or recreate RuneCore icons");
        assertTrue(Files.isDirectory(ICON_ROOT), "Common/Icons/Items/RuneCore must exist");

        Map<String, Integer> counts = new TreeMap<>();
        List<Path> icons = new ArrayList<>();
        try (var stream = Files.walk(ICON_ROOT)) {
            for (Path path : stream.filter(Files::isRegularFile).sorted().toList()) {
                assertTrue(path.getFileName().toString().endsWith(".png"), "unexpected file in icon tree: " + path);
                Path relDir = ICON_ROOT.relativize(path).getParent();
                String dir = relDir == null ? "" : relDir.toString().replace('\\', '/');
                counts.merge(dir, 1, Integer::sum);
                icons.add(path);
                BufferedImage image = ImageIO.read(path.toFile());
                assertNotNull(image, "unreadable icon " + path);
                assertEquals(64, image.getWidth(), path.toString());
                assertEquals(64, image.getHeight(), path.toString());
            }
        }
        assertEquals(EXPECTED_DIR_COUNTS, counts, "organized icon category counts");
        assertEquals(145, icons.size(), "all RuneCore icons must be migrated");

        // External gallery copies that exist for migrated icons stay byte-identical.
        Map<String, Path> byName = new LinkedHashMap<>();
        for (Path icon : icons) byName.put(icon.getFileName().toString(), icon);
        for (String galleryDir : List.of("icons/essences", "icons/potions", "icons/grimoires",
                "icons/runealchemy", "icons/worldmagic")) {
            Path dir = Path.of(galleryDir);
            if (!Files.exists(dir)) continue;
            try (var stream = Files.list(dir)) {
                for (Path copy : stream.filter(p -> p.toString().endsWith(".png")).toList()) {
                    Path source = byName.get(copy.getFileName().toString());
                    if (source == null) continue;
                    assertArrayEquals(Files.readAllBytes(source), Files.readAllBytes(copy),
                            "gallery copy must match migrated icon: " + copy);
                }
            }
        }
    }

    @Test
    void everyItemIconResolvesToNewFolderOrConfirmedNativeAsset() throws Exception {
        List<String> failures = new ArrayList<>();
        int migratedRefs = 0;
        int nativeRefs = 0;
        int iconless = 0;
        try (var stream = Files.walk(ITEMS)) {
            for (Path path : stream.filter(p -> p.toString().endsWith(".json")).sorted().toList()) {
                String stem = path.getFileName().toString().replaceFirst("\\.json$", "");
                JsonObject json = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
                if (!json.has("Icon") || json.get("Icon").isJsonNull()) {
                    iconless++;
                    continue;
                }
                String icon = json.get("Icon").getAsString();
                String fileName = Path.of(icon).getFileName().toString();
                if (icon.startsWith("Icons/Items/RuneCore/")) {
                    Path asset = COMMON.resolve(icon).normalize();
                    if (!Files.isRegularFile(asset)) {
                        failures.add(stem + " -> missing " + icon);
                    }
                    String expected = expectedLocalIcon(stem, json, icon);
                    if (expected != null && !expected.equals(icon)) {
                        failures.add(stem + " -> expected category " + expected + " but got " + icon);
                    }
                    // migrated items must never still point at the old shared folder
                    if (fileName.startsWith("RuneCore_") || fileName.startsWith("Ingredient_")
                            || fileName.startsWith("Potion_") || fileName.startsWith("Weapon_Bomb_Potion_")) {
                        migratedRefs++;
                    }
                } else if (icon.startsWith("Icons/ItemsGenerated/")) {
                    if (!NATIVE_ICON_REFS.contains(icon)) {
                        failures.add(stem + " -> unconfirmed native/legacy icon " + icon);
                    } else {
                        nativeRefs++;
                    }
                } else {
                    failures.add(stem + " -> unexpected icon path " + icon);
                }
            }
        }
        assertTrue(failures.isEmpty(), "Icon contract failures:\n" + String.join("\n", failures));
        assertEquals(143, migratedRefs, "items referencing migrated local icons");
        assertEquals(8, nativeRefs, "native/override icon refs kept in Icons/ItemsGenerated");
        assertEquals(4, iconless, "template/bucket/creative items without Icon");

        // Every native/override icon used by RuneCore items is still allowed by the
        // accessibility contract as well.
        String accessibility = Files.readString(Path.of(
                "src/test/java/com/cookie/runecore/content/ItemAccessibilityContractTest.java"));
        for (String nativeRef : NATIVE_ICON_REFS) {
            assertTrue(accessibility.contains("\"" + nativeRef + "\""),
                    "NATIVE_ASSETS must keep " + nativeRef);
        }
    }

    private static String expectedLocalIcon(String stem, JsonObject json, String icon) {
        String name = Path.of(icon).getFileName().toString();
        if (stem.startsWith("Ingredient_") && stem.endsWith("_Essence")) {
            return "Icons/Items/RuneCore/Essences/" + name;
        }
        if (stem.startsWith("Potion_Drinkable_")) {
            return "Icons/Items/RuneCore/Potions/Drinkable/" + name;
        }
        if (stem.startsWith("Potion_Throwable_")) {
            return "Icons/Items/RuneCore/Potions/Throwable/" + name;
        }
        if (stem.startsWith("RuneCore_Passive_")) {
            return "Icons/Items/RuneCore/Passives/" + name;
        }
        if (stem.startsWith("RuneCore_Rune_")) {
            String slot = json.getAsJsonObject("Ability").get("Slot").getAsString();
            String sub = "Core".equals(slot) ? "Core" : "Support";
            return "Icons/Items/RuneCore/Runes/" + sub + "/" + name;
        }
        if (stem.startsWith("RuneCore_Grimoire_")) {
            return "Icons/Items/RuneCore/Grimoires/" + name;
        }
        if (stem.startsWith("RuneCore_Augment_") || stem.equals("RuneCore_Enchanting_Bench")
                || stem.equals("RuneCore_Weapon_Arcane_Staff")) {
            return "Icons/Items/RuneCore/RuneAlchemy/" + name;
        }
        if (stem.startsWith("RuneCore_Artifact_") || stem.startsWith("RuneCore_WorldRune_")
                || stem.equals("RuneCore_RuneAltar")) {
            return "Icons/Items/RuneCore/WorldMagic/" + name;
        }
        return null;
    }
}
