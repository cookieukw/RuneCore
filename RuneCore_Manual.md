# RuneCore API Manual

Welcome to the **RuneCore** documentation. This manual details the architecture, classes, and usage flows of the RuneCore magic system.

## 1. System Overview

RuneCore is designed as a **data-driven magic engine**. Instead of hardcoding magic logic directly into items or blocks, you define:

1.  **Resources** (what spells cost)
2.  **Essences** (the types of magic available)
3.  **Effects** (what magic _does_)
4.  **Spells** (how effects are combined and triggered)

The core system (`RuneCore.java`) acts as a registry and an execution engine that processes these definitions.

---

## 2. API Reference (Class by Class)

### 2.1. Enum: `RuneElement`

**File:** `api/RuneElement.java`

Defines the elemental types available in the game. It is divided into conceptual categories:

- **Basic:** `FIRE`, `EARTH`, `WATER`, etc.
- **Advanced:** `LIGHT`, `SHADOW`, `LIFE`, etc.
- **Unstable:** `AVOID`, `TIME`, etc.
- **Scientific:** `METAL`, `ACID`, etc.

**Usage:** used primarily for categorizing `Essence` and defining spell requirements.

### 2.2. Class: `Essence`

**File:** `api/Essence.java`

Represents a specific magical substance. An element (like Fire) can have multiple essences (e.g., "Weak Fire Essence", "Concentrated Fire Essence").

- `id`: Unique string identifier (e.g., `"essence_fire_weak"`).
- `element`: The `RuneElement` it belongs to.
- `tier`: Power level (1, 2, 3...).
- `stability`: Modifier for fizzle rates (default 1.0).

### 2.3. Class: `GameResource`

**File:** `api/GameResource.java`

Represents a consumable stat required to cast spells.

- `id`: Unique identifier (e.g., `"mana"`, `"stamina"`).
- `max`: The maximum cap for this resource.
- `regenRate`: How fast it regenerates passively.
- `overflowPenalty`: What happens if you have too much (e.g., `"burnout"`).

### 2.4. Class: `RuneEffect`

**File:** `api/RuneEffect.java`

This is the **logic unit** of the system. A spell is composed of one or more effects.

- `id`: Identifier (e.g., `"damage_fire"`).
- `action`: An `IEffectAction` lambda that contains the code to run.
- `isInstant`: If true, happens immediately. If false, might be a status effect (DoT).
- **Duration:** `effectiveDurationTicks(ctx)` starts from `defaultDurationTicks` but respects
  `ctx.metadata["durationOverrideTicks"]` (set by `Spell.addEffect(id, ticks)`) and
  `ctx.metadata["durationMultiplier"]` (applied by native support runes such as `Extended`).

**Crucial Method:** `execute(CastContext ctx)` triggers the effect.

### 2.5. Class: `Spell`

**File:** `api/Spell.java`

The **Blueprint** for a magic ability. It connects costs, cooldown and effects.

- **Costs:** Can require `GameResource` (Mana) and/or `Essence` items.
- **Conditions:** A predicate (logic check) that must be true to cast (e.g., "Must have a target").
- **Effects:** A list of `RuneEffect` IDs to trigger when cast, with optional per-effect duration.
- **Cooldown:** `cooldown(ticks)` sets the per-player/per-spell cooldown.
- **Target:** `selfTarget()` marks the spell as affecting the caster.
- **Projectile:** `projectile(configId)` marks the spell as a projectile; on the native grimoire
  interaction the `CommandBuffer` is passed via `ctx.metadata["commandBuffer"]` and the config is
  launched through `ProjectileModule.spawnProjectile`. Without a `CommandBuffer`, the effect can
  fall back to its direct status effects.
- **Getter:** `getProjectileConfigId()` returns the projectile config id (or `null`).

