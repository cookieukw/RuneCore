package com.cookie.runecore.systems.ui;

import com.hypixel.hytale.server.core.entity.entities.player.hud.CustomUIHud;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.cookie.runecore.api.ActiveBuff;
import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;

public class RuneCoreHud extends CustomUIHud {
    private float manaValue = 1.0f;
    private float targetManaValue = 1.0f;
    private float maxManaValue = 100.0f;
    private boolean isFrozen = false;
    private boolean isBleeding = false;
    private boolean isBurning = false;
    private boolean isMiningFatigue = false;
    private boolean isHaste = false;
    private boolean isNausea = false;
    private boolean isBlinded = false;
    private boolean isNightVision = false;
    private boolean isGlowing = false;
    private List<ActiveBuff> activeBuffsList = new ArrayList<>();

    public RuneCoreHud(@Nonnull PlayerRef playerRef) {
        super(playerRef, "runecore:hud");
    }

    @Override
    protected void build(@Nonnull UICommandBuilder builder) {
        builder.append("MANA/Mana.ui");
        builder.set("#ManaBar.Value", this.manaValue);
        builder.set("#ManaText.Text", getFormattedManaText());

        if (isFrozen) {
            builder.append("Effects/FrozenOverlay.ui");
        }
        if (isBleeding) {
            builder.append("Effects/BleedingOverlay.ui");
        }
        if (isBurning) {
            builder.append("Effects/BurnOverlay.ui");
        }
        if (isMiningFatigue) {
            builder.append("Effects/MiningFatigueOverlay.ui");
        }
        if (isHaste) {
            builder.append("Effects/HasteOverlay.ui");
        }
        if (isNausea) {
            builder.append("Effects/NauseaOverlay.ui");
        }
        if (isBlinded) {
            builder.append("Effects/BlindnessOverlay.ui");
        }

        // Status Effects List
        builder.append("StatusEffects.ui");
        for (int i = 0; i < 8; i++) {
            String prefix = "#Effect" + (i + 1);
            if (i < activeBuffsList.size()) {
                ActiveBuff buff = activeBuffsList.get(i);
                builder.set(prefix + ".Visible", true);
                String iconName = iconNameFor(buff.effectId);
                if (iconName != null) {
                    builder.set(prefix + " #" + iconName + "Icon.Visible", true);
                    builder.set(prefix + " #FallbackText.Visible", false);
                } else {
                    // Effects without a registered slot icon (for example healing_aura or
                    // spore_blight) use the generic text fallback instead of addressing a
                    // missing selector, which disconnects the client HUD.
                    builder.set(prefix + " #FallbackText.Visible", true);
                    builder.set(prefix + " #FallbackText.Text", fallbackLabel(buff.effectId));
                }
                builder.set(prefix + " #Time.Text", formatTicksToTime(buff.remainingTicks));
            } else {
                builder.set(prefix + ".Visible", false);
            }
        }
    }

    public void setMana(float current, float max) {
        this.targetManaValue = Math.max(0, Math.min(1.0f, current / max));
        this.maxManaValue = max;

        float diff = Math.abs(this.targetManaValue - this.manaValue);
        if (diff < 0.001f) {
            this.manaValue = this.targetManaValue;
        } else {
            this.manaValue = this.manaValue + (this.targetManaValue - this.manaValue) * 0.08f;
        }

        UICommandBuilder b = new UICommandBuilder();
        b.set("#ManaBar.Value", this.manaValue);
        b.set("#ManaText.Text", getFormattedManaText());
        this.update(false, b);
    }

    public void setFrozen(boolean frozen) {
        if (this.isFrozen == frozen)
            return;
        this.isFrozen = frozen;
        refreshHud();
    }

    public void setBleeding(boolean value) {
        if (this.isBleeding == value)
            return;
        this.isBleeding = value;
        refreshHud();
    }

