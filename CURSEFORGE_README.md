# RuneCore

<p align="center">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/logo/runecore-logo.png" alt="RuneCore" height="200">
</p>

_Read this in [Portuguese](https://github.com/cookieukw/RuneCore/blob/main/README-PTBR.md) · [Player manual](https://github.com/cookieukw/RuneCore/blob/main/RuneCore_Manual.md)_

Defeat creatures for elemental essences, then turn your loot into potions, grimoires and runes. RuneCore adds nine grimoires with 25 spells, 46 equippable runes, an upgradeable Arcane Staff and a Rune Altar for rituals.

**RuneCore 2.0.0 is in development.**

## Where to start

1. [Installation and requirements](https://github.com/cookieukw/RuneCore/blob/main/README.md#installation-and-requirements)
2. [How RuneCore works](https://github.com/cookieukw/RuneCore/blob/main/README.md#how-runecore-works)
3. [HUD, concept inventory and controls](https://github.com/cookieukw/RuneCore/blob/main/README.md#hud-concept-inventory-and-controls)
4. [Player guide: from your first spell to the altar](https://github.com/cookieukw/RuneCore/blob/main/README.md#player-guide-from-your-first-spell-to-the-altar)
5. [The 25 spells](https://github.com/cookieukw/RuneCore/blob/main/README.md#the-25-spells)
6. [46 runes: shape your spell](https://github.com/cookieukw/RuneCore/blob/main/README.md#46-runes-shape-your-spell)
7. [RuneAlchemy and Enchanting](https://github.com/cookieukw/RuneCore/blob/main/README.md#runealchemy-and-enchanting)
8. [World magic: artifacts, world runes and the Rune Altar](https://github.com/cookieukw/RuneCore/blob/main/README.md#world-magic-artifacts-world-runes-and-the-rune-altar)
9. [Essences, loot and potion recipes](https://github.com/cookieukw/RuneCore/blob/main/README.md#essences-loot-and-potion-recipes)
10. [Combat, attributes and status effects](https://github.com/cookieukw/RuneCore/blob/main/README.md#combat-attributes-and-status-effects)
11. [Under the hood: API, tools and build](https://github.com/cookieukw/RuneCore/blob/main/README.md#under-the-hood-api-tools-and-build)
12. [Visual identity and gallery](https://github.com/cookieukw/RuneCore/blob/main/README.md#visual-identity-and-gallery)

## Installation and requirements

Requires **Hytale 0.9.0 pre-release (0.9.0-pre.2 or later)**.

1. Put the RuneCore JAR in Hytale’s `Mods` folder.
2. Launch Hytale and enter a world.
3. Gather essences, then craft your first grimoire or rune at the Workbench.

---

## How RuneCore works

RuneCore is an elemental magic expansion for Hytale. You hunt creatures for **essences**, craft **potions, grimoires and runes** at the native stations, **absorb grimoires** to learn spells permanently and cast them with a key or mouse button. Runes shape your weapon abilities, artifacts and World Runes add large-scale magic, and the Arcane Staff grows through RuneAlchemy enchanting.

### The core loop

1. **Hunt for elemental essences** — 25% base drop chance from matching creatures.
2. **Craft at stations** — the native **Alchemy Bench** brews potions; the **Workbench** crafts themed grimoires, the 46 runes, the Arcane Staff, augments, artifacts, World Runes, the Enchanting Bench and the Rune Altar.
3. **Learn spells** — craft a themed grimoire, hold it and right-click to absorb it (or press `G` and use **Absorb grimoire**, or run `/grimoire absorb`). Absorbing permanently unlocks every spell in that grimoire and consumes the book.
4. **Select and cast** — choose a spell with `G` or `/grimoire select <spell>`; press `R` (or right-click with any non-grimoire item) to cast. Cycle unlocked spells with `[` and `]`. Spell costs are listed in mana and elemental essences; keep the needed essences in your inventory and enough mana.
5. **Socket runes** — at the **Ability Bench**, pair one core rune with up to two support runes per line. Core runes grant weapon abilities (`Ability2` / `Ability3`); support runes modify them; passive runes work socketed or from the Rune Bag.
6. **Grow stronger** — enchant the Arcane Staff, equip artifacts, perform World Rune rituals at the Rune Altar, and brew utility potions for the next hunt.

### Grimoires and spells

- **Absorb to learn:** with a grimoire in hand, right-click absorbs it and unlocks all of its spells. `G` opens the selector for the held grimoire and shows the **Absorb grimoire** button; `/grimoire absorb` does the same from chat.
- **Cast at any time:** after learning spells, you do not need to hold a grimoire. Select one with `G` (or `/grimoire select`, `/grimoire next`, `/grimoire prev`, `/switchspell`, `[` / `]`) and cast with `R` or right-click while holding any non-grimoire item or an empty hand.
- **Nine themed grimoires** cover 25 spells; the first selection is never automatic, so choose a spell before casting. The legacy **First Codex** (`RuneCore_Grimoire`) still contains all 25 spells in old saves.
- **Selector page:** `G` opens the in-game grimoire selector; `/grimoire list` or `/grimoire select` opens the same page. `/grimoire list --text` prints the list in chat, `/grimoire search <text>` filters, and `/grimoire current` shows your active spell.
- **Spell costs:** every cast consumes mana (from the mana bar) plus the elemental essence shown in the spell table, and starts its cooldown. Projectile spells can be aimed at open air; targeted spells need a valid enemy; self-targeted spells affect the caster.
- **Admin preview:** `/grimoire demo` (while holding a grimoire) cycles through that grimoire's spells for previews and screenshots with free, no-cooldown casts; `/grimoire demo stop` ends it without changing your saved selection.

### Runes: core, support and passive

- **Core runes (27)** grant active weapon abilities. Socket one core rune in a line at the **Ability Bench**, hold a weapon and cast with `Ability2` or `Ability3` (rebindable in Controls).
- **Support runes (11)** modify a compatible core ability: damage, mana cost, cooldown, area, duration, elemental riders and more. Up to two supports fit in a line with a core rune, and duplicate supports stack. They need compatible keywords (for example `Damage`, `Aoe`, `Duration`).
- **Passive runes (8)** grant flat combat bonuses while socketed in a support slot or carried in the **Rune Bag** (up to 8 distinct passives by default, configurable in `runecore-config.json`). Socketed passives take priority over bag passives; duplicates do not stack.
- All 46 runes are crafted at the **Workbench**; recipes and effects are in [Complete rune reference](https://github.com/cookieukw/RuneCore/blob/main/README.md#complete-rune-reference-46).

### Artifacts, World Runes and the Rune Altar

- **Artifacts (4):** right-click to activate each artifact's power (nova, ward, blink or void pulse); each has its own per-player cooldown.
- **World Runes (4):** place a **Rune Altar** and use it while holding a World Rune to perform a large ritual around the altar (damage/heal, freeze, storm chain or void pull). Each ritual consumes one World Rune and puts the altar on a short cooldown.
- **Refresh artifacts:** use the altar while holding an Artifact to clear its cooldown instead of spending a World Rune.
- Recipes and full effects are in [World magic](https://github.com/cookieukw/RuneCore/blob/main/README.md#world-magic-artifacts-world-runes-and-the-rune-altar).

### Arcane Staff, RuneAlchemy and Enchanting

The **Arcane Staff** is the enchantable equipment. Craft it at the Workbench, then use **augments** at the **Enchanting Bench** to add affixes, reroll affix types or values, and upgrade rank and tier up to Tier III. Equipment rolls follow `RuneCore_Pool_Arcane`; see [RuneAlchemy and Enchanting](https://github.com/cookieukw/RuneCore/blob/main/README.md#runealchemy-and-enchanting).

### Essences, potions and combat stats

- **20 elemental essences** drop from creatures (25% base) and fuel spells, runes, potions, grimoires and world magic. Time and Acid essences are crafted instead; see [Essences, loot and potion recipes](https://github.com/cookieukw/RuneCore/blob/main/README.md#essences-loot-and-potion-recipes).
- **Potions (26)** are brewed at the native **Alchemy Bench** and cover movement, combat, healing and utility effects.
- **Combat stats** (armor, magic resist, damage reduction, physical/magic/true damage, penetration, shield) and **status effects** (burn, poison, freeze, bleed, regeneration, etc.) drive the fights; see [Combat, attributes and status effects](https://github.com/cookieukw/RuneCore/blob/main/README.md#combat-attributes-and-status-effects).

---

## HUD, concept inventory and controls

RuneCore ships an optional custom interface: a concept HUD drawn with `CustomUIHud` and an experimental concept inventory page. On your first world join a popup asks whether to **Use RuneCore UI** or **Keep base Hytale UI**. Closing it with `ESC` keeps the current setting and asks again next time; you can switch at any time with `/rcui base`, `/rcui mod` or `/rcui status`.

### Custom HUD

- **Compass** at the top centre with cardinal/intercardinal labels and live map markers from the player's `WorldMapTracker` (spawn, home/respawn, death, other players and pins), using the game's native marker icons inside a ±90° window.
- **HP and mana bars** smoothed from the player's `EntityStatMap`.
- **Circular skill/spell gauge** on the left of the bars: shows the selected spell icon, its cooldown arc, or the sword + signature energy when no spell is selected (or the golden skin in Creative mode).
- **11-slot honeycomb hotbar**: slots `1–9` on top/bottom diamonds plus `Z` (utility) and `X` (tool); the active slot is highlighted and the hotbar dims after 15 s of inactivity while HP/MP remain visible.
- **Status effects panel** showing active buffs/debuffs with timers; `/hudstatus` previews it with all slots filled.
- **Creative skin**: in Creative mode the HUD switches to the golden variant.

The custom HUD is display-only; native keys still control movement, hotbar slots and menus. The native `Health`, `Mana`, `Compass`, `Abilities`, `Hotbar`, `InputBindings`, `Stamina` and `StatusIcons` components are hidden while the RuneCore HUD is active.

### Concept inventory

Open with `I` or `/rcinv` while RuneCore UI is enabled. It is an **experiment**: `TAB` still opens the common game inventory; rebind `RuneCore_OpenInventory` in Controls if you prefer another key.

- **Left column:** character preview, armor, utility slots, hotbar, and RuneCore combat attributes (HP, MP, stamina, armor, magic resist, damage reduction, shield, physical/magic damage).
- **Centre:** storage grid and hotbar diamonds; all grids use native `ItemGrid` drag-and-drop, plus click-to-select/move/swap, right-click quick transfer and double-click transfer.
- **Tabs:** **Pocket Crafting** (fieldcraft recipes with ingredient list and craft/x10/all), **Backpack** (unlocks with the backpack upgrade), **Rune Bag** (passive rune slots), **Memories** (locked until the Forgotten Temple).
- **Right panel:** item info for the hovered/selected item with icon, quantity, quality and durability.

### Controls and shortcuts

| Input | Action |
| :--- | :--- |
| **`R`** | Cast the selected spell (`RuneCore_CastSpell`). |
| **Right-click (non-grimoire item / empty hand)** | Cast the selected spell. |
| **Right-click (with a grimoire)** | Absorb the grimoire and permanently unlock its spells. |
| **`G`** | Open the grimoire selector (`RuneCore_OpenGrimoire`); while holding a grimoire it also offers **Absorb grimoire**. |
| **`[` / `]`** | Select the previous / next unlocked spell (`RuneCore_PrevSpell` / `RuneCore_NextSpell`). |
| **`I`** | Open/close the RuneCore concept inventory (`RuneCore_OpenInventory`). |
| **`Ability2` / `Ability3`** | Cast the weapon abilities socketed from core runes at the Ability Bench. |
| **Right-click with an Artifact** | Activate its power (per-player cooldown). |
| **Use Rune Altar with a World Rune / Artifact** | Perform the World Rune ritual / refresh the Artifact cooldown. |
| **`ESC`** | Close a RuneCore page (the UI choice popup keeps the current mode). |

All RuneCore keybinds appear in Hytale's **Controls** settings and can be rebound. Useful chat commands:

| Command | Purpose |
| :--- | :--- |
| `/rcui base` · `/rcui mod` · `/rcui status` | Switch/save between base Hytale UI and RuneCore UI, or show the current mode. |
| `/rcinv` | Toggle the concept inventory (alias `/inventoryconcept`). |
| `/grimoire list` · `/grimoire select <spell>` | Open the visual selector or select a spell directly. |
| `/grimoire absorb` | Absorb the held grimoire. |
| `/grimoire current` · `/grimoire next` · `/grimoire prev` | Inspect or cycle the active spell. |
| `/grimoire search <text>` · `/grimoire list --text` | Search/filter or list spells in chat. |
| `/switchspell` | Cycle to the next unlocked spell. |
| `/hudstatus` | Preview the status effects HUD panel. |
| `/grimoire demo` · `/grimoire demo stop` | Admin-only free-cast tour of the held grimoire for screenshots. |
| `/combatstats view` · `/combatstats set|add|reset ...` | Inspect or adjust combat stats (testing). |
| `/rune effect <id>` | Test a registered status effect. |

### UI screenshots

The screenshots below are reserved placeholder files in `docs/assets/screenshots/ui/`. Replace each placeholder with your own capture using the same filename and the documentation updates automatically.

| | |
| :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/hud.png" width="100%" alt="RuneCore HUD"><br>**RuneCore HUD**<br>In-game view: compass + markers, HP/MP bars, skill/spell circle, honeycomb hotbar and status panel. | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/ui-choice.png" width="100%" alt="First-join UI choice"><br>**First-join UI choice**<br>The welcome popup asking to use the RuneCore UI or keep the base Hytale UI. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/inventory.png" width="100%" alt="Concept inventory"><br>**Concept inventory**<br>Main inventory page: character preview, equipment, storage, hotbar, combat stats and item info. | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/inventory-crafting.png" width="100%" alt="Concept inventory — Pocket Crafting"><br>**Concept inventory — Pocket Crafting**<br>Pocket Crafting tab with recipe list, ingredients and craft buttons. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/inventory-runebag.png" width="100%" alt="Concept inventory — Rune Bag"><br>**Concept inventory — Rune Bag**<br>Rune Bag tab showing passive rune slots. | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/grimoire-selector.png" width="100%" alt="Grimoire selector"><br>**Grimoire selector**<br>Spell selector opened with G (or /grimoire list / select), including the Absorb grimoire button. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/status-effects.png" width="100%" alt="Status effect HUD panel"><br>**Status effect HUD panel**<br>HUD status effect panel with active buffs/debuffs and timers (or /hudstatus preview). | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/ui/creative-hud.png" width="100%" alt="Creative mode HUD"><br>**Creative mode HUD**<br>Golden creative skin of the RuneCore HUD. |

---

## Player guide: from your first spell to the altar

### 1. Gather elemental essences

Hunt creatures for the element you need. The base drop chance is **25%**; check the [loot table](https://github.com/cookieukw/RuneCore/blob/main/README.md#elemental-essences) for where to find each essence and how to craft Time and Acid.

### 2. Brew your first potions

At the **Alchemy Bench**, combine a Glass Bottle, elemental essence and a secondary ingredient. Try [Speed or Regeneration](https://github.com/cookieukw/RuneCore/blob/main/README.md#potions-at-the-alchemy-bench) before your next hunt.

### 3. Pick a themed grimoire

Craft a [themed grimoire](https://github.com/cookieukw/RuneCore/blob/main/README.md#nine-themed-grimoires) at the Workbench. Hold it and right-click to **absorb** it — or press `G` and click **Absorb grimoire**, or run `/grimoire absorb` — to permanently unlock all of its spells (the book is consumed). Fire gives you direct damage and a trap; Ice can freeze enemies; Life gives you healing and cleansing.

### 4. Build a rune line

At the **Ability Bench**, socket one core rune and up to two supports per line. Hold a weapon and cast with `Ability2` or `Ability3`. Try Ember or Frost with Empower for +35% damage on an ability with the `Damage` keyword. See [rune recipes and effects](https://github.com/cookieukw/RuneCore/blob/main/README.md#complete-rune-reference-46).

### 5. Choose and cast a spell

Press `G` (or use [`/grimoire list`](https://github.com/cookieukw/RuneCore/blob/main/README.md#spell-selector) / `/grimoire select`) to open the selector and pick an unlocked spell. Cast with `R` or right-click with any non-grimoire item, and cycle with `[` / `]` or `/switchspell`. Bring the required essences and leave enough mana for the cast.

### 6. Upgrade an Arcane Staff

Craft an [Arcane Staff](https://github.com/cookieukw/RuneCore/blob/main/README.md#enchantable-equipment) and take it to the Enchanting Bench. Use augments to change its affixes, improve their ranks or upgrade the staff to Tier III.

### 7. Awaken the Rune Altar

Place a **Rune Altar** and use it while holding a [World Rune](https://github.com/cookieukw/RuneCore/blob/main/README.md#world-runes-and-altar-rituals) to perform a ritual. Use it while holding an Artifact to refresh that Artifact’s cooldown.

---

## Crafting stations, benches and the Rune Altar

| Station | Type / access | What it does / recipes |
| :--- | :--- | :--- |
| **Alchemy Bench** | Native Hytale station | Brews the potions from [Essences, loot and potion recipes](https://github.com/cookieukw/RuneCore/blob/main/README.md#essences-loot-and-potion-recipes) (bottle + essence + secondary material; 4s base). |
| **Workbench** (`Workbench` / `Workbench_Crafting`) | Native Hytale station | 9 themed grimoires (3s), 46 runes (2s), Arcane Staff (3s), 5 augments (2s), 4 artifacts + 4 world runes (2s), Enchanting Bench (4s) and Rune Altar (4s); no knowledge required. |
| **Ability Bench** | Native Hytale station | Sockets core, support and passive runes. |
| **Enchanting Bench** | Workbench (4s): 2 Metal + 2 Crystal + 2 Mind | Applies augments and upgrades the Arcane Staff. |
| **Rune Altar** | Workbench (4s): 2 Metal + 2 Crystal + 2 Earth | Consumes World Runes in rituals or refreshes an Artifact’s cooldown. |
---

## The 25 spells

### Spell selector

You start with no spell selected. Craft a themed grimoire and **absorb** it — right-click while holding it, press `G` and click **Absorb grimoire**, or run `/grimoire absorb` — to permanently unlock all of its spells (the book is consumed). After absorbing, press `G` (or `/grimoire list` / `/grimoire select`) to open the in-game selector and pick any unlocked spell. The table below covers all 25 spells; casting consumes mana and the listed elemental essences. The in-game spell screenshots at the end of this section use the reserved files in `docs/assets/screenshots/spells/`.

All 25 spells have a **unique cast animation**: each cast (R, right-click, or demo) sends a distinct arm and hand gesture generated at `Common/Characters/Animations/RuneCore/FirstPerson/<spell>_FPS.blockyanim` through the `RuneCore_SpellFirstPerson` animation set (`PlayAnimation` packet; stock `Cast_Hurl_Charged` third-person fallback). Gestures start and end in the neutral pose so the hand returns to the held item; `SpellFirstPersonAnimations` starts the animation only after the cast is accepted.

| Icon | Spell | Grimoire | Cost | Cooldown | Effect |
| :---: | :--- | :--- | :--- | :---: | :--- |
| ![Fireball](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/fireball.png) | **Fireball** `fireball` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Fire.png" alt="The Dragon's Last Breath" height="28"> **Fire** | 20 mana + 1 Fire | 2.0s | Launches a dragon-head fireball projectile (custom model, launch sound, flame burst): fire damage 15 + burn (5s). |
| ![Toxic Bolt](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/toxic_bolt.png) | **Toxic Bolt** `toxic_bolt` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Poison.png" alt="The Putrid Hive" height="28"> **Poison** | 15 mana + 1 Poison | 1.5s | Launches a wasp-stinger toxic dart projectile (custom yellow/purple model, hiss/impact): damage 6 + real `Poison_T1` (7s). |
| ![Frost Bolt](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/frost_bolt.png) | **Frost Bolt** `frost_bolt` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Ice.png" alt="The Glass Winter" height="28"> **Ice** | 18 mana + 1 Ice | 1.75s | Launches a blue snow-comet frost bolt projectile (custom 3D model, snowflake core, trailing ice shards): ice damage 8 + freeze (1.5s) + chill (4s). |
| ![Mend](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/mend.png) | **Mend** `mend` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Life.png" alt="The Book of the Last Pulse" height="28"> **Life** | 20 mana + 1 Life | 3.0s | Self-targeted: instant heal + regeneration. |
| ![Entangling Roots](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/entangling_roots.png) | **Entangling Roots** `entangling_roots` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Earth.png" alt="The Root That Won't Yield" height="28"> **Earth** | 18 mana + 1 Earth | 3.0s | Roots the target in place for 5s with a real movement lock at up to **32m** range and grounded root-braid VFX (creak and snapping fibers). |
| ![Toxic Spores](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/toxic_spores.png) | **Toxic Spores** `toxic_spores` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Poison.png" alt="The Putrid Hive" height="28"> **Poison** | 18 mana + 1 Poison | 2.25s | Lingering spore blight DoT for 8s with a pulsing amber/green fungal cloud and crackles on damage ticks. |
| ![Lightning Shock](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/lightning_shock.png) | **Lightning Shock** `lightning_shock` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Lightning.png" alt="The Shattered Sky" height="28"> **Lightning** | 20 mana + 1 Lightning | 2.5s | Instant electric damage + electric stun (3s). |
| ![Ice Lance](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/ice_lance.png) | **Ice Lance** `ice_lance` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Ice.png" alt="The Glass Winter" height="28"> **Ice** | 18 mana + 1 Ice | 2.25s | Launches a long faceted ice-lance projectile (custom 3D crystal model with sweeping ice fins): ice damage 10 + freeze (3s) + chill (6s). |
| ![Wind Blade](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/wind_blade.png) | **Wind Blade** `wind_blade` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Wind.png" alt="Rose of Gales" height="28"> **Wind** | 15 mana + 1 Wind | 1.5s | Launches a layered turquoise crescent wind-blade projectile (custom 3D cutting crescent with bright crest): wind damage 8 + knockback + slow (6s). |
| ![Corruption Orb](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/corruption_orb.png) | **Corruption Orb** `corruption_orb` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Void.png" alt="On the Other Side of the Eye" height="28"> **Void** | 22 mana + 1 Void | 2.75s | Launches a void-eye corruption orb (custom 3D obsidian-framed eye with a luminous magenta pupil): damage 6 + real corruption DoT (8s) with periodic violet echoes. |
| ![Healing Aura](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/healing_aura.png) | **Healing Aura** `healing_aura` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Life.png" alt="The Book of the Last Pulse" height="28"> **Life** | 25 mana + 1 Life | 3.5s | Self-targeted: instant heal + breathing green/gold healing aura (10s) with pulsing rings and soft chime. |
| ![Vulnerable Mark](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/vulnerable_mark.png) | **Vulnerable Mark** `vulnerable_mark` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Shadow.png" alt="The Sentence Without a Blade" height="28"> **Shadow** | 16 mana + 1 Shadow | 3.0s | Marks the target to take increased physical and elemental damage (6s). |
| ![Healing Totem](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/healing_totem.png) | **Healing Totem** `healing_totem` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Life.png" alt="The Book of the Last Pulse" height="28"> **Life** | 25 mana + 1 Life | 5.0s | Deploys a persistent server-owned healing totem field for 10s: heals nearby allies every pulse with a turquoise/gold sanctuary and chime-like cues. |
| ![Slowness Totem](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/slowness_totem.png) | **Slowness Totem** `slowness_totem` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Earth.png" alt="The Root That Won't Yield" height="28"> **Earth** | 20 mana + 1 Earth | 4.5s | Deploys a persistent server-owned slowness totem field for 10s: slows enemies in a 5m area with low purple spectral mist/bubbles. |
| ![Chain Lightning](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/chain_lightning.png) | **Chain Lightning** `chain_lightning` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Lightning.png" alt="The Shattered Sky" height="28"> **Lightning** | 24 mana + 2 Lightning | 4.0s | Shocks the target and jumps to up to 2 nearby enemies (5m) with damage, stun and horizontal blue-violet arcs (always caster→primary) with distinct jump crackles; allies are skipped. |
| ![Frost Nova](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/frost_nova.png) | **Frost Nova** `frost_nova` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Ice.png" alt="The Glass Winter" height="28"> **Ice** | 22 mana + 1 Ice | 3.5s | Self-centred 5m nova: ice damage 6 + freeze (2s) + slow (5s), filtered to enemies only (allies skipped). |
| ![Purify](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/purify.png) | **Purify** `purify` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Life.png" alt="The Book of the Last Pulse" height="28"> **Life** | 20 mana + 1 Life | 4.0s | Self-targeted: cleanses harmful effects with dark ash dissolving into a clear ring, heals 4 and applies regeneration (5s). |
| ![Tornado](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/tornado.png) | **Tornado** `tornado` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Wind.png" alt="Rose of Gales" height="28"> **Wind** | 28 mana + 2 Wind | 5.0s | World-anchored 5.5m whirlwind for 5s: initial pull/damage, then periodic pull, damage and weakness; allies are skipped. |
| ![Blizzard](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/blizzard.png) | **Blizzard** `blizzard` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Ice.png" alt="The Glass Winter" height="28"> **Ice** | 30 mana + 2 Ice | 5.5s | 6.5m snowstorm for 6s: periodic ice damage, slow and freeze pulses on enemies only. |
| ![Thorns](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/thorns.png) | **Thorns** `thorns` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Earth.png" alt="The Root That Won't Yield" height="28"> **Earth** | 20 mana + 1 Earth | 4.5s | Self-targeted thorn aura for 10s: resistance, periodic damage/root to enemies in 4m and light self-heal. |
| ![Vine Prison](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/vine_prison.png) | **Vine Prison** `vine_prison` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Earth.png" alt="The Root That Won't Yield" height="28"> **Earth** | 24 mana + 2 Earth | 4.5s | Roots the target and nearby enemies in a 4.5m vine field for 4s with initial and periodic damage. |
| ![Fire Trap](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/fire_trap.png) | **Fire Trap** `fire_trap` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Fire.png" alt="The Dragon's Last Breath" height="28"> **Fire** | 22 mana + 1 Fire | 4.0s | Places an armed fire trap for 8s at the target position; the first enemy in 2.4m triggers a 4.5m blast with heavy damage and burn (6s). |
| ![Flamethrower](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/flamethrower.png) | **Flamethrower** `flamethrower` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Fire.png" alt="The Dragon's Last Breath" height="28"> **Fire** | 24 mana + 1 Fire | 4.5s | Self-targeted 3s channel: sweeps an 8.5m cone every 0.2s with fire particles, damage and short burn on enemies. |
| ![Summon](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/summon.png) | **Summon** `summon` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Life.png" alt="The Book of the Last Pulse" height="28"> **Life** | 30 mana + 1 Life | 10.0s | Self-targeted: rotates 2 distinct summoned allies per cast from `RuneCore_Summon_Wolf`, `Risen_Knight`, `RuneCore_Summon_Kweebec` and `Risen_Gunner`. They inherit Hytale's `Template_Summoned_Ally`: join the caster's flock, follow the owner, defend against whoever damages the owner, and do not attack friendly NPCs. |
| ![Void Portal](https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/spells/void_portal.png) | **Void Portal** `void_portal` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_Void.png" alt="On the Other Side of the Eye" height="28"> **Void** | 26 mana + 1 Void | 6.0s | Self-targeted: opens portal VFX and teleports the caster ~9m along the look direction with slow falling (3s). |

### Spell showcase (in-game screenshots)

Reserved screenshot slots for all 25 spells live in `docs/assets/screenshots/spells/<spell-id>.png`. These placeholder cards are replaced by real captures with the same filename.

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/fireball.png" width="100%" alt="Fireball"><br>**Fireball** `fireball` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/toxic_bolt.png" width="100%" alt="Toxic Bolt"><br>**Toxic Bolt** `toxic_bolt` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/frost_bolt.png" width="100%" alt="Frost Bolt"><br>**Frost Bolt** `frost_bolt` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/mend.png" width="100%" alt="Mend"><br>**Mend** `mend` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/entangling_roots.png" width="100%" alt="Entangling Roots"><br>**Entangling Roots** `entangling_roots` |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/toxic_spores.png" width="100%" alt="Toxic Spores"><br>**Toxic Spores** `toxic_spores` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/lightning_shock.png" width="100%" alt="Lightning Shock"><br>**Lightning Shock** `lightning_shock` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/ice_lance.png" width="100%" alt="Ice Lance"><br>**Ice Lance** `ice_lance` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/wind_blade.png" width="100%" alt="Wind Blade"><br>**Wind Blade** `wind_blade` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/corruption_orb.png" width="100%" alt="Corruption Orb"><br>**Corruption Orb** `corruption_orb` |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/healing_aura.png" width="100%" alt="Healing Aura"><br>**Healing Aura** `healing_aura` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/vulnerable_mark.png" width="100%" alt="Vulnerable Mark"><br>**Vulnerable Mark** `vulnerable_mark` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/healing_totem.png" width="100%" alt="Healing Totem"><br>**Healing Totem** `healing_totem` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/slowness_totem.png" width="100%" alt="Slowness Totem"><br>**Slowness Totem** `slowness_totem` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/chain_lightning.png" width="100%" alt="Chain Lightning"><br>**Chain Lightning** `chain_lightning` |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/frost_nova.png" width="100%" alt="Frost Nova"><br>**Frost Nova** `frost_nova` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/purify.png" width="100%" alt="Purify"><br>**Purify** `purify` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/tornado.png" width="100%" alt="Tornado"><br>**Tornado** `tornado` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/blizzard.png" width="100%" alt="Blizzard"><br>**Blizzard** `blizzard` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/thorns.png" width="100%" alt="Thorns"><br>**Thorns** `thorns` |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/vine_prison.png" width="100%" alt="Vine Prison"><br>**Vine Prison** `vine_prison` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/fire_trap.png" width="100%" alt="Fire Trap"><br>**Fire Trap** `fire_trap` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/flamethrower.png" width="100%" alt="Flamethrower"><br>**Flamethrower** `flamethrower` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/summon.png" width="100%" alt="Summon"><br>**Summon** `summon` | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/screenshots/spells/void_portal.png" width="100%" alt="Void Portal"><br>**Void Portal** `void_portal` |

### Nine themed grimoires

Each grimoire takes 3 seconds to craft at the Workbench. Pick the spell you want above, then use the recipe for its grimoire below.

| Themed grimoire | Item ID | Spells (in order) | Recipe (`Workbench`) |
| :--- | :--- | :--- | :--- |
| **The Dragon's Last Breath** (Fire) | `RuneCore_Grimoire_Fire` | `fireball`, `fire_trap`, `flamethrower` | 2 Fire + 1 Mind + 1 Chaos |
| **The Glass Winter** (Ice) | `RuneCore_Grimoire_Ice` | `frost_bolt`, `ice_lance`, `frost_nova`, `blizzard` | 2 Ice + 1 Mind + 1 Water |
| **The Shattered Sky** (Lightning) | `RuneCore_Grimoire_Lightning` | `lightning_shock`, `chain_lightning` | 2 Lightning + 1 Mind + 1 Crystal |
| **The Putrid Hive** (Poison) | `RuneCore_Grimoire_Poison` | `toxic_bolt`, `toxic_spores` | 2 Poison + 1 Mind + 1 Death |
| **Rose of Gales** (Wind) | `RuneCore_Grimoire_Wind` | `wind_blade`, `tornado` | 2 Wind + 1 Mind + 1 Aether |
| **The Root That Won't Yield** (Earth) | `RuneCore_Grimoire_Earth` | `entangling_roots`, `slowness_totem`, `thorns`, `vine_prison` | 2 Earth + 1 Mind + 1 Life |
| **The Book of the Last Pulse** (Life) | `RuneCore_Grimoire_Life` | `mend`, `healing_aura`, `healing_totem`, `purify`, `summon` | 2 Life + 1 Mind + 1 Light |
| **On the Other Side of the Eye** (Void) | `RuneCore_Grimoire_Void` | `corruption_orb`, `void_portal` | 2 Void + 1 Mind + 1 Shadow |
| **The Sentence Without a Blade** (Shadow) | `RuneCore_Grimoire_Shadow` | `vulnerable_mark` | 2 Shadow + 1 Mind + 1 Void |

**First Codex** (`RuneCore_Grimoire`) still works in existing saves and contains all 25 spells. It has no crafting recipe by default.

### Casting and shortcuts

- **Absorb a grimoire:** right-click while holding it, use **Absorb grimoire** in the `G` selector, or run `/grimoire absorb`. This consumes the book and permanently unlocks its spells.
- **Cast:** press `R` or right-click with any non-grimoire item (or an empty hand). A spell must be selected first.
- **Pick a spell:** press `G` (or `/grimoire list` / `/grimoire select`) to open the visual selector; `/grimoire select fireball` selects directly by ID or 1-based index.
- **Cycle:** `[` / `]`, `/grimoire prev` / `/grimoire next`, or `/switchspell` cycle unlocked spells; `/grimoire current` shows the active spell.
- **Browse in chat:** `/grimoire list --text`; `/grimoire search frost` filters.
- **Targeting:** most targeted spells need an enemy in range; projectiles can be fired into open air, and self-targeted spells affect the caster.
- **Costs:** casting spends mana and the elemental essences listed in the table above.
- **Admin preview:** `/grimoire demo` (while holding a grimoire) cycles through the book's spells for previews/screenshots; casts are free and ignore cooldowns. `/grimoire demo stop` ends it.

### Spell projectiles (3D models)
Six spells fire these custom projectiles.

| | | | | | |
| :---: | :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Fireball.png" height="72" alt="Fireball — dragon-head flame projectile"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Toxic_Bolt.png" height="72" alt="Toxic Bolt — yellow/purple wasp-stinger dart"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Frost_Bolt.png" height="72" alt="Frost Bolt — blue snow comet"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Ice_Lance.png" height="72" alt="Ice Lance — long faceted ice lance"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Wind_Blade.png" height="72" alt="Wind Blade — turquoise cutting crescent"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/projectiles/RuneCore_Corruption_Orb.png" height="72" alt="Corruption Orb — void eye with magenta pupil"> |
| **Fireball** | **Toxic Bolt** | **Frost Bolt** | **Ice Lance** | **Wind Blade** | **Corruption Orb** |

---

## 46 runes: shape your spell

Core runes grant abilities, support runes modify compatible abilities, and passive runes grant bonuses. Duplicate supports stack. Passive runes work in support slots or in the Rune Bag (up to eight distinct passives by default); socketed passives take priority.

### Rune icons and source art

These 46 PNGs are the inventory icons used by the rune items in-game. Check the reference below for recipes and effects.

**Core runes (27):**

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| ![Ember (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ember.png) | ![Venom (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Venom.png) | ![Vital (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vital.png) | ![Frost (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Frost.png) | ![Storm (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Storm.png) |
| **Ember (Core)** | **Venom (Core)** | **Vital (Core)** | **Frost (Core)** | **Storm (Core)** |
| ![Ward (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ward.png) | ![Tempest (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Tempest.png) | ![Glacier (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Glacier.png) | ![Bramble (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Bramble.png) | ![Vine (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vine.png) |
| **Ward (Core)** | **Tempest (Core)** | **Glacier (Core)** | **Bramble (Core)** | **Vine (Core)** |
| ![Cinder (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Cinder.png) | ![Inferno (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Inferno.png) | ![Beast (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Beast.png) | ![Rift (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Rift.png) | ![Roots (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Roots.png) |
| **Cinder (Core)** | **Inferno (Core)** | **Beast (Core)** | **Rift (Core)** | **Roots (Core)** |
| ![Spores (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Spores.png) | ![Shock (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Shock.png) | ![Lance (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Lance.png) | ![Zephyr (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Zephyr.png) | ![Corruption (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Corruption.png) |
| **Spores (Core)** | **Shock (Core)** | **Lance (Core)** | **Zephyr (Core)** | **Corruption (Core)** |
| ![Aura (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Aura.png) | ![Hex (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Hex.png) | ![Sanctuary (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Sanctuary.png) | ![Mire (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Mire.png) | ![Arc (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Arc.png) |
| **Aura (Core)** | **Hex (Core)** | **Sanctuary (Core)** | **Mire (Core)** | **Arc (Core)** |
| ![Nova (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Nova.png) | ![Cleanse (Core)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Cleanse.png) |  |  |  |
| **Nova (Core)** | **Cleanse (Core)** |  |  |  |

**Support runes (11):**

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| ![Empower (Support)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Empower.png) | ![Efficiency (Support)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Efficiency.png) | ![Kindling (Support)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Kindling.png) | ![Extended (Support)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Extended.png) | ![Frostbite (Support)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Frostbite.png) |
| **Empower (Support)** | **Efficiency (Support)** | **Kindling (Support)** | **Extended (Support)** | **Frostbite (Support)** |
| ![Overload (Support)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Overload.png) | ![Accelerate (Support)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Accelerate.png) | ![Cascade (Support)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Cascade.png) | ![Venomous (Support)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Venomous.png) | ![Searing (Support)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Searing.png) |
| **Overload (Support)** | **Accelerate (Support)** | **Cascade (Support)** | **Venomous (Support)** | **Searing (Support)** |
| ![Channeling (Support)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Channeling.png) |  |  |  |  |
| **Channeling (Support)** |  |  |  |  |

**Passive runes (8):**

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| ![Arcane (Passive)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Arcane.png) | ![Guardian (Passive)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Guardian.png) | ![Battle (Passive)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Battle.png) | ![Aegis (Passive)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Aegis.png) | ![Piercing (Passive)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Piercing.png) |
| **Arcane (Passive)** | **Guardian (Passive)** | **Battle (Passive)** | **Aegis (Passive)** | **Piercing (Passive)** |
| ![Bulwark (Passive)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Bulwark.png) | ![Sorcery (Passive)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Sorcery.png) | ![Executioner (Passive)](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Executioner.png) |  |  |
| **Bulwark (Passive)** | **Sorcery (Passive)** | **Executioner (Passive)** |  |  |

### Complete rune reference (46)

| Icon | Rune | Type | Effect | Recipe (`Workbench`) |
| :---: | :--- | :---: | :--- | :--- |
| ![Ember](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ember.png) | **Ember** (`RuneCore_Rune_Ember`) | Core | 25 mana, 3s cooldown; fire damage + burn (6s) | 2 Fire + 1 Crystal |
| ![Venom](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Venom.png) | **Venom** (`RuneCore_Rune_Venom`) | Core | 25 mana, 4s cooldown; poison + decay (8s) | 2 Poison + 1 Crystal |
| ![Vital](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vital.png) | **Vital** (`RuneCore_Rune_Vital`) | Core | 30 mana, 8s cooldown; instant heal + regeneration on caster | 2 Life + 1 Crystal |
| ![Frost](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Frost.png) | **Frost** (`RuneCore_Rune_Frost`) | Core | 25 mana, 4s cooldown; ice damage + slow + brief freeze | 2 Water + 1 Ice |
| ![Storm](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Storm.png) | **Storm** (`RuneCore_Rune_Storm`) | Core | 30 mana, 4.5s cooldown; damage + weakness + blinding flash | 2 Lightning + 1 Crystal |
| ![Ward](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Ward.png) | **Ward** (`RuneCore_Rune_Ward`) | Core | 30 mana, 10s cooldown; resistance + fire resistance on caster | 2 Metal + 1 Aether |
| ![Empower](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Empower.png) | **Empower** (`RuneCore_Rune_Empower`) | Support | +35% damage (requires `Damage` keyword) | 1 Mind + 1 Chaos |
| ![Efficiency](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Efficiency.png) | **Efficiency** (`RuneCore_Rune_Efficiency`) | Support | -25% mana cost (requires `Damage`) | 1 Time + 1 Crystal |
| ![Kindling](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Kindling.png) | **Kindling** (`RuneCore_Rune_Kindling`) | Support | Applies `Burn` to Fire abilities (requires `Fire`) | 1 Fire + 1 Mind |
| ![Extended](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Extended.png) | **Extended** (`RuneCore_Rune_Extended`) | Support | +50% duration (requires `Duration`) | 1 Time + 1 Aether |
| ![Frostbite](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Frostbite.png) | **Frostbite** (`RuneCore_Rune_Frostbite`) | Support | Water abilities also apply `Frozen` (requires `Water`) | 1 Water + 1 Ice + 1 Mind |
| ![Overload](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Overload.png) | **Overload** (`RuneCore_Rune_Overload`) | Support | +50% damage and +35% cost (requires `Elemental`) | 2 Chaos + 1 Lightning |
| ![Accelerate](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Accelerate.png) | **Accelerate** (`RuneCore_Rune_Accelerate`) | Support | -30% cooldown (requires `Elemental`) | 1 Time + 1 Wind |
| ![Arcane](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Arcane.png) | **Arcane** (`RuneCore_Passive_Arcane`) | Passive | +10 magic damage | 2 Mind + 1 Aether |
| ![Guardian](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Guardian.png) | **Guardian** (`RuneCore_Passive_Guardian`) | Passive | +8 armor and +4 magic resist | 2 Earth + 1 Metal |
| ![Battle](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Battle.png) | **Battle** (`RuneCore_Passive_Battle`) | Passive | +6 physical damage | 2 Blood + 1 Earth |
| ![Aegis](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Aegis.png) | **Aegis** (`RuneCore_Passive_Aegis`) | Passive | +5% damage reduction | 2 Metal + 1 Crystal |
| ![Piercing](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Piercing.png) | **Piercing** (`RuneCore_Passive_Piercing`) | Passive | +8 armor penetration | 2 Crystal + 1 Blood |
| ![Tempest](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Tempest.png) | **Tempest** (`RuneCore_Rune_Tempest`) | Core | 35 mana, 5s cooldown; casts `rune_tornado` (tornado field) | 2 Wind + 1 Crystal |
| ![Glacier](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Glacier.png) | **Glacier** (`RuneCore_Rune_Glacier`) | Core | 35 mana, 6s cooldown; casts `rune_blizzard` (blizzard field) | 2 Ice + 1 Water |
| ![Bramble](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Bramble.png) | **Bramble** (`RuneCore_Rune_Bramble`) | Core | 28 mana, 4.5s cooldown; casts `rune_thorns` (self thorn aura) | 2 Earth + 1 Life |
| ![Vine](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Vine.png) | **Vine** (`RuneCore_Rune_Vine`) | Core | 30 mana, 4.5s cooldown; casts `rune_vine_prison` (vine root field) | 2 Earth + 1 Poison |
| ![Cinder](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Cinder.png) | **Cinder** (`RuneCore_Rune_Cinder`) | Core | 28 mana, 4s cooldown; casts `rune_fire_trap` (armed trap) | 2 Fire + 1 Earth |
| ![Inferno](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Inferno.png) | **Inferno** (`RuneCore_Rune_Inferno`) | Core | 30 mana, 4.5s cooldown; casts `rune_flamethrower` (cone channel) | 2 Fire + 1 Chaos |
| ![Beast](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Beast.png) | **Beast** (`RuneCore_Rune_Beast`) | Core | 35 mana, 10s cooldown; casts `rune_summon` (two owned familiars) | 2 Life + 1 Blood |
| ![Rift](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Rift.png) | **Rift** (`RuneCore_Rune_Rift`) | Core | 32 mana, 6s cooldown; casts `rune_void_portal` (void blink + portal VFX) | 2 Void + 1 Aether |
| ![Cascade](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Cascade.png) | **Cascade** (`RuneCore_Rune_Cascade`) | Support | +25% `AoeScale` (requires `Aoe`) | 1 Wind + 1 Mind |
| ![Venomous](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Venomous.png) | **Venomous** (`RuneCore_Rune_Venomous`) | Support | Poison abilities also apply `Poison_T1` (requires `Poison`) | 1 Poison + 1 Mind |
| ![Searing](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Searing.png) | **Searing** (`RuneCore_Rune_Searing`) | Support | Fire abilities also apply `Flame_Staff_Burn` (requires `Fire`) | 1 Fire + 1 Mind |
| ![Channeling](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Support/RuneCore_Rune_Channeling.png) | **Channeling** (`RuneCore_Rune_Channeling`) | Support | -20% mana cost (requires `Duration`) | 1 Time + 1 Mind |
| ![Bulwark](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Bulwark.png) | **Bulwark** (`RuneCore_Passive_Bulwark`) | Passive | +4 armor and +3% damage reduction | 2 Metal + 1 Earth |
| ![Sorcery](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Sorcery.png) | **Sorcery** (`RuneCore_Passive_Sorcery`) | Passive | +8 magic penetration | 2 Mind + 1 Crystal |
| ![Executioner](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Passives/RuneCore_Passive_Executioner.png) | **Executioner** (`RuneCore_Passive_Executioner`) | Passive | +5 true damage | 2 Blood + 1 Crystal |
| ![Roots](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Roots.png) | **Roots** (`RuneCore_Rune_Roots`) | Core | 24 mana, 4s cooldown; casts `rune_entangling_roots` (root 5s) | 2 Earth + 1 Poison |
| ![Spores](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Spores.png) | **Spores** (`RuneCore_Rune_Spores`) | Core | 24 mana, 3s cooldown; casts `rune_toxic_spores` (blight 8s) | 2 Poison + 1 Mind |
| ![Shock](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Shock.png) | **Shock** (`RuneCore_Rune_Shock`) | Core | 26 mana, 3.5s cooldown; casts `rune_lightning_shock` (stun 3s) | 2 Lightning + 1 Wind |
| ![Lance](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Lance.png) | **Lance** (`RuneCore_Rune_Lance`) | Core | 24 mana, 3s cooldown; casts `rune_ice_lance` (projectile) | 2 Ice + 1 Metal |
| ![Zephyr](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Zephyr.png) | **Zephyr** (`RuneCore_Rune_Zephyr`) | Core | 20 mana, 2s cooldown; casts `rune_wind_blade` (projectile) | 2 Wind + 1 Crystal |
| ![Corruption](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Corruption.png) | **Corruption** (`RuneCore_Rune_Corruption`) | Core | 28 mana, 3.5s cooldown; casts `rune_corruption_orb` (projectile) | 2 Void + 1 Shadow |
| ![Aura](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Aura.png) | **Aura** (`RuneCore_Rune_Aura`) | Core | 30 mana, 4.5s cooldown; casts `rune_healing_aura` (heal + aura 10s) | 2 Life + 1 Crystal |
| ![Hex](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Hex.png) | **Hex** (`RuneCore_Rune_Hex`) | Core | 22 mana, 4s cooldown; casts `rune_vulnerable_mark` (mark 6s) | 2 Shadow + 1 Mind |
| ![Sanctuary](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Sanctuary.png) | **Sanctuary** (`RuneCore_Rune_Sanctuary`) | Core | 30 mana, 6s cooldown; casts `rune_healing_totem` (native totem) | 2 Life + 1 Earth |
| ![Mire](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Mire.png) | **Mire** (`RuneCore_Rune_Mire`) | Core | 26 mana, 5.5s cooldown; casts `rune_slowness_totem` (native totem) | 2 Earth + 1 Water |
| ![Arc](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Arc.png) | **Arc** (`RuneCore_Rune_Arc`) | Core | 32 mana, 5s cooldown; casts `rune_chain_lightning` (chain jump) | 2 Lightning + 1 Chaos |
| ![Nova](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Nova.png) | **Nova** (`RuneCore_Rune_Nova`) | Core | 28 mana, 4.5s cooldown; casts `rune_frost_nova` (5m nova) | 2 Ice + 1 Water |
| ![Cleanse](https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Runes/Core/RuneCore_Rune_Cleanse.png) | **Cleanse** (`RuneCore_Rune_Cleanse`) | Core | 24 mana, 5s cooldown; casts `rune_purify` (cleanse + regen 5s) | 2 Life + 1 Aether |

---

## RuneAlchemy and Enchanting

Use the Enchanting Bench to customize your Arcane Staff. See the [RuneAlchemy reference](https://github.com/cookieukw/RuneCore/blob/main/docs/RUNEALCHEMY.md) for full itemization details.

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/RuneAlchemy/RuneCore_Weapon_Arcane_Staff.png" height="48" alt="Arcane Staff"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/RuneAlchemy/RuneCore_Augment_AddAffix.png" height="48" alt="Add Affix Augment"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/RuneAlchemy/RuneCore_Augment_RerollAffix.png" height="48" alt="Reroll Affix Augment"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/RuneAlchemy/RuneCore_Augment_RerollValues.png" height="48" alt="Reroll Affix Values Augment"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/RuneAlchemy/RuneCore_Augment_UpgradeRank.png" height="48" alt="Upgrade Affix Rank Augment"> |
| **Arcane Staff** | **Add Affix Augment** | **Reroll Affix Augment** | **Reroll Affix Values Augment** | **Upgrade Affix Rank Augment** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/RuneAlchemy/RuneCore_Augment_UpgradeTier.png" height="48" alt="Upgrade Item Tier Augment"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/RuneAlchemy/RuneCore_Enchanting_Bench.png" height="48" alt="Enchanting Bench"> |  |  |  |
| **Upgrade Item Tier Augment** | **Enchanting Bench** |  |  |  |

### Enchantable equipment

| Item | Item ID | Recipe (`Workbench`, 3s) |
| :--- | :--- | :--- |
| **Arcane Staff** | `RuneCore_Weapon_Arcane_Staff` | 3 Mind + 2 Crystal + 2 Cobalt Bar |

A newly crafted staff starts at Tier I with one random affix. Upgrade it to unlock more slots and durability.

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

The Arcane Staff can roll Arcane, Elemental, Warding, Spellward, Focus and Vitality. Ember and Flameward belong to the legacy pool and do not roll on the staff.

### Augments

| Item | Native action | Recipe (`Workbench`) |
| :--- | :--- | :--- |
| `RuneCore_Augment_AddAffix` | `AddAffix` — adds a random affix from the pool | 2 Mind + 1 Crystal + 1 Chaos |
| `RuneCore_Augment_RerollAffix` | `RerollAffix` — replaces an affix with another of the same category | 2 Chaos + 1 Time + 1 Crystal |
| `RuneCore_Augment_RerollValues` | `RerollAffixValues` — rerolls all affix values | 2 Time + 1 Crystal + 1 Aether |
| `RuneCore_Augment_UpgradeRank` | `UpgradeAffixRank` — upgrades an affix to the next rank | 2 Aether + 1 Mind + 1 Crystal |
| `RuneCore_Augment_UpgradeTier` | `UpgradeItemTier` — moves the item to the next tier | 2 Metal + 1 Aether + 1 Crystal |

Each augment takes 2 seconds to craft at the Workbench. Place the Enchanting Bench, open it and select the staff and augment to see the available changes and material costs.

---

## World magic: artifacts, world runes and the Rune Altar

Right-click with an Artifact to activate its power. Each Artifact has its own cooldown per player.

| | | | | |
| :---: | :---: | :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/WorldMagic/RuneCore_Artifact_EmberHeart.png" height="48" alt="Ember Heart"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/WorldMagic/RuneCore_Artifact_FrostSigil.png" height="48" alt="Frost Sigil"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/WorldMagic/RuneCore_Artifact_GaleFeather.png" height="48" alt="Gale Feather"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/WorldMagic/RuneCore_Artifact_VoidEye.png" height="48" alt="Void Eye"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/WorldMagic/RuneCore_WorldRune_Ember.png" height="48" alt="Ember World Rune"> |
| **Ember Heart** | **Frost Sigil** | **Gale Feather** | **Void Eye** | **Ember World Rune** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/WorldMagic/RuneCore_WorldRune_Frost.png" height="48" alt="Frost World Rune"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/WorldMagic/RuneCore_WorldRune_Storm.png" height="48" alt="Storm World Rune"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/WorldMagic/RuneCore_WorldRune_Void.png" height="48" alt="Void World Rune"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/WorldMagic/RuneCore_RuneAltar.png" height="48" alt="Rune Altar"> |  |
| **Frost World Rune** | **Storm World Rune** | **Void World Rune** | **Rune Altar** |  |

### Artifacts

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

Use the placed altar while holding a World Rune. Each ritual consumes one rune and puts that altar on a 4-second cooldown. Use the altar while holding an Artifact to refresh its cooldown instead.

---

## Essences, loot and potion recipes

### Elemental essences

Creatures drop elemental essences when defeated by a player (default base drop rate: **25%**).

| Icon | Essence | Source Mobs |
| :---: | :--- | :--- |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Fire_Essence.png" height="32"> | **Fire** | Emberwulf, Fire Dragon, Magma/Flame creatures |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Earth_Essence.png" height="32"> | **Earth** | Trork, Earth Golem, Bison, Tortoise, Molerat |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Wind_Essence.png" height="32"> | **Wind** | Birds (Hawk, Owl, Crow, etc.), Feran Windwalker |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Water_Essence.png" height="32"> | **Water** | Fish (Shark, Piranha, etc.), Crab, Frog, Whale |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Ice_Essence.png" height="32"> | **Ice** | Polar Bear, Frost Dragon, Yeti, Frost Skeleton |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Lightning_Essence.png" height="32"> | **Lightning** | Thunder Golem, Thunder Spirit, Living Spark |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Light_Essence.png" height="32"> | **Light** | Spirit Root, Christmas Kweebec |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Shadow_Essence.png" height="32"> | **Shadow** | Shadow Knight, Wraith, Skrill |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Life_Essence.png" height="32"> | **Life** | Animals (Cow, Pig, Sheep, Deer), Kweebec |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Death_Essence.png" height="32"> | **Death** | Skeleton, Zombie, Ghoul |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Mind_Essence.png" height="32"> | **Mind** | Slothian, Outlander Sorcerer |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Blood_Essence.png" height="32"> | **Blood** | Bat, Mosquito |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Chaos_Essence.png" height="32"> | **Chaos** | Outlander Berserker, Trork Chieftain |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Aether_Essence.png" height="32"> | **Aether** | Ember Spirit |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Void_Essence.png" height="32"> | **Void** | Void-corrupted creatures |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Metal_Essence.png" height="32"> | **Metal** | Firesteel Golem, Tank, Turret |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Crystal_Essence.png" height="32"> | **Crystal** | Crystal Golem, Scarak |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/Essences/Ingredient_Poison_Essence.png" height="32"> | **Poison** | Snake, Spider, Scorpion |

**Craft-only essences (Workbench):** Time = 1 Aether + 1 Mind + 1 Crystal. Acid = 1 Poison + 1 Water.

### Potions at the Alchemy Bench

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

---

## Combat, attributes and status effects

Armor reduces physical damage, and magic resistance reduces magic damage. True damage bypasses both but can be absorbed by shields. Against heavily armored golems and Scaraks, try magic damage. Against spirits with high magic resistance, try a physical weapon.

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

### Creature Defenses by Family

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

### Status effects

Haste and Mining Fatigue affect damage dealt to blocks per hit. Strength and Weakness affect outgoing physical and projectile damage. See the [status effects guide](https://github.com/cookieukw/RuneCore/blob/main/docs/STATUS_EFFECTS.md) for the full reference.

| Icon | Effect ID | Native Visual | Description |
| :---: | :--- | :--- | :--- |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/speed.png" height="32"> | `speed` | Speed | Movement speed boost. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/slowness.png" height="32"> | `slowness` | Slowness | Reduces movement speed. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/haste.png" height="32"> | `haste` | Haste | Mining damage per hit +50%; attack speed unchanged. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/mining_fatigue.png" height="32"> | `mining_fatigue`| Mining_Fatigue | Mining damage per hit -70%; attack speed unchanged. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/jump_boost.png" height="32"> | `jump_boost` | Jump_Boost | Increases jump height. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/high_jump.png" height="32"> | `high_jump` | High_Jump | Significantly increases jump height. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/slow_falling.png" height="32"> | `slow_falling` | Slow_Falling | Decreases fall velocity. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/levitation.png" height="32"> | `levitation` | Levitation | Causes upward float. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/regeneration.png" height="32"> | `regeneration` | Regeneration | Heals 1 HP every 50 ticks. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/poison.png" height="32"> | `poison` | Poison | Deals 1 HP damage every 25 ticks. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/decay.png" height="32"> | `decay` | Decay | Deals 1 HP damage every 40 ticks. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/darkness.png" height="32"> | `darkness` | Darkness | Reduces vision range/brightness. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/electrified.png" height="32"> | `electrified` | Electrified | Periodic electric damage and visual particles. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/burn.png" height="32"> | `burn` | Burn | Deals 1 HP damage every 20 ticks. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/nausea.png" height="32"> | `nausea` | Nausea | Applies screen rotation effect. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/bleeding.png" height="32"> | `bleeding` | Bleeding | Deals 1 HP damage every 20 ticks + blood particles. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/frozen.png" height="32"> | `frozen` | Frozen | Prevents movement for duration. |
| | `instant_health`| (none) | Instant heal (`4.0 * power`). |
| | `instant_damage`| InstantDamage | Instant damage (`6.0 * power`). |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/invisibility.png" height="32"> | `invisibility` | Invisibility | Conceals entity visual model. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/blindness.png" height="32"> | `blindness` | Blindness | Restricts camera vision overlay. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/night_vision.png" height="32"> | `night_vision` | NightVision | Applies night vision visual light. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/fire_resistance.png" height="32"> | `fire_resistance`| FireResistance | Prevents fire damage. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/strength.png" height="32"> | `strength` | Strength | Outgoing Physical/Projectile damage +20%; does not change max health. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/weakness.png" height="32"> | `weakness` | Weakness | Outgoing Physical/Projectile damage -20%; does not change max health. |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/128x/resistance.png" height="32"> | `resistance` | Resistance | Native 20% resistance to Physical/Projectile/Elemental/Environmental damage; does not change max health. |

### In-game effect showcase

<details>
<summary><strong>Open the in-game screenshot gallery</strong></summary>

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
<p>Lights the area around the target.</p>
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

---

## Under the hood: API, tools and build

- **Server operators:** [Commands and source builds](https://github.com/cookieukw/RuneCore/blob/main/docs/API_REFERENCE.md#29-server-commands-build-and-asset-tools), including the admin grimoire demo.
- **Mod authors:** [API guide](https://github.com/cookieukw/RuneCore/blob/main/API_USAGE.md), [API reference](https://github.com/cookieukw/RuneCore/blob/main/docs/API_REFERENCE.md) and [element reference](https://github.com/cookieukw/RuneCore/blob/main/docs/ELEMENTS.md).

---

## Visual identity and gallery

<p align="center">
  <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/docs/assets/banner.png" alt="RuneCore Banner" width="100%">
</p>

### Gallery contact sheets

| Essences (20) | Potions (26) | Grimoires (9) |
| :---: | :---: | :---: |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/gallery/gallery_essences.png" height="120" alt="Essence gallery"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/gallery/gallery_potions.png" height="120" alt="Potion gallery"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/gallery/gallery_grimoires.png" height="120" alt="Grimoire gallery"> |
| **3D projectiles (6)** | **RuneAlchemy (7)** | **World magic (9)** |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/gallery/gallery_projectiles.png" height="120" alt="Projectile gallery"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/RuneAlchemy/RuneCore_Enchanting_Bench.png" height="64" alt="RuneAlchemy icon"> | <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/src/main/resources/Common/Icons/Items/RuneCore/WorldMagic/RuneCore_RuneAltar.png" height="64" alt="World magic icon"> |

| **Spells (25)** | | |
| <img src="https://raw.githubusercontent.com/cookieukw/RuneCore/main/icons/gallery/gallery_spells.png" height="120" alt="Spell gallery"> | | |

---

## UI concept and art attribution

The RuneCore HUD and custom inventory UI are based on the concept artwork by **DJ Ostrander**
([ArtStation — artwork obK2dO](https://www.artstation.com/artwork/obK2dO)). The UI is **not a 100%
pixel-identical copy**: we followed the visual concepts and the art-direction notes the artist
shared in the reference (palette, chamfered shapes, compass bar, honeycomb hotbar and side
navigation) and adapted them to Hytale's UI system.

**Every asset in RuneCore was made from scratch** — textures, icons, silhouettes, panels and glows
are generated procedurally or drawn/rendered by the project (see `scripts/generate_hud_concept_ui_assets.py`
and `scripts/generate_inventory_concept.py`), with **no cropping, tracing, collage or reuse of pixels**
from the reference artwork or any other image. Credit for the original concept and its design notes
belongs to DJ Ostrander (artwork linked above).

---

## License

Licensed under [Creative Commons Attribution-NonCommercial 4.0 International (CC BY-NC 4.0)](https://creativecommons.org/licenses/by-nc/4.0/).
Icons located under `/icons` follow the same license terms.
