package com.cookie.runecore.commands;

import com.cookie.runecore.api.PlayerDataComponent;
import com.cookie.runecore.api.Spell;
import com.cookie.runecore.systems.GrimoireDemoService;
import com.cookie.runecore.pages.GrimoireSelectionPage;
import com.cookie.runecore.system.RuneCore;
import com.cookie.runemagic.GrimoireFeedback;
import com.cookie.runemagic.GrimoireSelection;
import com.cookie.runemagic.GrimoireSpellState;
import com.cookie.runemagic.GrimoireUnlocks;
import com.cookie.runemagic.SpellArgumentTypes;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.FlagArg;
import com.hypixel.hytale.server.core.command.system.arguments.system.OptionalArg;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Direct grimoire spell selection with searchable arguments, list/search output and cast feedback.
 * <p>
 * Existing {@code /switchspell} keeps cycling for compatibility; this command lets players see
 * the whole list and select any spell by id, unique fragment, or 1-based index.
 */
public class GrimoireCommand extends AbstractPlayerCommand {

    private final RequiredArg<String> actionArg;
    private final OptionalArg<String> queryArg;
    private final FlagArg textFlag;

    /** Resolved command action plus query and whether the textual list option was requested. */
    record Route(String action, String query, boolean textOnly) {
        boolean opensSelector() {
            return ("list".equals(action) && !textOnly)
                    || ("select".equals(action) && (query == null || query.isBlank()));
        }
    }

    private record TailOptions(String query, String namedQuery, boolean text) {}

    public GrimoireCommand() {
        super("grimoire", "runecore.grimoire.command.description");
        this.actionArg = this.withRequiredArg("action", "runecore.grimoire.arg.action.description", new SpellArgumentTypes.GrimoireAction());
        this.queryArg = this.withOptionalArg("query", "runecore.grimoire.arg.query.description", new SpellArgumentTypes.SpellId());
        this.textFlag = this.withFlagArg("text", "runecore.grimoire.arg.text.description").addAliases("chat");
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

        Route route = resolveRoute(ctx);
        String action = route.action();
        String query = route.query();

        if ("demo".equals(action)) {
            handleDemo(ctx, store, ref, playerRef, world, itemId, query);
            return;
        }

        PlayerDataComponent data = store.getComponent(ref, PlayerDataComponent.TYPE);
        if (data == null) {
            data = store.ensureAndGetComponent(ref, PlayerDataComponent.TYPE);
        }

        if ("absorb".equals(action)) {
            handleAbsorb(playerRef, store, ref, data);
            return;
        }

        List<String> heldSpells = RuneCore.get().getGrimoireSpells(itemId);
        List<String> spells = !heldSpells.isEmpty() ? heldSpells : GrimoireUnlocks.unlockedSpells(data);
        if (spells.isEmpty()) {
            playerRef.sendMessage(Message.translation(heldSpells.isEmpty()
                    ? "runecore.grimoire.no_unlocked"
                    : "runecore.grimoire.no_grimoire"));
            return;
        }
        String bookItemId = heldSpells.isEmpty() ? null : itemId;
        if (bookItemId != null) data.setActiveGrimoireId(bookItemId);

        int activeIndex = spells.indexOf(data.getSelectedSpellId());
        if (activeIndex < 0) activeIndex = GrimoireSpellState.selectedIndex(data, spells.size());
        if (activeIndex >= spells.size()) activeIndex = -1;
        boolean hasSelection = activeIndex >= 0;

        switch (action) {
            case "list" -> {
                if (route.textOnly()) {
                    showList(playerRef, spells, activeIndex, query);
                } else {
                    openSelector(playerRef, ref, store, bookItemId, spells);
                }
            }
            case "search" -> {
                if (query == null || query.isBlank()) {
                    sendUsage(playerRef);
                    return;
                }
                showList(playerRef, spells, activeIndex, query);
            }
            case "select" -> {
                if (query == null || query.isBlank()) {
                    openSelector(playerRef, ref, store, bookItemId, spells);
                    return;
                }
                select(playerRef, data, spells, query);
            }
            case "current" -> {
                if (!hasSelection) {
                    playerRef.sendMessage(Message.translation(GrimoireSpellState.NO_SELECTION_KEY));
                    return;
                }
                sendActive(playerRef, spells, activeIndex);
            }
            case "next" -> {
                int next = GrimoireSpellState.selectNext(data, spells.size());
                if (next < 0) {
                    playerRef.sendMessage(Message.translation(GrimoireSpellState.NO_SELECTION_KEY));
                    return;
                }
                data.setSelectedSpellId(spells.get(next));
                sendSelected(playerRef, spells, next);
            }
            case "prev", "previous" -> {
                int prev = GrimoireSpellState.selectPrevious(data, spells.size());
                if (prev < 0) {
                    playerRef.sendMessage(Message.translation(GrimoireSpellState.NO_SELECTION_KEY));
                    return;
                }
                data.setSelectedSpellId(spells.get(prev));
                sendSelected(playerRef, spells, prev);
            }
            default -> {
                // Direct selection shorthand: /grimoire fireball or /grimoire 7
                select(playerRef, data, spells, action);
            }
        }
    }

