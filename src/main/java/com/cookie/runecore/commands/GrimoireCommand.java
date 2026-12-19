package com.cookie.runecore.commands;

import com.cookie.runecore.api.PlayerDataComponent;
import com.cookie.runecore.api.Spell;
import com.cookie.runecore.system.RuneCore;
import com.cookie.runemagic.GrimoireSelection;
import com.cookie.runemagic.GrimoireSpellState;
import com.cookie.runemagic.SpellArgumentTypes;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.OptionalArg;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;
import java.util.List;
import java.util.Locale;

/**
 * Direct grimoire spell selection with searchable arguments, list/search output and cast feedback.
 * <p>
 * Existing {@code /switchspell} keeps cycling for compatibility; this command lets players see
 * the whole list and select any spell by id, unique fragment, or 1-based index.
 */
public class GrimoireCommand extends AbstractPlayerCommand {

    private final RequiredArg<String> actionArg;
    private final OptionalArg<String> queryArg;

    /** Resolved command action plus its optional query, decoupled from Hytale's argument parsing. */
    record Route(String action, String query) {}

    public GrimoireCommand() {
        super("grimoire", "List, search or directly select the active grimoire spell");
        this.actionArg = this.withRequiredArg("action", "list|search|select|current|next|prev", new SpellArgumentTypes.GrimoireAction());
        this.queryArg = this.withOptionalArg("query", "Spell id, index or search text", new SpellArgumentTypes.SpellId());
        this.addAliases("spellbook");
    }

    @Override
    protected void execute(@Nonnull CommandContext ctx,
                            @Nonnull Store<EntityStore> store,
                            @Nonnull Ref<EntityStore> ref,
                            @Nonnull PlayerRef playerRef,
                            @Nonnull World world) {
        ItemStack held = InventoryComponent.getItemInHand(store, ref);
        String itemId = held != null && !held.isEmpty() ? held.getItemId() : null;
        List<String> spells = RuneCore.get().getGrimoireSpells(itemId);
        if (spells.isEmpty()) {
            playerRef.sendMessage(Message.translation("runecore.grimoire.no_grimoire"));
            return;
        }

        PlayerDataComponent data = store.getComponent(ref, PlayerDataComponent.TYPE);
        if (data == null) {
            data = store.ensureAndGetComponent(ref, PlayerDataComponent.TYPE);
        }
        if (itemId != null) data.setActiveGrimoireId(itemId);

        Route route = resolveRoute(ctx);
        String action = route.action();
        String query = route.query();

        boolean hasSelection = GrimoireSpellState.hasSelection(data);
        int activeIndex = GrimoireSpellState.selectedIndex(data, spells.size());

        switch (action) {
            case "list" -> showList(playerRef, spells, activeIndex, query);
            case "search" -> {
                if (query == null || query.isBlank()) {
                    sendUsage(playerRef);
                    return;
                }
                showList(playerRef, spells, activeIndex, query);
            }
            case "select" -> {
                if (query == null || query.isBlank()) {
                    sendUsage(playerRef);
                    return;
                }
                select(playerRef, data, spells, query);
            }
            case "current" -> {
                if (!hasSelection) {
                    playerRef.sendMessage(Message.translation(GrimoireSpellState.NO_SELECTION_KEY));
                    return;
                }
                sendActive(playerRef, spells, activeIndex, data);
            }
            case "next" -> {
                int next = GrimoireSpellState.selectNext(data, spells.size());
                if (next < 0) {
                    playerRef.sendMessage(Message.translation(GrimoireSpellState.NO_SELECTION_KEY));
                    return;
                }
                sendSelected(playerRef, spells, next);
            }
            case "prev", "previous" -> {
                int prev = GrimoireSpellState.selectPrevious(data, spells.size());
                if (prev < 0) {
                    playerRef.sendMessage(Message.translation(GrimoireSpellState.NO_SELECTION_KEY));
                    return;
                }
                sendSelected(playerRef, spells, prev);
            }
            default -> {
                // Direct selection shorthand: /grimoire fireball or /grimoire 7
                select(playerRef, data, spells, action);
            }
        }
    }

    /**
     * Routes the command from the real Hytale argument text. Hytale populates optional arguments
     * only through named syntax, not positionally, so the trailing positional tokens are read
     * from {@link CommandContext#getInputString()}. Trailing ':' is tolerated because the client
     * can deliver commands such as {@code grimoire list:}.
     */
    Route resolveRoute(CommandContext ctx) {
        String rawAction = value(actionArg, ctx);
        String action = normalizeAction(rawAction);
        String tail = positionalTail(ctx.getInputString(), rawAction);
        String query = null;
        if (ctx.provided(queryArg)) {
            String provided = ctx.get(queryArg);
            if (provided != null && !provided.isBlank()) query = stripQuotes(provided.trim());
        }
        if (query == null && tail != null && !tail.isBlank()) {
            query = stripQuotes(tail.trim());
        }
        if (isKnownAction(action)) {
            return new Route("previous".equals(action) ? "prev" : action, query);
        }
        String shorthand = cleanActionToken(rawAction);
        if (tail != null && !tail.isBlank()) {
            shorthand = shorthand.isBlank() ? tail.trim() : shorthand + " " + tail.trim();
        }
        return new Route("select", shorthand.isBlank() ? query : shorthand);
    }

    private static String value(RequiredArg<String> arg, CommandContext ctx) {
        String value = ctx.get(arg);
        return value == null ? "" : value;
    }

    private static String cleanActionToken(String raw) {
        if (raw == null) return "";
        String token = raw.trim();
        while (token.endsWith(":")) {
            token = token.substring(0, token.length() - 1).trim();
        }
        return token;
    }