```java
Spell fireBlast = new Spell("fire_blast", ctx -> ctx.target != null)
    .addCost("mana", 20)
    .addEssenceRequirement(RuneElement.FIRE, 1)
    .cooldown(40)
    .addEffect("burn", 100)
    .addEffect("instant_damage");

Spell iceLance = new Spell("ice_lance", ctx -> true)
    .addCost("mana", 18)
    .addEssenceRequirement(RuneElement.ICE, 1)
    .cooldown(45)
    .projectile("RuneCore_Ice_Lance")
    .addEffect("launch_ice_lance");
```

### 2.6. Class: `CastContext`

**File:** `api/CastContext.java`

A transient object passed around during a single cast. It holds the "State" of the event.

- `source`: The caster (`PlayerRef`).
- `target`: The victim/target; usually a `Ref<EntityStore>`.
- `world`: The game world.
- `power`: A multiplier for effect strength.
- `metadata`: A map for sharing data between effects in the same spell. Keys used by the engine:
  `durationOverrideTicks`, `durationMultiplier`, `nativeAbility`, `elementalCause`.

### 2.7. Record: `CastResult`

**File:** `api/CastResult.java`

Result of `RuneCore.castSpellResult(...)`: `success()` tells whether the cast went through and
`message()` gives the player-facing reason on failure (missing mana, missing essence, cooldown,
no target). `castSpell(...)` remains as a boolean shortcut returning `castSpellResult(...).success()`.

### 2.8. Utility: `SpellTargeting`

**File:** `api/SpellTargeting.java`

`SpellTargeting.resolve(casterRef, requested, range, store, selfTargeted)` returns the caster for
self-targeted spells, the requested target when valid and not the caster, or raycasts with
`TargetUtil.getTargetEntity(...)`. It returns `null` when nothing is found; offensive spells never
fall back to hitting the caster.

---

## 3. How to Create Magic (Step-by-Step)

### Step 1: Initialize the Core

Get the instance of the engine.

```java
RuneCore core = RuneCore.get();
```

### Step 2: Register Definitions

Define what your magic is made of.

```java
// Define Mana
core.registerResource(new GameResource("mana", 100, 1, "none"));

// Define Fire Essence
core.registerEssence(new Essence("fire_T1", RuneElement.FIRE, 1));
```

### Step 3: valid Logic (Effects)

Define what happens. **This is where you write actual game code.**

```java
RuneEffect explosion = new RuneEffect("explosion", true, 0, (ctx) -> {
    // 1. Get location from ctx.target
    // 2. Spawn particle
    // 3. Deal damage
    System.out.println("BOOM! Power: " + ctx.power);
});
core.registerEffect(explosion);
```

### Step 4: Create the Spell

Assemble the pieces.

```java
Spell fireball = new Spell("fireball", (ctx) -> ctx.target != null)
    .addCost("mana", 10)
    .addEssenceRequirement(RuneElement.FIRE, 1)
    .cooldown(40)
    .addEffect("explosion", 100);

core.registerSpell(fireball);
```

### Step 5: Cast it!

When a player clicks a wand:

```java
CastContext ctx = new CastContext(player, target, world, 1.0);
CastResult result = core.castSpellResult("fireball", ctx);

if (!result.success()) {
    player.sendMessage(result.toMessage());
}
```

`castSpellResult` validates mana, essences, cooldown and conditions; only then does it consume
resources, execute effects and record the cooldown. `core.castSpell(...)` remains as a boolean
shortcut.

---

## 4. The Event System (Hooks)

RuneCore has an event bus that allows external mods (or items) to modify spells **while they are being cast**.

**Key Events:**

1.  `spell:pre_cast`: Fires after conditions/mana/essence/cooldown validation and before effects. Use it to modify `ctx.power` or add metadata.
2.  `resource:consume`: Fires when mana/essences are consumed.
3.  `effect:applied`: Fires after every single effect.
4.  `spell:post_cast`: Fires when the spell is totally finished.

**Example: A "Fire Staff" that boosts damage**

```java
core.on("spell:pre_cast", (ctx) -> {
    // Check if source is holding fire staff
    // if (player.holds("fire_staff")) {
        ctx.power *= 1.5; // 50% more damage
        System.out.println("Staff boosted the spell!");
    // }
});
```