    private void handleDemo(CommandContext ctx, Store<EntityStore> store, Ref<EntityStore> ref,
                            PlayerRef playerRef, World world, String itemId, String query) {
        if (!GrimoireDemoAccess.isAdmin(ctx.sender())) {
            playerRef.sendMessage(Message.translation("runecore.grimoire.demo.no_permission"));
            return;
        }
        String argument = demoArgument(query);
        GrimoireDemoService demos = GrimoireDemoService.getInstance();
        if ("stop".equals(argument)) {
            if (demos.stop(playerRef.getUuid())) {
                demos.announceStop(playerRef);
            } else {
                playerRef.sendMessage(Message.translation("runecore.grimoire.demo.no_active"));
            }
            return;
        }
        if (!argument.isEmpty()) {
            playerRef.sendMessage(Message.translation("runecore.grimoire.demo.usage"));
            return;
        }
        List<String> spells = RuneCore.get().getGrimoireSpells(itemId);
        if (spells.isEmpty()) {
            playerRef.sendMessage(Message.translation("runecore.grimoire.demo.no_grimoire"));
            return;
        }
        UUID uuid = playerRef.getUuid();
        GrimoireDemoService.StartResult result = demos.start(uuid, ref, world, spells);
        switch (result) {
            case STARTED -> demos.announceStart(playerRef, uuid);
            case ALREADY_ACTIVE -> playerRef.sendMessage(
                    Message.translation("runecore.grimoire.demo.already_active"));
            case NO_SPELLS -> playerRef.sendMessage(
                    Message.translation("runecore.grimoire.demo.no_grimoire"));
        }
    }

    private static String demoArgument(String query) {
        String value = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        while (value.endsWith(":")) {
            value = value.substring(0, value.length() - 1).trim();
        }
        return value;
    }

    private void handleAbsorb(PlayerRef playerRef, Store<EntityStore> store, Ref<EntityStore> ref,
                              PlayerDataComponent data) {
        GrimoireUnlocks.AbsorbResult result = GrimoireUnlocks.absorbHeld(store, ref, data);
        switch (result.status()) {
            case ABSORBED -> {
                playerRef.sendMessage(Message.translation("runecore.grimoire.absorbed")
                        .param("grimoire", result.itemId() == null ? "" : result.itemId()));
                if (result.spellId() != null) {
                    List<String> unlocked = GrimoireUnlocks.unlockedSpells(data);
                    int index = unlocked.indexOf(result.spellId());
                    if (index >= 0) GrimoireFeedback.sendSelected(playerRef, unlocked, index);
                }
            }
            case ALREADY_UNLOCKED -> playerRef.sendMessage(Message.translation("runecore.grimoire.already_unlocked")
                    .param("grimoire", result.itemId() == null ? "" : result.itemId()));
            case NO_GRIMOIRE -> playerRef.sendMessage(Message.translation("runecore.grimoire.no_grimoire"));
            case EMPTY -> sendUsage(playerRef);
        }
    }

