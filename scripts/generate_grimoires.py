#!/usr/bin/env python3
"""Generate RuneCore themed grimoire assets, items, localization, and Java registrations.

The script copies the global grimoire's item icon and 3D texture (vendored under
scripts/assets/grimoires/ from the vanilla Purple Grimoire assets), recolors the
cover to a deterministic element/effect palette, and emits:

  - icons/grimoires/RuneCore_Grimoire_<Theme>.svg      vector emblem/source art
  - icons/grimoires/RuneCore_Grimoire_<Theme>.png      gallery/source icon
  - src/main/resources/Common/Icons/Items/RuneCore/Grimoires/RuneCore_Grimoire_<Theme>.png
  - src/main/resources/Common/Items/Grimoires/RuneCore_Grimoire_<Theme>_Texture.png
  - src/main/resources/Server/Item/Items/Custom/Grimoires/RuneCore_Grimoire_<Theme>.json
  - src/main/java/com/cookie/runecore/content/GrimoireThemes.java
  - localized item names/descriptions in Server/Languages/{en-US,pt-BR}/server.lang
  - the legacy global RuneCore_Grimoire.json according to --global-mode

All content is generated deterministically from THEMES below. Running the script
twice produces identical bytes; use --check to verify generated outputs without
writing.

Usage:
    python3 scripts/generate_grimoires.py
    python3 scripts/generate_grimoires.py --check
    python3 scripts/generate_grimoires.py --global-mode delete
    python3 scripts/generate_grimoires.py --source-icon path.png --source-texture path.png

Global legacy grimoire policy (--global-mode):
    uncraftable (default)  Keep RuneCore_Grimoire for existing saves, remove its Recipe
                           so new players craft only themed grimoires. Save-safe.
    craftable              Keep the legacy omni-grimoire crafted with 2 Mind + 1 Light +
                           1 Shadow (old behaviour).
    delete                 Remove the legacy item JSON entirely. Existing saves holding
                           RuneCore_Grimoire will lose the item; use with intent.
"""

from __future__ import annotations

import argparse
import colorsys
import json
import sys
from pathlib import Path

try:
    from PIL import Image
except ImportError as exc:  # pragma: no cover - dependency guidance
    raise SystemExit("Pillow is required: python3 -m pip install Pillow") from exc

ROOT = Path(__file__).resolve().parent.parent
SOURCE_ICON_DEFAULT = ROOT / "scripts/assets/grimoires/base_grimoire_icon.png"
SOURCE_TEXTURE_DEFAULT = ROOT / "scripts/assets/grimoires/base_grimoire_texture.png"

GALLERY_DIR = ROOT / "icons/grimoires"
RES_ICON_DIR = ROOT / "src/main/resources/Common/Icons/Items/RuneCore/Grimoires"
RES_TEXTURE_DIR = ROOT / "src/main/resources/Common/Items/Grimoires"
ITEMS_DIR = ROOT / "src/main/resources/Server/Item/Items/Custom/Grimoires"
LEGACY_ITEM_PATH = ROOT / "src/main/resources/Server/Item/Items/Custom/RuneCore_Grimoire.json"
LANG_PATHS = {
    "en-US": ROOT / "src/main/resources/Server/Languages/en-US/server.lang",
    "pt-BR": ROOT / "src/main/resources/Server/Languages/pt-BR/server.lang",
}
JAVA_THEMES_PATH = ROOT / "src/main/java/com/cookie/runecore/content/GrimoireThemes.java"

LEGACY_ITEM_ID = "RuneCore_Grimoire"
LEGACY_REGISTRY_ID = "runecore_grimoire"

# Canonical global spell order. Every spell must appear in exactly one themed grimoire.
ALL_SPELLS = [
    "fireball", "toxic_bolt", "frost_bolt", "mend",
    "entangling_roots", "toxic_spores", "lightning_shock", "ice_lance",
    "wind_blade", "corruption_orb", "healing_aura", "vulnerable_mark",
    "healing_totem", "slowness_totem",
    "chain_lightning", "frost_nova", "purify",
    "tornado", "blizzard", "thorns", "vine_prison", "fire_trap",
    "flamethrower", "summon", "void_portal",
]

