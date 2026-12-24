package com.cookie.runecore.systems;

import com.cookie.runecore.api.CastContext;
import com.cookie.runecore.api.CastResult;
import com.cookie.runecore.api.Spell;
import com.cookie.runecore.api.SpellTargeting;
import com.cookie.runecore.system.RuneCore;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Queue for spell casts triggered outside a native item interaction (keyboard actions or
 * right-click with an unlocked grimoire). The actual cast runs on the next world tick inside
 * {@link EffectTickSystemBridge}, which provides the {@link CommandBuffer} required by
 * projectile spells.
 */
public final class SpellCastQueue {

    private static final SpellCastQueue INSTANCE = new SpellCastQueue();

    private record Request(PlayerRef playerRef, Ref<EntityStore> ref, String spellId) {}

    private final Map<String, List<Request>> pending = new ConcurrentHashMap<>();

    private SpellCastQueue() {}

    public static SpellCastQueue getInstance() {
        return INSTANCE;
    }

    public void enqueue(World world, PlayerRef playerRef, Ref<EntityStore> ref, String spellId) {
        if (world == null || playerRef == null || ref == null || spellId == null || spellId.isBlank()) return;
        pending.computeIfAbsent(world.getName(), key -> new CopyOnWriteArrayList<>())
                .add(new Request(playerRef, ref, spellId));
    }

    public void process(World world, Store<EntityStore> store, CommandBuffer<EntityStore> commandBuffer) {
        if (world == null || store == null || commandBuffer == null) return;
        List<Request> requests = pending.remove(world.getName());
        if (requests == null || requests.isEmpty()) return;
        for (Request request : requests) {
            try {
                cast(request, world, store, commandBuffer);
            } catch (RuntimeException e) {
                java.util.logging.Logger.getLogger("RuneCore")
                        .warning("[RuneCore] Queued spell cast failed: " + e.getMessage());
            }
        }
    }

    private void cast(Request request, World world, Store<EntityStore> store,
                      CommandBuffer<EntityStore> commandBuffer) {
        Ref<EntityStore> ref = request.ref();
        PlayerRef playerRef = request.playerRef();
        if (ref == null || !ref.isValid() || playerRef == null || !playerRef.isValid()) return;
        if (!SpellHands.mainHandEmpty(store, ref)) return;

        Spell spell = RuneCore.get().getSpell(request.spellId());
        if (spell == null) {
            playerRef.sendMessage(Message.translation("runecore.cast.unknown_spell")
                    .param("spell", request.spellId()));
            return;
        }

        float range = spell.getRange();
        Ref<EntityStore> targetRef;
        if (spell.getProjectileConfigId() != null) {
            targetRef = SpellTargeting.resolve(ref, null, range, store, false);
        } else {
            targetRef = SpellTargeting.resolve(ref, null, range, store, spell.isSelfTargeted());
            if (targetRef == null) {
                playerRef.sendMessage(Message.translation("runecore.cast.no_target"));
                return;
            }
        }

        CastContext ctx = new CastContext(playerRef, targetRef, world, 1.0);
        ctx.metadata.put("commandBuffer", commandBuffer);
        CastResult result = RuneCore.get().castSpellResult(spell.getId(), ctx);
        if (result.success()) {
            SpellFirstPersonAnimations.play(ref, store, spell.getId());
            SpellCameraImpulse.trigger(ref, spell.getId());
            playerRef.sendMessage(Message.translation("runecore.cast.success")
                    .param("spell", spell.getId()));
        } else {
            playerRef.sendMessage(result.toMessage());
        }
    }
}
