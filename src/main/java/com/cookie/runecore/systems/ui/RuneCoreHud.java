package com.cookie.runecore.systems.ui;

import com.hypixel.hytale.server.core.entity.entities.player.hud.CustomUIHud;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.ui.Anchor;
import com.hypixel.hytale.server.core.ui.ItemGridSlot;
import com.hypixel.hytale.server.core.ui.PatchStyle;
import com.hypixel.hytale.server.core.ui.Value;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.cookie.runecore.api.ActiveBuff;
import com.cookie.runecore.pages.UiText;
import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class RuneCoreHud extends CustomUIHud {
    private static final float SMOOTH_FACTOR = 0.10f;
    private static final float EPSILON = 0.001f;
    private static final float COMPASS_EPSILON_DEG = 0.25f;

    private float healthRatio = 1.0f;
    private float targetHealthRatio = 1.0f;
    private float manaRatio = 1.0f;
    private float targetManaRatio = 1.0f;
    private float signatureRatio = 0.0f;
    private float targetSignatureRatio = 0.0f;
    private String selectedSpellId = null;
    private float cooldownReadiness = 1.0f;
    private float maxManaValue = 100.0f;

    // Last values sent to the client (for incremental UICommandBuilder updates).
    private float sentHealth = Float.NaN;
    private float sentMana = Float.NaN;
    private float sentSkillValue = Float.NaN;
    private boolean sentSpellInitialized = false;
    private String sentSelectedSpellId = null;
    private float sentHeading = Float.NaN;
    private boolean sentIdleFaded = false;
    private int sentActiveSlot = -1;
    private boolean creative = false;
    private boolean sentCreative = false;
    private boolean sentCreativeInitialized = false;
    private boolean usingTool = false;
    private boolean sentUsingTool = false;
    private boolean sentUsingToolInitialized = false;
    private int activeUtilitySlot = -1;
    private int sentUtilitySlot = -2;
    private boolean sentUtilityPresent = false;
    private boolean sentUtilityInitialized = false;
    private final String[] sentSlotKeys = new String[HudConceptMath.TOTAL_SLOTS];
    private final ItemStack[] slotStacks = new ItemStack[HudConceptMath.TOTAL_SLOTS];
    private final String[] compassLabelsSent = new String[HudConceptMath.COMPASS_LABEL_COUNT];
    private float compassHeading = 0.0f;
    private int activeHotbarSlot = -1;
    private boolean idleFaded = false;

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
    private String buffsSignature = "";
    private final String[] sentBuffTimes = new String[MAX_SLOT_COUNT];

    /** Bearing + native icon file name (Common/UI/WorldMap/MapMarkers) of a map marker. */
    public record CompassMarker(float bearingDeg, String icon) {}

    private record MarkerPlacement(float delta, String icon) {}

    /** Documento .ui que declara as expressões @Marker<Name> usadas na bússola. */
    static final String UI_DOCUMENT = "HudConcept/HudConcept.ui";

    /** Nomes canônicos (sem .png e sem underscores) dos 24 ícones nativos de MapMarkers/. */
    private static final java.util.Set<String> MARKER_STEMS = java.util.Set.of(
            "Campfire", "Coordinate", "Death", "GoblinBreach", "GoblinBreachCompass",
            "Home", "HuntSite", "OutsideViewMarker", "Player", "PlayerAbove", "PlayerBelow",
            "Portal", "PortalInvasion", "Prefab", "Spawn", "TempleGateway", "TempleGatewayCTA",
            "UserA", "UserB", "UserC", "UserD", "UserE", "UserF", "Warp");

    /** Expressão @Marker<Name> declarada em HudConcept.ui para um arquivo de MapMarkers/. */
    static String markerExpressionName(String icon) {
        String name = icon == null ? "" : icon.trim();
        int slash = name.lastIndexOf('/');
        if (slash >= 0) name = name.substring(slash + 1);
        if (name.toLowerCase(java.util.Locale.ROOT).endsWith(".png")) {
            name = name.substring(0, name.length() - 4);
        }
        String stem = name.replace("_", "").replace("-", "");
        if (!MARKER_STEMS.contains(stem)) stem = "Coordinate";
        return "Marker" + stem;
    }

    /** Resolve o ícone nativo dentro do documento HudConcept.ui em vez de um path solto. */
    static Value<PatchStyle> markerBackground(String icon) {
        return Value.ref(UI_DOCUMENT, markerExpressionName(icon));
    }

    private static final int MAX_COMPASS_MARKERS = 12;
    private static final int COMPASS_MARKER_SIZE = 24;
    private static final int COMPASS_CENTER_X = 380;
    private static final float COMPASS_PX_PER_DEG = 4.0f;
    private List<CompassMarker> compassMarkers = List.of();
    private String sentMarkerState = "";

    public RuneCoreHud(@Nonnull PlayerRef playerRef) {
        super(playerRef, "runecore:hud");
        for (int i = 0; i < HudConceptMath.TOTAL_SLOTS; i++) {
            sentSlotKeys[i] = "";
            slotStacks[i] = ItemStack.EMPTY;
        }
        for (int i = 0; i < HudConceptMath.COMPASS_LABEL_COUNT; i++) {
            compassLabelsSent[i] = "";
        }
    }

    @Override
    protected void build(@Nonnull UICommandBuilder builder) {
        builder.append("HudConcept/HudConcept.ui");

        // ---- HUD concept: barras HP/MP, skill circular, bússola e hotbar em favo ----
        applySkin(builder);
        this.sentCreative = this.creative;
        this.sentCreativeInitialized = true;

        builder.set("#HealthBar.Value", this.healthRatio);
        builder.set("#CreativeHealthBar.Value", this.healthRatio);
        builder.set("#ManaBar.Value", this.manaRatio);
        builder.set("#CreativeManaBar.Value", this.manaRatio);
        float skillValue = effectiveSkillValue();
        builder.set("#SkillCharge.Value", skillValue);
        this.sentHealth = this.healthRatio;
        this.sentMana = this.manaRatio;
        this.sentSkillValue = skillValue;
        applySword(builder);
        for (String spellId : HudConceptMath.SPELL_IDS) {
            builder.set("#" + HudConceptMath.spellNodeId(spellId) + ".Visible", spellId.equals(this.selectedSpellId));
        }
        this.sentSelectedSpellId = this.selectedSpellId;
        this.sentSpellInitialized = true;

        for (int i = 0; i < HudConceptMath.COMPASS_LABEL_COUNT; i++) {
            String text = this.compassLabelsSent[i] == null ? "" : this.compassLabelsSent[i];
            builder.set("#CompassLabel" + i + ".Text", text);
            builder.set("#CreativeCompassLabel" + i + ".Text", text);
        }
        this.sentHeading = this.compassHeading;

        for (int i = 0; i < HudConceptMath.TOTAL_SLOTS; i++) {
            String id = HudConceptMath.SLOT_IDS[i];
            ItemStack stack = this.slotStacks[i] == null ? ItemStack.EMPTY : this.slotStacks[i];
            builder.set("#HotbarSlot" + id + ".Slots", gridSlots(stack));
            this.sentSlotKeys[i] = HudConceptMath.stackKey(stack);
        }

        int active = HudConceptMath.clampActiveSlot(this.activeHotbarSlot);
        boolean utilityPresent = isPresent(this.slotStacks[HudConceptMath.TOTAL_SLOTS - 2]);
        applyActiveOverlays(builder, active, this.usingTool, this.activeUtilitySlot, utilityPresent);
        this.sentActiveSlot = active;
        this.sentUsingTool = this.usingTool;
        this.sentUsingToolInitialized = true;
        this.sentUtilitySlot = this.activeUtilitySlot;
        this.sentUtilityPresent = utilityPresent;
        this.sentUtilityInitialized = true;

        builder.set("#HotbarDim.Visible", this.idleFaded);
        this.sentIdleFaded = this.idleFaded;

        builder.append("Demo/DemoBanner.ui");
        builder.set("#DemoBanner.Visible", this.demoActive);
        if (this.demoActive) {
            builder.set("#DemoText.Text", UiText.tr(this.getPlayerRef(), "runecore.grimoire.demo.hud",
                    "spell", this.demoSpell,
                    "index", this.demoIndex,
                    "total", this.demoTotal));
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

        // Status Effects List. Only recognised native/equivalent statuses with a real
        // StatusEffects.ui icon are shown. Internal RuneCore visual markers and unknown effects
        // are suppressed instead of rendering plain spell names; this also applies to effects
        // restored from EffectControllerComponent after a world reload.
        builder.append("StatusEffects.ui");
        List<SlotView> slots = slotViews(activeBuffsList, MAX_SLOT_COUNT);
        for (int i = 0; i < slots.size(); i++) {
            SlotView slot = slots.get(i);
            String prefix = "#Effect" + (i + 1);
            builder.set(prefix + ".Visible", slot.visible());
            if (!slot.visible()) continue;
            builder.set(prefix + " #" + slot.iconName() + "Icon.Visible", true);
            builder.set(prefix + " #FallbackText.Visible", false);
            builder.set(prefix + " #FallbackText.Text", "");
            builder.set(prefix + " #Time.Text", slot.timeText());
            this.sentBuffTimes[i] = slot.timeText();
        }
        this.buffsSignature = buffsSignature(activeBuffsList);
    }

    /**
     * Pushes the live game state into the HUD. Called from the manager tick on the world thread.
     *
     * @param slots UI-order slots: hotbar 1..9, utility (Z), tool (X)
     * @param activeHotbarSlot 0-based hotbar slot, or -1 when none
     */
    public void applyGameState(float healthCurrent, float healthMax,
                               float manaCurrent, float manaMax,
                               float signatureCurrent, float signatureMax,
                               float headingDeg,
                               ItemStack[] slots,
                               int activeHotbarSlot,
                               boolean idleFaded,
                               String selectedSpellId,
                               float cooldownReadiness) {
        applyGameState(healthCurrent, healthMax, manaCurrent, manaMax,
                signatureCurrent, signatureMax, headingDeg, slots, activeHotbarSlot,
                idleFaded, selectedSpellId, cooldownReadiness, false, false, -1, List.of());
    }

    /**
     * Full state push including creative skin and active utility/tool slots.
     *
     * @param creative true when the player is in a Creative game mode (golden HUD skin)
     * @param usingTool true when the Tools container (X) is the active hand section
     * @param activeUtilitySlot active index of the Utility wheel (Z), or -1 when none
     */
    public void applyGameState(float healthCurrent, float healthMax,
                               float manaCurrent, float manaMax,
                               float signatureCurrent, float signatureMax,
                               float headingDeg,
                               ItemStack[] slots,
                               int activeHotbarSlot,
                               boolean idleFaded,
                               String selectedSpellId,
                               float cooldownReadiness,
                               boolean creative,
                               boolean usingTool,
                               int activeUtilitySlot) {
        applyGameState(healthCurrent, healthMax, manaCurrent, manaMax,
                signatureCurrent, signatureMax, headingDeg, slots, activeHotbarSlot,
                idleFaded, selectedSpellId, cooldownReadiness, creative, usingTool,
                activeUtilitySlot, List.of());
    }

    public void applyGameState(float healthCurrent, float healthMax,
                               float manaCurrent, float manaMax,
                               float signatureCurrent, float signatureMax,
                               float headingDeg,
                               ItemStack[] slots,
                               int activeHotbarSlot,
                               boolean idleFaded,
                               String selectedSpellId,
                               float cooldownReadiness,
                               boolean creative,
                               boolean usingTool,
                               int activeUtilitySlot,
                               List<CompassMarker> markers) {
        this.compassMarkers = markers == null ? List.of() : markers;
        this.targetHealthRatio = ratio(healthCurrent, healthMax, 1.0f);
        this.targetManaRatio = ratio(manaCurrent, manaMax, 1.0f);
        this.targetSignatureRatio = ratio(signatureCurrent, signatureMax, 0.0f);
        this.maxManaValue = Math.max(1.0f, manaMax);
        this.healthRatio = approach(this.healthRatio, this.targetHealthRatio);
        this.manaRatio = approach(this.manaRatio, this.targetManaRatio);
        this.signatureRatio = approach(this.signatureRatio, this.targetSignatureRatio);
        this.idleFaded = idleFaded;
        this.selectedSpellId = selectedSpellId;
        this.cooldownReadiness = HudConceptMath.clamp01(cooldownReadiness);
        this.creative = creative;
        this.usingTool = usingTool;
        this.activeUtilitySlot = activeUtilitySlot;

        UICommandBuilder b = new UICommandBuilder();
        boolean skinChanged = !this.sentCreativeInitialized || creative != this.sentCreative;
        if (skinChanged) {
            applySkin(b);
            this.sentCreative = creative;
            this.sentCreativeInitialized = true;
        }
        if (Float.isNaN(this.sentHealth) || Math.abs(this.healthRatio - this.sentHealth) > EPSILON) {
            b.set("#HealthBar.Value", this.healthRatio);
            b.set("#CreativeHealthBar.Value", this.healthRatio);
            this.sentHealth = this.healthRatio;
        }
        if (Float.isNaN(this.sentMana) || Math.abs(this.manaRatio - this.sentMana) > EPSILON) {
            b.set("#ManaBar.Value", this.manaRatio);
            b.set("#CreativeManaBar.Value", this.manaRatio);
            this.sentMana = this.manaRatio;
        }
        float skillValue = effectiveSkillValue();
        if (Float.isNaN(this.sentSkillValue) || Math.abs(skillValue - this.sentSkillValue) > EPSILON) {
            b.set("#SkillCharge.Value", skillValue);
            this.sentSkillValue = skillValue;
        }
        if (!this.sentSpellInitialized || skinChanged || !Objects.equals(this.selectedSpellId, this.sentSelectedSpellId)) {
            applySword(b);
            for (String spellId : HudConceptMath.SPELL_IDS) {
                b.set("#" + HudConceptMath.spellNodeId(spellId) + ".Visible", spellId.equals(this.selectedSpellId));
            }
            this.sentSelectedSpellId = this.selectedSpellId;
            this.sentSpellInitialized = true;
        }

        float normalizedHeading = HudConceptMath.normalizeDeg(headingDeg);
        if (Float.isNaN(this.sentHeading)
                || HudConceptMath.angularDistance(normalizedHeading, this.compassHeading) > COMPASS_EPSILON_DEG) {
            this.compassHeading = normalizedHeading;
            String[] labels = HudConceptMath.compassLabels(this.compassHeading);
            for (int i = 0; i < labels.length; i++) {
                if (Float.isNaN(this.sentHeading) || skinChanged || !Objects.equals(labels[i], this.compassLabelsSent[i])) {
                    this.compassLabelsSent[i] = labels[i];
                    b.set("#CompassLabel" + i + ".Text", labels[i]);
                    b.set("#CreativeCompassLabel" + i + ".Text", labels[i]);
                }
            }
            this.sentHeading = normalizedHeading;
        }
        applyCompassMarkers(b);

        if (slots != null) {
            for (int i = 0; i < HudConceptMath.TOTAL_SLOTS; i++) {
                ItemStack stack = i < slots.length && slots[i] != null ? slots[i] : ItemStack.EMPTY;
                String key = HudConceptMath.stackKey(stack);
                if (!key.equals(this.sentSlotKeys[i])) {
                    this.slotStacks[i] = stack;
                    b.set("#HotbarSlot" + HudConceptMath.SLOT_IDS[i] + ".Slots", gridSlots(stack));
                    this.sentSlotKeys[i] = key;
                }
            }
        }

        int active = HudConceptMath.clampActiveSlot(activeHotbarSlot);
        this.activeHotbarSlot = active;
        boolean utilityPresent = slots != null && slots.length > 9 && isPresent(slots[9]);
        boolean activeChanged = active != this.sentActiveSlot
                || !this.sentUsingToolInitialized || usingTool != this.sentUsingTool
                || !this.sentUtilityInitialized || activeUtilitySlot != this.sentUtilitySlot
                || utilityPresent != this.sentUtilityPresent;
        if (activeChanged) {
            applyActiveOverlays(b, active, usingTool, activeUtilitySlot, utilityPresent);
            this.sentActiveSlot = active;
            this.sentUsingTool = usingTool;
            this.sentUsingToolInitialized = true;
            this.sentUtilitySlot = activeUtilitySlot;
            this.sentUtilityPresent = utilityPresent;
            this.sentUtilityInitialized = true;
        }

        if (idleFaded != this.sentIdleFaded) {
            b.set("#HotbarDim.Visible", idleFaded);
            this.sentIdleFaded = idleFaded;
        }

        if (b.getCommands().length > 0) {
            this.update(false, b);
        }
    }

    private void applyCompassMarkers(UICommandBuilder b) {
        List<MarkerPlacement> placements = new ArrayList<>();
        for (CompassMarker marker : this.compassMarkers) {
            if (marker == null) continue;
            float delta = HudConceptMath.normalizedDelta(marker.bearingDeg() - this.compassHeading);
            if (delta < -90f || delta > 90f) continue;
            String icon = marker.icon();
            if (icon == null || icon.isBlank()) icon = "Coordinate.png";
            placements.add(new MarkerPlacement(delta, icon));
        }
        placements.sort(Comparator.comparingDouble(p -> Math.abs(p.delta())));
        if (placements.size() > MAX_COMPASS_MARKERS) {
            placements = new ArrayList<>(placements.subList(0, MAX_COMPASS_MARKERS));
        }
        StringBuilder signature = new StringBuilder();
        for (MarkerPlacement p : placements) {
            signature.append(p.icon()).append(':').append(Math.round(p.delta() * 10f)).append(';');
        }
        String state = signature.toString();
        if (state.equals(this.sentMarkerState)) return;
        this.sentMarkerState = state;
        for (int i = 0; i < MAX_COMPASS_MARKERS; i++) {
            String base = "#CompassMarker" + i;
            if (i >= placements.size()) {
                b.set(base + ".Visible", false);
                continue;
            }
            MarkerPlacement p = placements.get(i);
            int left = Math.round(COMPASS_CENTER_X + p.delta() * COMPASS_PX_PER_DEG - COMPASS_MARKER_SIZE / 2f);
            left = Math.max(2, Math.min(760 - COMPASS_MARKER_SIZE - 2, left));
            Anchor anchor = new Anchor();
            anchor.setLeft(Value.of(left));
            anchor.setTop(Value.of(0));
            anchor.setWidth(Value.of(COMPASS_MARKER_SIZE));
            anchor.setHeight(Value.of(COMPASS_MARKER_SIZE));
            b.setObject(base + ".Anchor", anchor);
            b.set(base + ".Background", markerBackground(p.icon()));
            b.set(base + ".Visible", true);
        }
    }

    private void applySkin(UICommandBuilder b) {
        b.set("#CompassSkinNormal.Visible", !creative);
        b.set("#CompassSkinCreative.Visible", creative);
        for (int i = 0; i < HudConceptMath.COMPASS_LABEL_COUNT; i++) {
            b.set("#CompassLabel" + i + ".Visible", !creative);
            b.set("#CreativeCompassLabel" + i + ".Visible", creative);
        }
        b.set("#BarsNormal.Visible", !creative);
        b.set("#BarsCreative.Visible", creative);
        b.set("#SkillCircleNormal.Visible", !creative);
        b.set("#SkillCircleCreative.Visible", creative);
        b.set("#CreativeHotbarSkin.Visible", creative);
        b.set("#CreativeSideNav.Visible", creative);
    }

    private void applySword(UICommandBuilder b) {
        boolean showSword = this.selectedSpellId == null;
        b.set("#SkillSword.Visible", showSword && !creative);
        b.set("#SkillSwordCreative.Visible", showSword && creative);
    }

    private static boolean isPresent(ItemStack stack) {
        return stack != null && !stack.isEmpty();
    }

    /**
     * Destaques de slot ativo: hotbar (1..9) some quando o container de Tools (X) está em uso;
     * Z fica destacado quando há utilitário ativo e os 4 pips mostram o índice do utility wheel.
     */
    private static void applyActiveOverlays(UICommandBuilder b, int activeHotbarSlot,
                                            boolean usingTool, int activeUtilitySlot,
                                            boolean utilityPresent) {
        int displayedHotbar = usingTool ? -1 : activeHotbarSlot;
        for (int i = 0; i < HudConceptMath.HOTBAR_SLOT_COUNT; i++) {
            b.set("#" + HudConceptMath.activeOverlayId(i) + ".Visible", i == displayedHotbar);
        }
        b.set("#ActiveX.Visible", usingTool);
        b.set("#ActiveZ.Visible", utilityPresent);
        for (int i = 0; i < HudConceptMath.UTILITY_WHEEL_SIZE; i++) {
            boolean on = activeUtilitySlot == i;
            b.set("#UtilityPip" + i + ".Visible", !on);
            b.set("#UtilityPip" + i + "On.Visible", on);
        }
    }

    private float effectiveSkillValue() {
        return this.selectedSpellId != null ? this.cooldownReadiness : this.signatureRatio;
    }

    private static List<ItemGridSlot> gridSlots(ItemStack stack) {
        ItemGridSlot slot = (stack == null || stack.isEmpty())
                ? new ItemGridSlot()
                : new ItemGridSlot(displayStack(stack));
        return List.of(slot);
    }

    /**
     * Strips item metadata before sending a stack to the client ItemGrid.
     * Armor/other items with metadata (e.g. ClientItemMetadata) make the client fail to
     * deserialize the CustomUI Set command ("Failed to convert JSON value (Object) to
     * specified type (ClientItemMetadata)").
     */
    public static ItemStack displayStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return ItemStack.EMPTY;
        try {
            return stack.withMetadata(null);
        } catch (RuntimeException e) {
            return stack;
        }
    }

    private static float ratio(float current, float max, float fallback) {
        if (max <= 0.0f || Float.isNaN(current) || Float.isNaN(max)) return fallback;
        return HudConceptMath.clamp01(current / max);
    }

    private static float approach(float current, float target) {
        if (Math.abs(target - current) < EPSILON) return target;
        return current + (target - current) * SMOOTH_FACTOR;
    }

    static final int MAX_SLOT_COUNT = 8;

    /** Rendered state for one StatusEffects.ui slot, independent of the Hytale UI builder. */
    record SlotView(boolean visible, String iconName, String timeText) {}

    static List<SlotView> slotViews(List<ActiveBuff> buffs, int maxSlots) {
        List<SlotView> views = new ArrayList<>(Math.max(0, maxSlots));
        java.util.Set<String> seenIcons = new java.util.HashSet<>();
        if (buffs != null) {
            for (ActiveBuff buff : buffs) {
                if (buff == null || views.size() >= maxSlots) continue;
                String icon = iconNameFor(buff.effectId);
                if (icon == null || !seenIcons.add(icon)) continue;
                views.add(new SlotView(true, icon, formatTicksToTime(buff.remainingTicks)));
            }
        }
        while (views.size() < Math.max(0, maxSlots)) {
            views.add(new SlotView(false, null, ""));
        }
        return views;
    }

    /**
     * Legacy mana setter retained for API compatibility; the manager now pushes mana through
     * {@link #applyGameState}.
     */
    public void setMana(float current, float max) {
        this.targetManaRatio = ratio(current, max, 1.0f);
        this.maxManaValue = Math.max(1.0f, max);
        this.manaRatio = approach(this.manaRatio, this.targetManaRatio);

        if (Float.isNaN(this.sentMana) || Math.abs(this.manaRatio - this.sentMana) > EPSILON) {
            UICommandBuilder b = new UICommandBuilder();
            b.set("#ManaBar.Value", this.manaRatio);
            this.sentMana = this.manaRatio;
            this.update(false, b);
        }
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
        List<ActiveBuff> next = new ArrayList<>(buffs == null ? List.of() : buffs);
        String nextSignature = buffsSignature(next);
        if (!nextSignature.equals(this.buffsSignature)) {
            this.activeBuffsList = next;
            refreshHud();
            return;
        }
        // Same icons/order: only refresh the countdown texts incrementally instead of
        // rebuilding the whole HUD every 50 ms while any effect is active.
        this.activeBuffsList = next;
        List<SlotView> views = slotViews(next, MAX_SLOT_COUNT);
        UICommandBuilder b = new UICommandBuilder();
        for (int i = 0; i < views.size(); i++) {
            SlotView view = views.get(i);
            if (!view.visible()) continue;
            String time = view.timeText();
            if (!Objects.equals(time, this.sentBuffTimes[i])) {
                b.set("#Effect" + (i + 1) + " #Time.Text", time);
                this.sentBuffTimes[i] = time;
            }
        }
        if (b.getCommands().length > 0) {
            this.update(false, b);
        }
    }

    /** Signature only of which icons are shown (and their order); timers update incrementally. */
    private static String buffsSignature(List<ActiveBuff> buffs) {
        StringBuilder sb = new StringBuilder();
        java.util.Set<String> seenIcons = new java.util.HashSet<>();
        if (buffs != null) {
            for (ActiveBuff buff : buffs) {
                if (buff == null) continue;
                String icon = iconNameFor(buff.effectId);
                if (icon == null || !seenIcons.add(icon)) continue;
                sb.append(icon).append(';');
            }
        }
        return sb.toString();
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
        int current = Math.round(this.manaRatio * this.maxManaValue);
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
