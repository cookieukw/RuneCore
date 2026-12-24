package com.cookie.runecore.content;

import com.cookie.runecore.api.CastContext;
import com.cookie.runecore.api.SpellAudio;
import com.cookie.runecore.api.SpellVisuals;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.joml.Vector3d;

/**
 * Approved per-spell VFX and audio cues. Projectile trails/impacts live on their ProjectileConfig
 * and Model assets; this class handles instant/persistent casts and timed signature cues without
 * changing spell damage, costs, cooldowns or targeting.
 */
public final class SpellArt {

    private SpellArt() {}

    public static void cast(String spellId, CastContext ctx) {
        String art = baseSpellId(spellId);
        if (art == null) return;
        // Projectile configs, totem fields and FantasySpellEffects own their presentation.
        switch (art) {
            case "fireball", "toxic_bolt", "frost_bolt", "ice_lance", "wind_blade", "corruption_orb",
                    "healing_totem", "slowness_totem", "chain_lightning",
                    "tornado", "blizzard", "thorns", "vine_prison", "fire_trap", "flamethrower",
                    "summon", "void_portal" -> { return; }
            default -> { }
        }
        final String artSpell = art;
        Ref<EntityStore> casterRef = sourceRef(ctx);
        Ref<EntityStore> targetRef = targetRef(ctx);
        Ref<EntityStore> centerRef = usesCasterCenter(artSpell) && casterRef != null ? casterRef : targetRef;
        if (centerRef == null) centerRef = casterRef;
        if (centerRef == null) return;
        Store<EntityStore> store = centerRef.getStore();
        World world = worldOf(store, ctx);
        if (store == null || world == null) return;

        Ref<EntityStore> center = centerRef;
        world.execute(() -> {
            if (!center.isValid()) return;
            Vector3d pos = SpellVisuals.positionOf(center, store);
            if (pos == null) return;
            Vector3d casterPos = casterRef != null && casterRef.isValid()
                    ? SpellVisuals.positionOf(casterRef, store) : pos;
            applyCast(artSpell, store, pos, casterPos);
        });
    }

    /** Maps rune payload ids to the matching grimoire spell art. */
    public static String baseSpellId(String spellId) {
        if (spellId == null) return null;
        return switch (spellId) {
            case "rune_tornado" -> "tornado";
            case "rune_blizzard" -> "blizzard";
            case "rune_thorns" -> "thorns";
            case "rune_vine_prison" -> "vine_prison";
            case "rune_fire_trap" -> "fire_trap";
            case "rune_flamethrower" -> "flamethrower";
            case "rune_summon" -> "summon";
            case "rune_void_portal" -> "void_portal";
            case "rune_entangling_roots" -> "entangling_roots";
            case "rune_toxic_spores" -> "toxic_spores";
            case "rune_lightning_shock" -> "lightning_shock";
            case "rune_storm" -> "lightning_shock";
            case "rune_chain_lightning" -> "chain_lightning";
            case "rune_ice_lance" -> "ice_lance";
            case "rune_wind_blade" -> "wind_blade";
            case "rune_corruption_orb" -> "corruption_orb";
            case "rune_healing_aura" -> "healing_aura";
            case "rune_vulnerable_mark" -> "vulnerable_mark";
            case "rune_healing_totem" -> "healing_totem";
            case "rune_slowness_totem" -> "slowness_totem";
            case "rune_frost_nova" -> "frost_nova";
            case "rune_purify" -> "purify";
            default -> spellId;
        };
    }

    static boolean usesCasterCenter(String spellId) {
        return switch (spellId) {
            case "mend", "healing_aura", "frost_nova", "purify" -> true;
            default -> false;
        };
    }

