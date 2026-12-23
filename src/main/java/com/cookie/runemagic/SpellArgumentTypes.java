package com.cookie.runemagic;

import com.cookie.runecore.system.RuneCore;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandSender;
import com.hypixel.hytale.server.core.command.system.ParseResult;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgumentType;
import com.hypixel.hytale.server.core.command.system.suggestion.SuggestionResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Command argument types with client autocomplete for spell ids and grimoire actions.
 */
public final class SpellArgumentTypes {

    private SpellArgumentTypes() {}

    /** Suggests registered spell ids (prefix matches first). Accepts raw text so indexes work too. */
    public static final class SpellId extends ArgumentType<String> {
        public SpellId() {
            super(Message.translation("runecore.grimoire.arg.spell.name"),
                    Message.translation("runecore.grimoire.arg.spell.usage"), 1,
                    "fireball", "chain_lightning", "7");
        }

        @Override
        public String parse(String[] input, ParseResult result) {
            return input != null && input.length > 0 && input[0] != null ? input[0] : "";
        }

        @Override
        public void suggest(CommandSender sender, String input, int parameterIndex, SuggestionResult result) {
            List<String> all = new ArrayList<>();
            String query = input == null ? "" : input.trim().toLowerCase(java.util.Locale.ROOT);
            for (String id : RuneCore.get().getGrimoireSpells("runecore_grimoire")) {
                if (query.isEmpty() || id.toLowerCase(java.util.Locale.ROOT).startsWith(query)
                        || id.toLowerCase(java.util.Locale.ROOT).contains(query)) {
                    result.suggest(id);
                }
            }
            for (var spell : RuneCore.get().getSpells()) {
                if (spell == null || spell.getId() == null || all.contains(spell.getId())) continue;
                all.add(spell.getId());
                String id = spell.getId();
                if (query.isEmpty() || id.toLowerCase(java.util.Locale.ROOT).startsWith(query)
                        || id.toLowerCase(java.util.Locale.ROOT).contains(query)) {
                    result.suggest(id);
                }
            }
        }
    }

    /** Action picker for {@code /grimoire <action> [query]}. */
    public static final class GrimoireAction extends ArgumentType<String> {
        private static final String[] ACTIONS = {"list", "search", "select", "current", "next", "prev", "absorb", "demo"};

        public GrimoireAction() {
            super(Message.translation("runecore.grimoire.arg.action.name"),
                    Message.translation("runecore.grimoire.arg.action.usage"), 1,
                    ACTIONS);
        }

        @Override
        public String parse(String[] input, ParseResult result) {
            return input != null && input.length > 0 && input[0] != null ? input[0] : "";
        }

        @Override
        public void suggest(CommandSender sender, String input, int parameterIndex, SuggestionResult result) {
            String query = input == null ? "" : input.trim().toLowerCase(java.util.Locale.ROOT);
            for (String action : ACTIONS) {
                if (query.isEmpty() || action.startsWith(query)) result.suggest(action);
            }
        }
    }
}
