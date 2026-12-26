# RuneCore

![RuneCore](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/banner.png)

Collect elemental essences from creatures and turn them into potions, grimoires, and runes. RuneCore expands magic in Hytale with nine themed grimoires, 25 spells, 46 equippable runes, an upgradeable Arcane Staff, and world rituals at the Rune Altar.

## Getting started

1. Defeat creatures to collect elemental essences. Some, including Time and Acid, are crafted instead.
2. Brew potions at the Alchemy Bench and craft grimoires and runes at the Workbench.
3. Choose a spell with `G`. To permanently learn every spell in a grimoire, absorb it from the selector or right-click while holding it. This consumes the book.
4. Press `R` with any essence or a grimoire in your main hand. You can also right-click while holding an essence. The held essence doesn’t have to match the spell, but you still need the mana and essences listed in its cost.

Projectiles can be aimed into open air. Targeted spells need a valid target, while self-targeted spells affect the caster.

## Nine themed grimoires

Each grimoire takes 3 seconds to craft at the Workbench. Choose the grimoire that teaches the spells you want.

| Grimoire | What it does | Spells | Recipe |
| :--- | :--- | :--- | :--- |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Fire.png" width="56" alt="Fire"><br>**The Dragon's Last Breath** (Fire) | Burn enemies, set fire traps, and channel flames. | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/fireball.png" width="32" alt="Fireball"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/fire_trap.png" width="32" alt="Fire Trap"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/flamethrower.png" width="32" alt="Flamethrower"> | 2 Fire + 1 Mind + 1 Chaos |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Ice.png" width="56" alt="Ice"><br>**The Glass Winter** (Ice) | Attack with ice projectiles, freezing bursts, and blizzards. | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/frost_bolt.png" width="32" alt="Frost Bolt"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/ice_lance.png" width="32" alt="Ice Lance"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/frost_nova.png" width="32" alt="Frost Nova"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/blizzard.png" width="32" alt="Blizzard"> | 2 Ice + 1 Mind + 1 Water |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Lightning.png" width="56" alt="Lightning"><br>**The Shattered Sky** (Lightning) | Shock a target or chain lightning between enemies. | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/lightning_shock.png" width="32" alt="Lightning Shock"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/chain_lightning.png" width="32" alt="Chain Lightning"> | 2 Lightning + 1 Mind + 1 Crystal |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Poison.png" width="56" alt="Poison"><br>**The Putrid Hive** (Poison) | Poison enemies with bolts and toxic spores. | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/toxic_bolt.png" width="32" alt="Toxic Bolt"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/toxic_spores.png" width="32" alt="Toxic Spores"> | 2 Poison + 1 Mind + 1 Death |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Wind.png" width="56" alt="Wind"><br>**Rose of Gales** (Wind) | Launch blades of wind and summon a tornado. | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/wind_blade.png" width="32" alt="Wind Blade"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/tornado.png" width="32" alt="Tornado"> | 2 Wind + 1 Mind + 1 Aether |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Earth.png" width="56" alt="Earth"><br>**The Root That Won't Yield** (Earth) | Control space with roots, thorns, vines, and slowing totems. | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/entangling_roots.png" width="32" alt="Entangling Roots"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/slowness_totem.png" width="32" alt="Slowness Totem"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/thorns.png" width="32" alt="Thorns"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/vine_prison.png" width="32" alt="Vine Prison"> | 2 Earth + 1 Mind + 1 Life |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Life.png" width="56" alt="Life"><br>**The Book of the Last Pulse** (Life) | Heal, cleanse, and summon allies. | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/mend.png" width="32" alt="Mend"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/healing_aura.png" width="32" alt="Healing Aura"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/healing_totem.png" width="32" alt="Healing Totem"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/purify.png" width="32" alt="Purify"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/summon.png" width="32" alt="Summon"> | 2 Life + 1 Mind + 1 Light |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Void.png" width="56" alt="Void"><br>**On the Other Side of the Eye** (Void) | Spread corruption and open a void portal. | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/corruption_orb.png" width="32" alt="Corruption Orb"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/void_portal.png" width="32" alt="Void Portal"> | 2 Void + 1 Mind + 1 Shadow |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Shadow.png" width="56" alt="Shadow"><br>**The Sentence Without a Blade** (Shadow) | Mark enemies to make them more vulnerable. | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/UI/Custom/HudConcept/Spells/vulnerable_mark.png" width="32" alt="Vulnerable Mark"> | 2 Shadow + 1 Mind + 1 Void |

**First Codex** (`RuneCore_Grimoire`) still works in existing saves and contains all 25 spells. It has no crafting recipe by default.

## Runes: core, support and passive

