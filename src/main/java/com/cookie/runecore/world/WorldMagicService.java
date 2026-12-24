package com.cookie.runecore.world;

import com.cookie.runecore.api.CombatRelations;
import com.cookie.runecore.api.EffectHelper;
import com.cookie.runecore.api.MobilityLock;
import com.cookie.runecore.api.RuneCoreItemManager;
import com.cookie.runecore.api.SpellArea;
import com.cookie.runecore.api.SpellVisuals;
import com.cookie.runecore.api.StatHelper;
import com.cookie.runecore.content.CoreEffects;
import com.cookie.runecore.content.FantasySpellEffects;
import com.cookie.runecore.world.WorldMagicItems.Artifact;
import com.cookie.runecore.world.WorldMagicItems.WorldRune;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.vector.Rotation3f;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.modules.entity.component.TransformComponent;
import com.hypixel.hytale.server.core.modules.entity.teleport.Teleport;
import com.hypixel.hytale.server.core.modules.physics.component.Velocity;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.TargetUtil;
import org.joml.Vector3d;
import org.joml.Vector3i;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

/**
 * Gameplay service for RuneCore's world magic: right-click artifacts, world runes offered at
 * the Rune Altar, and per-player / per-altar cooldown feedback.
 */
public final class WorldMagicService {

    private static final Logger LOG = Logger.getLogger("RuneCore");
    public static final long ALTAR_COOLDOWN_MS = 4000L;

    public enum AltarResult {
        ACTIVATED,
        RECHARGED,
        INFO,
        ON_COOLDOWN
    }

    private static final Map<UUID, Map<Artifact, Long>> ARTIFACT_COOLDOWNS = new ConcurrentHashMap<>();
    private static final Map<String, Long> ALTAR_COOLDOWNS = new ConcurrentHashMap<>();

    private WorldMagicService() {}

    /** Registers generic item-use handlers for every artifact and world rune item id. */
    public static void init() {
        for (Artifact artifact : Artifact.values()) {
            RuneCoreItemManager.register(artifact.itemId, WorldMagicService::handleArtifactItem);
        }
        for (WorldRune rune : WorldRune.values()) {
            RuneCoreItemManager.register(rune.itemId, WorldMagicService::handleWorldRuneItem);
        }
    }

    // ── Artifacts ─────────────────────────────────────────────────────────────

    private static void handleArtifactItem(Player player, PlayerRef playerRef) {
        if (playerRef == null) return;
        Ref<EntityStore> entityRef = playerRef.getReference();
        if (entityRef == null || !entityRef.isValid()) return;
        Store<EntityStore> store = entityRef.getStore();
        if (store == null) return;
        ItemStack held = InventoryComponent.getItemInHand(store, entityRef);
        if (held == null || held.isEmpty()) return;
        Artifact artifact = WorldMagicItems.artifactOf(held.getItemId());
        if (artifact == null) return;

        UUID playerId = playerRef.getUuid();
        long now = System.currentTimeMillis();
        Long readyAt = artifactReadyAt(playerId, artifact);
        if (readyAt != null && !WorldMagicItems.isReady(now, readyAt)) {
            playerRef.sendMessage(Message.translation("runecore.world.artifact_cooldown")
                    .param("artifact", Message.translation(artifact.nameKey))
                    .param("seconds", WorldMagicItems.remainingSeconds(now, readyAt)));
            return;
        }
        ARTIFACT_COOLDOWNS.computeIfAbsent(playerId, ignored -> new ConcurrentHashMap<>())
                .put(artifact, now + artifact.cooldownMs);

        World world = store.getExternalData() != null ? store.getExternalData().getWorld() : null;
        Runnable action = () -> {
            try {
                executeArtifact(artifact, playerId, entityRef, store);
                playerRef.sendMessage(Message.translation(artifact.usageKey())
                        .param("artifact", Message.translation(artifact.nameKey)));
            } catch (RuntimeException e) {
                LOG.warning("[RuneCore] Artifact '" + artifact + "' failed: " + e.getMessage());
            }
        };
        runOnWorld(world, action);
    }

    /** Clears an artifact cooldown when the player offers that artifact at an altar. */
    public static boolean rechargeArtifact(UUID playerId, Artifact artifact) {
        if (playerId == null || artifact == null) return false;
        Map<Artifact, Long> cooldowns = ARTIFACT_COOLDOWNS.get(playerId);
        if (cooldowns == null) return false;
        return cooldowns.remove(artifact) != null;
    }

    private static Long artifactReadyAt(UUID playerId, Artifact artifact) {
        if (playerId == null) return null;
        Map<Artifact, Long> cooldowns = ARTIFACT_COOLDOWNS.get(playerId);
        return cooldowns == null ? null : cooldowns.get(artifact);
    }

