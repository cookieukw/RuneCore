# Combat and mining status effects — RuneCore 2.0.0

[Português](STATUS_EFFECTS-PTBR.md)

Compatibility target: Hytale **0.9.0** pre-release, supported from **0.9.0-pre.2+** (the mod
manifest declares `ServerVersion: ^0.9.0-pre.2`). The native `OutgoingDamage` and
`DamageResistance` Percent modifiers described here use the 0.9 pre-release asset format and are
validated against the matching server JAR and asset schema.

## Behavior

| Effect | Mechanics | Default duration |
|---|---|---|
| `haste` | Block damage per mining hit ×1.5 | 60s |
| `mining_fatigue` | Block damage per mining hit ×0.3 | 60s |
| `strength` | Outgoing Physical/Projectile damage +20% | 60s |
| `weakness` | Outgoing Physical/Projectile damage -20% | 30s |
| `resistance` | Native Physical/Projectile/Elemental/Environmental damage resistance 20% | 60s |

None of these effects modifies maximum Health/Stamina or walking speed. They do not create an
attack-speed stat. Haste/Fatigue change mining progress per hit, not swing animations or cooldowns;
the exact number of hits depends on the block/tool and discrete hit sizes.

## Implementation and composition

- `MiningEffectSystem` observes `DamageBlockEvent` for the entity that deals the block damage.
  It reads active native effect ids, including a `runecore:` fallback, and scales only positive,
  finite damage. It never cancels/uncancels events or changes tools, targets or gathering rules.
- With both mining effects active, the factor is `1.5 × 0.3 = 0.45`.
- Strength/Weakness use the engine's `OutgoingDamage`; their Percent values add, so +20% and -20%
  cancel each other. Resistance uses Percent `0.2`, not a flat 20-point reduction. Parent damage
  causes cover their children; True/bypass-resistance damage is not added to these maps.
- RuneCore computes base combat damage before native damage filters (`CombatDamageInterceptor`
  runs before the engine's filter damage group). Armour, other effects and normal engine
  protections still participate; these percentages are not a promise that every final HP delta
  will equal the raw hit multiplied by the effect factor.
- The same effect id uses `Overwrite`: reapplication refreshes it instead of stacking duplicates.
  Native expiration removes its mechanics. `cancelBuff` now calls the Java expiry hook too, once
  per buff; `cancelBuffAndExpire` remains as the admin-demo cleanup entry point.
- Prefer `RuneCore.get().getEffect(id).execute(ctx)` for timed casts, including custom HUD cleanup.
  Direct `StatusEffectHelper.applyX` calls apply the native effect with the durations above;
  callers managing their own lifecycle must call `revertX` to synchronize the custom HUD as well.

## Validation

The final JAR is checked with Hytale 0.9.0-pre.2's asset validator. Automated checks cover the
block-damage event math, cancellation, simultaneous effects, invalid damage, the native
resistance-modifier codec, effect JSON and individual buff cleanup. They are not a substitute for
playing against a real client.

In-game checks still required on Hytale 0.9.0 pre-release:

1. Mine identical blocks with the same tool, without effects / with Haste / with Fatigue / both.
2. Confirm maximum Health/Stamina and walking speed do not change.
3. Reapply each effect: duration refreshes, but its modifier does not stack.
4. Wait for expiry, remove the buff, die and reconnect; verify mechanics and HUD cleanup.
5. Test protected/cancelled block damage, wrong tools and creative mode.
6. Compare Physical/Projectile hits with Strength/Weakness/both in PvP and PvE, including armour
   and shields. Test Resistance separately against physical, elemental and environmental damage.
7. Leave a second player unaffected to check that no tool/animation assets changed globally.
