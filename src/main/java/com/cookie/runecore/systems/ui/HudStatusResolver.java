package com.cookie.runecore.systems.ui;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Maps native Hytale / RuneCore entity-effect asset ids to the canonical status ids that the
 * custom HUD can render with the existing StatusEffects.ui icon set.
 * <p>
 * Internal RuneCore visual/spell markers are either mapped to their meaningful native status
 * equivalent (for example {@code RuneCore_FrostNova} -> native Frozen/Freeze) or suppressed.
 * Unknown/internal effects are hidden instead of showing plain spell names in the status column.
 * Resolution is based on persistent native effect ids/icon paths, so it also works for effects
 * restored after a world reload.
 */
final class HudStatusResolver {

    private static final Map<String, String> ALIASES = buildAliases();
    private static final Set<String> HIDDEN = Set.of(
            "root", "rooted", "runecore_rooted",
            "runecore_purify", "purify", "rune_core_purify",
            "runecore_windstrike", "windstrike", "wind_blade",
            "runecore_mark", "vulnerable_mark", "mark",
            "ability_wind_buff", "wind_buff",
            "runecore_roots", "roots",
            "instantdamage", "instant_damage", "damagefireinstant", "damage_fire_instant"
    );

    private static final Set<String> CANONICAL = Set.of(
            "bleeding", "blindness", "burn", "darkness", "decay", "electrified",
            "fire_resistance", "frozen", "glowing", "haste", "high_jump", "invisibility",
            "jump_boost", "levitation", "mining_fatigue", "nausea", "night_vision", "poison",
            "regeneration", "resistance", "slow_falling", "slowness", "speed", "strength",
            "water_breathing", "weakness"
    );

    private HudStatusResolver() {}

    static String resolve(String effectId) {
        return resolve(effectId, null);
    }

    static String resolve(String effectId, String statusIconPath) {
        String id = normalize(effectId);
        if (id.isEmpty() || id.startsWith("mobility_") || HIDDEN.contains(id)) return null;

        String aliased = ALIASES.get(id);
        if (aliased != null) return aliased;
        if (CANONICAL.contains(id)) return id;

        // Match a few common icon basenames for other native effects without explicit aliases.
        String icon = normalizeIcon(statusIconPath);
        if (!icon.isEmpty()) {
            String byIcon = ALIASES.get(icon);
            if (byIcon != null) return byIcon;
            if (CANONICAL.contains(icon)) return icon;
            if (icon.equals("healthregen") || icon.equals("health_potion")) return "regeneration";
            if (icon.equals("icon_slow")) return "slowness";
            if (icon.equals("frozen")) return "frozen";
        }
        return null;
    }

    private static String normalize(String value) {
        if (value == null) return "";
        String trimmed = value.trim();
        int colon = trimmed.lastIndexOf(':');
        if (colon >= 0 && colon + 1 < trimmed.length()) trimmed = trimmed.substring(colon + 1);
        return trimmed.toLowerCase(Locale.ROOT).replaceAll("\\s+", "_");
    }

    private static String normalizeIcon(String path) {
        if (path == null || path.isBlank()) return "";
        String value = path.trim().replace('\\', '/');
        int slash = value.lastIndexOf('/');
        if (slash >= 0) value = value.substring(slash + 1);
        if (value.toLowerCase(Locale.ROOT).endsWith(".png")) {
            value = value.substring(0, value.length() - 4);
        }
        return value.toLowerCase(Locale.ROOT);
    }

    private static Map<String, String> buildAliases() {
        Map<String, String> map = new HashMap<>();
        put(map, "frozen", "frozen", "freeze", "freezing", "ability_frost_freeze",
                "runecore_frostnova", "frost_nova");
        put(map, "slowness", "slowness", "slow", "ability_frost_slow", "ability_frost_chill",
                "slowness_totem_slow", "two_handed_bow_ability2_slow", "dungeon_cauldron_goo_slow",
                "dungeon_feastmaster_vomit_slow", "ability_enrage_cast_slow");
        put(map, "poison", "poison", "poison_t1", "poison_t2", "poison_t3",
                "ability_poison_stack_a", "ability_poison_stack_b", "ability_poison_stack_c",
                "ability_poison_imbue_buff", "runecore_sporeblight", "spore_blight",
                "runecore_corruption", "corruption", "corruption_orb",
                "dungeon_cauldron_bomb_poison", "dungeon_cauldron_goo_poison",
                "dungeon_feastmaster_vomit_poison", "dungeon_feastmaster_shroom_damage");
        put(map, "burn", "burn", "runecore_flameburn", "burn_template", "flame_staff_burn", "lava_burn");
        put(map, "bleeding", "bleeding", "rend");
        put(map, "decay", "decay", "wither");
        put(map, "electrified", "electrified", "hazard_electric_stun", "stun", "stick_stun",
                "lightning_shock", "goblin_feastmaster_stunned", "bear_voidtaken_charge_stun");
        put(map, "regeneration", "regeneration", "runecore_healingaura", "healing_aura",
                "healing_totem_heal", "healthregen_buff_raw", "healthregen_buff_t1",
                "healthregen_buff_t2", "healthregen_buff_t3", "health_pack", "npc_heal_low",
                "return_home_healing", "dungeon_checkpoint_heal", "dungeon_feastmaster_feed_heal");
        put(map, "resistance", "resistance", "stoneskin");
        put(map, "strength", "strength", "ability_enrage_buff");
        put(map, "weakness", "weakness", "vulnerable");
        put(map, "haste", "haste", "bear_voidtaken_roar_haste");
        put(map, "speed", "speed");
        put(map, "slow_falling", "slow_falling", "slowfalling");
        put(map, "high_jump", "high_jump", "highjump");
        put(map, "jump_boost", "jump_boost", "jumpboost");
        put(map, "mining_fatigue", "mining_fatigue", "miningfatigue");
        put(map, "nausea", "nausea");
        put(map, "blindness", "blindness");
        put(map, "darkness", "darkness");
        put(map, "night_vision", "night_vision", "nightvision");
        put(map, "water_breathing", "water_breathing", "waterbreathing");
        put(map, "fire_resistance", "fire_resistance", "fireresistance");
        put(map, "glowing", "glowing");
        put(map, "invisibility", "invisibility");
        put(map, "levitation", "levitation");
        return map;
    }

    private static void put(Map<String, String> map, String canonical, String... aliases) {
        for (String alias : aliases) map.put(alias, canonical);
    }
}
