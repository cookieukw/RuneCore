#!/usr/bin/env python3
"""Generate the 25 RuneCore grimoire-spell icons and their gallery contact sheet.

Spell icons use the clean circular rune glyphs stored in ``icons/runes/``:
each 64x64 vector rune is rasterized to a crisp 128x128 transparent medallion.

Outputs:
  * icons/spells/<spell-id>.png (25 RGBA icons, 128x128)
  * icons/gallery/gallery_spells.png (5x5 contact sheet, same dark cells as
    the other gallery sheets)

Usage:
    python3 scripts/generate_spell_icons.py
    python3 scripts/generate_spell_icons.py --check
"""
from __future__ import annotations

import argparse
import io
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
RUNE_SVG_DIR = ROOT / "icons/runes"
RUNE_PNG_DIR = ROOT / "src/main/resources/Common/Icons/Items/RuneCore/Runes/Core"
OUT_DIR = ROOT / "icons/spells"
GALLERY_OUT = ROOT / "icons/gallery/gallery_spells.png"
SIZE = 128
GALLERY_CELL = 64
GALLERY_PADDING = 8
GALLERY_COLS = 5
GALLERY_BG = (24, 25, 32, 255)
GALLERY_CELL_BG = (34, 37, 48, 255)

# spell id -> clean rune asset stem (icons/runes/<stem>.svg)
SPELLS = [
    ("fireball", "RuneCore_Rune_Searing"),
    ("toxic_bolt", "RuneCore_Rune_Venomous"),
    ("frost_bolt", "RuneCore_Rune_Cascade"),
    ("mend", "RuneCore_Rune_Channeling"),
    ("entangling_roots", "RuneCore_Rune_Roots"),
    ("toxic_spores", "RuneCore_Rune_Spores"),
    ("lightning_shock", "RuneCore_Rune_Shock"),
    ("ice_lance", "RuneCore_Rune_Lance"),
    ("wind_blade", "RuneCore_Rune_Zephyr"),
    ("corruption_orb", "RuneCore_Rune_Corruption"),
    ("healing_aura", "RuneCore_Rune_Aura"),
    ("vulnerable_mark", "RuneCore_Rune_Hex"),
    ("healing_totem", "RuneCore_Rune_Sanctuary"),
    ("slowness_totem", "RuneCore_Rune_Mire"),
    ("chain_lightning", "RuneCore_Rune_Arc"),
    ("frost_nova", "RuneCore_Rune_Nova"),
    ("purify", "RuneCore_Rune_Cleanse"),
    ("tornado", "RuneCore_Rune_Tempest"),
    ("blizzard", "RuneCore_Rune_Glacier"),
    ("thorns", "RuneCore_Rune_Bramble"),
    ("vine_prison", "RuneCore_Rune_Vine"),
    ("fire_trap", "RuneCore_Rune_Cinder"),
    ("flamethrower", "RuneCore_Rune_Inferno"),
    ("summon", "RuneCore_Rune_Beast"),
    ("void_portal", "RuneCore_Rune_Rift"),
]


def render_rune_svg(svg_path: Path, size: int) -> Image.Image:
    """Rasterize a rune SVG icon at size x size."""
    try:
        import cairo
        import gi
        gi.require_version("Rsvg", "2.0")
        from gi.repository import Rsvg

        handle = Rsvg.Handle.new_from_file(str(svg_path))
        surface = cairo.ImageSurface(cairo.FORMAT_ARGB32, size, size)
        ctx = cairo.Context(surface)
        viewport = Rsvg.Rectangle()
        viewport.x = 0
        viewport.y = 0
        viewport.width = size
        viewport.height = size
        handle.render_document(ctx, viewport)
        buf = io.BytesIO()
        surface.write_to_png(buf)
        buf.seek(0)
        return Image.open(buf).convert("RGBA")
    except Exception:
        try:
            with tempfile.TemporaryDirectory(prefix="runecore-spell-icons-") as tmp:
                out = Path(tmp) / f"{svg_path.stem}.png"
                subprocess.run(
                    ["inkscape", str(svg_path), "--export-type=png",
                     f"--export-filename={out}", f"--export-width={size}", f"--export-height={size}"],
                    check=True, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL,
                )
                return Image.open(out).convert("RGBA")
        except Exception:
            fallback = RUNE_PNG_DIR / f"{svg_path.stem}.png"
            if not fallback.exists():
                raise RuntimeError(f"Cannot render {svg_path} and fallback {fallback} is missing")
            return Image.open(fallback).convert("RGBA").resize((size, size), Image.Resampling.LANCZOS)


def png_bytes(img: Image.Image) -> bytes:
    buf = io.BytesIO()
    img.save(buf, format="PNG", optimize=True)
    return buf.getvalue()


def gallery_image(icons: list[Image.Image]) -> Image.Image:
    rows = (len(icons) + GALLERY_COLS - 1) // GALLERY_COLS
    cell_total = GALLERY_CELL + GALLERY_PADDING * 2
    width = GALLERY_COLS * cell_total + GALLERY_PADDING
    height = rows * cell_total + GALLERY_PADDING
    canvas = Image.new("RGBA", (width, height), GALLERY_BG)
    for idx, icon in enumerate(icons):
        row, col = divmod(idx, GALLERY_COLS)
        x = GALLERY_PADDING + col * cell_total
        y = GALLERY_PADDING + row * cell_total
        cell = Image.new("RGBA", (cell_total - GALLERY_PADDING, cell_total - GALLERY_PADDING), GALLERY_CELL_BG)
        canvas.paste(cell, (x, y))
        thumb = icon.resize((GALLERY_CELL, GALLERY_CELL), Image.Resampling.LANCZOS)
        canvas.paste(thumb, (x + GALLERY_PADDING, y + GALLERY_PADDING), thumb)
    return canvas


def build_outputs() -> dict[Path, bytes]:
    if len(SPELLS) != 25 or len({s[0] for s in SPELLS}) != 25:
        raise RuntimeError("SPELLS must contain exactly 25 unique spell ids")
    outputs: dict[Path, bytes] = {}
    icons = []
    for spell_id, rune_stem in SPELLS:
        svg_path = RUNE_SVG_DIR / f"{rune_stem}.svg"
        if not svg_path.exists():
            raise RuntimeError(f"Missing rune SVG for {spell_id}: {svg_path}")
        icon = render_rune_svg(svg_path, SIZE)
        icons.append(icon)
        outputs[OUT_DIR / f"{spell_id}.png"] = png_bytes(icon)
    outputs[GALLERY_OUT] = png_bytes(gallery_image(icons))
    return outputs


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true", help="verify generated icons without writing")
    args = parser.parse_args()
    outputs = build_outputs()
    changed = 0
    for path, data in outputs.items():
        same = path.exists() and path.read_bytes() == data
        if same:
            continue
        changed += 1
        if not args.check:
            path.parent.mkdir(parents=True, exist_ok=True)
            path.write_bytes(data)
    if args.check:
        if changed:
            print(f"{changed}/{len(outputs)} spell icons out of date", file=sys.stderr)
            return 1
        print(f"Spell icons up to date ({len(outputs)} files).")
        return 0
    print(f"Generated {len(outputs)} spell icon files ({changed} updated).")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
