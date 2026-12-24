package com.cookie.runecore.content;

import com.cookie.runecore.api.ActiveBuff;
import com.cookie.runecore.api.CastContext;
import com.cookie.runecore.api.EffectHelper;
import com.cookie.runecore.api.MobilityLock;
import com.cookie.runecore.api.SpellArea;
import com.cookie.runecore.api.SpellAudio;
import com.cookie.runecore.api.SpellVisuals;
import com.cookie.runecore.api.StatHelper;
import com.cookie.runecore.systems.EffectTickSystem;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.vector.Rotation3f;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.entity.teleport.Teleport;
import com.hypixel.hytale.server.core.modules.physics.component.Velocity;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.npc.INonPlayerCharacter;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.TargetUtil;
import com.hypixel.hytale.server.npc.NPCPlugin;
import com.hypixel.hytale.server.npc.components.NPCOwner;
import it.unimi.dsi.fastutil.Pair;
import org.joml.Vector3d;

import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.logging.Logger;

/**
 * World-facing effects for the fantasy grimoire expansion: tornado, blizzard, thorns,
 * vine prison, fire trap, flamethrower, summoning and the void portal/teleport.
 * <p>
 * Persistent fields are anchored with {@link ActiveBuff} on the caster's entity so they tick on
 * the owning world thread through {@link EffectTickSystem}, use captured world positions and
 * respect the native {@code Duration} support-rune multiplier. All hostile area hits go through
 * {@link SpellArea}, which skips allies via {@code CombatRelations}.
 */
public final class FantasySpellEffects {

    private static final Logger LOG = Logger.getLogger("RuneCore");

    private FantasySpellEffects() {}

    // ── Tornado ───────────────────────────────────────────────────────────────

    public static void tornado(CastContext ctx) {
        Ref<EntityStore> targetRef = targetRef(ctx);
        Ref<EntityStore> casterRef = sourceRef(ctx);
        if (targetRef == null || casterRef == null) return;
        Store<EntityStore> store = targetRef.getStore();
        World world = worldOf(store, ctx);
        if (store == null || world == null) return;

        double radius = 5.5 * areaScale(ctx);
        float initialDamage = (float) (4.0 * ctx.power);
        float tickDamage = (float) (1.5 * ctx.power);
        int duration = effectTicks(ctx, 100);

        world.execute(() -> {
            if (!targetRef.isValid()) return;
            Vector3d center = SpellVisuals.positionOf(targetRef, store);
            if (center == null) return;
            Vector3d fieldCenter = new Vector3d(center.x, center.y + 0.1, center.z);

            SpellVisuals.spawnParticleNow(store, "Example_Tornado", fieldCenter);
            SpellVisuals.spawnRingNow(store, fieldCenter, "Dust_Sparkles_Fine", radius, 12);
            SpellAudio.play(store, "SFX_Emit_Wind_Gusts", fieldCenter);
            SpellAudio.play(store, "SFX_Ability_Wind_Strike_Slash", fieldCenter);
            for (Ref<EntityStore> enemy : SpellArea.enemiesInSphere(casterRef, fieldCenter, radius, 12, store)) {
                pullToward(enemy, fieldCenter, 1.0, store);
                StatHelper.subtractHealth(enemy, initialDamage);
                EffectHelper.applyVisualEffect(enemy, "Ability_Wind_Buff", 2.0f);
            }

            startField(ctx, "tornado", duration, 10, (anchor, tick) -> {
                Store<EntityStore> s = anchor.getStore();
                if (s == null) return;
                SpellVisuals.spawnParticleNow(s, "Example_Tornado", fieldCenter);
                SpellVisuals.spawnRingNow(s, fieldCenter, "Dust_Sparkles_Fine", radius * 0.65, 8);
                if (tick % 4 == 0) {
                    SpellAudio.play(s, "SFX_Emit_Wind_Gusts", fieldCenter);
                }
                if (tick % 8 == 0) {
                    SpellAudio.play(s, "SFX_Ability_Wind_Strike_Slash", fieldCenter);
                }
                for (Ref<EntityStore> enemy : SpellArea.enemiesInSphere(casterRef, fieldCenter, radius, 12, s)) {
                    pullToward(enemy, fieldCenter, 1.2, s);
                    StatHelper.subtractHealth(enemy, tickDamage);
                    if (tick % 2 == 0) {
                        EffectHelper.applyVisualEffect(enemy, "Weakness", 2.0f);
                    }
                }
            });
        });
    }

