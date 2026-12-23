package com.cookie.runecore.api;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;

public class PlayerDataComponent implements Component<EntityStore> {

    public static final String COMPONENT_ID = "runecore:player_data";
    public static ComponentType<EntityStore, PlayerDataComponent> TYPE;

    // Default values
    private float mana = 100.0f;
    private float maxMana = 100.0f;
    private String activeGrimoireId = null;
    private int activeSpellIndex = 0;
    private boolean explicitSpellSelection = false;
    private String selectedSpellId = null;
    private String[] unlockedGrimoires = new String[0];
    private boolean frozen = false;
    private float frozenRotX = 0.0f;
    private float frozenRotY = 0.0f;
    private float frozenRotZ = 0.0f;
    private boolean nausea = false;
    private float nauseaTime = 0.0f;
    private boolean blinded = false;
    private boolean glowing = false;
    private boolean nightVision = false;
    private boolean customUiEnabled = true;
    private boolean customUiChosen = false;

    public PlayerDataComponent() {
    }

    public static final BuilderCodec<PlayerDataComponent> CODEC = BuilderCodec
            .builder(PlayerDataComponent.class, PlayerDataComponent::new)
            .append(new KeyedCodec<Float>("Mana", Codec.FLOAT), (c, v) -> c.mana = v, c -> c.mana)
            .add()
            .append(new KeyedCodec<Float>("MaxMana", Codec.FLOAT), (c, v) -> c.maxMana = v, c -> c.maxMana)
            .add()
            .append(new KeyedCodec<String>("ActiveGrimoireId", Codec.STRING), (c, v) -> c.activeGrimoireId = v,
                    c -> c.activeGrimoireId)
            .add()
            .append(new KeyedCodec<Integer>("ActiveSpellIndex", Codec.INTEGER), (c, v) -> c.activeSpellIndex = v == null ? 0 : v,
                    c -> c.activeSpellIndex)
            .add()
            .append(new KeyedCodec<Boolean>("ExplicitSpellSelection", Codec.BOOLEAN),
                    (c, v) -> c.explicitSpellSelection = Boolean.TRUE.equals(v),
                    c -> c.explicitSpellSelection)
            .add()
            .append(new KeyedCodec<String>("SelectedSpellId", Codec.STRING),
                    (c, v) -> c.selectedSpellId = v,
                    c -> c.selectedSpellId)
            .add()
            .append(new KeyedCodec<String[]>("UnlockedGrimoires", Codec.STRING_ARRAY),
                    (c, v) -> c.unlockedGrimoires = v == null ? new String[0] : v,
                    c -> c.unlockedGrimoires)
            .add()
            .append(new KeyedCodec<Boolean>("Frozen", Codec.BOOLEAN), (c, v) -> c.frozen = v, c -> c.frozen)
            .add()
            .append(new KeyedCodec<Float>("FrozenRotX", Codec.FLOAT), (c, v) -> c.frozenRotX = v, c -> c.frozenRotX)
            .add()
            .append(new KeyedCodec<Float>("FrozenRotY", Codec.FLOAT), (c, v) -> c.frozenRotY = v, c -> c.frozenRotY)
            .add()
            .append(new KeyedCodec<Float>("FrozenRotZ", Codec.FLOAT), (c, v) -> c.frozenRotZ = v, c -> c.frozenRotZ)
            .add()
            .append(new KeyedCodec<Boolean>("Nausea", Codec.BOOLEAN), (c, v) -> c.nausea = v, c -> c.nausea)
            .add()
            .append(new KeyedCodec<Float>("NauseaTime", Codec.FLOAT), (c, v) -> c.nauseaTime = v, c -> c.nauseaTime)
            .add()
            .append(new KeyedCodec<Boolean>("Blinded", Codec.BOOLEAN), (c, v) -> c.blinded = v, c -> c.blinded)
            .add()
            .append(new KeyedCodec<Boolean>("Glowing", Codec.BOOLEAN), (c, v) -> c.glowing = v, c -> c.glowing)
            .add()
            .append(new KeyedCodec<Boolean>("NightVision", Codec.BOOLEAN), (c, v) -> c.nightVision = v, c -> c.nightVision)
            .add()
            .append(new KeyedCodec<Boolean>("CustomUiEnabled", Codec.BOOLEAN),
                    (c, v) -> c.customUiEnabled = v == null || v,
                    c -> c.customUiEnabled)
            .add()
            .append(new KeyedCodec<Boolean>("CustomUiChosen", Codec.BOOLEAN),
                    (c, v) -> c.customUiChosen = Boolean.TRUE.equals(v),
                    c -> c.customUiChosen)
            .add()
            .afterDecode(PlayerDataComponent::migrateLegacySelection)
            .build();

