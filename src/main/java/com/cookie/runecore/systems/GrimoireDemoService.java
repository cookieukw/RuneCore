package com.cookie.runecore.systems;

import com.cookie.runecore.api.ActiveBuff;
import com.cookie.runecore.api.CastContext;
import com.cookie.runemagic.GrimoireDemoSession;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.RemoveReason;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.asset.type.model.config.Model;
import com.hypixel.hytale.server.core.entity.effect.ActiveEntityEffect;
import com.hypixel.hytale.server.core.entity.effect.EffectControllerComponent;
import com.hypixel.hytale.server.core.modules.entity.component.ModelComponent;
import com.hypixel.hytale.server.core.modules.entity.player.PlayerSkinComponent;
import com.hypixel.hytale.server.core.modules.entity.teleport.Teleport;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.logging.Logger;

/**
 * Server-side lifecycle for the admin {@code /grimoire demo} test cycle.
 * <p>
 * The demo is transient: it lives outside {@link com.cookie.runecore.api.PlayerDataComponent},
 * never changes the saved spell selection, ticks only from the owning world's tick thread and
 * allows at most one active cycle per player. Demo casts attach {@code demoCast} metadata so
 * {@code RuneCore.castSpellResult} skips mana/essence costs and normal cooldown bookkeeping; no
 * persisted cooldown entries are touched. Spawned demo projectiles/summons are tracked and
 * removed on stop/finish/logout, pre-demo snapshots restore model/effects/buffs/visibility/teleport
 * state, and each 1s spell phase has its own bounded cast budget.
 */
public final class GrimoireDemoService {

    private static final Logger LOG = Logger.getLogger("RuneCore");
    private static final GrimoireDemoService INSTANCE = new GrimoireDemoService();
    public static final int MAX_TRACKED_ENTITIES = 32;
    private static final int MAX_TRACKED_TARGETS = 16;

    private final ConcurrentHashMap<UUID, DemoRuntime> active = new ConcurrentHashMap<>();

    private GrimoireDemoService() {}

    public static GrimoireDemoService getInstance() {
        return INSTANCE;
    }

    public enum StartResult { STARTED, ALREADY_ACTIVE, NO_SPELLS }

    /** Snapshot for the persistent HUD banner. */
    public record HudView(String spellId, int index, int total) {}

    public record CastSnapshot(String spellId, int casts, int limit, int remainingSeconds, int index, int total) {}

    /** Pre-demo visual/effect snapshot used to repair the entity on stop/finish/logout. */
    private static final class EntitySnapshot {
        final Ref<EntityStore> ref;
        final Model originalModel;
        final Set<Integer> initialEffects;
        final Set<String> initialBuffs;
        final String tickId;
        final boolean player;
        final UUID playerId;
        final boolean wasInvisible;
        final boolean hadTeleport;

        EntitySnapshot(Ref<EntityStore> ref, Model originalModel, Set<Integer> initialEffects,
                       Set<String> initialBuffs, String tickId, boolean player, UUID playerId,
                       boolean wasInvisible, boolean hadTeleport) {
            this.ref = ref;
            this.originalModel = originalModel;
            this.initialEffects = initialEffects;
            this.initialBuffs = initialBuffs;
            this.tickId = tickId;
            this.player = player;
            this.playerId = playerId;
            this.wasInvisible = wasInvisible;
            this.hadTeleport = hadTeleport;
        }
    }

    private static final class DemoRuntime {
        final World world;
        final Ref<EntityStore> playerRef;
        final GrimoireDemoSession session;
        final List<Ref<EntityStore>> trackedEntities = new ArrayList<>();
        final Map<Ref<EntityStore>, EntitySnapshot> targetSnapshots = new LinkedHashMap<>();
        EntitySnapshot playerSnapshot;

        DemoRuntime(World world, Ref<EntityStore> playerRef, GrimoireDemoSession session) {
            this.world = world;
            this.playerRef = playerRef;
            this.session = session;
        }
    }

    /** Starts a cycle for the player if none is active. The caller sends user-facing feedback. */
    public StartResult start(UUID playerId, Ref<EntityStore> playerRef, World world, List<String> spells) {
        if (playerId == null || spells == null || spells.isEmpty()) return StartResult.NO_SPELLS;
        DemoRuntime runtime;
        try {
            runtime = new DemoRuntime(world, playerRef, new GrimoireDemoSession(spells));
        } catch (IllegalArgumentException ignored) {
            return StartResult.NO_SPELLS;
        }
        // Capture before publishing the runtime so a concurrent stop/start can never observe an
        // active demo without its baseline snapshot.
        if (playerRef != null && playerRef.isValid()) {
            runtime.playerSnapshot = captureSnapshot(playerRef, true, playerId);
        }
        DemoRuntime existing = active.putIfAbsent(playerId, runtime);
        if (existing != null) return StartResult.ALREADY_ACTIVE;
        return StartResult.STARTED;
    }