    // ── Blizzard ──────────────────────────────────────────────────────────────

    public static void blizzard(CastContext ctx) {
        Ref<EntityStore> targetRef = targetRef(ctx);
        Ref<EntityStore> casterRef = sourceRef(ctx);
        if (targetRef == null || casterRef == null) return;
        Store<EntityStore> store = targetRef.getStore();
        World world = worldOf(store, ctx);
        if (store == null || world == null) return;

        double radius = 6.5 * areaScale(ctx);
        float initialDamage = (float) (4.0 * ctx.power);
        float tickDamage = (float) (2.5 * ctx.power);
        int duration = effectTicks(ctx, 120);

        world.execute(() -> {
            if (!targetRef.isValid()) return;
            Vector3d center = SpellVisuals.positionOf(targetRef, store);
            if (center == null) return;
            Vector3d fieldCenter = new Vector3d(center);

            SpellVisuals.spawnParticleNow(store, "Effect_Snow", fieldCenter);
            SpellVisuals.spawnRingNow(store, fieldCenter, "Ice_Blast", radius, 12);
            SpellAudio.play(store, "SFX_Emit_Wind_Gusts", fieldCenter);
            SpellAudio.play(store, "SFX_Z3_Emit_Cave_Snow_Crackle", fieldCenter);
            for (Ref<EntityStore> enemy : SpellArea.enemiesInSphere(casterRef, fieldCenter, radius, 14, store)) {
                EffectHelper.applyVisualEffect(enemy, "Ability_Frost_Slow", 3.0f);
                StatHelper.subtractHealth(enemy, initialDamage);
            }

            startField(ctx, "blizzard", duration, 20, (anchor, tick) -> {
                Store<EntityStore> s = anchor.getStore();
                if (s == null) return;
                SpellVisuals.spawnParticleNow(s, "Effect_Snow", fieldCenter);
                if (tick % 3 == 0) {
                    SpellVisuals.spawnParticleNow(s, "Snow_Storm", fieldCenter);
                    SpellAudio.play(s, "SFX_Z3_Emit_Cave_Snow_Crackle", fieldCenter);
                }
                for (int i = 0; i < 4; i++) {
                    double angle = (Math.PI * 2.0 * i / 4.0) + tick * 0.7;
                    Vector3d offset = new Vector3d(
                            fieldCenter.x + Math.cos(angle) * radius * 0.5,
                            fieldCenter.y + 0.4,
                            fieldCenter.z + Math.sin(angle) * radius * 0.5);
                    SpellVisuals.spawnParticleNow(s, "Effect_Snow", offset);
                }
                for (Ref<EntityStore> enemy : SpellArea.enemiesInSphere(casterRef, fieldCenter, radius, 14, s)) {
                    StatHelper.subtractHealth(enemy, tickDamage);
                    EffectHelper.applyVisualEffect(enemy, "Ability_Frost_Slow", 2.0f);
                    if (tick % 2 == 0) {
                        EffectHelper.applyVisualEffect(enemy, "Ability_Frost_Freeze", 1.25f);
                    }
                }
            });
        });
    }

    // ── Thorns ────────────────────────────────────────────────────────────────

