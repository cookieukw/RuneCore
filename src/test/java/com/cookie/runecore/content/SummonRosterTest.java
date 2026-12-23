package com.cookie.runecore.content;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SummonRosterTest {

    private static final List<String> ALL_AVAILABLE = SummonRoster.CANDIDATE_ROLES;

    @Test
    void firstCastPairsNatureFamiliarWithUndeadGuardian() {
        List<String> roles = SummonRoster.selectRoles(ALL_AVAILABLE, 0, 2);
        assertEquals(List.of(SummonRoster.WOLF, SummonRoster.RISEN_KNIGHT), roles);
        assertTrue(roles.stream().anyMatch(SummonRoster::isUndeadRole));
    }

    @Test
    void rotationCoversEverySummonedAllyAndStaysDistinct() throws Exception {
        List<String> second = SummonRoster.selectRoles(ALL_AVAILABLE, 1, 2);
        assertEquals(List.of(SummonRoster.KWEEBEC, SummonRoster.RISEN_GUNNER), second);
        assertEquals(2, second.stream().distinct().count());
        assertTrue(second.stream().anyMatch(SummonRoster::isUndeadRole));

        List<String> third = SummonRoster.selectRoles(ALL_AVAILABLE, 2, 2);
        assertEquals(List.of(SummonRoster.WOLF, SummonRoster.RISEN_KNIGHT), third);

        for (String role : SummonRoster.CANDIDATE_ROLES) {
            if (role.equals("Risen_Knight") || role.equals("Risen_Gunner")) continue;
            String json = Files.readString(Path.of(
                    "src/main/resources/Server/NPC/Roles/RuneCore/" + role + ".json"));
            assertTrue(json.contains("\"Reference\": \"Template_Summoned_Ally\""),
                    role + " must inherit the native summoned-ally behavior");
            assertTrue(json.contains("\"" + role + "\""), role + " must join its own flock");
        }
        assertFalse(SummonRoster.CANDIDATE_ROLES.contains("Skeleton"));
        assertFalse(SummonRoster.CANDIDATE_ROLES.contains("Zombie"));
        assertFalse(SummonRoster.CANDIDATE_ROLES.contains("Wraith"));
        assertFalse(SummonRoster.CANDIDATE_ROLES.contains("Wolf_White"));
    }

    @Test
    void countsAreCappedAndFallbackUsesAvailableRoles() {
        assertEquals(List.of(SummonRoster.WOLF), SummonRoster.selectRoles(ALL_AVAILABLE, 0, 1));
        assertEquals(ALL_AVAILABLE.size(), SummonRoster.selectRoles(ALL_AVAILABLE, 0, 99).size());
        List<String> fallback = SummonRoster.selectRoles(List.of("Custom_A", "Custom_B"), 0, 2);
        assertEquals(List.of("Custom_A", "Custom_B"), fallback);
        assertTrue(SummonRoster.selectRoles(List.of(), 0, 2).isEmpty());
        assertTrue(SummonRoster.selectRoles(ALL_AVAILABLE, 0, 0).isEmpty());
    }

    @Test
    void roleClassificationRecognizesUndeadAndSpirits() {
        assertTrue(SummonRoster.isUndeadRole("Skeleton"));
        assertTrue(SummonRoster.isUndeadRole("Risen_Knight"));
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
