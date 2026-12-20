package com.cookie.runecore.systems;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Source-level wiring contract for the admin grimoire demo. */
class GrimoireDemoContractTest {

    private static String source(String path) throws Exception {
        return Files.readString(Path.of("src/main/java/com/cookie/runecore", path));
    }

    @Test
    void demoIsWiredIntoWorldTickDisconnectInteractionAndListener() throws Exception {
        String bridge = source("systems/EffectTickSystemBridge.java");
        assertTrue(bridge.contains("GrimoireDemoService.getInstance().tick(world)"));

        String main = Files.readString(Path.of("src/main/java/com/cookie/runecore/Main.java"));
        assertTrue(main.contains("GrimoireDemoService.getInstance().handleDisconnect"));

        String interaction = source("systems/RuneCoreGrimoireCastInteraction.java");
        assertTrue(interaction.contains("demos.currentSpellId(playerId)"));
        assertTrue(interaction.contains("demos.beginCast(playerId, ctx)"));
        assertTrue(interaction.contains("ctx.metadata.put(\"commandBuffer\", context.getCommandBuffer())"));
        assertTrue(interaction.contains("SpellTargeting.resolve("));

        String listener = Files.readString(Path.of("src/main/java/com/cookie/runemagic/MagicListener.java"));
        assertTrue(listener.contains("GrimoireDemoService.getInstance()"));
        assertTrue(listener.contains("demos.beginCast(playerId, ctx)"));

        String core = source("content/CoreEffects.java");
        assertTrue(core.contains("trackDemoEntity(ctx, projectileRef)"));
        String fantasy = source("content/FantasySpellEffects.java");
        assertTrue(fantasy.contains("CoreEffects.trackDemoEntity(ctx, summonRef)"));
    }

    @Test
    void commandRoutesDemoBeforeTouchingPersistedSelection() throws Exception {
        String command = Files.readString(Path.of(
                "src/main/java/com/cookie/runecore/commands/GrimoireCommand.java"));
        int demoBranch = command.indexOf("if (\"demo\".equals(action))");
        int dataLookup = command.indexOf("PlayerDataComponent data = store.getComponent");
        assertTrue(demoBranch > 0);
        assertTrue(dataLookup > demoBranch, "demo branch must return before player data lookup");
        assertTrue(command.contains("handleDemo("));
        assertTrue(command.contains("GrimoireDemoAccess.isAdmin(ctx.sender())"));
        int demoReturn = command.indexOf("return;", demoBranch);
        assertTrue(demoReturn > demoBranch);
        String branch = command.substring(demoBranch, demoReturn);
        assertFalse(branch.contains("setActiveSpellIndex"));
        assertFalse(branch.contains("setActiveGrimoireId"));
        assertFalse(branch.contains("PlayerDataComponent"));
    }

    @Test
    void hudBannerAndLocalizedKeysExist() throws Exception {
        String ui = Files.readString(Path.of("src/main/resources/Common/UI/Custom/Demo/DemoBanner.ui"));
        assertTrue(ui.contains("#DemoBanner"));
        assertTrue(ui.contains("#DemoText"));
        String hud = source("systems/ui/RuneCoreHud.java");
        assertTrue(hud.contains("Demo/DemoBanner.ui"));
        assertTrue(hud.contains("#DemoBanner.Visible"));
        assertTrue(hud.contains("runecore.grimoire.demo.hud"));
        String manager = source("systems/ui/RuneCoreHudManager.java");
        assertTrue(manager.contains("hud.setDemoState("));
        assertTrue(manager.contains("GrimoireDemoService"));
    }
}