    public static void thorns(CastContext ctx) {
        Ref<EntityStore> casterRef = sourceRef(ctx);
        if (casterRef == null) return;
        Store<EntityStore> store = casterRef.getStore();
        World world = worldOf(store, ctx);
        if (store == null || world == null) return;

        double radius = 4.0 * areaScale(ctx);
        float tickDamage = (float) (2.5 * ctx.power);
        float selfHeal = (float) (1.0 * ctx.power);
        int duration = effectTicks(ctx, 200);

        world.execute(() -> {
            if (!casterRef.isValid()) return;
            EffectHelper.applyVisualEffect(casterRef, "Resistance", Math.min(10.0f, duration / 20.0f));
            Vector3d center = SpellVisuals.positionOf(casterRef, store);
            if (center != null) {
                SpellVisuals.spawnRingNow(store, center, "Block_Break_Branches", radius * 0.65, 10);
                SpellVisuals.spawnParticleNow(store, "Heal_Stick_ThornsUp", center);
                SpellAudio.play(store, "SFX_Branch_Break", center);
            }
            startField(ctx, "thorns", duration, 20, (anchor, tick) -> {
                Store<EntityStore> s = anchor.getStore();
                if (s == null || !anchor.isValid()) return;
                Vector3d c = SpellVisuals.positionOf(anchor, s);
                if (c == null) return;
                SpellVisuals.spawnRingNow(s, c, "Block_Break_Branches", radius * 0.65, 8);
                if (tick % 4 == 0) {
                    SpellVisuals.spawnParticleNow(s, "Heal_Stick_ThornsUp", c);
                    SpellAudio.play(s, "SFX_Branch_Break", c);
                }
                for (Ref<EntityStore> enemy : SpellArea.enemiesInSphere(casterRef, c, radius, 10, s)) {
                    StatHelper.subtractHealth(enemy, tickDamage);
                    MobilityLock.root(enemy, "thorns", 30);
                    EffectHelper.applyVisualEffect(enemy, "RuneCore_Rooted", 1.5f);
                }
                StatHelper.addHealth(anchor, selfHeal);
            });
        });
    }

    // ── Vine Prison ───────────────────────────────────────────────────────────

    public static void vinePrison(CastContext ctx) {
        Ref<EntityStore> targetRef = targetRef(ctx);
        Ref<EntityStore> casterRef = sourceRef(ctx);
        if (targetRef == null || casterRef == null) return;
        Store<EntityStore> store = targetRef.getStore();
        World world = worldOf(store, ctx);
        if (store == null || world == null) return;

        double radius = 4.5 * areaScale(ctx);
        float initialDamage = (float) (5.0 * ctx.power);
        float tickDamage = (float) (1.5 * ctx.power);
        int duration = effectTicks(ctx, 80);

        world.execute(() -> {
            if (!targetRef.isValid()) return;
            Vector3d center = SpellVisuals.positionOf(targetRef, store);
            if (center == null) return;
            Vector3d fieldCenter = new Vector3d(center);

            SpellVisuals.spawnRingNow(store, fieldCenter, "Block_Break_Branches", radius * 0.75, 10);
            SpellVisuals.spawnParticleNow(store, "Heal_Stick_ThornsUp", fieldCenter);
            SpellVisuals.spawnParticleNow(store, "Block_Break_Leaves_Round_Light", fieldCenter);
            SpellAudio.play(store, "SFX_Emit_Tree_Creak", fieldCenter);
            SpellAudio.play(store, "SFX_Branch_Break", fieldCenter);
            int rootTicks = Math.max(40, duration);
            for (Ref<EntityStore> enemy : SpellArea.enemiesInSphere(casterRef, fieldCenter, radius, 10, store)) {
                StatHelper.subtractHealth(enemy, initialDamage);
                MobilityLock.root(enemy, "vine_prison", rootTicks);
                EffectHelper.applyVisualEffect(enemy, "RuneCore_Rooted", rootTicks / 20.0f);
            }

            startField(ctx, "vine_prison", duration, 20, (anchor, tick) -> {
                Store<EntityStore> s = anchor.getStore();
                if (s == null) return;
                SpellVisuals.spawnRingNow(s, fieldCenter, "Block_Break_Branches", radius * 0.6, 8);
                if (tick % 4 == 0) {
                    SpellVisuals.spawnParticleNow(s, "Heal_Stick_ThornsUp", fieldCenter);
                    SpellAudio.play(s, "SFX_Emit_Tree_Creak", fieldCenter);
                }
                for (Ref<EntityStore> enemy : SpellArea.enemiesInSphere(casterRef, fieldCenter, radius, 10, s)) {
                    StatHelper.subtractHealth(enemy, tickDamage);
                    MobilityLock.root(enemy, "vine_prison", 30);
                    EffectHelper.applyVisualEffect(enemy, "RuneCore_Rooted", 1.5f);
                }
            });
        });
    }

