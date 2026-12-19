package com.cookie.runecore.content;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SummonRosterTest {

    private static final List<String> ALL_AVAILABLE = SummonRoster.CANDIDATE_ROLES;

    @Test
    void firstCastIncludesSpiritRootAndUndead() {
        List<String> roles = SummonRoster.selectRoles(ALL_AVAILABLE, 0, 2);
        assertEquals(List.of("Spirit_Root", "Wraith"), roles);
        assertTrue(roles.stream().anyMatch(SummonRoster::isSpiritRole));
        assertTrue(roles.stream().anyMatch(SummonRoster::isUndeadRole));
    }

    @Test
    void rotationCoversUndeadAndStaysDistinct() {
        List<String> second = SummonRoster.selectRoles(ALL_AVAILABLE, 1, 2);
        assertEquals(List.of("Wolf_White", "Kweebec_Razorleaf"), second);
        assertEquals(2, second.stream().distinct().count());

        List<String> third = SummonRoster.selectRoles(ALL_AVAILABLE, 2, 2);
        assertEquals(List.of("Golem_Crystal_Thunder", "Skeleton"), third);
        assertTrue(third.stream().anyMatch(SummonRoster::isUndeadRole));

        List<String> fourth = SummonRoster.selectRoles(ALL_AVAILABLE, 3, 2);
        assertEquals(List.of("Zombie", "Spirit_Root"), fourth);
        assertTrue(fourth.stream().anyMatch(SummonRoster::isUndeadRole));
    }

    @Test
    void countsAreCappedAndFallbackUsesAvailableRoles() {
        assertEquals(List.of("Spirit_Root"), SummonRoster.selectRoles(ALL_AVAILABLE, 0, 1));
        assertEquals(ALL_AVAILABLE.size(), SummonRoster.selectRoles(ALL_AVAILABLE, 0, 99).size());
        List<String> fallback = SummonRoster.selectRoles(List.of("Custom_A", "Custom_B"), 0, 2);
        assertEquals(List.of("Custom_A", "Custom_B"), fallback);
        assertTrue(SummonRoster.selectRoles(List.of(), 0, 2).isEmpty());
        assertTrue(SummonRoster.selectRoles(ALL_AVAILABLE, 0, 0).isEmpty());
    }

    @Test
    void roleClassificationRecognizesUndeadAndSpirits() {
        assertTrue(SummonRoster.isUndeadRole("Skeleton"));
        assertTrue(SummonRoster.isUndeadRole("Zombie_Burnt"));
        assertTrue(SummonRoster.isUndeadRole("Wraith_Lantern"));
        assertTrue(SummonRoster.isUndeadRole("Chicken_Undead"));
        assertFalse(SummonRoster.isUndeadRole("Spirit_Root"));
        assertTrue(SummonRoster.isSpiritRole("Spirit_Root"));
        assertTrue(SummonRoster.isSpiritRole("Spirit_Frost"));
        assertFalse(SummonRoster.isSpiritRole("Wolf_White"));
        assertFalse(SummonRoster.isSpiritRole(null));
        assertFalse(SummonRoster.isUndeadRole(null));
    }
}
