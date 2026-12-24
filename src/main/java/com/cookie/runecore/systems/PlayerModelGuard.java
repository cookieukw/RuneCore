package com.cookie.runecore.systems;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.asset.type.model.config.Model;
import com.hypixel.hytale.server.core.modules.entity.component.ModelComponent;
import com.hypixel.hytale.server.core.modules.entity.player.PlayerSkinComponent;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Logger;

/**
 * Short-lived safety net around projectile casts.
 * <p>
 * Some interaction/effect combinations can replace or clear a caster's {@code ModelComponent}
 * while a projectile is resolving, which makes the player's own character model vanish on the
 * client. RuneCore never intends a Fireball cast to alter the caster's model, so the caster's
 * model is snapshotted at launch time and restored (with a player-skin refresh) if it drifts
 * during the next few seconds.
 */
public final class PlayerModelGuard {

    private static final Logger LOG = Logger.getLogger("RuneCore");
    private static final int WATCH_TICKS = 100;
    private static final Map<String, List<Watch>> WATCHES = new ConcurrentHashMap<>();

    private record Watch(Ref<EntityStore> ref, Model expected, long endTick, String source) {}

    private PlayerModelGuard() {}

    public static void watch(Ref<EntityStore> ref, String source) {
        if (ref == null || !ref.isValid()) return;
        Store<EntityStore> store = ref.getStore();
        if (store == null) return;
        World world = store.getExternalData() != null ? store.getExternalData().getWorld() : null;
        if (world == null) return;
        ModelComponent component = store.getComponent(ref, ModelComponent.getComponentType());
        if (component == null || component.getModel() == null) return;
        List<Watch> watches = WATCHES.computeIfAbsent(world.getName(), ignored -> new CopyOnWriteArrayList<>());
        watches.add(new Watch(ref, component.getModel(), world.getTick() + WATCH_TICKS, source));
    }

    /** Called once per world tick from {@link EffectTickSystemBridge}. */
    public static void tick(World world, Store<EntityStore> store) {
        if (world == null || store == null) return;
        List<Watch> watches = WATCHES.get(world.getName());
        if (watches == null || watches.isEmpty()) return;
        long now = world.getTick();
        for (Watch watch : watches) {
            if (now >= watch.endTick() || !watch.ref().isValid()) {
                watches.remove(watch);
                continue;
            }
            ModelComponent current = store.getComponent(watch.ref(), ModelComponent.getComponentType());
            if (current != null && current.getModel() == watch.expected()) continue;
            watches.remove(watch);
            final Ref<EntityStore> ref = watch.ref();
            final Model expected = watch.expected();
            final String source = watch.source();
            world.execute(() -> {
                if (!ref.isValid()) return;
                Store<EntityStore> currentStore = ref.getStore();
                if (currentStore == null) return;
                ModelComponent latest = currentStore.getComponent(ref, ModelComponent.getComponentType());
                if (latest != null && latest.getModel() == expected) return;
                currentStore.putComponent(ref, ModelComponent.getComponentType(), new ModelComponent(expected));
                PlayerSkinComponent skin = currentStore.getComponent(ref, PlayerSkinComponent.getComponentType());
                if (skin != null) skin.setNetworkOutdated();
                LOG.warning("[RuneCore] Restored player model after " + source + " cast");
            });
        }
    }
}