    private static void executeArtifact(Artifact artifact, UUID playerId, Ref<EntityStore> casterRef,
                                        Store<EntityStore> store) {
        if (!casterRef.isValid()) return;
        Vector3d center = SpellVisuals.positionOf(casterRef, store);
        if (center == null) return;
        switch (artifact) {
            case EMBER_HEART -> {
                double radius = 6.0;
                SpellVisuals.spawnParticleNow(store, "Fire_AoE_Spawn", center);
                SpellVisuals.spawnParticleNow(store, "Explosion_Small", center);
                SpellVisuals.spawnRingNow(store, center, "Fire_AoE", radius - 0.6, 12);
                for (Ref<EntityStore> enemy : SpellArea.enemiesInSphere(casterRef, center, radius, 12, store)) {
                    StatHelper.subtractHealth(enemy, 10f);
                    EffectHelper.applyVisualEffect(enemy, "Flame_Staff_Burn", 5.0f);
                }
                for (Ref<EntityStore> ally : SpellArea.alliesInSphere(casterRef, center, radius, 6, store)) {
                    StatHelper.addHealth(ally, 2f);
                }
            }
            case FROST_SIGIL -> {
                double radius = 5.5;
                SpellVisuals.spawnParticleNow(store, "Effect_Snow", center);
                SpellVisuals.spawnRingNow(store, center, "Ice_Blast", radius - 0.5, 12);
                for (Ref<EntityStore> ally : SpellArea.alliesInSphere(casterRef, center, radius, 8, store)) {
                    StatHelper.addHealth(ally, 5f);
                    EffectHelper.applyVisualEffect(ally, "Resistance", 6.0f);
                }
                for (Ref<EntityStore> enemy : SpellArea.enemiesInSphere(casterRef, center, radius, 10, store)) {
                    StatHelper.subtractHealth(enemy, 4f);
                    EffectHelper.applyVisualEffect(enemy, "Ability_Frost_Slow", 4.0f);
                }
            }
            case GALE_FEATHER -> {
                Vector3d origin = new Vector3d(center);
                Vector3d destination = blinkDestination(casterRef, store, 10.0);
                boolean moved = destination.distanceSquared(origin) > 0.01;
                SpellVisuals.spawnRingNow(store, origin, "Dust_Sparkles_Fine", 1.2, 8);
                SpellVisuals.spawnParticleNow(store, "Wind_Blade", origin);
                if (moved) {
                    applyTeleport(casterRef, store, destination);
                    SpellVisuals.spawnRingNow(store, destination, "Dust_Sparkles_Fine", 1.2, 8);
                    SpellVisuals.spawnParticleNow(store, "Wind_Blade", destination);
                    EffectHelper.applyVisualEffect(casterRef, "Slow_Falling", 3.0f);
                }
            }
            case VOID_EYE -> {
                double radius = 7.0;
                SpellVisuals.spawnParticleNow(store, "MagicPortal_VoidKeyArt", center);
                SpellVisuals.spawnParticleNow(store, "Dungeon_Goblin_Void_Rift", center);
                SpellVisuals.spawnRingNow(store, center, "MagicPortal_VoidKeyArt", radius - 0.7, 14);
                for (Ref<EntityStore> enemy : SpellArea.enemiesInSphere(casterRef, center, radius, 10, store)) {
                    StatHelper.subtractHealth(enemy, 6f);
                    EffectHelper.applyVisualEffect(enemy, "RuneCore_Corruption", 6.0f);
                    EffectHelper.applyVisualEffect(enemy, "RuneCore_Mark", 6.0f);
                }
            }
        }
    }

    // ── World runes & altar ───────────────────────────────────────────────────

    private static void handleWorldRuneItem(Player player, PlayerRef playerRef) {
        if (playerRef == null) return;
        Ref<EntityStore> entityRef = playerRef.getReference();
        if (entityRef == null || !entityRef.isValid()) return;
        Store<EntityStore> store = entityRef.getStore();
        if (store == null) return;
        ItemStack held = InventoryComponent.getItemInHand(store, entityRef);
        if (held == null || held.isEmpty()) return;
        WorldRune rune = WorldMagicItems.worldRuneOf(held.getItemId());
        if (rune == null) return;
        playerRef.sendMessage(Message.translation("runecore.world.rune_needs_altar")
                .param("rune", Message.translation(rune.nameKey)));
    }

