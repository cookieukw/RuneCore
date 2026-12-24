package com.cookie.runecore.systems;

import com.hypixel.hytale.component.ComponentAccessor;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.protocol.AnimationSlot;
import com.hypixel.hytale.server.core.entity.AnimationUtils;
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
     * Sends the one-shot cast animation directly to clients as a PlayAnimation packet.
     * <p>
     * Do not start a synthetic {@code InteractionType.Primary} chain with
     * {@code ItemPlayerAnimationsId}/{@code ItemAnimationId} here: that masquerades as the held
     * item's Primary interaction, forces {@code requiresClient} synchronization, and leaves the
     * client with a stale item-animation override that hides the local player's third-person
     * body. {@link AnimationUtils#playAnimation} with {@link AnimationSlot#Action} and
     * {@code includeSelf = true} mirrors Hytale's emote/trigger-volume animation path and never
     * touches interaction or held-item state.
     */
    public static boolean play(@Nonnull Ref<EntityStore> playerRef,
                               @Nonnull ComponentAccessor<EntityStore> accessor,
                               @Nullable String spellId) {
        String rootId = rootInteractionId(spellId);
        if (rootId == null || accessor == null || playerRef == null || !playerRef.isValid()) return false;
        String animationId = spellId.trim().toLowerCase(Locale.ROOT);
        try {
            AnimationUtils.playAnimation(playerRef, AnimationSlot.Action, ANIMATION_SET_ID,
                    animationId, true, accessor);
            LOG.info("[RuneCore] Spell animation sent: " + animationId + " -> "
                    + ANIMATION_SET_ID);
            return true;
        } catch (RuntimeException e) {
            LOG.warning("[RuneCore] Spell animation failed for " + animationId + ": " + e);
            return false;
        }
    }
}
