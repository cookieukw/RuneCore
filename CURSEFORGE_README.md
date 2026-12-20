# RuneCore

Extensible magic system engine and framework for Hytale mods.

<p align="center">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/banner.png" alt="RuneCore Banner" width="100%">
</p>


> **Project Status: In Development — version 2.0.0**
>
> - **Functional:** Core commands, player status management, essence drops, combat, grimoire with 25 spells (native projectiles, totems, area heal, chain lightning, frost nova, cleansing and fantasy fields/cones/summons/void portal), expanded native runes (core/support/passive), passive rune configuration, **RuneAlchemy/Itemization** (enchantable Arcane Staff, 8 affixes, 3 tiers, affix pools, 5 augments, creation roll profiles, custom visuals and Enchanting Bench) and **world magic** (4 artifacts, 4 world runes and the Rune Altar).
> - **API:** Testing phase.
> - **Visuals:** Custom logo, essence icons, vector icons for all 46 runes, icons/emblems for the 9 themed grimoires, RuneAlchemy equipment/augment/bench icons, artifact/world rune/altar icons, custom 3D models/textures for runes, grimoires, equipment, projectiles and blocks, and custom visual effects (`RuneCore_Windstrike`, `RuneCore_Corruption`, `RuneCore_HealingAura`, `RuneCore_Mark`, `RuneCore_FrostNova`, `RuneCore_Purify`).
> - **Requirements:** Hytale **0.9.0** (pre-release; supported from **0.9.0-pre.2+** with Java **27**).
> - **Next Steps:** Balance pass, in-game tuning of the new fantasy/world magic and additional localization polish.

---

## 1. Overview

RuneCore expands Hytale's native foundation into a modular engine for elemental interactions, status effects, custom RPG attributes, and alchemy recipes. The mod offers both ready-to-use mechanics and an extensible API for integration with other mods.


<p align="center">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/logo/runecore-logo.png" alt="RuneCore Logo" height="180">
  &nbsp;&nbsp;&nbsp;&nbsp;
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/logo/runecore-logo-construction.png" alt="RuneCore Layered Logo" height="180">
</p>
## 1.1 What's New in Version 2.0

- **RuneAlchemy using 0.9 native Itemization:** enchantable Arcane Staff, Tiers I–III, 8 affixes across 3 ranks, affix pools, 5 augments and the Enchanting Bench (`OpenItemizationBench`).
- **Expanded grimoire with 25 spells:** the 4 original spells (`fireball`, `toxic_bolt`, `frost_bolt`, `mend`) launch real native projectiles, 13 expansion spells were added and 8 fantasy spells (`tornado`, `blizzard`, `thorns`, `vine_prison`, `fire_trap`, `flamethrower`, `summon`, `void_portal`) add persistent fields, cones, summons and teleportation. `/grimoire list` opens a native visual selector (with `--text`/`--chat` for the chat list), `/grimoire select` without an id opens the same selector, and `/grimoire select <id>` or `--query=<id>` selects directly with autocomplete and localized EN/PT feedback.
- **46 runes and nine themed grimoires:** 27 core runes, 11 support runes and 8 passive runes; nine Workbench-crafted themed grimoires partition all 25 spells without overlap.
- **World magic and crafting stations:** 4 artifacts, 4 world runes and the placeable Rune Altar, plus recipes at the Alchemy Bench, Workbench, Ability Bench and custom Enchanting Bench.
- **Native grimoire interaction:** `RuneCore_CastGrimoire` receives the interaction `CommandBuffer` and calls `ProjectileModule.spawnProjectile`; other grimoires keep using the `MagicListener` fallback.
- **New effects and mechanics:** self-centred AOE, chained lightning jumps, harmful-effect cleansing, configurable projectiles (`Server/ProjectileConfigs/RuneCore/`) and deployable totems.
- **Updated base:** Hytale `0.9.0` (pre-release; supported from `0.9.0-pre.2+`) and Java 27.

---

## 2. Visual Gallery

**Item icon tree:** all 145 local RuneCore item icons live under `Common/Icons/Items/RuneCore/`: `Essences/` (20), `Potions/Drinkable/` (26), `Potions/Throwable/` (26), `Potions/Base/` (2 base templates), `Runes/Core/` (27), `Runes/Support/` (11), `Passives/` (8), `Grimoires/` (9), `RuneAlchemy/` (7) and `WorldMagic/` (9). Item JSONs reference `Icons/Items/RuneCore/<Category>/<file>.png`; RuneCore no longer ships icons from `Common/Icons/ItemsGenerated/`. Native/override refs without a local file stay on valid native `Icons/ItemsGenerated/...` paths: `Food_Egg_DarkGreen/LightBlue/White`, `Ingredient_Life_Essence_Concentrated`, `Ingredient_Voidheart`, `Weapon_Spellbook_Grimoire_Purple` and `Weapon_Staff_Thorium` (8 item refs). Generators read/write the organized paths, preserve existing editable icon PNGs and keep external `icons/` gallery copies in sync; themed grimoire icons are still generated under `Grimoires/`. Hytale's native `Item.Icon` validator only permits the roots `Icons/ItemsGenerated/` and `Icons/Items/`, so the organized tree is nested under the valid `Icons/Items/` root as `Common/Icons/Items/RuneCore/` (and never under `Icons/ItemsGenerated/`). `ItemIconMigrationContractTest` guards the category counts, absence of the legacy local folder and every item icon reference.


### Elemental Essences
| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Fire_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Water_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Earth_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Wind_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Ice_Essence.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Lightning_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Life_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Death_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Light_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Shadow_Essence.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Mind_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Blood_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Chaos_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Aether_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Void_Essence.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Time_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Metal_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Crystal_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Poison_Essence.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/essences/Ingredient_Acid_Essence.png" height="48"> |

### Potions
| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Speed.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Slowness.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Haste.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Mining_Fatigue.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Jump_Boost.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_High_Jump.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Slow_Falling.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Levitation.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Regeneration.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Poison.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Decay.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Burn.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Nausea.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Bleeding.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Frozen.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Instant_Health.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Instant_Damage.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Invisibility.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Glowing.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Blindness.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Night_Vision.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Water_Breathing.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Fire_Resistance.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Resistance.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Strength.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/potions/Potion_Drinkable_Weakness.png" height="48"> | | | | |

### Runes (46)