    public boolean isActive(UUID playerId) {
        return playerId != null && active.containsKey(playerId);
    }

    /** Current temporary spell id while a demo is active, or null otherwise. */
    public String currentSpellId(UUID playerId) {
        DemoRuntime runtime = playerId == null ? null : active.get(playerId);
        if (runtime == null) return null;
        synchronized (runtime) {
            return runtime.session.currentSpellId();
        }
    }

    public HudView hudView(UUID playerId) {
        DemoRuntime runtime = playerId == null ? null : active.get(playerId);
        if (runtime == null) return null;
        synchronized (runtime) {
            String spell = runtime.session.currentSpellId();
            if (spell == null) return null;
            return new HudView(spell, runtime.session.spellNumber(), runtime.session.totalSpells());
        }
    }

    public CastSnapshot snapshot(UUID playerId) {
        DemoRuntime runtime = playerId == null ? null : active.get(playerId);
        if (runtime == null) return null;
        synchronized (runtime) {
            String spell = runtime.session.currentSpellId();
            if (spell == null) return null;
            return new CastSnapshot(spell,
                    runtime.session.castsThisSpell(),
                    runtime.session.castsLimit(),
                    runtime.session.remainingSecondsInSpell(),
                    runtime.session.spellNumber(),
                    runtime.session.totalSpells());
        }
    }

    public boolean canCast(UUID playerId) {
        DemoRuntime runtime = playerId == null ? null : active.get(playerId);
        if (runtime == null) return false;
        synchronized (runtime) {
            return runtime.session.canCast();
        }
    }

    /**
     * Atomically reserves one cast and marks the context as a free demo cast, installing the
     * entity sink used by projectile launchers and summoning. Returns false at the demo limit.
     */
    public boolean beginCast(UUID playerId, CastContext ctx) {
        DemoRuntime runtime = playerId == null ? null : active.get(playerId);
        if (runtime == null) return false;
        synchronized (runtime) {
            if (!runtime.session.tryConsumeCast()) return false;
            if (ctx != null) {
                captureTargetSnapshot(runtime, ctx);
                ctx.metadata.put("demoCast", Boolean.TRUE);
                ctx.metadata.put("demoEntitySink",
                        (Consumer<Ref<EntityStore>>) entity -> trackEntity(playerId, entity));
            }
            return true;
        }
    }

    public void rollbackCast(UUID playerId) {
        DemoRuntime runtime = playerId == null ? null : active.get(playerId);
        if (runtime == null) return;
        synchronized (runtime) {
            runtime.session.rollbackCast();
        }
    }

    /** Stops the active cycle (if any) and schedules cleanup of demo-spawned entities. */
    public boolean stop(UUID playerId) {
        if (playerId == null) return false;
        DemoRuntime removed = active.remove(playerId);
        if (removed == null) return false;
        cleanupEntities(removed);
        restoreSnapshots(removed);
        return true;
    }

    /** Called from the disconnect handler: removes state without sending messages. */
    public void handleDisconnect(UUID playerId) {
        stop(playerId);
    }

    /**
     * Advances active demos once per world tick. Invoked by EffectTickSystemBridge on the world
     * thread, after its per-world dedup, so every demo phase lasts exactly 20 world ticks.
     */
    public void tick(World world) {
        if (world == null || active.isEmpty()) return;

        for (java.util.Map.Entry<UUID, DemoRuntime> entry : active.entrySet()) {
            UUID playerId = entry.getKey();
            DemoRuntime runtime = entry.getValue();
            if (runtime.world != world) continue;

            Ref<EntityStore> playerRef = runtime.playerRef;
            if (playerRef == null || !playerRef.isValid()) {
                if (active.remove(playerId, runtime)) {
                    cleanupEntities(runtime);
                    restoreSnapshots(runtime);
                }
                continue;
            }
            Store<EntityStore> store = playerRef.getStore();
            if (store == null) continue;
            PlayerRef player = store.getComponent(playerRef, PlayerRef.getComponentType());
            if (player == null) {
                if (active.remove(playerId, runtime)) {
                    cleanupEntities(runtime);
                    restoreSnapshots(runtime);
                }
                continue;
            }
            guardPlayerModel(runtime);

            boolean changed;
            boolean finished;
            String spellId;
            int index;
            int total;
            synchronized (runtime) {
                changed = runtime.session.tick();
                finished = runtime.session.isFinished();
                spellId = runtime.session.currentSpellId();
                index = runtime.session.spellNumber();
                total = runtime.session.totalSpells();
            }
            if (!changed) continue;

            if (finished) {
                if (!active.remove(playerId, runtime)) continue;
                cleanupEntities(runtime);
                restoreSnapshots(runtime);
                player.sendMessage(Message.translation("runecore.grimoire.demo.finished")
                        .param("total", total));
                continue;
            }
            if (active.get(playerId) != runtime) continue;
            player.sendMessage(Message.translation("runecore.grimoire.demo.spell")
                    .param("spell", spellId == null ? "" : spellId)
                    .param("index", index)
                    .param("total", total));
        }
    }

