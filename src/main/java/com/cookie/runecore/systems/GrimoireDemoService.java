package com.cookie.runecore.systems;

import com.cookie.runecore.api.CastContext;
import com.cookie.runemagic.GrimoireDemoSession;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.RemoveReason;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.ArrayList;
import java.util.List;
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
 * removed on stop/finish/logout, and each 1s spell phase has its own bounded cast budget.
 */
public final class GrimoireDemoService {

    private static final Logger LOG = Logger.getLogger("RuneCore");
    private static final GrimoireDemoService INSTANCE = new GrimoireDemoService();
    public static final int MAX_TRACKED_ENTITIES = 32;

    private final ConcurrentHashMap<UUID, DemoRuntime> active = new ConcurrentHashMap<>();

    private GrimoireDemoService() {}

    public static GrimoireDemoService getInstance() {
        return INSTANCE;
    }

    public enum StartResult { STARTED, ALREADY_ACTIVE, NO_SPELLS }

    /** Snapshot for the persistent HUD banner. */
    public record HudView(String spellId, int index, int total) {}

    public record CastSnapshot(String spellId, int casts, int limit, int remainingSeconds, int index, int total) {}

    private static final class DemoRuntime {
        final World world;
        final Ref<EntityStore> playerRef;
        final GrimoireDemoSession session;
        final List<Ref<EntityStore>> trackedEntities = new ArrayList<>();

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
        DemoRuntime existing = active.putIfAbsent(playerId, runtime);
        return existing == null ? StartResult.STARTED : StartResult.ALREADY_ACTIVE;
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
                if (active.remove(playerId, runtime)) cleanupEntities(runtime);
                continue;
            }
            Store<EntityStore> store = playerRef.getStore();
            if (store == null) continue;
            PlayerRef player = store.getComponent(playerRef, PlayerRef.getComponentType());
            if (player == null) {
                if (active.remove(playerId, runtime)) cleanupEntities(runtime);
                continue;
            }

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
            world.execute(() -> {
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