- **Core runes (27)** grant active weapon abilities. Socket one core rune in a line at the **Ability Bench**, hold a weapon and cast with `Ability2` or `Ability3` (rebindable in Controls).
- **Support runes (11)** modify a compatible core ability: damage, mana cost, cooldown, area, duration, elemental riders and more. Up to two supports fit in a line with a core rune, and duplicate supports stack. They need compatible keywords (for example `Damage`, `Aoe`, `Duration`).
- **Passive runes (8)** grant flat combat bonuses while socketed in a support slot or carried in the **Rune Bag** (up to 8 distinct passives by default, configurable in `runecore-config.json`). Socketed passives take priority over bag passives; duplicates do not stack.
- All 46 runes are crafted at the **Workbench**; recipes and effects are in [Complete rune reference](https://github.com/cookieukw/RuneCore/blob/main/README.md#complete-rune-reference-46).

## Artifacts, World Runes and the Rune Altar

- **Artifacts (4):** right-click to activate each artifact's power (nova, ward, blink or void pulse); each has its own per-player cooldown.
- **World Runes (4):** place a **Rune Altar** and use it while holding a World Rune to perform a large ritual around the altar (damage/heal, freeze, storm chain or void pull). Each ritual consumes one World Rune and puts the altar on a short cooldown.
- **Refresh artifacts:** use the altar while holding an Artifact to clear its cooldown instead of spending a World Rune.
- Recipes and full effects are in [World magic](https://github.com/cookieukw/RuneCore/blob/main/README.md#world-magic-artifacts-world-runes-and-the-rune-altar).

### Rune gallery

<img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Aegis.svg" width="32" alt="Aegis"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Arcane.svg" width="32" alt="Arcane"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Battle.svg" width="32" alt="Battle"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Bulwark.svg" width="32" alt="Bulwark"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Executioner.svg" width="32" alt="Executioner"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Guardian.svg" width="32" alt="Guardian"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Piercing.svg" width="32" alt="Piercing"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Passive_Sorcery.svg" width="32" alt="Sorcery"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Accelerate.svg" width="32" alt="Accelerate"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Arc.svg" width="32" alt="Arc"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Aura.svg" width="32" alt="Aura"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Beast.svg" width="32" alt="Beast"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Bramble.svg" width="32" alt="Bramble"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Cascade.svg" width="32" alt="Cascade"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Channeling.svg" width="32" alt="Channeling"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Cinder.svg" width="32" alt="Cinder"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Cleanse.svg" width="32" alt="Cleanse"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Corruption.svg" width="32" alt="Corruption"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Efficiency.svg" width="32" alt="Efficiency"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Ember.svg" width="32" alt="Ember"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Empower.svg" width="32" alt="Empower"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Extended.svg" width="32" alt="Extended"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Frost.svg" width="32" alt="Frost"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Frostbite.svg" width="32" alt="Frostbite"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Glacier.svg" width="32" alt="Glacier"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Hex.svg" width="32" alt="Hex"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Inferno.svg" width="32" alt="Inferno"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Kindling.svg" width="32" alt="Kindling"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Lance.svg" width="32" alt="Lance"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Mire.svg" width="32" alt="Mire"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Nova.svg" width="32" alt="Nova"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Overload.svg" width="32" alt="Overload"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Rift.svg" width="32" alt="Rift"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Roots.svg" width="32" alt="Roots"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Sanctuary.svg" width="32" alt="Sanctuary"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Searing.svg" width="32" alt="Searing"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Shock.svg" width="32" alt="Shock"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Spores.svg" width="32" alt="Spores"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Storm.svg" width="32" alt="Storm"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Tempest.svg" width="32" alt="Tempest"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Venom.svg" width="32" alt="Venom"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Venomous.svg" width="32" alt="Venomous"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Vine.svg" width="32" alt="Vine"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Vital.svg" width="32" alt="Vital"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Ward.svg" width="32" alt="Ward"> <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/runes/RuneCore_Rune_Zephyr.svg" width="32" alt="Zephyr">

## Crafting stations, benches and the Rune Altar

| Station | Type / access | What it does / recipes |
| :--- | :--- | :--- |
| **Alchemy Bench** | Native Hytale station | Brews the potions from [Essences, loot and potion recipes](https://github.com/cookieukw/RuneCore/blob/main/README.md#essences-loot-and-potion-recipes) (bottle + essence + secondary material; 4s base). |
| **Workbench** (`Workbench` / `Workbench_Crafting`) | Native Hytale station | 9 themed grimoires (3s), 46 runes (2s), Arcane Staff (3s), 5 augments (2s), 4 artifacts + 4 world runes (2s), Enchanting Bench (4s) and Rune Altar (4s); no knowledge required. |
| **Ability Bench** | Native Hytale station | Sockets core, support and passive runes. |
| **Enchanting Bench** | Workbench (4s): 2 Metal + 2 Crystal + 2 Mind | Applies augments and upgrades the Arcane Staff. |
| **Rune Altar** | Workbench (4s): 2 Metal + 2 Crystal + 2 Earth | Consumes World Runes in rituals or refreshes an Artifact’s cooldown. |

## Arcane Staff and RuneAlchemy

Craft an Arcane Staff at the Workbench, then use augments at the Enchanting Bench to add or reroll bonuses and upgrade the staff up to Tier III. The Alchemy Bench also offers potions for healing, combat, movement, and utility.

### Artifacts

| Artifact | Cooldown | Effect | Recipe (`Workbench`) |
| :--- | :---: | :--- | :--- |
| Ember Heart | 8s | 6m ember nova: 10 fire damage + burn (5s) to enemies, +2 health to nearby allies | 2 Fire + 1 Blood + 1 Crystal |
| Frost Sigil | 10s | 5.5m frost ward: +5 health and resistance (6s) to allies; 4 damage + slow (4s) to enemies | 2 Ice + 1 Mind + 1 Crystal |
| Gale Feather | 7s | 10m wind-step blink along look direction with slow falling (3s) and wind VFX | 2 Wind + 1 Aether + 1 Crystal |
| Void Eye | 11s | 7m void pulse: 6 damage + `RuneCore_Corruption` (6s) + `RuneCore_Mark` (6s) to enemies | 2 Void + 1 Shadow + 1 Crystal |

### World Runes and Altar rituals

| World Rune | Altar ritual (8m / 10m storm chain) | Recipe (`Workbench`) |
| :--- | :--- | :--- |
| Ember World Rune | 14 damage + burn (6s) to enemies; allies heal 4 + regeneration (5s) | 2 Fire + 1 Chaos + 1 Crystal |
| Frost World Rune | 8 damage + freeze (2.5s) + slow (6s) to enemies; allies heal 4 + resistance (6s) | 2 Ice + 1 Aether + 1 Crystal |
| Storm World Rune | Arcs to up to 4 enemies within 10m: 8 damage + electric stun (2.5s); allies gain strength (5s) | 2 Lightning + 1 Wind + 1 Crystal |
| Void World Rune | Pulls and hits up to 14 enemies: 8 damage + corruption (6s); allies gain slow falling (4s) | 2 Void + 1 Shadow + 1 Crystal |

Use the placed altar while holding a World Rune. Each ritual consumes one rune and puts that altar on a 4-second cooldown. Use the altar while holding an Artifact to refresh its cooldown instead.

## Potions at the Alchemy Bench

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

![RuneCore potions](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/gallery/gallery_potions.png)

## Experimental HUD and inventory

The HUD shows a compass, health and mana, spell recharge, active effects, and a diamond hotbar. Creative mode has its own golden palette.

The RuneCore inventory includes equipment, pocket crafting, backpack and rune bag tabs, with drag-and-drop and an item details panel. Open it with `I` or `/rcinv`. `Tab` still opens the base game inventory. Switch between interfaces with `/rcui mod` or `/rcui base`.

![RuneCore HUD](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/hud.png)

![Experimental inventory](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/inventory.png)

### More in-game screenshots

![RuneCore in game 1](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/Hytale2026-12-25_21-03-02.png)

![RuneCore in game 2](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/Hytale2026-12-25_21-43-23.png)

![RuneCore in game 3](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/Hytale2026-12-25_21-43-27.png)

![RuneCore in game 4](https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/Hytale2026-12-25_21-43-34.png)

## Essential controls

| Key or command | Action |
| --- | --- |
| `G` | Open the spell selector |
| `[` / `]` | Cycle the selected spell |
| `R` | Cast with an essence or grimoire in hand |
| `I` | Open the RuneCore inventory |
| `Ability2` / `Ability3` | Use socketed weapon abilities |

## Installation

Requires **Hytale 0.9.0 pre-release (0.9.0-pre.2 or later)**. Place the RuneCore JAR in Hytale’s `Mods` folder, then launch the game and enter a world.

## Guides and credits

- [Full guide and screenshots](https://github.com/cookieukw/RuneCore/blob/main/README.md)
- [Player manual](https://github.com/cookieukw/RuneCore/blob/main/RuneCore_Manual.md)
- [Português (Brasil)](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md)

The experimental HUD and inventory were inspired by [DJ Ostrander’s Hytale UI concept on ArtStation](https://www.artstation.com/artwork/obK2dO). The interface is an adaptation and does not reuse assets from the original concept.

Licensed under [CC BY-NC 4.0](https://creativecommons.org/licenses/by-nc/4.0/).