    /** Tracks an entity spawned by a demo cast; removes it immediately if no session owns it. */
    public void trackEntity(UUID playerId, Ref<EntityStore> entityRef) {
        if (entityRef == null) return;
        DemoRuntime runtime = playerId == null ? null : active.get(playerId);
        boolean stored = false;
        if (runtime != null) {
            synchronized (runtime) {
                if (runtime.trackedEntities.size() < MAX_TRACKED_ENTITIES) {
                    runtime.trackedEntities.add(entityRef);
                    stored = true;
                }
            }
        }
        if (!stored) removeEntitySafely(entityRef);
    }

    private void cleanupEntities(DemoRuntime runtime) {
        List<Ref<EntityStore>> snapshot;
        synchronized (runtime) {
            if (runtime.trackedEntities.isEmpty()) return;
            snapshot = new ArrayList<>(runtime.trackedEntities);
            runtime.trackedEntities.clear();
        }
        for (Ref<EntityStore> entityRef : snapshot) {
            removeEntitySafely(entityRef);
        }
    }

    private static void removeEntitySafely(Ref<EntityStore> entityRef) {
        if (entityRef == null) return;
        try {
            if (!entityRef.isValid()) return;
            Store<EntityStore> store = entityRef.getStore();
            if (store == null) return;
            World world = store.getExternalData() != null ? store.getExternalData().getWorld() : null;
            if (world == null) return;
            runOnWorld(world, () -> {
                try {
                    if (entityRef.isValid()) {
                        store.removeEntity(entityRef, RemoveReason.REMOVE);
                    }
                } catch (RuntimeException e) {
                    LOG.fine("[RuneCore] Demo cleanup could not remove entity: " + e.getMessage());
                }
            });
        } catch (RuntimeException ignored) {
            // Cleanup must never abort command/tick flow.
        }
    }

    private static void runOnWorld(World world, Runnable task) {
        if (world == null || task == null) return;
        try {
            if (world.isInThread()) {
                task.run();
                return;
            }
        } catch (RuntimeException ignored) {
            // Fall through to queued execution.
        }
        try {
            world.execute(task);
        } catch (RuntimeException ignored) {
            // World may already be stopping.
        }
    }

    private static EntitySnapshot captureSnapshot(Ref<EntityStore> ref, boolean player, UUID playerId) {
        if (ref == null || !ref.isValid()) return null;
        Store<EntityStore> store = ref.getStore();
        if (store == null) return null;
        Model originalModel = null;
        try {
            ModelComponent modelComponent = store.getComponent(ref, ModelComponent.getComponentType());
            if (modelComponent != null) originalModel = modelComponent.getModel();
        } catch (RuntimeException ignored) {
            // Model snapshot is best-effort; cleanup still removes temporary effects.
        }
        Set<Integer> initialEffects = new HashSet<>();
        try {
            EffectControllerComponent controller = store.getComponent(
                    ref, EffectControllerComponent.getComponentType());
            if (controller != null) {
                ActiveEntityEffect[] active = controller.getAllActiveEntityEffects();
                if (active != null) {
                    for (ActiveEntityEffect effect : active) {
                        if (effect != null) initialEffects.add(effect.getEntityEffectIndex());
                    }
                }
            }
        } catch (RuntimeException ignored) {
            // Ignore heterogeneous/non-living entities.
        }
        String tickId;
        if (player && playerId != null) {
            tickId = playerId.toString();
        } else {
            tickId = null;
            try {
                PlayerRef playerRef = store.getComponent(ref, PlayerRef.getComponentType());
                if (playerRef != null && playerRef.getUuid() != null) {
                    tickId = playerRef.getUuid().toString();
                }
            } catch (RuntimeException ignored) {
                // Fall back to entity identity key.
            }
            if (tickId == null) tickId = "entity_" + System.identityHashCode(ref);
        }
        Set<String> initialBuffs = new HashSet<>();
        try {
            List<ActiveBuff> buffs = EffectTickSystem.getInstance().getBuffsForPlayer(tickId);
            if (buffs != null) {
                for (ActiveBuff buff : buffs) {
                    if (buff != null && buff.effectId != null) initialBuffs.add(buff.effectId);
                }
            }
        } catch (RuntimeException ignored) {
            // Buff cleanup is best-effort.
        }
        boolean wasInvisible = false;
        if (player && playerId != null) {
            try {
                InvisibilityManager manager = InvisibilityManager.get();
                wasInvisible = manager != null && manager.isInvisible(playerId);
            } catch (RuntimeException ignored) {
                // Treat as visible if manager unavailable.
            }
        }
        boolean hadTeleport = false;
        if (player) {
            try {
                hadTeleport = store.getComponent(ref, Teleport.getComponentType()) != null;
            } catch (RuntimeException ignored) {
                // Ignore.
            }
        }
        return new EntitySnapshot(ref, originalModel, initialEffects, initialBuffs, tickId,
                player, playerId, wasInvisible, hadTeleport);
    }

