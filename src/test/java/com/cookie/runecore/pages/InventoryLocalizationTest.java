package com.cookie.runecore.pages;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class InventoryLocalizationTest {

    private static Set<String> inventoryKeys(String lang) throws Exception {
        Path file = Path.of("src/main/resources/Server/Languages/" + lang + "/runecore.lang");
        Set<String> keys = new LinkedHashSet<>();
        for (String line : Files.readAllLines(file)) {
            String trimmed = line.trim();
            if (trimmed.startsWith("inventory.") && trimmed.contains("=")) {
                keys.add(trimmed.substring(0, trimmed.indexOf('=')).trim());
            }
        }
        return keys;
    }

    @Test
    void englishAndPortugueseHaveTheSameInventoryKeys() throws Exception {
        Set<String> en = inventoryKeys("en-US");
        Set<String> pt = inventoryKeys("pt-BR");
        assertTrue(en.size() >= 30, "poucas chaves de inventário: " + en.size());
        assertTrue(en.equals(pt), "divergência de chaves en-US x pt-BR: " + en + " vs " + pt);
    }

    @Test
    void everyLangLineIsKeyValue() throws Exception {
        for (String lang : new String[]{"en-US", "pt-BR"}) {
            Path file = Path.of("src/main/resources/Server/Languages/" + lang + "/runecore.lang");
            int lineNumber = 0;
            for (String line : Files.readAllLines(file)) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;
                assertTrue(trimmed.contains("="), lang + ":" + lineNumber + " malformed line: " + trimmed);
            }
        }
    }

    @Test
    void pageUsesTranslationHelperForUiTexts() throws Exception {
        String page = Files.readString(Path.of("src/main/java/com/cookie/runecore/pages/InventoryConceptPage.java"));
        for (String key : new String[]{
                "runecore.inventory.title.character", "runecore.inventory.button.craft",
                "runecore.inventory.craft.ingredients_missing", "runecore.inventory.backpack.locked",
                "runecore.inventory.info.durability", "runecore.inventory.hint.selected"}) {
            assertTrue(page.contains(key), "missing localization key usage: " + key);
        }
    }
}