    // ── Fire Trap ─────────────────────────────────────────────────────────────

    public static void fireTrap(CastContext ctx) {
        Ref<EntityStore> targetRef = targetRef(ctx);
        Ref<EntityStore> casterRef = sourceRef(ctx);
        if (targetRef == null || casterRef == null) return;
        Store<EntityStore> store = targetRef.getStore();
        World world = worldOf(store, ctx);
        if (store == null || world == null) return;

        double triggerRadius = 2.4 * areaScale(ctx);
        double blastRadius = 4.5 * areaScale(ctx);
        float blastDamage = (float) (12.0 * ctx.power);
        int duration = effectTicks(ctx, 160);
        String ownerId = fieldOwnerId(ctx, casterRef);

        world.execute(() -> {
            if (!targetRef.isValid()) return;
            Vector3d center = SpellVisuals.positionOf(targetRef, store);
            if (center == null) return;
            Vector3d trapCenter = new Vector3d(center);
            SpellVisuals.spawnParticleNow(store, "Fire_Trap_Preview", trapCenter);
            SpellAudio.play(store, "SFX_Staff_Flame_Trap_Deploy", trapCenter);

            startField(ctx, "fire_trap", duration, 5, (anchor, tick) -> {
                Store<EntityStore> s = anchor.getStore();
                if (s == null) return;
                List<Ref<EntityStore>> triggers = SpellArea.enemiesInSphere(
                        casterRef, trapCenter, triggerRadius, 1, s);
                if (triggers.isEmpty()) return;

                Ref<EntityStore> victim = triggers.get(0);
                Vector3d blastCenter = SpellVisuals.positionOf(victim, s);
                if (blastCenter == null) blastCenter = trapCenter;
                SpellVisuals.spawnParticleNow(s, "Fire_AoE_Spawn", blastCenter);
                SpellVisuals.spawnParticleNow(s, "Explosion_Medium", blastCenter);
                SpellVisuals.spawnRingNow(s, blastCenter, "Fire_AoE", blastRadius, 10);
                SpellAudio.play(s, "SFX_Explosion_Boomshroom", blastCenter);
                for (Ref<EntityStore> enemy : SpellArea.enemiesInSphere(casterRef, blastCenter, blastRadius, 12, s)) {
                    StatHelper.subtractHealth(enemy, blastDamage);
                    EffectHelper.applyVisualEffect(enemy, "Flame_Staff_Burn", 6.0f);
                }
                EffectTickSystem.getInstance().cancelBuff(ownerId, "fire_trap");
            });
        });
    }

    // ── Flamethrower ──────────────────────────────────────────────────────────

    public static void flamethrower(CastContext ctx) {
        Ref<EntityStore> casterRef = sourceRef(ctx);
        if (casterRef == null) return;
        Store<EntityStore> store = casterRef.getStore();
        World world = worldOf(store, ctx);
        if (store == null || world == null) return;

        double range = 8.5 * areaScale(ctx);
        float tickDamage = (float) (1.25 * ctx.power);
        int duration = effectTicks(ctx, 60);

        world.execute(() -> {
            if (!casterRef.isValid()) return;
            applyFlameCone(casterRef, store, range, tickDamage);
            Vector3d castPos = SpellVisuals.positionOf(casterRef, store);
            if (castPos != null) {
                SpellAudio.play(store, "SFX_Gobliterator_Flamethrower_Ignite", castPos);
            }
            startField(ctx, "flamethrower", duration, 4, (anchor, tick) -> {
                Store<EntityStore> s = anchor.getStore();
                if (s == null || !anchor.isValid()) return;
                applyFlameCone(anchor, s, range, tickDamage);
                if (tick % 10 == 0) {
                    Vector3d soundPos = SpellVisuals.positionOf(anchor, s);
                    if (soundPos != null) {
                        SpellAudio.play(s, "SFX_Staff_Flame_Flamethrower_Impact", soundPos);
                    }
                }
            });
        });
    }

