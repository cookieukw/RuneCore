package com.cookie.runecore.api;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public class Spell {
    private final String id;
    private final Map<String, Integer> resourceCost;
    private final Map<RuneElement, Integer> essenceCost;
    private final Predicate<CastContext> conditions;
    private final List<String> effectIds;
    private final Map<String, Integer> effectDurationTicks;
    private int cooldownTicks = 0;
    private float range = SpellTargeting.DEFAULT_RANGE;
    private boolean selfTargeted = false;
    private String projectileConfigId = null;

    public Spell(String id, Predicate<CastContext> conditions) {
        this.id = id;
        this.conditions = conditions;
        this.resourceCost = new HashMap<>();
        this.essenceCost = new HashMap<>();
        this.effectIds = new ArrayList<>();
        this.effectDurationTicks = new HashMap<>();
    }

    public Spell addCost(String resourceId, int amount) {
        this.resourceCost.put(resourceId, amount);
        return this;
    }

    public Spell addEssenceRequirement(RuneElement element, int amount) {
        this.essenceCost.put(element, amount);
        return this;
    }

    public Spell addEffect(String effectId) {
        this.effectIds.add(effectId);
        return this;
    }

    /** Adds an effect with a duration override in ticks (may still be scaled by ability duration modifiers). */
    public Spell addEffect(String effectId, int durationTicks) {
        this.effectIds.add(effectId);
        this.effectDurationTicks.put(effectId, Math.max(1, durationTicks));
        return this;
    }

    public Spell cooldown(int ticks) {
        this.cooldownTicks = Math.max(0, ticks);
        return this;
    }

    /** Overrides the target/raycast range for this spell only (default 20 blocks). */
    public Spell range(float blocks) {
        this.range = blocks > 0f ? blocks : SpellTargeting.DEFAULT_RANGE;
        return this;
    }

    /** Marks the spell as affecting the caster rather than the current target. */
    public Spell selfTarget() {
        this.selfTargeted = true;
        return this;
    }

    /**
     * Marks the spell as a projectile cast. When cast through the RuneCore grimoire interaction,
     * the effect launches the named {@code ProjectileConfig} instead of requiring a target in sight.
     */
    public Spell projectile(String projectileConfigId) {
        this.projectileConfigId = projectileConfigId;
        return this;
    }

    public String getId() { return id; }
    public Map<String, Integer> getResourceCost() { return resourceCost; }
    public Map<RuneElement, Integer> getEssenceCost() { return essenceCost; }
    public List<String> getEffectIds() { return effectIds; }
    public int getCooldownTicks() { return cooldownTicks; }
    public float getRange() { return range; }
    public boolean isSelfTargeted() { return selfTargeted; }
    public String getProjectileConfigId() { return projectileConfigId; }
    public Integer getEffectDurationTicks(String effectId) { return effectDurationTicks.get(effectId); }
    public boolean checkConditions(CastContext ctx) { return conditions.test(ctx); }
}