    /**
     * Handles using the Rune Altar block. On {@link AltarResult#ACTIVATED} the caller should
     * consume one of the held world rune stack from the interaction context.
     */
    public static AltarResult useAltar(PlayerRef playerRef, Ref<EntityStore> entityRef, World world,
                                       Store<EntityStore> store, Vector3i blockPos, ItemStack heldItem) {
        if (playerRef == null || entityRef == null || store == null) return AltarResult.INFO;
        String itemId = heldItem != null && !heldItem.isEmpty() ? heldItem.getItemId() : null;

        Artifact artifact = WorldMagicItems.artifactOf(itemId);
        if (artifact != null) {
            boolean cleared = rechargeArtifact(playerRef.getUuid(), artifact);
            playerRef.sendMessage(Message.translation(cleared
                            ? "runecore.world.altar_recharge"
                            : "runecore.world.altar_recharge_ready")
                    .param("artifact", Message.translation(artifact.nameKey)));
            return AltarResult.RECHARGED;
        }

        WorldRune rune = WorldMagicItems.worldRuneOf(itemId);
        if (rune == null) {
            String key = altarKey(world, blockPos);
            Long readyAt = key == null ? null : ALTAR_COOLDOWNS.get(key);
            if (readyAt != null) {
                long now = System.currentTimeMillis();
                if (!WorldMagicItems.isReady(now, readyAt)) {
                    playerRef.sendMessage(Message.translation("runecore.world.altar_cooldown")
                            .param("seconds", WorldMagicItems.remainingSeconds(now, readyAt)));
                    return AltarResult.ON_COOLDOWN;
                }
            }
            playerRef.sendMessage(Message.translation("runecore.world.altar_info"));
            return AltarResult.INFO;
        }

        long now = System.currentTimeMillis();
        String key = altarKey(world, blockPos);
        if (key != null) {
            Long readyAt = ALTAR_COOLDOWNS.get(key);
            if (readyAt != null && !WorldMagicItems.isReady(now, readyAt)) {
                playerRef.sendMessage(Message.translation("runecore.world.altar_cooldown")
                        .param("seconds", WorldMagicItems.remainingSeconds(now, readyAt)));
                return AltarResult.ON_COOLDOWN;
            }
            ALTAR_COOLDOWNS.put(key, now + ALTAR_COOLDOWN_MS);
        }

        Vector3d center = new Vector3d(blockPos.x + 0.5, blockPos.y + 1.0, blockPos.z + 0.5);
        Runnable action = () -> {
            try {
                executeRitual(rune, entityRef, store, center);
                playerRef.sendMessage(Message.translation(rune.ritualKey)
                        .param("rune", Message.translation(rune.nameKey)));
            } catch (RuntimeException e) {
                LOG.warning("[RuneCore] Altar ritual '" + rune + "' failed: " + e.getMessage());
            }
        };
        runOnWorld(world, action);
        return AltarResult.ACTIVATED;
    }

    private static void executeRitual(WorldRune rune, Ref<EntityStore> casterRef, Store<EntityStore> store,
                                      Vector3d center) {
        double radius = 8.0;
        switch (rune) {
            case EMBER -> {
                SpellVisuals.spawnParticleNow(store, "Fire_AoE_Spawn", center);
                SpellVisuals.spawnParticleNow(store, "Explosion_Small", center);
                SpellVisuals.spawnRingNow(store, center, "Fire_AoE", radius - 0.5, 16);
                for (Ref<EntityStore> enemy : SpellArea.enemiesInSphere(casterRef, center, radius, 14, store)) {
                    StatHelper.subtractHealth(enemy, 14f);
                    EffectHelper.applyVisualEffect(enemy, "Flame_Staff_Burn", 6.0f);
                }
                for (Ref<EntityStore> ally : SpellArea.alliesInSphere(casterRef, center, radius, 8, store)) {
                    StatHelper.addHealth(ally, 4f);
                    EffectHelper.applyVisualEffect(ally, "Regeneration", 5.0f);
                }
            }
            case FROST -> {
                SpellVisuals.spawnParticleNow(store, "Effect_Snow", center);
                SpellVisuals.spawnRingNow(store, center, "Ice_Blast", radius - 0.5, 16);
                for (Ref<EntityStore> enemy : SpellArea.enemiesInSphere(casterRef, center, radius, 14, store)) {
                    StatHelper.subtractHealth(enemy, 8f);
                    EffectHelper.applyVisualEffect(enemy, "Ability_Frost_Freeze", 2.5f);
                    EffectHelper.applyVisualEffect(enemy, "Ability_Frost_Slow", 6.0f);
                }
                for (Ref<EntityStore> ally : SpellArea.alliesInSphere(casterRef, center, radius, 8, store)) {
                    StatHelper.addHealth(ally, 4f);
                    EffectHelper.applyVisualEffect(ally, "Resistance", 6.0f);
                }
            }
            case STORM -> {
                SpellVisuals.spawnRingNow(store, center, "Lightning", 6.0, 16);
                Vector3d origin = new Vector3d(center.x, center.y + 0.8, center.z);
                for (Ref<EntityStore> enemy : SpellArea.enemiesInSphere(casterRef, center, 10.0, 8, store)) {
                    Vector3d targetPos = SpellVisuals.positionOf(enemy, store);
                    if (targetPos != null) {
                        SpellVisuals.spawnArcNow(store, origin, targetPos, "Lightning", 0.35);
                    }
                    StatHelper.subtractHealth(enemy, 14f);
                    CoreEffects.applyElectrified(enemy, 1.0, 80);
                    MobilityLock.stun(enemy, "rune_storm", 60);
                    EffectHelper.applyVisualEffect(enemy, "Hazard_Electric_Stun", 3.0f);
                }
                for (Ref<EntityStore> ally : SpellArea.alliesInSphere(casterRef, center, radius, 8, store)) {
                    EffectHelper.applyVisualEffect(ally, "Strength", 8.0f);
                }
            }
            case VOID -> {
                SpellVisuals.spawnParticleNow(store, "MagicPortal_VoidKeyArt", center);
                SpellVisuals.spawnParticleNow(store, "Dungeon_Goblin_Void_Rift", center);
                SpellVisuals.spawnRingNow(store, center, "MagicPortal_VoidKeyArt", radius - 1.0, 16);
                for (Ref<EntityStore> enemy : SpellArea.enemiesInSphere(casterRef, center, radius, 14, store)) {
                    FantasySpellEffects.pullToward(enemy, center, 1.1, store);
                    StatHelper.subtractHealth(enemy, 8f);
                    EffectHelper.applyVisualEffect(enemy, "RuneCore_Corruption", 6.0f);
                }
                for (Ref<EntityStore> ally : SpellArea.alliesInSphere(casterRef, center, radius, 8, store)) {
                    EffectHelper.applyVisualEffect(ally, "Slow_Falling", 4.0f);
                }
            }
        }
    }