---

## 5. Native Runes, Grimoire and Passives

### Grimoire

```java
RuneCore.get().registerGrimoire("my_grimoire", List.of("fireball", "toxic_bolt"));
```

RuneCore ships nine themed grimoires registered by generated `GrimoireThemes` (`RuneCore_Grimoire_Fire`, `_Ice`, `_Lightning`, `_Poison`, `_Wind`, `_Earth`, `_Life`, `_Void`, `_Shadow`). Each is crafted at the `Workbench` with 2 primary element essence + 1 Mind Essence + 1 thematic secondary essence, uses the same `RuneCore_CastGrimoire` interaction, and owns a disjoint subset covering all 25 spells; see the [grimoire table](README.md#nine-themed-grimoires) for names and recipes. **First Codex** (`RuneCore_Grimoire`) remains registered with all 25 spells for existing saves, but its recipe is removed by default (`scripts/generate_grimoires.py --global-mode uncraftable`; `--global-mode craftable` restores 2 Mind + 1 Light + 1 Shadow, and `--global-mode delete` removes the legacy item JSON entirely and is destructive for existing saves). The generator is deterministic: run `python3 scripts/generate_grimoires.py` or verify with `--check`.

Items with `grimoire`/`spellbook` in their id are handled by `MagicListener` on right-click;
unregistered books fall back to the default `runecore_grimoire` list (`fireball`, `toxic_bolt`,
`frost_bolt`, `mend`, `entangling_roots`, `toxic_spores`, `lightning_shock`, `ice_lance`,
`wind_blade`, `corruption_orb`, `healing_aura`, `vulnerable_mark`, `healing_totem`,
`slowness_totem`, `chain_lightning`, `frost_nova`, `purify`, `tornado`, `blizzard`, `thorns`, `vine_prison`, `fire_trap`, `flamethrower`, `summon`, `void_portal`). A fresh player has no selected spell, so casting shows the no-selection message pointing to `/grimoire list` and `/grimoire select`; `/grimoire next` and `/switchspell` start at the first spell, `/grimoire prev` starts at the last, and explicit selections persist in `PlayerDataComponent` (`hasActiveSpell` + `ExplicitSpellSelection`). Legacy index `0` remains unselected while legacy non-zero indexes are preserved. The `/grimoire` command adds `list`, `search`, `select`, `current`, `next`, `prev`/`previous`, direct shorthand and the admin-only `demo [stop]` test cycle. `/grimoire list` opens the native visual selector by default (`--text`/`--chat` keeps the chat listing, filterable with positional text or `--query=<id>`), and `/grimoire select` without an id opens the same selector; `select <id>`/`--query=<id>` still resolves exact ids, unique fragments or 1-based indexes (`GrimoireSelection`), with spell-id autocomplete and localized EN/PT feedback. UI selection writes the same persistent `PlayerDataComponent` and highlights the active spell. Cast failures use translation keys (including localized missing-essence names and counts) exposed through `CastResult.localizedMessage`/`toMessage()`. `healing_totem`/`slowness_totem` deploy persistent `TotemEffects` fields with pulse and despawn cleanup, `entangling_roots` has a real 32m movement lock, `toxic_spores`/`corruption_orb` apply real DoTs, chain lightning always draws caster→primary and jump arcs, and `HudStatusResolver` maps native/internal effects to real `StatusEffects.ui` icons (`RuneCore_FrostNova`/`Freeze`/`Ability_Frost_Freeze` -> Frozen), suppresses internal/unknown plain-name markers, deduplicates slots, and keeps saved effects reload-safe via `EffectControllerComponent` without missing selectors. Approved per-spell VFX/audio lives in `SpellArt`, `FantasySpellEffects`, `TotemEffects`, `CoreEffects` and custom projectile models/configs. `/grimoire demo` (admin: `hytale:Admin` group, singleplayer owner or `runecore.grimoire.demo` permission) requires a held grimoire and walks that grimoire's spell list in order (all 25 on the legacy grimoire) at 1s per spell as a temporary HUD/chat-labeled override; manual right-clicks use the normal targeting/aim and CommandBuffer flow with free/no-cooldown demo casts (max 4 per spell step, no auto-spam). `/grimoire demo stop` ends it; saved selection and normal cooldowns are never changed. On stop/completion/logout/rapid restart the demo restores captured player/target model, effects, tick buffs, visibility and pending teleport state (plus per-tick model guard), cleans up projectiles/summons, and `void_portal` uses safe horizontal travel without stacking pending teleports. `RuneCore_Grimoire` and every themed grimoire use the native
`RuneCore_CastGrimoire` interaction (`Root_RuneCore_Grimoire_Cast`), which supplies the
`CommandBuffer` for projectiles; `MagicListener` skips these items and keeps serving other books.

### Native Ability runes

Core runes are Hytale items with `Ability.Slot = "Core"` and `Ability.Cast` pointing at a root
interaction with `Type: "RuneCore_CastSpell"` and a `SpellId` field.
`RuneCoreCastSpellInteraction` resolves targets via `SpellTargeting`, reads support-rune
modifiers through `ImpactModifiers` (`Damage`, `Duration`, `OnHitEffects`, `ConvertElement`) and
executes the spell with `ctx.metadata["nativeAbility"] = true` so mana/cooldown are not charged
twice.

Support runes are pure JSON (`Slot: "Support"`, keywords, `AttributeModifiers`, `OnHitEffects`,
`ConvertElement`). Each ability line takes 1 core + 2 supports; identical supports stack.

### Passive runes

Items named `RuneCore_Passive_*` (e.g. `RuneCore_Passive_Arcane`, `_Guardian`, `_Battle`,
`_Aegis`, `_Piercing`, `_Bulwark`, `_Sorcery`, `_Executioner`) are applied by `PassiveRuneSystem` while socketed in support slots or
carried in the `RuneBag`. The
limit lives in `runecore-config.json` in the plugin data directory:

```json
{
  "maxPassiveRunes": 8
}
```

Default `8`; `0` disables; maximum `50`. Only unique passives count; support slots take priority
over the bag. Restart the server after changing the value.

3D models use native shapes `Rune_Ability.blockymodel` / `Rune_Modifier.blockymodel` with custom UV-atlas textures in `Common/Items/Runes/Rune_Textures/RuneCore_*.png` generated by `scripts/generate_rune_textures.py` (`--check` validates drift); icons live in
`icons/runes/*.svg` and the organized `Common/Icons/Items/RuneCore/Runes/{Core,Support}/` + `Common/Icons/Items/RuneCore/Passives/` PNG trees. See the full rune and recipe
table in README section 8.1 and examples in `API_USAGE.md`.


## 6. World Magic, RuneAlchemy Roll Profiles and Grimoire Command

- **Themed grimoires:** nine Workbench-crafted items (`RuneCore_Grimoire_Fire/Ice/Lightning/Poison/Wind/Earth/Life/Void/Shadow`) partition all 25 spells with no duplicates; recipes follow 2 primary essence + 1 Mind + 1 secondary essence. `scripts/generate_grimoires.py` deterministically generates their PNG/SVG/JSON assets, `GrimoireThemes.java` registrations and EN/PT `server.lang` keys (`--check` validates drift; `--global-mode uncraftable|craftable|delete` controls legacy `RuneCore_Grimoire`).
- **Direct grimoire selection:** `/grimoire list` opens a native visual selector and `/grimoire list --text|--chat [filter]` prints chat text; `/grimoire select` without an id opens the selector while `select <id>`, `--query=<id>`, `/grimoire list|search|select|current|next|prev|previous` still resolve exact ids, normalized fragments or 1-based indexes with autocomplete and localized feedback; `/switchspell` keeps cycling. Selection and cast feedback share the persistent `PlayerDataComponent` and translation keys (EN/PT parity), and `CastResult.toMessage()` returns localized messages with a plain fallback.
- **Admin demo:** `/grimoire demo [stop]` runs a temporary 1s-per-spell cycle over the held grimoire's 25 spells. A localized HUD banner and chat name the current spell; manual right-click casts through the regular target/aim path and interaction CommandBuffer without mana/essence or cooldown, bounded to one active cycle per player, 4 casts per spell step and tracked projectile/summon cleanup on stop/finish/logout. The persisted spell selection and normal cooldown map are untouched.
- **Presentation and stability:** the 25 spells have approved per-spell VFX/audio (`SpellArt`, `FantasySpellEffects`, `TotemEffects`, `CoreEffects`, projectile configs/models). Wandering/looping audio is avoided for one-shot cues; totems are persistent fields, roots use a real movement lock with 32m range, spores/corruption are real DoTs, chain lightning draws caster→primary plus jump arcs, and the HUD maps statuses to existing `StatusEffects.ui` icons via `HudStatusResolver`, suppresses internal/unknown spell names, deduplicates icons and resolves persisted effects after reload without missing-selector crashes.
- **Fantasy spells:** eight new spells live in `CoreSpells` and `FantasySpellEffects` (`tornado`, `blizzard`, `thorns`, `vine_prison`, `fire_trap`, `flamethrower`, `summon`, `void_portal`) with persistent `ActiveBuff` fields, cone sweeps, native NPC summons (`NPCPlugin.spawnNPC` + `NPCOwner.setOwner`) and `Teleport` blinking. Area queries use `SpellArea`/`CombatRelations` ally filtering and `SpellVisuals` arcs/rings.
- **Expanded runes:** 8 fantasy core runes, 13 earlier-spell core runes (`Roots`, `Spores`, `Shock`, `Lance`, `Zephyr`, `Corruption`, `Aura`, `Hex`, `Sanctuary`, `Mire`, `Arc`, `Nova`, `Cleanse`), 4 support runes (`Cascade` AoeScale, `Venomous`, `Searing`, `Channeling`) and 3 passives (`Bulwark`, `Sorcery`, `Executioner`) map onto the grimoire payloads; `RuneCoreCastSpellInteraction` implements `AbilityAttributeBinding` and forwards `Damage`, `Duration` and `AoeScale` metadata (with matching codec fields). `summon` rotates `SummonRoster` familiars including `Spirit_Root`, `Wraith`, `Skeleton` and `Zombie`.
- **RuneAlchemy creation rolls and visuals:** `RuneAlchemyRolls` + `RuneAlchemyCraftingListener` snapshot slots on `CraftRecipeEvent.Post`, diff the newly appeared output slot after `giveOutput`, apply native `ItemRoller.roll` with `RuneCore_Roll_Arcane_T1..T3` profiles (the `Ember` profiles remain defined for compatibility) only to that new output and report results; pre-existing un-itemized items are untouched. The Arcane Staff is the remaining enchantable equipment item (the eight armor pieces and both gear sets were removed; the staff is standalone). Staff, augments and bench use custom blockymodels, textures and icons under `Common/Items/Itemization` and `Common/Blocks/Itemization`; augment and bench visuals are generated by `scripts/generate_itemization_assets.py` (`--check` validates drift); held-item models are authored in native units (`R-Attachment`, grounded pivot, `Scale` 1.0) with unmirrored top-left UV rectangles.
- **World magic:** `WorldMagicService` and `RuneCoreAltarInteraction` (`RuneCore_UseAltar`) power four right-click artifacts (`RuneCore_Artifact_*`), four altar-offered world runes (`RuneCore_WorldRune_*`) and the craftable placeable `RuneCore_RuneAltar` block; `WorldMagicItems` holds the pure id/cooldown helpers and all feedback keys live under `runecore.world.*` in `runecore.lang` (en-US/pt-BR). Artifacts and world runes are baked in native held-item units (`R-Attachment`, grounded pivot, `Scale` 1.0) with unmirrored top-left UVs; the Rune Altar uses solid non-coplanar embedded boxes preserving its `Bench_Alchemy` footprint.