    private static void applyFlameCone(Ref<EntityStore> casterRef, Store<EntityStore> store,
                                       double range, float damage) {
        Vector3d origin = SpellVisuals.positionOf(casterRef, store);
        if (origin == null) return;
        Vector3d direction;
        try {
            Transform look = TargetUtil.getLook(casterRef, store);
            if (look == null || look.getDirection() == null) return;
            direction = new Vector3d(look.getDirection());
        } catch (RuntimeException ignored) {
            return;
        }
        double flatX = direction.x;
        double flatZ = direction.z;
        double flatLen = Math.sqrt(flatX * flatX + flatZ * flatZ);
        if (flatLen < 1.0e-4) {
            flatX = 0.0;
            flatZ = 1.0;
        } else {
            flatX /= flatLen;
            flatZ /= flatLen;
        }

        // Visual flame tongue along the aim direction.
        Vector3d lookOrigin = origin;
        try {
            Transform look = TargetUtil.getLook(casterRef, store);
            if (look != null && look.getPosition() != null) {
                lookOrigin = new Vector3d(look.getPosition());
            }
        } catch (RuntimeException ignored) {
            // keep entity origin
        }
        for (double d = 0.8; d <= range; d += 1.1) {
            Vector3d point = new Vector3d(
                    lookOrigin.x + direction.x * d,
                    lookOrigin.y + direction.y * d,
                    lookOrigin.z + direction.z * d);
            SpellVisuals.spawnParticleNow(store, "Flamethrower", point);
        }

        double coneCos = Math.cos(Math.toRadians(32.0));
        for (Ref<EntityStore> enemy : SpellArea.enemiesInSphere(casterRef, origin, range, 16, store)) {
            Vector3d pos = SpellVisuals.positionOf(enemy, store);
            if (pos == null) continue;
            double dx = pos.x - origin.x;
            double dz = pos.z - origin.z;
            double distance = Math.sqrt(dx * dx + dz * dz);
            if (distance > range) continue;
            if (distance > 1.6) {
                double dot = (dx * flatX + dz * flatZ) / Math.max(distance, 1.0e-4);
                if (dot < coneCos) continue;
            }
            StatHelper.subtractHealth(enemy, damage);
            EffectHelper.applyVisualEffect(enemy, "Flame_Staff_Burn", 1.5f);
        }
    }

    // ── Summon ────────────────────────────────────────────────────────────────

    private static final java.util.concurrent.ConcurrentHashMap<UUID, java.util.concurrent.atomic.AtomicInteger>
            SUMMON_CAST_COUNT = new java.util.concurrent.ConcurrentHashMap<>();

