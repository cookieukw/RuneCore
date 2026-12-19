package com.cookie.runecore.content;

import com.cookie.runecore.api.ActiveBuff;
import com.cookie.runecore.api.CastContext;
import com.cookie.runecore.api.EffectHelper;
import com.cookie.runecore.api.SpellArea;
import com.cookie.runecore.api.SpellAudio;
import com.cookie.runecore.api.SpellVisuals;
import com.cookie.runecore.api.StatHelper;
import com.cookie.runecore.systems.EffectTickSystem;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.joml.Vector3d;

import java.util.List;
import java.util.UUID;

/**
 * Persistent, server-owned totem deployments for {@code healing_totem} and {@code slowness_totem}.
 * <p>
 * The vanilla deploy projectiles depend on the native item/deployable interaction chain and
 * despawn after being launched through the grimoire CommandBuffer. These fields deploy directly
 * at the selected target location instead, pulse on the world tick system, filter friends/foes
 * through {@link SpellArea}, and expire cleanly after their duration (honoring support duration
 * and area attributes).
 */
public final class TotemEffects {

    public static final int DEFAULT_DURATION_TICKS = 200; // 10 seconds
    public static final int PULSE_INTERVAL_TICKS = 20;    // one pulse per second
    public static final double BASE_RADIUS = 5.0;
    public static final float HEAL_PER_PULSE = 2.0f;

    private TotemEffects() {}

    public static void healingTotem(CastContext ctx) {
        deploy(ctx, true);
    }

    public static void slownessTotem(CastContext ctx) {
        deploy(ctx, false);
    }

    static int durationTicks(CastContext ctx) {
        int ticks = DEFAULT_DURATION_TICKS;
        Object override = ctx.metadata.get("durationOverrideTicks");
        if (override instanceof Number number) ticks = number.intValue();
        Object multiplier = ctx.metadata.get("durationMultiplier");
        if (multiplier instanceof Number number && ticks > 0) {
            ticks = Math.round(ticks * number.floatValue());
        }
        return Math.max(1, ticks);
    }

    static double radius(CastContext ctx) {
        Object scale = ctx.metadata.get("aoeScale");
        double factor = scale instanceof Number number
                ? Math.max(0.25, Math.min(number.doubleValue(), 3.0)) : 1.0;
        return BASE_RADIUS * factor;
    }

    static String effectKey(boolean healing) {
        return healing ? "deploy_healing_totem" : "deploy_slowness_totem";
    }

    private static void deploy(CastContext ctx, boolean healing) {
        Ref<EntityStore> casterRef = sourceRef(ctx);
        Ref<EntityStore> targetRef = targetRef(ctx);
        Ref<EntityStore> locationRef = targetRef != null ? targetRef : casterRef;
        Ref<EntityStore> anchorRef = casterRef != null ? casterRef : targetRef;
        if (locationRef == null || anchorRef == null) return;
        Store<EntityStore> store = locationRef.getStore();
        World world = worldOf(store, ctx);
        if (store == null || world == null) return;

        int duration = durationTicks(ctx);
        double radius = radius(ctx);
        String ownerId = ctx.source != null && ctx.source.getUuid() != null
                ? ctx.source.getUuid().toString()
                : "entity_" + System.identityHashCode(anchorRef);

        world.execute(() -> {
            if (!locationRef.isValid() || !anchorRef.isValid()) return;
            Vector3d center = SpellVisuals.positionOf(locationRef, store);
            if (center == null) return;
            Vector3d fieldCenter = new Vector3d(center);
            String key = effectKey(healing);

            if (healing) {
                SpellVisuals.spawnParticleNow(store, "Totem_Heal_GroundSpawn", fieldCenter);
                SpellVisuals.spawnRingNow(store, fieldCenter, "Heal_Rays", radius * 0.45, 8);
                SpellAudio.play(store, "SFX_Deployable_Totem_Heal_Spawn", fieldCenter);
            } else {
                SpellVisuals.spawnParticleNow(store, "Totem_Slow_GroundSpawn", fieldCenter);
                SpellVisuals.spawnRingNow(store, fieldCenter, "Bubbles_Corrupted", radius * 0.45, 8);
                SpellAudio.play(store, "SFX_Deployable_Totem_Slowing_Spawn", fieldCenter);
            }
            pulse(ctx, casterRef, store, fieldCenter, radius, healing, 0);

            int[] pulse = {0};
            ActiveBuff buff = ActiveBuff.builder(ownerId, key, duration)
                    .interval(PULSE_INTERVAL_TICKS)
                    .onTick(ref -> {
                        Store<EntityStore> s = ref.getStore();
                        if (s == null) return;
                        pulse[0]++;
                        pulse(ctx, casterRef, s, fieldCenter, radius, healing, pulse[0]);
                    })
                    .onExpire(ref -> {
                        Store<EntityStore> s = ref.getStore();
                        if (s == null) return;
                        if (healing) {
                            SpellVisuals.spawnParticleNow(s, "Totem_Heal_Extra", fieldCenter);
                            SpellAudio.play(s, "SFX_Deployable_Totem_Heal_Despawn", fieldCenter);
                        } else {
                            SpellVisuals.spawnParticleNow(s, "Totem_Slow_Extra", fieldCenter);
                            SpellAudio.play(s, "SFX_Deployable_Totem_Slowing_Despawn", fieldCenter);
                        }
                    })
                    .build();
            EffectTickSystem.getInstance().applyBuff(buff, anchorRef);
        });
    }

