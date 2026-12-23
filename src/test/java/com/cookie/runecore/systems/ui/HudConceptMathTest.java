package com.cookie.runecore.systems.ui;

import com.hypixel.hytale.server.core.inventory.ItemStack;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HudConceptMathTest {

    @Test
    void compassLabelsPlaceEachVisibleSectorOnItsNearestSlot() {
        String[] north = HudConceptMath.compassLabels(0f);
        assertEquals(19, north.length);
        assertEquals("W", north[0]);
        assertEquals("NW", north[5]);
        assertEquals("N", north[9]);
        assertEquals("NE", north[14]);
        assertEquals("E", north[18]);
        assertEquals("", north[1]);
        assertEquals("", north[4]);

        long unique = java.util.Arrays.stream(north).filter(s -> !s.isEmpty()).distinct().count();
        long shown = java.util.Arrays.stream(north).filter(s -> !s.isEmpty()).count();
        assertEquals(unique, shown, "no cardinal should be shown in two slots at once");

        String[] east = HudConceptMath.compassLabels(90f);
        assertEquals("N", east[0]);
        assertEquals("E", east[9]);

        String[] south = HudConceptMath.compassLabels(180f);
        assertEquals("S", south[9]);
    }

    @Test
    void compassNormalizationHandlesNegativeAndOversizedBearings() {
        assertEquals(0f, HudConceptMath.normalizeDeg(360f), 0.001f);
        assertEquals(350f, HudConceptMath.normalizeDeg(-10f), 0.001f);
        assertEquals(10f, HudConceptMath.normalizeDeg(730f), 0.001f);
        assertEquals(-180f, HudConceptMath.normalizedDelta(-180f), 0.001f);
        assertEquals(-90f, HudConceptMath.normalizedDelta(270f), 0.001f);
        assertEquals("E", HudConceptMath.sectorFor(90f));
        assertEquals("N", HudConceptMath.sectorFor(359f));
        assertEquals(10f, HudConceptMath.angularDistance(355f, 5f), 0.001f);
    }

    @Test
    void markerBearingPointsNorthEastSouthWest() {
        assertEquals(0f, HudConceptMath.bearingDeg(0, -10), 0.001f);
        assertEquals(90f, HudConceptMath.bearingDeg(10, 0), 0.001f);
        assertEquals(180f, HudConceptMath.bearingDeg(0, 10), 0.001f);
        assertEquals(270f, HudConceptMath.bearingDeg(-10, 0), 0.001f);
        assertEquals(45f, HudConceptMath.bearingDeg(10, -10), 0.001f);
    }

    @Test
    void yawConvertsToCompassHeading() {
        assertEquals(0f, HudConceptMath.yawToHeadingDeg(0f), 0.001f);
        assertEquals(270f, HudConceptMath.yawToHeadingDeg((float) (Math.PI / 2)), 0.001f);
        assertEquals(90f, HudConceptMath.yawToHeadingDeg((float) (-Math.PI / 2)), 0.001f);
        assertEquals(180f, HudConceptMath.yawToHeadingDeg((float) Math.PI), 0.001f);
    }

    @Test
    void slotMappingCoversNineHotbarSlotsPlusUtilityAndTool() {
        assertEquals(11, HudConceptMath.TOTAL_SLOTS);
        assertEquals(9, HudConceptMath.HOTBAR_SLOT_COUNT);
        assertEquals("1", HudConceptMath.hotbarSlotId(0));
        assertEquals("9", HudConceptMath.hotbarSlotId(8));
        assertEquals("Active1", HudConceptMath.activeOverlayId(0));
        assertEquals("Active9", HudConceptMath.activeOverlayId(8));
        assertEquals(-1, HudConceptMath.clampActiveSlot(-1));
        assertEquals(8, HudConceptMath.clampActiveSlot(8));
        assertEquals(-1, HudConceptMath.clampActiveSlot(9));
        assertEquals("Z", HudConceptMath.SLOT_IDS[9]);
        assertEquals("X", HudConceptMath.SLOT_IDS[10]);
    }

    @Test
    void emptySlotsShareAnEmptyFingerprintAndFingerprintTracksActiveSlot() {
        assertEquals("", HudConceptMath.stackKey(null));
        assertEquals("", HudConceptMath.stackKey(ItemStack.EMPTY));
        ItemStack[] slots = new ItemStack[]{ItemStack.EMPTY, ItemStack.EMPTY};
        assertFalse(RuneCoreHudManager.hotbarFingerprint(slots, 0)
                .equals(RuneCoreHudManager.hotbarFingerprint(slots, 1)));
        assertTrue(RuneCoreHudManager.hotbarFingerprint(slots, 0)
                .contains("active=0"));
    }

    @Test
    void hotbarActivityClassifierIgnoresMovement() {
        assertTrue(RuneCoreHudManager.isHotbarActivity("OnSetActiveHotbarSlot"));
        assertTrue(RuneCoreHudManager.isHotbarActivity("HotbarScrollNext"));
        assertTrue(RuneCoreHudManager.isHotbarActivity("OnPrimaryActivate"));
        assertTrue(RuneCoreHudManager.isHotbarActivity("OnUseItem"));
        assertFalse(RuneCoreHudManager.isHotbarActivity("OnMoveForward"));
        assertFalse(RuneCoreHudManager.isHotbarActivity("OnJump"));
        assertFalse(RuneCoreHudManager.isHotbarActivity(null));
    }

    @Test
    void hudAndManagerSourcesWireTheConceptUi() throws Exception {
        String hud = Files.readString(Path.of("src/main/java/com/cookie/runecore/systems/ui/RuneCoreHud.java"));
        assertTrue(hud.contains("HudConcept/HudConcept.ui"));
        assertTrue(hud.contains("#HealthBar.Value"));
        assertTrue(hud.contains("#ManaBar.Value"));
        assertTrue(hud.contains("#SkillCharge.Value"));
        assertTrue(hud.contains("#CompassLabel"));
        assertTrue(hud.contains("#HotbarSlot"));
        assertTrue(hud.contains("#HotbarDim.Visible"));
        assertTrue(hud.contains("#CreativeHealthBar.Value"));
        assertTrue(hud.contains("#CreativeHotbarSkin.Visible"));
        assertTrue(hud.contains("#ActiveZ.Visible"));
        assertTrue(hud.contains("#ActiveX.Visible"));
        assertTrue(hud.contains("#UtilityPip"));
                
        String manager = Files.readString(Path.of("src/main/java/com/cookie/runecore/systems/ui/RuneCoreHudManager.java"));
        assertTrue(manager.contains("HudComponent.Health"));
        assertTrue(manager.contains("HudComponent.Mana"));
        assertTrue(manager.contains("HudComponent.Compass"));
        assertTrue(manager.contains("HudComponent.Abilities"));
        assertTrue(manager.contains("HudComponent.Hotbar"));
        assertTrue(manager.contains("HudComponent.InputBindings"));
        assertTrue(manager.contains("applyGameState("));
        assertTrue(manager.contains("player.getGameMode() == GameMode.Creative"));
        assertTrue(manager.contains("isUsingToolsItem"));
        assertTrue(manager.contains("readActiveUtilitySlot"));
        assertTrue(manager.contains("IDLE_AFTER_MS"));

        assertNotNull(Path.of("src/main/resources/Common/UI/Custom/HudConcept/HudConcept.ui"));
    }
}
