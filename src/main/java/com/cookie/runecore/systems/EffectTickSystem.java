package com.cookie.runecore.systems;

import com.cookie.runecore.api.ActiveBuff;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class EffectTickSystem {

    private static final java.util.logging.Logger LOG =
            java.util.logging.Logger.getLogger("RuneCore");

    private static final EffectTickSystem INSTANCE = new EffectTickSystem();

    private final Map<String, ActiveBuff> activeBuffs = new ConcurrentHashMap<>();
    private final Map<String, Ref<EntityStore>> entityRefs = new ConcurrentHashMap<>();

    private EffectTickSystem() {}

    public static EffectTickSystem getInstance() {
        return INSTANCE;
    }

    public void applyBuff(ActiveBuff buff, Ref<EntityStore> ref) {
        String key = buffKey(buff.playerId, buff.effectId);
        ActiveBuff existing = activeBuffs.get(key);
        if (existing != null && existing != buff && !existing.isExpired()) {
            // Refreshing an active HoT/field/lock keeps the elapsed phase (so recasting Mend
            // does not waste the regeneration timer) and never shortens a longer remaining
            // duration. The new buff owns the callbacks from here on; the replaced one is not
            // expired separately because its cleanup is keyed on the same effect id.
            buff.ticksSinceLastApply = existing.ticksSinceLastApply;
            buff.remainingTicks = Math.max(buff.remainingTicks, existing.remainingTicks);
        }
        activeBuffs.put(key, buff);
        if (ref != null) {
            entityRefs.put(key, ref);
        }
    }

    public void cancelBuff(String playerId, String effectId) {
        String key = buffKey(playerId, effectId);
        ActiveBuff removed = activeBuffs.remove(key);
        Ref<EntityStore> ref = entityRefs.remove(key);
        if (removed != null) {
            try {
                removed.expire(ref);
            } catch (RuntimeException e) {
                LOG.warning("expiry callback failed while cancelling '" + key + "': " + e);
            }
        }
    }

    /** Removes one buff and runs its expiry/revert callback (used by demo cleanup). */
    public void cancelBuffAndExpire(String playerId, String effectId) {
        cancelBuff(playerId, effectId);
    }

    public void cancelAllBuffs(String playerId) {
        String prefix = playerId + "|";
        for (Map.Entry<String, ActiveBuff> entry : activeBuffs.entrySet()) {
            if (!entry.getKey().startsWith(prefix)) continue;
            try {
                // Cancelling must revert, not just forget.
                entry.getValue().expire(entityRefs.get(entry.getKey()));
            } catch (RuntimeException e) {
                LOG.warning("expiry callback failed while cancelling '" + entry.getKey() + "': " + e);
            }
        }
        activeBuffs.entrySet().removeIf(e -> e.getKey().startsWith(prefix));
        entityRefs.entrySet().removeIf(e -> e.getKey().startsWith(prefix));
    }

    public boolean hasBuff(String playerId, String effectId) {
        return activeBuffs.containsKey(buffKey(playerId, effectId));
    }

    public ActiveBuff getBuff(String playerId, String effectId) {
        return activeBuffs.get(buffKey(playerId, effectId));
    }

    public List<ActiveBuff> getBuffsForPlayer(String playerId) {
        String prefix = playerId + "|";
        return activeBuffs.entrySet().stream()
                .filter(e -> e.getKey().startsWith(prefix))
                .map(Map.Entry::getValue)
                .collect(Collectors.toList());
    }

    public void tick(com.hypixel.hytale.server.core.universe.world.World world) {
        SpellCameraImpulse.tick();
        Iterator<Map.Entry<String, ActiveBuff>> it = activeBuffs.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, ActiveBuff> entry = it.next();
            String key = entry.getKey();
            ActiveBuff buff = entry.getValue();
            Ref<EntityStore> ref = entityRefs.get(key);

            if (ref == null || !ref.isValid()) {
                // The entity is gone (death, disconnect, chunk unload). Still run the expiry
                // callback: cleanup keyed on the player UUID rather than the ref — invisibility
                // being the obvious case — would otherwise never happen, leaving global state
                // behind for the rest of the session.
                buff.expire(ref);
                it.remove();
                entityRefs.remove(key);
                continue;
            }

            // Only tick if the entity belongs to the world currently being ticked
            Store<EntityStore> store = ref.getStore();
            World entityWorld = store != null && store.getExternalData() != null ? store.getExternalData().getWorld() : null;
            if (entityWorld == null || !entityWorld.getName().equals(world.getName())) {
                continue;
            }

            boolean alive;
            try {
                alive = buff.tick(ref);
            } catch (IllegalStateException ex) {
                // Entity invalidated mid-tick (shutdown race condition) — discard the buff, but
                // still let it clean up after itself.
                try {
                    buff.expire(ref);
                } catch (RuntimeException cleanupFailure) {
                    LOG.warning("expiry callback failed for buff '" + key + "': " + cleanupFailure);
                }
                it.remove();
                entityRefs.remove(key);
                continue;
            }
            if (!alive) {
                it.remove();
                entityRefs.remove(key);
            }
        }
    }

    private String buffKey(String playerId, String effectId) {
        return playerId + "|" + effectId;
    }
}
