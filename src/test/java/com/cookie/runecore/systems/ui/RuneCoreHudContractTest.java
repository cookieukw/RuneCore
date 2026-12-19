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
    void everyRegisteredRuneCoreEffectHasIconOrRealFallback() {
        for (String effectId : RuneCore.get().getEffectIds()) {
            String icon = RuneCoreHud.iconNameFor(effectId);
            if (icon != null) {
                assertTrue(RuneCoreHud.knownSlotIcons().contains(icon),
                        "unknown icon selector for " + effectId + ": " + icon);
            } else {
                assertNotNull(RuneCoreHud.fallbackLabel(effectId));
                assertFalse(RuneCoreHud.fallbackLabel(effectId).isBlank(),
                        "empty fallback for " + effectId);
            }
        }
    }

    @Test
    void hudCrashReportedEffectsUseFallbackNeverMissingSelector() {
        for (String effectId : List.of("healing_aura", "frost_nova", "purify",
                "spore_blight", "rooted", "lightning_shock", "vulnerable_mark")) {
            assertNull(RuneCoreHud.iconNameFor(effectId), effectId);
            assertTrue(RuneCoreHud.iconNameFor(effectId) == null
                            || RuneCoreHud.knownSlotIcons().contains(RuneCoreHud.iconNameFor(effectId)),
                    effectId);
        }
        List<ActiveBuff> buffs = List.of(
                new ActiveBuff("u", "healing_aura", 40, 0, null, null),
                new ActiveBuff("u", "frost_nova", 20, 0, null, null),
                new ActiveBuff("u", "purify", 20, 0, null, null),
                new ActiveBuff("u", "poison", 40, 0, null, null));
        List<RuneCoreHud.SlotView> slots = RuneCoreHud.slotViews(buffs, RuneCoreHud.MAX_SLOT_COUNT);
        assertEquals("Poison", slots.get(3).iconName());
        assertEquals("Healing Aura", slots.get(0).fallbackText());
        assertNull(slots.get(0).iconName());
        assertEquals("Frost Nova", slots.get(1).fallbackText());
        assertEquals("Purify", slots.get(2).fallbackText());
    }

    @Test
    void fullPanelAndOverflowRenderSafely() {
        List<ActiveBuff> buffs = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            buffs.add(new ActiveBuff("u", i % 2 == 0 ? "healing_aura" : "frost_nova", 20 + i, 0, null, null));
        }
        List<RuneCoreHud.SlotView> slots = RuneCoreHud.slotViews(buffs, RuneCoreHud.MAX_SLOT_COUNT);
        assertEquals(RuneCoreHud.MAX_SLOT_COUNT, slots.size());
        assertTrue(slots.stream().allMatch(RuneCoreHud.SlotView::visible));
        assertTrue(slots.stream().allMatch(s -> s.iconName() == null && !s.fallbackText().isBlank()));
        List<RuneCoreHud.SlotView> empty = RuneCoreHud.slotViews(List.of(), RuneCoreHud.MAX_SLOT_COUNT);
        assertEquals(RuneCoreHud.MAX_SLOT_COUNT, empty.size());
        assertTrue(empty.stream().noneMatch(RuneCoreHud.SlotView::visible));
    }
}
