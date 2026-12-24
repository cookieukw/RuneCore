package com.cookie.runecore.content;

import com.cookie.runecore.api.RuneElement;
import com.cookie.runecore.api.Spell;
import com.cookie.runecore.system.RuneCore;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CoreSpellsTest {

    @BeforeAll
    static void registerContent() {
        CoreSpells.init();
    }

    @Test
    void grimoireExposesOriginalAndExpandedSpellsInOrder() {
        List<String> spells = RuneCore.get().getGrimoireSpells("RuneCore_Grimoire");
        assertEquals(List.of(
                "fireball", "toxic_bolt", "frost_bolt", "mend",
                "entangling_roots", "toxic_spores", "lightning_shock", "ice_lance",
                "wind_blade", "corruption_orb", "healing_aura", "vulnerable_mark",
                "healing_totem", "slowness_totem",
                "chain_lightning", "frost_nova", "purify",
                "tornado", "blizzard", "thorns", "vine_prison", "fire_trap",
                "flamethrower", "summon", "void_portal"), spells);
    }

    @Test
    void fantasySpellsHaveExpectedConfig() {
        assertSpell("tornado", 28, RuneElement.WIND, 2, 100, Map.of("tornado", 100));
        assertSpell("blizzard", 30, RuneElement.ICE, 2, 110, Map.of("blizzard", 120));
        assertSpell("thorns", 20, RuneElement.EARTH, 90, Map.of("thorns", 200));
        assertSpell("vine_prison", 24, RuneElement.EARTH, 2, 90, Map.of("vine_prison", 80));
        assertSpell("fire_trap", 22, RuneElement.FIRE, 80, Map.of("fire_trap", 160));
        assertSpell("flamethrower", 24, RuneElement.FIRE, 90, Map.of("flamethrower", 60));

        Spell summon = RuneCore.get().getSpell("summon");
        assertNotNull(summon);
        assertTrue(summon.isSelfTargeted());
        assertEquals(30, summon.getResourceCost().get("mana"));
        assertEquals(1, summon.getEssenceCost().get(RuneElement.LIFE));
        assertEquals(200, summon.getCooldownTicks());
        assertEquals(List.of("summon"), summon.getEffectIds());

        Spell portal = RuneCore.get().getSpell("void_portal");
        assertNotNull(portal);
        assertTrue(portal.isSelfTargeted());
        assertEquals(26, portal.getResourceCost().get("mana"));
        assertEquals(1, portal.getEssenceCost().get(RuneElement.VOID));
        assertEquals(120, portal.getCooldownTicks());
        assertEquals(List.of("void_portal"), portal.getEffectIds());
    }

    @Test
    void fantasyCoreRunesReferenceMatchingPayloads() {
        assertRunePayload("rune_tornado", false, "tornado", 100);
        assertRunePayload("rune_blizzard", false, "blizzard", 120);
        assertRunePayload("rune_thorns", true, "thorns", 200);
        assertRunePayload("rune_vine_prison", false, "vine_prison", 80);
        assertRunePayload("rune_fire_trap", false, "fire_trap", 160);
        assertRunePayload("rune_flamethrower", true, "flamethrower", 60);
        assertRunePayload("rune_summon", true, "summon", null);
        assertRunePayload("rune_void_portal", true, "void_portal", null);
    }

    @Test
    void mendAndStormBalanceUsesTheBuffedValues() {
        Spell mend = RuneCore.get().getSpell("mend");
        assertNotNull(mend);
        assertEquals(List.of("instant_health", "regeneration"), mend.getEffectIds());
        assertEquals(200, mend.getEffectDurationTicks("regeneration"));

        Spell storm = RuneCore.get().getSpell("rune_storm");
        assertNotNull(storm);
        assertEquals(List.of("lightning_shock", "weakness", "blindness"), storm.getEffectIds());
        assertEquals(60, storm.getEffectDurationTicks("lightning_shock"));
        assertEquals(240, storm.getEffectDurationTicks("weakness"));
        assertEquals(100, storm.getEffectDurationTicks("blindness"));
    }

    @Test
    void entanglingRootsHasItsSpecificLongerRange() {
        assertEquals(32.0f, RuneCore.get().getSpell("entangling_roots").getRange());
        assertEquals(32.0f, RuneCore.get().getSpell("rune_entangling_roots").getRange());
        assertEquals(com.cookie.runecore.api.SpellTargeting.DEFAULT_RANGE,
                RuneCore.get().getSpell("toxic_bolt").getRange());
    }

    @Test
    void priorWaveCoreRunesCoverTheThirteenEarlierSpells() {
        assertRunePayload("rune_entangling_roots", false, "rooted", 100);
        assertRunePayload("rune_toxic_spores", false, "spore_blight", 160);
        assertRunePayload("rune_lightning_shock", false, "lightning_shock", 60);
        assertRunePayload("rune_ice_lance", false, "launch_ice_lance", null);
        assertEquals("RuneCore_Ice_Lance", RuneCore.get().getSpell("rune_ice_lance").getProjectileConfigId());
        assertRunePayload("rune_wind_blade", false, "launch_wind_blade", null);
        assertEquals("RuneCore_Wind_Blade", RuneCore.get().getSpell("rune_wind_blade").getProjectileConfigId());
        assertRunePayload("rune_corruption_orb", false, "launch_corruption_orb", null);
        assertEquals("RuneCore_Corruption_Orb", RuneCore.get().getSpell("rune_corruption_orb").getProjectileConfigId());

        Spell aura = RuneCore.get().getSpell("rune_healing_aura");
        assertNotNull(aura);
        assertTrue(aura.isSelfTargeted());
        assertEquals(List.of("instant_health", "healing_aura"), aura.getEffectIds());
        assertEquals(200, aura.getEffectDurationTicks("healing_aura"));

        assertRunePayload("rune_vulnerable_mark", false, "vulnerable_mark", 120);
        assertRunePayload("rune_healing_totem", false, "deploy_healing_totem", null);
        assertNull(RuneCore.get().getSpell("rune_healing_totem").getProjectileConfigId());
        assertRunePayload("rune_slowness_totem", false, "deploy_slowness_totem", null);
        assertNull(RuneCore.get().getSpell("rune_slowness_totem").getProjectileConfigId());

        Spell arc = RuneCore.get().getSpell("rune_chain_lightning");
        assertNotNull(arc);
        assertFalse(arc.isSelfTargeted());
        assertEquals(List.of("lightning_shock", "chain_lightning_jump"), arc.getEffectIds());
        assertEquals(60, arc.getEffectDurationTicks("lightning_shock"));

        assertRunePayload("rune_frost_nova", true, "frost_nova", 20);
        Spell cleanse = RuneCore.get().getSpell("rune_purify");
        assertNotNull(cleanse);
        assertTrue(cleanse.isSelfTargeted());
        assertEquals(List.of("purify", "regeneration"), cleanse.getEffectIds());
        assertEquals(20, cleanse.getEffectDurationTicks("purify"));
        assertEquals(100, cleanse.getEffectDurationTicks("regeneration"));
    }

    private static void assertRunePayload(String id, boolean selfTargeted, String effectId, Integer duration) {
        Spell spell = RuneCore.get().getSpell(id);
        assertNotNull(spell, "missing rune spell " + id);
        assertEquals(selfTargeted, spell.isSelfTargeted(), id + " self target");
        assertEquals(List.of(effectId), spell.getEffectIds(), id + " effects");
        assertTrue(spell.getResourceCost().isEmpty(), id + " mana is paid by the native ability");
        assertEquals(0, spell.getCooldownTicks(), id + " cooldown is paid by the native ability");
        if (duration != null) {
            assertEquals(duration, spell.getEffectDurationTicks(effectId), id + " duration");
        }
    }

    @Test
    void originalOffensiveSpellsLaunchProjectiles() {
        assertProjectileSpell("fireball", 20, RuneElement.FIRE, 40,
                "RuneCore_Fireball", List.of("launch_fireball"));
        assertProjectileSpell("toxic_bolt", 15, RuneElement.POISON, 30,
                "RuneCore_Toxic_Bolt", List.of("launch_toxic_bolt"));
        assertProjectileSpell("frost_bolt", 18, RuneElement.ICE, 35,
                "RuneCore_Frost_Bolt", List.of("launch_frost_bolt"));
    }

    @Test
    void expandedSpellsHaveExpectedCostsAndEffects() {
        assertSpell("entangling_roots", 18, RuneElement.EARTH, 60, Map.of("rooted", 100));
        assertSpell("toxic_spores", 18, RuneElement.POISON, 45, Map.of("spore_blight", 160));
        assertSpell("lightning_shock", 20, RuneElement.LIGHTNING, 50, Map.of("lightning_shock", 60));
        assertProjectileSpell("ice_lance", 18, RuneElement.ICE, 45,
                "RuneCore_Ice_Lance", List.of("launch_ice_lance"));
        assertProjectileSpell("wind_blade", 15, RuneElement.WIND, 30,
                "RuneCore_Wind_Blade", List.of("launch_wind_blade"));
        assertProjectileSpell("corruption_orb", 22, RuneElement.VOID, 55,
                "RuneCore_Corruption_Orb", List.of("launch_corruption_orb"));
        assertSpell("vulnerable_mark", 16, RuneElement.SHADOW, 60, Map.of("vulnerable_mark", 120));
        Spell healingTotem = RuneCore.get().getSpell("healing_totem");
        Spell slownessTotem = RuneCore.get().getSpell("slowness_totem");
        assertNotNull(healingTotem);
        assertNotNull(slownessTotem);
        assertEquals(List.of("deploy_healing_totem"), healingTotem.getEffectIds());
        assertEquals(List.of("deploy_slowness_totem"), slownessTotem.getEffectIds());
        assertNull(healingTotem.getProjectileConfigId());
        assertNull(slownessTotem.getProjectileConfigId());
        assertEquals(25, healingTotem.getResourceCost().get("mana"));
        assertEquals(1, healingTotem.getEssenceCost().get(RuneElement.LIFE));
        assertEquals(100, healingTotem.getCooldownTicks());
        assertEquals(20, slownessTotem.getResourceCost().get("mana"));
        assertEquals(1, slownessTotem.getEssenceCost().get(RuneElement.EARTH));
        assertEquals(90, slownessTotem.getCooldownTicks());
    }

    @Test
    void secondWaveSpellsHaveExpectedConfig() {
        Spell chain = RuneCore.get().getSpell("chain_lightning");
        assertNotNull(chain);
        assertEquals(24, chain.getResourceCost().get("mana"));
        assertEquals(2, chain.getEssenceCost().get(RuneElement.LIGHTNING));
        assertEquals(80, chain.getCooldownTicks());
        assertEquals(List.of("lightning_shock", "chain_lightning_jump"), chain.getEffectIds());
        assertEquals(60, chain.getEffectDurationTicks("lightning_shock"));

        Spell nova = RuneCore.get().getSpell("frost_nova");
        assertNotNull(nova);
        assertTrue(nova.isSelfTargeted());
        assertEquals(22, nova.getResourceCost().get("mana"));
        assertEquals(1, nova.getEssenceCost().get(RuneElement.ICE));
        assertEquals(70, nova.getCooldownTicks());
        assertEquals(List.of("frost_nova"), nova.getEffectIds());
        assertEquals(20, nova.getEffectDurationTicks("frost_nova"));

        Spell purify = RuneCore.get().getSpell("purify");
        assertNotNull(purify);
        assertTrue(purify.isSelfTargeted());
        assertEquals(20, purify.getResourceCost().get("mana"));
        assertEquals(1, purify.getEssenceCost().get(RuneElement.LIFE));
        assertEquals(80, purify.getCooldownTicks());
        assertEquals(List.of("purify", "regeneration"), purify.getEffectIds());
        assertEquals(20, purify.getEffectDurationTicks("purify"));
        assertEquals(100, purify.getEffectDurationTicks("regeneration"));
    }

    @Test
    void healingAuraIsSelfTargeted() {
        Spell spell = RuneCore.get().getSpell("healing_aura");
        assertNotNull(spell);
        assertTrue(spell.isSelfTargeted());
        assertEquals(25, spell.getResourceCost().get("mana"));
        assertEquals(1, spell.getEssenceCost().get(RuneElement.LIFE));
        assertEquals(70, spell.getCooldownTicks());
        assertEquals(List.of("instant_health", "healing_aura"), spell.getEffectIds());
        assertEquals(200, spell.getEffectDurationTicks("healing_aura"));
    }

    private static void assertProjectileSpell(String id, int mana, RuneElement essence, int cooldown,
                                              String projectileConfig, List<String> effectIds) {
        Spell spell = RuneCore.get().getSpell(id);
        assertNotNull(spell, "missing spell " + id);
        assertEquals(mana, spell.getResourceCost().get("mana"), id + " mana");
        assertEquals(1, spell.getEssenceCost().get(essence), id + " essence");
        assertEquals(cooldown, spell.getCooldownTicks(), id + " cooldown");
        assertEquals(projectileConfig, spell.getProjectileConfigId(), id + " projectile");
        assertEquals(effectIds, spell.getEffectIds(), id + " effects");
    }

    private static void assertSpell(String id, int mana, RuneElement essence, int cooldown,
                                    Map<String, Integer> effects) {
        assertSpell(id, mana, essence, 1, cooldown, effects);
    }

    private static void assertSpell(String id, int mana, RuneElement essence, int essenceAmount,
                                    int cooldown, Map<String, Integer> effects) {
        Spell spell = RuneCore.get().getSpell(id);
        assertNotNull(spell, "missing spell " + id);
        assertEquals(mana, spell.getResourceCost().get("mana"), id + " mana");
        assertEquals(essenceAmount, spell.getEssenceCost().get(essence), id + " essence");
        assertEquals(cooldown, spell.getCooldownTicks(), id + " cooldown");
        assertEquals(effects.keySet(), new java.util.HashSet<>(spell.getEffectIds()), id + " effects");
        effects.forEach((effectId, duration) ->
                assertEquals(duration, spell.getEffectDurationTicks(effectId), id + " " + effectId));
    }
}
