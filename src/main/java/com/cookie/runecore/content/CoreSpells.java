package com.cookie.runecore.content;

import com.cookie.runecore.api.RuneElement;
import com.cookie.runecore.api.Spell;
import com.cookie.runecore.system.RuneCore;
import com.cookie.runemagic.FireballSpell;

import java.util.List;

public class CoreSpells {
    public static void init() {
        RuneCore core = RuneCore.get();

        // "Fireball": Specialized CombatSpell
        FireballSpell fireball = new FireballSpell();

        // "Toxic Bolt": projectile that applies poison on hit.
        Spell toxicBolt = new Spell("toxic_bolt", (ctx) -> true)
                .addCost("mana", 15)
                .addEssenceRequirement(RuneElement.POISON, 1)
                .cooldown(30)
                .projectile("RuneCore_Toxic_Bolt")
                .addEffect("launch_toxic_bolt");

        // "Frost Bolt": ice projectile, slow + brief freeze.
        Spell frostBolt = new Spell("frost_bolt", (ctx) -> true)
                .addCost("mana", 18)
                .addEssenceRequirement(RuneElement.ICE, 1)
                .cooldown(35)
                .projectile("RuneCore_Frost_Bolt")
                .addEffect("launch_frost_bolt");

        // "Mend": self heal + regeneration.
        Spell mend = new Spell("mend", (ctx) -> true)
                .selfTarget()
                .addCost("mana", 20)
                .addEssenceRequirement(RuneElement.LIFE, 1)
                .cooldown(60)
                .addEffect("instant_health")
                .addEffect("regeneration", 160);

        // First grimoire expansion: status-driven spells built from native Hytale effects.
        Spell entanglingRoots = new Spell("entangling_roots", (ctx) -> true)
                .addCost("mana", 18)
                .addEssenceRequirement(RuneElement.EARTH, 1)
                .cooldown(60)
                .addEffect("rooted", 100);

        Spell toxicSpores = new Spell("toxic_spores", (ctx) -> true)
                .addCost("mana", 18)
                .addEssenceRequirement(RuneElement.POISON, 1)
                .cooldown(45)
                .addEffect("spore_blight", 160);

        Spell lightningShock = new Spell("lightning_shock", (ctx) -> true)
                .addCost("mana", 20)
                .addEssenceRequirement(RuneElement.LIGHTNING, 1)
                .cooldown(50)
                .addEffect("lightning_shock", 60);

        Spell iceLance = new Spell("ice_lance", (ctx) -> true)
                .addCost("mana", 18)
                .addEssenceRequirement(RuneElement.ICE, 1)
                .cooldown(45)
                .projectile("RuneCore_Ice_Lance")
                .addEffect("launch_ice_lance");

        Spell windBlade = new Spell("wind_blade", (ctx) -> true)
                .addCost("mana", 15)
                .addEssenceRequirement(RuneElement.WIND, 1)
                .cooldown(30)
                .projectile("RuneCore_Wind_Blade")
                .addEffect("launch_wind_blade");

        Spell corruptionOrb = new Spell("corruption_orb", (ctx) -> true)
                .addCost("mana", 22)
                .addEssenceRequirement(RuneElement.VOID, 1)
                .cooldown(55)
                .projectile("RuneCore_Corruption_Orb")
                .addEffect("launch_corruption_orb");

        Spell healingAura = new Spell("healing_aura", (ctx) -> true)
                .selfTarget()
                .addCost("mana", 25)
                .addEssenceRequirement(RuneElement.LIFE, 1)
                .cooldown(70)
                .addEffect("instant_health")
                .addEffect("healing_aura", 200);

        Spell vulnerableMark = new Spell("vulnerable_mark", (ctx) -> true)
                .addCost("mana", 16)
                .addEssenceRequirement(RuneElement.SHADOW, 1)
                .cooldown(60)
                .addEffect("vulnerable_mark", 120);

        Spell healingTotem = new Spell("healing_totem", (ctx) -> true)
                .addCost("mana", 25)
                .addEssenceRequirement(RuneElement.LIFE, 1)
                .cooldown(100)
                .projectile("Projectile_Config_Healing_Totem_Deploy")
                .addEffect("launch_healing_totem");

        Spell slownessTotem = new Spell("slowness_totem", (ctx) -> true)
                .addCost("mana", 20)
                .addEssenceRequirement(RuneElement.EARTH, 1)
                .cooldown(90)
                .projectile("Projectile_Config_Slowness_Totem_Deploy")
                .addEffect("launch_slowness_totem");

        // Second wave: chained lightning, self-centred frost nova and cleanse.
        Spell chainLightning = new Spell("chain_lightning", (ctx) -> true)
                .addCost("mana", 24)
                .addEssenceRequirement(RuneElement.LIGHTNING, 2)
                .cooldown(80)
                .addEffect("lightning_shock", 60)
                .addEffect("chain_lightning_jump");

        Spell frostNova = new Spell("frost_nova", (ctx) -> true)
                .selfTarget()
                .addCost("mana", 22)
                .addEssenceRequirement(RuneElement.ICE, 1)
                .cooldown(70)
                .addEffect("frost_nova", 20);

        Spell purify = new Spell("purify", (ctx) -> true)
                .selfTarget()
                .addCost("mana", 20)
                .addEssenceRequirement(RuneElement.LIFE, 1)
                .cooldown(80)
                .addEffect("purify", 20)
                .addEffect("regeneration", 100);

        // Fantasy expansion: tornado, blizzard, thorns, vine prison, fire trap, flamethrower,
        // summon and void portal. Persistent fields tick on the caster's world thread.
        Spell tornado = new Spell("tornado", (ctx) -> true)
                .addCost("mana", 28)
                .addEssenceRequirement(RuneElement.WIND, 2)
                .cooldown(100)
                .addEffect("tornado", 100);

        Spell blizzard = new Spell("blizzard", (ctx) -> true)
                .addCost("mana", 30)
                .addEssenceRequirement(RuneElement.ICE, 2)
                .cooldown(110)
                .addEffect("blizzard", 120);

        Spell thorns = new Spell("thorns", (ctx) -> true)
                .selfTarget()
                .addCost("mana", 20)
                .addEssenceRequirement(RuneElement.EARTH, 1)
                .cooldown(90)
                .addEffect("thorns", 200);

        Spell vinePrison = new Spell("vine_prison", (ctx) -> true)
                .addCost("mana", 24)
                .addEssenceRequirement(RuneElement.EARTH, 2)
                .cooldown(90)
                .addEffect("vine_prison", 80);

        Spell fireTrap = new Spell("fire_trap", (ctx) -> true)
                .addCost("mana", 22)
                .addEssenceRequirement(RuneElement.FIRE, 1)
                .cooldown(80)
                .addEffect("fire_trap", 160);

        Spell flamethrower = new Spell("flamethrower", (ctx) -> true)
                .selfTarget()
                .addCost("mana", 24)
                .addEssenceRequirement(RuneElement.FIRE, 1)
                .cooldown(90)
                .addEffect("flamethrower", 60);

        Spell summon = new Spell("summon", (ctx) -> true)
                .selfTarget()
                .addCost("mana", 30)
                .addEssenceRequirement(RuneElement.LIFE, 1)
                .cooldown(200)
                .addEffect("summon");

        Spell voidPortal = new Spell("void_portal", (ctx) -> true)
                .selfTarget()
                .addCost("mana", 26)
                .addEssenceRequirement(RuneElement.VOID, 1)
                .cooldown(120)
                .addEffect("void_portal");

        // RuneCore core runes. Mana and cooldown are paid by Hytale's native Ability system;
        // these spell definitions only contain the effect payload executed by the rune.
        Spell emberRune = new Spell("rune_ember", (ctx) -> true)
                .addEffect("damage_fire_instant")
                .addEffect("burn", 120);

        Spell venomRune = new Spell("rune_venom", (ctx) -> true)
                .addEffect("poison", 160)
                .addEffect("decay", 160);

        Spell vitalRune = new Spell("rune_vital", (ctx) -> true)
                .selfTarget()
                .addEffect("instant_health")
                .addEffect("regeneration", 200);

        Spell frostRune = new Spell("rune_frost", (ctx) -> true)
                .addEffect("instant_damage")
                .addEffect("slowness", 160)
                .addEffect("frozen", 100);

        Spell stormRune = new Spell("rune_storm", (ctx) -> true)
                .addEffect("instant_damage")
                .addEffect("weakness", 240)
                .addEffect("blindness", 80);

        Spell wardRune = new Spell("rune_ward", (ctx) -> true)
                .selfTarget()
                .addEffect("resistance", 240)
                .addEffect("fire_resistance", 200);

        // Native core-rune payloads for the fantasy expansion. Costs and cooldowns live on the
        // Ability items and are paid by Hytale's native ability chain.
        Spell tempestRune = new Spell("rune_tornado", (ctx) -> true)
                .addEffect("tornado", 100);

        Spell glacierRune = new Spell("rune_blizzard", (ctx) -> true)
                .addEffect("blizzard", 120);

        Spell brambleRune = new Spell("rune_thorns", (ctx) -> true)
                .selfTarget()
                .addEffect("thorns", 200);

        Spell vineRune = new Spell("rune_vine_prison", (ctx) -> true)
                .addEffect("vine_prison", 80);

        Spell cinderRune = new Spell("rune_fire_trap", (ctx) -> true)
                .addEffect("fire_trap", 160);

        Spell infernoRune = new Spell("rune_flamethrower", (ctx) -> true)
                .selfTarget()
                .addEffect("flamethrower", 60);

        Spell beastRune = new Spell("rune_summon", (ctx) -> true)
                .selfTarget()
                .addEffect("summon");

        Spell riftRune = new Spell("rune_void_portal", (ctx) -> true)
                .selfTarget()
                .addEffect("void_portal");

        // Native core-rune payloads covering the 13 grimoire spells added before the fantasy wave.
        Spell rootsRune = new Spell("rune_entangling_roots", (ctx) -> true)
                .addEffect("rooted", 100);

        Spell sporesRune = new Spell("rune_toxic_spores", (ctx) -> true)
                .addEffect("spore_blight", 160);

        Spell shockRune = new Spell("rune_lightning_shock", (ctx) -> true)
                .addEffect("lightning_shock", 60);

        Spell lanceRune = new Spell("rune_ice_lance", (ctx) -> true)
                .projectile("RuneCore_Ice_Lance")
                .addEffect("launch_ice_lance");

        Spell zephyrRune = new Spell("rune_wind_blade", (ctx) -> true)
                .projectile("RuneCore_Wind_Blade")
                .addEffect("launch_wind_blade");

        Spell corruptionRune = new Spell("rune_corruption_orb", (ctx) -> true)
                .projectile("RuneCore_Corruption_Orb")
                .addEffect("launch_corruption_orb");

        Spell auraRune = new Spell("rune_healing_aura", (ctx) -> true)
                .selfTarget()
                .addEffect("instant_health")
                .addEffect("healing_aura", 200);

        Spell hexRune = new Spell("rune_vulnerable_mark", (ctx) -> true)
                .addEffect("vulnerable_mark", 120);

        Spell sanctuaryRune = new Spell("rune_healing_totem", (ctx) -> true)
                .projectile("Projectile_Config_Healing_Totem_Deploy")
                .addEffect("launch_healing_totem");

        Spell mireRune = new Spell("rune_slowness_totem", (ctx) -> true)
                .projectile("Projectile_Config_Slowness_Totem_Deploy")
                .addEffect("launch_slowness_totem");

        Spell arcRune = new Spell("rune_chain_lightning", (ctx) -> true)
                .addEffect("lightning_shock", 60)
                .addEffect("chain_lightning_jump");

        Spell novaRune = new Spell("rune_frost_nova", (ctx) -> true)
                .selfTarget()
                .addEffect("frost_nova", 20);

        Spell cleanseRune = new Spell("rune_purify", (ctx) -> true)
                .selfTarget()
                .addEffect("purify", 20)
                .addEffect("regeneration", 100);

        core.registerSpell(fireball);
        core.registerSpell(toxicBolt);
        core.registerSpell(frostBolt);
        core.registerSpell(mend);
        core.registerSpell(entanglingRoots);
        core.registerSpell(toxicSpores);
        core.registerSpell(lightningShock);
        core.registerSpell(iceLance);
        core.registerSpell(windBlade);
        core.registerSpell(corruptionOrb);
        core.registerSpell(healingAura);
        core.registerSpell(vulnerableMark);
        core.registerSpell(healingTotem);
        core.registerSpell(slownessTotem);
        core.registerSpell(chainLightning);
        core.registerSpell(frostNova);
        core.registerSpell(purify);
        core.registerSpell(tornado);
        core.registerSpell(blizzard);
        core.registerSpell(thorns);
        core.registerSpell(vinePrison);
        core.registerSpell(fireTrap);
        core.registerSpell(flamethrower);
        core.registerSpell(summon);
        core.registerSpell(voidPortal);
        core.registerSpell(emberRune);
        core.registerSpell(venomRune);
        core.registerSpell(vitalRune);
        core.registerSpell(frostRune);
        core.registerSpell(stormRune);
        core.registerSpell(wardRune);
        core.registerSpell(tempestRune);
        core.registerSpell(glacierRune);
        core.registerSpell(brambleRune);
        core.registerSpell(vineRune);
        core.registerSpell(cinderRune);
        core.registerSpell(infernoRune);
        core.registerSpell(beastRune);
        core.registerSpell(riftRune);
        core.registerSpell(rootsRune);
        core.registerSpell(sporesRune);
        core.registerSpell(shockRune);
        core.registerSpell(lanceRune);
        core.registerSpell(zephyrRune);
        core.registerSpell(corruptionRune);
        core.registerSpell(auraRune);
        core.registerSpell(hexRune);
        core.registerSpell(sanctuaryRune);
        core.registerSpell(mireRune);
        core.registerSpell(arcRune);
        core.registerSpell(novaRune);
        core.registerSpell(cleanseRune);

        core.registerGrimoire("runecore_grimoire", List.of(
                "fireball", "toxic_bolt", "frost_bolt", "mend",
                "entangling_roots", "toxic_spores", "lightning_shock", "ice_lance",
                "wind_blade", "corruption_orb", "healing_aura", "vulnerable_mark",
                "healing_totem", "slowness_totem",
                "chain_lightning", "frost_nova", "purify",
                "tornado", "blizzard", "thorns", "vine_prison", "fire_trap",
                "flamethrower", "summon", "void_portal"));
    }
}
