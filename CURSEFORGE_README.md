# RuneCore

<p align="center">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/logo/runecore-logo.png" alt="RuneCore" height="200">
</p>

_Read this in [Portuguese](https://raw.githubusercontent.com/cookieukw/RuneCore/main/README-PTBR.md) · [API Guide](https://raw.githubusercontent.com/cookieukw/RuneCore/main/API_USAGE.md) · [API Reference](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/API_REFERENCE.md) · [Technical Docs](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/ELEMENTS.md) · [Status Effects](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/STATUS_EFFECTS.md) · [Manual](https://raw.githubusercontent.com/cookieukw/RuneCore/main/RuneCore_Manual.md) · [RuneAlchemy](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/RUNEALCHEMY.md)_

**RuneCore** is an elemental magic engine and modding framework for Hytale. It begins with a simple loop — defeat creatures, gather elemental essences — and unfolds into a complete arcane progression: brew potions at the Alchemy Bench, choose one of nine themed grimoires, cast 25 distinct spells, socket 46 runes, enchant an Arcane Staff up to Tier III, and offer World Runes at the Rune Altar.

Everything is built on Hytale's native foundations — `Ability`, `Itemization`, projectiles, effects and models — so it fits into the world as playable content and stays open as an API for other mods.

> **Project Status: In Development — version 2.0.0**
>
> - **Functional:** Core commands, player status management, essence drops, combat, grimoire with 25 spells (native projectiles, totems, area heal, chain lightning, frost nova, cleansing and fantasy fields/cones/summons/void portal), expanded native runes (core/support/passive), passive rune configuration, **RuneAlchemy/Itemization** (enchantable Arcane Staff, 8 affixes, 3 tiers, affix pools, 5 augments, creation roll profiles, custom visuals and Enchanting Bench) and **world magic** (4 artifacts, 4 world runes and the Rune Altar).
> - **API:** Testing phase.
> - **Visuals:** Custom logo, essence icons, vector icons for all 46 runes, icons/emblems for the 9 themed grimoires, RuneAlchemy equipment/augment/bench icons, artifact/world rune/altar icons, custom 3D models/textures for runes, grimoires, equipment, projectiles and blocks, and custom visual effects (`RuneCore_Windstrike`, `RuneCore_Corruption`, `RuneCore_HealingAura`, `RuneCore_Mark`, `RuneCore_FrostNova`, `RuneCore_Purify`).
> - **Requirements:** Hytale **0.9.0** (pre-release; supported from **0.9.0-pre.2+** with Java **27**).
> - **Next Steps:** Balance pass, in-game tuning of the new fantasy/world magic and additional localization polish.

---

## Where to start

1. [Installation and requirements](https://github.com/cookieukw/RuneCore/blob/main/README.md#installation-and-requirements) — drop the JAR, check the toolchain and build if needed
2. [Player guide: from your first spell to the altar](https://github.com/cookieukw/RuneCore/blob/main/README.md#player-guide-from-your-first-spell-to-the-altar) — the short, illustrated path through the mod
3. [The 25 spells](https://github.com/cookieukw/RuneCore/blob/main/README.md#the-25-spells) — visual selector, themed grimoires, commands and 3D projectiles
4. [46 runes: shape your spell](https://github.com/cookieukw/RuneCore/blob/main/README.md#46-runes-shape-your-spell) — core, support and passive runes
5. [RuneAlchemy and Enchanting](https://github.com/cookieukw/RuneCore/blob/main/README.md#runealchemy-and-enchanting) — Arcane Staff, affixes, augments and the Enchanting Bench
6. [World magic: artifacts, world runes and the Rune Altar](https://github.com/cookieukw/RuneCore/blob/main/README.md#world-magic-artifacts-world-runes-and-the-rune-altar)
7. [Essences, loot and potion recipes](https://github.com/cookieukw/RuneCore/blob/main/README.md#essences-loot-and-potion-recipes)
8. [Combat, attributes and status effects](https://github.com/cookieukw/RuneCore/blob/main/README.md#combat-attributes-and-status-effects)
9. [Under the hood: API, tools and build](https://github.com/cookieukw/RuneCore/blob/main/README.md#under-the-hood-api-tools-and-build)
10. [Visual identity and gallery](https://github.com/cookieukw/RuneCore/blob/main/README.md#visual-identity-and-gallery)

## The other tracks

This README is written for **players**. If you run a server or develop mods:

- **Server and administration** — use the command reference in [The 25 spells](https://github.com/cookieukw/RuneCore/blob/main/README.md#the-25-spells), [Combat, attributes and status effects](https://github.com/cookieukw/RuneCore/blob/main/README.md#combat-attributes-and-status-effects), and the build/validation tools under [Under the hood](https://github.com/cookieukw/RuneCore/blob/main/README.md#under-the-hood-api-tools-and-build).
- **Developers** — start with [API_USAGE.md](https://raw.githubusercontent.com/cookieukw/RuneCore/main/API_USAGE.md), [docs/API_REFERENCE.md](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/API_REFERENCE.md), [RuneCore_Manual.md](https://raw.githubusercontent.com/cookieukw/RuneCore/main/RuneCore_Manual.md), [docs/ELEMENTS.md](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/ELEMENTS.md) and [docs/RUNEALCHEMY.md](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/RUNEALCHEMY.md).

## At a glance

- **RuneAlchemy using 0.9 native Itemization:** enchantable Arcane Staff, Tiers I–III, 8 affixes across 3 ranks, affix pools, 5 augments and the Enchanting Bench (`OpenItemizationBench`).
- **Expanded grimoire with 25 spells:** the 4 original spells (`fireball`, `toxic_bolt`, `frost_bolt`, `mend`) launch real native projectiles, 13 expansion spells were added (`entangling_roots`, `toxic_spores`, `lightning_shock`, `ice_lance`, `wind_blade`, `corruption_orb`, `healing_aura`, `vulnerable_mark`, `healing_totem`, `slowness_totem`, `chain_lightning`, `frost_nova`, `purify`) and 8 fantasy spells (`tornado`, `blizzard`, `thorns`, `vine_prison`, `fire_trap`, `flamethrower`, `summon`, `void_portal`) bring persistent fields, cones, summons and teleportation. `/grimoire list` opens a native visual selector (with `--text`/`--chat` for the chat list), `/grimoire select` without an id opens the same selector, and `/grimoire select <id>` or `--query=<id>` selects directly with autocomplete and localized EN/PT feedback.
- **46 runes and nine themed grimoires:** 27 core runes, 11 support runes and 8 passive runes; nine Workbench-crafted themed grimoires partition all 25 spells without overlap.
- **World magic and crafting stations:** 4 artifacts, 4 world runes and the placeable Rune Altar, plus recipes at the Alchemy Bench, Workbench, Ability Bench and custom Enchanting Bench.
- **Native grimoire interaction:** `RuneCore_CastGrimoire` receives the interaction `CommandBuffer` and calls `ProjectileModule.spawnProjectile`; other grimoires keep using the `MagicListener` fallback.
- **New effects and mechanics:** self-centred AOE, chained lightning jumps, harmful-effect cleansing, native combat/mining status modifiers, configurable projectiles (`Server/ProjectileConfigs/RuneCore/`) and deployable totems.
- **Updated base:** Hytale `0.9.0` (pre-release; supported from `0.9.0-pre.2+`) and Java 27.

### Key features

- **20 Elements:** Categorized into Basic, Advanced, Unstable, and Chemical tiers.
- **Modular API:** Direct registration for custom essences, spells, and status effects.
- **Persistent Status Effects:** Ticking buff/debuff system (Poison, Regeneration, Frozen, Bleeding, etc.) supporting custom world logic.
- **Resource Management:** Player stat trackers for mana, stamina, and custom attributes.
- **Grimoire and runes:** 25 spells, 9 craftable themed grimoires + legacy grimoire, 46 runes (27 core, 11 support and 8 passive) and the admin `/grimoire demo [stop]` command.
- **RuneAlchemy/Itemization:** enchantable Arcane Staff, 8 affixes across 3 ranks, Tiers I–III, affix pools, 5 augments and the Enchanting Bench.
- **World magic:** 4 artifacts, 4 world runes and the Rune Altar with rituals and artifact cooldown refresh.
- **Crafting stations:** Alchemy Bench, Workbench, Ability Bench, Enchanting Bench and Rune Altar (details and recipes in [Crafting stations and the Rune Altar](https://github.com/cookieukw/RuneCore/blob/main/README.md#crafting-stations-benches-and-the-rune-altar)).

For element details and design notes, refer to [**ELEMENTS.md**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/ELEMENTS.md).

### Overview

RuneCore expands Hytale's native foundation into a modular engine for elemental interactions, status effects, custom RPG attributes, and alchemy recipes. The mod offers both ready-to-use mechanics and an extensible API for integration with other mods.

---

## Installation and requirements

> **Requirements**
> - **Hytale:** 0.9.0 pre-release, supported from **0.9.0-pre.2+** (the project targets Hytale 0.9.0 and Java 27).
> - **Java 27:** needed only to build from source or run the Gradle tasks.
> - **Python 3 + Pillow/numpy:** needed only to regenerate assets/icons (the mod itself has no extra runtime dependency).

### Install

1. Place the RuneCore JAR in Hytale's `Mods` folder.
2. Launch Hytale and enter a world.
3. Craft a themed grimoire or your first rune at the Workbench, and follow the [Player guide](https://github.com/cookieukw/RuneCore/blob/main/README.md#player-guide-from-your-first-spell-to-the-altar).

> **Note:** Close the game before building from source
> The `deploy` task uses an atomic copy, but building with the game closed is still safer: Hytale watches the `Mods` folder and can reload the mod while a JAR is being replaced.

### Build setup and tooling

Set up project paths before compiling:

### `local.properties`
```properties
hytale.assets.path=/path/to/Hytale/install/pre-release/package/game/latest/Assets.zip
hytale.mods.dest=/path/to/Hytale/UserData/Mods/
# Optional: use the installed server API instead of libs/HytaleServer.jar
hytale.server.jar=/path/to/Hytale/install/pre-release/package/game/latest/Server/HytaleServer.jar
```

The project targets **Hytale 0.9.0** (pre-release; supported from **0.9.0-pre.2+**) and the Gradle **Java 27** toolchain. Avoid setting `org.gradle.java.home` to a machine-specific path; install JDK 27 and Gradle will select it. If Gradle does not auto-detect JDK 27, pass its path:
`./gradlew build deploy -Porg.gradle.java.installations.paths=/path/to/jdk27`.

### Build Commands
- **Build + Deploy (recommended):** `./gradlew build deploy`
- **Build Jar:** `./gradlew jar`
- **Tests:** `./gradlew test`
- **Grimoire assets:** `python3 scripts/generate_grimoires.py` (add `--global-mode uncraftable|craftable|delete` to change the legacy item policy)
- **Check grimoire assets:** `python3 scripts/generate_grimoires.py --check`
- **Engine Version:** `./gradlew hytaleVersion`
- **Extract Schemas:** `./gradlew generateSchemas`
- **Validate Assets:** `./gradlew validateAssets`
- **Validate Prefabs:** `./gradlew validatePrefabs`

To test against another installation, override the server JAR:
`./gradlew -Phytale.server.jar=/path/to/Server/HytaleServer.jar test jar`

---

## Player guide: from your first spell to the altar

The shortest path from “I installed RuneCore” to a complete arcane setup. You do not need to do every step in order, but this is how the pieces fit together.

### 1. Gather elemental essences

Defeated creatures have a **25%** base chance to drop elemental essences. Each element has its own source creatures and icon — see the [loot table](https://github.com/cookieukw/RuneCore/blob/main/README.md#essences-loot-and-potion-recipes) for the full list.

<p>
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Fire_Essence.png" height="48" alt="Fire Essence">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Water_Essence.png" height="48" alt="Water Essence">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Earth_Essence.png" height="48" alt="Earth Essence">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Wind_Essence.png" height="48" alt="Wind Essence">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Ice_Essence.png" height="48" alt="Ice Essence">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Lightning_Essence.png" height="48" alt="Lightning Essence">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Life_Essence.png" height="48" alt="Life Essence">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Shadow_Essence.png" height="48" alt="Shadow Essence">
</p>

> **Craft-only essences:** **Time Essence** (`Ingredient_Time_Essence`) is crafted at the `Workbench` (`Workbench_Crafting`) from 1 Aether + 1 Mind + 1 Crystal Essence. **Acid Essence** (`Ingredient_Acid_Essence`) is crafted there from 1 Poison + 1 Water Essence. Both use only dropped essences and keep Time-based runes and augments accessible.

### 2. Brew your first potions

Potions are crafted at the **Alchemy Bench** with a Glass Bottle (`Potion_Empty`) + one elemental essence + a secondary material (base craft time: 4 seconds). Every recipe is listed under [Potion recipes](https://github.com/cookieukw/RuneCore/blob/main/README.md#potions-at-the-alchemy-bench).

<p>
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Speed.png" height="48" alt="Speed Potion">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Regeneration.png" height="48" alt="Regeneration Potion">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Poison.png" height="48" alt="Poison Potion">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Strength.png" height="48" alt="Strength Potion">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Fire_Resistance.png" height="48" alt="Fire Resistance Potion">
</p>

### 3. Pick a themed grimoire

Each of the nine themed grimoires is crafted at the Workbench in 3 seconds with 2 primary essence + 1 Mind Essence + 1 secondary essence. Together they cover all 25 spells with no duplicates. Pick the fantasy you want and open its page in [The 25 spells](https://github.com/cookieukw/RuneCore/blob/main/README.md#the-25-spells).

<p>
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Fire.png" height="48" alt="Fire Grimoire">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Ice.png" height="48" alt="Ice Grimoire">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Lightning.png" height="48" alt="Lightning Grimoire">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Poison.png" height="48" alt="Poison Grimoire">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Wind.png" height="48" alt="Wind Grimoire">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Earth.png" height="48" alt="Earth Grimoire">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Life.png" height="48" alt="Life Grimoire">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Void.png" height="48" alt="Void Grimoire">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Shadow.png" height="48" alt="Shadow Grimoire">
</p>

### 4. Build a rune line

Socket a **core rune** and up to **two support runes** at the Ability Bench (`Bench_Abilities`), then cast with `Ability2`/`Ability3` while holding a weapon. Passive runes work while socketed in a support slot or carried in the `RuneBag`, up to `maxPassiveRunes` (default 8) in `runecore-config.json`.

<p>
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ember.png" height="48" alt="Ember Rune">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Venom.png" height="48" alt="Venom Rune">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Frost.png" height="48" alt="Frost Rune">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ward.png" height="48" alt="Ward Rune">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Empower.png" height="48" alt="Empower Rune">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Arcane.png" height="48" alt="Arcane Passive Rune">
</p>

> **New here?** Start with `Ember` (fire) or `Frost` (ice), then add `Empower` for +35% damage on a `Damage` ability. Full coverage lives under [46 runes](https://github.com/cookieukw/RuneCore/blob/main/README.md#46-runes-shape-your-spell).

### 5. Cast the 25 spells

Right-click while holding a grimoire to cast the selected spell. Use `/grimoire list` for the visual selector or `/switchspell` to cycle. Each spell in the selector below uses the existing icon of its matching rune, plus its cost and cooldown.

<p align="center">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ember.png" height="48" alt="Ember Rune">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Venom.png" height="48" alt="Venom Rune">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Frost.png" height="48" alt="Frost Rune">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vital.png" height="48" alt="Vital Rune">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Tempest.png" height="48" alt="Tempest Rune">
</p>

### 6. Upgrade an Arcane Staff

Craft the standalone **Arcane Staff** at the Workbench (3 Mind + 2 Crystal + 2 Cobalt Bar), then open the **Enchanting Bench** (`OpenItemizationBench`) to add affixes, reroll values, raise ranks or upgrade its tier. Arcane Staffs roll affixes when newly crafted, from Tier I up to Tier III.

<p>
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Weapon_Arcane_Staff.png" height="48" alt="Arcane Staff">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Enchanting_Bench.png" height="48" alt="Enchanting Bench">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Augment_AddAffix.png" height="48" alt="Add Affix Augment">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Augment_RerollAffix.png" height="48" alt="Reroll Affix Augment">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Augment_UpgradeTier.png" height="48" alt="Upgrade Item Tier Augment">
</p>

### 7. Awaken the Rune Altar

Craft four **Artifacts** for right-click powers, place a **Rune Altar** (2 Metal + 2 Crystal + 2 Earth, Workbench, 4s), and bring **World Runes** to the altar for large elemental rituals. Offer an Artifact to the altar to refresh its cooldown.

<p>
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_Artifact_EmberHeart.png" height="48" alt="Ember Heart">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_Artifact_FrostSigil.png" height="48" alt="Frost Sigil">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_Artifact_GaleFeather.png" height="48" alt="Gale Feather">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_Artifact_VoidEye.png" height="48" alt="Void Eye">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_WorldRune_Ember.png" height="48" alt="Ember World Rune">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_RuneAltar.png" height="48" alt="Rune Altar">
</p>

---

## Crafting stations, benches and the Rune Altar

| Station | Type / access | What it does / recipes |
| :--- | :--- | :--- |
| **Alchemy Bench** | Native Hytale station | Brews the potions from [Essences, loot and potion recipes](https://github.com/cookieukw/RuneCore/blob/main/README.md#essences-loot-and-potion-recipes) (bottle + essence + secondary material; 4s base). |
| **Workbench** (`Workbench` / `Workbench_Crafting`) | Native Hytale station | 9 themed grimoires (3s), 46 runes (2s), Arcane Staff (3s), 5 augments (2s), 4 artifacts + 4 world runes (2s), Enchanting Bench (4s) and Rune Altar (4s); no knowledge required. |
| **Ability Bench** (`Bench_Abilities`) | Native Hytale station | Sockets core/support runes; passives also stay active from the `RuneBag` up to `maxPassiveRunes`. |
| **Enchanting Bench** (`RuneCore_Enchanting_Bench`) | Crafted at the `Workbench` (4s): 2 Metal + 2 Crystal + 2 Mind | Custom block (`Blocks/Itemization/RuneCore_Enchanting_Bench.blockymodel` + texture + icon) that opens the native Itemization UI (`OpenItemizationBench`) for affixes, augments and tier upgrades. |
| **Rune Altar** (`RuneCore_RuneAltar`) | Crafted at the `Workbench` (4s): 2 Metal + 2 Crystal + 2 Earth | Custom block (`Blocks/RuneAltar.blockymodel` + texture + icon): consumes World Runes in rituals (4s cooldown per altar) or refreshes an Artifact cooldown. |

RuneAlchemy and world magic icons are shown in the galleries above (`icons/runealchemy/` and `icons/worldmagic/`). The Enchanting Bench and Rune Altar models are packed per-face procedural 512×512 atlases scaled to native bench proportions (~64×52×34 and ~70×67×41.25 effective units with `CustomModelScale: 0.5`), using solid non-coplanar altar boxes and unmirrored top-left UV rectangles, while keeping the `Bench_Alchemy` hitbox and their interactions. Custom models/textures live under `Common/Items/Itemization/`, `Common/Items/World/`, `Common/Items/Grimoires/`, `Common/Items/Runes/`, `Common/VFX/Projectiles/` and `Common/Blocks/` (with projectile configs/models under `Server/Models/Projectiles/RuneCore/`).

---

## The 25 spells

Twenty-five spells are split cleanly across nine themed grimoires: the four original spells (`fireball`, `toxic_bolt`, `frost_bolt`, `mend`), thirteen expansion spells and eight fantasy spells bring projectiles, persistent fields, cones, summons and teleportation. Each spell in the selector below reuses the PNG used in-game for its matching rune, paired with its themed grimoire icon. No new spell artwork is generated.

### Spell selector

| Icon | Spell | Grimoire | Cost | Cooldown | Effect |
| :---: | :--- | :--- | :--- | :---: | :--- |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ember.png" alt="Fireball" height="44"> | **Fireball** `fireball` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Fire.png" alt="Fire Grimoire" height="28"> **Fire** | 20 mana + 1 Fire | 2.0s | Launches a dragon-head fireball projectile (custom model, launch sound, flame burst): fire damage 15 + burn (5s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Venom.png" alt="Toxic Bolt" height="44"> | **Toxic Bolt** `toxic_bolt` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Poison.png" alt="Poison Grimoire" height="28"> **Poison** | 15 mana + 1 Poison | 1.5s | Launches a wasp-stinger toxic dart projectile (custom yellow/purple model, hiss/impact): damage 6 + real `Poison_T1` (7s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Frost.png" alt="Frost Bolt" height="44"> | **Frost Bolt** `frost_bolt` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Ice.png" alt="Ice Grimoire" height="28"> **Ice** | 18 mana + 1 Ice | 1.75s | Launches a blue snow-comet frost bolt projectile (custom 3D model, snowflake core, trailing ice shards): ice damage 8 + freeze (1.5s) + chill (4s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vital.png" alt="Mend" height="44"> | **Mend** `mend` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Life.png" alt="Life Grimoire" height="28"> **Life** | 20 mana + 1 Life | 3.0s | Self-targeted: instant heal + regeneration. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Roots.png" alt="Entangling Roots" height="44"> | **Entangling Roots** `entangling_roots` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Earth.png" alt="Earth Grimoire" height="28"> **Earth** | 18 mana + 1 Earth | 3.0s | Roots the target in place for 5s with a real movement lock at up to **32m** range and grounded root-braid VFX (creak and snapping fibers). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Spores.png" alt="Toxic Spores" height="44"> | **Toxic Spores** `toxic_spores` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Poison.png" alt="Poison Grimoire" height="28"> **Poison** | 18 mana + 1 Poison | 2.25s | Lingering spore blight DoT for 8s with a pulsing amber/green fungal cloud and crackles on damage ticks. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Shock.png" alt="Lightning Shock" height="44"> | **Lightning Shock** `lightning_shock` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Lightning.png" alt="Lightning Grimoire" height="28"> **Lightning** | 20 mana + 1 Lightning | 2.5s | Instant electric damage + electric stun (3s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Lance.png" alt="Ice Lance" height="44"> | **Ice Lance** `ice_lance` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Ice.png" alt="Ice Grimoire" height="28"> **Ice** | 18 mana + 1 Ice | 2.25s | Launches a long faceted ice-lance projectile (custom 3D crystal model with sweeping ice fins): ice damage 10 + freeze (3s) + chill (6s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Zephyr.png" alt="Wind Blade" height="44"> | **Wind Blade** `wind_blade` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Wind.png" alt="Wind Grimoire" height="28"> **Wind** | 15 mana + 1 Wind | 1.5s | Launches a layered turquoise crescent wind-blade projectile (custom 3D cutting crescent with bright crest): wind damage 8 + knockback + slow (6s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Corruption.png" alt="Corruption Orb" height="44"> | **Corruption Orb** `corruption_orb` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Void.png" alt="Void Grimoire" height="28"> **Void** | 22 mana + 1 Void | 2.75s | Launches a void-eye corruption orb (custom 3D obsidian-framed eye with a luminous magenta pupil): damage 6 + real corruption DoT (8s) with periodic violet echoes. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Aura.png" alt="Healing Aura" height="44"> | **Healing Aura** `healing_aura` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Life.png" alt="Life Grimoire" height="28"> **Life** | 25 mana + 1 Life | 3.5s | Self-targeted: instant heal + breathing green/gold healing aura (10s) with pulsing rings and soft chime. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Hex.png" alt="Vulnerable Mark" height="44"> | **Vulnerable Mark** `vulnerable_mark` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Shadow.png" alt="Shadow Grimoire" height="28"> **Shadow** | 16 mana + 1 Shadow | 3.0s | Marks the target to take increased physical and elemental damage (6s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Sanctuary.png" alt="Healing Totem" height="44"> | **Healing Totem** `healing_totem` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Life.png" alt="Life Grimoire" height="28"> **Life** | 25 mana + 1 Life | 5.0s | Deploys a persistent server-owned healing totem field for 10s: heals nearby allies every pulse with a turquoise/gold sanctuary and chime-like cues. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Mire.png" alt="Slowness Totem" height="44"> | **Slowness Totem** `slowness_totem` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Earth.png" alt="Earth Grimoire" height="28"> **Earth** | 20 mana + 1 Earth | 4.5s | Deploys a persistent server-owned slowness totem field for 10s: slows enemies in a 5m area with low purple spectral mist/bubbles. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Arc.png" alt="Chain Lightning" height="44"> | **Chain Lightning** `chain_lightning` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Lightning.png" alt="Lightning Grimoire" height="28"> **Lightning** | 24 mana + 2 Lightning | 4.0s | Shocks the target and jumps to up to 2 nearby enemies (5m) with damage, stun and horizontal blue-violet arcs (always caster→primary) with distinct jump crackles; allies are skipped. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Nova.png" alt="Frost Nova" height="44"> | **Frost Nova** `frost_nova` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Ice.png" alt="Ice Grimoire" height="28"> **Ice** | 22 mana + 1 Ice | 3.5s | Self-centred 5m nova: ice damage 6 + freeze (2s) + slow (5s), filtered to enemies only (allies skipped). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Cleanse.png" alt="Purify" height="44"> | **Purify** `purify` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Life.png" alt="Life Grimoire" height="28"> **Life** | 20 mana + 1 Life | 4.0s | Self-targeted: cleanses harmful effects with dark ash dissolving into a clear ring, heals 4 and applies regeneration (5s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Tempest.png" alt="Tornado" height="44"> | **Tornado** `tornado` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Wind.png" alt="Wind Grimoire" height="28"> **Wind** | 28 mana + 2 Wind | 5.0s | World-anchored 5.5m whirlwind for 5s: initial pull/damage, then periodic pull, damage and weakness; allies are skipped. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Glacier.png" alt="Blizzard" height="44"> | **Blizzard** `blizzard` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Ice.png" alt="Ice Grimoire" height="28"> **Ice** | 30 mana + 2 Ice | 5.5s | 6.5m snowstorm for 6s: periodic ice damage, slow and freeze pulses on enemies only. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Bramble.png" alt="Thorns" height="44"> | **Thorns** `thorns` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Earth.png" alt="Earth Grimoire" height="28"> **Earth** | 20 mana + 1 Earth | 4.5s | Self-targeted thorn aura for 10s: resistance, periodic damage/root to enemies in 4m and light self-heal. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vine.png" alt="Vine Prison" height="44"> | **Vine Prison** `vine_prison` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Earth.png" alt="Earth Grimoire" height="28"> **Earth** | 24 mana + 2 Earth | 4.5s | Roots the target and nearby enemies in a 4.5m vine field for 4s with initial and periodic damage. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Cinder.png" alt="Fire Trap" height="44"> | **Fire Trap** `fire_trap` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Fire.png" alt="Fire Grimoire" height="28"> **Fire** | 22 mana + 1 Fire | 4.0s | Places an armed fire trap for 8s at the target position; the first enemy in 2.4m triggers a 4.5m blast with heavy damage and burn (6s). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Inferno.png" alt="Flamethrower" height="44"> | **Flamethrower** `flamethrower` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Fire.png" alt="Fire Grimoire" height="28"> **Fire** | 24 mana + 1 Fire | 4.5s | Self-targeted 3s channel: sweeps an 8.5m cone every 0.2s with fire particles, damage and short burn on enemies. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Beast.png" alt="Summon" height="44"> | **Summon** `summon` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Life.png" alt="Life Grimoire" height="28"> **Life** | 30 mana + 1 Life | 10.0s | Self-targeted: rotates 2 distinct owner-bound native familiars per cast, starting with `Spirit_Root` + `Wraith` and covering `Wolf_White`, `Kweebec_Razorleaf`, `Golem_Crystal_Thunder`, `Skeleton` and `Zombie` (friendly attitude set to caster). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Rift.png" alt="Void Portal" height="44"> | **Void Portal** `void_portal` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Void.png" alt="Void Grimoire" height="28"> **Void** | 26 mana + 1 Void | 6.0s | Self-targeted: opens portal VFX and teleports the caster ~9m along the look direction with slow falling (3s). |

### Nine themed grimoires

The nine craftable themed grimoires (the legacy `RuneCore_Grimoire` keeps the vanilla purple art):

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Fire.png" height="48" alt="Fire Grimoire"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Ice.png" height="48" alt="Ice Grimoire"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Lightning.png" height="48" alt="Lightning Grimoire"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Poison.png" height="48" alt="Poison Grimoire"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Wind.png" height="48" alt="Wind Grimoire"> |
| **Fire** | **Ice** | **Lightning** | **Poison** | **Wind** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Earth.png" height="48" alt="Earth Grimoire"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Life.png" height="48" alt="Life Grimoire"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Void.png" height="48" alt="Void Grimoire"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Shadow.png" height="48" alt="Shadow Grimoire"> | |
| **Earth** | **Life** | **Void** | **Shadow** | |

Gallery PNGs live in `icons/grimoires/` (copies of the icons in `Common/Icons/Items/RuneCore/Grimoires/`), the 64×64 textures in `Common/Items/Grimoires/` and vector emblems in `icons/grimoires/*.svg`; a combined contact sheet is generated at `icons/gallery/gallery_grimoires.png`.

Vector sources: [Fire](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Fire.svg) · [Ice](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Ice.svg) · [Lightning](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Lightning.svg) · [Poison](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Poison.svg) · [Wind](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Wind.svg) · [Earth](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Earth.svg) · [Life](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Life.svg) · [Void](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Void.svg) · [Shadow](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Shadow.svg).

RuneCore ships **nine themed grimoires** crafted at the `Workbench` (3s, no knowledge) with the native `RuneCore_CastGrimoire` interaction and the same persistent selection, visual selector and `/grimoire demo` flow as the legacy grimoire. Every one of the 25 spells belongs to exactly one themed grimoire (disjoint lists; no spell is lost), and each recipe uses **2× primary element essence + 1× Mind Essence + 1× thematic secondary essence** (4 essences total, matching the legacy recipe's cost tier):

| Themed grimoire | Item ID | Spells (in order) | Recipe (`Workbench`) |
| :--- | :--- | :--- | :--- |
| **Fire Grimoire** | `RuneCore_Grimoire_Fire` | `fireball`, `fire_trap`, `flamethrower` | 2 Fire + 1 Mind + 1 Chaos |
| **Ice Grimoire** | `RuneCore_Grimoire_Ice` | `frost_bolt`, `ice_lance`, `frost_nova`, `blizzard` | 2 Ice + 1 Mind + 1 Water |
| **Lightning Grimoire** | `RuneCore_Grimoire_Lightning` | `lightning_shock`, `chain_lightning` | 2 Lightning + 1 Mind + 1 Crystal |
| **Poison Grimoire** | `RuneCore_Grimoire_Poison` | `toxic_bolt`, `toxic_spores` | 2 Poison + 1 Mind + 1 Death |
| **Wind Grimoire** | `RuneCore_Grimoire_Wind` | `wind_blade`, `tornado` | 2 Wind + 1 Mind + 1 Aether |
| **Earth Grimoire** | `RuneCore_Grimoire_Earth` | `entangling_roots`, `slowness_totem`, `thorns`, `vine_prison` | 2 Earth + 1 Mind + 1 Life |
| **Life Grimoire** | `RuneCore_Grimoire_Life` | `mend`, `healing_aura`, `healing_totem`, `purify`, `summon` | 2 Life + 1 Mind + 1 Light |
| **Void Grimoire** | `RuneCore_Grimoire_Void` | `corruption_orb`, `void_portal` | 2 Void + 1 Mind + 1 Shadow |
| **Shadow Grimoire** | `RuneCore_Grimoire_Shadow` | `vulnerable_mark` | 2 Shadow + 1 Mind + 1 Void |

The **legacy omni-grimoire (`RuneCore_Grimoire`, 2 Mind + 1 Light + 1 Shadow)** is retained for existing saves and remains registered under `runecore_grimoire` with all 25 spells. By default `scripts/generate_grimoires.py --global-mode uncraftable` keeps the item JSON but removes its `Recipe`, so existing saved items still work while new players craft themed grimoires. `--global-mode craftable` restores the old recipe; `--global-mode delete` removes the legacy item JSON entirely (destructive: existing saves holding it will lose the item — back up and warn players before using).

### Commands, selection and admin demo

Right-click while holding the grimoire to cast; use `/switchspell` to cycle through that grimoire's registered spells (all 25 on the legacy grimoire), or use the searchable `/grimoire` command to choose one. `/grimoire list` opens the native visual selector by default, highlighting the active spell and saving the choice in the same persistent `PlayerDataComponent`; `/grimoire list --text [filter]` (alias `--chat`) keeps the textual chat list, and `/grimoire list --text --query=frost` / `/grimoire list frost --text` filters it. `/grimoire select` without an id opens the selector, while `/grimoire select chain_lightning`, `/grimoire select --query=fireball`, `/grimoire 7`, `/grimoire search frost`, `/grimoire current`, `/grimoire next|prev|previous` and direct shorthand keep working with spell-id autocomplete. Every selection reports the active spell, slot and mana/cooldown in the player's language. A new player starts with **no selected spell**: casting before choosing one shows a localized message pointing to `/grimoire list` and `/grimoire select` instead of casting `fireball` or failing on missing essences; essence requirements are still checked after selecting, with localized item names and counts. `/grimoire next` and `/switchspell` start at the first spell, `/grimoire prev` starts at the last, and explicit selections (including slot 1) persist; legacy saved index `0` stays unselected while non-zero legacy indexes are preserved. Every cast validates mana, essences, target (when required) and cooldown; cast feedback carries a `localizedMessage` (`CastResult.toMessage()`) with a plain-message fallback. **Admin test demo:** while holding a grimoire, an admin (`hytale:Admin` group, singleplayer owner or `runecore.grimoire.demo` permission) can run `/grimoire demo` to cycle the held grimoire's spell list in order (all 25 on the legacy grimoire) at 1s each as a temporary override that never changes the saved selection. A clear localized HUD banner and chat messages name the current demo spell; right-click with the grimoire casts it manually through the normal target/aim routine and interaction `CommandBuffer` with no mana/essence cost and no cooldown. `/grimoire demo stop` ends the cycle. The demo never auto-spams: each 1s spell step allows at most 4 manual casts, only one cycle can be active per player, and demo-spawned projectiles/summons are tracked and removed on stop, completion or logout. Pre-demo snapshots also restore the player/target model, remove effects and tick buffs added during the demo, repair unintended visibility changes, cancel pending demo teleports, and keep running a lightweight model guard each tick so rapid 1s switching cannot leave a character invisible or model-less; normal cooldowns and saved grimoire selections remain untouched.

### Technical notes, commands and generators

- **Themed grimoire generator:** `scripts/generate_grimoires.py` copies and recolors the global grimoire icon and 64×64 texture into nine distinct themed icons/textures plus SVG emblems (`icons/grimoires/`), writes craftable item JSONs under `Server/Item/Items/Custom/Grimoires/`, regenerates `GrimoireThemes.java` (legacy + nine theme spell lists), and updates EN/PT item names/descriptions in `server.lang`. It is deterministic/idempotent: edit `THEMES` and run `python3 scripts/generate_grimoires.py`; verify in CI with `python3 scripts/generate_grimoires.py --check`. `--global-mode uncraftable|craftable|delete` controls the legacy `RuneCore_Grimoire` item. Base source artwork is vendored in `scripts/assets/grimoires/` and can be overridden with `--source-icon`/`--source-texture`. **Projectile asset generator:** `scripts/generate_projectile_assets.py` deterministically builds the six 3D `.blockymodel` projectiles, their 512×512 per-face UV atlases (1 atlas pixel per model pixel), 192×192 preview renders (`icons/projectiles/`) and the contact sheet `icons/gallery/gallery_projectiles.png`; verify drift with `python3 scripts/generate_projectile_assets.py --check`. Models are authored at 4× units and rendered at native 0.25 scale through `UseModelScale` with hitbox and particle scales compensated 4×; forward is `-Z`, `SpawnOffset` is `(0, -0.2, -0.5)` and `SpawnRotationOffset` is zero.
- **Admin demo command:** `/grimoire demo [stop]` is restricted to admins and grimoire items only. It reuses the regular grimoire cast path (including the native interaction CommandBuffer for projectiles), keeps HUD/chat feedback localized in EN/PT, and applies demo-only cast budgets/cleanup rather than normal cooldowns. On stop/finish/logout/rapid restart it restores the player's/targets' model and removes effects/tick buffs added during the demo (including any model/visibility VFX), cancels pending demo teleports, and keeps saved grimoire selections untouched; `void_portal` uses horizontal travel so looking down cannot bury the character. See the Grimoire section above and the API docs for details.
- **Spell presentation:** approved per-spell VFX/audio is centralized in `SpellArt` (casts and effect ticks) plus `FantasySpellEffects`, `TotemEffects`, `CoreEffects` and the projectile configs/models, without changing damage, costs, cooldowns or targeting. Visual cues include the dragon-head fireball, wasp-dart toxic bolt, snow-comet frost bolt, heart-pulse mend, grounded root braid, pulsing fungal spore cloud, vertical blue-white lightning with thunder, long faceted ice lance, turquoise crescent wind blade, void-eye corruption orb, breathing healing circle, cracked red vulnerable seal, turquoise healing sanctuary, spectral purple slowness swamp, blue-violet chain arcs, radial frost-nova crystal crown, dark-ash purify, debris funnel tornado, white lateral blizzard front, bristling thorns, creaking vine cage, ember fire trap, furnace-cone flamethrower, twin summon seals/notes and an eclipse tear for `void_portal` at origin and destination. Rune payload variants reuse the matching spell art.
- **HUD status mapping:** status slots use existing native/equivalent Hytale icons from `StatusEffects.ui`, never plain spell names. `HudStatusResolver` maps `RuneCore_FrostNova`/`Freeze`/`Ability_Frost_Freeze` to native **Frozen**, `Ability_Frost_Slow`/`Slow` to Slowness, `Flame_Staff_Burn` to Burn, `Hazard_Electric_Stun` to Electrified, `RuneCore_HealingAura` to Regeneration, `RuneCore_SporeBlight`/`RuneCore_Corruption` to Poison, and hides internal markers (`RuneCore_Purify`, `RuneCore_Mark`, `RuneCore_Windstrike`, Root) and unknown effects instead of showing fallback names. Icons are deduplicated, unknown effects never send missing selectors, persisted effects resolve from `EffectControllerComponent` after reload, and demo/cast feedback stays in the separate HUD banner/chat.
- The 8 fantasy spells are persistent world-thread fields/cones/summons/teleport built in `FantasySpellEffects`. Fields tick through `ActiveBuff`/`EffectTickSystem` on captured positions, honor the native `Duration` support multiplier and `AoeScale` metadata, and use `SpellArea` ally filtering. `flamethrower`, `thorns`, `summon` and `void_portal` are self-targeted; the other new spells require a target.
- `healing_totem` and `slowness_totem` are persistent `TotemEffects` fields owned by the caster's tick system (pulses, ally/enemy filtering, despawn cleanup) instead of relying on the native deploy projectile chain.
- `summon` uses `NPCPlugin.spawnNPC` with a `SummonRoster` rotation covering `Spirit_Root` (spirit), `Wraith`/`Skeleton`/`Zombie` (undead) and beast/nature/elemental roles; it binds ownership through `NPCOwner.setOwner` and sets `Attitude.FRIENDLY` on the summon's `WorldSupport`. `void_portal` uses Hytale's `Teleport` component for players with a direct transform fallback for other entities; travel is flattened horizontally (look pitch cannot teleport under terrain/into the void) and an already-pending teleport is not stacked by rapid demo casts.
- Projectiles use the custom configs in `Server/ProjectileConfigs/RuneCore/`: `RuneCore_Fireball`, `RuneCore_Toxic_Bolt`, `RuneCore_Frost_Bolt`, `RuneCore_Ice_Lance`, `RuneCore_Wind_Blade` and `RuneCore_Corruption_Orb`, backed by custom models/textures in `Common/VFX/Projectiles/` and `Server/Models/Projectiles/RuneCore/` plus native trail/impact particles and launch/impact sounds. The six models are multi-box 3D assets with packed per-face UV atlases, generated at 4× units and rendered at 0.25 native scale (`UseModelScale`), fit inside the preserved hitboxes, point along `-Z`, and use explicit forward `SpawnOffset` `(0, -0.2, -0.5)` with zero `SpawnRotationOffset`; `ProjectileAssetContractTest` guards their atlases, bounds, palettes, offsets and gameplay payloads. `RuneCore_Corruption` and `RuneCore_SporeBlight` are dedicated custom effect assets (the old `Poison.json`/`Burn.json` overrides were removed); projectile status application uses the controller-safe native interaction.
- The legacy `RuneCore_Grimoire` and all themed grimoires use the native `RuneCore_CastGrimoire` interaction (`Root_RuneCore_Grimoire_Cast`), which supplies the `CommandBuffer` needed by `ProjectileModule.spawnProjectile`. Other books/grimoires keep using `MagicListener`, and projectile spells fall back to direct effects when cast outside an interaction.
- Projectile spells can be fired at open air (aim at the ground/air). Self-targeted spells use the caster; other spells require a valid target within range.
- `purify` removes native and RuneCore harmful statuses (poison, burn, roots, freeze, stun, slow, weakness, vulnerability, corruption, mark, bleeding, blindness, etc.) and cancels the matching internal buffs.

### Spell projectiles (3D models)

Software-rendered previews of the six custom 3D spell projectiles (`icons/projectiles/`, combined contact sheet `icons/gallery/gallery_projectiles.png`). Models are generated at 4× model units with packed 512×512 per-face UV atlases (1 atlas pixel per model pixel) and rendered at native 0.25 projectile scale through `UseModelScale`, so world size, hitboxes and particle scales stay unchanged; the forward axis is `-Z` with `SpawnOffset` `(0, -0.2, -0.5)` and zero `SpawnRotationOffset`.

| | | | | | |
| :---: | :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Fireball.png" height="72" alt="Fireball — dragon-head flame projectile"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Toxic_Bolt.png" height="72" alt="Toxic Bolt — yellow/purple wasp-stinger dart"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Frost_Bolt.png" height="72" alt="Frost Bolt — blue snow comet"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Ice_Lance.png" height="72" alt="Ice Lance — long faceted ice lance"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Wind_Blade.png" height="72" alt="Wind Blade — turquoise cutting crescent"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Corruption_Orb.png" height="72" alt="Corruption Orb — void eye with magenta pupil"> |
| **Fireball** | **Toxic Bolt** | **Frost Bolt** | **Ice Lance** | **Wind Blade** | **Corruption Orb** |

---

## 46 runes: shape your spell

RuneCore builds on Hytale's native `Ability` rune system. The **46 current runes** (27 core, 11 support and 8 passive) have **custom vector icons** in `icons/runes/*.svg` (exported as organized 64×64 PNGs in `Common/Icons/Items/RuneCore/Runes/{Core,Support}/` and `Common/Icons/Items/RuneCore/Passives/`) and use the native model shapes `Rune_Ability.blockymodel` and `Rune_Modifier.blockymodel` with custom textures in `Common/Items/Runes/Rune_Textures/RuneCore_*.png`. The 3D atlases are generated by `scripts/generate_rune_textures.py` (`--check` verifies drift) on the real native UV layouts — 64×64 `Rune_Ability` with socket `(32,0)` + glow overlay `(4,38)`, and 96×32 `Rune_Modifier` with socket `(32,0)` + overlay `(58,0)` — preserving the SVG/PNG icons. The icon gallery sits right below and the reference table covers all 46 runes. All RuneCore items declare a native animation contract: runes, augments, artifacts and world runes use `Item`, the Arcane Staff uses `Staff`, grimoires use `Spellbook` with the native `DroppedItemAnimation`, Enchanting Bench and Rune Altar use `Block`, and the throwable potion template explicitly uses `Item` for its throw animation.

### Rune icons and source art

All 46 current runes have custom vector icons in `icons/runes/*.svg` (organized 64×64 PNGs in `Common/Icons/Items/RuneCore/Runes/{Core,Support}/` and `Common/Icons/Items/RuneCore/Passives/`) and custom textures in `Common/Items/Runes/Rune_Textures/`. There are 27 core runes, 11 support runes and 8 passive runes; each gallery name links to its source SVG.

**Core runes (27):**
| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ember.png" height="48" alt="Ember (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Venom.png" height="48" alt="Venom (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vital.png" height="48" alt="Vital (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Frost.png" height="48" alt="Frost (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Storm.png" height="48" alt="Storm (Core)"> |
| [**Ember (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Ember.svg) | [**Venom (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Venom.svg) | [**Vital (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Vital.svg) | [**Frost (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Frost.svg) | [**Storm (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Storm.svg) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ward.png" height="48" alt="Ward (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Tempest.png" height="48" alt="Tempest (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Glacier.png" height="48" alt="Glacier (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Bramble.png" height="48" alt="Bramble (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vine.png" height="48" alt="Vine (Core)"> |
| [**Ward (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Ward.svg) | [**Tempest (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Tempest.svg) | [**Glacier (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Glacier.svg) | [**Bramble (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Bramble.svg) | [**Vine (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Vine.svg) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Cinder.png" height="48" alt="Cinder (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Inferno.png" height="48" alt="Inferno (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Beast.png" height="48" alt="Beast (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Rift.png" height="48" alt="Rift (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Roots.png" height="48" alt="Roots (Core)"> |
| [**Cinder (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Cinder.svg) | [**Inferno (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Inferno.svg) | [**Beast (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Beast.svg) | [**Rift (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Rift.svg) | [**Roots (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Roots.svg) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Spores.png" height="48" alt="Spores (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Shock.png" height="48" alt="Shock (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Lance.png" height="48" alt="Lance (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Zephyr.png" height="48" alt="Zephyr (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Corruption.png" height="48" alt="Corruption (Core)"> |
| [**Spores (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Spores.svg) | [**Shock (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Shock.svg) | [**Lance (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Lance.svg) | [**Zephyr (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Zephyr.svg) | [**Corruption (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Corruption.svg) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Aura.png" height="48" alt="Aura (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Hex.png" height="48" alt="Hex (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Sanctuary.png" height="48" alt="Sanctuary (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Mire.png" height="48" alt="Mire (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Arc.png" height="48" alt="Arc (Core)"> |
| [**Aura (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Aura.svg) | [**Hex (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Hex.svg) | [**Sanctuary (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Sanctuary.svg) | [**Mire (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Mire.svg) | [**Arc (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Arc.svg) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Nova.png" height="48" alt="Nova (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Cleanse.png" height="48" alt="Cleanse (Core)"> |  |  |  |
| [**Nova (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Nova.svg) | [**Cleanse (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Cleanse.svg) |  |  |  |

**Support runes (11):**
| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Empower.png" height="48" alt="Empower (Support)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Efficiency.png" height="48" alt="Efficiency (Support)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Kindling.png" height="48" alt="Kindling (Support)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Extended.png" height="48" alt="Extended (Support)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Frostbite.png" height="48" alt="Frostbite (Support)"> |
| [**Empower (Support)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Empower.svg) | [**Efficiency (Support)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Efficiency.svg) | [**Kindling (Support)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Kindling.svg) | [**Extended (Support)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Extended.svg) | [**Frostbite (Support)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Frostbite.svg) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Overload.png" height="48" alt="Overload (Support)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Accelerate.png" height="48" alt="Accelerate (Support)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Cascade.png" height="48" alt="Cascade (Support)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Venomous.png" height="48" alt="Venomous (Support)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Searing.png" height="48" alt="Searing (Support)"> |
| [**Overload (Support)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Overload.svg) | [**Accelerate (Support)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Accelerate.svg) | [**Cascade (Support)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Cascade.svg) | [**Venomous (Support)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Venomous.svg) | [**Searing (Support)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Searing.svg) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Channeling.png" height="48" alt="Channeling (Support)"> |  |  |  |  |
| [**Channeling (Support)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Channeling.svg) |  |  |  |  |

**Passive runes (8):**
| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Arcane.png" height="48" alt="Arcane (Passive)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Guardian.png" height="48" alt="Guardian (Passive)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Battle.png" height="48" alt="Battle (Passive)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Aegis.png" height="48" alt="Aegis (Passive)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Piercing.png" height="48" alt="Piercing (Passive)"> |
| [**Arcane (Passive)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Arcane.svg) | [**Guardian (Passive)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Guardian.svg) | [**Battle (Passive)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Battle.svg) | [**Aegis (Passive)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Aegis.svg) | [**Piercing (Passive)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Piercing.svg) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Bulwark.png" height="48" alt="Bulwark (Passive)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Sorcery.png" height="48" alt="Sorcery (Passive)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Executioner.png" height="48" alt="Executioner (Passive)"> |  |  |
| [**Bulwark (Passive)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Bulwark.svg) | [**Sorcery (Passive)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Sorcery.svg) | [**Executioner (Passive)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Executioner.svg) |  |  |

### Complete rune reference (46)

| Icon | Rune | Type | Effect | Recipe (`Workbench`) |
| :---: | :--- | :---: | :--- | :--- |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ember.png" height="32"> | **Ember** (`RuneCore_Rune_Ember`) | Core | 25 mana, 3s cooldown; fire damage + burn (6s) | 2 Fire + 1 Crystal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Venom.png" height="32"> | **Venom** (`RuneCore_Rune_Venom`) | Core | 25 mana, 4s cooldown; poison + decay (8s) | 2 Poison + 1 Crystal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vital.png" height="32"> | **Vital** (`RuneCore_Rune_Vital`) | Core | 30 mana, 8s cooldown; instant heal + regeneration on caster | 2 Life + 1 Crystal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Frost.png" height="32"> | **Frost** (`RuneCore_Rune_Frost`) | Core | 25 mana, 4s cooldown; ice damage + slow + brief freeze | 2 Water + 1 Ice |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Storm.png" height="32"> | **Storm** (`RuneCore_Rune_Storm`) | Core | 30 mana, 4.5s cooldown; damage + weakness + blinding flash | 2 Lightning + 1 Crystal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ward.png" height="32"> | **Ward** (`RuneCore_Rune_Ward`) | Core | 30 mana, 10s cooldown; resistance + fire resistance on caster | 2 Metal + 1 Aether |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Empower.png" height="32"> | **Empower** (`RuneCore_Rune_Empower`) | Support | +35% damage (requires `Damage` keyword) | 1 Mind + 1 Chaos |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Efficiency.png" height="32"> | **Efficiency** (`RuneCore_Rune_Efficiency`) | Support | -25% mana cost (requires `Damage`) | 1 Time + 1 Crystal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Kindling.png" height="32"> | **Kindling** (`RuneCore_Rune_Kindling`) | Support | Applies `Burn` to Fire abilities (requires `Fire`) | 1 Fire + 1 Mind |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Extended.png" height="32"> | **Extended** (`RuneCore_Rune_Extended`) | Support | +50% duration (requires `Duration`) | 1 Time + 1 Aether |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Frostbite.png" height="32"> | **Frostbite** (`RuneCore_Rune_Frostbite`) | Support | Water abilities also apply `Frozen` (requires `Water`) | 1 Water + 1 Ice + 1 Mind |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Overload.png" height="32"> | **Overload** (`RuneCore_Rune_Overload`) | Support | +50% damage and +35% cost (requires `Elemental`) | 2 Chaos + 1 Lightning |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Accelerate.png" height="32"> | **Accelerate** (`RuneCore_Rune_Accelerate`) | Support | -30% cooldown (requires `Elemental`) | 1 Time + 1 Wind |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Arcane.png" height="32"> | **Arcane** (`RuneCore_Passive_Arcane`) | Passive | +10 magic damage | 2 Mind + 1 Aether |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Guardian.png" height="32"> | **Guardian** (`RuneCore_Passive_Guardian`) | Passive | +8 armor and +4 magic resist | 2 Earth + 1 Metal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Battle.png" height="32"> | **Battle** (`RuneCore_Passive_Battle`) | Passive | +6 physical damage | 2 Blood + 1 Earth |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Aegis.png" height="32"> | **Aegis** (`RuneCore_Passive_Aegis`) | Passive | +5% damage reduction | 2 Metal + 1 Crystal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Piercing.png" height="32"> | **Piercing** (`RuneCore_Passive_Piercing`) | Passive | +8 armor penetration | 2 Crystal + 1 Blood |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Tempest.png" height="32"> | **Tempest** (`RuneCore_Rune_Tempest`) | Core | 35 mana, 5s cooldown; casts `rune_tornado` (tornado field) | 2 Wind + 1 Crystal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Glacier.png" height="32"> | **Glacier** (`RuneCore_Rune_Glacier`) | Core | 35 mana, 6s cooldown; casts `rune_blizzard` (blizzard field) | 2 Ice + 1 Water |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Bramble.png" height="32"> | **Bramble** (`RuneCore_Rune_Bramble`) | Core | 28 mana, 4.5s cooldown; casts `rune_thorns` (self thorn aura) | 2 Earth + 1 Life |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vine.png" height="32"> | **Vine** (`RuneCore_Rune_Vine`) | Core | 30 mana, 4.5s cooldown; casts `rune_vine_prison` (vine root field) | 2 Earth + 1 Poison |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Cinder.png" height="32"> | **Cinder** (`RuneCore_Rune_Cinder`) | Core | 28 mana, 4s cooldown; casts `rune_fire_trap` (armed trap) | 2 Fire + 1 Earth |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Inferno.png" height="32"> | **Inferno** (`RuneCore_Rune_Inferno`) | Core | 30 mana, 4.5s cooldown; casts `rune_flamethrower` (cone channel) | 2 Fire + 1 Chaos |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Beast.png" height="32"> | **Beast** (`RuneCore_Rune_Beast`) | Core | 35 mana, 10s cooldown; casts `rune_summon` (two owned familiars) | 2 Life + 1 Blood |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Rift.png" height="32"> | **Rift** (`RuneCore_Rune_Rift`) | Core | 32 mana, 6s cooldown; casts `rune_void_portal` (void blink + portal VFX) | 2 Void + 1 Aether |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Cascade.png" height="32"> | **Cascade** (`RuneCore_Rune_Cascade`) | Support | +25% `AoeScale` (requires `Aoe`) | 1 Wind + 1 Mind |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Venomous.png" height="32"> | **Venomous** (`RuneCore_Rune_Venomous`) | Support | Poison abilities also apply `Poison_T1` (requires `Poison`) | 1 Poison + 1 Mind |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Searing.png" height="32"> | **Searing** (`RuneCore_Rune_Searing`) | Support | Fire abilities also apply `Flame_Staff_Burn` (requires `Fire`) | 1 Fire + 1 Mind |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Channeling.png" height="32"> | **Channeling** (`RuneCore_Rune_Channeling`) | Support | -20% mana cost (requires `Duration`) | 1 Time + 1 Mind |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Bulwark.png" height="32"> | **Bulwark** (`RuneCore_Passive_Bulwark`) | Passive | +4 armor and +3% damage reduction | 2 Metal + 1 Earth |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Sorcery.png" height="32"> | **Sorcery** (`RuneCore_Passive_Sorcery`) | Passive | +8 magic penetration | 2 Mind + 1 Crystal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Executioner.png" height="32"> | **Executioner** (`RuneCore_Passive_Executioner`) | Passive | +5 true damage | 2 Blood + 1 Crystal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Roots.png" height="32"> | **Roots** (`RuneCore_Rune_Roots`) | Core | 24 mana, 4s cooldown; casts `rune_entangling_roots` (root 5s) | 2 Earth + 1 Poison |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Spores.png" height="32"> | **Spores** (`RuneCore_Rune_Spores`) | Core | 24 mana, 3s cooldown; casts `rune_toxic_spores` (blight 8s) | 2 Poison + 1 Mind |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Shock.png" height="32"> | **Shock** (`RuneCore_Rune_Shock`) | Core | 26 mana, 3.5s cooldown; casts `rune_lightning_shock` (stun 3s) | 2 Lightning + 1 Wind |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Lance.png" height="32"> | **Lance** (`RuneCore_Rune_Lance`) | Core | 24 mana, 3s cooldown; casts `rune_ice_lance` (projectile) | 2 Ice + 1 Metal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Zephyr.png" height="32"> | **Zephyr** (`RuneCore_Rune_Zephyr`) | Core | 20 mana, 2s cooldown; casts `rune_wind_blade` (projectile) | 2 Wind + 1 Crystal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Corruption.png" height="32"> | **Corruption** (`RuneCore_Rune_Corruption`) | Core | 28 mana, 3.5s cooldown; casts `rune_corruption_orb` (projectile) | 2 Void + 1 Shadow |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Aura.png" height="32"> | **Aura** (`RuneCore_Rune_Aura`) | Core | 30 mana, 4.5s cooldown; casts `rune_healing_aura` (heal + aura 10s) | 2 Life + 1 Crystal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Hex.png" height="32"> | **Hex** (`RuneCore_Rune_Hex`) | Core | 22 mana, 4s cooldown; casts `rune_vulnerable_mark` (mark 6s) | 2 Shadow + 1 Mind |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Sanctuary.png" height="32"> | **Sanctuary** (`RuneCore_Rune_Sanctuary`) | Core | 30 mana, 6s cooldown; casts `rune_healing_totem` (native totem) | 2 Life + 1 Earth |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Mire.png" height="32"> | **Mire** (`RuneCore_Rune_Mire`) | Core | 26 mana, 5.5s cooldown; casts `rune_slowness_totem` (native totem) | 2 Earth + 1 Water |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Arc.png" height="32"> | **Arc** (`RuneCore_Rune_Arc`) | Core | 32 mana, 5s cooldown; casts `rune_chain_lightning` (chain jump) | 2 Lightning + 1 Chaos |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Nova.png" height="32"> | **Nova** (`RuneCore_Rune_Nova`) | Core | 28 mana, 4.5s cooldown; casts `rune_frost_nova` (5m nova) | 2 Ice + 1 Water |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Cleanse.png" height="32"> | **Cleanse** (`RuneCore_Rune_Cleanse`) | Core | 24 mana, 5s cooldown; casts `rune_purify` (cleanse + regen 5s) | 2 Life + 1 Aether |

**Core-rune spell coverage:** the 6 original core runes cover the original element set, the 8 fantasy core runes (`Tempest`, `Glacier`, `Bramble`, `Vine`, `Cinder`, `Inferno`, `Beast`, `Rift`) cast the 8 fantasy spells, and the 13 earlier-expansion core runes (`Roots`, `Spores`, `Shock`, `Lance`, `Zephyr`, `Corruption`, `Aura`, `Hex`, `Sanctuary`, `Mire`, `Arc`, `Nova`, `Cleanse`) cast the 13 spells `rune_entangling_roots`, `rune_toxic_spores`, `rune_lightning_shock`, `rune_ice_lance`, `rune_wind_blade`, `rune_corruption_orb`, `rune_healing_aura`, `rune_vulnerable_mark`, `rune_healing_totem`, `rune_slowness_totem`, `rune_chain_lightning`, `rune_frost_nova` and `rune_purify` through their real payloads (including native projectiles and totems).

**How to use:** core runes are socketed at the ability bench (`Bench_Abilities`) and cast with `Ability2`/`Ability3` while holding a weapon; mana and cooldown are paid by the native ability system. Each line takes 1 core + up to 2 supports; duplicate supports stack. Passive runes apply while socketed in a support slot or carried in the `RuneBag`, up to `maxPassiveRunes` in `runecore-config.json` (default: 8 unique passives; `0` disables them); socketed passives take priority over bag passives.

For testing, the native `/abilities give` command grants the available ability runes. Contract tests (`RuneFunctionalityContractTest`, `PassiveRuneAssetsTest`) verify all 27 core casts (existing `Root_RuneCore_*` root, registered payload spell and `Damage`/`Duration`/`AoeScale` bindings), all 11 support requirements against core keywords plus their modifier/OnHit effects, and all 8 passive rune ids across `AbilitySlots`/`RuneBag`. Native `Bench_Abilities` provides the `Ability2`/`Ability3` socket lines; the Enchanting Bench is wired with `BenchBlock` + `OpenItemizationBench`, and new staff crafts are rolled by native `ItemRoller` through `RuneAlchemyCraftingListener`. The config file lives in the plugin data directory (`runecore-config.json`); restart the server after changing `maxPassiveRunes`.

---

## RuneAlchemy and Enchanting

Craft the standalone Arcane Staff, open the native Itemization UI at the Enchanting Bench and shape your build with affixes, augments and tiers. The full recipe, affix and value-range reference also lives in [docs/RUNEALCHEMY.md](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/RUNEALCHEMY.md).

Icons for the remaining enchantable equipment (Arcane Staff), 5 augments and the Enchanting Bench. Gallery files live in `icons/runealchemy/` (copies of the real PNGs in `Common/Icons/Items/RuneCore/RuneAlchemy/`).

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Weapon_Arcane_Staff.png" height="48" alt="Arcane Staff"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Augment_AddAffix.png" height="48" alt="Add Affix Augment"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Augment_RerollAffix.png" height="48" alt="Reroll Affix Augment"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Augment_RerollValues.png" height="48" alt="Reroll Affix Values Augment"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Augment_UpgradeRank.png" height="48" alt="Upgrade Affix Rank Augment"> |
| **Arcane Staff** | **Add Affix Augment** | **Reroll Affix Augment** | **Reroll Affix Values Augment** | **Upgrade Affix Rank Augment** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Augment_UpgradeTier.png" height="48" alt="Upgrade Item Tier Augment"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Enchanting_Bench.png" height="48" alt="Enchanting Bench"> |  |  |  |
| **Upgrade Item Tier Augment** | **Enchanting Bench** |  |  |  |

> **Requires Hytale 0.9.0 (pre-release; supported from 0.9.0-pre.2+) and Java 27.** Full recipe, affix and value-range tables in [docs/RUNEALCHEMY.md](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/RUNEALCHEMY.md).

RuneCore uses Hytale's native **Itemization** system (`Server/Itemization/` and `Server/Item/Items/Custom/Itemization/`).

### Enchantable equipment
| Item | Item ID | Recipe (`Workbench`, 3s) |
| :--- | :--- | :--- |
| **Arcane Staff** | `RuneCore_Weapon_Arcane_Staff` | 3 Mind + 2 Crystal + 2 Cobalt Bar |

The Arcane Staff is the remaining enchantable RuneCore equipment item and uses its custom model/texture under `Common/Items/Itemization/` and editable icon under `Common/Icons/Items/RuneCore/RuneAlchemy/` (gallery in `icons/runealchemy/`). Its model is generated at native staff proportions (~139 units, `R-Attachment` with origin sockets) with a packed 256×256 per-face procedural atlas with unmirrored top-left UV rectangles by `scripts/generate_arcane_staff_assets.py` (`--check`). The eight Arcane/Ember armor pieces and both gear sets were removed; the staff is standalone and receives no gear-set bonus. It starts at **RuneCore Tier I** and upgrades up to **Tier III**. Crafting a new Arcane Staff snapshots slots on `CraftRecipeEvent.Post`, diffs the newly appeared output slot after `giveOutput` and runs it through the native `ItemRoller` with the matching `RuneCore_Roll_Arcane_T1/T2/T3` profile (1 rolled affix at T1; T2/T3 profiles roll 2–5 affixes), announced with localized feedback (`RuneAlchemyRolls` + `RuneAlchemyCraftingListener`). Pre-existing un-itemized gear is never selected. The `RuneCore_Roll_Ember_T1/T2/T3` profiles remain defined for compatibility but no current item uses them.

### Tiers and slots
| Tier | Offense | Defense | Utility | Upgrade cost | Extra durability |
| :--- | :---: | :---: | :---: | :--- | :---: |
| `RuneCore_Tier_I` | 1 | 1 | 1 | — | — |
| `RuneCore_Tier_II` | 2 | 2 | 1 | Arcane Staff: 4 Mind + `UpgradeItemTier` augment | +50 |
| `RuneCore_Tier_III` | 2 | 2 | 2 | Arcane Staff: 6 Mind + 3 Crystal + `UpgradeItemTier` augment | +100 |

### Affixes and pools
| Affix | Category | Effect | Rank 1 | Rank 2 | Rank 3 |
| :--- | :--- | :--- | :---: | :---: | :---: |
| `RuneCore_Affix_Arcane` | Offense | Elemental damage (multiplicative) | +4–8% | +7–12% | +10–16% |
| `RuneCore_Affix_Ember` | Offense | Fire damage (multiplicative) | +5–10% | +8–14% | +12–18% |
| `RuneCore_Affix_Elemental` | Offense | Elemental damage (multiplicative) | +3–6% | +5–9% | +8–12% |
| `RuneCore_Affix_Focus` | Utility | Max Mana | +5–10 | +8–15 | +12–20 |
| `RuneCore_Affix_Vitality` | Utility | Max Health | +5–10 | +8–15 | +12–20 |
| `RuneCore_Affix_Warding` | Defense | Physical damage resistance (%) | 3–6% | 5–9% | 8–12% |
| `RuneCore_Affix_Flameward` | Defense | Fire damage resistance (%) | 3–6% | 5–9% | 8–12% |
| `RuneCore_Affix_Spellward` | Defense | Elemental damage resistance (%) | 3–6% | 5–9% | 8–12% |

- `RuneCore_Pool_Arcane`: Arcane, Elemental, Warding, Spellward, Focus, Vitality (used by the Arcane Staff).
- `RuneCore_Pool_Ember`: Ember, Elemental, Flameward, Warding, Spellward, Vitality, Focus (compatibility pool; no current item uses it).

### Gear sets
Both gear sets (`RuneCore_Set_Arcane` and `RuneCore_Set_Ember`) were removed together with the armor pieces. The Arcane Staff is standalone and has no set bonus.

### Augments
| Item | Native action | Recipe (`Workbench`) |
| :--- | :--- | :--- |
| `RuneCore_Augment_AddAffix` | `AddAffix` — adds a random affix from the pool | 2 Mind + 1 Crystal + 1 Chaos |
| `RuneCore_Augment_RerollAffix` | `RerollAffix` — replaces an affix with another of the same category | 2 Chaos + 1 Time + 1 Crystal |
| `RuneCore_Augment_RerollValues` | `RerollAffixValues` — rerolls all affix values | 2 Time + 1 Crystal + 1 Aether |
| `RuneCore_Augment_UpgradeRank` | `UpgradeAffixRank` — upgrades an affix to the next rank | 2 Aether + 1 Mind + 1 Crystal |
| `RuneCore_Augment_UpgradeTier` | `UpgradeItemTier` — moves the item to the next tier | 2 Metal + 1 Aether + 1 Crystal |

Each augment is crafted at the `Workbench` in 2s with no knowledge required. All five use the shared custom faceted-crystal relic model `Common/Items/Itemization/RuneCore_Augment.blockymodel` (gold collar/base, authored in native held-item units with an `R-Attachment` root, bottom grounded at the hand pivot, `Scale` 1.0 and unmirrored top-left UV rectangles; the atlas keeps 4× pixel density) with five distinct 256×256 per-face UV procedural textures and matching icons (gallery in `icons/runealchemy/`): Add Affix (azure/plus), Reroll Affix (amethyst/swap arrows), Reroll Values (emerald/percent), Upgrade Rank (ember/rank chevrons) and Upgrade Item Tier (violet/star). They are generated deterministically by `scripts/generate_itemization_assets.py`; `--check` verifies drift.

### Enchanting Bench
`RuneCore_Enchanting_Bench` is crafted at the `Workbench` in 4s (2 Metal + 2 Crystal + 2 Mind), uses its custom arcane workbench blockymodel, 512×512 per-face UV procedural texture and matching icon (`Common/Blocks/Itemization/RuneCore_Enchanting_Bench*`, gallery in `icons/runealchemy/`; dark wood/iron base, rune-embroidered purple cloth, glowing crystal orb, candles, tomes and backboard sigil, with `CustomModelScale` 0.5) and explicitly declares `Bench` + `BlockEntity.Components.BenchBlock` + `Interactions.Use` with `OpenItemizationBench`. The visual assets are generated by `scripts/generate_itemization_assets.py` (`--check` validates drift). Using the bench opens Hytale's native Itemization UI; Hytale validates slots, tier-compatible ranks, costs and materials.

---

## World magic: artifacts, world runes and the Rune Altar

Four portable artifacts, four altar offerings and one placeable Rune Altar turn gathered essences into world-scale rituals.

Icons for the 4 artifacts, 4 world runes and the Rune Altar. Gallery files live in `icons/worldmagic/` (copies of the real PNGs in `Common/Icons/Items/RuneCore/WorldMagic/`).

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_Artifact_EmberHeart.png" height="48" alt="Ember Heart"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_Artifact_FrostSigil.png" height="48" alt="Frost Sigil"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_Artifact_GaleFeather.png" height="48" alt="Gale Feather"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_Artifact_VoidEye.png" height="48" alt="Void Eye"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_WorldRune_Ember.png" height="48" alt="Ember World Rune"> |
| **Ember Heart** | **Frost Sigil** | **Gale Feather** | **Void Eye** | **Ember World Rune** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_WorldRune_Frost.png" height="48" alt="Frost World Rune"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_WorldRune_Storm.png" height="48" alt="Storm World Rune"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_WorldRune_Void.png" height="48" alt="Void World Rune"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_RuneAltar.png" height="48" alt="Rune Altar"> |  |
| **Frost World Rune** | **Storm World Rune** | **Void World Rune** | **Rune Altar** |  |

World magic adds four right-click **Artifacts**, four **World Runes** and the placeable **Rune Altar (`RuneCore_RuneAltar`)**. Artifacts are portable active items with per-player cooldowns; world runes are offerings consumed at an altar for large elemental rituals; altars also refresh an artifact's cooldown when offered that artifact.

### Artifacts (right-click, generic item use)
| Artifact | Item id | Cooldown | Effect | Recipe (`Workbench`) |
| :--- | :--- | :---: | :--- | :--- |
| Ember Heart | `RuneCore_Artifact_EmberHeart` | 8s | 6m ember nova: 10 fire damage + burn (5s) to enemies, +2 health to nearby allies | 2 Fire + 1 Blood + 1 Crystal |
| Frost Sigil | `RuneCore_Artifact_FrostSigil` | 10s | 5.5m frost ward: +5 health and resistance (6s) to allies; 4 damage + slow (4s) to enemies | 2 Ice + 1 Mind + 1 Crystal |
| Gale Feather | `RuneCore_Artifact_GaleFeather` | 7s | 10m wind-step blink along look direction with slow falling (3s) and wind VFX | 2 Wind + 1 Aether + 1 Crystal |
| Void Eye | `RuneCore_Artifact_VoidEye` | 11s | 7m void pulse: 6 damage + `RuneCore_Corruption` (6s) + `RuneCore_Mark` (6s) to enemies | 2 Void + 1 Shadow + 1 Crystal |

### World Runes and Altar rituals
| World Rune | Item id | Altar ritual (8m / 10m storm chain) | Recipe (`Workbench`) |
| :--- | :--- | :--- | :--- |
| Ember World Rune | `RuneCore_WorldRune_Ember` | 14 damage + burn (6s) to enemies; allies heal 4 + regeneration (5s) | 2 Fire + 1 Chaos + 1 Crystal |
| Frost World Rune | `RuneCore_WorldRune_Frost` | 8 damage + freeze (2.5s) + slow (6s) to enemies; allies heal 4 + resistance (6s) | 2 Ice + 1 Aether + 1 Crystal |
| Storm World Rune | `RuneCore_WorldRune_Storm` | Arcs to up to 4 enemies within 10m: 8 damage + electric stun (2.5s); allies gain strength (5s) | 2 Lightning + 1 Wind + 1 Crystal |
| Void World Rune | `RuneCore_WorldRune_Void` | Pulls and hits up to 14 enemies: 8 damage + corruption (6s); allies gain slow falling (4s) | 2 Void + 1 Shadow + 1 Crystal |

**How to use:** craft and place `RuneCore_RuneAltar` (2 Metal + 2 Crystal + 2 Earth, `Workbench`, 4s), then use the block while holding a World Rune to consume one rune and trigger its ritual (4s per-altar cooldown, localized feedback). Right-clicking a World Rune away from an altar only reminds the player to bring it to a Rune Altar. Holding an Artifact and using the altar refreshes that artifact's cooldown (`RuneCoreAltarInteraction` → `WorldMagicService.useAltar`); all hostile ritual hits use `SpellArea` ally filtering. The altar uses the custom model/texture `Common/Blocks/RuneAltar.blockymodel`/`RuneAltar_texture.png` plus a generated icon. Artifacts and world runes use dedicated procedural models and per-item textures in `Common/Items/World/`, baked in native held-item units (`R-Attachment` root, grounded pivot, `Scale` 1.0) with unmirrored top-left UV rectangles; the Rune Altar model uses solid non-coplanar embedded boxes (70×67×41.25 effective units, `CustomModelScale: 0.5`, preserving the `Bench_Alchemy` hitbox and interactions). The altar model, texture and all nine icons are generated by `scripts/generate_artifact_assets.py`. All nine icons live in `Common/Icons/Items/RuneCore/WorldMagic/` and in the `icons/worldmagic/` gallery.

---

## Essences, loot and potion recipes

Essences are the common thread of the whole mod: creatures drop them, the Workbench turns them into themed grimoires, runes, augments and world magic, and the Alchemy Bench brews them into 25 potions.

### Elemental essences

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Fire_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Water_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Earth_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Wind_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Ice_Essence.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Lightning_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Life_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Death_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Light_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Shadow_Essence.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Mind_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Blood_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Chaos_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Aether_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Void_Essence.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Time_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Metal_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Crystal_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Poison_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Acid_Essence.png" height="48"> |

Creatures drop elemental essences when defeated by a player (default base drop rate: **25%**).

| Icon | Essence | Source Mobs |
| :---: | :--- | :--- |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Fire_Essence.png" height="32"> | **Fire** | Emberwulf, Fire Dragon, Magma/Flame creatures |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Earth_Essence.png" height="32"> | **Earth** | Trork, Earth Golem, Bison, Tortoise, Molerat |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Wind_Essence.png" height="32"> | **Wind** | Birds (Hawk, Owl, Crow, etc.), Feran Windwalker |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Water_Essence.png" height="32"> | **Water** | Fish (Shark, Piranha, etc.), Crab, Frog, Whale |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Ice_Essence.png" height="32"> | **Ice** | Polar Bear, Frost Dragon, Yeti, Frost Skeleton |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Lightning_Essence.png" height="32"> | **Lightning** | Thunder Golem, Thunder Spirit, Living Spark |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Light_Essence.png" height="32"> | **Light** | Spirit Root, Christmas Kweebec |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Shadow_Essence.png" height="32"> | **Shadow** | Shadow Knight, Wraith, Skrill |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Life_Essence.png" height="32"> | **Life** | Animals (Cow, Pig, Sheep, Deer), Kweebec |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Death_Essence.png" height="32"> | **Death** | Skeleton, Zombie, Ghoul |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Mind_Essence.png" height="32"> | **Mind** | Slothian, Outlander Sorcerer |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Blood_Essence.png" height="32"> | **Blood** | Bat, Mosquito |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Chaos_Essence.png" height="32"> | **Chaos** | Outlander Berserker, Trork Chieftain |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Aether_Essence.png" height="32"> | **Aether** | Ember Spirit |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Void_Essence.png" height="32"> | **Void** | Void-corrupted creatures |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Metal_Essence.png" height="32"> | **Metal** | Firesteel Golem, Tank, Turret |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Crystal_Essence.png" height="32"> | **Crystal** | Crystal Golem, Scarak |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Poison_Essence.png" height="32"> | **Poison** | Snake, Spider, Scorpion |

**Craft-only essences:** **Time Essence** (`Ingredient_Time_Essence`) is crafted at the `Workbench` (`Workbench_Crafting`) from 1 Aether Essence + 1 Mind Essence + 1 Crystal Essence; **Acid Essence** (`Ingredient_Acid_Essence`) is crafted there from 1 Poison Essence + 1 Water Essence. Both recipes use only dropped essences and are required to keep Time-based runes and augments accessible.

### Potions at the Alchemy Bench

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Speed.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Slowness.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Haste.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Mining_Fatigue.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Jump_Boost.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_High_Jump.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Slow_Falling.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Levitation.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Regeneration.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Poison.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Decay.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Burn.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Nausea.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Bleeding.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Frozen.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Instant_Health.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Instant_Damage.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Invisibility.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Glowing.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Blindness.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Night_Vision.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Water_Breathing.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Fire_Resistance.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Resistance.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Strength.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Weakness.png" height="48"> | | | | |

Potions are crafted at the **Alchemy Bench** using **Glass Bottle** (`Potion_Empty`) + **Elemental Essence** + **Secondary Material** (base craft time: 4 seconds).

| Potion | Essence | Qty | Secondary Material | Qty |
| :--- | :--- | :---: | :--- | :---: |
| **Speed** | Wind Essence | 1 | Feathers (Light) | 2 |
| **Slowness** | Earth Essence | 1 | Bramble Moss | 2 |
| **Haste** | Lightning Essence | 1 | Crystal (Yellow) | 1 |
| **Mining Fatigue** | Earth Essence | 1 | Bone Fragment | 2 |
| **Jump Boost** | Wind Essence | 1 | Feathers (Blue) | 2 |
| **High Jump** | Aether Essence | 1 | Feathers (Red) | 2 |
| **Slow Falling** | Wind Essence | 1 | Feathers (Dark) | 3 |
| **Levitation** | Aether Essence | 2 | Crystal (White) | 2 |
| **Regeneration** | Life Essence | 2 | Pink Flower | 3 |
| **Poison** | Poison Essence | 1 | Poison Mushroom | 2 |
| **Decay** | Death Essence | 1 | Bone Fragment | 3 |
| **Burn** | Fire Essence | 1 | Charcoal | 2 |
| **Nausea** | Chaos Essence | 1 | Green Mushroom | 2 |
| **Bleeding** | Blood Essence | 1 | Crystal (Red) | 1 |
| **Frozen** | Ice Essence | 1 | Crystal (Cyan) | 2 |
| **Instant Health** | Life Essence (Concentrated) | 1 | Red Flower | 3 |
| **Instant Damage** | Void Essence | 1 | Boom Powder | 2 |
| **Invisibility** | Shadow Essence | 2 | Crystal (White) | 2 |
| **Glowing** | Light Essence | 1 | Glowing Mushroom (Orange) | 2 |
| **Blindness** | Shadow Essence | 1 | Crystal (Purple) | 2 |
| **Night Vision** | Light Essence | 1 | Glowing Mushroom (Blue) | 2 |
| **Water Breathing** | Water Essence | 1 | Blue Coral | 3 |
| **Fire Resistance** | Fire Essence | 2 | Crystal (Red) | 2 |
| **Resistance** | Metal Essence | 2 | Crystal (Blue) | 2 |
| **Strength** | Blood Essence | 2 | Crystal (Red) | 2 |
| **Weakness** | Death Essence | 1 | Grey Flower | 2 |

*Note: Advanced effects require 2 essences.*

---

## Combat, attributes and status effects

RuneCore layers an RPG damage pipeline and persistent status effects on top of Hytale's native combat. Use these references when building a character or testing interactions with `/rune effect`.

### Combat stats system

RuneCore implements an RPG damage pipeline on top of native combat calculations.

Custom attributes are registrable. Players carry persistent stat blocks, while creatures pull stats from static registry lookups.

### Stat Types

| Category | Stat | Description |
|----------|------|-------------|
| **Offensive** | Physical Damage | Reduced by target Armor |
| **Offensive** | Magic Damage | Reduced by target Magic Resist |
| **Offensive** | True Damage | Ignores reductions (blocked by shields) |
| **Offensive** | Armor Penetration | Ignores a portion of target Armor |
| **Offensive** | Magic Penetration | Ignores a portion of target Magic Resist |
| **Defensive** | Armor | Reduces incoming Physical Damage |
| **Defensive** | Magic Resist | Reduces incoming Magic Damage |
| **Defensive** | Damage Reduction | Flat % reduction on incoming damage (capped at 90%) |
| **Defensive** | Shield HP | Temporary hit points consumed before base health |

### Damage Formula

```text
effectiveDefense = max(0, defense - penetration)
reducedDamage = rawDamage × 100 / (100 + effectiveDefense)
finalDamage = (physReduced + magReduced) × (1 - damageReduction%) + trueDamage
```

Hits run through the `DamagePipeline`, allowing external mods to insert custom modifiers (e.g. crit, lifesteal).

### Creature Damage (PvE)

Creatures pull profiles from `CreatureCombatRegistry` when attacking or taking damage. Unregistered creatures fall back to standard `DamageCause` checks.

| Damage Profile | Formula | Examples |
|---------------|---------|----------|
| **Physical** | Reduced by Armor; may use Armor Pen | Trork, Skeleton Fighter, Wolf, Bear |
| **Magic** | Reduced by Magic Resist; may use Magic Pen | Skeleton Mage, Wraith, Necromancer |
| **Hybrid** | Split physical/magic ratio, calculated separately | Fire Dragon, Golem Crystal Flame |
| **True** | Bypasses armor/resistances (absorbed by shields) | — |

#### Creature Defenses by Family

| Family | Armor | Magic Resist | DR | Notes |
| :--- | ---: | ---: | ---: | :--- |
| Wildlife | 2 | 0 | — | Unarmored base creatures |
| Zombies | 4 | 2 | — | Low physical/magic resistance |
| Spirits | 4 | 32 | — | Incorporeal (high magic resist) |
| Goblins | 5 | 3 | — | Light leather armor |
| Trorks | 6 | 0 | — | Physical melee focus |
| Ferans | 8 | 8 | — | Balanced stats |
| Skeletons | 10 | 4 | — | Moderate armor |
| Outlanders | 12 | 6 | — | Geared raiders |
| Void | 12 | 28 | — | High magic resistance |
| Scaraks | 18 | 4 | — | Chitin plating (high armor, low magic resist) |
| Dragons | 32 | 28 | — | High resistance base |
| Golems | 34 | 12 | — | High armor base |
| Bosses | 40 | 34 | 15% | High defenses + flat % reduction |

### Equipment Integration

Armors apply stats while equipped (scaled by slot: Chest 100%, Legs 85%, Head 70%, Hands 50%). Weapons apply offensive stats on hit.

#### Armor Scaling by Tier

| Tier | Materials | Armor (Chest) | Magic Resist (Chest) |
|------|-----------|:-------------:|:--------------------:|
| 1 | Cloth, Wood | 4–8 | 10–20 |
| 2 | Light Leather, Copper | 10–14 | 8–10 |
| 3 | Heavy Leather, Bronze, Iron | 18–25 | 5–8 |
| 4 | Steel, Cobalt | 30–35 | 5–7 |
| 5 | Mithril, Thorium | 42–45 | 12–14 |
| 6 | Adamantite, Onyxium, Prisma | 50–58 | 18–22 |

#### Weapon Damage by Tier (Physical Sample)

| Material | Sword | Longsword | Axe | Battleaxe | Dagger |
|----------|:-----:|:---------:|:---:|:---------:|:------:|
| Wood | 6–8 | 12 | 10 | 14 | 6 |
| Copper | 14 | 20 | 16 | 22 | 10 |
| Iron | 22 | 30 | 24 | 32 | 18 |
| Steel | 28 | — | — | 34 | — |
| Mithril | 38 | 50 | 40 | 52 | 30 |
| Adamantite | 50 | 65 | 52 | 68 | 40 |

### Admin Commands

```text
/combatstats view
/combatstats set <stat> <value>
/combatstats add <stat> <value>
/combatstats reset [all|modifiers|<stat>]
```

Supported identifiers: `armor`, `magicresist` (`mr`), `reduction` (`dr`), `physdmg` (`phys`), `magdmg` (`mag`), `truedmg` (`true`), `armorpen` (`apen`), `magicpen` (`mpen`), `shield`.

### Status effects and testing

> **Native status mechanics:** Haste and Mining Fatigue scale real block damage per hit (`×1.5` / `×0.3`); Strength and Weakness change outgoing Physical/Projectile damage (`+20%` / `-20%`); Resistance grants native `20%` resistance to Physical, Projectile, Elemental and Environmental damage. These effects no longer alter maximum Health/Stamina, walking speed or attack animation speed. Reapplication refreshes the effect (`Overwrite`), and `cancelBuff` now runs its cleanup callback. See [status-effect behavior and test checklist](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/STATUS_EFFECTS.md).

In-game testing command:

```text
/rune effect <id>
```

| Icon | Status | Effect ID | Native Visual | Description |
| :---: | :---: | :--- | :--- | :--- |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/speed.png" height="32"> | [x] | `speed` | Speed | Movement speed boost. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/slowness.png" height="32"> | [x] | `slowness` | Slowness | Reduces movement speed. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/haste.png" height="32"> | [ ] | `haste` | Haste | Mining damage per hit +50%; attack speed unchanged. In-game check pending. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/mining_fatigue.png" height="32"> | [ ] | `mining_fatigue`| Mining_Fatigue | Mining damage per hit -70%; attack speed unchanged. In-game check pending. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/jump_boost.png" height="32"> | [x] | `jump_boost` | Jump_Boost | Increases jump height. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/high_jump.png" height="32"> | [x] | `high_jump` | High_Jump | Significantly increases jump height. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/slow_falling.png" height="32"> | [x] | `slow_falling` | Slow_Falling | Decreases fall velocity. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/levitation.png" height="32"> | [x] | `levitation` | Levitation | Causes upward float. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/regeneration.png" height="32"> | [x] | `regeneration` | Regeneration | Heals 1 HP every 50 ticks. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/poison.png" height="32"> | [x] | `poison` | Poison | Deals 1 HP damage every 25 ticks. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/decay.png" height="32"> | [x] | `decay` | Decay | Deals 1 HP damage every 40 ticks. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/darkness.png" height="32"> | [x] | `darkness` | Darkness | Reduces vision range/brightness. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/electrified.png" height="32"> | [x] | `electrified` | Electrified | Periodic electric damage and visual particles. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/burn.png" height="32"> | [x] | `burn` | Burn | Deals 1 HP damage every 20 ticks. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/nausea.png" height="32"> | [x] | `nausea` | Nausea | Applies screen rotation effect. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/bleeding.png" height="32"> | [x] | `bleeding` | Bleeding | Deals 1 HP damage every 20 ticks + blood particles. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/frozen.png" height="32"> | [x] | `frozen` | Frozen | Prevents movement for duration. |
| | [x] | `instant_health`| (none) | Instant heal (`4.0 * power`). |
| | [x] | `instant_damage`| InstantDamage | Instant damage (`6.0 * power`). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/invisibility.png" height="32"> | [x] | `invisibility` | Invisibility | Conceals entity visual model. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/blindness.png" height="32"> | [x] | `blindness` | Blindness | Restricts camera vision overlay. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/night_vision.png" height="32"> | [x] | `night_vision` | NightVision | Applies night vision visual light. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/fire_resistance.png" height="32"> | [x] | `fire_resistance`| FireResistance | Prevents fire damage. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/strength.png" height="32"> | [ ] | `strength` | Strength | Outgoing Physical/Projectile damage +20%; does not change max health. In-game check pending. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/weakness.png" height="32"> | [ ] | `weakness` | Weakness | Outgoing Physical/Projectile damage -20%; does not change max health. In-game check pending. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/resistance.png" height="32"> | [ ] | `resistance` | Resistance | Native 20% resistance to Physical/Projectile/Elemental/Environmental damage; does not change max health. In-game check pending. |

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/speed.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/slowness.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/haste.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/mining_fatigue.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/jump_boost.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/high_jump.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/slow_falling.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/levitation.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/regeneration.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/poison.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/decay.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/burn.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/nausea.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/bleeding.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/frozen.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/invisibility.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/glowing.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/blindness.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/night_vision.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/water_breathing.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/fire_resistance.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/resistance.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/strength.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/weakness.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/darkness.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/electrified.png" height="48"> | | | | |

Status effect icons ship at 128×128 (shown below) and 32×32 in `icons/128x/` and `icons/32x/`.

<p align="center">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/gallery/gallery_effects.png" width="408" alt="Status effect icon gallery">
</p>

### In-game effect showcase

<details>
<summary><strong>Open the compact in-game screenshot gallery (30 screenshots, 19 effects)</strong></summary>

<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/bleeding.png" height="24" alt=""> Bleeding</h4>
<p>Deals damage over time and applies a bloody visual filter to the player.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/bleeding.png" alt="Bleeding" width="100%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/burn.png" height="24" alt=""> Burn</h4>
<p>Ignites the target, causing fire damage and burning screen overlays.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/burn.png" alt="Burn" width="100%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/decay.png" height="24" alt=""> Decay</h4>
<p>Corrodes the entity's health over time with necrotic visual effects.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/decay.png" alt="Decay" width="100%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/fire_resistance.png" height="24" alt=""> Fire Resistance</h4>
<p>Grants immunity to fire damage and protects the entity in lava environments.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/fire_resistance.png" alt="Fire Resistance" width="100%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/frozen.png" height="24" alt=""> Frozen</h4>
<p>Encases the target in ice, locking physical movement and rotation.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/frozen.png" alt="Frozen" width="100%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/glowing.png" height="24" alt=""> Glowing</h4>
<p>Emits dynamic light around entities and players in low-light environments.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/glowing_entity.png" alt="Glowing" width="49%"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/glowing_player.png" alt="Glowing" width="49%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/mining_fatigue.png" height="24" alt=""> Mining Fatigue</h4>
<p>Slows mining and block-breaking speed while active.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/mining_fatigue_1.png" alt="Mining Fatigue" width="32%"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/mining_fatigue_2.png" alt="Mining Fatigue" width="32%"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/mining_fatigue_3.png" alt="Mining Fatigue" width="32%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/high_jump.png" height="24" alt=""> High Jump</h4>
<p>Boosts vertical velocity, launching players and entities into high jumps.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/high_jump.png" alt="High Jump" width="100%"></p>
<h4>Normal Health</h4>
<p>Default player health status on the HUD.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/full_health.png" alt="Normal Health" width="100%"></p>
<h4>Instant Damage</h4>
<p>Instantly subtracts health points upon hit or potion splash.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/instant_damage.png" alt="Instant Damage" width="100%"></p>
<h4>Instant Health</h4>
<p>Instantly restores health points and updates the player HUD.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/instant_health.png" alt="Instant Health" width="100%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/blindness.png" height="24" alt=""> Blindness</h4>
<p>Darkens the player's view and HUD, simulating complete loss of vision.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/normal_vision.png" alt="Blindness" width="49%"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/blindness.png" alt="Blindness" width="49%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/levitation.png" height="24" alt=""> Levitation</h4>
<p>Lifts entities into the air with anti-gravity physics, followed by a fall when it expires.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/levitation_rising.png" alt="Levitation" width="49%"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/levitation_falling.png" alt="Levitation" width="49%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/nausea.png" height="24" alt=""> Nausea</h4>
<p>Causes severe camera sway and disorientation, cycling the view angles.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/nausea_1.png" alt="Nausea" width="32%"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/nausea_2.png" alt="Nausea" width="32%"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/nausea_3.png" alt="Nausea" width="32%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/night_vision.png" height="24" alt=""> Night Vision</h4>
<p>Illuminates dark environments by dynamically adjusting ambient light levels; due to current Hytale Server API limitations, dynamic light components affect global scene lighting around the target entity rather than applying a per-client post-processing shader.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/night_darkness.png" alt="Night Vision" width="49%"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/night_vision.png" alt="Night Vision" width="49%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/poison.png" height="24" alt=""> Poison</h4>
<p>Deals continuous poison damage over time, turning health indicators green until it expires.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/poison_active.png" alt="Poison" width="49%"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/poison_ended.png" alt="Poison" width="49%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/regeneration.png" height="24" alt=""> Regeneration</h4>
<p>Heals health points over time, restoring player health periodically.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/regeneration.png" alt="Regeneration" width="49%"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/regeneration_ended.png" alt="Regeneration" width="49%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/resistance.png" height="24" alt=""> Resistance</h4>
<p>Reduces incoming damage from physical and magical attacks.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/resistance.png" alt="Resistance" width="100%"></p>
<h4><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/speed.png" height="24" alt=""> Speed</h4>
<p>Increases horizontal movement speed, enabling faster sprinting and movement.</p>
<p><img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/speed_1.png" alt="Speed" width="49%"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/speed_2.png" alt="Speed" width="49%"></p>

</details>

### API usage example

```java
RuneCore core = RuneCore.get();
RuneEffect poison = core.getEffect("poison");

if (poison != null) {
    CastContext ctx = new CastContext(playerRef, targetEntityRef, world, 1.0);
    poison.execute(ctx);
}
```

---

## Under the hood: API, tools and build

### Architecture

RuneCore is split into three main modules:

* **RuneCore (Core):** Manages essences, mana, combat attributes, and player progression. Exposes the core API.
* **RuneMagic:** Spells, runes (passive effects), artifacts, and grimoires.
* **RuneAlchemy:** Brewing system for potions, reagents, and item enchantments using essences.

### Developer guide and entry points

Main classes for API integration:

| Entry Point | Usage |
| :--- | :--- |
| `RuneAttributes` | Read/write attributes, register items and creatures |
| `AttributeRegistry` + `RuneAttribute` | Declare custom stats |
| `DamagePipeline` + `DamageStage` | Custom damage calculation steps |
| `RuneCore` | Access core elements, spells, and status effects |
| `RuneCoreItemManager` | Clickable/interactive item registration |
| `Spell` (`projectile(...)`) | Spell definitions, costs and projectile spells |
| `CoreSpells` / `CoreEffects` | Default content: 25 spells, native/custom effects, fantasy field/cones/summons and projectile launchers |
| `RuneCoreCastSpellInteraction` | `RuneCore_CastSpell` interaction for Ability runes |
| `RuneCoreGrimoireCastInteraction` | `RuneCore_CastGrimoire` interaction for the grimoire (projectiles + fallback) |

Refer to [**API_USAGE.md**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/API_USAGE.md) for step-by-step examples and [**docs/API_REFERENCE.md**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/API_REFERENCE.md) for the full reference.

---

## Visual identity and gallery

<p align="center">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/banner.png" alt="RuneCore Banner" width="100%">
</p>

<p align="center">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/logo/runecore-logo.png" alt="RuneCore Logo" height="150">
  &nbsp;&nbsp;
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/logo/runecore-logo-construction.png" alt="RuneCore Layered Logo" height="150">
  &nbsp;&nbsp;
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/logo/runecore-logo-comparison.png" alt="RuneCore Logo Comparison" height="150">
</p>

**Item icon tree:** all 145 local RuneCore item icons live under `Common/Icons/Items/RuneCore/`: `Essences/` (20), `Potions/Drinkable/` (26), `Potions/Throwable/` (26), `Potions/Base/` (2 base templates), `Runes/Core/` (27), `Runes/Support/` (11), `Passives/` (8), `Grimoires/` (9), `RuneAlchemy/` (7) and `WorldMagic/` (9). Item JSONs reference `Icons/Items/RuneCore/<Category>/<file>.png`; RuneCore no longer ships icons from `Common/Icons/ItemsGenerated/`. Native/override refs without a local file stay on valid native `Icons/ItemsGenerated/...` paths: `Food_Egg_DarkGreen/LightBlue/White`, `Ingredient_Life_Essence_Concentrated`, `Ingredient_Voidheart`, `Weapon_Spellbook_Grimoire_Purple` and `Weapon_Staff_Thorium` (8 item refs). Generators read/write the organized paths, preserve existing editable icon PNGs and keep external `icons/` gallery copies in sync; themed grimoire icons are still generated under `Grimoires/`. Hytale's native `Item.Icon` validator only permits the roots `Icons/ItemsGenerated/` and `Icons/Items/`, so the organized tree is nested under the valid `Icons/Items/` root as `Common/Icons/Items/RuneCore/` (and never under `Icons/ItemsGenerated/`). `ItemIconMigrationContractTest` guards the category counts, absence of the legacy local folder and every item icon reference.

### Gallery contact sheets

| Essences (20) | Potions (26) | Grimoires (9) |
| :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/gallery/gallery_essences.png" height="120" alt="Essence gallery"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/gallery/gallery_potions.png" height="120" alt="Potion gallery"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/gallery/gallery_grimoires.png" height="120" alt="Grimoire gallery"> |
| **3D projectiles (6)** | **RuneAlchemy (7)** | **World magic (9)** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/gallery/gallery_projectiles.png" height="120" alt="Projectile gallery"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Enchanting_Bench.png" height="64" alt="RuneAlchemy icon"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_RuneAltar.png" height="64" alt="World magic icon"> |

*Every icon and preview above lives under `icons/`; item icons are preserved as editable PNGs under `Common/Icons/Items/RuneCore/` and gallery copies stay byte-identical.*

---

## License

Licensed under [Creative Commons Attribution-NonCommercial 4.0 International (CC BY-NC 4.0)](https://creativecommons.org/licenses/by-nc/4.0/).
Icons located under `/icons` follow the same license terms.