    public static void summon(CastContext ctx) {
        Ref<EntityStore> casterRef = sourceRef(ctx);
        if (casterRef == null) return;
        Store<EntityStore> store = casterRef.getStore();
        World world = worldOf(store, ctx);
        if (store == null || world == null) return;
        UUID ownerUuid = ctx.source != null ? ctx.source.getUuid() : null;

        world.execute(() -> {
            if (!casterRef.isValid()) return;
            NPCPlugin plugin = NPCPlugin.get();
            if (plugin == null) {
                LOG.warning("[RuneCore] Cannot summon: NPCPlugin unavailable.");
                return;
            }
            Vector3d origin = SpellVisuals.positionOf(casterRef, store);
            if (origin == null) return;
            List<String> available = availableRoles(plugin);
            if (available.isEmpty()) {
                LOG.warning("[RuneCore] Cannot summon: no compatible native NPC role found.");
                return;
            }
            int castIndex = 0;
            if (ownerUuid != null) {
                castIndex = SUMMON_CAST_COUNT
                        .computeIfAbsent(ownerUuid, ignored -> new java.util.concurrent.atomic.AtomicInteger())
                        .getAndIncrement();
            }
            List<String> roles = SummonRoster.selectRoles(available, castIndex, 2);
            if (roles.isEmpty()) return;

            int spawnedCount = 0;
            List<String> spawnedRoles = new java.util.ArrayList<>();
            for (int i = 0; i < roles.size(); i++) {
                String role = roles.get(i);
                double angle = (Math.PI * 0.5) + (i == 0 ? 0.9 : -0.9);
                Vector3d position = new Vector3d(
                        origin.x + Math.cos(angle) * 1.8,
                        origin.y + 0.1,
                        origin.z + Math.sin(angle) * 1.8);
                try {
                    // Roster roles inherit Template_Summoned_Ally: they join the caster's flock,
                    // follow the owner and only turn hostile on whoever damages the owner.
                    Pair<Ref<EntityStore>, INonPlayerCharacter> spawned = plugin.spawnNPC(
                            store, role, null, position, new Rotation3f(0f, 0f, 0f));
                    if (spawned == null || spawned.first() == null) continue;
                    Ref<EntityStore> summonRef = spawned.first();
                    CoreEffects.trackDemoEntity(ctx, summonRef);
                    if (ownerUuid != null) {
                        try {
                            NPCOwner.setOwner(summonRef, ownerUuid, store);
                        } catch (RuntimeException | LinkageError ignored) {
                            // Ownership is a convenience for ally checks; the summon still exists.
                        }
                        try {
                            var support = com.hypixel.hytale.server.npc.role.support.WorldSupport.get(summonRef, store);
                            if (support != null) {
                                support.overrideAttitude(casterRef,
                                        com.hypixel.hytale.server.core.asset.type.attitude.Attitude.FRIENDLY, 600.0);
                            }
                        } catch (RuntimeException | LinkageError ignored) {
                            // The owner binding and ally filter still treat the familiar as friendly.
                        }
                    }
                    SpellVisuals.spawnParticleNow(store, "Praetorian_Summon_Spawn", position);
                    SpellVisuals.spawnParticleNow(store, "Praetorian_Summon_Energy", position);
                    SpellVisuals.spawnRingNow(store, position, "Praetorian_Summon_Energy", 0.8, 6);
                    // Two seals, two distinct low notes (first and second summon).
                    SpellAudio.play(store, i == 0
                            ? "SFX_Eye_Void_Attack_Summon"
                            : "SFX_Emit_Dungeon_Goblin_Void_Strike", position);
                    SpellVisuals.spawnParticleNow(store, "Magic_Hit", position);
                    EffectHelper.applyVisualEffect(summonRef, "Regeneration", 5.0f);
                    spawnedCount++;
                    spawnedRoles.add(role);
                } catch (RuntimeException | LinkageError e) {
                    LOG.warning("[RuneCore] Failed to spawn summon '" + role + "': " + e.getMessage());
                }
            }
            if (ownerUuid != null && ctx.source != null && ctx.source.getPacketHandler() != null) {
                String roleList = spawnedRoles.isEmpty() ? String.join(", ", roles) : String.join(", ", spawnedRoles);
                ctx.source.sendMessage(Message.translation("runecore.spell.summon")
                        .param("count", spawnedCount)
                        .param("role", roleList));
            }
        });
    }

    private static List<String> availableRoles(NPCPlugin plugin) {
        List<String> roles = new java.util.ArrayList<>();
        for (String role : SummonRoster.CANDIDATE_ROLES) {
            try {
                if (plugin.hasRoleName(role)) roles.add(role);
            } catch (RuntimeException ignored) {
                // Try the next candidate role.
            }
        }
        return roles;
    }

    // ── Void Portal / Teleport ────────────────────────────────────────────────