ESSENCE_NAMES = {
    "Ingredient_Mind_Essence": ("Mind Essence", "Essência da Mente"),
    "Ingredient_Fire_Essence": ("Fire Essence", "Essência do Fogo"),
    "Ingredient_Chaos_Essence": ("Chaos Essence", "Essência do Caos"),
    "Ingredient_Ice_Essence": ("Ice Essence", "Essência do Gelo"),
    "Ingredient_Water_Essence": ("Water Essence", "Essência da Água"),
    "Ingredient_Lightning_Essence": ("Lightning Essence", "Essência do Trovão"),
    "Ingredient_Crystal_Essence": ("Crystal Essence", "Essência de Cristal"),
    "Ingredient_Poison_Essence": ("Poison Essence", "Essência de Veneno"),
    "Ingredient_Death_Essence": ("Death Essence", "Essência da Morte"),
    "Ingredient_Wind_Essence": ("Wind Essence", "Essência do Vento"),
    "Ingredient_Aether_Essence": ("Aether Essence", "Essência do Éter"),
    "Ingredient_Earth_Essence": ("Earth Essence", "Essência da Terra"),
    "Ingredient_Life_Essence": ("Life Essence", "Essência da Vida"),
    "Ingredient_Light_Essence": ("Light Essence", "Essência da Luz"),
    "Ingredient_Void_Essence": ("Void Essence", "Essência do Vazio"),
    "Ingredient_Shadow_Essence": ("Shadow Essence", "Essência das Sombras"),
}

