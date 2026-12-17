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

        // "Toxic Bolt": Costs 15 mana, requires 1 poison essence, applies poison.
        Spell toxicBolt = new Spell("toxic_bolt", (ctx) -> true)
                .addCost("mana", 15)
                .addEssenceRequirement(RuneElement.POISON, 1)
                .cooldown(30)
                .addEffect("poison", 140);

        // "Frost Bolt": ice slow + brief freeze.
        Spell frostBolt = new Spell("frost_bolt", (ctx) -> true)
                .addCost("mana", 18)
                .addEssenceRequirement(RuneElement.ICE, 1)
                .cooldown(35)
                .addEffect("instant_damage")
                .addEffect("slowness", 120)
                .addEffect("frozen", 80);

        // "Mend": self heal + regeneration.
        Spell mend = new Spell("mend", (ctx) -> true)
                .selfTarget()
                .addCost("mana", 20)
                .addEssenceRequirement(RuneElement.LIFE, 1)
                .cooldown(60)
                .addEffect("instant_health")
                .addEffect("regeneration", 160);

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

        core.registerSpell(fireball);
        core.registerSpell(toxicBolt);
        core.registerSpell(frostBolt);
        core.registerSpell(mend);
        core.registerSpell(emberRune);
        core.registerSpell(venomRune);
        core.registerSpell(vitalRune);
        core.registerSpell(frostRune);
        core.registerSpell(stormRune);
        core.registerSpell(wardRune);

        core.registerGrimoire("runecore_grimoire", List.of("fireball", "toxic_bolt", "frost_bolt", "mend"));
    }
}