    public static void voidPortal(CastContext ctx) {
        Ref<EntityStore> casterRef = sourceRef(ctx);
        if (casterRef == null) return;
        Store<EntityStore> store = casterRef.getStore();
        World world = worldOf(store, ctx);
        if (store == null || world == null) return;

        double distance = 9.0 * Math.max(0.75, Math.min(1.5, areaScale(ctx)));

        world.execute(() -> {
            if (!casterRef.isValid()) return;
            Vector3d origin = SpellVisuals.positionOf(casterRef, store);
            if (origin == null) return;
            Vector3d direction = new Vector3d(0.0, 0.0, 1.0);
            Rotation3f rotation = new Rotation3f(0f, 0f, 0f);
            try {
                Transform look = TargetUtil.getLook(casterRef, store);
                if (look != null && look.getDirection() != null && look.getDirection().lengthSquared() > 1.0e-6) {
                    direction = new Vector3d(look.getDirection());
                }
            } catch (RuntimeException ignored) {
                // Keep default forward direction.
            }
            direction.normalize();
            TransformComponent transform = store.getComponent(casterRef, TransformComponent.getComponentType());
            if (transform != null && transform.getRotation() != null) {
                rotation = new Rotation3f(transform.getRotation());
            }
            // Flatten the travel vector so looking down/up cannot teleport the caster under the
            // terrain or into the void (which makes the character model disappear from view).
            double flatX = direction.x;
            double flatZ = direction.z;
            double flatLength = Math.sqrt(flatX * flatX + flatZ * flatZ);
            if (flatLength < 1.0e-4) {
                double yaw = rotation.y();
                flatX = -Math.sin(yaw);
                flatZ = Math.cos(yaw);
                flatLength = Math.sqrt(flatX * flatX + flatZ * flatZ);
                if (flatLength < 1.0e-4) {
                    flatX = 0.0;
                    flatZ = 1.0;
                    flatLength = 1.0;
                }
            }
            flatX /= flatLength;
            flatZ /= flatLength;
            Vector3d rawDestination = new Vector3d(
                    origin.x + flatX * distance,
                    origin.y + 0.05,
                    origin.z + flatZ * distance);
            Vector3d destination = SpellVisuals.safeGroundDestination(world, origin, rawDestination);
            boolean moved = destination.distanceSquared(origin) > 0.01;

            SpellVisuals.spawnParticleNow(store, "Teleport", origin);
            SpellVisuals.spawnParticleNow(store, "MagicPortal_VoidKeyArt", origin);
            SpellVisuals.spawnParticleNow(store, "Dungeon_Goblin_Void_Glow", origin);
            if (moved) {
                SpellVisuals.spawnParticleNow(store, "Teleport", destination);
                SpellVisuals.spawnParticleNow(store, "MagicPortal_VoidKeyArt", destination);
                SpellVisuals.spawnParticleNow(store, "Dungeon_Goblin_Void_Glow", destination);
                SpellVisuals.spawnRingNow(store, destination, "MagicPortal_VoidKeyArt", 1.4, 8);
            }
            // Eclipse tear at origin and destination: void opening, suction and inverted static.
            SpellAudio.play(store, "SFX_Dungeon_Goblin_Portal_Void_Teleport_Cinematic", origin);
            SpellAudio.play(store, "SFX_Portal_Neutral_Open", moved ? destination : origin);
            SpellAudio.play(store, "SFX_Emit_Void_Whispers", moved ? destination : origin);

            if (moved) {
                boolean teleported = false;
                try {
                    // Do not replace a teleport that is already pending; rapid demo clicks must not
                    // stack teleport components or leave the client model in transit.
                    if (store.getComponent(casterRef, Teleport.getComponentType()) != null) {
                        return;
                    }
                    Teleport teleport = Teleport.createForPlayer(world, destination, rotation);
                    store.addComponent(casterRef, Teleport.getComponentType(), teleport);
                    teleported = true;
                } catch (RuntimeException | LinkageError ignored) {
                    // Fall back to direct transform teleport for non-player entities or older module hooks.
                }
                if (!teleported && transform != null) {
                    transform.teleportPosition(destination);
                    transform.teleportRotation(rotation);
                    Velocity velocity = store.getComponent(casterRef, Velocity.getComponentType());
                    if (velocity != null) velocity.setZero();
                }
                EffectHelper.applyVisualEffect(casterRef, "Slow_Falling", 3.0f);
            }
        });
    }