THEMES = [
    {
        "id": "Fire",
        "item_id": "RuneCore_Grimoire_Fire",
        "name_en": "The Dragon's Last Breath",
        "name_pt": "O Último Fôlego do Dragão",
        "description_en": "The fire in this book takes the shape of a dragon, bursts out in a jet, or lies hidden in a trap until someone comes near.",
        "description_pt": "O fogo deste livro toma a forma de um dragão, sai em jato ou fica escondido numa armadilha até alguém chegar perto.",
        "primary": "Ingredient_Fire_Essence",
        "secondary": "Ingredient_Chaos_Essence",
        "spells": ["fireball", "fire_trap", "flamethrower"],
        "color": "#ff6b1a",
        "light": "#ffd166",
        "dark": "#4a1608",
        "glyph": "flame",
    },
    {
        "id": "Ice",
        "item_id": "RuneCore_Grimoire_Ice",
        "name_en": "The Glass Winter",
        "name_pt": "O Inverno de Vidro",
        "description_en": "Strike an enemy from afar with an ice lance, or freeze everything around you when the fight gets tight.",
        "description_pt": "Dá para acertar um inimigo de longe com uma lança de gelo ou gelar tudo ao seu redor quando a luta aperta.",
        "primary": "Ingredient_Ice_Essence",
        "secondary": "Ingredient_Water_Essence",
        "spells": ["frost_bolt", "ice_lance", "frost_nova", "blizzard"],
        "color": "#49c6ff",
        "light": "#d9f6ff",
        "dark": "#0e3552",
        "glyph": "snowflake",
    },
    {
        "id": "Lightning",
        "item_id": "RuneCore_Grimoire_Lightning",
        "name_en": "The Shattered Sky",
        "name_pt": "O Céu Partido",
        "description_en": "Lightning strikes where you point and, if enemies are close by, leaps from one to the next.",
        "description_pt": "O raio cai onde você aponta e, se houver inimigos por perto, salta de um para o outro.",
        "primary": "Ingredient_Lightning_Essence",
        "secondary": "Ingredient_Crystal_Essence",
        "spells": ["lightning_shock", "chain_lightning"],
        "color": "#f5dc3b",
        "light": "#fff7b0",
        "dark": "#4a3b08",
        "glyph": "bolt",
    },
    {
        "id": "Poison",
        "item_id": "RuneCore_Grimoire_Poison",
        "name_en": "The Putrid Hive",
        "name_pt": "A Colmeia Pútrida",
        "description_en": "The stinger leaves poison in the wound, and the spore cloud keeps doing damage after you walk away.",
        "description_pt": "O ferrão deixa veneno na ferida, e a nuvem de esporos continua fazendo estrago depois que você se afasta.",
        "primary": "Ingredient_Poison_Essence",
        "secondary": "Ingredient_Death_Essence",
        "spells": ["toxic_bolt", "toxic_spores"],
        "color": "#7ed957",
        "light": "#d8ffcf",
        "dark": "#1e3a16",
        "glyph": "drop",
    },
    {
        "id": "Wind",
        "item_id": "RuneCore_Grimoire_Wind",
        "name_en": "Rose of Gales",
        "name_pt": "Rosa dos Vendavais",
        "description_en": "The same wind that slices from afar in a crescent can twist into a whirlwind and pull enemies into its center.",
        "description_pt": "O mesmo vento que corta de longe em meia-lua pode virar um redemoinho e puxar os inimigos para o centro.",
        "primary": "Ingredient_Wind_Essence",
        "secondary": "Ingredient_Aether_Essence",
        "spells": ["wind_blade", "tornado"],
        "color": "#3fd8c0",
        "light": "#d6fff8",
        "dark": "#0d3a34",
        "glyph": "swirl",
    },
    {
        "id": "Earth",
        "item_id": "RuneCore_Grimoire_Earth",
        "name_en": "The Root That Won't Yield",
        "name_pt": "A Raiz que Não Cede",
        "description_en": "Roots grab the feet of anyone who tries to advance, and vines grow until they close into a cage around the group.",
        "description_pt": "As raízes agarram os pés de quem tenta avançar, e as vinhas crescem até fechar uma gaiola em volta do grupo.",
        "primary": "Ingredient_Earth_Essence",
        "secondary": "Ingredient_Life_Essence",
        "spells": ["entangling_roots", "slowness_totem", "thorns", "vine_prison"],
        "color": "#c08a4a",
        "light": "#ffe3b3",
        "dark": "#3d2a16",
        "glyph": "mountain",
    },
    {
        "id": "Life",
        "item_id": "RuneCore_Grimoire_Life",
        "name_en": "The Book of the Last Pulse",
        "name_pt": "O Livro do Último Pulso",
        "description_en": "When someone gets hurt, this book teaches you to close wounds, cleanse poisons, and raise a healing totem while two familiars help in the fight.",
        "description_pt": "Quando alguém se machuca, este livro ensina a fechar feridas, limpar venenos e erguer um totem de cura enquanto dois familiares ajudam na luta.",
        "primary": "Ingredient_Life_Essence",
        "secondary": "Ingredient_Light_Essence",
        "spells": ["mend", "healing_aura", "healing_totem", "purify", "summon"],
        "color": "#ff7fa8",
        "light": "#ffe0ea",
        "dark": "#5a1a2d",
        "glyph": "heart",
    },
    {
        "id": "Void",
        "item_id": "RuneCore_Grimoire_Void",
        "name_en": "On the Other Side of the Eye",
        "name_pt": "Do Outro Lado do Olho",
        "description_en": "The eye leaves a corruption that lingers on the target after impact, and the void rift carries you a few steps forward in the blink of an eye.",
        "description_pt": "O olho deixa no alvo uma corrupção que dura depois do impacto, e a fenda do vazio leva você alguns passos adiante num piscar.",
        "primary": "Ingredient_Void_Essence",
        "secondary": "Ingredient_Shadow_Essence",
        "spells": ["corruption_orb", "void_portal"],
        "color": "#8b5cf6",
        "light": "#e2d0ff",
        "dark": "#24103f",
        "glyph": "eye",
    },
    {
        "id": "Shadow",
        "item_id": "RuneCore_Grimoire_Shadow",
        "name_en": "The Sentence Without a Blade",
        "name_pt": "A Sentença sem Lâmina",
        "description_en": "The mark does no harm on its own, but it makes the enemy feel every blow that follows more keenly.",
        "description_pt": "A marca não fere por si só, mas faz o inimigo sentir mais forte cada golpe que vier depois.",
        "primary": "Ingredient_Shadow_Essence",
        "secondary": "Ingredient_Void_Essence",
        "spells": ["vulnerable_mark"],
        "color": "#5865c9",
        "light": "#c7ccff",
        "dark": "#171b42",
        "glyph": "crescent",
    },
]

