# 🛠️ RuneCore API Usage Guide

Welcome to the RuneCore development guide! This document explains how to use the RuneCore engine to create your own magical content for Hytale.

---

## 1. Getting Started

RuneCore is an **Entity-Component-System (ECS)** based engine. To use it, you generally need to register your systems in your Hytale plugin's entry point.

```java
public class MyMagicPlugin extends BasePlugin {
    @Override
    public void onEnable(EventRegistry eventRegistry) {
        // Register RuneCore systems
        eventRegistry.registerGlobal(EffectTimerListener.class);
        eventRegistry.registerGlobal(CastListener.class);
    }
}
```

---

## 2. Registering Essences

Essences are the "fuel" for your spells. Each essence is tied to one of the 20 elements.

```java
// Create a tier 1 Fire Essence
Essence fireEssence = new Essence("essence_fire", RuneElement.FIRE, 1);
RuneCore.get().registerEssence(fireEssence);
```

---

## 3. Creating Custom Status Effects

RuneCore features a robust **ActiveBuff** system. You can create effects that tick over time, have custom intervals, and clean themselves up automatically.

### Example: A Regeneration Effect
```java
RuneEffect regen = new RuneEffect("regeneration", 400) // 400 ticks duration
    .withAsset("runecore:Regeneration")
    .withBuff(ctx -> {
        // Generate a unique ID for this player's buff
        String uid = ctx.source.getUuid().toString();
        
        return ActiveBuff.builder(uid, "regeneration", 400)
            .interval(50) // Tick every 50ms (roughly every 1 tick)
            .onTick(ref -> EffectHelper.addHealth(ref, 1.0f)) // Heal on each tick
            .build();
    });

RuneCore.get().registerEffect(regen);
```

### Example: A Speed Boost
```java
RuneEffect speedBuff = new RuneEffect("speed", 1200)
    .withBuff(ctx -> {
        String uid = ctx.source.getUuid().toString();
        
        // Use EffectHelper to apply the stat change immediately
        EffectHelper.applySpeed(ctx.source.getReference(), 0.15f);
        
        return ActiveBuff.builder(uid, "speed", 1200)
            .onExpire(ref -> EffectHelper.revertSpeed(ref)) // Revert when done
            .build();
    });
```

---

## 4. Using the EffectHelper

The `EffectHelper` provides standardized methods for modifying entity stats and synchronizing them with the Hytale server.

*   **Health:** `addHealth(ref, amount)`, `subtractHealth(ref, amount)`
*   **Movement:** `applySpeed(ref, amount)`, `applySlowness(ref, amount)`, `revertSpeed(ref)`
*   **Mining:** `StatusEffectHelper.applyHaste(ref)`, `revertHaste(ref)`. Haste changes block damage per hit, not attack animation speed. See [effect behavior](docs/STATUS_EFFECTS.md).

---

## 5. Casting Spells

You can group multiple effects into a single `Spell` and cast it using a `CastContext`.
The caster pays mana and essences, spells can have a cooldown and can be self-targeted.

```java
// Define the spell
Spell fireBlast = new Spell("fire_blast", ctx -> ctx.target != null)
    .addCost("mana", 20)
    .addEssenceRequirement(RuneElement.FIRE, 1)
    .cooldown(40)                 // 2 seconds (40 ticks)
    .addEffect("burn", 100)       // optional effect duration
    .addEffect("instant_damage");

RuneCore.get().registerSpell(fireBlast);

// Resolve the target before casting
Ref<EntityStore> target = SpellTargeting.resolve(
        playerEntityRef, event.getTargetEntityRef(), SpellTargeting.DEFAULT_RANGE, store, false);

if (target != null) {
    CastContext ctx = new CastContext(playerRef, target, world, 1.0);
    CastResult result = RuneCore.get().castSpellResult("fire_blast", ctx);
    if (!result.success()) {
        playerRef.sendMessage(result.toMessage());
    }
}
```

Checks applied automatically by `castSpellResult`:

- **Mana:** reads the native mana stat and fails if the player cannot afford the cost.
- **Essences:** looks up registered essence items in hotbar, storage, backpack and utility;
  consumes them only after all checks pass.
- **Cooldown:** per player and per spell; `castSpell(...)` remains as a `boolean` shortcut.
- **Duration:** `addEffect(id, ticks)` sets an override; native `Duration` support runes can
  multiply it through `ctx.metadata["durationMultiplier"]`.
- **Target:** `SpellTargeting` uses the requested target or raycasts where the player is looking;
  offensive spells never fall back to hitting the caster. Use `.selfTarget()` for buffs/heals.

---

## 6. Combat Attributes

Combat attributes (armor, penetration, damage, ...) are **registrable data**, not a fixed list.
RuneCore ships eight of them; your mod can add its own and have it participate in combat.

### Reading and writing

`RuneAttributes` is the entry point. Every method is null-safe and returns `Optional` rather
than throwing during a damage event.

```java
// built-ins
RuneAttributes.of(playerUuid).ifPresent(attrs -> {
    float armor = attrs.get(CoreAttributes.ARMOR);
    attrs.setBase(CoreAttributes.MAGIC_RESIST, 25f);
});

// from an entity ref or a PlayerRef
RuneAttributes.of(entityRef).ifPresent(attrs -> ...);
```

### Base values vs modifiers

A resolved attribute is `base + sum(modifiers)`, clamped to the attribute's declared bounds.
Modifiers are named, so they can be removed exactly — this is how equipment applies and undoes
its bonuses.

```java
attrs.setBase(CoreAttributes.ARMOR, 10f);
attrs.addModifier("mymod:blessing", CoreAttributes.ARMOR, 5f);   // resolves to 15
attrs.removeModifier("mymod:blessing");                          // back to 10
```

Registering the same modifier id again **replaces** it rather than stacking, so re-applying on
every equipment change is safe.

### Declaring your own attribute

```java
public static final RuneAttribute LIFESTEAL =
        AttributeRegistry.register(RuneAttribute.fraction("mymod:lifesteal", 1f));

// positive() → 0..∞, fraction(max) → 0..max
```

Ids are namespaced and lower-cased. Registering an id someone else already took throws
`IllegalStateException` — silently replacing it would corrupt their damage maths.

---

## 7. Damage Pipeline

RuneCore cannot know what your attribute *means*, so behaviour is contributed rather than
inferred: register the attribute, then register a stage that reads it.

```java
DamagePipeline.register("mymod:crit", DamagePipeline.AFTER_MITIGATION, (ctx, damage) ->
        ThreadLocalRandom.current().nextFloat() < ctx.attacker().get(CRIT_CHANCE)
                ? damage * 2f
                : damage);
```

### Priorities

| Anchor | When it runs |
| :--- | :--- |
| `BEFORE_MITIGATION` | before armor/resist — flat changes to the incoming amount |
| `MITIGATION` | where RuneCore's own armor/resist/shield maths happens |
| `AFTER_MITIGATION` | multiplicative effects such as crits |
| `FINAL` | last word on the number |

Lower runs earlier; any `int` works if you need to sit between two anchors.

### Things worth knowing

- **In PvP, `BEFORE_MITIGATION` stages are ignored.** That path derives damage from the
  attacker's stats and weapon instead of scaling the engine's number, so there is nothing for an
  earlier stage to modify. Stages at `AFTER_MITIGATION` and later always apply.
- **A stage that throws is logged and skipped**, never allowed to abort the hit — a broken stage
  must not make players invulnerable.
- Stages run on the thread that raised the damage event. Keep them cheap and non-blocking.
- Registering the same id twice replaces the stage, so reloading your content will not stack it.

---

## 8. Registering Items and Creatures

