package com.cookie.runecore.content;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemAnimationContractTest {

    private static final Set<String> NATIVE_ANIMATION_IDS = Set.of("Item", "Staff", "Spellbook", "Block");
    private static final List<String> GRIMOIRES = List.of(
            "RuneCore_Grimoire",
            "Grimoires/RuneCore_Grimoire_Fire", "Grimoires/RuneCore_Grimoire_Ice",
            "Grimoires/RuneCore_Grimoire_Lightning", "Grimoires/RuneCore_Grimoire_Poison",
            "Grimoires/RuneCore_Grimoire_Wind", "Grimoires/RuneCore_Grimoire_Earth",
            "Grimoires/RuneCore_Grimoire_Life", "Grimoires/RuneCore_Grimoire_Void",
            "Grimoires/RuneCore_Grimoire_Shadow");

    @Test
    void everyRunecoreHeldOrPlacedItemDeclaresANativeAnimationContract() throws Exception {
        Path custom = Path.of("src/main/resources/Server/Item/Items/Custom");
        try (var stream = Files.walk(custom)) {
            for (Path path : stream.filter(p -> p.toString().endsWith(".json")).sorted().toList()) {
                String stem = path.getFileName().toString().replaceFirst("\\.json$", "");
                if (!stem.startsWith("RuneCore_")) continue;
                JsonObject json = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
                assertTrue(json.has("PlayerAnimationsId"), stem + " must declare PlayerAnimationsId");
                JsonObject ability = json.getAsJsonObject("Ability");
                String expected;
                if (ability != null && "Support".equals(ability.get("Slot").getAsString())) {
                    expected = "Item";
                } else if (stem.startsWith("RuneCore_Grimoire")) {
                    expected = "Spellbook";
                } else if (stem.equals("RuneCore_Weapon_Arcane_Staff")) {
                    expected = "Staff";
                } else if (stem.equals("RuneCore_Enchanting_Bench") || stem.equals("RuneCore_RuneAltar")) {
                    expected = "Block";
                } else {
                    expected = "Item";
                }
                String actual = json.get("PlayerAnimationsId").getAsString();
                assertEquals(expected, actual, stem + " animation id");
                assertTrue(NATIVE_ANIMATION_IDS.contains(actual), stem + " must use a native animation id");
            }
        }
    }

    @Test
    void grimoiresCarryNativeSpellbookDroppedAnimationAndTags() throws Exception {
        for (String id : GRIMOIRES) {
            JsonObject json = parse("src/main/resources/Server/Item/Items/Custom/" + id + ".json");
            assertEquals("Spellbook", json.get("PlayerAnimationsId").getAsString(), id);
            assertEquals("Items/Animations/Dropped/Dropped_Diagonal_Left.blockyanim",
                    json.get("DroppedItemAnimation").getAsString(), id);
            assertEquals("Spellbook", json.getAsJsonObject("Tags").getAsJsonArray("Family").get(0).getAsString(), id);
            assertEquals("Weapon", json.getAsJsonObject("Tags").getAsJsonArray("Type").get(0).getAsString(), id);
        }
    }

    @Test
    void augmentsBenchAltarAndThrowablePotionsHaveExplicitHoldContracts() throws Exception {
        for (String suffix : List.of("AddAffix", "RerollAffix", "RerollValues", "UpgradeRank", "UpgradeTier")) {
            JsonObject augment = parse("src/main/resources/Server/Item/Items/Custom/Itemization/RuneCore_Augment_"
                    + suffix + ".json");
            assertEquals("Item", augment.get("PlayerAnimationsId").getAsString(), suffix);
            assertEquals("Ingredient_Rune_Shard", augment.get("Parent").getAsString(), suffix);
            assertEquals(25, augment.get("MaxStack").getAsInt(), suffix);
        }
        JsonObject bench = parse("src/main/resources/Server/Item/Items/Custom/Itemization/RuneCore_Enchanting_Bench.json");
        assertEquals("Block", bench.get("PlayerAnimationsId").getAsString());
        assertEquals("Bench", bench.getAsJsonObject("Tags").getAsJsonArray("Type").get(0).getAsString());
        assertEquals("Bench_Alchemy", bench.getAsJsonObject("BlockType").get("HitboxType").getAsString());
        assertEquals("OpenItemizationBench", bench.getAsJsonObject("BlockType").getAsJsonObject("Interactions")
                .getAsJsonObject("Use").getAsJsonArray("Interactions").get(0).getAsJsonObject().get("Type").getAsString());

        JsonObject altar = parse("src/main/resources/Server/Item/Items/Custom/World/RuneCore_RuneAltar.json");
        assertEquals("Block", altar.get("PlayerAnimationsId").getAsString());
        assertEquals("Bench_Alchemy", altar.getAsJsonObject("BlockType").get("HitboxType").getAsString());
        assertEquals("RuneCore_UseAltar", altar.getAsJsonObject("BlockType").getAsJsonObject("Interactions")
                .getAsJsonObject("Use").getAsJsonArray("Interactions").get(0).getAsJsonObject().get("Type").getAsString());

        JsonObject throwable = parse("src/main/resources/Server/Item/Items/Custom/Potion_Throwable_Template.json");
        assertEquals("Item", throwable.get("PlayerAnimationsId").getAsString());
        JsonObject block = throwable.getAsJsonObject("BlockType");
        assertEquals(0.5, block.get("CustomModelScale").getAsDouble(), 0.0001);
        assertEquals("Potion", block.get("HitboxType").getAsString());
        assertEquals(2.0, throwable.get("Scale").getAsDouble(), 0.0001);
        assertFalse(throwable.get("Consumable").getAsBoolean());
        assertTrue(Files.exists(Path.of("src/main/resources/Server/Item/Items/Custom/Potion_Throwable_Speed.json")));
    }

    private static JsonObject parse(String path) throws Exception {
        return JsonParser.parseString(Files.readString(Path.of(path))).getAsJsonObject();
    }
}
