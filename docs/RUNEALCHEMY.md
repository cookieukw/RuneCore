# RuneAlchemy — Enchanting and Itemization

> **Requires:** Hytale **0.9.0-pre.2** or newer (pre-release) and Java 27.
> RuneCore uses Hytale's native **Itemization** system: item tiers, affix categories and slots, pools, gear sets, 9 equipment pieces, 5 augments and the Enchanting Bench.

Definitions live under `Server/Itemization/`; items live under `Server/Item/Items/Custom/Itemization/`.

---

## 1. Enchantable equipment

Pieces inherit native Hytale models through `Parent`, while adding their own name, recipe, gear set and Itemization config.

### Arcane set (`RuneCore_Set_Arcane`)
Uses the silk armor visuals (`Armor_Cloth_Silk_*`).

| Item | Item id | Recipe (`Workbench`) |
| :--- | :--- | :--- |
| Arcane Hood | `RuneCore_Armor_Arcane_Head` | 2 Mind + 1 Crystal + 3 Bolt of Silk |
| Arcane Robe | `RuneCore_Armor_Arcane_Chest` | 3 Mind + 2 Crystal + 6 Bolt of Silk |
| Arcane Gloves | `RuneCore_Armor_Arcane_Hands` | 2 Mind + 1 Crystal + 2 Bolt of Silk |
| Arcane Leggings | `RuneCore_Armor_Arcane_Legs` | 3 Mind + 1 Crystal + 4 Bolt of Silk |

### Ember set (`RuneCore_Set_Ember`)
Uses the cindercloth armor visuals (`Armor_Cloth_Cindercloth_*`).

| Item | Item id | Recipe (`Workbench`) |
| :--- | :--- | :--- |
| Ember Hood | `RuneCore_Armor_Ember_Head` | 2 Fire + 1 Crystal + 3 Bolt of Cindercloth |
| Ember Robe | `RuneCore_Armor_Ember_Chest` | 3 Fire + 2 Crystal + 6 Bolt of Cindercloth |
| Ember Gloves | `RuneCore_Armor_Ember_Hands` | 2 Fire + 1 Crystal + 2 Bolt of Cindercloth |
| Ember Leggings | `RuneCore_Armor_Ember_Legs` | 3 Fire + 1 Crystal + 4 Bolt of Cindercloth |

### Arcane Staff
`RuneCore_Weapon_Arcane_Staff` — uses the `Weapon_Staff_Wizard` model.
Recipe: 3 Mind + 2 Crystal + 2 Cobalt Bar. It can roll Arcane pool affixes but does not count toward a gear set (only armor counts).

All pieces above start at **RuneCore Tier I** and can upgrade to **Tier III** using the tier-upgrade augment plus the listed materials.

---

## 2. Item tiers

| Tier | Offense slots | Defense slots | Utility slots | Upgrade cost | Extra durability |
| :--- | :---: | :---: | :---: | :--- | :---: |
| `RuneCore_Tier_I` | 1 | 1 | 1 | — | — |
| `RuneCore_Tier_II` | 2 | 2 | 1 | Arcane: 4 Mind; Ember: 4 Fire (plus one `UpgradeItemTier` augment) | +50 |
| `RuneCore_Tier_III` | 2 | 2 | 2 | Arcane: 6 Mind + 3 Crystal; Ember: 6 Fire + 3 Crystal (plus one `UpgradeItemTier` augment) | +100 |

The Arcane Staff follows the same Arcane Tier II/III upgrade path.

---

## 3. Affix categories, affixes and pools

Affix categories: `RuneCore_Category_Offense`, `RuneCore_Category_Defense` and `RuneCore_Category_Utility`.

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

Pools:
- `RuneCore_Pool_Arcane`: Arcane, Elemental, Warding, Spellward, Focus, Vitality.
- `RuneCore_Pool_Ember`: Ember, Elemental, Flameward, Warding, Spellward, Vitality, Focus.

Values are rolled from `AffixRankValueRanges` in `ValueStep` increments (`0.01` for percentages, `1` for health/mana).

---

## 4. Gear sets

| Set | 2-piece bonus | 4-piece bonus |
| :--- | :--- | :--- |
| `RuneCore_Set_Arcane` — Arcane Attire | +20 Mana | +20 Health and +30 Mana |
| `RuneCore_Set_Ember` — Ember Attire | +15 Health | +25 Health and +15 Mana |

Gear set bonuses count only equipped armor pieces; the staff and active utility item do not count.

---

## 5. Augment items

Crafted at the `Workbench`; stack up to 25. Uses the `Ingredient_Rune_Shard` model/icon.

| Item | Native action | Recipe (`Workbench`) |
| :--- | :--- | :--- |
| `RuneCore_Augment_AddAffix` | `AddAffix` — adds a random affix from the item's pool to a category with a free slot | 2 Mind + 1 Crystal + 1 Chaos |
| `RuneCore_Augment_RerollAffix` | `RerollAffix` — replaces a random affix with another of the same category | 2 Chaos + 1 Time + 1 Crystal |
| `RuneCore_Augment_RerollValues` | `RerollAffixValues` — rerolls all affix values | 2 Time + 1 Crystal + 1 Aether |
| `RuneCore_Augment_UpgradeRank` | `UpgradeAffixRank` — upgrades a random affix to its next rank | 2 Aether + 1 Mind + 1 Crystal |
| `RuneCore_Augment_UpgradeTier` | `UpgradeItemTier` — moves the item to the next tier of its upgrade path | 2 Metal + 1 Aether + 1 Crystal |

`UpgradeItemTier` also consumes the materials configured in the item's `Itemization.ItemTierUpgrades`.

---

## 6. Enchanting Bench

`RuneCore_Enchanting_Bench` is a craftable bench:
- Recipe: 2 Metal + 2 Crystal + 2 Mind.
- Uses the `Bench_Arcane` visual model.
- Its `Use` interaction runs `OpenItemizationBench`, opening Hytale's native Itemization UI.

Flow:
1. Craft and place the `RuneCore_Enchanting_Bench`.
2. Use it to open the bench.
3. Put the RuneCore equipment in the item slot and the desired augment item in the augment slot.
4. For `UpgradeItemTier`, also carry the upgrade materials in the inventory.
5. Apply. Hytale validates slots, rank compatibility with the tier, costs and materials.

## 7. Quality and compatibility notes

- Both pools have enough affixes in every category to fill all Tier III slots (2 Offense, 2 Defense, 2 Utility).
- `RuneCore_Enchanting_Bench` explicitly declares `Bench`, `BlockEntity.Components.BenchBlock` and `Interactions.Use` with `OpenItemizationBench`, as required by the native API.
- All equipment pieces belong to `RuneCore_Set_Arcane`, `RuneCore_Set_Ember` or are the Arcane Staff; the staff does not count toward set bonuses.
- Calculations use Hytale's native `Itemization` assets (`ItemRoller`, `ItemizationBenchWindow`), so rank values, tier compatibility, costs and material consumption are validated by Hytale.

> **Compatibility:** this system requires pre-release 0.9.0-pre.2+. On the 0.8.x release the Itemization assets are not loaded by the server; use a release-compatible tag/branch if you need to run without pre-release.
