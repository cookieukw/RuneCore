package com.cookie.runecore.api;

import java.util.function.Consumer;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import org.joml.Vector3d;
import com.hypixel.hytale.protocol.ClientCameraView;
import com.hypixel.hytale.protocol.MovementSettings;
import com.hypixel.hytale.protocol.ServerCameraSettings;
import org.joml.Vector2f;
import com.hypixel.hytale.protocol.packets.camera.SetServerCamera;
import com.hypixel.hytale.protocol.packets.player.UpdateMovementSettings;
import com.hypixel.hytale.server.core.asset.type.entityeffect.config.EntityEffect;
import com.hypixel.hytale.server.core.asset.type.entityeffect.config.OverlapBehavior;
import com.hypixel.hytale.server.core.entity.effect.EffectControllerComponent;
import com.hypixel.hytale.server.core.entity.entities.player.movement.MovementManager;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.ParticleUtil;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.cookie.runecore.systems.ui.RuneCoreHud;
import com.cookie.runecore.systems.ui.RuneCoreHudManager;

/**
 * Shared infrastructure and constants for all RuneCore effect helpers.
 * <p>
 * Package-private methods are accessible to sibling helpers in this package.
 * Public API: {@link #modifyMovement} and the {@link MovementModifier} interface.
 */
public final class EffectHelper {

    // ── Constants ─────────────────────────────────────────────────────────────

    public static final float DEFAULT_SPEED         = 5.5f;
    public static final float DEFAULT_JUMP_FORCE    = 8.0f;
    public static final float DEFAULT_MASS          = 1.0f;
    public static final float DEFAULT_DRAG          = 0.05f;
    public static final float DEFAULT_AIR_DRAG_MAX  = 0.08f;

    private EffectHelper() {}

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Queues a movement settings modification on the world thread and syncs to client.
     */
    public static void modifyMovement(Ref<EntityStore> ref, MovementModifier modifier) {
        if (ref == null) return;
        Store<EntityStore> store = ref.getStore();
        if (store == null) return;
        World world = store.getExternalData().getWorld();
        if (world == null) return;

        world.execute(() -> {
            if (!ref.isValid()) return;
            MovementManager mm = (MovementManager) store.getComponent(ref, MovementManager.getComponentType());
            if (mm == null) return;
            MovementSettings settings = mm.getSettings();
            if (settings == null) return;
            modifier.apply(settings);
            syncSettings(store, ref, settings);
        });
    }

    /**
     * Applies a native world-visible entity effect (particles, model swap — whatever the asset
     * itself defines) to any entity, player or not.
     * <p>
     * {@link com.cookie.runecore.api.StatusEffectHelper}'s per-status helpers (bleeding, burn,
     * etc.) only toggle a HUD icon on the target's own screen via {@link #updateHud}, which
     * requires the target to be a connected player with a {@link PlayerRef} — silently a no-op
     * on anything else. This is the other half those helpers lean on internally when cast through
     * {@link com.cookie.runecore.api.RuneEffect#execute}: the actual native effect application,
     * with no player requirement, for callers that just want a cosmetic marker on an arbitrary ref
     * (an NPC, say) without going through the full RuneEffect (and its buff/damage) machinery.
     *
     * @param effectId        entity effect asset id; tried as-is, then with a {@code runecore:} prefix
     * @param durationSeconds how long the effect lasts before the engine clears it on its own —
     *                        call {@link #removeVisualEffect} to clear it sooner
     */
    public static void applyVisualEffect(Ref<EntityStore> ref, String effectId, float durationSeconds) {
        if (ref == null || effectId == null) return;
        Store<EntityStore> store = ref.getStore();
        if (store == null) return;
        World world = store.getExternalData().getWorld();
        if (world == null) return;

        world.execute(() -> {
            if (!ref.isValid()) return;

            EntityEffect nativeEffect = EntityEffect.getAssetMap().getAsset(effectId);
            int index = EntityEffect.getAssetMap().getIndex(effectId);
            if (nativeEffect == null || index < 0) {
                String namespaced = "runecore:" + effectId;
                nativeEffect = EntityEffect.getAssetMap().getAsset(namespaced);
                index = EntityEffect.getAssetMap().getIndex(namespaced);
            }
            if (nativeEffect == null || index < 0) return;

            EffectControllerComponent controller = store.getComponent(ref, EffectControllerComponent.getComponentType());
            if (controller == null) {
                controller = new EffectControllerComponent();
                store.putComponent(ref, EffectControllerComponent.getComponentType(), controller);
            }
            controller.addEffect(ref, index, nativeEffect, durationSeconds, OverlapBehavior.OVERWRITE, store);
        });
    }

