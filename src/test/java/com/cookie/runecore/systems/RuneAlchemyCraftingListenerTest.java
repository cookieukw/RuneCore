package com.cookie.runecore.systems;

import com.cookie.runecore.systems.RuneAlchemyCraftingListener.SlotCandidate;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RuneAlchemyCraftingListenerTest {

    private static final String ROBE = "RuneCore_Armor_Arcane_Chest";
    private static final String TRINKET = "Old_Unitemized_Trinket";

    @Test
    void preExistingUnitemizedGearInOtherSlotsIsNeverSelected() {
        List<SlotCandidate> slots = List.of(
                new SlotCandidate(ROBE, ROBE, false),       // old un-itemized robe untouched
                new SlotCandidate(null, ROBE, false),       // newly crafted output added here
                new SlotCandidate(TRINKET, TRINKET, false)  // old un-itemized trinket untouched
        );
        assertEquals(List.of(1), RuneAlchemyCraftingListener.selectNewOutputSlots(slots, ROBE, 4));
    }

    @Test
    void sameItemIdPresentBeforeCraftIsNotTreatedAsNewOutput() {
        List<SlotCandidate> changedQuantity = List.of(new SlotCandidate(ROBE, ROBE, false));
        assertTrue(RuneAlchemyCraftingListener.selectNewOutputSlots(changedQuantity, ROBE, 3).isEmpty());

        List<SlotCandidate> withNewSlot = List.of(
                new SlotCandidate(ROBE, ROBE, false),
                new SlotCandidate(null, ROBE, false));
        assertEquals(List.of(1), RuneAlchemyCraftingListener.selectNewOutputSlots(withNewSlot, ROBE, 3));
    }

    @Test
    void replacedDifferentItemSlotCountsAsNewOutput() {
        List<SlotCandidate> slots = List.of(new SlotCandidate("Old_Item", ROBE, false));
        assertEquals(List.of(0), RuneAlchemyCraftingListener.selectNewOutputSlots(slots, ROBE, 2));
    }

    @Test
    void emptySlotLimitAndNullsAreHandled() {
        List<SlotCandidate> slots = List.of(
                new SlotCandidate(null, null, false),
                new SlotCandidate(null, ROBE, false),
                new SlotCandidate(null, ROBE, false));
        assertEquals(List.of(1), RuneAlchemyCraftingListener.selectNewOutputSlots(slots, ROBE, 1));
        assertTrue(RuneAlchemyCraftingListener.selectNewOutputSlots(slots, ROBE, 0).isEmpty());
        assertTrue(RuneAlchemyCraftingListener.selectNewOutputSlots(null, ROBE, 2).isEmpty());
        assertTrue(RuneAlchemyCraftingListener.isNewlyCreatedSlot(ROBE, null, ROBE));
        assertFalse(RuneAlchemyCraftingListener.isNewlyCreatedSlot(ROBE, ROBE, ROBE));
        assertFalse(RuneAlchemyCraftingListener.isNewlyCreatedSlot(ROBE, null, null));
    }

    @Test
    void newlyAppearingOutputWithItemizationMetadataIsSkipped() {
        List<SlotCandidate> slots = List.of(
                new SlotCandidate(null, ROBE, true),
                new SlotCandidate(null, ROBE, false));
        assertEquals(List.of(1), RuneAlchemyCraftingListener.selectNewOutputSlots(slots, ROBE, 2));
    }
}