LEGACY_RECIPE = [
    {"ItemId": "Ingredient_Mind_Essence", "Quantity": 2},
    {"ItemId": "Ingredient_Light_Essence", "Quantity": 1},
    {"ItemId": "Ingredient_Shadow_Essence", "Quantity": 1},
]


def validate_definitions() -> None:
    seen: dict[str, str] = {}
    for theme in THEMES:
        for spell in theme["spells"]:
            if spell not in ALL_SPELLS:
                raise SystemExit(f"{theme['item_id']} references unknown spell {spell}")
            if spell in seen:
                raise SystemExit(f"spell {spell} appears in both {seen[spell]} and {theme['item_id']}")
            seen[spell] = theme["item_id"]
    missing = [spell for spell in ALL_SPELLS if spell not in seen]
    if missing:
        raise SystemExit(f"themed grimoires are missing spells: {', '.join(missing)}")
    if len(seen) != len(ALL_SPELLS):
        raise SystemExit("themed grimoire coverage count mismatch")
    for theme in THEMES:
        for essence_id in (theme["primary"], theme["secondary"], "Ingredient_Mind_Essence"):
            if essence_id not in ESSENCE_NAMES:
                raise SystemExit(f"missing display name for {essence_id}")
            item_file = ROOT / "src/main/resources/Server/Item/Items/Ingredients" / f"{essence_id}.json"
            if not item_file.exists():
                raise SystemExit(f"recipe references missing ingredient asset: {essence_id}")


def ordered_spells(spell_set: list[str]) -> list[str]:
    wanted = set(spell_set)
    return [spell for spell in ALL_SPELLS if spell in wanted]


def recolor_grimoire(source: Image.Image, color_hex: str, gain: float) -> Image.Image:
    """Recolor the purple/magenta cover pixels while preserving gold/gray trim and alpha."""
    img = source.convert("RGBA")
    if img.size != (64, 64):
        raise SystemExit(f"expected 64x64 base grimoire image, got {img.size}")
    rgb = tuple(int(color_hex[i:i + 2], 16) for i in (1, 3, 5))
    target_h, target_s, _ = colorsys.rgb_to_hsv(*(channel / 255.0 for channel in rgb))
    pixels = img.load()
    width, height = img.size
    for y in range(height):
        for x in range(width):
            r, g, b, a = pixels[x, y]
            if a < 8:
                continue
            h, s, v = colorsys.rgb_to_hsv(r / 255.0, g / 255.0, b / 255.0)
            if h >= 0.58 and s > 0.08:
                new_s = min(0.95, max(0.18, target_s * (0.80 + 0.25 * s)))
                new_v = min(1.0, v * gain + 0.04)
                nr, ng, nb = colorsys.hsv_to_rgb(target_h, new_s, new_v)
                pixels[x, y] = (round(nr * 255), round(ng * 255), round(nb * 255), a)
    return img


def png_bytes(img: Image.Image) -> bytes:
    from io import BytesIO

    buffer = BytesIO()
    img.save(buffer, format="PNG", optimize=True)
    return buffer.getvalue()


