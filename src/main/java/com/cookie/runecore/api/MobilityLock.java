package com.cookie.runecore.api;

import com.cookie.runecore.systems.EffectTickSystem;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.protocol.MovementSettings;
import com.hypixel.hytale.protocol.MovementStates;
import com.hypixel.hytale.server.core.entity.Frozen;
import com.hypixel.hytale.server.core.entity.entities.player.movement.MovementManager;
import com.hypixel.hytale.server.core.entity.movement.MovementStatesComponent;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.physics.component.Velocity;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Real movement locks for roots and stuns on both players and NPCs.
 * <p>
 * The old root implementation only changed {@link MovementManager} settings, which NPCs do not
 * have; role AI kept walking while the native {@code Root} effect's {@code ModelOverride} moved
 * along with the enemy. This helper:
 * <ul>
 *   <li>gives players zero move/jump/acceleration through {@code MovementManager};</li>
 *   <li>adds the native {@link Frozen} component to NPCs (role behaviour ticks skip frozen
 *       entities) and pins them to the ground position captured when the lock started, so even
 *       an external system clearing {@code Frozen} cannot make the enemy walk away;</li>
 *   <li>keeps every lock token reference-counted per entity, so overlapping roots/fields/stuns
 *       release independently and refreshing a field never removes an older lock early;</li>
 *   <li>spawns world-anchored root/stun particles at the captured ground position instead of a
 *       model override that follows (and replaces) the enemy model.</li>
 * </ul>
 * All state changes and store writes run inside queued world tasks: {@code EffectTickSystem}
 * ticks from inside {@code Store} processing, where structural component writes are rejected.
 */
public final class MobilityLock {

    public enum Kind { ROOT, STUN }

    private static final Map<Ref<EntityStore>, LockState> STATES = new ConcurrentHashMap<>();

    private static final class LockState {
        final Vector3d anchor;
        final Map<String, Kind> tokens = new ConcurrentHashMap<>();
        int ticks;
        boolean savedPlayerMovement;
        float savedBaseSpeed;
        float savedJumpForce;
        float savedAcceleration;
        boolean addedFrozen;

        LockState(Vector3d anchor) {
            this.anchor = anchor;
        }
    }

    private MobilityLock() {}

    /** Stable string id used for the tick-buff key of any entity (player UUID or entity ref). */
    public static String entityId(Ref<EntityStore> ref) {
        if (ref != null) {
            try {
                Store<EntityStore> store = ref.getStore();
                if (store != null) {
                    PlayerRef player = store.getComponent(ref, PlayerRef.getComponentType());
                    if (player != null && player.getUuid() != null) {
                        return player.getUuid().toString();
                    }
                }
            } catch (RuntimeException ignored) {
                // Fall through to the identity key.
            }
        }
        return "entity_" + System.identityHashCode(ref);
    }

    /** Locks the entity in place for {@code durationTicks}, refreshing any existing token. */
    public static void root(Ref<EntityStore> ref, String token, int durationTicks) {
        lock(ref, token, Kind.ROOT, durationTicks);
    }

    /** Stuns the entity in place for {@code durationTicks}, refreshing any existing token. */
    public static void stun(Ref<EntityStore> ref, String token, int durationTicks) {
        lock(ref, token, Kind.STUN, durationTicks);
    }

    private static void lock(Ref<EntityStore> ref, String token, Kind kind, int durationTicks) {
        if (ref == null || token == null || token.isBlank()) return;
        final int ticks = Math.max(1, durationTicks);
        String entityId = entityId(ref);
        runOnWorld(ref, () -> startOnWorld(ref, token, kind));
        ActiveBuff buff = ActiveBuff.builder(entityId, "mobility_" + token, ticks)
                .interval(1)
                .onTick(r -> runOnWorld(r, () -> tickOnWorld(r, token)))
                .onExpire(r -> runOnWorld(r, () -> releaseOnWorld(r, token)))
                .build();
        EffectTickSystem.getInstance().applyBuff(buff, ref);
    }

    /** Releases every lock token on the entity immediately (used by purify/demo cleanup). */
    public static void releaseAll(Ref<EntityStore> ref) {
        if (ref == null) return;
        runOnWorld(ref, () -> {
            LockState state = STATES.get(ref);
            if (state == null) return;
            for (String token : new ArrayList<>(state.tokens.keySet())) {
                releaseOnWorld(ref, token);
            }
        });
    }

    private static void startOnWorld(Ref<EntityStore> ref, String token, Kind kind) {
        if (ref == null || !ref.isValid()) return;
        Store<EntityStore> store = storeOf(ref);
        if (store == null) return;

        Vector3d anchor = null;
        TransformComponent transform = store.getComponent(ref, TransformComponent.getComponentType());
        if (transform != null && transform.getPosition() != null) {
            anchor = new Vector3d(transform.getPosition());
        }
        LockState state = STATES.get(ref);
        if (state == null) {
            state = new LockState(anchor);
            STATES.put(ref, state);
        }
        boolean isNewToken = state.tokens.put(token, kind) == null;
        enforce(ref, store, state);

        if (isNewToken && kind == Kind.ROOT && state.anchor != null) {
            SpellVisuals.spawnParticleNow(store, "Heal_Stick_ThornsUp", state.anchor, 2.0f);
        }
    }