    private static void captureTargetSnapshot(DemoRuntime runtime, CastContext ctx) {
        if (runtime == null || ctx == null || !(ctx.target instanceof Ref<?> raw) || !raw.isValid()) return;
        @SuppressWarnings("unchecked")
        Ref<EntityStore> targetRef = (Ref<EntityStore>) raw;
        if (targetRef.equals(runtime.playerRef) || runtime.targetSnapshots.containsKey(targetRef)
                || runtime.targetSnapshots.size() >= MAX_TRACKED_TARGETS) {
            return;
        }
        EntitySnapshot snapshot = captureSnapshot(targetRef, false, null);
        if (snapshot != null) runtime.targetSnapshots.put(targetRef, snapshot);
    }

    /** Lightweight safety net during the 1s cycle: repairs a lost/changed player model or visibility. */
    private static void guardPlayerModel(DemoRuntime runtime) {
        if (runtime == null || runtime.playerSnapshot == null) return;
        EntitySnapshot snapshot = runtime.playerSnapshot;
        if (!snapshot.ref.isValid()) return;
        Store<EntityStore> store = snapshot.ref.getStore();
        if (store == null) return;
        try {
            if (snapshot.originalModel != null) {
                ModelComponent current = store.getComponent(snapshot.ref, ModelComponent.getComponentType());
                if (current == null || current.getModel() == null
                        || !snapshot.originalModel.equals(current.getModel())) {
                    store.putComponent(snapshot.ref, ModelComponent.getComponentType(),
                            new ModelComponent(snapshot.originalModel));
                    PlayerSkinComponent skin = store.getComponent(
                            snapshot.ref, PlayerSkinComponent.getComponentType());
                    if (skin != null) skin.setNetworkOutdated();
                }
            }
            if (!snapshot.wasInvisible && snapshot.playerId != null) {
                InvisibilityManager manager = InvisibilityManager.get();
                if (manager != null && manager.isInvisible(snapshot.playerId)) {
                    manager.show(snapshot.playerId);
                }
            }
        } catch (RuntimeException ignored) {
            // Never abort demo ticking because a repair read failed.
        }
    }

    private static void restoreSnapshots(DemoRuntime runtime) {
        if (runtime == null) return;
        List<EntitySnapshot> snapshots = new ArrayList<>();
        synchronized (runtime) {
            if (runtime.playerSnapshot != null) snapshots.add(runtime.playerSnapshot);
            snapshots.addAll(runtime.targetSnapshots.values());
            runtime.targetSnapshots.clear();
        }
        for (EntitySnapshot snapshot : snapshots) {
            restoreSnapshotSafely(snapshot);
        }
    }

    private static void restoreSnapshotSafely(EntitySnapshot snapshot) {
        if (snapshot == null || snapshot.ref == null) return;
        try {
            if (!snapshot.ref.isValid()) return;
            Store<EntityStore> store = snapshot.ref.getStore();
            if (store == null) return;
            World world = store.getExternalData() != null ? store.getExternalData().getWorld() : null;
            if (world == null) return;
            runOnWorld(world, () -> restoreSnapshotNow(snapshot, store));
        } catch (RuntimeException ignored) {
            // Cleanup must never abort stop/finish/disconnect flow.
        }
    }