def glyph_svg(kind: str, color: str, light: str, dark: str) -> str:
    common = f'fill="{light}" stroke="{dark}" stroke-width="1.1" stroke-linejoin="round"'
    if kind == "flame":
        return (f'<path d="M33 17 C37 23 41 27 40 34 C39 41 34 44 29 42 C24 40 24 34 28 29 '
                f'C28 33 31 34 31 31 C31 26 32 22 33 17Z" {common}/>'
                f'<path d="M33 28 C35 31 37 33 36 37 C35 40 32 41 30 39 C28 36 31 32 33 28Z" '
                f'fill="{color}" stroke="none" opacity="0.85"/>')
    if kind == "snowflake":
        lines = []
        for dx, dy in ((0, -11), (9.5, -5.5), (9.5, 5.5), (0, 11), (-9.5, 5.5), (-9.5, -5.5)):
            lines.append(f'<line x1="33" y1="31" x2="{33 + dx:.1f}" y2="{31 + dy:.1f}" '
                         f'stroke="{light}" stroke-width="2" stroke-linecap="round"/>')
        return (f'<g>{"".join(lines)}<circle cx="33" cy="31" r="2.6" fill="{light}"/></g>')
    if kind == "bolt":
        return (f'<polygon points="36,17 26,32 32,32 29,46 41,28 34,28" {common}/>')
    if kind == "drop":
        return (f'<path d="M33 17 C39 24 41 29 40 35 C39 41 34 44 29 42 C24 40 23 35 27 29 '
                f'C29 26 31 21 33 17Z" {common}/>'
                f'<circle cx="30" cy="35" r="2.2" fill="{color}" opacity="0.8"/>'
                f'<circle cx="35.5" cy="31" r="1.5" fill="{light}" opacity="0.8"/>')
    if kind == "swirl":
        return (f'<g fill="none" stroke="{light}" stroke-width="2.2" stroke-linecap="round">'
                f'<path d="M23 28 C28 21 39 22 42 29 C39 26 32 26 28 30"/>'
                f'<path d="M43 35 C38 42 27 41 24 34 C27 37 34 37 38 33"/>'
                f'<path d="M26 38 C31 42 37 42 41 38" stroke-width="1.5"/>'
                f'</g>')
    if kind == "mountain":
        return (f'<path d="M21 42 L29 24 L34 33 L38 27 L45 42 Z" {common}/>'
                f'<path d="M29 24 L31 31 L27 33 L24 37 Z" fill="{light}" opacity="0.75"/>'
                f'<path d="M26 44 L33 39 L40 44" fill="none" stroke="{light}" '
                f'stroke-width="1.4" stroke-linecap="round"/>')
    if kind == "heart":
        return (f'<path d="M33 44 C23 37 20 31 24 26 C27 22 32 24 33 28 C34 24 39 22 42 26 '
                f'C46 31 43 37 33 44Z" {common}/>'
                f'<path d="M33 32 V38 M30 35 H36" stroke="{dark}" stroke-width="1.4" '
                f'stroke-linecap="round"/>')
    if kind == "eye":
        return (f'<ellipse cx="33" cy="31" rx="11" ry="7.5" {common}/>'
                f'<circle cx="33" cy="31" r="4.2" fill="{dark}"/>'
                f'<circle cx="33" cy="31" r="1.9" fill="{light}"/>'
                f'<circle cx="35" cy="29.5" r="0.8" fill="{light}" opacity="0.8"/>')
    if kind == "crescent":
        return (f'<path d="M39 19 A12 12 0 1 0 43 40 A9.5 9.5 0 1 1 39 19Z" {common}/>'
                f'<circle cx="41" cy="22" r="1.4" fill="{light}"/>'
                f'<circle cx="45" cy="28" r="0.9" fill="{light}"/>')
    raise SystemExit(f"unknown glyph kind: {kind}")