    private static void tickOnWorld(Ref<EntityStore> ref, String token) {
        if (ref == null || !ref.isValid()) return;
        Store<EntityStore> store = storeOf(ref);
        if (store == null) return;
        LockState state = STATES.get(ref);
        if (state == null || !state.tokens.containsKey(token)) return;

        enforce(ref, store, state);
        state.ticks++;
        if (state.anchor == null) return;

        boolean rootActive = state.tokens.containsValue(Kind.ROOT);
        boolean stunActive = state.tokens.containsValue(Kind.STUN);
        if (rootActive && state.ticks % 12 == 0) {
            SpellVisuals.spawnParticleNow(store, "Heal_Stick_ThornsUp", state.anchor, 1.6f);
        }
        if (stunActive && state.ticks % 20 == 0) {
            SpellVisuals.spawnParticleNow(store, "Lightning",
                    new Vector3d(state.anchor.x, state.anchor.y + 0.1, state.anchor.z), 0.6f);
        }
    }

    private static void releaseOnWorld(Ref<EntityStore> ref, String token) {
        if (ref == null) return;
        LockState state = STATES.get(ref);
        if (state == null) return;
        state.tokens.remove(token);
        if (!state.tokens.isEmpty()) return;
        STATES.remove(ref, state);
        if (!ref.isValid()) return;

        Store<EntityStore> store = storeOf(ref);
        if (store == null) return;
        boolean isPlayer = store.getComponent(ref, PlayerRef.getComponentType()) != null;
        if (isPlayer) {
            if (state.savedPlayerMovement) {
                MovementManager manager = store.getComponent(ref, MovementManager.getComponentType());
                MovementSettings settings = manager != null ? manager.getSettings() : null;
                if (settings != null) {
                    settings.baseSpeed = state.savedBaseSpeed;
                    settings.jumpForce = state.savedJumpForce;
                    settings.acceleration = state.savedAcceleration;
                    EffectHelper.syncSettings(store, ref, settings);
                }
            }
        } else if (state.addedFrozen) {
            try {
                store.tryRemoveComponent(ref, Frozen.getComponentType());
            } catch (RuntimeException ignored) {
                // Entity may be unloading; Frozen disappears with it anyway.
            }
        }
    }

    private static void enforce(Ref<EntityStore> ref, Store<EntityStore> store, LockState state) {
        if (ref == null || !ref.isValid() || state == null) return;

        Velocity velocity = store.getComponent(ref, Velocity.getComponentType());
        if (velocity != null) velocity.setZero();
        clearMovementStates(store, ref);

        boolean isPlayer = store.getComponent(ref, PlayerRef.getComponentType()) != null;
        if (isPlayer) {
            MovementManager manager = store.getComponent(ref, MovementManager.getComponentType());
            MovementSettings settings = manager != null ? manager.getSettings() : null;
            if (settings != null) {
                if (!state.savedPlayerMovement) {
                    state.savedBaseSpeed = settings.baseSpeed;
                    state.savedJumpForce = settings.jumpForce;
                    state.savedAcceleration = settings.acceleration;
                    state.savedPlayerMovement = true;
                }
                settings.baseSpeed = 0f;
                settings.jumpForce = 0f;
                settings.acceleration = 0f;
                EffectHelper.syncSettings(store, ref, settings);
            }
            return;
        }

        // NPCs/creatures: freeze role behaviour and pin them to the captured ground position.
        if (state.anchor != null) {
            TransformComponent transform = store.getComponent(ref, TransformComponent.getComponentType());
            if (transform != null) {
                Vector3d position = transform.getPosition();
                if (position == null || position.distanceSquared(state.anchor) > 1.0e-6) {
                    transform.setPosition(new Vector3d(state.anchor));
                }
            }
        }
        if (store.getComponent(ref, Frozen.getComponentType()) == null) {
            try {
                store.ensureComponent(ref, Frozen.getComponentType());
                state.addedFrozen = true;
            } catch (RuntimeException ignored) {
                // Position pinning still holds the entity if the component write is rejected.
            }
        }
    }

    private static void clearMovementStates(Store<EntityStore> store, Ref<EntityStore> ref) {
        MovementStatesComponent component = store.getComponent(ref, MovementStatesComponent.getComponentType());
        if (component == null) return;
        MovementStates states = component.getMovementStates();
        if (states == null) return;
        states.walking = false;
        states.running = false;
        states.sprinting = false;
        states.jumping = false;
        states.idle = true;
        states.horizontalIdle = true;
    }

    private static Store<EntityStore> storeOf(Ref<EntityStore> ref) {
        if (ref == null) return null;
        try {
            return ref.getStore();
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    private static void runOnWorld(Ref<EntityStore> ref, Runnable action) {
        if (ref == null || action == null) return;
        Store<EntityStore> store = storeOf(ref);
        World world = store != null && store.getExternalData() != null
                ? store.getExternalData().getWorld() : null;
        if (world != null) {
            try {
                world.execute(action);
                return;
            } catch (RuntimeException | LinkageError ignored) {
                // World no longer accepting tasks: fall through to a guarded direct call.
            }
        }
        try {
            action.run();
        } catch (RuntimeException ignored) {
            // Cleanup must never throw out of a tick callback.
        }
    }
}
