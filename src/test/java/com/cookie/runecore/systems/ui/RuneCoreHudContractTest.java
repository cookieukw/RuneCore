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
}