    // ── Shared helpers ────────────────────────────────────────────────────────

    static String altarKey(World world, Vector3i blockPos) {
        if (world == null || blockPos == null) return null;
        return altarKey(world.getName(), blockPos.x, blockPos.y, blockPos.z);
    }

    static String altarKey(String worldName, int x, int y, int z) {
        if (worldName == null) return null;
        return worldName + "|" + x + "|" + y + "|" + z;
    }

    private static void runOnWorld(World world, Runnable action) {
        if (world != null) {
            world.execute(action);
        } else {
            action.run();
        }
    }

    static Vector3d blinkDestination(Ref<EntityStore> casterRef, Store<EntityStore> store, double distance) {
        Vector3d origin = SpellVisuals.positionOf(casterRef, store);
        if (origin == null) return new Vector3d(0, 0, 0);
        Vector3d direction = new Vector3d(0, 0, 1);
        try {
            Transform look = TargetUtil.getLook(casterRef, store);
            if (look != null && look.getDirection() != null && look.getDirection().lengthSquared() > 1.0e-6) {
                direction = new Vector3d(look.getDirection());
            }
        } catch (RuntimeException ignored) {
            // Keep default forward direction.
        }
        direction.normalize();
        // Keep the blink horizontal so looking down cannot place the caster under the terrain
        // or into the void (which makes the player model disappear from view).
        double flatLength = Math.sqrt(direction.x * direction.x + direction.z * direction.z);
        double flatX = direction.x;
        double flatZ = direction.z;
        if (flatLength < 1.0e-4) {
            flatX = 0.0;
            flatZ = 1.0;
            flatLength = 1.0;
        }
        flatX /= flatLength;
        flatZ /= flatLength;
        Vector3d desired = new Vector3d(
                origin.x + flatX * distance,
                origin.y + 0.15,
                origin.z + flatZ * distance);
        World world = store.getExternalData() != null ? store.getExternalData().getWorld() : null;
        return SpellVisuals.safeGroundDestination(world, origin, desired);
    }

    private static void applyTeleport(Ref<EntityStore> ref, Store<EntityStore> store, Vector3d destination) {
        World world = store.getExternalData() != null ? store.getExternalData().getWorld() : null;
        Rotation3f rotation = new Rotation3f(0f, 0f, 0f);
        TransformComponent transform = store.getComponent(ref, TransformComponent.getComponentType());
        if (transform != null && transform.getRotation() != null) {
            rotation = new Rotation3f(transform.getRotation());
        }
        boolean teleported = false;
        if (world != null) {
            try {
                Teleport teleport = Teleport.createForPlayer(world, destination, rotation);
                store.addComponent(ref, Teleport.getComponentType(), teleport);
                teleported = true;
            } catch (RuntimeException | LinkageError ignored) {
                // Fall back to direct transform teleport for non-player entities.
            }
        }
        if (!teleported && transform != null) {
            transform.teleportPosition(destination);
            transform.teleportRotation(rotation);
            Velocity velocity = store.getComponent(ref, Velocity.getComponentType());
            if (velocity != null) velocity.setZero();
        }
    }
}