    private static String normalizeAction(String raw) {
        return cleanActionToken(raw).toLowerCase(Locale.ROOT);
    }

    private static String stripQuotes(String value) {
        String trimmed = value == null ? "" : value.trim();
        if (trimmed.length() >= 2) {
            char first = trimmed.charAt(0);
            char last = trimmed.charAt(trimmed.length() - 1);
            if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
                return trimmed.substring(1, trimmed.length() - 1).trim();
            }
        }
        return trimmed;
    }

    /**
     * Returns the raw text after the positional action token. Hytale's command input string starts
     * with the invoked command token (for example {@code grimoire list frost}); the fallback also
     * accepts an input string that already starts at the action token.
     */
    private static String positionalTail(String inputString, String rawAction) {
        if (inputString == null || inputString.isBlank()) return null;
        String trimmed = inputString.trim();
        String[] parts = trimmed.split("\\s+", 3);
        String actionToken = rawAction == null ? "" : rawAction.trim();
        if (parts.length >= 2 && parts[1].equalsIgnoreCase(actionToken)) {
            return parts.length >= 3 ? parts[2].trim() : null;
        }
        if (parts.length >= 1 && parts[0].equalsIgnoreCase(actionToken)) {
            return trimmed.length() > parts[0].length() ? trimmed.substring(parts[0].length()).trim() : null;
        }
        return null;
    }

    private static boolean isKnownAction(String action) {
        return switch (action) {
            case "list", "search", "select", "current", "next", "prev", "previous" -> true;
            default -> false;
        };
    }

    private void sendUsage(PlayerRef playerRef) {
        playerRef.sendMessage(Message.translation("runecore.grimoire.usage"));
        playerRef.sendMessage(Message.translation("runecore.grimoire.usage_examples"));
    }

    private void showList(PlayerRef playerRef, List<String> spells, int activeIndex, String query) {
        List<String> matches = GrimoireSelection.filter(spells, query);
        if (matches.isEmpty()) {
            playerRef.sendMessage(Message.translation("runecore.grimoire.no_matches")
                    .param("query", query == null ? "" : query));
            return;
        }
        if (query == null || query.isBlank()) {
            playerRef.sendMessage(Message.translation("runecore.grimoire.list_header")
                    .param("count", spells.size()));
        } else {
            playerRef.sendMessage(Message.translation("runecore.grimoire.search_header")
                    .param("count", matches.size()).param("query", query.trim()));
        }
        if (activeIndex >= 0) {
            sendActive(playerRef, spells, activeIndex, null);
        }
        for (String spellId : matches) {
            int index = spells.indexOf(spellId);
            playerRef.sendMessage(formatSpellLine(index, spells.size(), spellId, index == activeIndex));
        }
    }

    private void select(PlayerRef playerRef, PlayerDataComponent data, List<String> spells, String input) {
        GrimoireSelection.Result result = GrimoireSelection.resolve(spells, input);
        switch (result.status()) {
            case OK -> {
                data.setActiveSpellIndex(result.index());
                sendSelected(playerRef, spells, result.index());
            }
            case EMPTY_QUERY -> sendUsage(playerRef);
            case OUT_OF_RANGE -> playerRef.sendMessage(Message.translation("runecore.grimoire.out_of_range")
                    .param("query", input == null ? "" : input.trim())
                    .param("total", spells.size()));
            case AMBIGUOUS -> playerRef.sendMessage(Message.translation("runecore.grimoire.ambiguous")
                    .param("query", input == null ? "" : input.trim())
                    .param("matches", String.join(", ", result.matches())));
            case NOT_FOUND -> playerRef.sendMessage(Message.translation("runecore.grimoire.not_found")
                    .param("query", input == null ? "" : input.trim()));
            default -> sendUsage(playerRef);
        }
    }

    private void sendActive(PlayerRef playerRef, List<String> spells, int index, PlayerDataComponent ignored) {
        String spellId = spells.get(Math.floorMod(index, spells.size()));
        playerRef.sendMessage(Message.translation("runecore.grimoire.active")
                .param("spell", spellId)
                .param("index", index + 1)
                .param("total", spells.size()));
    }

    private void sendSelected(PlayerRef playerRef, List<String> spells, int index) {
        String spellId = spells.get(index);
        playerRef.sendMessage(Message.translation("runecore.grimoire.selected")
                .param("spell", spellId)
                .param("index", index + 1)
                .param("total", spells.size()));
        Spell spell = RuneCore.get().getSpell(spellId);
        if (spell != null) {
            int mana = spell.getResourceCost().getOrDefault("mana", 0);
            playerRef.sendMessage(Message.translation("runecore.grimoire.spell_info")
                    .param("mana", mana)
                    .param("cooldown", String.format(Locale.ROOT, "%.2fs", spell.getCooldownTicks() / 20.0)));
        }
    }

    private Message formatSpellLine(int index, int total, String spellId, boolean active) {
        StringBuilder line = new StringBuilder();
        line.append(active ? " -> " : "    ");
        line.append('[').append(index + 1).append('/').append(total).append("] ").append(spellId);
        Spell spell = RuneCore.get().getSpell(spellId);
        if (spell != null) {
            int mana = spell.getResourceCost().getOrDefault("mana", 0);
            if (mana > 0) line.append("  mana ").append(mana);
            if (spell.getCooldownTicks() > 0) {
                line.append("  cd ").append(String.format(Locale.ROOT, "%.2fs", spell.getCooldownTicks() / 20.0));
            }
        }
        return Message.raw(line.toString());
    }
}