    // ── Shared field helpers ──────────────────────────────────────────────────

    private static void startField(CastContext ctx, String effectId, int durationTicks,
                                   int intervalTicks, BiConsumer<Ref<EntityStore>, Integer> tickAction) {
        Ref<EntityStore> anchorRef = sourceRef(ctx);
        if (anchorRef == null) anchorRef = targetRef(ctx);
        if (anchorRef == null || !anchorRef.isValid()) return;
        int duration = Math.max(1, durationTicks);
        String ownerId = fieldOwnerId(ctx, anchorRef);
        int[] tickIndex = {0};
        ActiveBuff buff = ActiveBuff.builder(ownerId, effectId, duration)
                .interval(Math.max(1, intervalTicks))
                .onTick(ref -> tickAction.accept(ref, tickIndex[0]++))
                .build();
        EffectTickSystem.getInstance().applyBuff(buff, anchorRef);
    }

    private static String fieldOwnerId(CastContext ctx, Ref<EntityStore> fallbackRef) {
        if (ctx.source != null && ctx.source.getUuid() != null) {
            return ctx.source.getUuid().toString();
        }
        return "entity_" + System.identityHashCode(fallbackRef);
    }

    private static int effectTicks(CastContext ctx, int defaultTicks) {
        int ticks = defaultTicks;
        Object override = ctx.metadata.get("durationOverrideTicks");
        if (override instanceof Number number) {
            ticks = number.intValue();
        }
        Object multiplier = ctx.metadata.get("durationMultiplier");
        if (multiplier instanceof Number number && ticks > 0) {
            ticks = Math.round(ticks * number.floatValue());
        }
        return Math.max(1, ticks);
    }

    private static double areaScale(CastContext ctx) {
        Object scale = ctx.metadata.get("aoeScale");
        if (scale instanceof Number number) {
            return Math.max(0.25, Math.min(number.doubleValue(), 3.0));
        }
        return 1.0;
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

    private static Store<EntityStore> storeOf(Ref<EntityStore> ref) {
        return ref != null && ref.isValid() ? ref.getStore() : null;
    }

    private static World worldOf(Store<EntityStore> store, CastContext ctx) {
        if (store != null && store.getExternalData() != null && store.getExternalData().getWorld() != null) {
            return store.getExternalData().getWorld();
        }
        return ctx.world;
    }

    public static void pullToward(Ref<EntityStore> ref, Vector3d center, double strength, Store<EntityStore> store) {
        if (ref == null || !ref.isValid()) return;
        Vector3d pos = SpellVisuals.positionOf(ref, store);
        if (pos == null) return;
        double dx = center.x - pos.x;
        double dz = center.z - pos.z;
        double distance = Math.sqrt(dx * dx + dz * dz);
        if (distance < 0.25) return;
        try {
            Velocity velocity = store.getComponent(ref, Velocity.getComponentType());
            if (velocity != null) {
                double pull = Math.min(1.4, strength * 0.45);
                velocity.set(
                        (dx / distance) * pull,
                        Math.max(velocity.getY(), 0.12),
                        (dz / distance) * pull);
                return;
            }
            TransformComponent transform = store.getComponent(ref, TransformComponent.getComponentType());
            if (transform != null) {
                double step = Math.min(distance * 0.3, strength * 0.35);
                transform.setPosition(new Vector3d(
                        pos.x + (dx / distance) * step,
                        pos.y,
                        pos.z + (dz / distance) * step));
            }
        } catch (RuntimeException ignored) {
            // Pulling is best-effort; never abort the damaging effect because physics is absent.
        }
    }
}