```java
// a weapon: contributes while held, at the moment of the hit
RuneAttributes.registerItem("MyMod_Blade",
        ItemCombatData.builder().physicalDamage(30f).armorPenetration(5f).build());

// armour: contributes while equipped
RuneAttributes.registerItem("MyMod_Plate",
        ItemCombatData.builder().armor(20f).magicResist(8f).build());

// a creature: how it deals damage, and how it takes it
RuneAttributes.registerCreature("MyBoss",
        CreatureCombatData.magic(20f).withDefense(35f, 40f, 0.1f));
```

The creature key is the model asset's file name, without path or namespace — the same thing the
damage interceptor parses at runtime. A creature that is not registered is left alone entirely.

Both methods return `false` when the registry is not up yet, so you can log or retry instead of
guessing.

---

## 9. Interactive Item Manager

RuneCore provides a generic, unified API to add clickable (interactive) items to your mod, eliminating the need to write repetitive codecs or create hundreds of `RootInteractions` JSON files.

### How to use in Hytale:
Simply create the full JSON for your item (`Items/MyItem.json`) and reference RuneCore's generic interaction in the interaction block:
```json
{
  "DisplayName": "Magic Book",
  "Model": "Items/Consumables/Potions/ItemMagicBook.blockymodel",
  "MaxStackSize": 1,
  "Interactions": {
    "Secondary": "RuneCore_GenericItemUse"
  }
}
```

### How to register in code:
In your plugin/mod's `onEnable()` or `init()`, call `RuneCoreItemManager`:
```java
RuneCoreItemManager.register("MyItem", (player, playerRef) -> {
    playerRef.sendMessage(Message.raw("You clicked my custom item!"));
    // You can open UIs, consume the item from the inventory, etc., here.
});
```
The manager automatically detects which item the player is holding (by reading the ID suffix) and executes the corresponding code block!

---

## 10. Native Ability Runes & Grimoire

RuneCore builds on Hytale's native `Ability` system. Each rune is a normal item with an
`Ability` block; RuneCore only registers the interaction that executes the core rune payload.

### Registering a grimoire

```java
RuneCore.get().registerGrimoire("my_grimoire", List.of("fire_blast", "shield"));
```

The built-in `MagicListener` handles right-click press on items whose id contains `grimoire` or
`spellbook` (unknown books fall back to the default `runecore_grimoire` list) and cycles the
active spell with `/switchspell`. RuneCore's craftable built-ins are nine themed grimoires
(`RuneCore_Grimoire_Fire`, `_Ice`, `_Lightning`, `_Poison`, `_Wind`, `_Earth`, `_Life`, `_Void`,
`_Shadow`), each crafted at the `Workbench` with 2 primary essence + 1 Mind Essence + 1 thematic
secondary essence and registered to a disjoint subset that together covers all 25 spells:
Fire (`fireball`, `fire_trap`, `flamethrower`), Ice (`frost_bolt`, `ice_lance`, `frost_nova`,
`blizzard`), Lightning (`lightning_shock`, `chain_lightning`), Poison (`toxic_bolt`,
`toxic_spores`), Wind (`wind_blade`, `tornado`), Earth (`entangling_roots`, `slowness_totem`,
`thorns`, `vine_prison`), Life (`mend`, `healing_aura`, `healing_totem`, `purify`, `summon`),
Void (`corruption_orb`, `void_portal`) and Shadow (`vulnerable_mark`). Each uses the native
`RuneCore_CastGrimoire` interaction (`Root_RuneCore_Grimoire_Cast`), which provides the
`CommandBuffer` for `Spell.projectile(...)`; the legacy `RuneCore_Grimoire` ID stays registered
with all 25 spells for existing saves, but its recipe is removed by default
(`python3 scripts/generate_grimoires.py --global-mode uncraftable`). The generator also writes
`GrimoireThemes.java`, icons/textures/SVGs/items and EN/PT `server.lang` keys idempotently;
use `--global-mode craftable` to restore 2 Mind + 1 Light + 1 Shadow or `delete` to remove the
legacy item JSON deliberately (destructive for existing saves). Other grimoires keep using
`MagicListener` as fallback.

