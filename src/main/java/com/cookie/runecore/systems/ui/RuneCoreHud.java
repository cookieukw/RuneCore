package com.cookie.runecore.systems.ui;

import com.hypixel.hytale.server.core.entity.entities.player.hud.CustomUIHud;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.Message;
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
    private boolean demoActive = false;
    private String demoSpell = "";
    private int demoIndex = 0;
    private int demoTotal = 0;
    private List<ActiveBuff> activeBuffsList = new ArrayList<>();

    public RuneCoreHud(@Nonnull PlayerRef playerRef) {
        super(playerRef, "runecore:hud");
    }

    @Override
    protected void build(@Nonnull UICommandBuilder builder) {
        builder.append("MANA/Mana.ui");
        builder.set("#ManaBar.Value", this.manaValue);
        builder.set("#ManaText.Text", getFormattedManaText());

        builder.append("Demo/DemoBanner.ui");
        builder.set("#DemoBanner.Visible", this.demoActive);
        if (this.demoActive) {
            builder.set("#DemoText.Text", Message.translation("runecore.grimoire.demo.hud")
                    .param("spell", this.demoSpell)
                    .param("index", this.demoIndex)
                    .param("total", this.demoTotal));
        } else {
            builder.set("#DemoText.Text", "");
        }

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

        // Status Effects List. Every slot is rendered through the pure slot contract so an
        // effect without a StatusEffects.ui icon node (including effects restored after a world
        // reload) always uses the generic fallback and never sends a missing selector to the client.
        builder.append("StatusEffects.ui");
        List<SlotView> slots = slotViews(activeBuffsList, MAX_SLOT_COUNT);
        for (int i = 0; i < slots.size(); i++) {
            SlotView slot = slots.get(i);
            String prefix = "#Effect" + (i + 1);
            builder.set(prefix + ".Visible", slot.visible());
            if (!slot.visible()) continue;
            if (slot.iconName() != null) {
                builder.set(prefix + " #" + slot.iconName() + "Icon.Visible", true);
                builder.set(prefix + " #FallbackText.Visible", false);
            } else {
                builder.set(prefix + " #FallbackText.Visible", true);
                builder.set(prefix + " #FallbackText.Text", slot.fallbackText());
            }
            builder.set(prefix + " #Time.Text", slot.timeText());
        }
    }

    static final int MAX_SLOT_COUNT = 8;

    /** Rendered state for one StatusEffects.ui slot, independent of the Hytale UI builder. */
    record SlotView(boolean visible, String iconName, String fallbackText, String timeText) {}

    static List<SlotView> slotViews(List<ActiveBuff> buffs, int maxSlots) {
        List<SlotView> views = new ArrayList<>(Math.max(0, maxSlots));
        int count = buffs == null ? 0 : buffs.size();
        for (int i = 0; i < maxSlots; i++) {
            if (i >= count) {
                views.add(new SlotView(false, null, "", ""));
                continue;
            }
            ActiveBuff buff = buffs.get(i);
            String id = buff == null ? null : buff.effectId;
            String icon = iconNameFor(id);
            String fallback = icon == null ? fallbackLabel(id) : "";
            views.add(new SlotView(true, icon, fallback,
                    formatTicksToTime(buff == null ? 0 : buff.remainingTicks)));
        }
        return views;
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

    /** Updates the temporary admin demo banner shown below the mana bar. */
    public void setDemoState(boolean active, String spell, int index, int total) {
        String safeSpell = spell == null ? "" : spell;
        if (this.demoActive == active && this.demoSpell.equals(safeSpell)
                && this.demoIndex == index && this.demoTotal == total) {
            return;
        }
        this.demoActive = active;
        this.demoSpell = safeSpell;
        this.demoIndex = active ? index : 0;
        this.demoTotal = active ? total : 0;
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

    static String formatTicksToTime(int ticks) {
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
    static final java.util.Set<String> KNOWN_SLOT_ICONS = java.util.Set.of(
            "Bleeding", "Blindness", "Burn", "Darkness", "Decay", "Electrified",
            "FireResistance", "Frozen", "Glowing", "Haste", "HighJump", "Invisibility",
            "JumpBoost", "Levitation", "MiningFatigue", "Nausea", "NightVision", "Poison",
            "Regeneration", "Resistance", "SlowFalling", "Slowness", "Speed", "Strength",
            "WaterBreathing", "Weakness");

    static java.util.Set<String> knownSlotIcons() {
        return KNOWN_SLOT_ICONS;
    }
}
