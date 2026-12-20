package com.cookie.runemagic;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GrimoireLocalizationTest {

    private static Map<String, String> readLang(String locale) throws IOException {
        Map<String, String> entries = new LinkedHashMap<>();
        for (String line : Files.readAllLines(Path.of("src/main/resources/Server/Languages", locale, "runecore.lang"))) {
            int eq = line.indexOf('=');
            if (eq <= 0) continue;
            entries.put(line.substring(0, eq).trim(), line.substring(eq + 1).trim());
        }
        return entries;
    }

    @Test
    void englishAndPortugueseHaveTheSameFlowKeys() throws IOException {
        Map<String, String> en = readLang("en-US");
        Map<String, String> pt = readLang("pt-BR");
        assertEquals(en.keySet(), pt.keySet());
    }

    @Test
    void grimoireCastAndSelectorFlowKeysArePresent() throws IOException {
        List<String> required = List.of(
                "grimoire.command.description",
                "grimoire.not_player",
                "grimoire.no_spell_selected",
                "grimoire.ui_unavailable",
                "grimoire.list_entry",
                "grimoire.usage",
                "grimoire.usage_examples",
                "grimoire.arg.action.name",
                "grimoire.arg.action.usage",
                "grimoire.arg.action.description",
                "grimoire.arg.query.description",
                "grimoire.arg.spell.name",
                "grimoire.arg.spell.usage",
                "grimoire.arg.text.description",
                "grimoire.ui.title",
                "grimoire.ui.hint",
                "grimoire.ui.current_selected",
                "grimoire.ui.current_none",
                "grimoire.ui.select",
                "grimoire.ui.selected",
                "grimoire.ui.mana",
                "grimoire.ui.cooldown",
                "grimoire.ui.index",
                "grimoire.ui.close",
                "grimoire.demo.no_permission",
                "grimoire.demo.no_grimoire",
                "grimoire.demo.usage",
                "grimoire.demo.no_active",
                "grimoire.demo.already_active",
                "grimoire.demo.started",
                "grimoire.demo.spell",
                "grimoire.demo.hud",
                "grimoire.demo.cast",
                "grimoire.demo.cast_limit",
                "grimoire.demo.stopped",
                "grimoire.demo.finished",
                "switchspell.command.description",
                "cast.success",
                "cast.unknown_spell",
                "cast.no_target",
                "cast.conditions_not_met",
                "cast.on_cooldown",
                "cast.not_enough_mana",
                "cast.missing_essence");
        for (String locale : List.of("en-US", "pt-BR")) {
            Map<String, String> lang = readLang(locale);
            for (String key : required) {
                assertTrue(lang.containsKey(key), locale + " missing key " + key);
            }
            String missing = lang.get("cast.missing_essence");
            assertTrue(missing.contains("{essence}"), locale + " missing essence placeholder: " + missing);
            assertTrue(missing.contains("{have}"), locale + " missing have placeholder: " + missing);
            assertTrue(missing.contains("{needed}"), locale + " missing needed placeholder: " + missing);
        }
    }

    @Test
    void allSmartCastPathsUseLocalizedMessages() throws IOException {
        String interaction = Files.readString(Path.of(
                "src/main/java/com/cookie/runecore/systems/RuneCoreCastSpellInteraction.java"));
        String listener = Files.readString(Path.of(
                "src/main/java/com/cookie/runecore/systems/CastListener.java"));
        assertFalse(interaction.contains("Message.raw(\"[RuneCore]"));
        assertFalse(listener.contains("Message.raw(\"[RuneMagic]"));
        assertTrue(interaction.contains("runecore.cast.unknown_spell"));
        assertTrue(interaction.contains("runecore.cast.no_target"));
        assertTrue(interaction.contains("result.toMessage()"));
        assertTrue(listener.contains("runecore.cast.no_target"));
        assertTrue(listener.contains("result.toMessage()"));
    }
}