Area and chain spells consult `CombatRelations.isAlly(casterRef, targetRef, store)` before applying
hostile effects: players are allies of each other, NPCs owned by the caster (`NPCOwner`) and
members of the same `EntityGroup` are allies, and NPCs with `Attitude.FRIENDLY`/`REVERED` toward
the caster are skipped. `SpellArea` provides sorted enemy/ally sphere queries, while `SpellVisuals`
spawns world particles, rings and bowed `Lightning` arcs between `chain_lightning` targets.
Approved presentation is centralized in `SpellArt` (casts/effect ticks), `FantasySpellEffects`,
`TotemEffects`, `CoreEffects` and the custom projectile configs/models; totems are persistent
`TotemEffects` fields, `entangling_roots` locks movement up to 32m, and `StatusEffects.ui` gives the
HUD uses `HudStatusResolver` to map native/internal effect ids to existing `StatusEffects.ui` icons (for example `RuneCore_FrostNova`/`Freeze`/`Ability_Frost_Freeze` -> native Frozen) and suppresses internal/unknown plain-name markers; saved effects resolve through `EffectControllerComponent` after reload and duplicate icons are deduplicated, while demo/cast feedback stays in the separate banner/chat.

Grimoire spell selection can be driven from commands without losing the old cycling flow:

- A new player starts with no selected spell; casting before selecting one shows a localized message pointing to `/grimoire list` and `/grimoire select` (native interaction and `MagicListener` fallback).
- `/switchspell` cycles to the next spell; with no selection it starts at the first spell (kept for backwards compatibility).
- `/grimoire list` opens the native visual selector (active spell highlighted, selection saved in `PlayerDataComponent`); `/grimoire list --text [filter]` or `--chat` shows the chat list with the active marker (if any), mana and cooldown; filters work as `/grimoire list --text --query=frost` or `/grimoire list frost --text`.
- `/grimoire search <query>` filters by normalized id fragments (`frost nova`, `frost-nova` and `frost_nova` match).
- `/grimoire select` without an id opens the visual selector; `/grimoire select <spell|index>`, `/grimoire select --query=<id>` (or `/grimoire <spell|index>`) selects an exact id, unique fragment or 1-based index and reports the active slot. The `select`/`query` arguments are searchable with spell-id suggestions.
- `/grimoire current` shows the explicit selection or the no-selection hint; `/grimoire next` starts at the first spell and `/grimoire prev` at the last when nothing is selected. Explicit selections persist, including the first slot; legacy index `0` stays unselected while non-zero legacy indexes are preserved.
- Command arguments accept positional query text (`/grimoire search frost`, `/grimoire select chain_lightning`) and named `--query=...`, tolerate trailing `:` on action tokens, and use localized EN/PT feedback (including missing-essence names/counts via `CastResult.localizedMessage` and `CastResult.toMessage()`).
- Admin test demo: while holding a grimoire, `/grimoire demo` (requires `hytale:Admin`, singleplayer owner or `runecore.grimoire.demo` permission) walks all 25 grimoire spells in order at 1s each as a temporary HUD/chat-labeled override. Right-clicking casts the current demo spell manually via the normal targeting/aim path and interaction CommandBuffer, with no mana/essence cost and no cooldown; the persisted selection and normal cooldown entries are never modified. `/grimoire demo stop` ends it. There is no auto-cast: at most 4 manual casts per 1s spell step and one active cycle per player. Stop/completion/logout/rapid-restart cleanup removes demo-created projectiles/summons, newly added native effects and tick buffs, restores snapshot player/target models and visibility, cancels pending demo teleports, and runs a per-tick model guard; `void_portal` travels horizontally to avoid burying the character.

The lookup logic lives in `GrimoireSelection` (`resolve`, `filter`, `suggest`) and can be reused by UIs or
other commands; feedback strings are localized in `runecore.lang` (en-US and pt-BR).

### Core rune

Create a `RootInteraction` in the asset pack pointing at RuneCore's interaction:

