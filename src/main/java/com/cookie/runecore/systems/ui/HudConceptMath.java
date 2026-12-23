package com.cookie.runecore.systems.ui;

import com.hypixel.hytale.server.core.inventory.ItemStack;

import java.util.Arrays;

/**
 * Pure helpers for the RuneCore HUD concept: compass heading/letters, hotbar slot mapping and
 * item-stack fingerprints. Kept free of Hytale UI builders so they can be unit tested.
 */
final class HudConceptMath {

    static final int COMPASS_LABEL_COUNT = 19;
    /** Angular step between neighbouring compass label slots (degrees). */
    static final float COMPASS_SLOT_DEG = 10f;
    /** Screen half-width of the compass window (degrees). */
    static final float COMPASS_WINDOW_DEG = 90f;
    private static final String[] SECTORS = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};

    /** Hotbar (9) + utility (Z) + tool (X) slot suffixes, in UI order. */
    static final String[] SLOT_IDS = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "Z", "X"};
    static final int HOTBAR_SLOT_COUNT = 9;
    static final int TOTAL_SLOTS = 11;
    /** Slots in the utility wheel bound to Z (utility selector pips). */
    static final int UTILITY_WHEEL_SIZE = 4;
    /** Spell ids with a #Spell<CamelCase> icon node in HudConcept.ui (IDs must be alphanumeric). */
    static final String[] SPELL_IDS = {"fireball", "toxic_bolt", "frost_bolt", "mend", "entangling_roots", "toxic_spores", "lightning_shock", "ice_lance", "wind_blade", "corruption_orb", "healing_aura", "vulnerable_mark", "healing_totem", "slowness_totem", "chain_lightning", "frost_nova", "purify", "tornado", "blizzard", "thorns", "vine_prison", "fire_trap", "flamethrower", "summon", "void_portal"};

    private HudConceptMath() {}

    /** Maps a spell id such as {@code toxic_bolt} to its UI node id {@code SpellToxicBolt}. */
    static String spellNodeId(String spellId) {
        StringBuilder sb = new StringBuilder("Spell");
        boolean upper = true;
        for (int i = 0; i < spellId.length(); i++) {
            char c = spellId.charAt(i);
            if (c == '_') {
                upper = true;
                continue;
            }
            sb.append(upper ? Character.toUpperCase(c) : c);
            upper = false;
        }
        return sb.toString();
    }

    static float normalizeDeg(float deg) {
        float d = deg % 360f;
        if (d < 0f) d += 360f;
        return d;
    }

    /**
     * Bearing (0 = North/-Z, 90 = East/+X) from a world-space delta to a marker.
     */
    static float bearingDeg(double dx, double dz) {
        if (Math.abs(dx) < 1.0e-6 && Math.abs(dz) < 1.0e-6) return 0f;
        return normalizeDeg((float) Math.toDegrees(Math.atan2(dx, -dz)));
    }

    /**
     * Converts the player's yaw (rotation around Y) into a compass heading where 0 = North,
     * 90 = East, 180 = South, 270 = West.
     */
    static float yawToHeadingDeg(float yaw) {
        // Hytale's Rotation3f stores yaw in radians and Transform.getDirection uses
        // (-sin(yaw), 0, -cos(yaw)): yaw 0 faces -Z (north on the world map) and positive
        // yaw turns towards -X (west).
        return normalizeDeg(-(float) Math.toDegrees(yaw));
    }

    static String sectorFor(float bearingDeg) {
        float normalized = normalizeDeg(bearingDeg);
        int index = Math.round(normalized / 45f) & 7;
        return SECTORS[index];
    }

    static float angularDistance(float a, float b) {
        float diff = Math.abs(normalizeDeg(a) - normalizeDeg(b));
        return diff > 180f ? 360f - diff : diff;
    }

    /**
     * Labels for the seven compass slots. Every cardinal/intercardinal bearing visible in the
     * [-90°, +90°] window is placed on its nearest slot, so each letter is drawn once and
     * jumps to the next slot as the player turns.
     */
    static String[] compassLabels(float headingDeg) {
        String[] labels = new String[COMPASS_LABEL_COUNT];
        Arrays.fill(labels, "");
        for (int sector = 0; sector < SECTORS.length; sector++) {
            float sectorBearing = sector * 45f;
            float delta = normalizedDelta(sectorBearing - headingDeg);
            if (Math.abs(delta) > COMPASS_WINDOW_DEG) continue;
            int slot = (int) Math.round((delta + COMPASS_WINDOW_DEG) / COMPASS_SLOT_DEG);
            if (slot >= 0 && slot < COMPASS_LABEL_COUNT && labels[slot].isEmpty()) {
                labels[slot] = SECTORS[sector];
            }
        }
        return labels;
    }

    /** Signed shortest delta between two bearings, in [-180, 180). */
    static float normalizedDelta(float deltaDeg) {
        float d = (deltaDeg + 540f) % 360f;
        if (d < 0f) d += 360f;
        return d - 180f;
    }

    static String hotbarSlotId(int hotbarIndex) {
        return String.valueOf(hotbarIndex + 1);
    }

    static String activeOverlayId(int hotbarIndex) {
        return "Active" + hotbarSlotId(hotbarIndex);
    }

    static int clampActiveSlot(int activeSlot) {
        if (activeSlot < 0 || activeSlot >= HOTBAR_SLOT_COUNT) return -1;
        return activeSlot;
    }

    /** Fingerprint that changes whenever the rendered slot (icon/count/durability/quality) would change. */
    static String stackKey(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return "";
        return stack.getItemId()
                + "|" + stack.getQuantity()
                + "|" + Math.round(stack.getDurability() * 10.0)
                + "|" + Math.round(stack.getMaxDurability() * 10.0)
                + "|" + stack.getQualityIndex()
                + "|" + stack.isBroken();
    }

    static float clamp01(float value) {
        if (Float.isNaN(value)) return 0f;
        if (value < 0f) return 0f;
        if (value > 1f) return 1f;
        return value;
    }
}