    /** Removes an effect applied with {@link #applyVisualEffect}, before its duration runs out. */
    public static void removeVisualEffect(Ref<EntityStore> ref, String effectId) {
        if (ref == null || effectId == null) return;
        Store<EntityStore> store = ref.getStore();
        if (store == null) return;
        World world = store.getExternalData().getWorld();
        if (world == null) return;

        world.execute(() -> {
            if (!ref.isValid()) return;
            EffectControllerComponent controller = store.getComponent(ref, EffectControllerComponent.getComponentType());
            if (controller == null) return;

            int index = EntityEffect.getAssetMap().getIndex(effectId);
            if (index < 0) index = EntityEffect.getAssetMap().getIndex("runecore:" + effectId);
            if (index < 0) return;
            controller.removeEffect(ref, index, store);
        });
    }

    /**
     * Helper to execute logic on the world thread safely.
     */
    public static void worldExecute(Ref<EntityStore> ref, Runnable action) {
        if (ref == null) return;
        Store<EntityStore> store = ref.getStore();
        if (store == null) return;
        World world = store.getExternalData().getWorld();
        if (world != null) {
            world.execute(() -> {
                if (ref.isValid()) action.run();
            });
        }
    }

    @FunctionalInterface
    public interface MovementModifier {
        void apply(MovementSettings settings);
    }

    // ── Package-private utilities ─────────────────────────────────────────────

    static void syncSettings(Store<EntityStore> store, Ref<EntityStore> ref, MovementSettings settings) {
        PlayerRef pr = (PlayerRef) store.getComponent(ref, PlayerRef.getComponentType());
        if (pr != null && pr.getPacketHandler() != null) {
            pr.getPacketHandler().write(new UpdateMovementSettings(settings));
        }
    }

    /** Updates only the custom HUD; does not apply an effect or change gameplay stats. */
    public static void updateHud(Ref<EntityStore> ref, Consumer<RuneCoreHud> action) {
        if (ref == null || !ref.isValid() || action == null) return;
        Store<EntityStore> store = ref.getStore();
        if (store == null) return;
        PlayerRef pr = (PlayerRef) store.getComponent(ref, PlayerRef.getComponentType());
        RuneCoreHudManager manager = RuneCoreHudManager.get();
        if (pr != null && manager != null) {
            RuneCoreHud hud = manager.getHud(pr.getUuid());
            if (hud != null) action.accept(hud);
        }
    }

    static void spawnParticleEffect(Ref<EntityStore> ref, String particleId) {
        spawnParticleEffect(ref, particleId, 0, 0, 0);
    }

    /** Spawns a particle effect with a relative offset from the entity's position. */
    static void spawnParticleEffect(Ref<EntityStore> ref, String particleId, double offsetX, double offsetY, double offsetZ) {
        if (ref == null || !ref.isValid()) return;
        
        Store<EntityStore> store = ref.getStore();
        if (store == null) return;

        Vector3d pos;

        try {
            // Re-validate inside the try block to avoid race conditions
            if (!ref.isValid()) return;

            TransformComponent transform = store.getComponent(ref, TransformComponent.getComponentType());
            if (transform == null) return;
            pos = transform.getPosition();

            // Removed here: a leftover MovementManager lookup feeding an empty `if` body that
            // tested `Math.abs(pos.y - 83.0) < 1.0` — a hardcoded world height from a bug that
            // was being chased at the time. It did nothing but cost a component lookup per
            // particle spawn.
        } catch (RuntimeException e) {
            // The entity can be invalidated between the check and the read.
            return;
        }

        if (pos != null) {
            Vector3d finalPos = new Vector3d(pos.x + offsetX, pos.y + offsetY, pos.z + offsetZ);
            try {
                ParticleUtil.spawnParticleEffect(particleId, finalPos, store);
            } catch (Throwable ignored) {
                // Ignore API signature mismatch on particle utility
            }
        }
    }

    /** Looks up an EntityEffect asset index, with automatic {@code runecore:} namespace fallback. */
    static int getEffectIndex(String id) {
        int index = EntityEffect.getAssetMap().getIndex(id);
        if (index < 0) index = EntityEffect.getAssetMap().getIndex("runecore:" + id);
        return index;
    }

    static void sendCameraLock(PlayerRef playerRef, boolean locked) {
        if (playerRef == null || playerRef.getPacketHandler() == null) return;
        if (!locked) {
            // Native reset (CameraManager.resetCamera): Custom/false/null returns camera control to
            // the client's chosen perspective. Sending FirstPerson/false leaves a third-person
            // player stuck in first person with their own model hidden.
            playerRef.getPacketHandler().write(
                    new SetServerCamera(ClientCameraView.Custom, false, null));
            return;
        }
        ServerCameraSettings settings = new ServerCameraSettings();
        settings.lookMultiplier = new Vector2f(0.0f, 0.0f);
        playerRef.getPacketHandler().write(
                new SetServerCamera(ClientCameraView.FirstPerson, true, settings));
    }
}