    private void openSelector(PlayerRef playerRef, Ref<EntityStore> ref, Store<EntityStore> store,
                              String itemId, List<String> spells) {
        Player player = store.getComponent(ref, Player.getComponentType());
        if (player == null || player.getPageManager() == null) {
            playerRef.sendMessage(Message.translation("runecore.grimoire.ui_unavailable"));
            return;
        }
        player.getPageManager().openCustomPage(ref, store,
                new GrimoireSelectionPage(playerRef, itemId, spells));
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
        TailOptions tail = parseTailOptions(ctx.getInputString(), rawAction);

        String query = null;
        if (ctx.provided(queryArg)) {
            String provided = ctx.get(queryArg);
            if (provided != null && !provided.isBlank()) query = stripQuotes(provided.trim());
        }
        if (query == null && tail.namedQuery() != null && !tail.namedQuery().isBlank()) {
            query = tail.namedQuery();
        }
        if (query == null && tail.query() != null && !tail.query().isBlank()) {
            query = tail.query();
        }

        boolean textOnly = tail.text();
        if (ctx.provided(textFlag)) {
            Boolean flagValue = ctx.get(textFlag);
            if (Boolean.TRUE.equals(flagValue)) textOnly = true;
        }

        boolean listTextOnly = "list".equals(action) && textOnly;
        if (isKnownAction(action)) {
            String resolvedAction = "previous".equals(action) ? "prev" : action;
            String resolvedQuery = "list".equals(action) && !listTextOnly ? null : query;
            return new Route(resolvedAction, resolvedQuery, listTextOnly);
        }
        String shorthand = cleanActionToken(rawAction);
        if (tail.query() != null && !tail.query().isBlank()) {
            shorthand = shorthand.isBlank() ? tail.query() : shorthand + " " + tail.query();
        }
        return new Route("select", shorthand.isBlank() ? query : shorthand, false);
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
     * Parses trailing positional text and named options ({@code --text}/{@code --chat},
     * {@code --query=...}, {@code --query ...}) from Hytale's joined command input string.
     */
    private static TailOptions parseTailOptions(String inputString, String rawAction) {
        if (inputString == null || inputString.isBlank()) return new TailOptions(null, null, false);
        String[] parts = inputString.trim().split("\\s+");
        String actionToken = rawAction == null ? "" : rawAction.trim();
        int actionIndex = -1;
        for (int i = 0; i < parts.length; i++) {
            if (parts[i].equalsIgnoreCase(actionToken)) {
                actionIndex = i;
                break;
            }
        }
        if (actionIndex < 0) return new TailOptions(null, null, false);

        List<String> positional = new ArrayList<>();
        String namedQuery = null;
        boolean text = false;
        for (int i = actionIndex + 1; i < parts.length; i++) {
            String token = stripQuotes(parts[i]);
            if (token.equalsIgnoreCase("--text") || token.equalsIgnoreCase("--chat")) {
                text = true;
                continue;
            }
            if (token.regionMatches(true, 0, "--query=", 0, "--query=".length())) {
                namedQuery = stripQuotes(token.substring("--query=".length()));
                continue;
            }
            if (token.equalsIgnoreCase("--query")) {
                if (i + 1 < parts.length) {
                    namedQuery = stripQuotes(parts[++i]);
                }
                continue;
            }
            if (token.startsWith("--")) continue;
            positional.add(token);
        }
        String query = positional.isEmpty() ? null : stripQuotes(String.join(" ", positional).trim());
        return new TailOptions(query, namedQuery, text);
    }

    private static boolean isKnownAction(String action) {
        return switch (action) {
            case "list", "search", "select", "current", "next", "prev", "previous", "demo", "absorb" -> true;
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
            sendActive(playerRef, spells, activeIndex);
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
                GrimoireSpellState.selectSpell(data, spells, result.index());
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

    private void sendActive(PlayerRef playerRef, List<String> spells, int index) {
        GrimoireFeedback.sendActive(playerRef, spells, index);
    }

    private void sendSelected(PlayerRef playerRef, List<String> spells, int index) {
        GrimoireFeedback.sendSelected(playerRef, spells, index);
    }

    private Message formatSpellLine(int index, int total, String spellId, boolean active) {
        Spell spell = RuneCore.get().getSpell(spellId);
        String marker = active ? "-> " : "   ";
        return Message.translation("runecore.grimoire.list_entry")
                .param("marker", marker)
                .param("index", index + 1)
                .param("total", total)
                .param("spell", spellId)
                .param("mana", GrimoireFeedback.manaCost(spell))
                .param("cooldown", GrimoireFeedback.cooldownText(spell));
    }
}
