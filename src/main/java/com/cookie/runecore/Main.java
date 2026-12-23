package com.cookie.runecore;

import com.hypixel.hytale.server.core.modules.interaction.interaction.config.Interaction;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.cookie.runecore.commands.CombatStatsCommand;
import com.cookie.runecore.commands.RuneStatsCommand;
import com.cookie.runecore.commands.TestUICommand;
import com.cookie.runecore.api.RuneCoreGenericItemInteraction;
import com.cookie.runecore.config.PassiveRuneConfig;
import com.cookie.runecore.systems.CastListener;
import com.cookie.runecore.systems.CombatDamageInterceptor;
import com.cookie.runecore.systems.CombatStatsManager;
import com.cookie.runecore.systems.CombatStatsDefaults;
import com.cookie.runecore.systems.CombatStatsRegistry;
import com.cookie.runecore.systems.CreatureCombatDefaults;
import com.cookie.runecore.systems.CreatureCombatRegistry;
import com.cookie.runecore.systems.EquipmentStatsListener;
import com.cookie.runecore.systems.InvisibilityManager;
import com.cookie.runecore.systems.ItemTooltipInjector;
import com.cookie.runecore.systems.EffectTimerListener;
import com.cookie.runecore.systems.FrozenInteractionListener;
import com.cookie.runecore.systems.MobDropSystem;
import com.cookie.runecore.systems.MiningEffectSystem;
import com.cookie.runecore.systems.GenericPotionSplashInteraction;
import com.cookie.runecore.systems.PotionDrinkInteraction;
import com.cookie.runecore.systems.PotionHitSystem;
import com.cookie.runecore.systems.PotionListener;
import com.cookie.runecore.systems.PassiveRuneSystem;
import com.cookie.runecore.systems.RuneAlchemyCraftingListener;
import com.cookie.runecore.systems.RuneCoreApplyEffectInteraction;
import com.cookie.runecore.systems.RuneCoreCastSpellInteraction;
import com.cookie.runecore.systems.RuneCoreGrimoireCastInteraction;
import com.cookie.runecore.systems.ui.RuneCoreHudManager;
import com.hypixel.hytale.server.core.event.events.player.PlayerDisconnectEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import com.hypixel.hytale.server.core.permissions.PermissionsModule;
import com.cookie.runemagic.MagicListener;
import com.cookie.runemagic.SwitchSpellCommand;
import com.cookie.runecore.commands.CustomTimeCommand;
import com.cookie.runecore.commands.GrimoireCommand;
import com.cookie.runecore.commands.GrimoireDemoAccess;
import com.cookie.runecore.commands.HudStatusCommand;
import com.cookie.runecore.commands.InventoryCommand;
import com.cookie.runecore.commands.UiModeCommand;
import com.cookie.runecore.systems.InventoryInputListener;
import com.cookie.runecore.commands.RuneCommand;
import com.cookie.runecore.api.PlayerDataComponent;
import com.cookie.runecore.system.RuneCore;
import com.cookie.runecore.systems.EffectTickSystemBridge;
import com.cookie.runecore.systems.GrimoireDemoService;
import com.cookie.runecore.world.RuneCoreAltarInteraction;
import com.cookie.runecore.world.WorldMagicService;

import javax.annotation.Nonnull;

@SuppressWarnings("removal")
public class Main extends JavaPlugin {

    public Main(@Nonnull JavaPluginInit init) {
        super(init);
    }

