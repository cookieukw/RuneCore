package com.cookie.runecore.content;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Deterministic familiar roster for the {@code summon} spell and the Beast rune.
 * <p>
 * Every entry must be a summoned-ally role: either a native role or a RuneCore role built on
 * {@code Template_Summoned_Ally}. Those roles join the caster's flock (follow the owner), react
 * to damage taken by the owner and only turn hostile toward whoever attacked the owner. Using
 * ordinary world roles here (Wraith, Skeleton, Zombie, Wolf_White...) made passive familiars
 * stand idle and hostile ones attack friendly NPCs.
 */
public final class SummonRoster {

    public static final String WOLF = "RuneCore_Summon_Wolf";
    public static final String KWEEBEC = "RuneCore_Summon_Kweebec";
    public static final String RISEN_KNIGHT = "Risen_Knight";
    public static final String RISEN_GUNNER = "Risen_Gunner";

    /** Preferred rotation order: nature familiar then undead guardian, two per cast. */
    public static final List<String> CANDIDATE_ROLES = List.of(
            WOLF, RISEN_KNIGHT,
            KWEEBEC, RISEN_GUNNER);

    private SummonRoster() {}

    public static boolean isSpiritRole(String role) {
        if (role == null) return false;
        String lower = role.toLowerCase(Locale.ROOT);
        return lower.contains("spirit");
    }

    public static boolean isUndeadRole(String role) {
        if (role == null) return false;
        String lower = role.toLowerCase(Locale.ROOT);
        return lower.contains("wraith") || lower.contains("skeleton")
                || lower.contains("zombie") || lower.contains("undead")
                || lower.contains("ghoul") || lower.contains("revenant")
                || lower.contains("risen");
    }

    /**
     * Picks up to {@code count} distinct roles from the available candidates in deterministic
     * rotation order for {@code castIndex}. When none of the preferred candidates are available,
     * falls back to the provided available roles in their original order.
     */
    public static List<String> selectRoles(List<String> availableRoles, int castIndex, int count) {
        if (availableRoles == null || availableRoles.isEmpty() || count <= 0) return List.of();
        List<String> ordered = new ArrayList<>();
        for (String role : CANDIDATE_ROLES) {
            if (availableRoles.contains(role) && !ordered.contains(role)) ordered.add(role);
        }
        if (ordered.isEmpty()) {
            for (String role : availableRoles) {
                if (role != null && !role.isBlank() && !ordered.contains(role)) ordered.add(role);
            }
        }
        if (ordered.isEmpty()) return List.of();
        int amount = Math.min(count, ordered.size());
        int start = Math.floorMod(castIndex * amount, ordered.size());
        List<String> picked = new ArrayList<>(amount);
        for (int i = 0; i < amount; i++) {
            picked.add(ordered.get(Math.floorMod(start + i, ordered.size())));
        }
        return picked;
    }
}
