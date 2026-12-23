package com.cookie.runecore.systems.ui;

import com.cookie.runecore.api.ActiveBuff;
import com.cookie.runecore.system.RuneCore;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RuneCoreHudContractTest {

    @BeforeAll
    static void initCore() {
        RuneCore.get().initDefaults();
    }

    @Test
    void knownIconSetMatchesStatusEffectsUiExactly() throws Exception {
        String ui = Files.readString(Path.of("src/main/resources/Common/UI/Custom/StatusEffects.ui"));
        Matcher matcher = Pattern.compile("Group #(\\w+)Icon\\s*\\{").matcher(ui);
        Set<String> uiIcons = new HashSet<>();
        while (matcher.find()) uiIcons.add(matcher.group(1));
        assertEquals(uiIcons, RuneCoreHud.knownSlotIcons());
    }

    @Test
    void everyKnownIconSelectorExistsAndUnknownIconsAreSuppressed() {
        for (String effectId : RuneCore.get().getEffectIds()) {
            String icon = RuneCoreHud.iconNameFor(effectId);
            if (icon != null) {
                assertTrue(RuneCoreHud.knownSlotIcons().contains(icon),
                        "unknown icon selector for " + effectId + ": " + icon);
            }
        }
        assertNull(RuneCoreHud.iconNameFor("frost_nova"));
        assertNull(RuneCoreHud.iconNameFor("purify"));
        assertNull(RuneCoreHud.iconNameFor("unknown_internal_spell"));
        assertEquals("frozen", HudStatusResolver.resolve("RuneCore_FrostNova"));
    }

    @Test
    void internalSpellEffectsAreSuppressedInsteadOfRenderedAsPlainNames() {
        for (String effectId : List.of("healing_aura", "frost_nova", "purify",
                "spore_blight", "rooted", "lightning_shock", "vulnerable_mark")) {
            assertNull(RuneCoreHud.iconNameFor(effectId), effectId);
        }
        List<ActiveBuff> buffs = List.of(
                new ActiveBuff("u", "healing_aura", 40, 0, null, null),
                new ActiveBuff("u", "frost_nova", 20, 0, null, null),
                new ActiveBuff("u", "purify", 20, 0, null, null),
                new ActiveBuff("u", "poison", 40, 0, null, null));
        List<RuneCoreHud.SlotView> slots = RuneCoreHud.slotViews(buffs, RuneCoreHud.MAX_SLOT_COUNT);
        assertEquals("Poison", slots.get(0).iconName());
        assertTrue(slots.get(0).visible());
        assertEquals("2s", slots.get(0).timeText());
        for (int i = 1; i < slots.size(); i++) {
            assertFalse(slots.get(i).visible());
            assertNull(slots.get(i).iconName());
        }
    }

    @Test
    void fullPanelDeduplicatesIconsAndOverflowFitsSlots() {
        List<String> ids = List.of("frozen", "poison", "burn", "bleeding", "decay", "electrified",
                "slowness", "weakness", "regeneration", "resistance", "strength", "speed");
        List<ActiveBuff> buffs = new ArrayList<>();
        for (int i = 0; i < ids.size(); i++) {
            buffs.add(new ActiveBuff("u", ids.get(i), 20 + i, 0, null, null));
        }
        List<RuneCoreHud.SlotView> slots = RuneCoreHud.slotViews(buffs, RuneCoreHud.MAX_SLOT_COUNT);
        assertEquals(RuneCoreHud.MAX_SLOT_COUNT, slots.size());
        assertTrue(slots.stream().allMatch(RuneCoreHud.SlotView::visible));
        assertTrue(slots.stream().allMatch(s -> s.iconName() != null));
        assertEquals(RuneCoreHud.MAX_SLOT_COUNT,
                slots.stream().map(RuneCoreHud.SlotView::iconName).distinct().count());

        List<ActiveBuff> duplicates = List.of(
                new ActiveBuff("u", "poison", 20, 0, null, null),
                new ActiveBuff("u", "poison", 60, 0, null, null));
        List<RuneCoreHud.SlotView> deduped = RuneCoreHud.slotViews(duplicates, RuneCoreHud.MAX_SLOT_COUNT);
        assertEquals("Poison", deduped.get(0).iconName());
        assertFalse(deduped.get(1).visible());

        List<RuneCoreHud.SlotView> empty = RuneCoreHud.slotViews(List.of(), RuneCoreHud.MAX_SLOT_COUNT);
        assertEquals(RuneCoreHud.MAX_SLOT_COUNT, empty.size());
        assertTrue(empty.stream().noneMatch(RuneCoreHud.SlotView::visible));
    }

    @Test
    void statusEffectSlotsDeclareExplicitSquareAnchors() throws Exception {
        String ui = Files.readString(Path.of("src/main/resources/Common/UI/Custom/StatusEffects.ui"));
        Matcher matcher = Pattern.compile(
                "@StatusEffectSlot\\s+#Effect([1-8])\\s*\\{[^}]*Anchor:\\s*\\(([^)]*)\\)",
                Pattern.DOTALL).matcher(ui);
        int[] expectedLeft = {0, 82, 0, 82, 0, 82, 0, 82};
        int[] expectedTop = {0, 0, 84, 84, 168, 168, 252, 252};
        int count = 0;
        while (matcher.find()) {
            int index = Integer.parseInt(matcher.group(1)) - 1;
            String anchor = matcher.group(2);
            assertTrue(anchor.contains("Left: " + expectedLeft[index]), "Effect" + (index + 1) + ": " + anchor);
            assertTrue(anchor.contains("Top: " + expectedTop[index]), "Effect" + (index + 1) + ": " + anchor);
            // Overriding @StatusEffectSlot Anchor replaces the template anchor entirely; the slot
            // must keep its 76x76 size or it stretches across the 160x328 container.
            assertTrue(anchor.contains("Width: 76"), "Effect" + (index + 1) + ": " + anchor);
            assertTrue(anchor.contains("Height: 76"), "Effect" + (index + 1) + ": " + anchor);
            count++;
        }
        assertEquals(8, count, "expected anchors for #Effect1..#Effect8");
    }

    @Test
    void everyNativeMapMarkerIconHasResolvableUiExpression() throws Exception {
        Path markersDir = Path.of("src/main/resources/Common/UI/Custom/HudConcept/MapMarkers");
        List<Path> files;
        try (var stream = Files.list(markersDir)) {
            files = stream.filter(path -> path.getFileName().toString().toLowerCase().endsWith(".png"))
                    .sorted()
                    .toList();
        }
        assertEquals(24, files.size(), "expected the 24 native WorldMap marker icons");
        String ui = Files.readString(
                Path.of("src/main/resources/Common/UI/Custom/HudConcept/HudConcept.ui"));
        for (Path file : files) {
            String fileName = file.getFileName().toString();
            String expression = RuneCoreHud.markerExpressionName(fileName);
            assertTrue(expression.matches("Marker[A-Za-z0-9]+"), expression);
            String declaration = "@" + expression
                    + " = PatchStyle(TexturePath: \"MapMarkers/" + fileName + "\");";
            assertTrue(ui.contains(declaration), "missing declaration in HudConcept.ui: " + declaration);
        }
        assertEquals("MarkerTempleGateway", RuneCoreHud.markerExpressionName("Temple_Gateway.png"));
        assertEquals("MarkerTempleGatewayCTA", RuneCoreHud.markerExpressionName("Temple_GatewayCTA.png"));
        assertEquals("MarkerCoordinate", RuneCoreHud.markerExpressionName(null));
        assertEquals("MarkerCoordinate", RuneCoreHud.markerExpressionName("Unknown.png"));
    }

    @Test
    void cameraUnlockUsesNativeCustomReset() throws Exception {
        String effectHelper = Files.readString(Path.of("src/main/java/com/cookie/runecore/api/EffectHelper.java"));
        String nausea = Files.readString(Path.of("src/main/java/com/cookie/runecore/api/NauseaEffect.java"));
        String reset = "new SetServerCamera(ClientCameraView.Custom, false, null)";
        assertTrue(effectHelper.contains(reset), "EffectHelper camera unlock must use native reset");
        assertFalse(effectHelper.contains("ClientCameraView.FirstPerson, false"),
                "FirstPerson/false leaves third-person players with a hidden model");
        assertTrue(nausea.contains(reset), "NauseaEffect revert must use native reset");
        assertFalse(nausea.contains("ClientCameraView.FirstPerson"),
                "NauseaEffect must not force FirstPerson on revert");
    }
}