    public void setBurning(boolean value) {
        if (this.isBurning == value)
            return;
        this.isBurning = value;
        refreshHud();
    }

    public void setMiningFatigue(boolean value) {
        if (this.isMiningFatigue == value)
            return;
        this.isMiningFatigue = value;
        refreshHud();
    }

    public void setHaste(boolean value) {
        if (this.isHaste == value)
            return;
        this.isHaste = value;
        refreshHud();
    }

    public void setNausea(boolean value) {
        if (this.isNausea == value)
            return;
        this.isNausea = value;
        refreshHud();
    }

    public void setBlinded(boolean value) {
        if (this.isBlinded == value)
            return;
        this.isBlinded = value;
        refreshHud();
    }

    public void setNightVision(boolean value) {
        if (this.isNightVision == value)
            return;
        this.isNightVision = value;
        refreshHud();
    }

    public void setGlowing(boolean value) {
        if (this.isGlowing == value)
            return;
        this.isGlowing = value;
        refreshHud();
    }

    public void setBuffs(List<ActiveBuff> buffs) {
        this.activeBuffsList = new ArrayList<>(buffs);
        refreshHud();
    }

    private void refreshHud() {
        UICommandBuilder b = new UICommandBuilder();
        this.build(b);
        this.update(true, b);
    }

    private String getFormattedManaText() {
        int current = Math.round(this.manaValue * this.maxManaValue);
        int max = Math.round(this.maxManaValue);
        return current + "/" + max;
    }

    private String formatTicksToTime(int ticks) {
        int seconds = Math.max(0, ticks / 20);
        if (seconds < 60) {
            return seconds + "s";
        }
        int minutes = seconds / 60;
        int remSecs = seconds % 60;
        return minutes + "m " + remSecs + "s";
    }

    /** Icon node prefix registered in StatusEffects.ui, or null when no icon exists. */
    static String iconNameFor(String id) {
        if (id == null || id.isBlank()) return null;
        String icon;
        // Handle special cases
        if (id.equalsIgnoreCase("night_vision")) {
            icon = "NightVision";
        } else if (id.equalsIgnoreCase("jump_boost")) {
            icon = "JumpBoost";
        } else if (id.equalsIgnoreCase("high_jump")) {
            icon = "HighJump";
        } else if (id.equalsIgnoreCase("slow_falling")) {
            icon = "SlowFalling";
        } else if (id.equalsIgnoreCase("mining_fatigue")) {
            icon = "MiningFatigue";
        } else if (id.equalsIgnoreCase("water_breathing")) {
            icon = "WaterBreathing";
        } else if (id.equalsIgnoreCase("fire_resistance")) {
            icon = "FireResistance";
        } else {
            // Default: Capitalize first letter (e.g. speed -> Speed)
            icon = id.substring(0, 1).toUpperCase() + id.substring(1).toLowerCase();
        }
        return KNOWN_SLOT_ICONS.contains(icon) ? icon : null;
    }

    static String fallbackLabel(String id) {
        if (id == null || id.isBlank()) return "?";
        String[] parts = id.trim().toLowerCase(java.util.Locale.ROOT).split("[_\\s-]+");
        StringBuilder label = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) continue;
            if (!label.isEmpty()) label.append(' ');
            label.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return label.isEmpty() ? "?" : label.toString();
    }

    /** Must match the icon nodes declared in Common/UI/Custom/StatusEffects.ui. */
    private static final java.util.Set<String> KNOWN_SLOT_ICONS = java.util.Set.of(
            "Bleeding", "Blindness", "Burn", "Darkness", "Decay", "Electrified",
            "FireResistance", "Frozen", "Glowing", "Haste", "HighJump", "Invisibility",
            "JumpBoost", "Levitation", "MiningFatigue", "Nausea", "NightVision", "Poison",
            "Regeneration", "Resistance", "SlowFalling", "Slowness", "Speed", "Strength",
            "WaterBreathing", "Weakness");
}
