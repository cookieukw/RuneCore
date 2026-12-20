package com.cookie.runecore.systems;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PassiveRuneAssetsTest {

    @Test
    void allEightPassiveRuneItemIdsAreRecognizedFromSlotsAndRuneBag() throws Exception {
        List<String> itemIds = new ArrayList<>();
        Path dir = Path.of("src/main/resources/Server/Item/Items/Custom");
        try (var stream = Files.list(dir)) {
            for (Path path : stream.filter(p -> p.getFileName().toString().startsWith("RuneCore_Passive_")
                    && p.getFileName().toString().endsWith(".json")).sorted().toList()) {
                var json = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
                assertEquals("Support", json.getAsJsonObject("Ability").get("Slot").getAsString(), path.toString());
                itemIds.add(path.getFileName().toString().replaceFirst("\\.json$", ""));
            }
        }
        assertEquals(8, itemIds.size());
        // Put four in AbilitySlots and four in the RuneBag; every passive must survive selection.
        var selected = PassiveRuneSystem.selectPassiveRuneIds(
                itemIds.subList(0, 4), itemIds.subList(4, 8), 8);
        assertEquals(itemIds, new ArrayList<>(selected));
        // Slot passives take priority over RuneBag passives when the configured cap is smaller.
        var capped = PassiveRuneSystem.selectPassiveRuneIds(
                itemIds.subList(0, 2), itemIds.subList(2, 8), 3);
        assertEquals(itemIds.subList(0, 3), new ArrayList<>(capped));
        assertTrue(PassiveRuneSystem.selectPassiveRuneIds(itemIds, itemIds, 0).isEmpty());
    }
}
