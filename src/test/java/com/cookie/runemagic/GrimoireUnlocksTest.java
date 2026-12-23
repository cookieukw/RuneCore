package com.cookie.runemagic;

import com.cookie.runecore.api.PlayerDataComponent;
import com.cookie.runecore.system.RuneCore;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GrimoireUnlocksTest {

    @BeforeAll
    static void initCore() {
        RuneCore.get().initDefaults();
    }

    @Test
    void unlockPersistsIdsAndBuildsOrderedDeduplicatedSpellbook() {
        PlayerDataComponent data = new PlayerDataComponent();
        assertTrue(GrimoireUnlocks.unlockedSpells(data).isEmpty());
        assertTrue(GrimoireUnlocks.unlock(data, "RuneCore_Grimoire_Fire"));
        assertFalse(GrimoireUnlocks.unlock(data, "runeCore_grimoire_fire"));
        assertTrue(GrimoireUnlocks.isUnlocked(data, "runecore_grimoire_fire"));
        assertTrue(GrimoireUnlocks.unlock(data, "RuneCore_Grimoire_Ice"));

        List<String> spells = GrimoireUnlocks.unlockedSpells(data);
        assertEquals(List.of("fireball", "fire_trap", "flamethrower",
                "frost_bolt", "ice_lance", "frost_nova", "blizzard"), spells);
        assertEquals(2, data.getUnlockedGrimoires().length);
    }

    @Test
    void unlockRejectsNonGrimoireItems() {
        PlayerDataComponent data = new PlayerDataComponent();
        assertFalse(GrimoireUnlocks.unlock(data, "not_an_item"));
        assertFalse(GrimoireUnlocks.unlock(data, "stone"));
        assertFalse(GrimoireUnlocks.unlock(data, null));
        assertTrue(GrimoireUnlocks.unlockedIds(data).isEmpty());
    }

    @Test
    void selectionIsStoredBySpellIdAndSurvivesListChanges() {
        PlayerDataComponent data = new PlayerDataComponent();
        GrimoireUnlocks.unlock(data, "RuneCore_Grimoire_Fire");
        List<String> fire = RuneCore.get().getGrimoireSpells("RuneCore_Grimoire_Fire");
        assertTrue(GrimoireSpellState.selectSpell(data, fire, 1));
        assertEquals("fire_trap", data.getSelectedSpellId());
        assertEquals("fire_trap", GrimoireSpellState.selectedSpellId(data, fire));

        GrimoireUnlocks.unlock(data, "RuneCore_Grimoire_Ice");
        List<String> all = GrimoireUnlocks.unlockedSpells(data);
        assertTrue(all.contains(data.getSelectedSpellId()));
        assertEquals(1, all.indexOf(data.getSelectedSpellId()));
    }

    @Test
    void customInputActionsExistForCastAndSpellCycling() throws Exception {
        Path dir = Path.of("src/main/resources/Server/InputActions");
        for (String id : List.of("RuneCore_CastSpell", "RuneCore_PrevSpell",
                "RuneCore_NextSpell", "RuneCore_OpenGrimoire")) {
            Path file = dir.resolve(id + ".json");
            assertTrue(Files.isRegularFile(file), "missing input action " + id);
            String json = Files.readString(file);
            assertTrue(json.contains("\"Keycode\""));
            assertTrue(json.contains("runecore.input."));
        }
        String cast = Files.readString(dir.resolve("RuneCore_CastSpell.json"));
        assertTrue(cast.contains("\"R\""));
        assertTrue(Files.readString(dir.resolve("RuneCore_PrevSpell.json")).contains("LeftBracket"));
        assertTrue(Files.readString(dir.resolve("RuneCore_NextSpell.json")).contains("RightBracket"));
    }
}
