package com.cookie.runecore.api;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

/**
 * Public-helper implementation for native combat effects and mining effects.
 * Mechanics belong to the EntityEffect asset (and MiningEffectSystem), not to
 * unrelated Health/Stamina maximum modifiers. Native effects overwrite their
 * own id on reapplication and clean up without changing equipment or base stats.
 */
final class StatModifierEffects {

    private StatModifierEffects() {}

    static void applyHaste(Ref<EntityStore> ref) {
        EffectHelper.applyVisualEffect(ref, "Haste", 60f);
        EffectHelper.worldExecute(ref, () -> EffectHelper.updateHud(ref, hud -> hud.setHaste(true)));
    }

    static void revertHaste(Ref<EntityStore> ref) {
        EffectHelper.removeVisualEffect(ref, "Haste");
        EffectHelper.worldExecute(ref, () -> EffectHelper.updateHud(ref, hud -> hud.setHaste(false)));
    }

    static void applyMiningFatigue(Ref<EntityStore> ref) {
        EffectHelper.applyVisualEffect(ref, "Mining_Fatigue", 60f);
        EffectHelper.worldExecute(ref, () -> EffectHelper.updateHud(ref, hud -> hud.setMiningFatigue(true)));
    }

    static void revertMiningFatigue(Ref<EntityStore> ref) {
        EffectHelper.removeVisualEffect(ref, "Mining_Fatigue");
        EffectHelper.worldExecute(ref, () -> EffectHelper.updateHud(ref, hud -> hud.setMiningFatigue(false)));
    }

    static void applyStrength(Ref<EntityStore> ref) {
        EffectHelper.applyVisualEffect(ref, "Strength", 60f);
    }

    static void revertStrength(Ref<EntityStore> ref) {
        EffectHelper.removeVisualEffect(ref, "Strength");
    }

    static void applyWeakness(Ref<EntityStore> ref) {
        EffectHelper.applyVisualEffect(ref, "Weakness", 30f);
    }

    static void revertWeakness(Ref<EntityStore> ref) {
        EffectHelper.removeVisualEffect(ref, "Weakness");
    }

    static void applyResistance(Ref<EntityStore> ref) {
        EffectHelper.applyVisualEffect(ref, "Resistance", 60f);
    }

    static void revertResistance(Ref<EntityStore> ref) {
        EffectHelper.removeVisualEffect(ref, "Resistance");
    }
}
