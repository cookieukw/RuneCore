# Reserved screenshot slots / Slots reservados de capturas

These files are **placeholders** referenced by `README.md`, `README-PTBR.md`,
`CURSEFORGE_README.md` and `CURSEFORGE_README-PTBR.md`. To publish the real images,
overwrite each placeholder with your own capture using the **exact same filename**
(16:9 PNG recommended). No Markdown edit is needed — both language versions update
automatically, and CurseForge uses the same files through raw GitHub URLs.

Estes arquivos são **placeholders** usados por `README.md`, `README-PTBR.md`,
`CURSEFORGE_README.md` e `CURSEFORGE_README-PTBR.md`. Para publicar as imagens reais,
sobrescreva cada placeholder com a sua captura usando o **mesmo nome de arquivo**
(PNG 16:9 recomendado). Não é preciso editar Markdown — as duas versões de idioma
atualizam sozinhas e o CurseForge usa os mesmos arquivos via URLs raw do GitHub.

## Spell showcase — `docs/assets/screenshots/spells/` (25 files)

| File | Spell | Tip for capturing / Dica para capturar |
| :--- | :--- | :--- |
| `fireball.png` | Fireball | Cast facing a target or open air; capture the dragon-head projectile and flame burst. |
| `toxic_bolt.png` | Toxic Bolt | Capture the yellow/purple toxic dart and poison ticks. |
| `frost_bolt.png` | Frost Bolt | Capture the blue snow-comet bolt and chill/freeze VFX. |
| `mend.png` | Mend | Capture the green heal/regen VFX on the caster. |
| `entangling_roots.png` | Entangling Roots | Capture the root braids locking an enemy in place. |
| `toxic_spores.png` | Toxic Spores | Capture the amber/green fungal cloud around the target. |
| `lightning_shock.png` | Lightning Shock | Capture the electric shock/stun flash. |
| `ice_lance.png` | Ice Lance | Capture the long faceted ice-lance projectile and impact. |
| `wind_blade.png` | Wind Blade | Capture the turquoise crescent projectile and knockback. |
| `corruption_orb.png` | Corruption Orb | Capture the void-eye orb with magenta pupil. |
| `healing_aura.png` | Healing Aura | Capture the green/gold pulsing rings around the caster. |
| `vulnerable_mark.png` | Vulnerable Mark | Capture the mark applied to an enemy. |
| `healing_totem.png` | Healing Totem | Capture the deployed turquoise/gold sanctuary totem. |
| `slowness_totem.png` | Slowness Totem | Capture the purple spectral slowness field. |
| `chain_lightning.png` | Chain Lightning | Capture the lightning arcs jumping between enemies. |
| `frost_nova.png` | Frost Nova | Capture the self-centred ice nova ring. |
| `purify.png` | Purify | Capture the cleansing ring/purifying sparkles on the caster. |
| `tornado.png` | Tornado | Capture the world-anchored whirlwind. |
| `blizzard.png` | Blizzard | Capture the snowstorm field around the target area. |
| `thorns.png` | Thorns | Capture the thorn aura around the caster and damage ticks. |
| `vine_prison.png` | Vine Prison | Capture enemies trapped in the vine field. |
| `fire_trap.png` | Fire Trap | Capture the armed trap and/or its blast. |
| `flamethrower.png` | Flamethrower | Capture the cone of fire while channeling. |
| `summon.png` | Summon | Capture the summoned familiar(s). |
| `void_portal.png` | Void Portal | Capture the portal VFX before/after the teleport. |

**Fast capture flow / Fluxo rápido:** unlock the spells (or use `/grimoire demo` while
holding a grimoire, which cycles all spells of that book with free, no-cooldown casts),
then use `R` / right-click to cast and capture each one. `/grimoire select <spell-id>`
selects a spell directly from chat. Use the spell IDs in the table above for filenames.

## New UI — `docs/assets/screenshots/ui/` (8 files)

| File | What to show |
| :--- | :--- |
| `hud.png` | In-game RuneCore HUD: compass with map markers, HP/MP bars, spell circle, honeycomb hotbar, status panel. |
| `ui-choice.png` | The first-join popup *(Usar UI do RuneCore / Manter UI padrão do Hytale)*. |
| `inventory.png` | Concept inventory main view (character, equipment, storage, hotbar, stats, item info). |
| `inventory-crafting.png` | **Pocket Crafting / Fabricação de Bolso** tab selected. |
| `inventory-runebag.png` | **Rune Bag / Bolsa de Runas** tab selected. |
| `grimoire-selector.png` | The `G` spell selector page (with **Absorb grimoire / Absorver grimório** visible if possible). |
| `status-effects.png` | HUD status effect panel with active buffs/debuffs (or `/hudstatus` preview). |
| `creative-hud.png` | Creative mode golden HUD skin (optional but nice). |

## After replacing / Depois de substituir

```bash
cd "/home/cookie/Documents/hy mods/RuneCore"
git status --short docs/assets/screenshots
# review the images, then commit & push:
git add docs/assets/screenshots
git commit -m "docs: add gameplay, spell and UI screenshots"
git push origin main
```

Keep the filenames and folder structure exactly as listed so the Markdown galleries
continue to resolve on GitHub and CurseForge.
