package com.cookie.runecore.content;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Deterministic familiar roster for the {@code summon} spell. It explicitly includes the native
 * {@code Spirit_Root} spirit and undead roles ({@code Wraith}, {@code Skeleton}, {@code Zombie})
 * alongside beast/nature/elemental familiars, and rotates two distinct roles per cast so a player
 * sees both spirit and undead summons without needing a separate spell.
 */
public final class SummonRoster {

    public static final String SPIRIT_ROOT = "Spirit_Root";
    public static final String WRAITH = "Wraith";
    public static final String SKELETON = "Skeleton";
    public static final String ZOMBIE = "Zombie";

    /** Preferred rotation order: spirit and undead first, then beast/nature/elemental. */
    public static final List<String> CANDIDATE_ROLES = List.of(
            SPIRIT_ROOT, WRAITH, "Wolf_White", "Kweebec_Razorleaf",
            "Golem_Crystal_Thunder", SKELETON, ZOMBIE);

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
                || lower.contains("ghoul") || lower.contains("revenant");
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