    static void applyCast(String spellId, Store<EntityStore> store, Vector3d pos, Vector3d casterPos) {
        switch (spellId) {
            case "mend" -> {
                // Heart pulse: pink hearts ring plus a double-beat heal chime.
                SpellVisuals.spawnRingNow(store, pos, "Hearts_Subtle", 1.8, 10);
                SpellVisuals.spawnRingNow(store, pos, "Hearts_Subtle", 1.0, 6);
                SpellVisuals.spawnParticleNow(store, "Aura_Heal", pos);
                SpellAudio.play(store, "SFX_Potion_Drink_Success", pos);
                SpellAudio.play(store, "SFX_Health_Potion_Low_Drink", pos);
            }
            case "entangling_roots" -> {
                SpellVisuals.spawnRingNow(store, pos, "Block_Break_Branches", 2.2, 10);
                SpellVisuals.spawnParticleNow(store, "Block_Break_Leaves_Round_Light", pos);
                SpellAudio.play(store, "SFX_Emit_Tree_Creak", pos);
                SpellAudio.play(store, "SFX_Branch_Break", pos);
            }
            case "toxic_spores" -> {
                SpellVisuals.spawnParticleNow(store, "Dungeon_Goblin_Spores_Orange", pos);
                SpellVisuals.spawnParticleNow(store, "Effect_Poison", pos);
                SpellVisuals.spawnRingNow(store, pos, "Effect_Poison", 2.0, 8);
                SpellAudio.play(store, "SFX_Mushroom_Break", pos);
                SpellAudio.play(store, "SFX_Effect_Poison_World", pos);
            }
            case "lightning_shock" -> {
                // Vertical blue-white strike from above the target plus distinct thunder crack.
                Vector3d top = new Vector3d(pos.x, pos.y + 8.0, pos.z);
                SpellVisuals.spawnArcNow(store, top, pos, "Lightning", 0.55);
                SpellVisuals.spawnParticleNow(store, "Magic_Hit", pos);
                SpellVisuals.spawnParticleNow(store, "Lightning", pos);
                SpellAudio.play(store, "SFX_Emit_Goblin_Electric_Fence_Zap", pos);
                SpellAudio.play(store, "SFX_Emit_Goblin_Electric_Sparks", pos);
                SpellAudio.play(store, "SFX_Emit_Dungeon_Goblin_Void_Thunder_Deep", pos);
            }
            case "healing_aura" -> {
                SpellVisuals.spawnRingNow(store, pos, "Aura_Heal", 1.9, 10);
                SpellVisuals.spawnParticleNow(store, "Hearts_Subtle", pos);
                SpellAudio.play(store, "SFX_Potion_Drink_Success", pos);
                SpellAudio.play(store, "SFX_Health_Potion_High_Drink", pos);
            }
            case "vulnerable_mark" -> {
                SpellVisuals.spawnParticleNow(store, "Magic_Hit", pos);
                SpellVisuals.spawnRingNow(store, pos, "Effect_Fire", 0.9, 6);
                SpellAudio.play(store, "SFX_Ability_Charged_Shot_Crack", pos);
            }
            case "purify" -> {
                SpellVisuals.spawnRingNow(store, pos, "Ash", 1.6, 10);
                SpellVisuals.spawnParticleNow(store, "Aura_Heal", pos);
                SpellAudio.play(store, "SFX_Emit_Wind_Gusts", pos);
                SpellAudio.play(store, "SFX_Potion_Drink_Success", pos);
            }
            case "frost_nova" -> {
                // Radial crystal crown cue; the effect itself applies the enemy filter and damage.
                SpellVisuals.spawnRingNow(store, pos, "Ability_Ice_Explosion", 5.0, 12);
                SpellAudio.play(store, "SFX_Ice_Ball_Death", pos);
                SpellAudio.play(store, "SFX_Ice_Break", pos);
            }
            default -> { }
        }
    }

    /** Signature timed pulses called by persistent effect buffs (bounded by their tick interval). */
    public static void tick(String spellId, Store<EntityStore> store, Vector3d pos, int tickIndex) {
        if (spellId == null || store == null || pos == null) return;
        switch (spellId) {
            case "healing_aura" -> {
                if (tickIndex % 2 == 0) {
                    SpellVisuals.spawnRingNow(store, pos, "Aura_Heal", 2.2, 8);
                    SpellVisuals.spawnParticleNow(store, "Effect_Heal", pos);
                }
                if (tickIndex % 4 == 0) {
                    SpellAudio.play(store, "SFX_Potion_Drink_Success", pos);
                }
            }
            case "toxic_spores" -> {
                SpellVisuals.spawnParticleNow(store, "Dungeon_Goblin_Spores_Orange", pos);
                SpellVisuals.spawnParticleNow(store, "Effect_Poison", pos);
                if (tickIndex % 2 == 0) {
                    SpellAudio.play(store, "SFX_Mushroom_Break", pos);
                }
            }
            default -> { }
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
