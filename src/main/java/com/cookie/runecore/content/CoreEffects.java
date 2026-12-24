package com.cookie.runecore.content;

import com.cookie.runecore.api.ActiveBuff;
import com.cookie.runecore.api.CastContext;
import com.cookie.runecore.api.EffectHelper;
import com.cookie.runecore.api.MobilityLock;
import com.cookie.runecore.api.MovementHelper;
import com.cookie.runecore.api.RuneEffect;
import com.cookie.runecore.systems.InvisibilityManager;
import com.cookie.runecore.systems.PlayerModelGuard;
import com.cookie.runecore.api.SpellArea;
import com.cookie.runecore.api.SpellAudio;
import com.cookie.runecore.api.SpellVisuals;
import com.cookie.runecore.api.StatHelper;
import com.cookie.runecore.api.StatusEffectHelper;
import com.cookie.runecore.api.VisualEffectHelper;
import com.cookie.runecore.system.RuneCore;
import com.cookie.runecore.systems.EffectTickSystem;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.asset.type.entityeffect.config.EntityEffect;
import com.hypixel.hytale.server.core.entity.effect.EffectControllerComponent;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.projectile.ProjectileModule;
import com.hypixel.hytale.server.core.modules.projectile.config.ProjectileConfig;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.TargetUtil;
import org.joml.Vector3d;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;

public class CoreEffects {

    private static final Logger LOG = Logger.getLogger("RuneCore");

    /**
     * Spawns a native Hytale projectile from the caster using the command buffer supplied by
     * the grimoire interaction. Returns false when called outside an interaction (for example
     * via MagicListener on another mod's spellbook), so callers can fall back to direct effects.
     */
    @SuppressWarnings("unchecked")
    private static boolean launchProjectile(CastContext ctx, String configId) {
        if (ctx.source == null) return false;
        Ref<EntityStore> casterRef = ctx.source.getReference();
        if (casterRef == null || !casterRef.isValid()) return false;

        Object rawBuffer = ctx.metadata.get("commandBuffer");
        if (!(rawBuffer instanceof CommandBuffer<?>)) return false;
        CommandBuffer<EntityStore> commandBuffer = (CommandBuffer<EntityStore>) rawBuffer;

        ProjectileConfig config = ProjectileConfig.getAssetMap().getAsset(configId);
        if (config == null) {
            config = ProjectileConfig.getAssetMap().getAsset("runecore:" + configId);
        }
        if (config == null) {
            config = ProjectileConfig.getAssetMap().getAsset(configId.toLowerCase(java.util.Locale.ROOT));
        }
        if (config == null) {
            LOG.warning("[RuneCore] Projectile config not found: " + configId);
            return false;
        }

        try {
            Transform look = TargetUtil.getLook(casterRef, commandBuffer);
            Vector3d position = new Vector3d(look.getPosition());
            Vector3d direction = new Vector3d(look.getDirection());
            if (direction.lengthSquared() < 1.0e-6) return false;
            direction.normalize();
            Ref<EntityStore> projectileRef = ProjectileModule.get().spawnProjectile(
                    casterRef, commandBuffer, config, position, direction);
            trackDemoEntity(ctx, projectileRef);
            if ("RuneCore_Fireball".equals(configId)) {
                PlayerModelGuard.watch(casterRef, "Fireball");
                LOG.info("[RuneCore] Launched RuneCore_Fireball for "
                        + (ctx.source != null ? ctx.source.getUuid() : "?")
                        + " at " + position.x + "," + position.y + "," + position.z);
            }
            return true;
        } catch (RuntimeException e) {
            LOG.warning("[RuneCore] Failed to launch projectile '" + configId + "': " + e.getMessage());
            return false;
        }
    }

    /**
     * Lets a grimoire demo own entities spawned from its temporary free casts so they can be
     * cleaned up on stop/finish/logout or immediately when the demo has already ended.
     */
    static void trackDemoEntity(CastContext ctx, Ref<EntityStore> entityRef) {
        if (ctx == null || entityRef == null) return;
        Object sink = ctx.metadata.get("demoEntitySink");
        if (sink instanceof java.util.function.Consumer<?> consumer) {
            try {
                @SuppressWarnings("unchecked")
                java.util.function.Consumer<Ref<EntityStore>> typed =
                        (java.util.function.Consumer<Ref<EntityStore>>) consumer;
                typed.accept(entityRef);
            } catch (RuntimeException ignored) {
                // Demo bookkeeping must never abort the spell.
            }
        }
    }

