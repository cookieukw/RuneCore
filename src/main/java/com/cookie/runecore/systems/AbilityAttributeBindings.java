package com.cookie.runecore.systems;

import java.util.List;

/**
 * Hytale Ability attribute names bound by the RuneCore core-rune cast interaction.
 * <p>
 * The same resolved names are reported through {@code AbilityAttributeBinding} for keyword
 * auditing and passed to {@code ImpactModifiers.getAttribute(...)} at cast time, so declared
 * bindings always match the attributes that actually affect the spell.
 */
public final class AbilityAttributeBindings {

    public static final String DEFAULT_DAMAGE_ATTRIBUTE = "Damage";
    public static final String DEFAULT_DURATION_ATTRIBUTE = "Duration";
    public static final String DEFAULT_AOE_SCALE_ATTRIBUTE = "AoeScale";

    private AbilityAttributeBindings() {}

    public static String attributeOrDefault(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    /** Resolves the three bindings (damage, duration, area scale) in stable order. */
    public static List<String> resolve(String damageAttribute, String durationAttribute, String aoeScaleAttribute) {
        return List.of(
                attributeOrDefault(damageAttribute, DEFAULT_DAMAGE_ATTRIBUTE),
                attributeOrDefault(durationAttribute, DEFAULT_DURATION_ATTRIBUTE),
                attributeOrDefault(aoeScaleAttribute, DEFAULT_AOE_SCALE_ATTRIBUTE));
    }
}