    static void pulse(CastContext ctx, Ref<EntityStore> casterRef, Store<EntityStore> store,
                      Vector3d center, double radius, boolean healing, int pulseIndex) {
        if (store == null || center == null) return;
        if (healing) {
            SpellVisuals.spawnParticleNow(store, "Totem_Heal_Ground_Constant", center);
            SpellVisuals.spawnParticleNow(store, "Totem_Heal_AoE", center);
            SpellVisuals.spawnRingNow(store, center, "Heal_Rays", radius * 0.35, 6);
            SpellAudio.play(store, "SFX_Deployable_Totem_Heal_Effect_Local", center);
            List<Ref<EntityStore>> allies = SpellArea.alliesInSphere(
                    casterRef, center, radius, 12, store);
            float heal = (float) (HEAL_PER_PULSE * Math.max(0.05, ctx.power));
            for (Ref<EntityStore> ally : allies) {
                StatHelper.addHealth(ally, heal);
                EffectHelper.applyVisualEffect(ally, "RuneCore_HealingAura", 1.2f);
            }
        } else {
            SpellVisuals.spawnParticleNow(store, "Totem_Slow_Ground_Constant", center);
            SpellVisuals.spawnParticleNow(store, "Totem_Slow_SmokeFlat_Constant", center);
            SpellVisuals.spawnRingNow(store, center, "Bubbles_Corrupted", radius * 0.35, 6);
            SpellAudio.play(store, "SFX_Deployable_Totem_Slowing_Effect_Local", center);
            List<Ref<EntityStore>> enemies = SpellArea.enemiesInSphere(
                    casterRef, center, radius, 12, store);
            for (Ref<EntityStore> enemy : enemies) {
                EffectHelper.applyVisualEffect(enemy, "Slowness_Totem_Slow", 1.5f);
            }
        }
    }

    private static Ref<EntityStore> sourceRef(CastContext ctx) {
        if (ctx.source == null) return null;
        Ref<EntityStore> ref = ctx.source.getReference();
        return ref != null && ref.isValid() ? ref : null;
    }

    private static Ref<EntityStore> targetRef(CastContext ctx) {
        if (ctx.target instanceof Ref<?> raw && raw.isValid()) {
            @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
            return ref;
        }
        return null;
    }

    private static World worldOf(Store<EntityStore> store, CastContext ctx) {
        if (store != null && store.getExternalData() != null && store.getExternalData().getWorld() != null) {
            return store.getExternalData().getWorld();
        }
        return ctx.world;
    }
}
