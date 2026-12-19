package com.cookie.runemagic;

import com.cookie.runecore.api.Spell;
import com.cookie.runecore.system.RuneCore;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.universe.PlayerRef;

import java.util.List;
import java.util.Locale;

/** Shared localized feedback for command and visual-selector spell changes. */
public final class GrimoireFeedback {

    private GrimoireFeedback() {}

    public static void sendSelected(PlayerRef player, List<String> spells, int index) {
        if (player == null || spells == null || index < 0 || index >= spells.size()) return;
        String spellId = spells.get(index);
        player.sendMessage(Message.translation("runecore.grimoire.selected")
                .param("spell", spellId)
                .param("index", index + 1)
                .param("total", spells.size()));
        Spell spell = RuneCore.get().getSpell(spellId);
        if (spell != null) {
            player.sendMessage(Message.translation("runecore.grimoire.spell_info")
                    .param("mana", manaCost(spell))
                    .param("cooldown", cooldownText(spell)));
        }
    }

    public static void sendActive(PlayerRef player, List<String> spells, int index) {
        if (player == null || spells == null || index < 0 || index >= spells.size()) return;
        player.sendMessage(Message.translation("runecore.grimoire.active")
                .param("spell", spells.get(index))
                .param("index", index + 1)
                .param("total", spells.size()));
    }

    public static int manaCost(Spell spell) {
        if (spell == null) return 0;
        return spell.getResourceCost().getOrDefault("mana", 0);
    }

    public static String cooldownText(Spell spell) {
        if (spell == null) return String.format(Locale.ROOT, "%.2fs", 0.0);
        return String.format(Locale.ROOT, "%.2fs", spell.getCooldownTicks() / 20.0);
    }
}
