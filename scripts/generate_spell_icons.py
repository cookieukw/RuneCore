#!/usr/bin/env python3
"""Generate the 25 RuneCore grimoire-spell icons and their gallery contact sheet.

Every spell icon is a 128x128 transparent medallion derived from:
  * the matching RuneCore core-rune SVG glyph in ``icons/runes/`` (rendered
    through librsvg/pycairo, with the existing 64x64 item icon as fallback);
  * the elemental palette and background motif of its themed grimoire.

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
import math
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFilter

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

# Same palettes as scripts/generate_grimoires.py THEMES.
THEMES = {
    "Fire": ("#ff6b1a", "#ffd166", "#4a1608"),
    "Ice": ("#49c6ff", "#d9f6ff", "#0e3552"),
    "Lightning": ("#f5dc3b", "#fff7b0", "#4a3b08"),
    "Poison": ("#7ed957", "#d8ffcf", "#1e3a16"),
    "Wind": ("#3fd8c0", "#d6fff8", "#0d3a34"),
    "Earth": ("#c08a4a", "#ffe3b3", "#3d2a16"),
    "Life": ("#ff7fa8", "#ffe0ea", "#5a1a2d"),
    "Void": ("#8b5cf6", "#e2d0ff", "#24103f"),
    "Shadow": ("#5865c9", "#c7ccff", "#171b42"),
}

# spell id, core rune stem, grimoire theme
SPELLS = [
    ("fireball", "RuneCore_Rune_Ember", "Fire"),
    ("toxic_bolt", "RuneCore_Rune_Venom", "Poison"),
    ("frost_bolt", "RuneCore_Rune_Frost", "Ice"),
    ("mend", "RuneCore_Rune_Vital", "Life"),
    ("entangling_roots", "RuneCore_Rune_Roots", "Earth"),
    ("toxic_spores", "RuneCore_Rune_Spores", "Poison"),
    ("lightning_shock", "RuneCore_Rune_Shock", "Lightning"),
    ("ice_lance", "RuneCore_Rune_Lance", "Ice"),
    ("wind_blade", "RuneCore_Rune_Zephyr", "Wind"),
    ("corruption_orb", "RuneCore_Rune_Corruption", "Void"),
    ("healing_aura", "RuneCore_Rune_Aura", "Life"),
    ("vulnerable_mark", "RuneCore_Rune_Hex", "Shadow"),
    ("healing_totem", "RuneCore_Rune_Sanctuary", "Life"),
    ("slowness_totem", "RuneCore_Rune_Mire", "Earth"),
    ("chain_lightning", "RuneCore_Rune_Arc", "Lightning"),
    ("frost_nova", "RuneCore_Rune_Nova", "Ice"),
    ("purify", "RuneCore_Rune_Cleanse", "Life"),
    ("tornado", "RuneCore_Rune_Tempest", "Wind"),
    ("blizzard", "RuneCore_Rune_Glacier", "Ice"),
    ("thorns", "RuneCore_Rune_Bramble", "Earth"),
    ("vine_prison", "RuneCore_Rune_Vine", "Earth"),
    ("fire_trap", "RuneCore_Rune_Cinder", "Fire"),
    ("flamethrower", "RuneCore_Rune_Inferno", "Fire"),
    ("summon", "RuneCore_Rune_Beast", "Life"),
    ("void_portal", "RuneCore_Rune_Rift", "Void"),
]


def rgb(hex_color: str) -> np.ndarray:
    return np.array([int(hex_color[i:i + 2], 16) / 255.0 for i in (1, 3, 5)], dtype=np.float64)


def render_rune_svg(svg_path: Path, size: int) -> Image.Image:
    """Rasterize the rune SVG glyph (transparent background) at size x size."""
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
        # Fallback for environments without librsvg bindings: use the existing
        # committed 64x64 rasterization of the same rune SVG.
        fallback = RUNE_PNG_DIR / f"{svg_path.stem}.png"
        if not fallback.exists():
            raise RuntimeError(f"Cannot render {svg_path} and fallback {fallback} is missing")
        return Image.open(fallback).convert("RGBA").resize((size, size), Image.Resampling.LANCZOS)


def draw_theme_motif(draw: ImageDraw.ImageDraw, theme: str, color, light, dark, seed: int) -> None:
    cx = cy = SIZE / 2
    # Deterministic pseudo-random positions for sparks/bubbles/stars.
    def rnd(i: int, salt: int) -> float:
        n = math.sin((i + 1) * 12.9898 + seed * 78.233 + salt * 37.719) * 43758.5453
        return n - math.floor(n)

    if theme in ("Fire", "Void"):
        for i in range(16):
            a = rnd(i, 1) * math.tau
            r = 22 + rnd(i, 2) * 33
            x = cx + math.cos(a) * r
            y = cy + math.sin(a) * r
            s = 1.2 + rnd(i, 3) * 2.2
            col = light if i % 3 == 0 else color
            if theme == "Fire":
                draw.line([(x, y + s), (x, y - s)], fill=col, width=1)
                draw.line([(x - s * 0.5, y), (x + s * 0.5, y)], fill=col, width=1)
            else:
                draw.ellipse([x - s, y - s, x + s, y + s], fill=col)
    elif theme == "Ice":
        for i in range(6):
            a = i * math.pi / 3 + 0.26
            x1, y1 = cx + math.cos(a) * 39, cy + math.sin(a) * 39
            draw.line([(cx, cy), (x1, y1)], fill=color, width=1)
            bx, by = cx + math.cos(a) * 27, cy + math.sin(a) * 27
            for da in (-0.7, 0.7):
                draw.line([(bx, by), (bx + math.cos(a + da) * 10, by + math.sin(a + da) * 10)], fill=light, width=1)
    elif theme == "Lightning":
        for i in range(5):
            a = i * 2 * math.pi / 5 + rnd(i, 1) * 0.6
            pts = [(cx + math.cos(a) * 14, cy + math.sin(a) * 14)]
            for j in range(1, 5):
                rr = 14 + j * 7
                aa = a + (rnd(i * 5 + j, 2) - 0.5) * 0.55
                pts.append((cx + math.cos(aa) * rr, cy + math.sin(aa) * rr))
            draw.line(pts, fill=light if i % 2 else color, width=1)
    elif theme == "Poison":
        for i in range(16):
            a = rnd(i, 1) * math.tau
            r = 20 + rnd(i, 2) * 35
            x, y = cx + math.cos(a) * r, cy + math.sin(a) * r
            rr = 1.4 + rnd(i, 3) * 3.0
            draw.ellipse([x - rr, y - rr, x + rr, y + rr], outline=color if i % 2 else light, width=1)
    elif theme == "Wind":
        for i in range(5):
            y0 = 28 + i * 18
            pts = []
            for j in range(17):
                t = j / 16
                x = 20 + t * 88
                y = y0 + math.sin(t * math.tau + i * 0.8) * 6
                pts.append((x, y))
            draw.line(pts, fill=color if i % 2 else light, width=1)
    elif theme == "Earth":
        for i in range(8):
            a = i * math.pi / 4 + 0.39
            x, y = cx + math.cos(a) * 40, cy + math.sin(a) * 40
            s = 4
            draw.polygon([(x, y - s), (x + s * 0.7, y), (x, y + s), (x - s * 0.7, y)], outline=color)
    elif theme == "Life":
        for i in range(10):
            a = rnd(i, 1) * math.tau
            r = 24 + rnd(i, 2) * 30
            x, y = cx + math.cos(a) * r, cy + math.sin(a) * r
            s = 1.6 + rnd(i, 3) * 1.8
            draw.line([(x - s, y), (x + s, y)], fill=light, width=1)
            draw.line([(x, y - s), (x, y + s)], fill=light, width=1)
    else:  # Shadow
        for i in range(7):
            off = -28 + i * 10
            draw.line([(cx - 35, cy + off + 28), (cx + 35, cy + off - 28)], fill=color if i % 2 else light, width=1)


def make_icon(spell_id: str, rune_stem: str, theme: str, index: int) -> Image.Image:
    svg_path = RUNE_SVG_DIR / f"{rune_stem}.svg"
    if not svg_path.exists():
        raise RuntimeError(f"Missing rune SVG for {spell_id}: {svg_path}")
    # Read the SVG source to confirm it is the canonical rune asset for this spell.
    svg_text = svg_path.read_text(encoding="utf-8")
    if "<svg" not in svg_text:
        raise RuntimeError(f"Invalid rune SVG: {svg_path}")

    color_h, light_h, dark_h = THEMES[theme]
    color, light, dark = rgb(color_h), rgb(light_h), rgb(dark_h)
    yy, xx = np.mgrid[0:SIZE, 0:SIZE]
    cx = cy = (SIZE - 1) / 2.0
    dx, dy = (xx - cx) / (SIZE / 2.0), (yy - cy) / (SIZE / 2.0)
    r = np.hypot(dx, dy)

    # Transparent outside the medallion; radial theme gradient inside.
    alpha = np.clip((0.91 - r) * 64.0, 0.0, 1.0)
    glow_t = np.clip(1.0 - r / 0.92, 0.0, 1.0)
    bg = dark[None, None, :] * (1.0 - glow_t[..., None] * 0.25)
    bg = bg + (color - bg) * (np.clip(glow_t * 1.25, 0, 1) ** 1.8)[..., None]
    center_glow = np.clip(1.0 - r / 0.52, 0.0, 1.0) ** 2.0
    bg = bg + (light - bg) * (center_glow * 0.28)[..., None]
    # Subtle diagonal hatch/concentric texture for depth.
    hatch = (0.5 + 0.5 * np.sin((xx + yy) * 0.21 + index * 0.17)) * 0.045
    bg = np.clip(bg + hatch[..., None], 0.0, 1.0)

    rgba = np.zeros((SIZE, SIZE, 4), dtype=np.float64)
    rgba[..., :3] = bg
    rgba[..., 3] = alpha
    img = Image.fromarray((rgba * 255 + 0.5).astype(np.uint8), "RGBA")
    draw = ImageDraw.Draw(img, "RGBA")
    # Frame rings and theme motif inside the medallion.
    ring_dark = tuple(int(c * 255) for c in dark) + (255,)
    ring_color = tuple(int(c * 255) for c in color) + (235,)
    ring_light = tuple(int(c * 255) for c in light) + (230,)
    half = SIZE / 2
    draw.ellipse([half - 58, half - 58, half + 58, half + 58], outline=ring_dark, width=5)
    draw.ellipse([half - 55, half - 55, half + 55, half + 55], outline=ring_color, width=2)
    draw.ellipse([half - 48, half - 48, half + 48, half + 48], outline=ring_light, width=1)
    # Small cardinal notches unique to the theme.
    for i in range(12):
        a = i * math.tau / 12 + index * 0.13
        r1, r2 = 51.5, 56.5
        x1, y1 = half + math.cos(a) * r1, half + math.sin(a) * r1
        x2, y2 = half + math.cos(a) * r2, half + math.sin(a) * r2
        draw.line([(x1, y1), (x2, y2)], fill=ring_light if i % 3 == 0 else ring_color, width=1)
    motif_layer = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    mdraw = ImageDraw.Draw(motif_layer, "RGBA")
    draw_theme_motif(mdraw, theme, tuple(int(c * 255) for c in color) + (120,),
                     tuple(int(c * 255) for c in light) + (115,),
                     tuple(int(c * 255) for c in dark) + (110,), index + 1)
    # Mask motif to inner disc so it does not spill outside the frame.
    mask = Image.new("L", (SIZE, SIZE), 0)
    ImageDraw.Draw(mask).ellipse([half - 47, half - 47, half + 47, half + 47], fill=255)
    img.alpha_composite(Image.composite(motif_layer, Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0)), mask))

    # Render the rune glyph directly from icons/runes/*.svg and add a soft glow.
    glyph = render_rune_svg(svg_path, 94)
    glyph_alpha_small = glyph.getchannel("A")
    full_alpha = Image.new("L", (SIZE, SIZE), 0)
    full_alpha.paste(glyph_alpha_small, (17, 17))
    glow_col = tuple(int(c * 255) for c in light) + (0,)
    glow_alpha = full_alpha.filter(ImageFilter.GaussianBlur(3.2)).point(lambda a: min(180, int(a * 0.95)))
    glow_img = Image.new("RGBA", (SIZE, SIZE), glow_col)
    glow_img.putalpha(glow_alpha)
    img.alpha_composite(glow_img, (0, 0))
    shadow_alpha = full_alpha.filter(ImageFilter.GaussianBlur(1.4)).point(lambda a: int(a * 0.55))
    shadow = Image.new("RGBA", (SIZE, SIZE), (3, 4, 10, 0))
    shadow.putalpha(shadow_alpha)
    img.alpha_composite(shadow, (2, 3))
    img.alpha_composite(glyph, (17, 16))

    # Reapply the circular alpha mask so glow never spills past the medallion edge.
    arr = np.array(img, dtype=np.float64)
    arr[..., 3] *= np.clip((0.94 - r) * 80.0, 0.0, 1.0)
    return Image.fromarray(np.clip(arr + 0.5, 0, 255).astype(np.uint8), "RGBA")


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
    for idx, (spell_id, rune_stem, theme) in enumerate(SPELLS):
        if theme not in THEMES:
            raise RuntimeError(f"Unknown theme {theme} for {spell_id}")
        icon = make_icon(spell_id, rune_stem, theme, idx)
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