    private static void fallbackEffects(CastContext ctx, String... effectIds) {
        RuneCore core = RuneCore.get();
        for (String effectId : effectIds) {
            RuneEffect effect = core.getEffect(effectId);
            if (effect != null) effect.execute(ctx);
        }
    }

    private static final String[] HARMFUL_EFFECT_IDS = {
            "Poison", "Poison_T1", "Poison_T2", "Poison_T3",
            "Burn", "Lava_Burn", "Flame_Staff_Burn",
            "Freeze", "Frozen", "Root", "RuneCore_Rooted", "Electrified", "Slow", "Stun", "Hazard_Electric_Stun",
            "Vulnerable", "Weakness", "Decay", "Wither", "Rend", "Bleeding", "Nausea", "Mining_Fatigue",
            "RuneCore_Corruption", "RuneCore_Mark", "RuneCore_Windstrike"
    };

    private static final String[] HARMFUL_BUFF_IDS = {
            "poison", "decay", "burn", "bleeding", "nausea", "blindness", "mining_fatigue",
            "frozen", "slowness", "weakness", "rooted", "electrified",
            "spore_blight", "lightning_shock", "ice_lance", "frost_chill",
            "wind_blade", "corruption_orb", "vulnerable_mark"
    };

    private static void cleanseHarmfulEffects(Ref<EntityStore> ref) {
        if (ref == null || !ref.isValid()) return;
        Store<EntityStore> store = ref.getStore();
        if (store == null) return;
        World world = store.getExternalData() != null ? store.getExternalData().getWorld() : null;
        if (world == null) return;

        world.execute(() -> {
            if (!ref.isValid()) return;
            EffectControllerComponent controller = store.getComponent(ref, EffectControllerComponent.getComponentType());
            if (controller == null) return;
            for (String effectId : HARMFUL_EFFECT_IDS) {
                int index = EntityEffect.getAssetMap().getIndex(effectId);
                if (index < 0) index = EntityEffect.getAssetMap().getIndex("runecore:" + effectId);
                if (index >= 0 && controller.hasEffect(index)) {
                    controller.removeEffect(ref, index, store);
                }
            }
        });
    }

    public static String getPlayerUuid(CastContext ctx) {
        if (ctx.target instanceof Ref<?> raw && raw.isValid()) {
            @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
            var store = ref.getStore();
            if (store != null) {
                PlayerRef pRef = store.getComponent(ref, PlayerRef.getComponentType());
                if (pRef != null && pRef.getUuid() != null) {
                    return pRef.getUuid().toString();
                }
            }
            return "entity_" + System.identityHashCode(raw);
        }
        if (ctx.source != null && ctx.source.getUuid() != null) {
            return ctx.source.getUuid().toString();
        }
        return ctx.target != null ? ctx.target.toString() : UUID.randomUUID().toString();
    }