```json
{
  "RequireNewClick": true,
  "Interactions": [
    { "Type": "RuneCore_CastSpell", "SpellId": "rune_ember" }
  ]
}
```

Then reference that root from the rune item:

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

When executed, `RuneCoreCastSpellInteraction`:

1. implements Hytale's `AbilityAttributeBinding` and declares the codec fields `DamageAttribute`
   (default `Damage`), `DurationAttribute` (default `Duration`) and `AoeScaleAttribute` (default
   `AoeScale`); the RuneCore root interactions declare all three explicitly. The same resolved
   names are used at runtime when reading `ImpactModifiers`, so keyword auditing and support-rune
   modifiers always reference the same attributes;
2. resolves a target with `SpellTargeting` (self for buffs, aim raycast for offensive runes);
   projectile core runes can fire at open air and receive the interaction `CommandBuffer`;
3. reads `ImpactModifiers` to apply support-rune damage/duration/area modifiers and `OnHit`
   effects, forwarding `Damage`, `Duration` and `AoeScale` metadata into the spell context;
4. sets `ctx.metadata["nativeAbility"] = true` and calls `castSpellResult` without charging
   mana, essences or cooldown again — Hytale already handled those in the Ability chain.

Support runes are pure JSON: use `AttributeModifiers` (e.g. `"Damage"`, `"Cost"`, `"Duration"`)
and/or `OnHitEffects` (e.g. `"Burn"`) gated by keywords. Java-side integration with
`RuneCore.get().registerSpell(spell)` + `registerEffect(effect)` still works the same way.

### Models and icons

- 3D models: native shapes `Items/Runes/Rune_Ability.blockymodel` (core, 64×64 atlas)
  and `Items/Runes/Rune_Modifier.blockymodel` (support/passive, 96×32 atlas), with
  custom atlas textures `Common/Items/Runes/Rune_Textures/RuneCore_*.png` painted on
  the real UV regions (socket icon + glow overlay). Regenerate with
  `python3 scripts/generate_rune_textures.py`; `--check` verifies drift.
- RuneCore icons: SVG sources in `icons/runes/` and organized 64×64 PNGs in
  `Common/Icons/Items/RuneCore/Runes/{Core,Support}/` and `Common/Icons/Items/RuneCore/Passives/`.

---

## 11. Passive Runes & Configuration

Current passive runes use the `RuneCore_Passive_` item-id prefix and are applied by
`PassiveRuneSystem`. They can sit in the ability bench support slots or in the `RuneBag`.

- The limit lives in `runecore-config.json` inside the plugin data directory, created with
  defaults on first launch:
  ```json
  {
    "maxPassiveRunes": 8
  }
  ```
- Default: **8**. `0` disables passives; the maximum accepted value is **50**.
- Only **unique** passives count: duplicate copies of the same item do not stack.
- Support-slot passives are chosen first; the rest is filled from the `RuneBag` up to the limit.
- Changed the limit? Restart the server; passives are also recomputed on join and whenever
  `AbilitySlots` or `RuneBag` changes.

Current passives:

| Item | Effect |
| :--- | :--- |
| `RuneCore_Passive_Arcane` | +10 magic damage |
| `RuneCore_Passive_Guardian` | +8 armor and +4 magic resist |
| `RuneCore_Passive_Battle` | +6 physical damage |
| `RuneCore_Passive_Aegis` | +5% damage reduction |
| `RuneCore_Passive_Piercing` | +8 armor penetration |
| `RuneCore_Passive_Bulwark` | +4 armor and +3% damage reduction |
| `RuneCore_Passive_Sorcery` | +8 magic penetration |
| `RuneCore_Passive_Executioner` | +5 true damage |

