package com.cookie.runecore.content;

import com.cookie.runecore.system.RuneCore;
import com.cookie.runecore.systems.AbilityAttributeBindings;
import com.cookie.runecore.world.WorldMagicItems;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RuneFunctionalityContractTest {

    private static final Path RUNE_DIR = Path.of("src/main/resources/Server/Item/Items/Custom");
    private static final Path ROOT_DIR = Path.of("src/main/resources/Server/Item/RootInteractions/RuneCore");
    private static final Path EFFECT_DIR = Path.of("src/main/resources/Server/Entity/Effects");
    private static final Set<String> NATIVE_EFFECT_IDS = Set.of("Burn", "Poison_T1", "Flame_Staff_Burn");
    private static final Set<String> SUPPORTED_ATTRIBUTES = Set.of("Damage", "Duration", "AoeScale", "Cost", "Cooldown");

    @BeforeAll
    static void registerContent() {
        CoreSpells.init();
    }

    @Test
    void all46RunesHaveValidSlotsKeywordsPayloadsAndCounts() throws Exception {
        Map<String, JsonObject> cores = new LinkedHashMap<>();
        Map<String, JsonObject> supports = new LinkedHashMap<>();
        Map<String, JsonObject> passives = new LinkedHashMap<>();
        try (var stream = Files.list(RUNE_DIR)) {
            for (Path path : stream.filter(p -> p.getFileName().toString().endsWith(".json")).sorted().toList()) {
                String stem = path.getFileName().toString().replaceFirst("\\.json$", "");
                JsonObject json = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
                if (stem.startsWith("RuneCore_Passive_")) {
                    passives.put(stem, json);
                } else if (stem.startsWith("RuneCore_Rune_")) {
                    String slot = json.getAsJsonObject("Ability").get("Slot").getAsString();
                    if ("Core".equals(slot)) cores.put(stem, json);
                    else if ("Support".equals(slot)) supports.put(stem, json);
                    else throw new AssertionError(stem + " has unknown slot " + slot);
                }
            }
        }
        assertEquals(27, cores.size(), "core rune count");
        assertEquals(11, supports.size(), "support rune count");
        assertEquals(8, passives.size(), "passive rune count");

        Set<String> coreKeywords = new HashSet<>();
        Set<String> castSpells = new HashSet<>();
        for (var entry : cores.entrySet()) {
            String stem = entry.getKey();
            JsonObject ability = entry.getValue().getAsJsonObject("Ability");
            List<String> keywords = strings(ability.getAsJsonArray("AbilityKeywords"));
            assertFalse(keywords.isEmpty(), stem + " needs AbilityKeywords");
            coreKeywords.addAll(keywords);
            String cast = ability.get("Cast").getAsString();
            Path rootPath = ROOT_DIR.resolve(cast + ".json");
            assertTrue(Files.exists(rootPath), stem + " missing cast root " + cast);
            JsonObject root = JsonParser.parseString(Files.readString(rootPath)).getAsJsonObject();
            assertTrue(root.get("RequireNewClick").getAsBoolean(), stem + " cast root RequireNewClick");
            JsonObject castInteraction = findCastInteraction(root, stem);
            assertNotNull(castInteraction, stem + " cast root has no RuneCore_CastSpell interaction");
            assertEquals("RuneCore_CastSpell", castInteraction.get("Type").getAsString(), stem);
            String spellId = castInteraction.get("SpellId").getAsString();
            assertNotNull(RuneCore.get().getSpell(spellId), stem + " references unregistered spell " + spellId);
            assertTrue(castSpells.add(spellId), "duplicate core-rune cast spell " + spellId);
            assertEquals(AbilityAttributeBindings.DEFAULT_DAMAGE_ATTRIBUTE,
                    castInteraction.get("DamageAttribute").getAsString(), stem);
            assertEquals(AbilityAttributeBindings.DEFAULT_DURATION_ATTRIBUTE,
                    castInteraction.get("DurationAttribute").getAsString(), stem);
            assertEquals(AbilityAttributeBindings.DEFAULT_AOE_SCALE_ATTRIBUTE,
                    castInteraction.get("AoeScaleAttribute").getAsString(), stem);
        }

        for (var entry : supports.entrySet()) {
            String stem = entry.getKey();
            JsonObject ability = entry.getValue().getAsJsonObject("Ability");
            assertTrue(ability.has("RequiresAnyAbilityKeyword") || ability.has("RequiresAllAbilityKeywords"),
                    stem + " should declare a compatibility keyword");
            List<String> required = new ArrayList<>();
            if (ability.has("RequiresAnyAbilityKeyword")) {
                required.addAll(strings(ability.getAsJsonArray("RequiresAnyAbilityKeyword")));
            }
            if (ability.has("RequiresAllAbilityKeywords")) {
                required.addAll(strings(ability.getAsJsonArray("RequiresAllAbilityKeywords")));
            }
            assertTrue(required.stream().anyMatch(coreKeywords::contains),
                    stem + " requirement never matches a RuneCore core rune: " + required);
            boolean hasPayload = ability.has("AttributeModifiers") || ability.has("OnHitEffects");
            assertTrue(hasPayload, stem + " support rune has no AttributeModifiers or OnHitEffects");
            if (ability.has("AttributeModifiers")) {
                for (var mod : ability.getAsJsonObject("AttributeModifiers").entrySet()) {
                    assertTrue(SUPPORTED_ATTRIBUTES.contains(mod.getKey()),
                            stem + " uses unsupported ability attribute " + mod.getKey());
                    assertTrue(mod.getValue().getAsJsonArray().size() > 0, stem + " empty modifier list");
                }
            }
            if (ability.has("OnHitEffects")) {
                for (String effect : strings(ability.getAsJsonArray("OnHitEffects"))) {
                    assertTrue(NATIVE_EFFECT_IDS.contains(effect) || Files.exists(EFFECT_DIR.resolve(effect + ".json")),
                            stem + " references unknown OnHitEffect " + effect);
                }
            }
        }
        for (var entry : passives.entrySet()) {
            JsonObject ability = entry.getValue().getAsJsonObject("Ability");
            assertEquals("Support", ability.get("Slot").getAsString(), entry.getKey() + " socket slot");
            assertFalse(ability.has("RequiresAnyAbilityKeyword"), entry.getKey() + " passive should fit any support slot");
            assertFalse(ability.has("AttributeModifiers"), entry.getKey() + " passive stats are applied by PassiveRuneSystem");
            assertFalse(ability.has("OnHitEffects"), entry.getKey());
        }
    }

    @Test
    void benchAltarGrimoiresAndWorldMagicInteractionsAreWired() throws Exception {
        JsonObject bench = parse("src/main/resources/Server/Item/Items/Custom/Itemization/RuneCore_Enchanting_Bench.json");
        JsonObject benchBlock = bench.getAsJsonObject("BlockType");
        assertNotNull(benchBlock.getAsJsonObject("Bench"), "bench must keep Bench definition");
        assertEquals("Arcanebench", benchBlock.getAsJsonObject("Bench").get("Id").getAsString());
        assertNotNull(benchBlock.getAsJsonObject("BlockEntity").getAsJsonObject("Components").getAsJsonObject("BenchBlock"),
                "OpenItemizationBench requires a BenchBlock component");
        assertEquals("OpenItemizationBench", benchBlock.getAsJsonObject("Interactions").getAsJsonObject("Use")
                .getAsJsonArray("Interactions").get(0).getAsJsonObject().get("Type").getAsString());

        JsonObject altar = parse("src/main/resources/Server/Item/Items/Custom/World/RuneCore_RuneAltar.json");
        assertEquals("RuneCore_UseAltar", altar.getAsJsonObject("BlockType").getAsJsonObject("Interactions")
                .getAsJsonObject("Use").getAsJsonArray("Interactions").get(0).getAsJsonObject().get("Type").getAsString());

        JsonObject grimoireRoot = parse(ROOT_DIR.resolve("Root_RuneCore_Grimoire_Cast.json").toString());
        assertEquals("RuneCore_CastGrimoire", grimoireRoot.getAsJsonArray("Interactions").get(0)
                .getAsJsonObject().get("Type").getAsString());
        for (WorldMagicItems.Artifact artifact : WorldMagicItems.Artifact.values()) {
            JsonObject json = parse("src/main/resources/Server/Item/Items/Custom/World/" + artifact.itemId + ".json");
            assertEquals("RuneCore_GenericItemUse", json.getAsJsonObject("Interactions").get("Primary").getAsString());
            assertEquals("RuneCore_GenericItemUse", json.getAsJsonObject("Interactions").get("Secondary").getAsString());
        }
        for (WorldMagicItems.WorldRune rune : WorldMagicItems.WorldRune.values()) {
            JsonObject json = parse("src/main/resources/Server/Item/Items/Custom/World/" + rune.itemId + ".json");
            assertEquals("RuneCore_GenericItemUse", json.getAsJsonObject("Interactions").get("Primary").getAsString());
            assertEquals("RuneCore_GenericItemUse", json.getAsJsonObject("Interactions").get("Secondary").getAsString());
        }
        String main = Files.readString(Path.of("src/main/java/com/cookie/runecore/Main.java"));
        for (String type : List.of("RuneCore_GenericItemUse", "RuneCore_CastSpell", "RuneCore_CastGrimoire",
                "RuneCore_UseAltar", "PotionDrink", "PotionSplashGeneric")) {
            assertTrue(main.contains(type), "Main must register interaction type " + type);
        }
        String source = Files.readString(Path.of("src/main/java/com/cookie/runecore/systems/RuneCoreCastSpellInteraction.java"));
        assertTrue(source.contains("collectAbilityAttributes"), "cast interaction must expose ability attribute bindings");
        assertTrue(source.contains("getOnHitEffectIds"), "cast interaction must bridge support OnHitEffects");
    }

    private static JsonObject findCastInteraction(JsonElement element, String context) {
        if (element.isJsonObject()) {
            JsonObject obj = element.getAsJsonObject();
            if (obj.has("Type") && "RuneCore_CastSpell".equals(obj.get("Type").getAsString())) return obj;
            for (var child : obj.entrySet()) {
                JsonObject found = findCastInteraction(child.getValue(), context);
                if (found != null) return found;
            }
        } else if (element.isJsonArray()) {
            for (JsonElement child : element.getAsJsonArray()) {
                JsonObject found = findCastInteraction(child, context);
                if (found != null) return found;
            }
        }
        return null;
    }

    private static List<String> strings(JsonElement element) {
        List<String> out = new ArrayList<>();
        for (JsonElement item : element.getAsJsonArray()) out.add(item.getAsString());
        return out;
    }

    private static JsonObject parse(String path) throws Exception {
        return JsonParser.parseString(Files.readString(Path.of(path))).getAsJsonObject();
    }
}
