package com.cookie.runecore.systems.ui;

import com.hypixel.hytale.server.core.event.events.player.PlayerDisconnectEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerInputActionEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.protocol.packets.interface_.HudComponent;
import com.hypixel.hytale.event.EventRegistry;
import com.hypixel.hytale.server.core.asset.type.entityeffect.config.EntityEffect;
import com.hypixel.hytale.server.core.entity.effect.ActiveEntityEffect;
import com.hypixel.hytale.server.core.entity.effect.EffectControllerComponent;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.modules.entitystats.EntityStatMap;
import com.hypixel.hytale.server.core.modules.entitystats.EntityStatValue;
import com.hypixel.hytale.server.core.modules.entitystats.asset.DefaultEntityStatTypes;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.protocol.packets.worldmap.MapMarker;
import com.hypixel.hytale.protocol.packets.worldmap.PlayerMarkerComponent;
import com.hypixel.hytale.server.core.modules.entity.gamemode.GameModeTypes;
import com.hypixel.hytale.protocol.GameMode;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import com.cookie.runecore.api.ActiveBuff;
import com.cookie.runecore.api.PlayerDataComponent;
import com.cookie.runecore.api.Spell;
import com.cookie.runecore.system.RuneCore;
import com.cookie.runemagic.GrimoireUnlocks;
import com.cookie.runecore.systems.GrimoireDemoService;
import com.cookie.runecore.pages.InventoryConceptPage;
import com.cookie.runecore.pages.UiChoicePage;
import java.util.logging.Logger;

public class RuneCoreHudManager {

    private static final Logger LOG = Logger.getLogger("RuneCore");
    /** Idle delay before the hotbar slots dim slightly (concept image 2). */
    public static final long IDLE_AFTER_MS = 15000L;

    private static volatile RuneCoreHudManager instance;
    private final Map<UUID, RuneCoreHud> activeHuds = new ConcurrentHashMap<>();
    private final Map<UUID, Long> lastHotbarActivity = new ConcurrentHashMap<>();
    private final Map<UUID, String> lastHotbarFingerprint = new ConcurrentHashMap<>();
    private final Map<UUID, Integer> statusPreviewPages = new ConcurrentHashMap<>();
    private final Timer updateTimer = new Timer("RuneCore-HudManager", true);

    /** Effect ids shown by the /hudstatus preview command, in StatusEffects.ui icon order. */
    public static final String[] PREVIEW_STATUS_IDS = {
            "bleeding", "blindness", "burn", "darkness", "decay", "electrified",
            "fire_resistance", "frozen", "glowing", "haste", "high_jump", "invisibility",
            "jump_boost", "levitation", "mining_fatigue", "nausea", "night_vision", "poison",
            "regeneration", "resistance", "slow_falling", "slowness", "speed", "strength",
            "water_breathing", "weakness"
    };
    private static final int[] PREVIEW_TICKS = {20, 60, 160, 400, 1200, 2400, 100, 300};

