package com.cookie.runemagic;

import com.cookie.runecore.api.RuneElement;

public class FireballSpell extends CombatSpell {
    public FireballSpell() {
        super("fireball", (ctx) -> true);
        this.setDamage(15.0f);
        this.setRange(20.0f);
        this.setProjectileId("RuneCore_Fireball");
        this.projectile("RuneCore_Fireball");
        this.setAreaEffect(true, 3.0f);
        this.addCost("mana", 20);
        this.addEssenceRequirement(RuneElement.FIRE, 1);
        this.cooldown(40);
        this.addEffect("launch_fireball");
    }
}
