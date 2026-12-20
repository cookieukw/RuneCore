package com.cookie.runecore.systems;

import com.cookie.runecore.systems.RuneAlchemyCraftingListener.SlotCandidate;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RuneAlchemyCraftingListenerTest {

    private static final String STAFF = "RuneCore_Weapon_Arcane_Staff";
    private static final String TRINKET = "Old_Unitemized_Trinket";

    @Test
    void preExistingUnitemizedGearInOtherSlotsIsNeverSelected() {
        List<SlotCandidate> slots = List.of(
                new SlotCandidate(STAFF, STAFF, false),       // old un-itemized staff untouched
                new SlotCandidate(null, STAFF, false),       // newly crafted output added here
                new SlotCandidate(TRINKET, TRINKET, false)  // old un-itemized trinket untouched
        );
        assertEquals(List.of(1), RuneAlchemyCraftingListener.selectNewOutputSlots(slots, STAFF, 4));
    }

    @Test
    void sameItemIdPresentBeforeCraftIsNotTreatedAsNewOutput() {
        List<SlotCandidate> changedQuantity = List.of(new SlotCandidate(STAFF, STAFF, false));
        assertTrue(RuneAlchemyCraftingListener.selectNewOutputSlots(changedQuantity, STAFF, 3).isEmpty());

        List<SlotCandidate> withNewSlot = List.of(
                new SlotCandidate(STAFF, STAFF, false),
                new SlotCandidate(null, STAFF, false));
        assertEquals(List.of(1), RuneAlchemyCraftingListener.selectNewOutputSlots(withNewSlot, STAFF, 3));
    }

    @Test
    void replacedDifferentItemSlotCountsAsNewOutput() {
        List<SlotCandidate> slots = List.of(new SlotCandidate("Old_Item", STAFF, false));
        assertEquals(List.of(0), RuneAlchemyCraftingListener.selectNewOutputSlots(slots, STAFF, 2));
    }

    @Test
    void emptySlotLimitAndNullsAreHandled() {
        List<SlotCandidate> slots = List.of(
                new SlotCandidate(null, null, false),
                new SlotCandidate(null, STAFF, false),
                new SlotCandidate(null, STAFF, false));
        assertEquals(List.of(1), RuneAlchemyCraftingListener.selectNewOutputSlots(slots, STAFF, 1));
        assertTrue(RuneAlchemyCraftingListener.selectNewOutputSlots(slots, STAFF, 0).isEmpty());
        assertTrue(RuneAlchemyCraftingListener.selectNewOutputSlots(null, STAFF, 2).isEmpty());
        assertTrue(RuneAlchemyCraftingListener.isNewlyCreatedSlot(STAFF, null, STAFF));
        assertFalse(RuneAlchemyCraftingListener.isNewlyCreatedSlot(STAFF, STAFF, STAFF));
        assertFalse(RuneAlchemyCraftingListener.isNewlyCreatedSlot(STAFF, null, null));
    }

    @Test
    void newlyAppearingOutputWithItemizationMetadataIsSkipped() {
        List<SlotCandidate> slots = List.of(
                new SlotCandidate(null, STAFF, true),
                new SlotCandidate(null, STAFF, false));
        assertEquals(List.of(1), RuneAlchemyCraftingListener.selectNewOutputSlots(slots, STAFF, 2));
    }
}