    public RuneCoreHudManager(EventRegistry eventRegistry) {
        instance = this;
        eventRegistry.registerGlobal(PlayerReadyEvent.class, this::onPlayerReady);
        eventRegistry.registerGlobal(PlayerDisconnectEvent.class, this::onPlayerDisconnect);
        try {
            eventRegistry.registerGlobal(PlayerInputActionEvent.Started.class, this::onPlayerInput);
            eventRegistry.registerGlobal(PlayerInputActionEvent.Completed.class, this::onPlayerInput);
        } catch (RuntimeException | LinkageError e) {
            LOG.fine("[RuneCore-HUD] Input action events unavailable for idle fade: " + e);
        }

        updateTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                try {
                    updateAllHuds();
                } catch (Throwable t) {
                    LOG.fine("[RuneCore-HUD] tick skipped: " + t);
                }
            }
        }, 1000, 50);
    }

    public static RuneCoreHudManager get() {
        return instance;
    }

    public RuneCoreHud getHud(UUID uuid) {
        return activeHuds.get(uuid);
    }

    private void onPlayerReady(PlayerReadyEvent event) {
        try {
            onPlayerReadyInternal(event);
        } catch (Throwable t) {
            LOG.warning("[RuneCore-HUD] onPlayerReady failed: " + t);
        }
    }

    private void onPlayerReadyInternal(PlayerReadyEvent event) {
        Ref<EntityStore> entityRef = event.getPlayerRef();
        if (entityRef == null || !entityRef.isValid()) return;

        Store<EntityStore> store = entityRef.getStore();
        if (store == null) return;

        PlayerRef playerRef = (PlayerRef) store.getComponent(entityRef, PlayerRef.getComponentType());
        if (playerRef == null) return;

        Player player = event.getPlayer();
        if (player == null) return;

        PlayerDataComponent pref = store.getComponent(entityRef, PlayerDataComponent.TYPE);
        boolean customUiEnabled = pref == null || pref.isCustomUiEnabled();
        if (!customUiEnabled) {
            LOG.info("[RuneCore-HUD] Base game UI saved for " + playerRef.getUuid() + "; custom HUD not started");
            sendWelcomeNotice(playerRef, false);
            maybeShowUiChoice(entityRef, store, playerRef, pref);
            return;
        }

        // HUD concept is fully drawn by RuneCoreHud (Custom HUD); hide the vanilla components
        // it replaces. ObjectivePanel stays native for now (quest data is still client-driven).
        LOG.info("[RuneCore-HUD] Hiding vanilla components and showing custom HUD for " + playerRef.getUuid());
        hideVanillaComponents(player, playerRef);

        markHotbarActivity(playerRef.getUuid());
        RuneCoreHud hud = new RuneCoreHud(playerRef);
        activeHuds.put(playerRef.getUuid(), hud);
        hud.show();
        LOG.info("[RuneCore-HUD] Custom HUD sent for " + playerRef.getUuid());
        sendWelcomeNotice(playerRef, true);
        maybeShowUiChoice(entityRef, store, playerRef, pref);
    }

    /** Opens the first-join UI choice prompt until the player picks an option (ESC asks again later). */
    private static void maybeShowUiChoice(Ref<EntityStore> ref, Store<EntityStore> store,
                                          PlayerRef playerRef, PlayerDataComponent pref) {
        if (pref != null && pref.isCustomUiChosen()) return;
        try {
            World world = store.getExternalData() != null ? store.getExternalData().getWorld() : null;
            if (world == null) return;
            world.execute(() -> {
                try {
                    if (ref == null || !ref.isValid()) return;
                    Player player = store.getComponent(ref, Player.getComponentType());
                    if (player == null || player.getPageManager() == null) return;
                    player.getPageManager().openCustomPage(ref, store, new UiChoicePage(playerRef));
                } catch (RuntimeException | LinkageError e) {
                    LOG.fine("[RuneCore-HUD] UI choice prompt failed: " + e);
                }
            });
        } catch (RuntimeException | LinkageError e) {
            LOG.fine("[RuneCore-HUD] could not schedule UI choice prompt: " + e);
        }
    }

    private static final HudComponent[] REPLACED_HUD_COMPONENTS = {
            HudComponent.Health, HudComponent.Mana, HudComponent.Compass, HudComponent.Abilities,
            HudComponent.Hotbar, HudComponent.InputBindings, HudComponent.Stamina, HudComponent.StatusIcons
    };

    private static void hideVanillaComponents(Player player, PlayerRef playerRef) {
        try {
            player.getHudManager().hideHudComponents(playerRef, REPLACED_HUD_COMPONENTS);
        } catch (RuntimeException | LinkageError e) {
            LOG.warning("[RuneCore-HUD] hideHudComponents failed: " + e);
        }
    }

    private static void showVanillaComponents(Player player, PlayerRef playerRef) {
        try {
            player.getHudManager().showHudComponents(playerRef, REPLACED_HUD_COMPONENTS);
        } catch (RuntimeException | LinkageError e) {
            LOG.warning("[RuneCore-HUD] showHudComponents failed: " + e);
        }
    }

    /** Welcome notice shown on every world join explaining the UI modes and the experimental inventory. */
    public static void sendWelcomeNotice(PlayerRef playerRef, boolean customUiEnabled) {
        if (playerRef == null) return;
        try {
            playerRef.sendMessage(Message.translation("runecore.ui.welcome.header"));
            playerRef.sendMessage(Message.translation(customUiEnabled
                    ? "runecore.ui.welcome.mod_active"
                    : "runecore.ui.welcome.base_active"));
            playerRef.sendMessage(Message.translation("runecore.ui.welcome.inventory_notice"));
            playerRef.sendMessage(Message.translation("runecore.ui.welcome.commands"));
        } catch (Throwable ignored) {
        }
    }

    /**
     * Applies and reflects the player's UI preference immediately (base game UI vs RuneCore UI).
     * The preference itself lives in {@link PlayerDataComponent#isCustomUiEnabled()} (persisted).
     */
    public void applyCustomUiPreference(Ref<EntityStore> ref, Store<EntityStore> store,
                                        PlayerRef playerRef, boolean enabled) {
        if (ref == null || !ref.isValid() || store == null || playerRef == null) return;
        Player player = store.getComponent(ref, Player.getComponentType());
        if (player == null || player.getHudManager() == null) return;
        UUID uuid = playerRef.getUuid();
        if (enabled) {
            hideVanillaComponents(player, playerRef);
            if (!activeHuds.containsKey(uuid)) {
                markHotbarActivity(uuid);
                RuneCoreHud hud = new RuneCoreHud(playerRef);
                activeHuds.put(uuid, hud);
                hud.show();
            }
            LOG.info("[RuneCore-HUD] Custom UI enabled for " + uuid);
        } else {
            RuneCoreHud removed = activeHuds.remove(uuid);
            statusPreviewPages.remove(uuid);
            try {
                player.getHudManager().removeCustomHud(playerRef,
                        removed != null ? removed.getKey() : "runecore:hud");
            } catch (RuntimeException | LinkageError e) {
                LOG.warning("[RuneCore-HUD] removeCustomHud failed: " + e);
            }
            showVanillaComponents(player, playerRef);
            try {
                if (player.getPageManager() != null
                        && player.getPageManager().getCustomPage() instanceof InventoryConceptPage) {
                    player.getPageManager().closePage(ref, store);
                }
            } catch (RuntimeException | LinkageError e) {
                LOG.fine("[RuneCore-HUD] could not close inventory page: " + e);
            }
            LOG.info("[RuneCore-HUD] Base game UI restored for " + uuid);
        }
    }

    private void onPlayerDisconnect(PlayerDisconnectEvent event) {
        UUID uuid = event.getPlayerRef().getUuid();
        activeHuds.remove(uuid);
        lastHotbarActivity.remove(uuid);
        lastHotbarFingerprint.remove(uuid);
        statusPreviewPages.remove(uuid);
    }

    private void onPlayerInput(PlayerInputActionEvent event) {
        if (event == null) return;
        PlayerRef ref = event.getPlayerRefComponent();
        if (ref == null) return;
        if (isHotbarActivity(event.getActionId())) {
            markHotbarActivity(ref.getUuid());
        }
    }

    /** Input actions that count as "using the hotbar" for the idle fade. */
    static boolean isHotbarActivity(String actionId) {
        if (actionId == null) return false;
        String id = actionId.toLowerCase(Locale.ROOT);
        return id.contains("hotbar")
                || id.contains("slot")
                || id.contains("use")
                || id.contains("attack")
                || id.contains("primary")
                || id.contains("secondary")
                || id.contains("item")
                || id.contains("interact")
                || id.contains("scroll");
    }

    private void markHotbarActivity(UUID uuid) {
        if (uuid != null) {
            lastHotbarActivity.put(uuid, System.currentTimeMillis());
        }
    }

    /** Shows all 8 status slots filled with preview icons (page 1..4); page <= 0 hides the preview. */
    public void setStatusPreview(UUID uuid, int page) {
        if (uuid == null) return;
        if (page <= 0) {
            statusPreviewPages.remove(uuid);
        } else {
            statusPreviewPages.put(uuid, Math.min(page, statusPreviewPageCount()));
        }
    }

    public void clearStatusPreview(UUID uuid) {
        if (uuid != null) statusPreviewPages.remove(uuid);
    }

    public int getStatusPreviewPage(UUID uuid) {
        Integer page = uuid == null ? null : statusPreviewPages.get(uuid);
        return page == null ? 0 : page;
    }

    public static int statusPreviewPageCount() {
        return (PREVIEW_STATUS_IDS.length + 7) / 8;
    }

    static List<ActiveBuff> previewBuffs(String playerId, int page) {
        int safePage = Math.max(1, Math.min(page, statusPreviewPageCount()));
        int start = (safePage - 1) * 8;
        List<ActiveBuff> buffs = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            int index = start + i;
            if (index >= PREVIEW_STATUS_IDS.length) break;
            buffs.add(ActiveBuff.builder(playerId, PREVIEW_STATUS_IDS[index], PREVIEW_TICKS[i]).build());
        }
        return buffs;
    }

    private void updateAllHuds() {
        if (activeHuds.isEmpty()) return;

        long now = System.currentTimeMillis();
        for (RuneCoreHud hud : activeHuds.values()) {
            PlayerRef playerRef = hud.getPlayerRef();
            if (playerRef == null || !playerRef.isValid()) continue;

            Ref<EntityStore> ref = playerRef.getReference();
            if (ref == null || !ref.isValid()) continue;

            Store<EntityStore> store = ref.getStore();
            if (store == null) continue;

            EntityStore entityStore = store.getExternalData();
            if (entityStore == null) continue;

            World world = entityStore.getWorld();
            if (world == null) continue;

            UUID uuid = playerRef.getUuid();
            try {
                world.execute(() -> {
                    try {
                        updatePlayerHud(hud, playerRef, ref, store, world, uuid, now);
                    } catch (Throwable t) {
                        LOG.warning("[RuneCore-HUD] update failed for " + uuid + ": " + t);
                    }
                });
            } catch (RuntimeException e) {
                // World is shutting down / no longer accepting tasks; skip this tick quietly.
                LOG.fine("[RuneCore-HUD] world not accepting tasks: " + e.getMessage());
            }
        }
    }

    private void updatePlayerHud(RuneCoreHud hud, PlayerRef playerRef, Ref<EntityStore> ref,
                                 Store<EntityStore> store, World world, UUID uuid, long now) {
        if (!ref.isValid()) return;
        EntityStatMap statMap = (EntityStatMap) store.getComponent(ref, EntityStatMap.getComponentType());
        if (statMap == null) return;

        float[] health = readStat(statMap, DefaultEntityStatTypes.getHealth(), 100f);
        float[] mana = readStat(statMap, DefaultEntityStatTypes.getMana(), 100f);
        float[] signature = readStat(statMap, DefaultEntityStatTypes.getSignatureEnergy(), 100f);

        TransformComponent transform = store.getComponent(ref, TransformComponent.getComponentType());
        float headingDeg = transform != null
                ? HudConceptMath.yawToHeadingDeg(transform.getRotation().yaw())
                : 0f;

        ItemStack[] slots = readHudSlots(store, ref);
        int activeSlot = readActiveHotbarSlot(store, ref);
        boolean creative = isCreative(ref, store);
        boolean usingTool = isUsingToolsItem(store, ref);
        int activeUtilitySlot = readActiveUtilitySlot(store, ref);
        List<RuneCoreHud.CompassMarker> compassMarkers = readCompassMarkers(playerRef, transform);
        String fingerprint = hotbarFingerprint(slots, activeSlot);
        String previousFingerprint = lastHotbarFingerprint.put(uuid, fingerprint);
        if (previousFingerprint != null && !previousFingerprint.equals(fingerprint)) {
            markHotbarActivity(uuid);
        }
        long lastActivity = lastHotbarActivity.getOrDefault(uuid, now);
        boolean idleFaded = now - lastActivity >= IDLE_AFTER_MS;

        PlayerDataComponent playerData = store.getComponent(ref, PlayerDataComponent.TYPE);
        String selectedSpellId = playerData == null ? null
                : GrimoireUnlocks.selectedSpellId(store, ref, playerData);
        float cooldownReadiness = 1.0f;
        if (selectedSpellId != null) {
            Spell selectedSpell = RuneCore.get().getSpell(selectedSpellId);
            int totalTicks = selectedSpell == null ? 0 : selectedSpell.getCooldownTicks();
            int remainingTicks = RuneCore.get().getRemainingCooldownTicks(uuid, selectedSpellId);
            cooldownReadiness = totalTicks <= 0 ? 1.0f
                    : 1.0f - Math.min(1.0f, remainingTicks / (float) totalTicks);
        }

        hud.applyGameState(
                health[0], health[1],
                mana[0], mana[1],
                signature[0], signature[1],
                headingDeg,
                slots,
                activeSlot,
                idleFaded,
                selectedSpellId,
                cooldownReadiness,
                creative,
                usingTool,
                activeUtilitySlot,
                compassMarkers);

        // Sync status icons from the native EffectControllerComponent. Resolve native /
        // internal effect ids to real StatusEffects.ui icons; hide internal spell markers
        // and unknown effects so no plain spell name appears in the side column.
        List<ActiveBuff> buffs = new ArrayList<>();
        Integer previewPage = statusPreviewPages.get(uuid);
        if (previewPage != null) {
            buffs = previewBuffs(playerRef.getUuid().toString(), previewPage);
        } else {
            EffectControllerComponent controller =
                    store.getComponent(ref, EffectControllerComponent.getComponentType());
            Map<String, Integer> statusTicks = new LinkedHashMap<>();
            if (controller != null) {
                ActiveEntityEffect[] activeEffects = controller.getAllActiveEntityEffects();
                if (activeEffects != null) {
                    for (ActiveEntityEffect activeEffect : activeEffects) {
                        if (activeEffect == null) continue;
                        int index = activeEffect.getEntityEffectIndex();
                        EntityEffect nativeEffect = EntityEffect.getAssetMap().getAsset(index);
                        if (nativeEffect == null) continue;
                        String statusId = HudStatusResolver.resolve(
                                nativeEffect.getId(), nativeEffect.getStatusEffectIcon());
                        if (statusId == null) continue;
                        int remainingTicks = (int) (activeEffect.getRemainingDuration() * 20.0f);
                        if (!activeEffect.isInfinite() && remainingTicks <= 0) continue;
                        statusTicks.merge(statusId, Math.max(1, remainingTicks), Math::max);
                    }
                }
            }
            for (Map.Entry<String, Integer> entry : statusTicks.entrySet()) {
                buffs.add(ActiveBuff.builder(playerRef.getUuid().toString(),
                        entry.getKey(), entry.getValue()).build());
            }
            buffs.sort(Comparator.comparing(buff -> buff.effectId));
        }
        hud.setBuffs(buffs);

        GrimoireDemoService.HudView demo =
                GrimoireDemoService.getInstance().hudView(playerRef.getUuid());
        if (demo != null && demo.spellId() != null) {
            hud.setDemoState(true, demo.spellId(), demo.index(), demo.total());
        } else {
            hud.setDemoState(false, "", 0, 0);
        }
    }

    private static float[] readStat(EntityStatMap statMap, int statIndex, float fallbackMax) {
        EntityStatValue value = statMap.get(statIndex);
        if (value == null) {
            return new float[]{fallbackMax, fallbackMax};
        }
        float current = value.get();
        float max = value.getMax();
        if (!(max > 0.0f)) max = Math.max(1.0f, current);
        return new float[]{current, max};
    }

    /**
     * Reads the 11 HUD slots in UI order: hotbar 1..9, utility (Z), tool (X).
     */
    static ItemStack[] readHudSlots(Store<EntityStore> store, Ref<EntityStore> ref) {
        ItemStack[] slots = new ItemStack[HudConceptMath.TOTAL_SLOTS];
        Arrays.fill(slots, ItemStack.EMPTY);

        InventoryComponent.Hotbar hotbar = store.getComponent(ref, InventoryComponent.Hotbar.getComponentType());
        if (hotbar != null) {
            ItemContainer container = hotbar.getInventory();
            if (container != null) {
                short capacity = container.getCapacity();
                for (int i = 0; i < HudConceptMath.HOTBAR_SLOT_COUNT && i < capacity; i++) {
                    slots[i] = safeStack(container.getItemStack((short) i));
                }
            }
        }

        InventoryComponent.Utility utility = store.getComponent(ref, InventoryComponent.Utility.getComponentType());
        if (utility != null) {
            slots[9] = safeStack(utility.getActiveItem());
        }

        InventoryComponent.Tool tool = store.getComponent(ref, InventoryComponent.Tool.getComponentType());
        if (tool != null) {
            slots[10] = safeStack(tool.getActiveItem());
        }

        return slots;
    }

    static int readActiveHotbarSlot(Store<EntityStore> store, Ref<EntityStore> ref) {
        InventoryComponent.Hotbar hotbar = store.getComponent(ref, InventoryComponent.Hotbar.getComponentType());
        if (hotbar == null) return -1;
        return HudConceptMath.clampActiveSlot(hotbar.getActiveSlot());
    }

    /** Reads markers already sent to the player's world map (spawn, home, death, players, pins). */
    static List<RuneCoreHud.CompassMarker> readCompassMarkers(PlayerRef playerRef, TransformComponent transform) {
        try {
            if (playerRef == null || transform == null) return List.of();
            var tracker = playerRef.getWorldMapTracker();
            if (tracker == null) return List.of();
            var sent = tracker.getSentMarkers();
            if (sent == null || sent.isEmpty()) return List.of();
            var pos = transform.getPosition();
            List<RuneCoreHud.CompassMarker> result = new ArrayList<>();
            for (MapMarker marker : sent.values().toArray(new MapMarker[0])) {
                if (marker == null || marker.transform == null || marker.transform.position == null) continue;
                double dx = marker.transform.position.x - pos.x;
                double dz = marker.transform.position.z - pos.z;
                if (Math.abs(dx) < 0.01 && Math.abs(dz) < 0.01) continue;
                result.add(new RuneCoreHud.CompassMarker(HudConceptMath.bearingDeg(dx, dz), markerIconName(marker)));
            }
            return result;
        } catch (Throwable ignored) {
            return List.of();
        }
    }

    private static final String[] NATIVE_MARKER_ICONS = {
            "Campfire.png", "Coordinate.png", "Death.png", "GoblinBreach.png", "GoblinBreachCompass.png",
            "Home.png", "HuntSite.png", "OutsideViewMarker.png", "Player.png", "PlayerAbove.png",
            "PlayerBelow.png", "Portal.png", "PortalInvasion.png", "Prefab.png", "Spawn.png",
            "Temple_Gateway.png", "Temple_GatewayCTA.png", "UserA.png", "UserB.png", "UserC.png",
            "UserD.png", "UserE.png", "UserF.png", "Warp.png"
    };

    /** Resolves the marker's native WorldMap icon (compassImage first, then markerImage). */
    static String markerIconName(MapMarker marker) {
        if (marker == null) return "Coordinate.png";
        String candidate = marker.compassImage != null && !marker.compassImage.isBlank()
                ? marker.compassImage : marker.markerImage;
        if (candidate != null) {
            String name = candidate.replace('\\', '/');
            int slash = name.lastIndexOf('/');
            if (slash >= 0) name = name.substring(slash + 1);
            name = name.trim();
            if (!name.isEmpty()) {
                if (!name.toLowerCase(Locale.ROOT).endsWith(".png")) name = name + ".png";
                for (String icon : NATIVE_MARKER_ICONS) {
                    if (icon.equalsIgnoreCase(name)) return icon;
                }
            }
        }
        return "Coordinate.png";
    }

    /** Active utility wheel index (Z), or -1 when the player has no utility component/slot. */
    static int readActiveUtilitySlot(Store<EntityStore> store, Ref<EntityStore> ref) {
        try {
            InventoryComponent.Utility utility = store.getComponent(ref, InventoryComponent.Utility.getComponentType());
            if (utility == null) return -1;
            int slot = utility.getActiveSlot();
            return slot >= 0 && slot < HudConceptMath.UTILITY_WHEEL_SIZE ? slot : -1;
        } catch (RuntimeException e) {
            return -1;
        }
    }

    /** True while the Tools container (X, builder tools) is the active hand section. */
    static boolean isUsingToolsItem(Store<EntityStore> store, Ref<EntityStore> ref) {
        try {
            InventoryComponent.Tool tool = store.getComponent(ref, InventoryComponent.Tool.getComponentType());
            return tool != null && tool.isUsingToolsItem();
        } catch (RuntimeException e) {
            return false;
        }
    }

    /**
     * True when the player's current game mode is Creative (drives the golden HUD skin).
     * <p>
     * {@code GameModeTypes.getCurrentTypeId} only reads {@code PersistentGameModeType}, which is
     * absent during normal play (it is used by custom types like Spectator). The authoritative
     * server-side value that mirrors the {@code SetGameMode} packet sent to the client is
     * {@link Player#getGameMode()}.
     */
    static boolean isCreative(Ref<EntityStore> ref, Store<EntityStore> store) {
        try {
            String typeId = GameModeTypes.getCurrentTypeId(ref, store);
            if (typeId != null && !typeId.isEmpty()) {
                return "Creative".equalsIgnoreCase(typeId);
            }
            Player player = store.getComponent(ref, Player.getComponentType());
            return player != null && player.getGameMode() == GameMode.Creative;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static ItemStack safeStack(ItemStack stack) {
        return stack == null ? ItemStack.EMPTY : stack;
    }

    static String hotbarFingerprint(ItemStack[] slots, int activeSlot) {
        StringBuilder sb = new StringBuilder();
        if (slots != null) {
            for (ItemStack stack : slots) {
                sb.append(HudConceptMath.stackKey(stack)).append(';');
            }
        }
        sb.append("active=").append(activeSlot);
        return sb.toString();
    }
}