All 46 current runes have custom vector icons in `icons/runes/*.svg` (organized 64×64 PNGs in `Common/Icons/Items/RuneCore/Runes/{Core,Support}/` and `Common/Icons/Items/RuneCore/Passives/`) and custom textures in `Common/Items/Runes/Rune_Textures/`. There are 27 core runes, 11 support runes and 8 passive runes; each gallery name links to its source SVG.

**Core runes (27):**
| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Ember.svg" height="48" alt="Ember (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Venom.svg" height="48" alt="Venom (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Vital.svg" height="48" alt="Vital (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Frost.svg" height="48" alt="Frost (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Storm.svg" height="48" alt="Storm (Core)"> |
| [**Ember (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Ember.svg) | [**Venom (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Venom.svg) | [**Vital (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Vital.svg) | [**Frost (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Frost.svg) | [**Storm (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Storm.svg) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Ward.svg" height="48" alt="Ward (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Tempest.svg" height="48" alt="Tempest (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Glacier.svg" height="48" alt="Glacier (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Bramble.svg" height="48" alt="Bramble (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Vine.svg" height="48" alt="Vine (Core)"> |
| [**Ward (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Ward.svg) | [**Tempest (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Tempest.svg) | [**Glacier (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Glacier.svg) | [**Bramble (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Bramble.svg) | [**Vine (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Vine.svg) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Cinder.svg" height="48" alt="Cinder (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Inferno.svg" height="48" alt="Inferno (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Beast.svg" height="48" alt="Beast (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Rift.svg" height="48" alt="Rift (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Roots.svg" height="48" alt="Roots (Core)"> |
| [**Cinder (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Cinder.svg) | [**Inferno (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Inferno.svg) | [**Beast (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Beast.svg) | [**Rift (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Rift.svg) | [**Roots (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Roots.svg) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Spores.svg" height="48" alt="Spores (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Shock.svg" height="48" alt="Shock (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Lance.svg" height="48" alt="Lance (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Zephyr.svg" height="48" alt="Zephyr (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Corruption.svg" height="48" alt="Corruption (Core)"> |
| [**Spores (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Spores.svg) | [**Shock (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Shock.svg) | [**Lance (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Lance.svg) | [**Zephyr (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Zephyr.svg) | [**Corruption (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Corruption.svg) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Aura.svg" height="48" alt="Aura (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Hex.svg" height="48" alt="Hex (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Sanctuary.svg" height="48" alt="Sanctuary (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Mire.svg" height="48" alt="Mire (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Arc.svg" height="48" alt="Arc (Core)"> |
| [**Aura (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Aura.svg) | [**Hex (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Hex.svg) | [**Sanctuary (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Sanctuary.svg) | [**Mire (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Mire.svg) | [**Arc (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Arc.svg) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Nova.svg" height="48" alt="Nova (Core)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Cleanse.svg" height="48" alt="Cleanse (Core)"> |  |  |  |
| [**Nova (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Nova.svg) | [**Cleanse (Core)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Cleanse.svg) |  |  |  |

**Support runes (11):**
| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Empower.svg" height="48" alt="Empower (Support)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Efficiency.svg" height="48" alt="Efficiency (Support)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Kindling.svg" height="48" alt="Kindling (Support)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Extended.svg" height="48" alt="Extended (Support)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Frostbite.svg" height="48" alt="Frostbite (Support)"> |
| [**Empower (Support)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Empower.svg) | [**Efficiency (Support)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Efficiency.svg) | [**Kindling (Support)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Kindling.svg) | [**Extended (Support)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Extended.svg) | [**Frostbite (Support)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Frostbite.svg) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Overload.svg" height="48" alt="Overload (Support)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Accelerate.svg" height="48" alt="Accelerate (Support)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Cascade.svg" height="48" alt="Cascade (Support)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Venomous.svg" height="48" alt="Venomous (Support)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Searing.svg" height="48" alt="Searing (Support)"> |
| [**Overload (Support)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Overload.svg) | [**Accelerate (Support)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Accelerate.svg) | [**Cascade (Support)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Cascade.svg) | [**Venomous (Support)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Venomous.svg) | [**Searing (Support)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Searing.svg) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Channeling.svg" height="48" alt="Channeling (Support)"> |  |  |  |  |
| [**Channeling (Support)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Channeling.svg) |  |  |  |  |

**Passive runes (8):**
| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Arcane.svg" height="48" alt="Arcane (Passive)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Guardian.svg" height="48" alt="Guardian (Passive)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Battle.svg" height="48" alt="Battle (Passive)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Aegis.svg" height="48" alt="Aegis (Passive)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Piercing.svg" height="48" alt="Piercing (Passive)"> |
| [**Arcane (Passive)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Arcane.svg) | [**Guardian (Passive)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Guardian.svg) | [**Battle (Passive)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Battle.svg) | [**Aegis (Passive)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Aegis.svg) | [**Piercing (Passive)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Piercing.svg) |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Bulwark.svg" height="48" alt="Bulwark (Passive)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Sorcery.svg" height="48" alt="Sorcery (Passive)"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Executioner.svg" height="48" alt="Executioner (Passive)"> |  |  |
| [**Bulwark (Passive)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Bulwark.svg) | [**Sorcery (Passive)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Sorcery.svg) | [**Executioner (Passive)**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Executioner.svg) |  |  |

### Grimoires (9 themed)

The nine craftable themed grimoires (the legacy `RuneCore_Grimoire` keeps the vanilla purple art):

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Fire.png" height="48" alt="Fire Grimoire"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Ice.png" height="48" alt="Ice Grimoire"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Lightning.png" height="48" alt="Lightning Grimoire"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Poison.png" height="48" alt="Poison Grimoire"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Wind.png" height="48" alt="Wind Grimoire"> |
| **Fire Grimoire** | **Ice Grimoire** | **Lightning Grimoire** | **Poison Grimoire** | **Wind Grimoire** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Earth.png" height="48" alt="Earth Grimoire"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Life.png" height="48" alt="Life Grimoire"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Void.png" height="48" alt="Void Grimoire"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/grimoires/RuneCore_Grimoire_Shadow.png" height="48" alt="Shadow Grimoire"> | |
| **Earth Grimoire** | **Life Grimoire** | **Void Grimoire** | **Shadow Grimoire** | |

Gallery PNGs live in `icons/grimoires/` (copies of the icons in `Common/Icons/Items/RuneCore/Grimoires/`), the 64×64 textures in `Common/Items/Grimoires/` and vector emblems in `icons/grimoires/*.svg`; a combined contact sheet is generated at `icons/gallery/gallery_grimoires.png`.

### RuneAlchemy: Equipment, Augments and Bench
Icons for the remaining enchantable equipment (Arcane Staff), 5 augments and the Enchanting Bench. Gallery files live in `icons/runealchemy/` (copies of the real PNGs in `Common/Icons/Items/RuneCore/RuneAlchemy/`).

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Weapon_Arcane_Staff.png" height="48" alt="Arcane Staff"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Augment_AddAffix.png" height="48" alt="Add Affix Augment"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Augment_RerollAffix.png" height="48" alt="Reroll Affix Augment"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Augment_RerollValues.png" height="48" alt="Reroll Affix Values Augment"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Augment_UpgradeRank.png" height="48" alt="Upgrade Affix Rank Augment"> |
| **Arcane Staff** | **Add Affix Augment** | **Reroll Affix Augment** | **Reroll Affix Values Augment** | **Upgrade Affix Rank Augment** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Augment_UpgradeTier.png" height="48" alt="Upgrade Item Tier Augment"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runealchemy/RuneCore_Enchanting_Bench.png" height="48" alt="Enchanting Bench"> |  |  |  |
| **Upgrade Item Tier Augment** | **Enchanting Bench** |  |  |  |

### World Magic: Artifacts, World Runes and Altar
Icons for the 4 artifacts, 4 world runes and the Rune Altar. Gallery files live in `icons/worldmagic/` (copies of the real PNGs in `Common/Icons/Items/RuneCore/WorldMagic/`).

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_Artifact_EmberHeart.png" height="48" alt="Ember Heart"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_Artifact_FrostSigil.png" height="48" alt="Frost Sigil"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_Artifact_GaleFeather.png" height="48" alt="Gale Feather"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_Artifact_VoidEye.png" height="48" alt="Void Eye"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_WorldRune_Ember.png" height="48" alt="Ember World Rune"> |
| **Ember Heart** | **Frost Sigil** | **Gale Feather** | **Void Eye** | **Ember World Rune** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_WorldRune_Frost.png" height="48" alt="Frost World Rune"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_WorldRune_Storm.png" height="48" alt="Storm World Rune"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_WorldRune_Void.png" height="48" alt="Void World Rune"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/worldmagic/RuneCore_RuneAltar.png" height="48" alt="Rune Altar"> |  |
| **Frost World Rune** | **Storm World Rune** | **Void World Rune** | **Rune Altar** |  |

### Spell Projectiles (3D models)

Software-rendered previews of the six custom 3D spell projectiles (`icons/projectiles/` (raw URLs in the table), combined contact sheet `icons/gallery/gallery_projectiles.png` (`https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/gallery/gallery_projectiles.png`)). Models are generated at 4× model units with packed 512×512 per-face UV atlases (1 atlas pixel per model pixel) and rendered at native 0.25 projectile scale through `UseModelScale`, so world size, hitboxes and particle scales stay unchanged; the forward axis is `-Z` with `SpawnOffset` `(0, -0.2, -0.5)` and zero `SpawnRotationOffset`.

| | | | | | |
| :---: | :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Fireball.png" height="72" alt="Fireball — dragon-head flame projectile"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Toxic_Bolt.png" height="72" alt="Toxic Bolt — yellow/purple wasp-stinger dart"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Frost_Bolt.png" height="72" alt="Frost Bolt — blue snow comet"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Ice_Lance.png" height="72" alt="Ice Lance — long faceted ice lance"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Wind_Blade.png" height="72" alt="Wind Blade — turquoise cutting crescent"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Corruption_Orb.png" height="72" alt="Corruption Orb — void eye with magenta pupil"> |
| **Fireball** | **Toxic Bolt** | **Frost Bolt** | **Ice Lance** | **Wind Blade** | **Corruption Orb** |

### Status Effects
| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/speed.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/slowness.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/haste.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/mining_fatigue.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/jump_boost.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/high_jump.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/slow_falling.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/levitation.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/regeneration.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/poison.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/decay.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/burn.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/nausea.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/bleeding.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/frozen.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/invisibility.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/glowing.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/blindness.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/night_vision.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/water_breathing.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/fire_resistance.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/resistance.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/strength.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/weakness.png" height="48"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/darkness.png" height="48"> |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/electrified.png" height="48"> | | | | |

### In-Game Effect Showcase

#### Bleeding
Deals damage over time and applies a bloody visual filter to the player.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/bleeding.png" alt="Bleeding Effect" width="100%">

---

#### Burn
Ignites the target, causing fire damage and burning screen overlays.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/burn.png" alt="Burn Effect" width="100%">

---

#### Decay
Corrodes the entity's health over time with necrotic visual effects.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/decay.png" alt="Decay Effect" width="100%">

---

#### Fire Resistance
Grants immunity to fire damage and protects the entity in lava environments.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/fire_resistance.png" alt="Fire Resistance Effect" width="100%">

---

#### Frozen
Encases the target in ice, locking physical movement and rotation.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/frozen.png" alt="Frozen Effect" width="100%">

---

#### Glowing
Emits dynamic light around entities and players in low-light environments.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/glowing_entity.png" alt="Glowing Entity Effect" width="100%">

---

#### High Jump
Boosts vertical velocity, launching players and entities into high jumps.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/high_jump.png" alt="High Jump Effect" width="100%">

---

#### Normal Health
Default player health status on HUD.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/full_health.png" alt="Normal Health" width="100%">

---

#### Instant Damage
Instantly subtracts health points upon hit or potion splash.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/instant_damage.png" alt="Instant Damage Effect" width="100%">

---

#### Instant Health
Instantly restores health points and updates player health.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/instant_health.png" alt="Instant Health Effect" width="100%">

---

#### Blindness
Darkens the player's view and HUD completely, simulating loss of vision.
<br>
**Normal Vision:**
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/normal_vision.png" alt="Normal Vision" width="100%">
<br><br>
**Blinded View:**
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/blindness.png" alt="Blindness Effect" width="100%">

---

#### Levitation
Lifts entities into the air with anti-gravity physics, followed by a fall upon expiry.
<br>
**Floating Upward:**
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/levitation_rising.png" alt="Levitation Rising" width="100%">
<br><br>
**Descending / Falling:**
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/levitation_falling.png" alt="Levitation Falling" width="100%">

---

#### Nausea
Causes severe camera sway and screen disorientation, cycling view angles.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/nausea_1.png" alt="Nausea Stage 1" width="100%">
<br><br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/nausea_2.png" alt="Nausea Stage 2" width="100%">
<br><br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/nausea_3.png" alt="Nausea Stage 3" width="100%">

---

#### Night Vision
Illuminates dark environments by dynamically adjusting ambient light levels.

> **Note on Engine Limitations:**
> Due to current Hytale Server API limitations, dynamic light components affect global scene lighting around the target entity rather than applying a per-client post-processing shader.

<br>
**Night Environment (Without Effect):**
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/night_darkness.png" alt="Dark Night" width="100%">
<br><br>
**Night Vision Active:**
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/night_vision.png" alt="Night Vision Active" width="100%">

---

#### Poison
Deals continuous poison damage over time, turning health indicators green until expired.
<br>
**Poison Active:**
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/poison_active.png" alt="Poison Active" width="100%">
<br><br>
**After Effect Expires:**
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/poison_ended.png" alt="Poison Ended" width="100%">

---

#### Regeneration
Heals health points over time, restoring player health periodically.
<br>
**Regeneration Active:**
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/regeneration.png" alt="Regeneration Active" width="100%">
<br><br>
**Full Recovery:**
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/regeneration_ended.png" alt="Regeneration Full Recovery" width="100%">

---

#### Resistance
Reduces incoming damage from physical and magical attacks.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/resistance.png" alt="Resistance Effect" width="100%">

---

#### Speed
Increases horizontal movement speed, enabling faster sprinting and movement.
<br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/speed_1.png" alt="Speed Stage 1" width="100%">
<br><br>
<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/speed_2.png" alt="Speed Stage 2" width="100%">

---

## 3. Architecture

RuneCore is split into three main modules:

* **RuneCore (Core):** Manages essences, mana, combat attributes, and player progression. Exposes the core API.
* **RuneMagic:** Spells, runes (passive effects), artifacts, and grimoires.
* **RuneAlchemy:** Brewing system for potions, reagents, and item enchantments using essences.

---

## 4. Loot Tables & Drop Rates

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

---

## 5. Key Features

- **20 Elements:** Categorized into Basic, Advanced, Unstable, and Chemical tiers.
- **Modular API:** Direct registration for custom essences, spells, and status effects.
- **Persistent Status Effects:** Ticking buff/debuff system (Poison, Regeneration, Frozen, Bleeding, etc.) supporting custom world logic.
- **Resource Management:** Player stat trackers for mana, stamina, and custom attributes.
- **Grimoire and runes:** 25 spells, 9 craftable themed grimoires + legacy grimoire, 46 runes (27 core, 11 support and 8 passive) and the admin `/grimoire demo [stop]` command.
- **RuneAlchemy/Itemization:** enchantable Arcane Staff, 8 affixes across 3 ranks, Tiers I–III, affix pools, 5 augments and the Enchanting Bench.
- **World magic:** 4 artifacts, 4 world runes and the Rune Altar with rituals and artifact cooldown refresh.
- **Crafting stations:** Alchemy Bench, Workbench, Ability Bench, Enchanting Bench and Rune Altar (details and recipes in section 8.0).

For element details and design notes, refer to [**ELEMENTS.md**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/ELEMENTS.md).

---

## 6. Potion Recipes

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

## 7. Combat Stats System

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

---

## 8. Status Effects & Testing

In-game testing command:

```text
/rune effect <id>
```

| Icon | Status | Effect ID | Native Visual | Description |
| :---: | :---: | :--- | :--- | :--- |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/speed.png" height="32"> | [x] | `speed` | Speed | Movement speed boost. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/slowness.png" height="32"> | [x] | `slowness` | Slowness | Reduces movement speed. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/haste.png" height="32"> | [ ] | `haste` | Haste | Attack/Mining speed modifier (+50%). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/mining_fatigue.png" height="32"> | [ ] | `mining_fatigue`| Mining_Fatigue | Attack/Mining speed reduction (-70%). |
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

### API Usage Example

```java
RuneCore core = RuneCore.get();
RuneEffect poison = core.getEffect("poison");

if (poison != null) {
    CastContext ctx = new CastContext(playerRef, targetEntityRef, world, 1.0);
    poison.execute(ctx);
}
```

---

## 8.0 Crafting Stations, Benches and Altar

| Station | Type / access | What it does / recipes |
| :--- | :--- | :--- |
| **Alchemy Bench** | Native Hytale station | Brews the potions from section 6 (bottle + essence + secondary material; 4s base). |
| **Workbench** (`Workbench` / `Workbench_Crafting`) | Native Hytale station | 9 themed grimoires (3s), 46 runes (2s), Arcane Staff (3s), 5 augments (2s), 4 artifacts + 4 world runes (2s), Enchanting Bench (4s) and Rune Altar (4s); no knowledge required. |
| **Ability Bench** (`Bench_Abilities`) | Native Hytale station | Sockets core/support runes; passives also stay active from the `RuneBag` up to `maxPassiveRunes`. |
| **Enchanting Bench** (`RuneCore_Enchanting_Bench`) | Crafted at the `Workbench` (4s): 2 Metal + 2 Crystal + 2 Mind | Custom block (`Blocks/Itemization/RuneCore_Enchanting_Bench.blockymodel` + texture + icon) that opens the native Itemization UI (`OpenItemizationBench`) for affixes, augments and tier upgrades. |
| **Rune Altar** (`RuneCore_RuneAltar`) | Crafted at the `Workbench` (4s): 2 Metal + 2 Crystal + 2 Earth | Custom block (`Blocks/RuneAltar.blockymodel` + texture + icon): consumes World Runes in rituals (4s cooldown per altar) or refreshes an Artifact cooldown. |

RuneAlchemy and world magic icons are shown in the galleries above (`icons/runealchemy/` and `icons/worldmagic/`). Custom models/textures live under `Common/Items/Itemization/`, `Common/Items/World/`, `Common/Items/Grimoires/`, `Common/Items/Runes/`, `Common/VFX/Projectiles/` and `Common/Blocks/` (with projectile configs/models under `Server/Models/Projectiles/RuneCore/`).

---

## 8.1 Runes and Grimoire

RuneCore builds on Hytale's native `Ability` rune system. The **46 current runes** (27 core, 11 support and 8 passive) have **custom vector icons** in `icons/runes/*.svg` (exported as organized 64×64 PNGs in `Common/Icons/Items/RuneCore/Runes/{Core,Support}/` and `Common/Icons/Items/RuneCore/Passives/`) and use the native model shapes `Rune_Ability.blockymodel` and `Rune_Modifier.blockymodel` with custom textures in `Common/Items/Runes/Rune_Textures/RuneCore_*.png`. The 3D atlases are generated by `scripts/generate_rune_textures.py` (`--check` verifies drift) on the real native UV layouts — 64×64 `Rune_Ability` with socket `(32,0)` + glow overlay `(4,38)`, and 96×32 `Rune_Modifier` with socket `(32,0)` + overlay `(58,0)` — preserving the SVG/PNG icons. The full gallery is in section 2 and the table below covers all 46 runes. All RuneCore items declare a native animation contract: runes, augments, artifacts and world runes use `Item`, the Arcane Staff uses `Staff`, grimoires use `Spellbook` with the native `DroppedItemAnimation`, Enchanting Bench and Rune Altar use `Block`, and the throwable potion template explicitly uses `Item` for its throw animation.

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

Right-click while holding the grimoire to cast; use `/switchspell` to cycle through that grimoire's registered spells (all 25 on the legacy grimoire), or `/grimoire` to choose one. `/grimoire list` opens the native visual selector by default, highlighting the active spell and saving it in the persistent `PlayerDataComponent`; `/grimoire list --text [filter]` (alias `--chat`) shows the chat list, filterable with `/grimoire list --text --query=frost` or `/grimoire list frost --text`. `/grimoire select` without an id opens the selector, while `/grimoire select chain_lightning`, `--query=fireball`, `/grimoire 7`, `/grimoire search frost`, `/grimoire current` and `/grimoire next|prev|previous` keep working with autocomplete and localized feedback. A new player starts with no selected spell; casting before choosing one shows a localized message pointing to `/grimoire list` and `/grimoire select`, and essence requirements are checked with localized names/counts after selection. `/grimoire next` and `/switchspell` start at the first spell, `/grimoire prev` starts at the last, and explicit selections persist (legacy index 0 stays unselected while non-zero indexes are kept). Every cast validates mana, essences, target (when required) and cooldown, and failures use `CastResult.toMessage()` with a plain fallback. **Admin test demo:** with a grimoire in hand, an admin (`hytale:Admin` or `runecore.grimoire.demo`) can run `/grimoire demo` to cycle the held grimoire's spell list in order (all 25 on the legacy grimoire) for 1s each without changing the saved selection; a localized HUD banner and chat name the current spell and manual right-clicks cast it free and without cooldown through the normal targeting/CommandBuffer flow. `/grimoire demo stop` ends it; manual-only (max 4 casts per spell step), one active cycle per player, and demo projectiles/summons are removed on stop, finish or logout; pre-demo snapshots restore the player/target model, effects, tick buffs, visibility and pending teleport, with a per-tick model guard against rapid 1s switching.

| Spell | Cost | Cooldown | Effect |
| :--- | :--- | :---: | :--- |
| `fireball` | 20 mana + 1 Fire | 2.0s | Launches a dragon-head fireball projectile (custom model, launch sound, flame burst): fire damage 15 + burn (5s). |
| `toxic_bolt` | 15 mana + 1 Poison | 1.5s | Launches a wasp-stinger toxic dart projectile (custom yellow/purple model, hiss/impact): damage 6 + real `Poison_T1` (7s). |
| `frost_bolt` | 18 mana + 1 Ice | 1.75s | Launches a blue snow-comet frost bolt projectile (custom 3D model, snowflake core, trailing ice shards): ice damage 8 + freeze (1.5s) + chill (4s). |
| `mend` | 20 mana + 1 Life | 3.0s | Self-targeted: instant heal + regeneration. |
| `entangling_roots` | 18 mana + 1 Earth | 3.0s | Roots the target in place for 5s with a real movement lock at up to 32m range and grounded root-braid VFX/sound. |
| `toxic_spores` | 18 mana + 1 Poison | 2.25s | Lingering spore blight DoT for 8s with pulsing amber/green fungal cloud and tick crackles. |
| `lightning_shock` | 20 mana + 1 Lightning | 2.5s | Instant electric damage + electric stun (3s). |
| `ice_lance` | 18 mana + 1 Ice | 2.25s | Launches a long faceted ice-lance projectile (custom 3D crystal model with sweeping ice fins): ice damage 10 + freeze (3s) + chill (6s). |
| `wind_blade` | 15 mana + 1 Wind | 1.5s | Launches a layered turquoise crescent wind-blade projectile (custom 3D cutting crescent with bright crest): wind damage 8 + knockback + slow (6s). |
| `corruption_orb` | 22 mana + 1 Void | 2.75s | Launches a void-eye corruption orb (custom 3D obsidian-framed eye with a luminous magenta pupil): damage 6 + real corruption DoT (8s) with periodic violet echoes. |
| `healing_aura` | 25 mana + 1 Life | 3.5s | Self-targeted: instant heal + breathing green/gold healing aura (10s) with pulsing rings and soft chime. |
| `vulnerable_mark` | 16 mana + 1 Shadow | 3.0s | Marks the target to take increased physical and elemental damage (6s). |
| `healing_totem` | 25 mana + 1 Life | 5.0s | Deploys a persistent server-owned healing totem field for 10s: heals nearby allies every pulse with a turquoise/gold sanctuary and chime-like cues. |
| `slowness_totem` | 20 mana + 1 Earth | 4.5s | Deploys a persistent server-owned slowness totem field for 10s: slows enemies in a 5m area with low purple spectral mist/bubbles. |
| `chain_lightning` | 24 mana + 2 Lightning | 4.0s | Shocks the target and jumps to up to 2 nearby enemies (5m) with damage, stun and horizontal blue-violet arcs (always caster→primary) with distinct jump crackles; allies are skipped. |
| `frost_nova` | 22 mana + 1 Ice | 3.5s | Self-centred 5m nova: ice damage 6 + freeze (2s) + slow (5s). |
| `purify` | 20 mana + 1 Life | 4.0s | Self-targeted: cleanses harmful effects with dark ash dissolving into a clear ring, heals 4 and applies regeneration (5s). |
| `tornado` | 28 mana + 2 Wind | 5.0s | World-anchored 5.5m whirlwind for 5s: initial pull/damage, then periodic pull, damage and weakness; allies are skipped. |
| `blizzard` | 30 mana + 2 Ice | 5.5s | 6.5m snowstorm for 6s: periodic ice damage, slow and freeze pulses on enemies only. |
| `thorns` | 20 mana + 1 Earth | 4.5s | Self-targeted thorn aura for 10s: resistance, periodic damage/root to enemies in 4m and light self-heal. |
| `vine_prison` | 24 mana + 2 Earth | 4.5s | Roots the target and nearby enemies in a 4.5m vine field for 4s with initial and periodic damage. |
| `fire_trap` | 22 mana + 1 Fire | 4.0s | Places an armed fire trap for 8s at the target position; the first enemy in 2.4m triggers a 4.5m blast with heavy damage and burn (6s). |
| `flamethrower` | 24 mana + 1 Fire | 4.5s | Self-targeted 3s channel: sweeps an 8.5m cone every 0.2s with fire particles, damage and short burn on enemies. |
| `summon` | 30 mana + 1 Life | 10.0s | Self-targeted: rotates 2 distinct owner-bound native familiars per cast, starting with `Spirit_Root` + `Wraith` and covering `Wolf_White`, `Kweebec_Razorleaf`, `Golem_Crystal_Thunder`, `Skeleton` and `Zombie`. |
| `void_portal` | 26 mana + 1 Void | 6.0s | Self-targeted: opens portal VFX and teleports the caster ~9m along the look direction with slow falling (3s). |

**Spell notes:**
- **Themed grimoire generator:** `scripts/generate_grimoires.py` copies and recolors the global grimoire icon and 64×64 texture into nine distinct themed icons/textures plus SVG emblems (`icons/grimoires/`), writes craftable item JSONs under `Server/Item/Items/Custom/Grimoires/`, regenerates `GrimoireThemes.java` (legacy + nine theme spell lists), and updates EN/PT item names/descriptions in `server.lang`. It is deterministic/idempotent: edit `THEMES` and run `python3 scripts/generate_grimoires.py`; verify in CI with `python3 scripts/generate_grimoires.py --check`. `--global-mode uncraftable|craftable|delete` controls the legacy `RuneCore_Grimoire` item. Base source artwork is vendored in `scripts/assets/grimoires/` and can be overridden with `--source-icon`/`--source-texture`. **Projectile asset generator:** `scripts/generate_projectile_assets.py` deterministically builds the six 3D `.blockymodel` projectiles, their 512×512 per-face UV atlases (1 atlas pixel per model pixel), 192×192 preview renders (`icons/projectiles/`) and the contact sheet `icons/gallery/gallery_projectiles.png`; verify drift with `python3 scripts/generate_projectile_assets.py --check`. Models are authored at 4× units and rendered at native 0.25 scale through `UseModelScale` with hitbox and particle scales compensated 4×; forward is `-Z`, `SpawnOffset` is `(0, -0.2, -0.5)` and `SpawnRotationOffset` is zero.
- **Admin demo command:** `/grimoire demo [stop]` is admin-only, requires a held grimoire, never auto-spams, leaves persisted selection and normal cooldowns untouched, and cleans up demos on stop/completion/logout/rapid restart: removes demo-added effects/tick buffs, restores model/visibility snapshots, cancels pending demo teleports, and cleans up spawned projectiles/summons. `void_portal` travels horizontally so looking down cannot bury the character.
- Approved per-spell VFX/audio is centralized in `SpellArt`, `FantasySpellEffects`, `TotemEffects`, `CoreEffects` and custom projectile configs/models. HUD status slots use native/equivalent `StatusEffects.ui` icons via `HudStatusResolver`: `RuneCore_FrostNova`/`Freeze`/`Ability_Frost_Freeze` map to native Frozen, internal spell markers and unknown effects are suppressed instead of rendering plain names, duplicate icons are deduplicated, saved effects resolve after reload via `EffectControllerComponent`, and demo/cast feedback stays in the separate banner/chat. Rune payload variants reuse the matching spell art.
- Projectiles use the custom configs in `Server/ProjectileConfigs/RuneCore/` (`RuneCore_Fireball`, `RuneCore_Toxic_Bolt`, `RuneCore_Frost_Bolt`, `RuneCore_Ice_Lance`, `RuneCore_Wind_Blade`, `RuneCore_Corruption_Orb`) with custom models/textures under `Common/VFX/Projectiles/` and `Server/Models/Projectiles/RuneCore/`, native trail/impact particles and launch/impact sounds. The six models are multi-box 3D assets with packed per-face UV atlases, generated at 4× units and rendered at 0.25 native scale (`UseModelScale`), fit inside the preserved hitboxes, point along `-Z`, and use explicit forward `SpawnOffset` `(0, -0.2, -0.5)` with zero `SpawnRotationOffset`; `ProjectileAssetContractTest` guards their atlases, bounds, palettes, offsets and gameplay payloads. `healing_totem`/`slowness_totem` are persistent `TotemEffects` fields; `RuneCore_Corruption`/`RuneCore_SporeBlight` are dedicated DoT assets and old `Poison.json`/`Burn.json` overrides were removed.
- The legacy `RuneCore_Grimoire` and all themed grimoires use the native `RuneCore_CastGrimoire` interaction (`Root_RuneCore_Grimoire_Cast`), which supplies the `CommandBuffer` needed by `ProjectileModule.spawnProjectile`. Other books/grimoires keep using `MagicListener`, and projectile spells fall back to direct effects when cast outside an interaction.
- Projectile spells can be fired at open air (aim at the ground/air). Self-targeted spells use the caster; other spells require a valid target within range.
- `purify` removes native and RuneCore harmful statuses (poison, burn, roots, freeze, stun, slow, weakness, vulnerability, corruption, mark, bleeding, blindness, etc.) and cancels the matching internal buffs.

### Rune table (46)

| Icon | Rune | Type | Effect | Recipe (`Workbench`) |
| :---: | :--- | :---: | :--- | :--- |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Ember.svg" height="32"> | **Ember** (`RuneCore_Rune_Ember`) | Core | 25 mana, 3s cooldown; fire damage + burn (6s) | 2 Fire + 1 Crystal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Venom.svg" height="32"> | **Venom** (`RuneCore_Rune_Venom`) | Core | 25 mana, 4s cooldown; poison + decay (8s) | 2 Poison + 1 Crystal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Vital.svg" height="32"> | **Vital** (`RuneCore_Rune_Vital`) | Core | 30 mana, 8s cooldown; instant heal + regeneration on caster | 2 Life + 1 Crystal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Frost.svg" height="32"> | **Frost** (`RuneCore_Rune_Frost`) | Core | 25 mana, 4s cooldown; ice damage + slow + brief freeze | 2 Water + 1 Ice |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Storm.svg" height="32"> | **Storm** (`RuneCore_Rune_Storm`) | Core | 30 mana, 4.5s cooldown; damage + weakness + blinding flash | 2 Lightning + 1 Crystal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Ward.svg" height="32"> | **Ward** (`RuneCore_Rune_Ward`) | Core | 30 mana, 10s cooldown; resistance + fire resistance on caster | 2 Metal + 1 Aether |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Empower.svg" height="32"> | **Empower** (`RuneCore_Rune_Empower`) | Support | +35% damage (requires `Damage` keyword) | 1 Mind + 1 Chaos |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Efficiency.svg" height="32"> | **Efficiency** (`RuneCore_Rune_Efficiency`) | Support | -25% mana cost (requires `Damage`) | 1 Time + 1 Crystal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Kindling.svg" height="32"> | **Kindling** (`RuneCore_Rune_Kindling`) | Support | Applies `Burn` to Fire abilities (requires `Fire`) | 1 Fire + 1 Mind |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Extended.svg" height="32"> | **Extended** (`RuneCore_Rune_Extended`) | Support | +50% duration (requires `Duration`) | 1 Time + 1 Aether |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Frostbite.svg" height="32"> | **Frostbite** (`RuneCore_Rune_Frostbite`) | Support | Water abilities also apply `Frozen` (requires `Water`) | 1 Water + 1 Ice + 1 Mind |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Overload.svg" height="32"> | **Overload** (`RuneCore_Rune_Overload`) | Support | +50% damage and +35% cost (requires `Elemental`) | 2 Chaos + 1 Lightning |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Accelerate.svg" height="32"> | **Accelerate** (`RuneCore_Rune_Accelerate`) | Support | -30% cooldown (requires `Elemental`) | 1 Time + 1 Wind |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Arcane.svg" height="32"> | **Arcane** (`RuneCore_Passive_Arcane`) | Passive | +10 magic damage | 2 Mind + 1 Aether |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Guardian.svg" height="32"> | **Guardian** (`RuneCore_Passive_Guardian`) | Passive | +8 armor and +4 magic resist | 2 Earth + 1 Metal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Battle.svg" height="32"> | **Battle** (`RuneCore_Passive_Battle`) | Passive | +6 physical damage | 2 Blood + 1 Earth |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Aegis.svg" height="32"> | **Aegis** (`RuneCore_Passive_Aegis`) | Passive | +5% damage reduction | 2 Metal + 1 Crystal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Piercing.svg" height="32"> | **Piercing** (`RuneCore_Passive_Piercing`) | Passive | +8 armor penetration | 2 Crystal + 1 Blood |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Tempest.svg" height="32"> | **Tempest** (`RuneCore_Rune_Tempest`) | Core | 35 mana, 5s cooldown; casts `rune_tornado` (tornado field) | 2 Wind + 1 Crystal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Glacier.svg" height="32"> | **Glacier** (`RuneCore_Rune_Glacier`) | Core | 35 mana, 6s cooldown; casts `rune_blizzard` (blizzard field) | 2 Ice + 1 Water |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Bramble.svg" height="32"> | **Bramble** (`RuneCore_Rune_Bramble`) | Core | 28 mana, 4.5s cooldown; casts `rune_thorns` (self thorn aura) | 2 Earth + 1 Life |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Vine.svg" height="32"> | **Vine** (`RuneCore_Rune_Vine`) | Core | 30 mana, 4.5s cooldown; casts `rune_vine_prison` (vine root field) | 2 Earth + 1 Poison |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Cinder.svg" height="32"> | **Cinder** (`RuneCore_Rune_Cinder`) | Core | 28 mana, 4s cooldown; casts `rune_fire_trap` (armed trap) | 2 Fire + 1 Earth |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Inferno.svg" height="32"> | **Inferno** (`RuneCore_Rune_Inferno`) | Core | 30 mana, 4.5s cooldown; casts `rune_flamethrower` (cone channel) | 2 Fire + 1 Chaos |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Beast.svg" height="32"> | **Beast** (`RuneCore_Rune_Beast`) | Core | 35 mana, 10s cooldown; casts `rune_summon` (two owned familiars) | 2 Life + 1 Blood |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Rift.svg" height="32"> | **Rift** (`RuneCore_Rune_Rift`) | Core | 32 mana, 6s cooldown; casts `rune_void_portal` (void blink + portal VFX) | 2 Void + 1 Aether |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Cascade.svg" height="32"> | **Cascade** (`RuneCore_Rune_Cascade`) | Support | +25% `AoeScale` (requires `Aoe`) | 1 Wind + 1 Mind |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Venomous.svg" height="32"> | **Venomous** (`RuneCore_Rune_Venomous`) | Support | Poison abilities also apply `Poison_T1` (requires `Poison`) | 1 Poison + 1 Mind |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Searing.svg" height="32"> | **Searing** (`RuneCore_Rune_Searing`) | Support | Fire abilities also apply `Flame_Staff_Burn` (requires `Fire`) | 1 Fire + 1 Mind |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Channeling.svg" height="32"> | **Channeling** (`RuneCore_Rune_Channeling`) | Support | -20% mana cost (requires `Duration`) | 1 Time + 1 Mind |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Bulwark.svg" height="32"> | **Bulwark** (`RuneCore_Passive_Bulwark`) | Passive | +4 armor and +3% damage reduction | 2 Metal + 1 Earth |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Sorcery.svg" height="32"> | **Sorcery** (`RuneCore_Passive_Sorcery`) | Passive | +8 magic penetration | 2 Mind + 1 Crystal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Executioner.svg" height="32"> | **Executioner** (`RuneCore_Passive_Executioner`) | Passive | +5 true damage | 2 Blood + 1 Crystal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Roots.svg" height="32"> | **Roots** (`RuneCore_Rune_Roots`) | Core | 24 mana, 4s cooldown; casts `rune_entangling_roots` (root 5s) | 2 Earth + 1 Poison |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Spores.svg" height="32"> | **Spores** (`RuneCore_Rune_Spores`) | Core | 24 mana, 3s cooldown; casts `rune_toxic_spores` (blight 8s) | 2 Poison + 1 Mind |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Shock.svg" height="32"> | **Shock** (`RuneCore_Rune_Shock`) | Core | 26 mana, 3.5s cooldown; casts `rune_lightning_shock` (stun 3s) | 2 Lightning + 1 Wind |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Lance.svg" height="32"> | **Lance** (`RuneCore_Rune_Lance`) | Core | 24 mana, 3s cooldown; casts `rune_ice_lance` (projectile) | 2 Ice + 1 Metal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Zephyr.svg" height="32"> | **Zephyr** (`RuneCore_Rune_Zephyr`) | Core | 20 mana, 2s cooldown; casts `rune_wind_blade` (projectile) | 2 Wind + 1 Crystal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Corruption.svg" height="32"> | **Corruption** (`RuneCore_Rune_Corruption`) | Core | 28 mana, 3.5s cooldown; casts `rune_corruption_orb` (projectile) | 2 Void + 1 Shadow |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Aura.svg" height="32"> | **Aura** (`RuneCore_Rune_Aura`) | Core | 30 mana, 4.5s cooldown; casts `rune_healing_aura` (heal + aura 10s) | 2 Life + 1 Crystal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Hex.svg" height="32"> | **Hex** (`RuneCore_Rune_Hex`) | Core | 22 mana, 4s cooldown; casts `rune_vulnerable_mark` (mark 6s) | 2 Shadow + 1 Mind |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Sanctuary.svg" height="32"> | **Sanctuary** (`RuneCore_Rune_Sanctuary`) | Core | 30 mana, 6s cooldown; casts `rune_healing_totem` (native totem) | 2 Life + 1 Earth |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Mire.svg" height="32"> | **Mire** (`RuneCore_Rune_Mire`) | Core | 26 mana, 5.5s cooldown; casts `rune_slowness_totem` (native totem) | 2 Earth + 1 Water |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Arc.svg" height="32"> | **Arc** (`RuneCore_Rune_Arc`) | Core | 32 mana, 5s cooldown; casts `rune_chain_lightning` (chain jump) | 2 Lightning + 1 Chaos |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Nova.svg" height="32"> | **Nova** (`RuneCore_Rune_Nova`) | Core | 28 mana, 4.5s cooldown; casts `rune_frost_nova` (5m nova) | 2 Ice + 1 Water |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Cleanse.svg" height="32"> | **Cleanse** (`RuneCore_Rune_Cleanse`) | Core | 24 mana, 5s cooldown; casts `rune_purify` (cleanse + regen 5s) | 2 Life + 1 Aether |

**Core-rune spell coverage:** the 6 original core runes cover the original element set, the 8 fantasy core runes cast the 8 fantasy spells, and the 13 earlier-expansion core runes (`Roots`, `Spores`, `Shock`, `Lance`, `Zephyr`, `Corruption`, `Aura`, `Hex`, `Sanctuary`, `Mire`, `Arc`, `Nova`, `Cleanse`) cast the 13 earlier spells through their payloads.

**How to use:** core runes are socketed at the ability bench (`Bench_Abilities`) and cast with `Ability2`/`Ability3` while holding a weapon; mana and cooldown are paid by the native ability system. Each line takes 1 core + up to 2 supports; duplicate supports stack. Passive runes apply while socketed in a support slot or carried in the `RuneBag`, up to `maxPassiveRunes` in `runecore-config.json` (default: 8 unique passives; `0` disables them); socketed passives take priority over bag passives.

For testing, the native `/abilities give` command grants the available ability runes. Contract tests (`RuneFunctionalityContractTest`, `PassiveRuneAssetsTest`) verify all 27 core casts (existing `Root_RuneCore_*` root, registered payload spell and `Damage`/`Duration`/`AoeScale` bindings), all 11 support requirements against core keywords plus their modifier/OnHit effects, and all 8 passive rune ids across `AbilitySlots`/`RuneBag`. Native `Bench_Abilities` provides the `Ability2`/`Ability3` socket lines; the Enchanting Bench is wired with `BenchBlock` + `OpenItemizationBench`, and new staff crafts are rolled by native `ItemRoller` through `RuneAlchemyCraftingListener`. The config file lives in the plugin data directory (`runecore-config.json`); restart the server after changing `maxPassiveRunes`.

---

## 8.2 RuneAlchemy and Enchanting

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

## 8.3 World Magic: Artifacts, World Runes and Rune Altar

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

## 9. Build Setup & Tooling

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
- **Engine Version:** `./gradlew hytaleVersion`
- **Extract Schemas:** `./gradlew generateSchemas`
- **Validate Assets:** `./gradlew validateAssets`
- **Validate Prefabs:** `./gradlew validatePrefabs`

To test against another installation, override the server JAR:
`./gradlew -Phytale.server.jar=/path/to/Server/HytaleServer.jar test jar`

---

## 10. Developer Guide & Entry Points

Main classes for API integration:

| Entry Point | Usage |
| :--- | :--- |
| `RuneAttributes` | Read/write attributes, register items and creatures |
| `AttributeRegistry` + `RuneAttribute` | Declare custom stats |
| `DamagePipeline` + `DamageStage` | Custom damage calculation steps |
| `RuneCore` | Access core elements, spells, and status effects |
| `RuneCoreItemManager` | Clickable/interactive item registration |
| `Spell` (`projectile(...)`) | Spell definitions, costs and projectile spells |
| `CoreSpells` / `CoreEffects` | Default content: 25 spells, native/custom effects, fantasy fields/cones/summons and projectile launchers |
| `RuneCoreCastSpellInteraction` | `RuneCore_CastSpell` interaction for Ability runes |
| `RuneCoreGrimoireCastInteraction` | `RuneCore_CastGrimoire` interaction for the grimoire (projectiles + fallback) |

Refer to [**API_USAGE.md**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/API_USAGE.md) for step-by-step examples and [**docs/API_REFERENCE.md**](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/API_REFERENCE.md) for the full reference.

---

## 11. License

Licensed under [Creative Commons Attribution-NonCommercial 4.0 International (CC BY-NC 4.0)](https://creativecommons.org/licenses/by-nc/4.0/).
Icons located under `/icons` follow the same license terms.
