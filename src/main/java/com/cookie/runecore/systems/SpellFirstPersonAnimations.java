package com.cookie.runecore.systems;

import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.server.core.entity.InteractionChain;
import com.hypixel.hytale.server.core.entity.InteractionContext;
import com.hypixel.hytale.server.core.entity.InteractionManager;
import com.hypixel.hytale.server.core.modules.interaction.InteractionModule;
import com.hypixel.hytale.server.core.modules.interaction.interaction.config.RootInteraction;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Locale;
import java.util.Set;
import java.util.logging.Logger;

/**
 * Starts the client-synced, server-owned interaction that plays a spell's unique
 * first-person arm gesture. The animation itself is data-driven through the
 * {@code RuneCore_SpellFirstPerson} ItemPlayerAnimations set and the
 * {@code Root_RuneCore_SpellAnim_<spell>} root interactions.
 */
public final class SpellFirstPersonAnimations {

    private static final Logger LOG = Logger.getLogger("RuneCore");

    public static final String ANIMATION_SET_ID = "RuneCore_SpellFirstPerson";
    public static final String ROOT_PREFIX = "Root_RuneCore_SpellAnim_";
    public static final Set<String> SPELL_IDS = Set.of(
            "fireball", "toxic_bolt", "frost_bolt", "mend", "entangling_roots", "toxic_spores",
            "lightning_shock", "ice_lance", "wind_blade", "corruption_orb", "healing_aura",
            "vulnerable_mark", "healing_totem", "slowness_totem", "chain_lightning", "frost_nova",
            "purify", "tornado", "blizzard", "thorns", "vine_prison", "fire_trap",
            "flamethrower", "summon", "void_portal"
    );

    private SpellFirstPersonAnimations() {
    }

    public static String rootInteractionId(@Nullable String spellId) {
        if (spellId == null) return null;
        String normalized = spellId.trim().toLowerCase(Locale.ROOT);
        if (!SPELL_IDS.contains(normalized)) return null;
        StringBuilder pascal = new StringBuilder();
        for (String part : normalized.split("_")) {
            if (pascal.length() > 0) pascal.append('_');
            if (!part.isEmpty()) {
                pascal.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
            }
        }
        return ROOT_PREFIX + pascal;
    }

    /**
     * Queues a client-synced interaction chain for the spell animation. Must be called on the
     * world thread while the player entity is valid. Failures are non-fatal: the spell cast
     * itself is handled elsewhere.
     */
    public static boolean play(@Nonnull Ref<EntityStore> playerRef,
                               @Nonnull ComponentAccessor<EntityStore> accessor,
                               @Nullable String spellId) {
        String rootId = rootInteractionId(spellId);
        if (rootId == null || accessor == null || playerRef == null || !playerRef.isValid()) return false;
        InteractionManager manager = accessor.getComponent(playerRef, InteractionModule.get().getInteractionManagerComponent());
        if (manager == null) {
            LOG.warning("[RuneCore] Spell animation skipped (no interaction manager): " + rootId);
            return false;
        }
        RootInteraction root = RootInteraction.getAssetMap().getAsset(rootId);
        if (root == null) {
            LOG.warning("[RuneCore] Spell animation root not found: " + rootId);
            return false;
        }
        try {
            InteractionContext context = InteractionContext.forInteraction(manager, playerRef, InteractionType.Primary, accessor);
            InteractionChain chain = manager.initChain(InteractionType.Primary, context, root, true);
            manager.queueExecuteChain(chain);
            LOG.info("[RuneCore] Spell animation queued: " + spellId + " -> " + rootId);
            return true;
        } catch (RuntimeException e) {
            LOG.warning("[RuneCore] Spell animation failed for " + rootId + ": " + e);
            return false;
        }
    }
}