    /**
     * Older data only had {@code ActiveSpellIndex}; index 0 was the default and is ambiguous, so
     * it stays "no selection". A positive legacy index was a real persisted choice and is kept.
     */
    private void migrateLegacySelection() {
        if (!explicitSpellSelection && activeSpellIndex > 0) {
            explicitSpellSelection = true;
        }
    }

    public float getMana() {
        return mana;
    }

    public void setMana(float mana) {
        this.mana = Math.max(0, Math.min(maxMana, mana));
    }

    public float getMaxMana() {
        return maxMana;
    }

    public void setMaxMana(float maxMana) {
        this.maxMana = Math.max(1, maxMana);
    }

    public String getActiveGrimoireId() {
        return activeGrimoireId;
    }

    public void setActiveGrimoireId(String id) {
        this.activeGrimoireId = id;
    }

    public int getActiveSpellIndex() {
        return activeSpellIndex;
    }

    /** Whether the player explicitly chose a spell; fresh and ambiguous legacy index 0 have none. */
    public boolean hasActiveSpell() {
        return explicitSpellSelection && activeSpellIndex >= 0;
    }

    public boolean isExplicitSpellSelection() {
        return explicitSpellSelection;
    }

    /** Last explicitly selected spell id (shared between held grimoires and unlocked spellbooks). */
    public String getSelectedSpellId() {
        return selectedSpellId;
    }

    public void setSelectedSpellId(String selectedSpellId) {
        this.selectedSpellId = selectedSpellId;
    }

    /** Item ids of grimoires permanently absorbed by the player. */
    public String[] getUnlockedGrimoires() {
        return unlockedGrimoires == null ? new String[0] : unlockedGrimoires;
    }

    public void setUnlockedGrimoires(String[] unlockedGrimoires) {
        this.unlockedGrimoires = unlockedGrimoires == null ? new String[0] : unlockedGrimoires;
    }

    public void setActiveSpellIndex(int index) {
        this.activeSpellIndex = index;
        this.explicitSpellSelection = index >= 0;
    }

    public void clearActiveSpell() {
        this.activeSpellIndex = 0;
        this.explicitSpellSelection = false;
    }

    public boolean isFrozen() {
        return frozen;
    }

    public void setFrozen(boolean frozen) {
        this.frozen = frozen;
    }

    public float getFrozenRotX() { return frozenRotX; }
    public void setFrozenRotX(float frozenRotX) { this.frozenRotX = frozenRotX; }

    public float getFrozenRotY() { return frozenRotY; }
    public void setFrozenRotY(float frozenRotY) { this.frozenRotY = frozenRotY; }

    public float getFrozenRotZ() { return frozenRotZ; }
    public void setFrozenRotZ(float frozenRotZ) { this.frozenRotZ = frozenRotZ; }

    public boolean isNausea() { return nausea; }
    public void setNausea(boolean nausea) { this.nausea = nausea; }

    public float getNauseaTime() { return nauseaTime; }
    public void setNauseaTime(float nauseaTime) { this.nauseaTime = nauseaTime; }

    public boolean isBlinded() { return blinded; }
    public void setBlinded(boolean blinded) { this.blinded = blinded; }

    public boolean isGlowing() { return glowing; }
    public void setGlowing(boolean glowing) { this.glowing = glowing; }

    public boolean isNightVision() { return nightVision; }
    public void setNightVision(boolean nightVision) { this.nightVision = nightVision; }

    /** Whether the player wants the RuneCore custom HUD/inventory UI instead of the base game UI. */
    public boolean isCustomUiEnabled() { return customUiEnabled; }
    public void setCustomUiEnabled(boolean customUiEnabled) { this.customUiEnabled = customUiEnabled; }

    /** Whether the player already answered the UI choice prompt at least once. */
    public boolean isCustomUiChosen() { return customUiChosen; }
    public void setCustomUiChosen(boolean customUiChosen) { this.customUiChosen = customUiChosen; }

    @Nonnull
    @Override
    public Component<EntityStore> clone() {
        PlayerDataComponent clone = new PlayerDataComponent();
        clone.mana = this.mana;
        clone.maxMana = this.maxMana;
        clone.activeGrimoireId = this.activeGrimoireId;
        clone.activeSpellIndex = this.activeSpellIndex;
        clone.explicitSpellSelection = this.explicitSpellSelection;
        clone.selectedSpellId = this.selectedSpellId;
        clone.unlockedGrimoires = this.unlockedGrimoires == null ? new String[0] : this.unlockedGrimoires.clone();
        clone.frozen = this.frozen;
        clone.frozenRotX = this.frozenRotX;
        clone.frozenRotY = this.frozenRotY;
        clone.frozenRotZ = this.frozenRotZ;
        clone.nausea = this.nausea;
        clone.nauseaTime = this.nauseaTime;
        clone.blinded = this.blinded;
        clone.glowing = this.glowing;
        clone.nightVision = this.nightVision;
        clone.customUiEnabled = this.customUiEnabled;
        clone.customUiChosen = this.customUiChosen;
        return clone;
    }
}
