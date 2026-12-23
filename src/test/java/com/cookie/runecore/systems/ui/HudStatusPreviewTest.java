package com.cookie.runecore.systems.ui;

import com.cookie.runecore.api.ActiveBuff;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HudStatusPreviewTest {

    @Test
    void previewFillsAllEightSlotsOnFirstPage() {
        List<ActiveBuff> buffs = RuneCoreHudManager.previewBuffs("u", 1);
        assertEquals(8, buffs.size());
        List<RuneCoreHud.SlotView> slots = RuneCoreHud.slotViews(buffs, RuneCoreHud.MAX_SLOT_COUNT);
        assertEquals(8, slots.size());
        assertTrue(slots.stream().allMatch(RuneCoreHud.SlotView::visible));
        assertTrue(slots.stream().allMatch(s -> s.iconName() != null));
        assertEquals(8, slots.stream().map(RuneCoreHud.SlotView::iconName).distinct().count());
    }

    @Test
    void previewPagesCoverEveryKnownStatusIcon() {
        int pages = RuneCoreHudManager.statusPreviewPageCount();
        assertEquals(4, pages);
        java.util.Set<String> icons = new java.util.HashSet<>();
        int total = 0;
        for (int page = 1; page <= pages; page++) {
            List<ActiveBuff> buffs = RuneCoreHudManager.previewBuffs("u", page);
            total += buffs.size();
            List<RuneCoreHud.SlotView> slots = RuneCoreHud.slotViews(buffs, RuneCoreHud.MAX_SLOT_COUNT);
            for (RuneCoreHud.SlotView slot : slots) {
                if (slot.visible()) icons.add(slot.iconName());
            }
        }
        assertEquals(RuneCoreHudManager.PREVIEW_STATUS_IDS.length, total);
        assertEquals(RuneCoreHud.knownSlotIcons(), icons);
        assertEquals(2, RuneCoreHudManager.previewBuffs("u", 4).size());
    }
}
