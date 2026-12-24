# 📖 RuneCore — Technical API Reference

> **Package:** `com.cookie.runecore`
> **Target:** Hytale Server Modding API
> **Version:** In Development

This document covers every public class, method, parameter, and return type of the RuneCore API. It is intended for experienced modders who want full technical detail.

---

## Table of Contents

1. [RuneCore (Engine)](#1-runecore-engine)
2. [CastContext](#2-castcontext)
3. [RuneEffect](#3-runeeffect)
4. [ActiveBuff & Builder](#4-activebuff)
5. [Spell](#5-spell)
6. [Essence](#6-essence)
7. [GameResource](#7-gameresource)
8. [RuneElement](#8-runeelement)
9. [IEffectAction](#9-ieffectaction)
10. [PlayerStats](#10-playerstats)
11. [PlayerDataComponent](#11-playerdatacomponent)
12. [EffectHelper](#12-effecthelper)
13. [MovementHelper](#13-movementhelper)
14. [StatusEffectHelper](#14-statuseffecthelper)
15. [VisualEffectHelper](#15-visualeffecthelper)
16. [StatHelper](#16-stathelper)
17. [EffectTickSystem](#17-effectticksystem)
18. [Event System](#18-event-system)
19. [RuneAttributes](#19-runeattributes)
20. [RuneAttribute & AttributeRegistry](#20-runeattribute--attributeregistry)
21. [AttributeContainer](#21-attributecontainer)
22. [CombatStats](#22-combatstats)
23. [DamagePipeline & DamageStage](#23-damagepipeline--damagestage)
24. [CastResult](#24-castresult)
25. [SpellTargeting](#25-spelltargeting)
26. [Native Ability Runes & Grimoire](#26-native-ability-runes--grimoire)
27. [PassiveRuneConfig & PassiveRuneSystem](#27-passiveruneconfig--passiverunesystem)
28. [World Magic, Fantasy Spells and RuneAlchemy Extensions](#28-world-magic-fantasy-spells-and-runealchemy-extensions)
29. [Server Commands, Build and Asset Tools](#29-server-commands-build-and-asset-tools)

---

## 1. RuneCore (Engine)

**File:** `system/RuneCore.java`
**Pattern:** Singleton

The central registry and execution engine. All essences, effects, spells, and resources are registered here.

### Getting the Instance

```java
RuneCore core = RuneCore.get();
```

### Methods

| Method | Parameters | Return | Description |
|---|---|---|---|
| `get()` | — | `RuneCore` | Returns the singleton instance. |
| `initDefaults()` | — | `void` | Registers default mana resource (`arcane_mana`, max 100, regen 5) and loads all `Core*` content classes. |
| `registerEssence(essence)` | `Essence essence` | `void` | Registers an essence by its `id`. |
| `registerResource(res)` | `GameResource res` | `void` | Registers a game resource by its `id`. |
| `registerEffect(effect)` | `RuneEffect effect` | `void` | Registers an effect by its `id`. |
| `registerSpell(spell)` | `Spell spell` | `void` | Registers a spell by its `id`. |
| `registerGrimoire(itemId, spellIds)` | `String itemId`, `List<String> spellIds` | `void` | Registers a grimoire item id (case-insensitive) to an ordered spell list. |
| `getGrimoireSpells(itemId)` | `String itemId` | `List<String>` | Resolves the spell list for a held book/grimoire. Unknown items containing `grimoire` or `spellbook` fall back to the default `runecore_grimoire` list. |
| `hasGrimoire(itemId)` | `String itemId` | `boolean` | Whether the item id resolves to a non-empty grimoire spell list. |
| `getSpell(id)` / `getSpells()` | `String id` | `Spell` / `Collection<Spell>` | Looks up registered spells. |
| `getEssencesForElement(element)` | `RuneElement element` | `List<Essence>` | Returns registered essences for an element. |
| `getEffect(id)` | `String id` | `RuneEffect` or `null` | Looks up a registered effect. |
| `castSpell(spellId, ctx)` | `String spellId`, `CastContext ctx` | `boolean` | Backwards-compatible wrapper around `castSpellResult`. |
| `castSpellResult(spellId, ctx)` | `String spellId`, `CastContext ctx` | `CastResult` | Executes the full spell pipeline and returns a success/failure result with a player-facing reason. |
| `getRemainingCooldownTicks(playerId, spellId)` | `UUID`, `String` | `int` | Remaining cooldown in ticks for a player and spell. |
| `clearCooldowns(playerId)` | `UUID` | `void` | Clears all spell cooldowns for a player (called on disconnect). |
| `on(eventType, listener)` | `String eventType`, `Consumer<CastContext> listener` | `void` | Subscribes to a spell lifecycle event. |

### Spell Casting Pipeline

When `castSpellResult()` is called, the following happens in order:

```
1. Spell lookup                         → failure("Unknown spell: ...") if missing
2. spell.checkConditions(ctx)            → failure if predicate returns false
3. Resource validation (player casts):
   - cooldown check                       → failure("On cooldown (Xs).")
   - mana check against native EntityStatMap
   - essence check across hotbar/storage/backpack/utility
   - consume mana and the matching essence items only after all checks pass
4. emit("spell:pre_cast")
5. emit("resource:consume")
6. For each effect in spell.getEffectIds():
   - apply per-effect duration override + durationMultiplier metadata
   - effect.execute(ctx)
   - emit("effect:applied")
7. Record cooldown (unless ctx.metadata["nativeAbility"] == true)
8. emit("spell:post_cast")
9. return CastResult.ok("Cast <spellId>")
```

Native ability rune casts set `ctx.metadata["nativeAbility"] = Boolean.TRUE` because Hytale's ability chain already paid mana and handled cooldown.

---

## 2. CastContext

**File:** `api/CastContext.java`

Transient state object passed through the entire spell pipeline. Shared between all effects within a single cast.

### Constructor

```java
new CastContext(PlayerRef source, Object target, World world, double power)
```

### Fields (all `public`)

| Field | Type | Description |
|---|---|---|
| `source` | `PlayerRef` | The caster. |
| `target` | `Object` | The target. Usually a `Ref<EntityStore>` for entities. |
| `world` | `World` | The game world instance. |
| `power` | `double` | Multiplier for effect strength. Can be modified by event listeners. |
| `metadata` | `Map<String, Object>` | Shared key-value store for passing data between effects in the same spell. |

### Methods

| Method | Return | Description |
|---|---|---|
| `getOwner()` | `PlayerRef` | Alias for `source`. |

### Usage Example

```java
CastContext ctx = new CastContext(playerRef, targetEntityRef, world, 1.5);
ctx.metadata.put("custom_flag", true);
```

---

## 3. RuneEffect

**File:** `api/RuneEffect.java`

The logic unit of the system. Represents a single effect that can be instant or duration-based.

### Constructors

```java
// Duration-based effect (no action yet, configure with builder methods)
new RuneEffect(String id, int defaultDurationTicks)

// Instant or timed with inline action
new RuneEffect(String id, boolean isInstant, int durationTicks, IEffectAction action)

// Native Hytale entity effect wrapper
new RuneEffect(String id, String nativeEffectId, int durationTicks)
```

### Builder Methods (Fluent API)

All return `this` for chaining.

| Method | Parameter | Description |
|---|---|---|
| `withBuff(factory)` | `Function<CastContext, ActiveBuff>` | Registers a buff factory. When `execute()` is called, produces an `ActiveBuff` and registers it in `EffectTickSystem`. |
| `withAction(action)` | `IEffectAction` | Sets the instant action lambda. |
| `withNativeEffect(id)` | `String nativeEffectId` | Sets a native Hytale `EntityEffect` to apply (e.g., `"Speed"`, `"Poison"`). |
| `withAsset(path)` | `String assetPath` | Sets the asset path. Also sets `nativeEffectId` if not already set. |
| `withAmplifier(amp)` | `int amplifier` | Sets the amplifier level. |

### Execution Flow

When `execute(CastContext ctx)` is called:

```
1. If action != null      → action.apply(ctx)
2. If buffFactory != null  → creates ActiveBuff (duration adjusted by effectiveDurationTicks),
                             registers in EffectTickSystem
3. If nativeEffectId != null && target is Ref → applies native Hytale effect
   (tries bare name first, then "runecore:" prefix; duration adjusted by effectiveDurationTicks)
```

### Duration metadata

`effectiveDurationTicks(ctx)` starts from `defaultDurationTicks` and applies:

| `ctx.metadata` key | Type | Meaning |
|---|---|---|
| `durationOverrideTicks` | `Integer` | Per-cast override set by `Spell.addEffect(id, ticks)` or `RuneCommand effect <id> <duration>`. |
| `commandBuffer` | `CommandBuffer<EntityStore>` | Interaction command buffer passed by `RuneCoreGrimoireCastInteraction` for projectile spawning. |
| `durationMultiplier` | `Float` | Multiplier supplied by native support runes (`Extended`) through `ImpactModifiers`. |

A zero base duration stays zero; `durationMultiplier` only scales positive durations.

### Getters

| Method | Return |
|---|---|
| `getId()` | `String` |
| `getDurationTicks()` | `int` |
| `isInstant()` | `boolean` |
| `getAmplifier()` | `int` |
| `getAssetPath()` | `String` |

### Example: Custom Poison Effect

```java
RuneEffect poison = new RuneEffect("poison", false, 200, null)
    .withNativeEffect("Poison")
    .withBuff(ctx -> ActiveBuff.builder(
            ctx.source.getUuid().toString(), "poison", 200)
        .interval(25)
        .onTick(ref -> StatHelper.subtractHealth(ref, 1.0f))
        .onExpire(ref -> System.out.println("Poison expired"))
        .build()
    );
```

---

## 4. ActiveBuff

**File:** `api/ActiveBuff.java`

Represents a ticking buff/debuff attached to a player. Managed by `EffectTickSystem`.

### Fields

| Field | Type | Description |
|---|---|---|
| `effectId` | `String` (final) | The effect identifier. |
| `playerId` | `String` (final) | UUID string of the affected player. |
| `remainingTicks` | `int` | Ticks left before expiry. Decremented each tick. |
| `intervalTicks` | `int` (final) | How often `onTick` fires (every N ticks). `0` = never. |
| `ticksSinceLastApply` | `int` | Counter since last `onTick` call. |

### Method: `tick(Ref<EntityStore> ref)`

Called every server tick by `EffectTickSystem`.

**Returns:** `true` if buff is still alive, `false` if expired (will be removed).

**Logic:**
```
remainingTicks--
ticksSinceLastApply++
if ticksSinceLastApply >= intervalTicks → reset counter, call onTick
if remainingTicks <= 0 → call onExpire, return false
```

### Builder Pattern

```java
ActiveBuff buff = ActiveBuff.builder(playerId, effectId, durationTicks)
    .interval(25)                          // fire onTick every 25 ticks
    .onTick(ref -> { /* damage/heal */ })  // called every interval
    .onExpire(ref -> { /* cleanup */ })    // called on expiry
    .build();
```

| Builder Method | Parameter | Description |
|---|---|---|
| `interval(ticks)` | `int` | Sets tick interval. |
| `onTick(action)` | `Consumer<Ref<EntityStore>>` | Lambda executed every interval. |
| `onExpire(action)` | `Consumer<Ref<EntityStore>>` | Lambda executed on buff expiry. |
| `build()` | — | Returns the constructed `ActiveBuff`. |

---

## 5. Spell

**File:** `api/Spell.java`

Blueprint that connects costs, conditions, and effects.

### Constructor

```java
new Spell(String id, Predicate<CastContext> conditions)
```

The `conditions` predicate is checked before casting. Return `false` to block the cast.

### Methods (Fluent)

| Method | Parameters | Return | Description |
|---|---|---|---|
| `addCost(resourceId, amount)` | `String`, `int` | `Spell` | Adds a resource cost (e.g., `"mana"`, `10`). |
| `addEssenceRequirement(element, amount)` | `RuneElement`, `int` | `Spell` | Adds an essence cost by element. |
| `addEffect(effectId)` | `String` | `Spell` | Adds an effect to execute on cast. |
| `addEffect(effectId, durationTicks)` | `String`, `int` | `Spell` | Adds an effect with a per-effect duration override (still scaled by `durationMultiplier`). |
| `cooldown(ticks)` | `int` | `Spell` | Sets the spell cooldown in ticks (negative values clamp to 0). |
| `selfTarget()` | — | `Spell` | Marks the spell as affecting the caster instead of the aimed target. |
| `projectile(configId)` | `String` | `Spell` | Marks the spell as a projectile cast using the named `ProjectileConfig` asset. |

### Getters

| Method | Return |
|---|---|
| `getId()` | `String` |
| `getResourceCost()` | `Map<String, Integer>` |
| `getEssenceCost()` | `Map<RuneElement, Integer>` |
| `getEffectIds()` | `List<String>` |
| `getCooldownTicks()` | `int` |
| `isSelfTargeted()` | `boolean` |
| `getProjectileConfigId()` | `String` or `null` |
| `getEffectDurationTicks(effectId)` | `Integer` or `null` |
| `checkConditions(ctx)` | `boolean` |

Resource keys `"mana"` and `"arcane_mana"` are both treated as the native mana stat. Essence requirements are validated and consumed from the player's hotbar, storage, backpack and utility containers.

### Full Example

```java
Spell fireball = new Spell("fireball", ctx -> ctx.target != null)
    .addCost("mana", 15)
    .addEssenceRequirement(RuneElement.FIRE, 1)
    .cooldown(40)
    .addEffect("explosion")
    .addEffect("burn", 100);

RuneCore.get().registerSpell(fireball);
```

---

## 6. Essence

**File:** `api/Essence.java` — Java `record`

```java
public record Essence(String id, RuneElement element, int tier, double stability, Set<String> tags)
```

### Compact Constructor

```java
new Essence("fire_T1", RuneElement.FIRE, 1)
// stability defaults to 1.0, tags defaults to empty HashSet
```

| Field | Type | Description |
|---|---|---|
| `id` | `String` | Unique identifier (e.g., `"essence_fire_weak"`). |
| `element` | `RuneElement` | Elemental category. |
| `tier` | `int` | Power level (1, 2, 3...). |
| `stability` | `double` | Fizzle rate modifier. Default `1.0`. |
| `tags` | `Set<String>` | Custom tags for categorization. |

---

## 7. GameResource

**File:** `api/GameResource.java` — Java `record`

```java
public record GameResource(String id, double max, double regenRate, String overflowPenalty)
```

| Field | Type | Description |
|---|---|---|
| `id` | `String` | Unique identifier (e.g., `"arcane_mana"`). |
| `max` | `double` | Maximum cap. |
| `regenRate` | `double` | Passive regen per tick. |
| `overflowPenalty` | `String` | Penalty type when exceeding max (e.g., `"burnout"`, `"none"`). |

---

## 8. RuneElement

**File:** `api/RuneElement.java` — `enum`

```java
// Basic
FIRE, EARTH, WIND, WATER, ICE, LIGHTNING
// Advanced
LIGHT, SHADOW, LIFE, DEATH, MIND, BLOOD
// Unstable
CHAOS, AETHER, VOID, TIME
// Chemical
METAL, CRYSTAL, POISON, ACID
```

---

## 9. IEffectAction

**File:** `api/IEffectAction.java` — `@FunctionalInterface`

```java
void apply(CastContext ctx);
```

Lambda that contains the actual game logic for an effect.

```java
IEffectAction heal = (ctx) -> {
    Ref<EntityStore> ref = (Ref<EntityStore>) ctx.target;
    StatHelper.addHealth(ref, (float)(4.0 * ctx.power));
};
```

---

## 10. PlayerStats

**File:** `api/PlayerStats.java`

Wrapper for manipulating entity stats (health, mana, stamina, speed) via Hytale's `EntityStatMap` and `MovementManager`.

### Constructors

```java
new PlayerStats(Ref<EntityStore> playerRef)
new PlayerStats(PlayerRef playerRef)   // convenience, calls .getReference()
```

### Constants

| Constant | Value | Description |
|---|---|---|
| `DEFAULT_SPEED` | `5.5f` | Default walk speed. |
| `MIN_SPEED` | `0.0f` | Floor for speed clamping. |
| `MAX_SPEED` | `100.0f` | Ceiling for speed clamping. |
| `MAX_STAT` | `1000.0f` | Ceiling for all stats. |

### Health Methods

| Method | Parameter | Description |
|---|---|---|
| `getHealth()` | — | Returns `CompletableFuture<Float>`. |
| `addHealth(amount)` | `float` | Adds HP (clamped to `MAX_STAT`). |
| `setHealth(amount)` | `float` | Sets HP directly. |
| `subtractHealth(amount)` | `float` | Removes HP (clamped to `0`). |

### Mana Methods

| Method | Parameter | Description |
|---|---|---|
| `getMana()` | — | Returns `CompletableFuture<Float>`. |
| `getMaxMana()` | — | Returns `CompletableFuture<Float>` (hardcoded `100f`). |
| `addMana(amount)` | `float` | Adds mana. |
| `setMana(amount)` | `float` | Sets mana. |
| `subtractMana(amount)` | `float` | Removes mana. |

### Stamina Methods

| Method | Parameter | Description |
|---|---|---|
| `getStamina()` | — | Returns `CompletableFuture<Float>`. |
| `addStamina(amount)` | `float` | Adds stamina. |
| `setStamina(amount)` | `float` | Sets stamina. |
| `subtractStamina(amount)` | `float` | Removes stamina. |

### Speed Methods

| Method | Parameter | Description |
|---|---|---|
| `getSpeed()` | — | Returns `CompletableFuture<Float>` via `MovementManager`. |
| `addSpeed(amount)` | `float` | Increases base speed. |
| `setSpeed(amount)` | `float` | Sets base speed (clamped `0–100`). |
| `subtractSpeed(amount)` | `float` | Decreases base speed. |
| `resetSpeed()` | — | Resets to `DEFAULT_SPEED` (`5.5`). |

> **Note:** All stat modifications are scheduled on the world thread via `world.execute()` and sync movement changes to the client via `UpdateMovementSettings` packet.

---

## 11. PlayerDataComponent

**File:** `api/PlayerDataComponent.java`

Persistent component attached to entities via Hytale's ECS. Stores RuneCore-specific player state that survives across ticks.

**Component ID:** `"runecore:player_data"`

### Persisted Fields

| Field | Type | Default | Description |
|---|---|---|---|
| `mana` | `float` | `100.0` | Current mana. |
| `maxMana` | `float` | `100.0` | Mana ceiling. |
| `activeGrimoireId` | `String` | `null` | ID of equipped grimoire. |
| `activeSpellIndex` | `int` | `0` | Selected spell slot; only meaningful when `explicitSpellSelection` is true (or a migrated non-zero legacy index). |
| `explicitSpellSelection` | `boolean` (`ExplicitSpellSelection` in codec) | `false` | Whether the player explicitly picked a spell. Fresh players and legacy index `0` without the flag have no selected spell; legacy non-zero indexes are migrated to `true`. |
| `frozen` | `boolean` | `false` | Frozen state flag. |
| `frozenRotX/Y/Z` | `float` | `0.0` | Saved rotation when frozen. |
| `nausea` | `boolean` | `false` | Nausea state flag. |
| `nauseaTime` | `float` | `0.0` | Accumulated nausea time for camera rotation. |
| `blinded` | `boolean` | `false` | Blindness state flag. |
| `glowing` | `boolean` | `false` | Glowing state flag. |
| `nightVision` | `boolean` | `false` | Night vision state flag. |

All fields have standard getter/setter pairs. Data is serialized via `BuilderCodec`.

---

## 12. EffectHelper

**File:** `api/EffectHelper.java`

Shared utilities used by all effect helper classes. Contains movement modification, HUD updates, particle spawning, and world-thread execution.

### Constants

| Constant | Value |
|---|---|
| `DEFAULT_SPEED` | `5.5f` |
| `DEFAULT_JUMP_FORCE` | `8.0f` |
| `DEFAULT_MASS` | `1.0f` |
| `DEFAULT_DRAG` | `0.05f` |
| `DEFAULT_AIR_DRAG_MAX` | `0.08f` |

### Public Methods

| Method | Parameters | Description |
|---|---|---|
| `modifyMovement(ref, modifier)` | `Ref<EntityStore>`, `MovementModifier` | Safely modifies movement settings on the world thread and syncs to client. |
| `worldExecute(ref, action)` | `Ref<EntityStore>`, `Runnable` | Runs a `Runnable` on the world thread with entity validity check. |
| `applyVisualEffect(ref, effectId, durationSeconds)` | `Ref<EntityStore>`, `String`, `float` | Applies a native `EntityEffect` on the world thread (bare id, then `runecore:` fallback). |
| `removeVisualEffect(ref, effectId)` | `Ref<EntityStore>`, `String` | Removes a native `EntityEffect` before its duration ends. |

### MovementModifier Interface

```java
@FunctionalInterface
public interface MovementModifier {
    void apply(MovementSettings settings);
}
```

### Usage

```java
EffectHelper.modifyMovement(ref, settings -> {
    settings.baseSpeed = 10.0f;
    settings.jumpForce = 15.0f;
});
```

### HUD utility

`EffectHelper.updateHud(ref, action)` updates the connected player's custom HUD only; it does not
apply gameplay effects. Invoke it on the world thread. Missing players/HUD managers are ignored.

### Package-Private Utilities (used by sibling helpers)

| Method | Description |
|---|---|
| `syncSettings(store, ref, settings)` | Sends `UpdateMovementSettings` packet to client. |
| `spawnParticleEffect(ref, particleId)` | Spawns particle at entity position. |
| `spawnParticleEffect(ref, id, offX, offY, offZ)` | Spawns particle with offset. |
| `getEffectIndex(id)` | Looks up `EntityEffect` asset index with `runecore:` fallback. |
| `sendCameraLock(playerRef, locked)` | Locks/unlocks player camera rotation. |

---

## 13. MovementHelper

**File:** `api/MovementHelper.java`

Static helpers for movement-based status effects.

| Method | What it does |
|---|---|
| `applySlowness(ref)` | `baseSpeed -= 2.0` (min `1.0`). |
| `revertSlowness(ref)` | `baseSpeed += 2.0`. |
| `applyJumpBoost(ref)` | `jumpForce += 5.0`. |
| `revertJumpBoost(ref)` | `jumpForce -= 5.0` (min `DEFAULT_JUMP_FORCE`). |
| `applyHighJump(ref)` | `jumpForce += 10.0`. |
| `revertHighJump(ref)` | `jumpForce -= 10.0` (min `DEFAULT_JUMP_FORCE`). |
| `applySlowFalling(ref)` | `mass=0.15`, `airDragMax=0.6`, `airDragMaxSpeed=0.5`. |
| `revertSlowFalling(ref)` | Resets mass, drag to defaults. |
| `applyLevitation(ref)` | `invertedGravity=true`, `mass=0.05`, `airDragMax=3.5`. |
| `revertLevitation(ref)` | Resets defaults, clears velocity, clears ghost inputs. |
| `applyFrozen(ref)` | Saves rotation, locks camera, sets `frozen=true`, shows HUD. |
| `revertFrozen(ref)` | Unlocks camera, sets `frozen=false`, hides HUD. |
| `onFrozenTick(ref)` | Forces saved rotation each tick + spawns `hytale:ice_shards` particles. |

---

## 14. StatusEffectHelper

**File:** `api/StatusEffectHelper.java`

Static helpers for gameplay status effects.

### Bleeding

| Method | Description |
|---|---|
| `applyBleeding(ref)` | Shows bleeding HUD indicator. |
| `revertBleeding(ref)` | Hides bleeding HUD indicator. |
| `onBleedingTick(ref)` | Spawns blood particles at chest height (0.8–1.5m). |

### Burn

| Method | Description |
|---|---|
| `applyBurn(ref)` | Shows burning HUD indicator. |
| `revertBurn(ref)` | Hides burning HUD indicator. |

### Nausea

| Method | Description |
|---|---|
| `applyNausea(ref)` | Sets `nausea=true` in `PlayerDataComponent`, shows HUD. |
| `revertNausea(ref)` | Resets camera to first-person, removes native `Nausea` effect, hides HUD. |
| `onNauseaTick(ref)` | Increments `nauseaTime`, rotates camera: `yaw = (time * 4) % 360`, `pitch = sin(time * 0.15) * 20`. |

### Haste

| Method | Description |
|---|---|
| `applyHaste(ref)` | Applies/refreshes native `Haste` for 60s and shows HUD. `MiningEffectSystem` multiplies actual block damage by `1.5`. |
| `revertHaste(ref)` | Removes the native effect and hides HUD. |

### Mining Fatigue

| Method | Description |
|---|---|
| `applyMiningFatigue(ref)` | Applies/refreshes native `Mining_Fatigue` for 60s and shows HUD. Actual block damage is multiplied by `0.3`. |
| `revertMiningFatigue(ref)` | Removes the native effect and hides HUD. |

Neither effect changes stamina, walking speed or attack animation speed. For timed casts with
custom HUD cleanup, use the registered `RuneEffect` instead of invoking a helper without its
matching revert. See [status effects](STATUS_EFFECTS.md).

### Strength, Weakness and Resistance

| Method | Description |
|---|---|
| `applyStrength(ref)` / `revertStrength(ref)` | Applies native `Strength` for 60s / removes it: +20% outgoing Physical/Projectile damage. |
| `applyWeakness(ref)` / `revertWeakness(ref)` | Applies native `Weakness` for 30s / removes it: -20% outgoing Physical/Projectile damage. |
| `applyResistance(ref)` / `revertResistance(ref)` | Applies native `Resistance` for 60s / removes it: 20% native resistance for Physical/Projectile/Elemental/Environmental causes. |

These effects do not change maximum health. Reapplication overwrites the same native effect id.
RuneCore's base damage calculation runs before the engine's native damage filters.

### Invisibility

| Method | Description |
|---|---|
| `applyInvisibility(ref)` | Calls `hidePlayer(uuid)` on all observers in the world. |
| `revertInvisibility(ref)` | Calls `showPlayer(uuid)` on all observers in the world. |

---

## 15. VisualEffectHelper

**File:** `api/VisualEffectHelper.java`

Static helpers for visual effects (light, vision).

### Glowing

| Method | Description |
|---|---|
| `applyGlowing(ref)` | Adds `DynamicLight(radius=1, R=32, G=32, B=0)` (subtle yellow). Sets `glowing=true`. Shows HUD. |
| `revertGlowing(ref)` | Removes `DynamicLight`, removes native `Glowing` effect. Hides HUD. |

### Night Vision

| Method | Description |
|---|---|
| `applyNightVision(ref)` | Adds `DynamicLight(radius=-1, R=-1, G=-1, B=-1)` (full bright white). Sets `nightVision=true`. Shows HUD. |
| `revertNightVision(ref)` | Removes `DynamicLight`, removes native `NightVision` effect. Hides HUD. |

### Blindness

| Method | Description |
|---|---|
| `applyBlindness(ref)` | Sets `blinded=true` in `PlayerDataComponent`. Shows HUD. |
| `revertBlindness(ref)` | Sets `blinded=false`. Removes native `Blindness` effect. Hides HUD. |

---

## 16. StatHelper

**File:** `api/StatHelper.java`

Direct stat manipulation utilities.

### HP Methods

| Method | Parameters | Description |
|---|---|---|
| `addHealth(ref, amount)` | `Ref<EntityStore>`, `float` | Heals (clamped to the entity's Health stat min/max). |
| `subtractHealth(ref, amount)` | `Ref<EntityStore>`, `float` | Damages (clamped to the entity's Health stat min/max). |

### Stat Modifier Methods

| Method | Parameters | Description |
|---|---|---|
| `applyStatModifier(ref, statId, modId, value, type)` | `Ref`, `String`, `String`, `float`, `CalculationType` | Applies a named `StaticModifier` to a stat. |
| `removeStatModifier(ref, statId, modId)` | `Ref`, `String`, `String` | Removes a named modifier. |

**CalculationType values:** `MULTIPLICATIVE`, `ADDITIVE`

> **Note:** Haste, Mining Fatigue, Strength, Weakness and Resistance are native `EntityEffect`
> assets, not stat modifiers. Attack/mining speed are not built-in entity stats. See
> [status effects](STATUS_EFFECTS.md).

### Example

```java
// +20 maximum health; this is an actual registered native entity stat.
StatHelper.applyStatModifier(ref, "Health", "mymod:extra_health",
    20f, StaticModifier.CalculationType.ADDITIVE);

// Remove it later
StatHelper.removeStatModifier(ref, "Health", "mymod:extra_health");
```

---

## 17. EffectTickSystem

**File:** `systems/EffectTickSystem.java`
**Pattern:** Singleton

Manages all active `ActiveBuff` instances. Called every server tick.

### Methods

| Method | Parameters | Return | Description |
|---|---|---|---|
| `getInstance()` | — | `EffectTickSystem` | Singleton access. |
| `applyBuff(buff, ref)` | `ActiveBuff`, `Ref<EntityStore>` | `void` | Registers a buff. Key = `playerId\|effectId`. |
| `cancelBuff(playerId, effectId)` | `String`, `String` | `void` | Removes a specific buff and invokes its expiry/revert callback once. |
| `cancelBuffAndExpire(playerId, effectId)` | `String`, `String` | `void` | Demo-cleanup alias that removes a specific buff and runs its expiry/revert callback. |
| `cancelAllBuffs(playerId)` | `String` | `void` | Removes all buffs for a player and invokes their expiry/revert callbacks. |
| `hasBuff(playerId, effectId)` | `String`, `String` | `boolean` | Checks if a buff is active. |
| `getBuff(playerId, effectId)` | `String`, `String` | `ActiveBuff` or `null` | Gets a specific active buff. |
| `getBuffsForPlayer(playerId)` | `String` | `List<ActiveBuff>` | Lists all active buffs for a player. |
| `tick(world)` | `World` | `void` | Ticks all active buffs. Removes expired/invalid ones. |

### Internal Key Format

```
"playerUUID|effectId"    e.g. "550e8400-...|poison"
```

---

## 18. Event System

RuneCore has a lightweight event bus for intercepting the spell pipeline.

### Subscribing

```java
RuneCore.get().on("spell:pre_cast", ctx -> {
    ctx.power *= 1.5; // Boost damage by 50%
});
```

### Available Events

| Event | When it fires | Common use |
|---|---|---|
| `spell:pre_cast` | After conditions/resource validation, before effects execute | Modify `ctx.power`, add metadata. |
| `resource:consume` | After mana/essences are consumed | Track resource usage, trigger on-low-mana effects. |
| `effect:applied` | After each individual effect executes | Chain reactions, combo tracking. |
| `spell:post_cast` | After all effects complete | Cooldown management, logging, UI updates. |

---

## Quick Start: Creating a Complete Custom Effect

```java
// 1. Get the engine
RuneCore core = RuneCore.get();

// 2. Create a custom effect with buff
RuneEffect frostbite = new RuneEffect("frostbite", false, 100, null)
    .withNativeEffect("Frozen")
    .withAction(ctx -> {
        System.out.println("Frostbite applied with power: " + ctx.power);
    })
    .withBuff(ctx -> {
        String pid = ctx.source.getUuid().toString();
        Ref<EntityStore> ref = (Ref<EntityStore>) ctx.target;
        return ActiveBuff.builder(pid, "frostbite", 100)
            .interval(20)
            .onTick(r -> {
                StatHelper.subtractHealth(r, 0.5f);
                MovementHelper.applySlowness(r);
            })
            .onExpire(r -> {
                MovementHelper.revertSlowness(r);
            })
            .build();
    });

// 3. Register
core.registerEffect(frostbite);

// 4. Create a spell that uses it
Spell iceBlast = new Spell("ice_blast", ctx -> ctx.target != null)
    .addCost("mana", 20)
    .addEssenceRequirement(RuneElement.ICE, 1)
    .addEffect("frostbite");

core.registerSpell(iceBlast);

// 5. Cast it
CastContext ctx = new CastContext(player, target, world, 1.0);
core.castSpell("ice_blast", ctx);
```

---

## 19. RuneAttributes

`com.cookie.runecore.api.RuneAttributes` — entry point for combat attributes and content
registration. Static, null-safe, never throws during a damage event.

| Method | Returns | Notes |
| :--- | :--- | :--- |
| `of(UUID playerId)` | `Optional<AttributeContainer>` | created on first access; empty if the combat subsystem is down |
| `of(Ref<EntityStore>)` | `Optional<AttributeContainer>` | resolves the `PlayerRef` first |
| `of(PlayerRef)` | `Optional<AttributeContainer>` | |
| `registerItem(String, ItemCombatData)` | `boolean` | false when the registry is not up yet |
| `registerCreature(String, CreatureCombatData)` | `boolean` | key = model asset file name, no path/namespace |
| `itemData(String)` | `Optional<ItemCombatData>` | |
| `creatureData(String)` | `Optional<CreatureCombatData>` | |

---

## 20. RuneAttribute & AttributeRegistry

`com.cookie.runecore.api.attribute`

### RuneAttribute

A record: `RuneAttribute(String id, float defaultValue, float min, float max)`.

| Member | Notes |
| :--- | :--- |
| `positive(String id)` | factory: range `0..∞` |
| `fraction(String id, float max)` | factory: range `0..max` |
| `clamp(float)` | holds a value inside the range |
| `namespace()` | part before `:`, defaults to `runecore` |

Ids are lower-cased on construction. A blank id or `min > max` throws `IllegalArgumentException`.

### AttributeRegistry

| Method | Notes |
| :--- | :--- |
| `register(RuneAttribute)` | throws `IllegalStateException` on a conflicting duplicate id |
| `get(String id)` | null when unknown; case-insensitive |
| `isRegistered(String id)` | |
| `all()` | unmodifiable snapshot |

### CoreAttributes

Built-ins, all registered on class load: `PHYSICAL_DAMAGE`, `MAGIC_DAMAGE`, `TRUE_DAMAGE`,
`ARMOR_PENETRATION`, `MAGIC_PENETRATION`, `ARMOR`, `MAGIC_RESIST`, `DAMAGE_REDUCTION` (capped at
0.9). `resolveLegacy(String)` maps the old camelCase modifier keys onto them.

---

## 21. AttributeContainer

Per-entity values: `base + sum(modifiers)`, clamped by the attribute definition. Modifier totals
are maintained incrementally, so reads are a map lookup rather than a scan.

| Method | Notes |
| :--- | :--- |
| `get(RuneAttribute)` | resolved and clamped; `0` for a null attribute |
| `getBase(RuneAttribute)` | ignores modifiers |
| `setBase(RuneAttribute, float)` | |
| `addModifier(String id, RuneAttribute, float)` | re-using an id **replaces**, never stacks |
| `removeModifier(String id)` | subtracts exactly that contribution |
| `hasModifier(String id)` | |
| `clearModifiers()` | keeps base values |
| `reset()` | drops base values and modifiers |

---

## 22. CombatStats

Typed view over an `AttributeContainer` for the built-ins, plus shield state.

| Method | Notes |
| :--- | :--- |
| `attributes()` | the underlying container, for non-built-in attributes |
| `getArmor()` / `setArmor(float)` and friends | one pair per built-in |
| `setShieldHP(current, max)` / `getShieldHP()` / `getMaxShieldHP()` | |
| `absorbDamage(float)` | drains the shield, returns what got through |
| `addModifier(String id, String stat, float)` | legacy camelCase key or a full attribute id |
| `addModifier(String id, RuneAttribute, float)` | preferred |
| `calcReducedDamage(raw, defense, penetration)` | static; `raw × 100 / (100 + max(0, defense - pen))` |
| `calculateFinalDamage(attacker[, Offense])` | **drains the shield** — call once per hit |
| `reset()` | |

`CombatStats.Offense` is a record carrying transient offence (the held weapon):
`(physical, magic, trueDamage, armorPenetration, magicPenetration)`, with `Offense.NONE`.

---

## 23. DamagePipeline & DamageStage

`com.cookie.runecore.api.combat`

### DamageStage

`float apply(DamageContext context, float damage)` — one step of the chain.

### DamageContext

Record: `(AttributeContainer attacker, AttributeContainer defender, Ref<EntityStore> attackerRef,
Ref<EntityStore> defenderRef, DamageKind kind, float rawDamage)`. `attackerRef` is null for
environmental damage; `hasAttacker()` checks it.

### DamageKind

`PHYSICAL`, `MAGIC`, `HYBRID`, `TRUE`, `UNTYPED`. `bypassesDefenses()` is true only for `TRUE`.

### DamagePipeline

| Member | Notes |
| :--- | :--- |
| `BEFORE_MITIGATION` = 100 | before armor/resist |
| `MITIGATION` = 500 | where RuneCore's own maths runs |
| `AFTER_MITIGATION` = 700 | multiplicative effects |
| `FINAL` = 900 | last word |
| `register(String id, int priority, DamageStage)` | re-using an id replaces the stage |
| `unregister(String id)` | |
| `run(ctx, damage)` | whole chain |
| `runBefore(ctx, damage, priority)` / `runFrom(...)` / `runRange(...)` | slices |
| `stageIds()` | registered ids in execution order |

A stage that throws is logged and skipped; the result is never negative.

> **Caveat:** in PvP, `BEFORE_MITIGATION` stages have no effect. That path derives damage from
> the attacker's stats and weapon instead of scaling the engine's amount, so there is nothing
> for an earlier stage to modify.

---

## 24. CastResult

**File:** `api/CastResult.java` — Java `record`

```java
public record CastResult(boolean success, String message, Message localizedMessage)

public CastResult(boolean success, String message) // plain fallback, localizedMessage = null
public static CastResult ok(String message)
public static CastResult failure(String message)
public static CastResult failure(Message localizedMessage, String fallbackMessage)
public Message toMessage()
```

Returned by `RuneCore.castSpellResult(...)` and used by the grimoire listener to show why a cast
failed (missing mana, missing essence, cooldown, no target, unknown spell, etc.).

| Member | Description |
|---|---|
| `success()` | `true` when the spell was cast. |
| `message()` | Backwards-compatible plain fallback text. |
| `localizedMessage()` | Optional translated `Message` with parameters (e.g. localized missing-essence name and counts). |
| `toMessage()` | Returns `localizedMessage()` when present, otherwise `Message.raw(message)`. |
| `CastResult.ok(message)` | Creates a success result (plain fallback). |
| `CastResult.failure(message)` | Creates a failure result (plain fallback). |
| `CastResult.failure(localizedMessage, fallbackMessage)` | Creates a failure result with a translated message and plain fallback. |

```java
CastResult result = RuneCore.get().castSpellResult("fireball", ctx);
if (!result.success()) playerRef.sendMessage(result.toMessage());
```

`castSpell(...)` remains available and simply returns `castSpellResult(...).success()`.

---

## 25. SpellTargeting

**File:** `api/SpellTargeting.java`

Shared target-resolution helper used by grimoire casts, the stick listener and
`RuneCoreCastSpellInteraction`.

```java
public static final float DEFAULT_RANGE = 20.0f;

public static Ref<EntityStore> resolve(
        Ref<EntityStore> casterRef,
        Ref<EntityStore> requested,
        float range,
        Store<EntityStore> store,
        boolean selfTargeted);
```

Resolution order:

1. Self-targeted spells return the caster.
2. A valid `requested` target that is not the caster is returned.
3. Otherwise `TargetUtil.getTargetEntity(casterRef, range, store)` is used as an aim raycast.
4. If no valid non-self target is found, returns `null` (offensive spells never fall back to
   hitting the caster).

---

## 26. Native Ability Runes & Grimoire

**Files:** `systems/RuneCoreCastSpellInteraction.java`,
`systems/RuneCoreGrimoireCastInteraction.java`, `content/CoreSpells.java`,
`content/CoreEffects.java`, `api/Spell.java`, `runemagic/MagicListener.java`,
`runemagic/SwitchSpellCommand.java`

RuneCore uses Hytale's native `Ability` item system for active runes:

- **Core runes** (`RuneCore_Rune_Ember`, `RuneCore_Rune_Venom`, `RuneCore_Rune_Vital`,
  `RuneCore_Rune_Frost`, `RuneCore_Rune_Storm`, `RuneCore_Rune_Ward`, plus fantasy runes
  `RuneCore_Rune_Tempest`, `_Glacier`, `_Bramble`, `_Vine`, `_Cinder`, `_Inferno`, `_Beast`, `_Rift`
  and the 13 earlier-spell runes `RuneCore_Rune_Roots`, `_Spores`, `_Shock`, `_Lance`, `_Zephyr`,
  `_Corruption`, `_Aura`, `_Hex`, `_Sanctuary`, `_Mire`, `_Arc`, `_Nova`, `_Cleanse`)
  are `Slot: "Core"` ability items. Hytale pays mana/cooldown and gates the cast.
- **Support runes** (`RuneCore_Rune_Empower`, `RuneCore_Rune_Efficiency`,
  `RuneCore_Rune_Kindling`, `RuneCore_Rune_Extended`, `RuneCore_Rune_Frostbite`,
  `RuneCore_Rune_Overload`, `RuneCore_Rune_Accelerate`, plus `_Cascade`, `_Venomous`, `_Searing`,
  `_Channeling`) are `Slot: "Support"` ability items.
- **Passive runes** (`RuneCore_Passive_*`) are support-slot ability items handled by
  `PassiveRuneSystem` (see section 27).
- Models use native shapes `Items/Runes/Rune_Ability.blockymodel` (core, 64×64 UV atlas)
  and `Items/Runes/Rune_Modifier.blockymodel` (support/passive, 96×32 UV atlas) with
  custom atlas textures in `Common/Items/Runes/Rune_Textures/RuneCore_*.png` painted per
  UV region (socket icon + overlay glyph) by `scripts/generate_rune_textures.py`
  (`--check` validates drift); item icons are custom SVG sources under `icons/runes/` and organized 64×64 PNGs under
  `Common/Icons/Items/RuneCore/Runes/{Core,Support}/` and `Common/Icons/Items/RuneCore/Passives/`.

### Core rune interaction

`RuneCoreCastSpellInteraction` is registered under the interaction type `RuneCore_CastSpell`.
It reads the codec field `SpellId` from a root interaction:

```json
{
  "RequireNewClick": true,
  "Interactions": [
    { "Type": "RuneCore_CastSpell", "SpellId": "rune_ember" }
  ]
}
```

A core ability item points its `Ability.Cast` at that root interaction:

```json
"Ability": {
  "Slot": "Core",
  "Cooldown": 3.0,
  "Cost": 25,
  "CostType": "Mana",
  "AbilityKeywords": ["Damage", "Elemental", "Fire"],
  "Cast": "Root_RuneCore_Ember"
}
```

Execution details:

- Resolves a target with `SpellTargeting.resolve(...)`.
- Reads `ImpactModifiers.resolve(context, casterRef, store)` to get support-rune results:
  - `Damage` attribute scales `ctx.power`;
  - `Duration` attribute is stored in `ctx.metadata["durationMultiplier"]`;
  - `ElementalCauseId` is stored in `ctx.metadata["elementalCause"]`;
  - `OnHitEffectIds` are applied to the target with `EffectHelper.applyVisualEffect`.
- Sets `ctx.metadata["nativeAbility"] = true` so `castSpellResult` does not charge mana,
  essences or cooldown a second time.

### Grimoire registration

```java
RuneCore core = RuneCore.get();
core.registerGrimoire("runecore_grimoire", List.of("fireball", "toxic_bolt"));
```

- `MagicListener` listens for right-click press with an item whose id resolves through
  `getGrimoireSpells(itemId)`. Unknown items containing `grimoire` or `spellbook` fall back to
  the default `runecore_grimoire` list.
- The active spell index is stored in `PlayerDataComponent.activeSpellIndex` with an
  `ExplicitSpellSelection` flag. Fresh players and legacy saved index `0` have no selection and
  casting shows `runecore.grimoire.no_spell_selected` (pointing to `/grimoire list` and
  `/grimoire select`); legacy non-zero indexes are preserved. `/switchspell` and `/grimoire next`
  start at the first spell, `/grimoire prev` at the last; explicit selections (including index `0`)
  persist. `/grimoire list` opens the native visual selector by default; `/grimoire list --text|--chat`
  keeps the chat listing. `/grimoire select` without an id opens the same selector; `select <id>`,
  `--query=<id>` and `/grimoire search|list|select|current|next|prev|previous` accept positional
  query text and named options, resolve exact ids/unique fragments/1-based indexes through
  `GrimoireSelection`, and offer spell-id autocomplete. UI selection reuses the same persistent
  `PlayerDataComponent`. Flow messages are localized in `runecore.lang` (EN/PT parity), including
  missing-essence item names and counts exposed by `CastResult.localizedMessage`/`toMessage()`.
- The built-in craftable grimoires are nine themed items generated by
  `scripts/generate_grimoires.py` (`RuneCore_Grimoire_Fire`, `_Ice`, `_Lightning`, `_Poison`,
  `_Wind`, `_Earth`, `_Life`, `_Void`, `_Shadow`), crafted at the `Workbench` (2 primary theme
  essence + 1 `Ingredient_Mind_Essence` + 1 thematic secondary essence; 3s, `Workbench_Crafting`).
  Their disjoint spell lists cover all 25 spells exactly once (Fire: `fireball`, `fire_trap`,
  `flamethrower`; Ice: `frost_bolt`, `ice_lance`, `frost_nova`, `blizzard`; Lightning:
  `lightning_shock`, `chain_lightning`; Poison: `toxic_bolt`, `toxic_spores`; Wind: `wind_blade`,
  `tornado`; Earth: `entangling_roots`, `slowness_totem`, `thorns`, `vine_prison`; Life: `mend`,
  `healing_aura`, `healing_totem`, `purify`, `summon`; Void: `corruption_orb`, `void_portal`;
  Shadow: `vulnerable_mark`). All use the native `RuneCore_CastGrimoire` interaction
  (`Server/Item/RootInteractions/RuneCore/Root_RuneCore_Grimoire_Cast.json`) so projectile
  spells receive the interaction `CommandBuffer`; `MagicListener` skips them and remains the
  fallback for other grimoire/spellbook items.
- The legacy `RuneCore_Grimoire` item/registry (`runecore_grimoire`, all 25 spells) stays
  registered for existing saves. By default the generator runs in `uncraftable` mode and removes
  its `Recipe` from `Server/Item/Items/Custom/RuneCore_Grimoire.json`; `--global-mode craftable`
  restores the old 2 Mind + 1 Light + 1 Shadow recipe, and `--global-mode delete` removes the
  legacy item JSON (destructive for existing saved items). The generator is deterministic and
  idempotent (`--check` verifies drift) and writes icons/textures/SVGs, item JSONs,
  `GrimoireThemes.java` registrations and localized `server.lang` keys.
- The built-in spells validate target, mana, essence items and cooldown before executing:
  - Grimoire: `fireball` (20 mana + Fire, 40 ticks, launches `RuneCore_Fireball`), `toxic_bolt`
    (15 mana + Poison, 30 ticks, launches `RuneCore_Toxic_Bolt`), `frost_bolt` (18 mana + Ice,
    35 ticks, launches `RuneCore_Frost_Bolt`), `mend` (20 mana + Life, self-targeted, 60 ticks,
    heal + regeneration).
  - Expanded grimoire: `entangling_roots` (18 mana + Earth, 60 ticks, `rooted` 100), `toxic_spores`
    (18 mana + Poison, 45 ticks, `spore_blight` 160), `lightning_shock` (20 mana + Lightning,
    50 ticks, `lightning_shock` 60), `ice_lance` (18 mana + Ice, 45 ticks, launches `RuneCore_Ice_Lance`), `wind_blade` (15 mana + Wind, 30 ticks,
    launches `RuneCore_Wind_Blade`), `corruption_orb` (22 mana + Void, 55 ticks, launches
    `RuneCore_Corruption_Orb`), `healing_aura`
    (25 mana + Life, self-targeted, 70 ticks, `instant_health` + `healing_aura` 200),
    `vulnerable_mark` (16 mana + Shadow, 60 ticks, `vulnerable_mark` 120),
    `healing_totem` (25 mana + Life, 100 ticks, deploys a persistent `TotemEffects` field for 10s),
    `slowness_totem` (20 mana + Earth, 90 ticks, deploys a persistent `TotemEffects` field for 10s),
    `chain_lightning` (24 mana + 2 Lightning, 80 ticks, `lightning_shock` 60 + `chain_lightning_jump`),
    `frost_nova` (22 mana + Ice, self-targeted, 70 ticks, `frost_nova` 20), `purify` (20 mana + Life,
    self-targeted, 80 ticks, `purify` 20 + `regeneration` 100).
  - Core rune payloads: `rune_ember`, `rune_venom`, `rune_vital`, `rune_frost`, `rune_storm`,
    `rune_ward`.
- Default grimoire list (25 spells): `fireball`, `toxic_bolt`, `frost_bolt`, `mend`,
  `entangling_roots`, `toxic_spores`, `lightning_shock`, `ice_lance`, `wind_blade`,
  `corruption_orb`, `healing_aura`, `vulnerable_mark`, `healing_totem`, `slowness_totem`,
  `chain_lightning`, `frost_nova`, `purify`, `tornado`, `blizzard`, `thorns`, `vine_prison`,
  `fire_trap`, `flamethrower`, `summon`, `void_portal`.
- Native ability configs are in `Server/Item/Items/Custom/RuneCore_*.json`; root interactions
  are in `Server/Item/RootInteractions/RuneCore/`.

### Grimoire cast interaction & projectiles

`RuneCoreGrimoireCastInteraction` is registered under the interaction type
`RuneCore_CastGrimoire`. `RuneCore_Grimoire` and every themed grimoire point
`Interactions.Primary` and `Interactions.Secondary` at `Root_RuneCore_Grimoire_Cast`, which
runs this interaction. The item id resolves through `RuneCore.getGrimoireSpells(itemId)` to its
exact registered subset (or the legacy all-25 `runecore_grimoire` list for the legacy/unknown
grimoire fallback).

1. Resolves the speaker from `InteractionContext` and cycles the active spell index from
   `PlayerDataComponent.activeSpellIndex`.
2. For projectile spells (`Spell.getProjectileConfigId() != null`), resolves an optional aimed
   target (it may be `null` when firing at open air) and passes `context.getCommandBuffer()` in
   `CastContext.metadata`.
3. For other spells, resolves the target via `SpellTargeting` (self-targeted spells return the
   caster) and charges mana/essence/cooldown through `castSpellResult`.
4. Projectile effects call `ProjectileModule.spawnProjectile(...)` using the look transform from
   `TargetUtil.getLook(casterRef, commandBuffer)` with a native or RuneCore `ProjectileConfig`.
   On failure/no command buffer, each launcher falls back to its direct status effects.

Projectile configs live in `Server/ProjectileConfigs/RuneCore/`:
`RuneCore_Fireball`, `RuneCore_Toxic_Bolt`, `RuneCore_Frost_Bolt`, `RuneCore_Ice_Lance`,
`RuneCore_Wind_Blade`, `RuneCore_Corruption_Orb`, each backed by a custom 3D multi-box model and
512×512 per-face UV atlas under `Common/VFX/Projectiles/` and `Server/Models/Projectiles/RuneCore/`.
Models are authored at 4× model units (1 atlas pixel per model pixel) and rendered at native 0.25
scale with `UseModelScale: true` and wrapper `MinScale`/`MaxScale` `0.25`; wrapper `HitBox` values
and particle `Scale` values are compensated 4× so effective world hitboxes and particles stay
unchanged. Every projectile points forward along `-Z`, uses explicit `SpawnOffset`
`(0, -0.2, -0.5)` and zero `SpawnRotationOffset`, and keeps its damage/effects/impact payloads.
Every generated face layout uses unmirrored top-left UV rectangles (`mirror: false`). The
deterministic generator `scripts/generate_projectile_assets.py` writes the models, atlases,
192×192 previews (`icons/projectiles/`) and `icons/gallery/gallery_projectiles.png`; verify drift
with `--check`. Totem spells deploy persistent `TotemEffects` fields directly
(`healing_totem` / `slowness_totem`) instead of relying on the native deploy projectile chain.

### Area, chain and cleanse helpers

`CoreEffects` provides `forEachNearbyTarget(...)` (uses
`TargetUtil.getTargetableEntitiesInSphere`), used by `chain_lightning_jump` (up to 2 targets within
5m) and `frost_nova` (up to 12 targets within 5m), and `cleanseHarmfulEffects(...)` plus
`EffectTickSystem.cancelBuff(...)`, used by `purify` to clear native and RuneCore harmful effects.
Custom visual effects live in `Server/Entity/Effects/RuneCore_*.json`:
`RuneCore_Windstrike`, `RuneCore_Corruption`, `RuneCore_HealingAura`, `RuneCore_Mark`,
`RuneCore_FrostNova`, `RuneCore_Purify`.

---

## 27. PassiveRuneConfig & PassiveRuneSystem

**Files:** `config/PassiveRuneConfig.java`, `systems/PassiveRuneSystem.java`

### PassiveRuneConfig

Loads `runecore-config.json` from the plugin data directory in `Main.setup()`.

| Member | Notes |
|---|---|
| `DEFAULT_MAX_PASSIVE_RUNES` | `8` |
| `MAX_PASSIVE_RUNES_LIMIT` | `50` |
| `load(Path dataDirectory)` | Creates the file with defaults on first launch; reads and sanitizes existing config. |
| `getMaxPassiveRunes()` | Current limit (`0` disables passives). |
| `getConfigFile()` | Path of the loaded config file, or `null` before load. |
| `sanitize(int raw)` | Clamps negative values to `0` and values above `50` to `50`. |

Example config:

```json
{
  "maxPassiveRunes": 8
}
```

### PassiveRuneSystem

An `EntityEventSystem<EntityStore, InventoryChangeEvent>` that reacts to `AbilitySlots` and
`RuneBag` changes, plus a `PlayerReadyEvent` recompute hook in `Main`.

- Passive rune item ids start with `RuneCore_Passive_`.
- `selectPassiveRuneIds(abilitySlotItemIds, runeBagItemIds, limit)` selects **distinct** known
  passives in priority order: `AbilitySlots` first, then `RuneBag`, capped by the configured
  limit.
- `applyPassives(playerUuid, abilitySlots, runeBag)` clears previous `rune_<itemId>` modifiers
  from the player's `CombatStats` and applies the selected passives' modifiers.
- `recompute(playerEntityRef, store)` rebuilds passives from the player's current components.
- Duplicate copies of the same passive do not stack; different passive types do.

Built-in passives:

| Item id | Effect |
|---|---|
| `RuneCore_Passive_Arcane` | `+10 magicDamage` |
| `RuneCore_Passive_Guardian` | `+8 armor`, `+4 magicResist` |
| `RuneCore_Passive_Battle` | `+6 physicalDamage` |
| `RuneCore_Passive_Aegis` | `+0.05 damageReduction` (5%) |
| `RuneCore_Passive_Piercing` | `+8 armorPenetration` |
| `RuneCore_Passive_Bulwark` | `+4 armor`, `+0.03 damageReduction` |
| `RuneCore_Passive_Sorcery` | `+8 magicPenetration` |
| `RuneCore_Passive_Executioner` | `+5 trueDamage` |

Passives socketed in `AbilitySlots` take priority over passives in the `RuneBag`; only the
first `maxPassiveRunes` distinct passives are active.


---

## 28. World Magic, Fantasy Spells and RuneAlchemy Extensions

### Grimoire selection
`GrimoireCommand` (`/grimoire`, alias `/spellbook`) uses `GrimoireSelection.resolve/filter/suggest` and `SpellArgumentTypes` to list, search and directly select spells by id, unique fragment or 1-based index; it reads positional trailing text itself, tolerates a trailing `:` on the action, and accepts `--query=<id>` plus the `--text`/`--chat` list flag. `list` without `--text` and `select` without an id route to `GrimoireSelectionPage`/`GrimoireSpellSelector.ui`; its rows write the same `PlayerDataComponent` and highlight the active spell. `GrimoireSpellState` shares no-selection and next/prev/switch semantics across the native interaction, `MagicListener` and `/switchspell`: `GrimoireSpellState.selectedSpellId` returns null until an explicit selection exists, so no cast defaults to `fireball`. `CastResult` keeps a plain `message()` fallback and adds `localizedMessage()`/`toMessage()` for translated failure feedback (EN/PT parity).

### Spy/ally filter and chain arcs
`CombatRelations.isAlly` skips players, owned NPCs, same-group entities and `FRIENDLY`/`REVERED` NPCs; `SpellArea` performs sorted enemy/ally sphere queries; `SpellVisuals.planChainArcs`/`sampleArcPoints`/`spawnArc` always draw caster→primary plus bowed jump arcs for `chain_lightning`, with violet-glow jump arcs and distinct crackle cues.

### Admin grimoire demo
`GrimoireCommand` routes `/grimoire demo` and `/grimoire demo stop` to `GrimoireDemoService` after checking `GrimoireDemoAccess.isAdmin` (`hytale:Admin` group, singleplayer owner or `runecore.grimoire.demo` permission). Starting requires a held grimoire list; `GrimoireDemoSession` walks the list in order with 20 ticks (1s) per spell and never writes `PlayerDataComponent`. `EffectTickSystemBridge` advances active demos once per world tick on the world thread; a localized HUD banner (`Common/UI/Custom/Demo/DemoBanner.ui`) and chat message name the current spell. While active, `RuneCoreGrimoireCastInteraction` and the `MagicListener` fallback resolve the temporary spell instead of the saved selection, preserve normal `SpellTargeting`/aim and the interaction `CommandBuffer`, and set `ctx.metadata["demoCast"] = true`; `RuneCore.isFreeCast` then skips resource consumption and cooldown bookkeeping without touching normal cooldown entries. There is no auto-spam: each spell step allows 4 manual casts (`GrimoireDemoSession.MAX_CASTS_PER_SPELL`), only one cycle may be active per player, and `CoreEffects`/`FantasySpellEffects` report spawned projectiles/summons to the session's entity sink for cleanup (capped at `GrimoireDemoService.MAX_TRACKED_ENTITIES`) on stop, completion or disconnect. `GrimoireDemoService` captures pre-demo snapshots of the player and cast targets (model, native effect indices, tick buffs, visibility and pending teleport); cleanup on stop/finish/disconnect/rapid restart removes demo-added effects/buffs, restores the captured `ModelComponent` with a `PlayerSkinComponent` refresh, shows a player made unexpectedly invisible, cancels pending demo teleport components, and a lightweight `guardPlayerModel` run per world tick repairs any model/visibility drift during the 1s cycle. `void_portal` flattens its travel vector horizontally and refuses to stack a pending `Teleport`. Demo state is transient in memory and never persisted.

### Status effect HUD mapping
`RuneCoreHudManager` reads native effects from `EffectControllerComponent` and resolves each asset id/icon through `HudStatusResolver` to a canonical status id rendered by `RuneCoreHud.slotViews()` using `StatusEffects.ui` icons. It maps equivalent native statuses (for example `RuneCore_FrostNova`, `Freeze`, `Freezing` and `Ability_Frost_Freeze` -> `frozen`; `Ability_Frost_Slow`/`Slow` -> `slowness`; `Flame_Staff_Burn` -> `burn`; `Hazard_Electric_Stun` -> `electrified`; `RuneCore_HealingAura` -> `regeneration`; `RuneCore_SporeBlight`/`RuneCore_Corruption` -> `poison`) and suppresses internal/unknown markers (`RuneCore_Purify`, `RuneCore_Mark`, `RuneCore_Windstrike`, `Root`, unknown effects) instead of showing plain spell names or fallback text. Duplicate icons are deduplicated, full panels stay within eight slots, missing selectors are never emitted, and saved effects resolve identically after reload/re-entry because resolution is based on persistent native effect ids/icon paths. Demo/cast feedback remains in the separate HUD banner/chat.

### First-person spell animations
`SpellFirstPersonAnimations` maps the 25 spell ids to their `RuneCore_SpellFirstPerson/<spell>` animation entries (`Server/Item/Animations/RuneCore_SpellFirstPerson.json`). On a successful cast from `SpellCastQueue`, `RuneCoreGrimoireCastInteraction`, or the legacy book path in `MagicListener`, it sends a direct `PlayAnimation` packet via `AnimationUtils.playAnimation(playerRef, AnimationSlot.Action, "RuneCore_SpellFirstPerson", spellId, true, store)` — the same path as emotes/trigger volumes. It must not start a synthetic `InteractionType.Primary` chain with `ItemPlayerAnimationsId`/`ItemAnimationId`: that masquerades as the held item's primary interaction, forces `requiresClient` synchronization and leaves a stale item-animation override that hides the local third-person player body. `Server/Item/Animations/RuneCore_SpellFirstPerson.json` parents `Item` and points every spell at its own first-person clip under `Common/Characters/Animations/RuneCore/FirstPerson/<spell>_FPS.blockyanim`, with `ThirdPerson`/`ThirdPersonMoving` mapped to the stock `Spellbook/Attacks/Cast_Hurl_Charged` clips. The 25 first-person clips are generated deterministically by `scripts/generate_spell_animations.py` from the neutral stock two-hand pose; each animates `R-Arm`, `L-Arm`, `R-Forearm`, `L-Forearm`, `R-Hand` and `L-Hand` with unique, semantically different gestures, starts/ends in the neutral pose, and is non-looping. The retained `Root_RuneCore_SpellAnim_<Spell>` legacy roots use `ClearAnimationOnFinish: true`.

### Spell presentation and status stability
`SpellArt` stores approved per-spell VFX/audio cast and tick cues (and aliases `rune_*` payload ids to their base spell art); `FantasySpellEffects`, `TotemEffects`, `CoreEffects` and the six custom projectile configs/models under `Common/VFX/Projectiles/` + `Server/Models/Projectiles/RuneCore/` own the remaining presentation without changing costs, damage, cooldown or targeting. `ProjectileAssetContractTest` guards the packed 3D box UV atlases, hitbox/bounds/scale compensation, `-Z` forward orientation and spawn offsets, approved elemental palettes and preserved damage/effect/impact payloads. One-shot world cues avoid looping/stereo assets. `RuneCoreApplyEffectInteraction` ensures a native `EffectControllerComponent` before applying projectile status effects; `RuneCore_Corruption` and `RuneCore_SporeBlight` are custom DoT assets; `rooted` uses a real movement lock and `entangling_roots` has a 32m range; totems are persistent `TotemEffects` fields with pulse and despawn cleanup.

### Fantasy spells
`FantasySpellEffects` implements `tornado`, `blizzard`, `thorns`, `vine_prison`, `fire_trap`, `flamethrower`, `summon` and `void_portal`; persistent fields tick via `ActiveBuff`/`EffectTickSystem` on captured positions, respecting `durationMultiplier` and `aoeScale`. `summon` uses `NPCPlugin.spawnNPC` + `SummonRoster` deterministic rotation of summoned-ally roles (`RuneCore_Summon_Wolf`, `Risen_Knight`, `RuneCore_Summon_Kweebec`, `Risen_Gunner`). The RuneCore roles inherit the native `Template_Summoned_Ally` (join the caster's flock, follow the owner, turn hostile only against whoever damages the owner, never attack friendly NPCs) and still receive `NPCOwner.setOwner`/friendly `WorldSupport` override; `void_portal` uses `Teleport.createForPlayer` with a transform fallback, flattening travel horizontally to avoid underground/void destinations and not stacking a teleport already pending. Projectile core runes receive the interaction `CommandBuffer`.

### Item icon tree
All 145 local RuneCore item icons live under `Common/Icons/Items/RuneCore/`: `Essences/` (20), `Potions/Drinkable/` (26), `Potions/Throwable/` (26), `Potions/Base/` (2), `Runes/Core/` (27), `Runes/Support/` (11), `Passives/` (8), `Grimoires/` (9), `RuneAlchemy/` (7) and `WorldMagic/` (9). Item JSONs reference `Icons/Items/RuneCore/<Category>/<file>.png`; `Common/Icons/ItemsGenerated/` is no longer shipped by RuneCore. Native/override refs without a local file remain on valid native paths: `Icons/ItemsGenerated/Food_Egg_DarkGreen.png`, `Food_Egg_LightBlue.png`, `Food_Egg_White.png`, `Ingredient_Life_Essence_Concentrated.png`, `Ingredient_Voidheart.png`, `Weapon_Spellbook_Grimoire_Purple.png` and `Weapon_Staff_Thorium.png` (8 item refs). `scripts/generate_potion_icons.py` reads `Potions/Base/` and writes `Drinkable/`/`Throwable/`; `scripts/generate_grimoires.py` writes `Grimoires/`; `scripts/generate_rune_textures.py` reads `Runes/Core`, `Runes/Support` and `Passives/`; itemization/artifact/staff generators sync `icons/` gallery copies while preserving existing editable icon PNGs. Hytale's native `Item.Icon` validator permits only `Icons/ItemsGenerated/` and `Icons/Items/`; the organized tree therefore uses `Icons/Items/RuneCore/`. `ItemIconMigrationContractTest` guards category counts, the removed legacy folder and all item icon references.

### RuneAlchemy creation rolls and visuals
`RuneAlchemyRolls.profileIdFor(itemId, tierId)` maps gear to `Server/Itemization/RollProfiles/RuneCore_Roll_{Arcane,Ember}_{T1,T2,T3}.json`; `RuneAlchemyCraftingListener` is an ECS `CraftRecipeEvent.Post` system that snapshots slots before `giveOutput` and, on the next world task, applies `ItemRoller.roll` only to slots where the primary output newly appeared (previously empty/different item id) and lacks itemization metadata. Pre-existing un-itemized gear is never rolled. Custom blockymodels/textures live under `Common/Items/Itemization` and `Common/Blocks/Itemization`, while item icons live under the organized `Common/Icons/Items/RuneCore/` tree. Augment, Enchanting Bench and Arcane Staff models/textures are procedurally generated on packed per-face UV atlases by `scripts/generate_itemization_assets.py` and `scripts/generate_arcane_staff_assets.py`; Rune Altar, world rune and artifact assets use `scripts/generate_artifact_assets.py` (`--check` validates drift). Every generated face uses unmirrored top-left UV rectangles (`mirror: false`), because Hytale interprets `mirror: true` as an offset on the right/bottom edge and grows the UV rectangle left/up; Augments, Artifacts and World Runes are baked in native held-item units (`R-Attachment` root, grounded at the hand pivot, `Scale` 1.0) rather than mounting 4× geometry with a `Scale` compensation, and the Rune Altar uses solid non-coplanar embedded boxes (70×67×41.25 effective units at `CustomModelScale` 0.5). Existing icon PNGs in `Common/Icons/Items/RuneCore/` are preserved as editable source art (procedural drawing is only a fallback when an icon file is missing) and external `icons/` gallery copies are kept byte-identical. Item hold/drop animation contracts are explicit: runes/augments/artifacts/world runes use `Item`, Arcane Staff uses `Staff`, grimoires use `Spellbook` plus `DroppedItemAnimation`, Enchanting Bench and Rune Altar use `Block`, and `Potion_Throwable_Template` declares `Item`. The eight Arcane/Ember armor pieces and both `GearSet` assets were removed; the Arcane Staff is the remaining enchantable equipment and uses `RuneCore_Pool_Arcane` with no gear set. Contract tests cover all 46 rune items (27 core roots/payloads/bindings, 11 support keyword/payload requirements, 8 passive ids) and the Enchanting Bench/Altar/grimoire/world-magic interaction wiring.

### World magic
`WorldMagicItems` defines `Artifact` and `WorldRune` ids/cooldowns; `WorldMagicService` registers generic item-use handlers, runs artifact effects and altar rituals, and manages per-player/per-altar cooldowns; `RuneCoreAltarInteraction` is the `RuneCore_UseAltar` block interaction consuming one world rune on activation. Items live in `Server/Item/Items/Custom/World/` and feedback keys under `runecore.world.*` (en-US and pt-BR).

## 29. Server Commands, Build and Asset Tools

### Commands for server testing

| Command | Purpose |
| :--- | :--- |
| `/grimoire demo` / `/grimoire demo stop` | Start or stop the admin-only demo while holding a grimoire. Manually cast each preview spell with right-click; the saved selection stays intact. See [demo permissions and cleanup](#admin-grimoire-demo). |
| `/combatstats view` | Inspect the combat stat sheet. |
| `/combatstats set <stat> <value>` / `/combatstats add <stat> <value>` | Set or adjust a combat stat. |
| `/combatstats reset [all\|modifiers\|<stat>]` | Reset the selected stat or group. |
| `/rune effect <id>` | Test a registered status effect. See the [status reference](STATUS_EFFECTS.md). |
| `/abilities give` | Grant ability runes through Hytale’s native command. |

Combat stat IDs: `armor`, `magicresist` (`mr`), `reduction` (`dr`), `physdmg` (`phys`),
`magdmg` (`mag`), `truedmg` (`true`), `armorpen` (`apen`), `magicpen` (`mpen`), `shield`.

### Combat tuning reference

`CreatureCombatRegistry` supplies physical, magical and hybrid attack profiles. An
unregistered creature falls back to its native `DamageCause`. Armor stats are weighted
by equipment slot: chest 100%, legs 85%, head 70% and hands 50%. Weapon attack stats
apply on hit.

| Tier | Armor materials | Chest armor | Chest magic resistance |
| :--- | :--- | ---: | ---: |
| 1 | Cloth, wood | 4–8 | 10–20 |
| 2 | Light leather, copper | 10–14 | 8–10 |
| 3 | Heavy leather, bronze, iron | 18–25 | 5–8 |
| 4 | Steel, cobalt | 30–35 | 5–7 |
| 5 | Mithril, thorium | 42–45 | 12–14 |
| 6 | Adamantite, onyxium, prisma | 50–58 | 18–22 |

| Weapon material | Sword | Longsword | Axe | Battleaxe | Dagger |
| :--- | ---: | ---: | ---: | ---: | ---: |
| Wood | 6–8 | 12 | 10 | 14 | 6 |
| Copper | 14 | 20 | 16 | 22 | 10 |
| Iron | 22 | 30 | 24 | 32 | 18 |
| Steel | 28 | — | — | 34 | — |
| Mithril | 38 | 50 | 40 | 52 | 30 |
| Adamantite | 50 | 65 | 52 | 68 | 40 |

### Build and deploy from source

Gradle targets Java 27 and Hytale 0.9.0 pre-release. Set these paths in the repository’s `local.properties`:

```properties
hytale.assets.path=/path/to/Hytale/install/pre-release/package/game/latest/Assets.zip
hytale.mods.dest=/path/to/Hytale/UserData/Mods/
# Optional: use the installed server API instead of the bundled API JAR.
hytale.server.jar=/path/to/Hytale/install/pre-release/package/game/latest/Server/HytaleServer.jar
```

- `./gradlew build deploy` builds and installs the JAR. Close Hytale first; although deployment copies atomically, Hytale watches the `Mods` folder and may reload the mod during deployment.
- `./gradlew jar` builds the JAR; `./gradlew test` runs the tests.
- `./gradlew hytaleVersion` reports the server API version; `./gradlew generateSchemas` extracts schemas; `./gradlew validateAssets` and `./gradlew validatePrefabs` validate assets and prefabs.
- If Gradle cannot find JDK 27, pass `-Porg.gradle.java.installations.paths=/path/to/jdk27`. To test against a different server API, pass `-Phytale.server.jar=/path/to/Server/HytaleServer.jar`.

### Regenerating art and checking asset drift

The asset scripts use Python 3; install Pillow and NumPy for scripts that need them.

- **Grimoires:** Edit `THEMES` in `scripts/generate_grimoires.py`, then run `python3 scripts/generate_grimoires.py`. The base artwork is under `scripts/assets/grimoires/`; `--source-icon` and `--source-texture` override it. The script generates the themed PNGs and SVG emblems. See [grimoire registration](#grimoire-registration) for the legacy-item modes.
- **Runes:** The vector sources are under `icons/runes/`. Inventory icons come from the item JSON `Icon` paths; `scripts/generate_rune_textures.py` uses the PNGs to generate the 3D textures separately.
- **Validation:** Run the grimoire, rune texture or projectile generator with `--check` to detect drift. See [grimoire projectiles](#grimoire-cast-interaction--projectiles) and [RuneAlchemy creation rolls and visuals](#runealchemy-creation-rolls-and-visuals) for the remaining generators.