def emblem_svg(theme: dict) -> str:
    color, light, dark = theme["color"], theme["light"], theme["dark"]
    glyph = glyph_svg(theme["glyph"], color, light, dark)
    return (
        '<svg xmlns="http://www.w3.org/2000/svg" width="64" height="64" viewBox="0 0 64 64">\n'
        '  <defs>\n'
        '    <linearGradient id="cover" x1="0" y1="0" x2="1" y2="1">\n'
        f'      <stop offset="0" stop-color="{light}"/>\n'
        f'      <stop offset="0.45" stop-color="{color}"/>\n'
        f'      <stop offset="1" stop-color="{dark}"/>\n'
        '    </linearGradient>\n'
        '  </defs>\n'
        f'  <rect x="14" y="7" width="38" height="50" rx="3" fill="{dark}" opacity="0.55"/>\n'
        f'  <rect x="11" y="8" width="38" height="48" rx="3" fill="#e9e1cf" stroke="{dark}" stroke-width="1.5"/>\n'
        f'  <rect x="12" y="9" width="35" height="46" rx="2.5" fill="url(#cover)" stroke="{light}" stroke-width="1"/>\n'
        f'  <rect x="12" y="9" width="7" height="46" rx="2" fill="{dark}" opacity="0.5"/>\n'
        f'  <line x1="20" y1="10" x2="20" y2="54" stroke="{light}" stroke-width="1" opacity="0.6"/>\n'
        f'  {glyph}\n'
        f'  <rect x="42" y="12" width="3" height="9" rx="1" fill="{light}" opacity="0.6"/>\n'
        '</svg>\n'
    )


def item_json(item_id: str, icon: str, texture: str, recipe_inputs: list | None) -> str:
    data = {
        "TranslationProperties": {
            "Name": f"server.items.{item_id}.name",
            "Description": f"server.items.{item_id}.description",
        },
        "Categories": ["Items.Weapons"],
        "Icon": icon,
        "Quality": "Rare",
        "ItemLevel": 20,
        "Model": "Items/Weapons/Spellbook/Grimoire.blockymodel",
        "Texture": texture,
        "PlayerAnimationsId": "Spellbook",
        "DroppedItemAnimation": "Items/Animations/Dropped/Dropped_Diagonal_Left.blockyanim",
        "IconProperties": {
            "Scale": 0.745,
            "Translation": [-7.8, -7.8],
            "Rotation": [45, 90, 0],
        },
        "MaxStack": 1,
        "Scale": 1.2,
        "ItemSoundSetId": "ISS_Weapons_Books",
        "Tags": {
            "Type": ["Weapon"],
            "Family": ["Spellbook"],
        },
        "Weapon": {},
        "Interactions": {
            "Primary": "Root_RuneCore_Grimoire_Cast",
            "Secondary": "Root_RuneCore_Grimoire_Cast",
        },
    }
    if recipe_inputs is not None:
        data["Recipe"] = {
            "TimeSeconds": 3.0,
            "KnowledgeRequired": False,
            "Input": recipe_inputs,
            "BenchRequirement": [{
                "Type": "Crafting",
                "Id": "Workbench",
                "Categories": ["Workbench_Crafting"],
            }],
        }
    return json.dumps(data, indent=2, ensure_ascii=False) + "\n"


def lang_entries() -> dict[str, list[tuple[str, str]]]:
    legacy = {
        "item_id": LEGACY_ITEM_ID,
        "name_en": "First Codex",
        "name_pt": "Primeiro Códice",
        "description_en": "This was RuneCore's first grimoire. It still holds in one volume all 25 spells now spread across the nine books.",
        "description_pt": "Este foi o primeiro grimório do RuneCore e ainda guarda, num só volume, os 25 feitiços que hoje se dividem entre os nove livros.",
    }
    result = {}
    for locale, suffix in (("en-US", "en"), ("pt-BR", "pt")):
        entries = []
        for book in (legacy, *THEMES):
            for field in ("name", "description"):
                entries.append((f"items.{book['item_id']}.{field}", book[f"{field}_{suffix}"]))
        result[locale] = entries
    return result


