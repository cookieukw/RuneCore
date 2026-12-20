# RuneAlchemy — Enchanting and Itemization

> **Requires:** Hytale **0.9.0** (pre-release; supported from **0.9.0-pre.2+**) and Java 27.
> RuneCore uses Hytale's native **Itemization** system: item tiers, affix categories and slots, affix pools, the enchantable Arcane Staff, 5 augments and the Enchanting Bench.

Definitions live under `Server/Itemization/`; items live under `Server/Item/Items/Custom/Itemization/`.

---

## 1. Enchantable equipment

### Arcane Staff
`RuneCore_Weapon_Arcane_Staff` is the remaining RuneCore enchantable equipment item. It uses the custom `Common/Items/Itemization/RuneCore_Arcane_Staff.blockymodel`, its own texture and icon. The staff model is built at native staff proportions (~139 units tall, `R-Attachment` root with `Origin_Projectile`/`Origin_Item` sockets), packed on a 256×256 per-face procedural atlas with unmirrored top-left UV rectangles and a matching 64×64 diagonal icon, by `scripts/generate_arcane_staff_assets.py` (`--check` validates drift).
Recipe: 3 Mind + 2 Crystal + 2 Cobalt Bar. It can roll Arcane pool affixes and is standalone: the former eight Arcane/Ember armor pieces and both gear sets were removed, so no gear-set bonus applies.

The Arcane Staff starts at **RuneCore Tier I** and can upgrade to **Tier III** using the tier-upgrade augment plus the listed materials.

### Creation roll profiles
Newly crafted RuneCore equipment is automatically rolled through Hytale's native `ItemRoller` using a `RollProfile` from `Server/Itemization/RollProfiles/`:

| Profile | Target tier | Rolled random affixes |
| :--- | :--- | :--- |
| `RuneCore_Roll_Arcane_T1` | I | 1 |
| `RuneCore_Roll_Arcane_T2` | II | 2 (60%) or 3 (40%) |
| `RuneCore_Roll_Arcane_T3` | III | 3 (40%), 4 (40%) or 5 (20%) |

`RuneAlchemyRolls.profileIdFor(itemId, tierId)` resolves the Arcane family and tier for the staff. The `RuneCore_Roll_Ember_T1/T2/T3` profiles remain defined for compatibility, but no current item uses them. `RuneAlchemyCraftingListener` is an ECS system on `CraftRecipeEvent.Post` (which fires before `giveOutput`): it snapshots the player's container slots, then completes on the world task queue after the crafted output is placed. Only slots where the recipe's primary output newly appeared (previously empty or holding a different item id) are rolled with `ItemRoller.roll`; pre-existing un-itemized items in other slots—or a slot that already held the same item id—are never selected, and stacks carrying `Itemization` metadata are skipped. Results are reported in the player's language. Test any profile directly with the native `/itemization give <item> <rollProfile>` command.

---

## 2. Item tiers

| Tier | Offense slots | Defense slots | Utility slots | Upgrade cost | Extra durability |
| :--- | :---: | :---: | :---: | :--- | :---: |
| `RuneCore_Tier_I` | 1 | 1 | 1 | — | — |
| `RuneCore_Tier_II` | 2 | 2 | 1 | Arcane Staff: 4 Mind (plus one `UpgradeItemTier` augment) | +50 |
| `RuneCore_Tier_III` | 2 | 2 | 2 | Arcane Staff: 6 Mind + 3 Crystal (plus one `UpgradeItemTier` augment) | +100 |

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
- `RuneCore_Pool_Arcane`: Arcane, Elemental, Warding, Spellward, Focus, Vitality (used by the Arcane Staff).
- `RuneCore_Pool_Ember`: Ember, Elemental, Flameward, Warding, Spellward, Vitality, Focus (compatibility pool; no current item uses it).

Values are rolled from `AffixRankValueRanges` in `ValueStep` increments (`0.01` for percentages, `1` for health/mana).

---

## 4. Gear sets

Both gear sets (`RuneCore_Set_Arcane` and `RuneCore_Set_Ember`) were removed together with the eight armor pieces. The Arcane Staff is standalone and no gear-set bonus applies.

---

## 5. Augment items

Crafted at the `Workbench`; stack up to 25. Uses the custom `Common/Items/Itemization/RuneCore_Augment.blockymodel` faceted-crystal relic model (gold collar/base, authored in native held-item units with an `R-Attachment` root, bottom grounded at the hand pivot, `Scale` 1.0 and unmirrored top-left UV rectangles; the atlas keeps 4× pixel density) with five distinct 256×256 per-face UV procedural atlases and matching icons (one per augment family), while retaining `Ingredient_Rune_Shard` as parent for recipe/behavior compatibility. Generated by `scripts/generate_itemization_assets.py` (`--check` validates drift).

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
- Uses the custom `Common/Blocks/Itemization/RuneCore_Enchanting_Bench.blockymodel`, a 512×512 per-face UV procedural texture (`CustomModelScale` 0.5) and matching icon: dark wood/iron workbench with rune-embroidered purple cloth, glowing crystal orb, candles, tomes and a backboard arcane sigil (the `Bench_Arcane` parent is kept only for item behavior registration). Visual assets are generated by `scripts/generate_itemization_assets.py` (`--check` validates drift).
- Its `Use` interaction runs `OpenItemizationBench`, opening Hytale's native Itemization UI.

Flow:
1. Craft and place the `RuneCore_Enchanting_Bench`.
2. Use it to open the bench.
3. Put the RuneCore equipment in the item slot and the desired augment item in the augment slot.
4. For `UpgradeItemTier`, also carry the upgrade materials in the inventory.
5. Apply. Hytale validates slots, rank compatibility with the tier, costs and materials.

The Enchanting Bench model is generated on a packed 512×512 per-face procedural atlas at native bench proportions (~64×52×34 effective units with `CustomModelScale: 0.5`) while preserving the `Bench_Alchemy` hitbox and `OpenItemizationBench` interaction (`scripts/generate_itemization_assets.py --check`).

## 7. Quality and compatibility notes

- `RuneCore_Pool_Arcane` has enough affixes in every category to fill all Tier III slots (2 Offense, 2 Defense, 2 Utility).
- `RuneCore_Enchanting_Bench` explicitly declares `Bench`, `BlockEntity.Components.BenchBlock` and `Interactions.Use` with `OpenItemizationBench`, as required by the native API.
- The Arcane Staff is the only RuneCore equipment item; it uses `RuneCore_Pool_Arcane` and belongs to no gear set.
- Calculations use Hytale's native `Itemization` assets (`ItemRoller`, `ItemizationBenchWindow`), so rank values, tier compatibility, costs and material consumption are validated by Hytale.

> **Compatibility:** this system requires Hytale 0.9.0 (pre-release; supported from 0.9.0-pre.2+). On the 0.8.x release the Itemization assets are not loaded by the server; use a release-compatible tag/branch if you need to run without pre-release.