    private static void restoreSnapshotNow(EntitySnapshot snapshot, Store<EntityStore> store) {
        if (!snapshot.ref.isValid() || store == null) return;

        // Remove RuneCore tick buffs/fields created during the demo for this entity.
        try {
            List<ActiveBuff> currentBuffs = EffectTickSystem.getInstance()
                    .getBuffsForPlayer(snapshot.tickId);
            if (currentBuffs != null) {
                List<String> newBuffIds = new ArrayList<>();
                for (ActiveBuff buff : currentBuffs) {
                    if (buff == null || buff.effectId == null) continue;
                    if (!snapshot.initialBuffs.contains(buff.effectId)) newBuffIds.add(buff.effectId);
                }
                for (String effectId : newBuffIds) {
                    EffectTickSystem.getInstance().cancelBuffAndExpire(snapshot.tickId, effectId);
                }
            }
        } catch (RuntimeException ignored) {
            // Best-effort cleanup.
        }

        // Remove native effects that were added during the demo (model VFX/overrides, statuses).
        try {
            EffectControllerComponent controller = store.getComponent(
                    snapshot.ref, EffectControllerComponent.getComponentType());
            if (controller != null) {
                ActiveEntityEffect[] active = controller.getAllActiveEntityEffects();
                if (active != null) {
                    List<Integer> toRemove = new ArrayList<>();
                    for (ActiveEntityEffect effect : active) {
                        if (effect == null) continue;
                        int index = effect.getEntityEffectIndex();
                        if (!snapshot.initialEffects.contains(index)) toRemove.add(index);
                    }
                    for (int index : toRemove) {
                        try {
                            controller.removeEffect(snapshot.ref, index, store);
                        } catch (RuntimeException ignored) {
                            // Effect may have expired concurrently.
                        }
                    }
                }
            }
        } catch (RuntimeException ignored) {
            // Best-effort cleanup.
        }

        // Always restore the captured model and force a skin/model refresh to the client.
        if (snapshot.originalModel != null) {
            try {
                store.putComponent(snapshot.ref, ModelComponent.getComponentType(),
                        new ModelComponent(snapshot.originalModel));
                PlayerSkinComponent skin = store.getComponent(
                        snapshot.ref, PlayerSkinComponent.getComponentType());
                if (skin != null) skin.setNetworkOutdated();
            } catch (RuntimeException ignored) {
                // Entity may be unloading.
            }
        }

        // Restore visibility if demo activity introduced invisibility that was not present before.
        if (snapshot.player && !snapshot.wasInvisible && snapshot.playerId != null) {
            try {
                InvisibilityManager manager = InvisibilityManager.get();
                if (manager != null && manager.isInvisible(snapshot.playerId)) {
                    manager.show(snapshot.playerId);
                }
            } catch (RuntimeException ignored) {
                // Best-effort cleanup.
            }
        }

        // Cancel a teleport still queued by the last demo void_portal.
        if (snapshot.player && !snapshot.hadTeleport) {
            try {
                if (store.getComponent(snapshot.ref, Teleport.getComponentType()) != null) {
                    store.removeComponent(snapshot.ref, Teleport.getComponentType());
                }
            } catch (RuntimeException ignored) {
                // Best-effort cleanup.
            }
        }
    }

    public void announceStart(PlayerRef player, UUID playerId) {
        CastSnapshot snapshot = snapshot(playerId);
        if (player == null || snapshot == null) return;
        player.sendMessage(Message.translation("runecore.grimoire.demo.started")
                .param("total", snapshot.total()));
        player.sendMessage(Message.translation("runecore.grimoire.demo.spell")
                .param("spell", snapshot.spellId())
                .param("index", snapshot.index())
                .param("total", snapshot.total()));
    }

    public void announceStop(PlayerRef player) {
        if (player != null) {
            player.sendMessage(Message.translation("runecore.grimoire.demo.stopped"));
        }
    }

    public void sendCastFeedback(PlayerRef player, UUID playerId) {
        CastSnapshot snapshot = snapshot(playerId);
        if (player == null || snapshot == null) return;
        player.sendMessage(Message.translation("runecore.grimoire.demo.cast")
                .param("spell", snapshot.spellId())
                .param("casts", snapshot.casts())
                .param("limit", snapshot.limit()));
    }

    public void sendCastLimit(PlayerRef player, UUID playerId) {
        CastSnapshot snapshot = snapshot(playerId);
        if (player == null || snapshot == null) return;
        player.sendMessage(Message.translation("runecore.grimoire.demo.cast_limit")
                .param("spell", snapshot.spellId())
                .param("limit", snapshot.limit())
                .param("seconds", Math.max(1, snapshot.remainingSeconds())));
    }
}
