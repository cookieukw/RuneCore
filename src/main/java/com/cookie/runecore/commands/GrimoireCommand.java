package com.cookie.runecore.commands;

import com.cookie.runecore.api.PlayerDataComponent;
import com.cookie.runecore.api.Spell;
import com.cookie.runecore.system.RuneCore;
import com.cookie.runemagic.GrimoireSelection;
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

        String action = value(actionArg, ctx).trim().toLowerCase(Locale.ROOT);
        String query = ctx.provided(queryArg)
                ? ctx.get(queryArg)
                : (isKnownAction(action) ? null : ctx.get(actionArg));

        int activeIndex = Math.floorMod(data.getActiveSpellIndex(), spells.size());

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
            case "current" -> sendActive(playerRef, spells, activeIndex, data);
            case "next" -> {
                int next = (activeIndex + 1) % spells.size();
                data.setActiveSpellIndex(next);
                sendSelected(playerRef, spells, next);
            }
            case "prev", "previous" -> {
                int prev = (activeIndex - 1 + spells.size()) % spells.size();
                data.setActiveSpellIndex(prev);
                sendSelected(playerRef, spells, prev);
            }
            default -> {
                // Direct selection shorthand: /grimoire fireball or /grimoire 7
                select(playerRef, data, spells, action);
            }
        }
    }

    private static boolean isKnownAction(String action) {
        return switch (action) {
            case "list", "search", "select", "current", "next", "prev", "previous" -> true;
            default -> false;
        };
    }

    private static String value(RequiredArg<String> arg, CommandContext ctx) {
        String value = ctx.get(arg);
        return value == null ? "" : value;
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
        sendActive(playerRef, spells, activeIndex, null);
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