    public static void init() {
        RuneCore core = RuneCore.get();

        core.registerEffect(new RuneEffect("speed", 1200)
            .withAsset("Speed")
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                return ActiveBuff.builder(uid, "speed", 1200)
                    .build();
            })
        );

        core.registerEffect(new RuneEffect("slowness", 600)
            .withAsset("Slowness")
            .withAction(ctx -> {
                if (ctx.target instanceof Ref<?> raw) {
                    @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
                    MovementHelper.applySlowness(ref);
                }
            })
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                return ActiveBuff.builder(uid, "slowness", 600)
                    .onExpire(ref -> MovementHelper.revertSlowness(ref))
                    .build();
            })
        );

        core.registerEffect(new RuneEffect("haste", 1200)
            .withAsset("Haste")
            .withAction(ctx -> {
                if (ctx.target instanceof Ref<?> raw) {
                    @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
                    // RuneEffect applies the native asset once; this hook only mirrors its HUD.
                    EffectHelper.worldExecute(ref, () -> EffectHelper.updateHud(ref, hud -> hud.setHaste(true)));
                }
            })
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                return ActiveBuff.builder(uid, "haste", 1200)
                    .onExpire(ref -> StatusEffectHelper.revertHaste(ref))
                    .build();
            })
        );

        core.registerEffect(new RuneEffect("mining_fatigue", 1200)
            .withAsset("Mining_Fatigue")
            .withAction(ctx -> {
                if (ctx.target instanceof Ref<?> raw) {
                    @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
                    EffectHelper.worldExecute(ref, () -> EffectHelper.updateHud(ref, hud -> hud.setMiningFatigue(true)));
                }
            })
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                return ActiveBuff.builder(uid, "mining_fatigue", 1200)
                    .onExpire(ref -> StatusEffectHelper.revertMiningFatigue(ref))
                    .build();
            })
        );

        core.registerEffect(new RuneEffect("jump_boost", 1200)
            .withAsset("Jump_Boost")
            .withAction(ctx -> {
                if (ctx.target instanceof Ref<?> raw) {
                    @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
                    MovementHelper.applyJumpBoost(ref);
                }
            })
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                return ActiveBuff.builder(uid, "jump_boost", 1200)
                    .onExpire(ref -> MovementHelper.revertJumpBoost(ref))
                    .build();
            })
        );

        core.registerEffect(new RuneEffect("high_jump", 600)
            .withAsset("High_Jump")
            .withAction(ctx -> {
                if (ctx.target instanceof Ref<?> raw) {
                    @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
                    MovementHelper.applyHighJump(ref);
                }
            })
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                return ActiveBuff.builder(uid, "high_jump", 600)
                    .onExpire(ref -> MovementHelper.revertHighJump(ref))
                    .build();
            })
        );

        core.registerEffect(new RuneEffect("slow_falling", 1200)
            .withAsset("Slow_Falling")
            .withAction(ctx -> {
                if (ctx.target instanceof Ref<?> raw) {
                    @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
                    MovementHelper.applySlowFalling(ref);
                }
            })
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                return ActiveBuff.builder(uid, "slow_falling", 1200)
                    .onExpire(ref -> MovementHelper.revertSlowFalling(ref))
                    .build();
            })
        );

        core.registerEffect(new RuneEffect("levitation", 60)
            .withAsset("Levitation")
            .withAction(ctx -> {
                if (ctx.target instanceof Ref<?> raw) {
                    @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
                    MovementHelper.applyLevitation(ref);
                }
            })
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                return ActiveBuff.builder(uid, "levitation", 60)
                    .interval(1)
                    .onTick(ref -> MovementHelper.onLevitationTick(ref))
                    .onExpire(ref -> MovementHelper.revertLevitation(ref))
                    .build();
            })
        );

        core.registerEffect(new RuneEffect("regeneration", 400)
            .withAsset("Regeneration")
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                float healPerTick = (float) (2.0 * ctx.power);
                return ActiveBuff.builder(uid, "regeneration", 400)
                    .interval(20)
                    .onTick(ref -> StatHelper.addHealth(ref, healPerTick))
                    .build();
            })
        );

        core.registerEffect(new RuneEffect("poison", 400)
            .withAsset("Poison")
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                return ActiveBuff.builder(uid, "poison", 400)
                    .interval(25)
                    .onTick(ref -> StatHelper.subtractHealth(ref, 1.0f))
                    .build();
            })
        );

        core.registerEffect(new RuneEffect("decay", 400)
            .withAsset("Decay")
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                return ActiveBuff.builder(uid, "decay", 400)
                    .interval(40)
                    .onTick(ref -> StatHelper.subtractHealth(ref, 1.0f))
                    .build();
            })
        );

        core.registerEffect(new RuneEffect("burn", 200)
            .withAsset("Burn")
            .withAction(ctx -> {
                if (ctx.target instanceof Ref<?> raw) {
                    @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
                    StatusEffectHelper.applyBurn(ref);
                }
            })
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                return ActiveBuff.builder(uid, "burn", 200)
                    .interval(20)
                    .onTick(ref -> {
                        StatHelper.subtractHealth(ref, 1.0f);
                        StatusEffectHelper.onBurnTick(ref);
                    })
                    .onExpire(ref -> StatusEffectHelper.revertBurn(ref))
                    .build();
            })
        );

        core.registerEffect(new RuneEffect("nausea", 200)
            .withAsset("Nausea")
            .withAction(ctx -> {
                if (ctx.target instanceof Ref<?> raw) {
                    @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
                    StatusEffectHelper.applyNausea(ref);
                }
            })
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                float[] time = {0.0f};
                return ActiveBuff.builder(uid, "nausea", 200)
                    .interval(1)
                    .onTick(ref -> {
                        time[0] += 1.0f;
                        StatusEffectHelper.onNauseaTick(ref, time[0]);
                    })
                    .onExpire(ref -> StatusEffectHelper.revertNausea(ref))
                    .build();
            })
        );

        core.registerEffect(new RuneEffect("bleeding", 300)
            .withAsset("Bleeding")
            .withAction(ctx -> {
                if (ctx.target instanceof Ref<?> raw) {
                    @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
                    StatusEffectHelper.applyBleeding(ref);
                }
            })
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                return ActiveBuff.builder(uid, "bleeding", 300)
                    .interval(20)
                    .onTick(ref -> {
                        StatHelper.subtractHealth(ref, 1.0f);
                        StatusEffectHelper.onBleedingTick(ref);
                    })
                    .onExpire(ref -> StatusEffectHelper.revertBleeding(ref))
                    .build();
            })
        );

        core.registerEffect(new RuneEffect("frozen", 600)
            .withAsset("Frozen")
            .withAction(ctx -> {
                if (ctx.target instanceof Ref<?> raw) {
                    @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
                    MovementHelper.applyFrozen(ref);
                }
            })
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                return ActiveBuff.builder(uid, "frozen", 600)
                    .interval(1)
                    .onTick(ref -> MovementHelper.onFrozenTick(ref))
                    .onExpire(ref -> MovementHelper.revertFrozen(ref))
                    .build();
            })
        );

        core.registerEffect(new RuneEffect("instant_health", true, 0, ctx -> {
            if (ctx.target instanceof Ref<?> raw) {
                @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
                StatHelper.addHealth(ref, (float) (12.0 * ctx.power));
            }
        }));

        core.registerEffect(new RuneEffect("instant_damage", true, 0, ctx -> {
            if (ctx.target instanceof Ref<?> raw) {
                @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
                StatHelper.subtractHealth(ref, (float) (6.0 * ctx.power));
            }
        }).withAsset("InstantDamage"));

        core.registerEffect(new RuneEffect("damage_fire_instant", true, 0, ctx -> {
            if (ctx.target instanceof Ref<?> raw) {
                @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
                StatHelper.subtractHealth(ref, (float) (10.0 * ctx.power));
            }
        }).withAsset("DamageFireInstant"));

        core.registerEffect(new RuneEffect("invisibility", "Invisibility", 1200)
            .withAction(ctx -> {
                if (ctx.target instanceof Ref<?> raw) {
                    @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
                    StatusEffectHelper.applyInvisibility(ref);
                }
            })
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                return ActiveBuff.builder(uid, "invisibility", 1200)
                    // Keyed on the UUID captured here, not on the Ref: the entity may already
                    // be gone by the time this runs (death, disconnect), and revert has to work
                    // anyway or the player stays hidden in everyone else's client.
                    .onExpire(ref -> {
                        InvisibilityManager manager = InvisibilityManager.get();
                        if (manager == null || uid == null) return;
                        try {
                            manager.show(UUID.fromString(uid));
                        } catch (IllegalArgumentException malformed) {
                            // uid did not come from a player; nothing to reveal.
                        }
                    })
                    .build();
            })
        );

        core.registerEffect(new RuneEffect("glowing", 1200)
            .withAsset("Glowing")
            .withAction(ctx -> {
                if (ctx.target instanceof Ref<?> raw) {
                    @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
                    VisualEffectHelper.applyGlowing(ref);
                }
            })
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                return ActiveBuff.builder(uid, "glowing", 1200)
                    .onExpire(ref -> VisualEffectHelper.revertGlowing(ref))
                    .build();
            })
        );

        core.registerEffect(new RuneEffect("blindness", 200)
            .withAsset("Blindness")
            .withAction(ctx -> {
                if (ctx.target instanceof Ref<?> raw) {
                    @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
                    VisualEffectHelper.applyBlindness(ref);
                }
            })
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                return ActiveBuff.builder(uid, "blindness", 200)
                    .onExpire(ref -> VisualEffectHelper.revertBlindness(ref))
                    .build();
            })
        );

        
        core.registerEffect(new RuneEffect("night_vision", 1200)
        .withAsset("NightVision")
            .withAction(ctx -> {
                if (ctx.target instanceof Ref<?> raw) {
                    @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
                    VisualEffectHelper.applyNightVision(ref);
                }
            })
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                return ActiveBuff.builder(uid, "night_vision", 1200)
                    .onExpire(ref -> VisualEffectHelper.revertNightVision(ref))
                    .build();
            })
        );

        core.registerEffect(new RuneEffect("water_breathing", 1200)
            .withAsset("WaterBreathing")
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                return ActiveBuff.builder(uid, "water_breathing", 1200)
                    .interval(10)
                    .onTick(ref -> StatusEffectHelper.onWaterBreathingTick(ref))
                    .build();
            })
        );

        core.registerEffect(new RuneEffect("fire_resistance", 1200)
            .withAsset("FireResistance")
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                return ActiveBuff.builder(uid, "fire_resistance", 1200).build();
            })
        );

        core.registerEffect(new RuneEffect("resistance", 1200)
            .withAsset("Resistance")
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                return ActiveBuff.builder(uid, "resistance", 1200)
                    .onExpire(ref -> StatusEffectHelper.revertResistance(ref))
                    .build();
            })
        );

        core.registerEffect(new RuneEffect("strength", 1200)
            .withAsset("Strength")
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                return ActiveBuff.builder(uid, "strength", 1200)
                    .onExpire(ref -> StatusEffectHelper.revertStrength(ref))
                    .build();
            })
        );

        core.registerEffect(new RuneEffect("weakness", 600)
            .withAsset("Weakness")
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                return ActiveBuff.builder(uid, "weakness", 600)
                    .onExpire(ref -> StatusEffectHelper.revertWeakness(ref))
                    .build();
            })
        );

        // ── Grimoire expansion: native status effects (roots, spores, shock, frost, wind,
        // corruption, healing and vulnerability). Visuals come from Hytale's entity effect
        // assets (or the small RuneCore_* helpers), while RuneCore owns the duration override.

        core.registerEffect(new RuneEffect("rooted", 100)
            .withAsset("RuneCore_Rooted")
            .withAction(ctx -> {
                if (ctx.target instanceof Ref<?> raw) {
                    @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
                    MobilityLock.root(ref, "rooted", effectTicks(ctx, 100));
                }
            })
        );

        core.registerEffect(new RuneEffect("spore_blight", 160)
            .withAsset("RuneCore_SporeBlight")
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                float tickDamage = (float) (1.5 * ctx.power);
                int[] tickCounter = {0};
                return ActiveBuff.builder(uid, "spore_blight", 160)
                    .interval(20)
                    .onTick(ref -> {
                        StatHelper.subtractHealth(ref, tickDamage);
                        Store<EntityStore> store = ref.getStore();
                        if (store != null) {
                            Vector3d pos = SpellVisuals.positionOf(ref, store);
                            if (pos != null) {
                                int[] tick = {tickCounter[0]++};
                                SpellArt.tick("toxic_spores", store, pos, tick[0]);
                            }
                        }
                    })
                    .build();
            })
        );

        core.registerEffect(new RuneEffect("lightning_shock", 60)
            .withAsset("Hazard_Electric_Stun")
            .withAction(ctx -> {
                if (ctx.target instanceof Ref<?> raw) {
                    @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
                    StatHelper.subtractHealth(ref, (float) (14.0 * ctx.power));
                    applyElectrified(ref, ctx.power, effectTicks(ctx, 80));
                    MobilityLock.stun(ref, "lightning_shock", effectTicks(ctx, 60));
                }
            })
        );

        core.registerEffect(new RuneEffect("ice_lance", 60)
            .withAsset("Freeze")
            .withAction(ctx -> {
                if (ctx.target instanceof Ref<?> raw) {
                    @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
                    StatHelper.subtractHealth(ref, (float) (10.0 * ctx.power));
                }
            })
        );

        core.registerEffect(new RuneEffect("frost_chill", 120)
            .withAsset("Ability_Frost_Slow")
        );

        core.registerEffect(new RuneEffect("wind_blade", 40)
            .withAsset("RuneCore_Windstrike")
            .withAction(ctx -> {
                if (ctx.target instanceof Ref<?> raw) {
                    @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
                    StatHelper.subtractHealth(ref, (float) (8.0 * ctx.power));
                }
            })
        );

        core.registerEffect(new RuneEffect("corruption_orb", 160)
            .withAsset("RuneCore_Corruption")
            .withAction(ctx -> {
                if (ctx.target instanceof Ref<?> raw) {
                    @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
                    StatHelper.subtractHealth(ref, (float) (6.0 * ctx.power));
                }
            })
        );

        // Projectile launchers used by the RuneCore_Grimoire native interaction. Each one falls
        // back to its direct status effects if cast outside an interaction command buffer.
        core.registerEffect(new RuneEffect("launch_fireball", true, 0, ctx -> {
            if (!launchProjectile(ctx, "RuneCore_Fireball")) {
                fallbackEffects(ctx, "damage_fire_instant", "burn");
            }
        }));

        core.registerEffect(new RuneEffect("launch_toxic_bolt", true, 0, ctx -> {
            if (!launchProjectile(ctx, "RuneCore_Toxic_Bolt")) {
                fallbackEffects(ctx, "poison");
            }
        }));

        core.registerEffect(new RuneEffect("launch_frost_bolt", true, 0, ctx -> {
            if (!launchProjectile(ctx, "RuneCore_Frost_Bolt")) {
                fallbackEffects(ctx, "instant_damage", "slowness", "frozen");
            }
        }));

        core.registerEffect(new RuneEffect("launch_ice_lance", true, 0, ctx -> {
            if (!launchProjectile(ctx, "RuneCore_Ice_Lance")) {
                fallbackEffects(ctx, "ice_lance", "frost_chill");
            }
        }));

        core.registerEffect(new RuneEffect("launch_wind_blade", true, 0, ctx -> {
            if (!launchProjectile(ctx, "RuneCore_Wind_Blade")) {
                fallbackEffects(ctx, "wind_blade", "weakness");
            }
        }));

        core.registerEffect(new RuneEffect("launch_corruption_orb", true, 0, ctx -> {
            if (!launchProjectile(ctx, "RuneCore_Corruption_Orb")) {
                fallbackEffects(ctx, "corruption_orb");
            }
        }));

        // Persistent server-owned totem deployments (do not depend on vanilla deploy-item chain).
        core.registerEffect(new RuneEffect("deploy_healing_totem", true, 0, TotemEffects::healingTotem));
        core.registerEffect(new RuneEffect("deploy_slowness_totem", true, 0, TotemEffects::slownessTotem));

        // Second wave: chain lightning, frost nova and purify.
        core.registerEffect(new RuneEffect("chain_lightning_jump", true, 0, ctx -> {
            if (!(ctx.target instanceof Ref<?> rawTarget)) return;
            @SuppressWarnings("unchecked") Ref<EntityStore> primaryTarget = (Ref<EntityStore>) rawTarget;
            Ref<EntityStore> casterRef = ctx.source != null ? ctx.source.getReference() : null;
            if (!primaryTarget.isValid()) return;
            Store<EntityStore> store = primaryTarget.getStore();
            if (store == null) return;
            World world = store.getExternalData() != null ? store.getExternalData().getWorld() : ctx.world;
            if (world == null) return;
            float damage = (float) (9.0 * ctx.power);
            float durationMultiplier = ctx.metadata.get("durationMultiplier") instanceof Number number
                    ? Math.max(0.05f, number.floatValue()) : 1f;
            int stunTicks = Math.max(1, Math.round(50f * durationMultiplier));
            int electrifiedTicks = Math.max(1, Math.round(80f * durationMultiplier));

            world.execute(() -> {
                if (!primaryTarget.isValid()) return;
                Vector3d from = SpellVisuals.positionOf(primaryTarget, store);
                if (from == null) return;
                Set<Ref<EntityStore>> excluded = new HashSet<>();
                excluded.add(primaryTarget);
                List<Ref<EntityStore>> jumps = SpellArea.enemiesInSphere(
                        casterRef, from, 6.5, 3, store, excluded);
                List<Vector3d> jumpPositions = new java.util.ArrayList<>();
                for (Ref<EntityStore> ref : jumps) {
                    Vector3d targetPos = SpellVisuals.positionOf(ref, store);
                    if (targetPos != null) jumpPositions.add(targetPos);
                }
                Vector3d casterPos = SpellVisuals.positionOf(casterRef, store);
                List<SpellVisuals.ArcPath> arcs = SpellVisuals.planChainArcs(casterPos, from, jumpPositions);
                for (SpellVisuals.ArcPath arc : arcs) {
                    List<Vector3d> points = SpellVisuals.sampleArcPoints(arc.from(), arc.to(), 0.55);
                    for (int i = 0; i < points.size(); i++) {
                        Vector3d point = points.get(i);
                        SpellVisuals.spawnParticleNow(store, "Lightning", point);
                        if (arc.jump() && i % 2 == 0) {
                            SpellVisuals.spawnParticleNow(store, "Dungeon_Goblin_Void_Glow", point);
                        }
                    }
                    SpellVisuals.spawnParticleNow(store, "Magic_Hit", arc.to());
                }
                SpellAudio.play(store, "SFX_Emit_Goblin_Electric_Fence_Zap", from);
                if (!jumps.isEmpty()) {
                    SpellAudio.play(store, "SFX_Emit_Dungeon_Goblin_Void_Strike", from);
                    for (Vector3d jumpPos : jumpPositions) {
                        SpellAudio.play(store, "SFX_Emit_Goblin_Electric_Sparks", jumpPos);
                    }
                }
                for (Ref<EntityStore> ref : jumps) {
                    if (!ref.isValid()) continue;
                    StatHelper.subtractHealth(ref, damage);
                    applyElectrified(ref, ctx.power, electrifiedTicks);
                    MobilityLock.stun(ref, "chain_lightning", stunTicks);
                    EffectHelper.applyVisualEffect(ref, "Hazard_Electric_Stun", stunTicks / 20.0f);
                }
            });
        }));

        core.registerEffect(new RuneEffect("frost_nova", 20)
            .withAsset("RuneCore_FrostNova")
            .withAction(ctx -> {
                if (!(ctx.target instanceof Ref<?> raw)) return;
                @SuppressWarnings("unchecked") Ref<EntityStore> casterRef = (Ref<EntityStore>) raw;
                if (!casterRef.isValid()) return;
                Store<EntityStore> store = casterRef.getStore();
                if (store == null) return;
                World world = store.getExternalData() != null ? store.getExternalData().getWorld() : ctx.world;
                if (world == null) return;
                double scale = ctx.metadata.get("aoeScale") instanceof Number number
                        ? number.doubleValue() : 1.0;
                double radius = 5.0 * Math.max(0.25, Math.min(scale, 3.0));
                float damage = (float) (6.0 * ctx.power);

                world.execute(() -> {
                    if (!casterRef.isValid()) return;
                    Vector3d center = SpellVisuals.positionOf(casterRef, store);
                    if (center == null) return;
                    SpellVisuals.spawnRingNow(store, center, "Ability_Ice_Explosion", radius, 10);
                    for (Ref<EntityStore> ref : SpellArea.enemiesInSphere(
                            casterRef, center, radius, 12, store)) {
                        StatHelper.subtractHealth(ref, damage);
                        EffectHelper.applyVisualEffect(ref, "Ability_Frost_Freeze", 2.0f);
                        EffectHelper.applyVisualEffect(ref, "Ability_Frost_Slow", 5.0f);
                    }
                });
            })
        );

        core.registerEffect(new RuneEffect("purify", 20)
            .withAsset("RuneCore_Purify")
            .withAction(ctx -> {
                if (!(ctx.target instanceof Ref<?> raw)) return;
                @SuppressWarnings("unchecked") Ref<EntityStore> ref = (Ref<EntityStore>) raw;
                String uid = getPlayerUuid(ctx);
                EffectTickSystem tickSystem = EffectTickSystem.getInstance();
                for (String buffId : HARMFUL_BUFF_IDS) {
                    tickSystem.cancelBuff(uid, buffId);
                }
                cleanseHarmfulEffects(ref);
                MobilityLock.releaseAll(ref);
                StatHelper.addHealth(ref, (float) (8.0 * ctx.power));
            })
        );

        core.registerEffect(new RuneEffect("healing_aura", 200)
            .withAsset("RuneCore_HealingAura")
            .withBuff(ctx -> {
                String uid = getPlayerUuid(ctx);
                float healPerTick = (float) (2.5 * ctx.power);
                int[] tickCounter = {0};
                return ActiveBuff.builder(uid, "healing_aura", 200)
                    .interval(20)
                    .onTick(ref -> {
                        StatHelper.addHealth(ref, healPerTick);
                        Store<EntityStore> store = ref.getStore();
                        if (store != null) {
                            Vector3d pos = SpellVisuals.positionOf(ref, store);
                            if (pos != null) {
                                SpellArt.tick("healing_aura", store, pos, tickCounter[0]++);
                            }
                        }
                    })
                    .build();
            })
        );

        core.registerEffect(new RuneEffect("vulnerable_mark", 120)
            .withAsset("RuneCore_Mark")
        );

        // Fantasy grimoire expansion: world-anchored fields, cones, summons and teleportation.
        core.registerEffect(new RuneEffect("tornado", true, 0, FantasySpellEffects::tornado));
        core.registerEffect(new RuneEffect("blizzard", true, 0, FantasySpellEffects::blizzard));
        core.registerEffect(new RuneEffect("thorns", true, 0, FantasySpellEffects::thorns));
        core.registerEffect(new RuneEffect("vine_prison", true, 0, FantasySpellEffects::vinePrison));
        core.registerEffect(new RuneEffect("fire_trap", true, 0, FantasySpellEffects::fireTrap));
        core.registerEffect(new RuneEffect("flamethrower", true, 0, FantasySpellEffects::flamethrower));
        core.registerEffect(new RuneEffect("summon", true, 0, FantasySpellEffects::summon));
        core.registerEffect(new RuneEffect("void_portal", true, 0, FantasySpellEffects::voidPortal));
    }

    // ── Shared effect scaling helpers ─────────────────────────────────────────

    /** Ticks for an effect respecting the spell duration override and support-rune multiplier. */
    static int effectTicks(CastContext ctx, int defaultTicks) {
        int ticks = defaultTicks;
        if (ctx != null) {
            Object override = ctx.metadata.get("durationOverrideTicks");
            if (override instanceof Number number) ticks = number.intValue();
            Object multiplier = ctx.metadata.get("durationMultiplier");
            if (multiplier instanceof Number number && ticks > 0) {
                ticks = Math.round(ticks * number.floatValue());
            }
        }
        return Math.max(1, ticks);
    }

    /** Applies the Electrified damage-over-time (2 * power per second) plus its visual asset. */
    public static void applyElectrified(Ref<EntityStore> ref, double power, int durationTicks) {
        if (ref == null || !ref.isValid() || durationTicks <= 0) return;
        String uid = MobilityLock.entityId(ref);
        float tickDamage = (float) (2.0 * Math.max(0.05, power));
        EffectHelper.applyVisualEffect(ref, "Electrified", durationTicks / 20.0f);
        ActiveBuff buff = ActiveBuff.builder(uid, "electrified", durationTicks)
                .interval(20)
                .onTick(r -> {
                    StatHelper.subtractHealth(r, tickDamage);
                    Store<EntityStore> store = r.getStore();
                    if (store != null) {
                        Vector3d pos = SpellVisuals.positionOf(r, store);
                        if (pos != null) SpellVisuals.spawnParticleNow(store, "Lightning", pos, 0.5f);
                    }
                })
                .build();
        EffectTickSystem.getInstance().applyBuff(buff, ref);
    }

}