def updated_lang_text(path: Path, entries: list[tuple[str, str]]) -> str:
    existing = path.read_text(encoding="utf-8").splitlines()
    kept = []
    block = [f"{key} = {value}" for key, value in entries]
    block_start = None
    for line in existing:
        key = line.split("=", 1)[0].strip() if "=" in line else ""
        if key.startswith("items.RuneCore_Grimoire"):
            if block_start is None:
                block_start = len(kept)
            continue
        kept.append(line)
    if block_start is not None:
        kept[block_start:block_start] = block
        return "\n".join(kept) + "\n"
    while kept and not kept[-1].strip():
        kept.pop()
    if kept:
        return "\n".join(kept) + "\n\n" + "\n".join(block) + "\n"
    return "\n".join(block) + "\n"


def generated_java() -> str:
    lines = [
        "package com.cookie.runecore.content;",
        "",
        "import com.cookie.runecore.system.RuneCore;",
        "",
        "import java.util.Collections;",
        "import java.util.LinkedHashMap;",
        "import java.util.List;",
        "import java.util.Map;",
        "",
        "/**",
        " * Generated by scripts/generate_grimoires.py. Do not edit by hand; edit the script",
        " * definitions, run the generator, and commit the regenerated outputs.",
        " */",
        "final class GrimoireThemes {",
        "",
        f'    static final String LEGACY_ITEM_ID = "{LEGACY_ITEM_ID}";',
        f'    static final String LEGACY_REGISTRY_ID = "{LEGACY_REGISTRY_ID}";',
        "",
        "    static final List<String> ALL_SPELLS = List.of(",
    ]
    for index, spell in enumerate(ALL_SPELLS):
        suffix = "," if index < len(ALL_SPELLS) - 1 else ""
        lines.append(f'            "{spell}"{suffix}')
    lines.extend([
        "    );",
        "",
        "    static final Map<String, List<String>> THEMED = buildThemed();",
        "",
        "    private GrimoireThemes() {}",
        "",
        "    private static Map<String, List<String>> buildThemed() {",
        "        Map<String, List<String>> themes = new LinkedHashMap<>();",
    ])
    for theme in THEMES:
        spells = ", ".join(f'"{spell}"' for spell in ordered_spells(theme["spells"]))
        lines.append(f'        themes.put("{theme["item_id"]}", List.of({spells}));')
    lines.extend([
        "        return Collections.unmodifiableMap(themes);",
        "    }",
        "",
        "    static void register(RuneCore core) {",
        "        core.registerGrimoire(LEGACY_REGISTRY_ID, ALL_SPELLS);",
        "        for (Map.Entry<String, List<String>> entry : THEMED.entrySet()) {",
        "            core.registerGrimoire(entry.getKey(), entry.getValue());",
        "        }",
        "    }",
        "}",
        "",
    ])
    return "\n".join(lines)


def recipe_for(theme: dict) -> list[dict]:
    return [
        {"ItemId": theme["primary"], "Quantity": 2},
        {"ItemId": "Ingredient_Mind_Essence", "Quantity": 1},
        {"ItemId": theme["secondary"], "Quantity": 1},
    ]


