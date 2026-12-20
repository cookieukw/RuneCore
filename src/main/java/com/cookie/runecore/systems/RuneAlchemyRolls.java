package com.cookie.runecore.systems;

import java.util.Locale;

/**
 * Maps RuneAlchemy equipment identities and item tiers to the RollProfile assets under
 * {@code Server/Itemization/RollProfiles/}.
 */
public final class RuneAlchemyRolls {

    public static final String PROFILE_PREFIX = "RuneCore_Roll_";
    public static final String ARCANE = "Arcane";
    public static final String EMBER = "Ember";

    private RuneAlchemyRolls() {}

    /** Picks Arcane vs Ember from the item id (all current Ember gear contains "ember"). */
    public static String setForItem(String itemId) {
        if (itemId == null) return ARCANE;
        return itemId.toLowerCase(Locale.ROOT).contains("ember") ? EMBER : ARCANE;
    }

    /** Maps a RuneCore tier id to the short profile suffix (T1/T2/T3). */
    public static String tierSuffix(String tierId) {
        if (tierId == null) return "T1";
        String normalized = tierId.toLowerCase(Locale.ROOT);
        if (normalized.endsWith("iii") || normalized.endsWith("3")) return "T3";
        if (normalized.endsWith("ii") || normalized.endsWith("2")) return "T2";
        return "T1";
    }

    /**
     * Resolves the creation roll profile for an item id and tier id, e.g.
     * {@code RuneCore_Weapon_Arcane_Staff + RuneCore_Tier_II -> RuneCore_Roll_Arcane_T2}.
     */
    public static String profileIdFor(String itemId, String tierId) {
        return PROFILE_PREFIX + setForItem(itemId) + "_" + tierSuffix(tierId);
    }
}