    @Override
    protected void setup() {
        PassiveRuneConfig.load(getDataDirectory());
        try {
            PermissionsModule.registerPermission(GrimoireDemoAccess.DEMO_PERMISSION);
        } catch (RuntimeException | LinkageError ignored) {
            // Admin group check still works even if permission registration is unavailable.
        }

        // Register custom interaction codecs
        Interaction.CODEC.register(
                "RuneCore_GenericItemUse",
                RuneCoreGenericItemInteraction.class,
                RuneCoreGenericItemInteraction.CODEC
        );

        Interaction.CODEC.register(
                "PotionDrink",
                PotionDrinkInteraction.class,
                PotionDrinkInteraction.CODEC
        );

        Interaction.CODEC.register(
                "RuneCore_CastSpell",
                RuneCoreCastSpellInteraction.class,
                RuneCoreCastSpellInteraction.CODEC
        );

        Interaction.CODEC.register(
                "RuneCore_ApplyEffect",
                RuneCoreApplyEffectInteraction.class,
                RuneCoreApplyEffectInteraction.CODEC
        );

        Interaction.CODEC.register(
                "RuneCore_CastGrimoire",
                RuneCoreGrimoireCastInteraction.class,
                RuneCoreGrimoireCastInteraction.CODEC
        );

        Interaction.CODEC.register(
                "PotionSplashGeneric",
                GenericPotionSplashInteraction.class,
                GenericPotionSplashInteraction.CODEC
        );

        Interaction.CODEC.register(
                "RuneCore_UseAltar",
                RuneCoreAltarInteraction.class,
                RuneCoreAltarInteraction.CODEC
        );

        String[] splashEffects = {
            "speed", "slowness", "haste", "mining_fatigue", "jump_boost", "high_jump",
            "slow_falling", "levitation", "regeneration", "poison", "decay", "burn",
            "nausea", "bleeding", "frozen", "invisibility", "glowing", "blindness",
            "night_vision", "water_breathing", "fire_resistance", "resistance",
            "strength", "weakness", "instant_health", "instant_damage"
        };
        for (String eff : splashEffects) {
            // Capitalize each part separated by underscores for PascalCase matching (e.g. fire_resistance -> Fire_Resistance)
            String[] parts = eff.split("_");
            StringBuilder sb = new StringBuilder();
            for (String part : parts) {
                if (!part.isEmpty()) {
                    sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
                }
            }
            Interaction.CODEC.register(
                    "PotionSplash_" + sb.toString(),
                    GenericPotionSplashInteraction.class,
                    GenericPotionSplashInteraction.CODEC
            );
        }

        // Initialize RuneCore engine defaults
        RuneCore.get().initDefaults();
        WorldMagicService.init();

        this.getCommandRegistry().registerCommand(new RuneStatsCommand());
        this.getCommandRegistry().registerCommand(new CombatStatsCommand());
        this.getCommandRegistry().registerCommand(new CustomTimeCommand());
        this.getCommandRegistry().registerCommand(new TestUICommand());
        this.getCommandRegistry().registerCommand(new SwitchSpellCommand());
        this.getCommandRegistry().registerCommand(new GrimoireCommand());
        this.getCommandRegistry().registerCommand(new RuneCommand());
        this.getCommandRegistry().registerCommand(new HudStatusCommand());
        this.getCommandRegistry().registerCommand(new InventoryCommand());
        this.getCommandRegistry().registerCommand(new UiModeCommand());

        // Register custom player data component
        PlayerDataComponent.TYPE = this.getEntityStoreRegistry().registerComponent(
                PlayerDataComponent.class,
                PlayerDataComponent.COMPONENT_ID,
                PlayerDataComponent.CODEC);

        this.getEntityStoreRegistry().registerSystem(new MobDropSystem());
        this.getEntityStoreRegistry().registerSystem(new MiningEffectSystem());
        PotionHitSystem potionHitSystem = new PotionHitSystem();
        this.getEntityStoreRegistry().registerSystem(potionHitSystem);
        this.getEntityStoreRegistry().registerSystem(new EffectTickSystemBridge());
        this.getEntityStoreRegistry().registerSystem(new PassiveRuneSystem());
        new PotionListener(this.getEventRegistry(), potionHitSystem.getPlayerPotions());
        new RuneCoreHudManager(this.getEventRegistry());
        new InventoryInputListener(this.getEventRegistry());
        new CastListener(this.getEventRegistry());
        this.getEventRegistry().registerGlobal(PlayerReadyEvent.class, event -> {
            com.hypixel.hytale.component.Ref<com.hypixel.hytale.server.core.universe.world.storage.EntityStore> playerEntity =
                    event.getPlayerRef();
            if (playerEntity != null && playerEntity.isValid()) {
                PassiveRuneSystem.recompute(playerEntity, playerEntity.getStore());
            }
        });
        this.getEventRegistry().registerGlobal(PlayerDisconnectEvent.class, event -> {
            if (event.getPlayerRef() != null) {
                RuneCore.get().clearCooldowns(event.getPlayerRef().getUuid());
                GrimoireDemoService.getInstance().handleDisconnect(event.getPlayerRef().getUuid());
            }
        });
        new EffectTimerListener(this.getEventRegistry());
        this.getEntityStoreRegistry().registerSystem(new RuneAlchemyCraftingListener());
        new MagicListener(this.getEventRegistry());
        new FrozenInteractionListener(this.getEventRegistry());
        new CombatStatsManager(this.getEventRegistry());
        // Owns invisibility state: catches up players who join mid-effect and guarantees the
        // hidden flag is cleared on disconnect.
        new InvisibilityManager(this.getEventRegistry());
        CombatStatsRegistry combatRegistry = new CombatStatsRegistry();
        CombatStatsDefaults.registerAll(combatRegistry);
        CreatureCombatRegistry creatureRegistry = new CreatureCombatRegistry();
        CreatureCombatDefaults.registerAll(creatureRegistry);
        this.getEntityStoreRegistry().registerSystem(new CombatDamageInterceptor());
        this.getEntityStoreRegistry().registerSystem(new EquipmentStatsListener());
        this.getEntityStoreRegistry().registerSystem(new ItemTooltipInjector());
    }
}