def build_outputs(source_icon: Path, source_texture: Path, global_mode: str) -> dict[Path, bytes]:
    validate_definitions()
    if not source_icon.exists() or not source_texture.exists():
        raise SystemExit(f"base grimoire assets not found: {source_icon} / {source_texture}")
    base_icon = Image.open(source_icon).convert("RGBA")
    base_texture = Image.open(source_texture).convert("RGBA")
    outputs: dict[Path, bytes] = {}

    for theme in THEMES:
        item_id = theme["item_id"]
        icon_img = recolor_grimoire(base_icon, theme["color"], gain=1.45)
        texture_img = recolor_grimoire(base_texture, theme["color"], gain=1.25)
        icon_png = png_bytes(icon_img)
        texture_png = png_bytes(texture_img)
        svg = emblem_svg(theme).encode("utf-8")

        outputs[GALLERY_DIR / f"{item_id}.png"] = icon_png
        outputs[GALLERY_DIR / f"{item_id}.svg"] = svg
        outputs[RES_ICON_DIR / f"{item_id}.png"] = icon_png
        outputs[RES_TEXTURE_DIR / f"{item_id}_Texture.png"] = texture_png
        outputs[ITEMS_DIR / f"{item_id}.json"] = item_json(
            item_id,
            f"Icons/Items/RuneCore/Grimoires/{item_id}.png",
            f"Items/Grimoires/{item_id}_Texture.png",
            recipe_for(theme),
        ).encode("utf-8")

    global_item_path = LEGACY_ITEM_PATH
    if global_mode == "uncraftable":
        outputs[global_item_path] = item_json(
            LEGACY_ITEM_ID,
            "Icons/ItemsGenerated/Weapon_Spellbook_Grimoire_Purple.png",
            "Items/Weapons/Spellbook/Grimoire_Purple_Texture.png",
            None,
        ).encode("utf-8")
    elif global_mode == "craftable":
        outputs[global_item_path] = item_json(
            LEGACY_ITEM_ID,
            "Icons/ItemsGenerated/Weapon_Spellbook_Grimoire_Purple.png",
            "Items/Weapons/Spellbook/Grimoire_Purple_Texture.png",
            LEGACY_RECIPE,
        ).encode("utf-8")

    outputs[JAVA_THEMES_PATH] = generated_java().encode("utf-8")

    entries_by_locale = lang_entries()
    for locale, path in LANG_PATHS.items():
        outputs[path] = updated_lang_text(path, entries_by_locale[locale]).encode("utf-8")
    return outputs


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Generate themed RuneCore grimoire assets and items.")
    parser.add_argument("--check", action="store_true",
                        help="Verify generated files are up to date without writing; exit 1 on drift.")
    parser.add_argument("--global-mode", choices=("uncraftable", "craftable", "delete"),
                        default="uncraftable",
                        help="Legacy RuneCore_Grimoire policy (default: uncraftable for save safety).")
    parser.add_argument("--source-icon", type=Path, default=SOURCE_ICON_DEFAULT,
                        help="Base global grimoire icon PNG (default: vendored vanilla purple icon).")
    parser.add_argument("--source-texture", type=Path, default=SOURCE_TEXTURE_DEFAULT,
                        help="Base global grimoire 3D texture PNG (default: vendored vanilla purple texture).")
    args = parser.parse_args(argv)

    outputs = build_outputs(args.source_icon, args.source_texture, args.global_mode)
    to_delete = []
    if args.global_mode == "delete":
        to_delete.append(LEGACY_ITEM_PATH)

    if args.check:
        problems = []
        for path, expected in sorted(outputs.items(), key=lambda item: str(item[0])):
            if not path.exists():
                problems.append(f"missing: {path.relative_to(ROOT)}")
            elif path.read_bytes() != expected:
                problems.append(f"out of date: {path.relative_to(ROOT)}")
        for path in to_delete:
            if path.exists():
                problems.append(f"should be deleted (global-mode=delete): {path.relative_to(ROOT)}")
        if problems:
            print("Grimoire assets are out of date:")
            for problem in problems:
                print("  -", problem)
            return 1
        print(f"Grimoire assets up to date ({len(outputs)} files, global-mode={args.global_mode}).")
        return 0

    written = 0
    unchanged = 0
    for path, data in outputs.items():
        path.parent.mkdir(parents=True, exist_ok=True)
        if path.exists() and path.read_bytes() == data:
            unchanged += 1
            continue
        path.write_bytes(data)
        written += 1
    deleted = 0
    for path in to_delete:
        if path.exists():
            path.unlink()
            deleted += 1
    print(f"Generated {len(THEMES)} themed grimoires; global-mode={args.global_mode}.")
    print(f"Files: {written} written, {unchanged} unchanged" +
          (f", {deleted} deleted" if to_delete else "") + ".")
    return 0


if __name__ == "__main__":
    sys.exit(main())