The earlier-expansion coverage wave adds 13 core runes (`RuneCore_Rune_Roots`, `_Spores`, `_Shock`, `_Lance`, `_Zephyr`, `_Corruption`, `_Aura`, `_Hex`, `_Sanctuary`, `_Mire`, `_Arc`, `_Nova`, `_Cleanse`) mapped to the 13 grimoire spells `rune_entangling_roots`, `rune_toxic_spores`, `rune_lightning_shock`, `rune_ice_lance`, `rune_wind_blade`, `rune_corruption_orb`, `rune_healing_aura`, `rune_vulnerable_mark`, `rune_healing_totem`, `rune_slowness_totem`, `rune_chain_lightning`, `rune_frost_nova` and `rune_purify`; projectile core runes now receive the interaction `CommandBuffer` and can fire at open air. `summon` rotates two distinct natives from `SummonRoster`, including `Spirit_Root` and undead roles (`Wraith`, `Skeleton`, `Zombie`) alongside beast/nature/elemental familiars.

The fantasy expansion also adds 8 core runes (`RuneCore_Rune_Tempest`, `_Glacier`, `_Bramble`, `_Vine`, `_Cinder`, `_Inferno`, `_Beast`, `_Rift`) mapped to `rune_tornado`, `rune_blizzard`, `rune_thorns`, `rune_vine_prison`, `rune_fire_trap`, `rune_flamethrower`, `rune_summon` and `rune_void_portal`, plus 4 support runes (`_Cascade` scaling `AoeScale`, `_Venomous` applying `Poison_T1`, `_Searing` applying `Flame_Staff_Burn`, `_Channeling` reducing `Duration` costs). `RuneCoreCastSpellInteraction` now forwards `AoeScale` from `ImpactModifiers` as `ctx.metadata["aoeScale"]`, which the persistent area effects read.

---

## 12. World Magic API

`com.cookie.runecore.world` exposes the world magic layer:

- `WorldMagicItems` — pure enum/id mapping for `Artifact` (`EmberHeart`, `FrostSigil`, `GaleFeather`, `VoidEye`) and `WorldRune` (`Ember`, `Frost`, `Storm`, `Void`), plus `isReady(now, readyAt)` / `remainingSeconds(now, readyAt)` helpers.
- `WorldMagicService` — `init()` registers the artifact and world rune item suffixes with `RuneCoreItemManager`. Right-click artifacts call `RuneCore_GenericItemUse` → artifact handler (per-player cooldown, AoE/support/blink/void effects, localized messages). `useAltar(playerRef, entityRef, world, store, blockPos, heldItem)` returns an `AltarResult` (`ACTIVATED`, `RECHARGED`, `INFO`, `ON_COOLDOWN`) and runs the altar ritual or artifact recharge; `rechargeArtifact(uuid, artifact)` clears a cooldown.
- `RuneCoreAltarInteraction` — registered as the `RuneCore_UseAltar` block interaction codec; delegates to `WorldMagicService.useAltar`, then consumes one held world rune via `InteractionContext.getHeldItemContainer()`/`getHeldItemSlot()` when the result is `ACTIVATED`.

All hostile world magic uses `SpellArea.enemiesInSphere` (ally filtering from `CombatRelations`) and `SpellVisuals` for rings/arcs/particles; feedback strings are localized under `runecore.world.*` in both `runecore.lang` files. `RuneCore_RuneAltar` is a workbench-crafted block item using the custom `Common/Blocks/RuneAltar.blockymodel`/texture and the `Use` interaction `RuneCore_UseAltar`.

---

## 🔮 Pro Tips

1.  **Unique IDs:** Always use `playerRef.getUuid().toString()` as the UID for buffs to ensure they are correctly removed when the player disconnects.
2.  **Stat Reversion:** If you modify a stat (like speed), always specify an `onExpire` callback in your `ActiveBuff` to revert it.
3.  **Check Context:** Always check if `ctx.source` or `ctx.target` is null before applying effects.
4.  **Namespace everything:** attribute ids, modifier ids and pipeline stage ids are all global. Prefix them with your mod id (`mymod:`) so you cannot collide with RuneCore or another mod.
5.  **Modifiers over base values:** if your effect is temporary, use `addModifier`/`removeModifier` rather than writing the base — otherwise you have to remember the previous value to restore it.
