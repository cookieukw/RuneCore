package com.cookie.runecore.commands;

import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.ParseResult;
import com.hypixel.hytale.server.core.command.system.ParserContext;
import com.hypixel.hytale.server.core.command.system.Tokenizer;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Covers the real Hytale parser-to-dispatch path for {@code /grimoire}, including positional
 * query text, the {@code --text} list option, named {@code --query=...} and the trailing ':'
 * delivered by the client in the reported regression.
 */
class GrimoireCommandRouteTest {

    static {
        // Hytale command classes initialize HytaleLogger, which requires Hytale's LogManager.
        System.setProperty("java.util.logging.manager", "com.hypixel.hytale.logger.backend.HytaleLogManager");
    }

    private final GrimoireCommand command = new GrimoireCommand();

    private GrimoireCommand.Route route(String input) throws Exception {
        if (!command.hasBeenRegistered()) {
            command.completeRegistration();
        }
        ParseResult parseResult = new ParseResult();
        List<String> tokens = Tokenizer.parseArguments(input, parseResult);
        assertFalse(parseResult.failed(), "tokenizer failed for " + input);
        ParserContext parserContext = ParserContext.of(tokens, input, parseResult);
        parserContext.convertToSubCommand();
        CommandContext context = new CommandContext(command, null, parserContext.getInputString());

        Method required = AbstractCommand.class.getDeclaredMethod(
                "processRequiredArguments", ParserContext.class, ParseResult.class, CommandContext.class);
        required.setAccessible(true);
        required.invoke(command, parserContext, parseResult, context);
        assertFalse(parseResult.failed(), "required arg parse failed for " + input);

        Method optional = AbstractCommand.class.getDeclaredMethod(
                "processOptionalArguments", ParserContext.class, ParseResult.class, CommandContext.class);
        optional.setAccessible(true);
        optional.invoke(command, parserContext, parseResult, context);
        assertFalse(parseResult.failed(), "optional/flag arg parse failed for " + input);

        return command.resolveRoute(context);
    }

    private void assertRoute(String input, String action, String query) throws Exception {
        GrimoireCommand.Route route = route(input);
        assertEquals(action, route.action(), input);
        assertEquals(query, route.query(), input);
    }

    @Test
    void listActionOpensVisualSelectorByDefault() throws Exception {
        GrimoireCommand.Route route = route("grimoire list");
        assertEquals("list", route.action());
        assertNull(route.query());
        assertTrue(route.opensSelector());

        // Report regression: Hytale delivered "grimoire list:" in game.
        GrimoireCommand.Route colonRoute = route("grimoire list:");
        assertEquals("list", colonRoute.action());
        assertTrue(colonRoute.opensSelector());
        assertTrue(route("spellbook list").opensSelector());
    }

    @Test
    void selectWithoutQueryOpensVisualSelector() throws Exception {
        GrimoireCommand.Route route = route("grimoire select");
        assertEquals("select", route.action());
        assertNull(route.query());
        assertTrue(route.opensSelector());

        GrimoireCommand.Route colonRoute = route("grimoire select:");
        assertEquals("select", colonRoute.action());
        assertTrue(colonRoute.opensSelector());
    }

    @Test
    void textOptionPreservesChatListAndFilter() throws Exception {
        GrimoireCommand.Route plain = route("grimoire list --text");
        assertEquals("list", plain.action());
        assertNull(plain.query());
        assertTrue(plain.textOnly());
        assertFalse(plain.opensSelector());

        for (String input : List.of(
                "grimoire list frost --text",
                "grimoire list frost --chat",
                "grimoire list --text --query=frost")) {
            GrimoireCommand.Route filtered = route(input);
            assertEquals("list", filtered.action(), input);
            assertEquals("frost", filtered.query(), input);
            assertTrue(filtered.textOnly(), input);
            assertFalse(filtered.opensSelector(), input);
        }
    }

    @Test
    void positionalQueryIsRoutedForSearchAndSelect() throws Exception {
        assertRoute("grimoire search frost", "search", "frost");
        assertRoute("grimoire search frost nova", "search", "frost nova");
        assertRoute("grimoire select chain_lightning", "select", "chain_lightning");
        assertRoute("grimoire select \"frost nova\"", "select", "frost nova");
        assertRoute("grimoire search", "search", null);
        assertFalse(route("grimoire select chain_lightning").opensSelector());
    }

    @Test
    void namedQueryOptionPreservesExistingForm() throws Exception {
        GrimoireCommand.Route fireball = route("grimoire select --query=fireball");
        assertEquals("select", fireball.action());
        assertEquals("fireball", fireball.query());
        assertFalse(fireball.opensSelector());

        GrimoireCommand.Route spaced = route("grimoire select --query fireball");
        assertEquals("fireball", spaced.query());
        assertFalse(spaced.opensSelector());
    }

    @Test
    void demoStartAndStopAreRoutedSeparately() throws Exception {
        assertRoute("grimoire demo", "demo", null);
        assertRoute("grimoire demo stop", "demo", "stop");
        assertRoute("grimoire demo stop:", "demo", "stop:");
        assertRoute("spellbook demo stop", "demo", "stop");
    }

    @Test
    void navigationActionsArePreserved() throws Exception {
        assertRoute("grimoire current", "current", null);
        assertRoute("grimoire next", "next", null);
        assertRoute("grimoire prev", "prev", null);
        assertRoute("grimoire previous", "prev", null);
        assertRoute("spellbook next", "next", null);
    }

    @Test
    void shorthandSelectionIsPreserved() throws Exception {
        assertRoute("grimoire 7", "select", "7");
        assertRoute("grimoire fireball", "select", "fireball");
        assertRoute("grimoire frost nova", "select", "frost nova");
        assertRoute("grimoire chain_lightning:", "select", "chain_lightning");
        assertNull(route("grimoire current").query());
    }
}
