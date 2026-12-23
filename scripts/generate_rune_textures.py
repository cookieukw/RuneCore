#!/usr/bin/env python3
"""Generate the 46 RuneCore rune 3D textures on the real Hytale rune UV atlases.

Why this exists
---------------
Hytale's rune items use two native models:

* ``Items/Runes/Rune_Ability.blockymodel`` (core runes): atlas is 64x64 with the
  carved table body, the 30x30 rune socket at (32, 0), and the 26x26 glow-rune
  overlay at (4, 38).
* ``Items/Runes/Rune_Modifier.blockymodel`` (support/passive runes): atlas is
  96x32 with the carved body/octagon socket at (32, 0) and the 26x26 overlay
  glyph at (58, 0).

Older textures (and especially the fantasy/expansion batches) were either
composited with the wrong atlas, built from a 64x64 icon as if it were a full
sheet, or missed the overlay region entirely. This script paints every rune
from the real UV layout:

1. carved dark-teal stone base matching the model's alpha silhouette;
2. the rune's 64x64 item icon scaled into the UV socket;
3. a clean glowing glyph silhouette in the model's overlay UV region, derived
   from the original vector SVG when available (18 classic runes) or extracted
   from the icon colours (remaining runes).

Item icons are read from ``Common/Icons/Items/RuneCore/{Runes/Core,Runes/Support,Passives}``
and are preserved as-is; only the 3D atlas textures are generated. Requires Pillow
and Inkscape (for the classic vector glyphs).

Usage:
    python3 scripts/generate_rune_textures.py
    python3 scripts/generate_rune_textures.py --check
"""
from __future__ import annotations

import argparse
import colorsys
import json
import math
import re
import subprocess
import sys
import tempfile
from pathlib import Path

from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
ICONS_ROOT = ROOT / "src/main/resources/Common/Icons/Items/RuneCore"
SVG_DIR = ROOT / "icons/runes"
ITEM_DIR = ROOT / "src/main/resources/Server/Item/Items/Custom"
OUT_DIR = ROOT / "src/main/resources/Common/Items/Runes/Rune_Textures"

# Exact opaque silhouette of the native Rune_Ability.blockymodel atlas (64x64)
# and Rune_Modifier.blockymodel atlas (96x32), expressed as per-row x intervals.
# The transparent gaps are UV seams between the model faces, so they must stay
# transparent in the generated PNG.
ABILITY_MASK = [
    [(0, 31), (39, 54)], [(0, 31), (38, 55)], [(0, 31), (37, 56)], [(0, 31), (36, 57)],
    [(0, 31), (35, 58)], [(0, 31), (34, 59)], [(0, 31), (33, 60)], [(0, 61)],
    [(32, 61)], [(32, 61)], [(0, 61)], [(0, 61)], [(0, 61)], [(0, 61)],
    [(0, 61)], [(0, 61)], [(0, 61)], [(0, 61)], [(0, 61)], [(0, 61)],
    [(0, 61)], [(0, 61)], [(0, 61)], [(0, 8), (22, 31), (33, 60)],
    [(0, 8), (22, 31), (34, 59)], [(0, 8), (22, 31), (35, 58)],
    [(0, 8), (22, 31), (36, 57)], [(0, 8), (22, 31), (37, 56)],
    [(0, 8), (22, 31), (38, 55)], [(0, 8), (22, 31), (39, 54)],
    [(0, 8), (22, 57)], [(0, 8), (22, 57)], [(0, 8), (22, 57)],
    [(0, 8), (22, 57)], [(0, 8), (22, 57)], [(0, 8), (22, 57)],
    [(32, 57)], [(32, 57)], [(32, 44)], [(32, 44)], [(32, 44)],
    [(32, 44)], [(32, 44)], [(32, 44)], [(32, 44)], [(32, 44)],
]
MODIFIER_MASK = [
    [(0, 31), (39, 50)], [(0, 31), (38, 51)], [(0, 31), (37, 52)], [(0, 31), (36, 53)],
    [(0, 31), (35, 54)], [(0, 31), (34, 55)], [(0, 31), (33, 56)], [(0, 57)],
    [(0, 57)], [(0, 57)], [(0, 57)], [(0, 57)], [(0, 57)], [(0, 57)],
    [(0, 57)], [(0, 57)], [(0, 57)], [(0, 8), (22, 57)], [(0, 8), (22, 57)],
    [(0, 8), (22, 31), (33, 56)], [(0, 8), (22, 31), (34, 55)],
    [(0, 8), (22, 31), (35, 54)], [(0, 8), (22, 31), (36, 53)],
    [(0, 8), (22, 31), (37, 52)], [(0, 8), (22, 31), (38, 51)],
    [(0, 8), (22, 31), (39, 50)], [(0, 8), (22, 53)], [(0, 8), (22, 53)],
    [(32, 53)], [(32, 53)], [(32, 53)], [(32, 53)],
]

STONE = [
    (8, 19, 17), (10, 24, 22), (13, 30, 27), (17, 37, 33),
    (22, 47, 42), (29, 59, 53), (38, 74, 66), (51, 92, 82),
]


def h32(x: int, y: int, seed: int) -> int:
    v = (x * 374761393 + y * 668265263 + seed * 1442695040888963407) & 0xFFFFFFFF
    v = (v ^ (v >> 13)) * 1274126177 & 0xFFFFFFFF
    return v ^ (v >> 16)


def build_mask(width: int, height: int, rows) -> list[list[bool]]:
    mask = [[False] * width for _ in range(height)]
    for y, runs in enumerate(rows):
        for a, b in runs:
            for x in range(a, b + 1):
                mask[y][x] = True
    return mask


def stone_base(width: int, height: int, rows, seed: int):
    mask = build_mask(width, height, rows)
    im = Image.new("RGBA", (width, height), (0, 0, 0, 0))
    px = im.load()
    patches = {}
    for by in range(0, height, 4):
        for bx in range(0, width, 4):
            patches[(bx, by)] = h32(bx, by, seed) % 5
    for y in range(height):
        for x in range(width):
            if not mask[y][x]:
                continue
            n = h32(x, y, seed)
            idx = 2 + (patches[(x // 4 * 4, y // 4 * 4)] % 3)
            if y < 4:
                idx += 1
            up = y == 0 or not mask[y - 1][x]
            left = x == 0 or not mask[y][x - 1]
            down = y == height - 1 or not mask[y + 1][x]
            right = x == width - 1 or not mask[y][x + 1]
            if up or left:
                idx += 2
            if down or right:
                idx -= 1
            if up and left:
                idx += 1
            if down and right:
                idx -= 1
            if (x * 3 + y * 5) % 37 == 0:
                idx -= 1
            idx = max(0, min(len(STONE) - 1, idx))
            r, g, b = STONE[idx]
            d = (n >> 16) % 3 - 1
            px[x, y] = (max(0, min(255, r + d)), max(0, min(255, g + d)),
                        max(0, min(255, b + d)), 255)
    return im, mask


def render_vector_glyph(stem: str, tmp: Path):
    svg = (SVG_DIR / f"{stem}.svg").read_text()
    stripped = re.sub(r"<image\b[^>]*/>", "", svg, flags=re.S)
    # The clean circular rune icons carry a frosted disc background; strip it so
    # only the glowing glyph reaches the model overlay.
    stripped = re.sub(r'<circle cx="32" cy="32" r="26"[^>]*/>', "", stripped)
    if "<path" not in stripped:
        return None
    svg_path = tmp / f"{stem}_glyph.svg"
    png_path = tmp / f"{stem}_glyph.png"
    svg_path.write_text(stripped)
    try:
        subprocess.run(
            ["inkscape", str(svg_path), "--export-type=png",
             f"--export-filename={png_path}", "--export-width=64", "--export-height=64"],
            check=True, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL,
        )
    except (OSError, subprocess.CalledProcessError):
        return None
    return Image.open(png_path).convert("RGBA")


def extract_raster_glyph(im: Image.Image, rmax=18.0, vth=0.48, sth=0.18, vwhite=0.66):
    """Extract a clean bright glyph silhouette from a 64x64 item icon."""
    im = im.convert("RGBA")
    w, h = im.size
    cx, cy = (w - 1) / 2, (h - 1) / 2
    candidates = set()
    values = {}
    for y in range(h):
        for x in range(w):
            r, g, b, a = im.getpixel((x, y))
            if a < 128 or math.hypot(x - cx, y - cy) > rmax:
                continue
            _, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            if v > vth and (s > sth or v > vwhite):
                candidates.add((x, y))
                values[(x, y)] = (r, g, b)
    # Remove tiny stray sparkles / outer-ring fragments by connected component size.
    seen = set()
    keep = set()
    for start in list(candidates):
        if start in seen:
            continue
        stack = [start]
        comp = []
        while stack:
            q = stack.pop()
            if q in seen or q not in candidates:
                continue
            seen.add(q)
            comp.append(q)
            x, y = q
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nxt = (x + dx, y + dy)
                if nxt in candidates and nxt not in seen:
                    stack.append(nxt)
        if len(comp) >= 6:
            keep.update(comp)
    out = Image.new("RGBA", im.size, (0, 0, 0, 0))
    dst = out.load()
    for x, y in keep:
        r, g, b = values[(x, y)]
        rr = min(255, int(r * 1.04 + 8))
        gg = min(255, int(g * 1.04 + 8))
        bb = min(255, int(b * 1.04 + 8))
        if min(r, g, b) > 180:
            rr, gg, bb = min(255, r + 15), min(255, g + 15), min(255, b + 15)
        dst[x, y] = (rr, gg, bb, 255)
    return out


def fit_icon(icon: Image.Image, size: int) -> Image.Image:
    icon = icon.convert("RGBA")
    bbox = icon.getchannel("A").getbbox()
    if not bbox:
        return Image.new("RGBA", (size, size), (0, 0, 0, 0))
    crop = icon.crop(bbox)
    scale = min(size / crop.width, size / crop.height)
    nw = max(1, round(crop.width * scale))
    nh = max(1, round(crop.height * scale))
    small = crop.resize((nw, nh), Image.Resampling.LANCZOS)
    out = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    out.alpha_composite(small, ((size - nw) // 2, (size - nh) // 2))
    return out


def paste_icon_into_socket(base: Image.Image, icon: Image.Image, box, socket_box, mask):
    x0, y0, x1, y1 = socket_box
    px = base.load()
    cx, cy = (x0 + x1 - 1) / 2, (y0 + y1 - 1) / 2
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            if not (0 <= x < base.width and 0 <= y < base.height and mask[y][x]):
                continue
            d = math.hypot(x - cx, y - cy)
            px[x, y] = (4, 10, 11, 255) if d < 10 else (6, 14, 15, 255)
    bx, by, size = box
    art = fit_icon(icon, size)
    ap = art.load()
    for yy in range(size):
        for xx in range(size):
            r, g, b, a = ap[xx, yy]
            x, y = bx + xx, by + yy
            if a <= 0 or not (0 <= x < base.width and 0 <= y < base.height and mask[y][x]):
                continue
            if a >= 255:
                px[x, y] = (r, g, b, 255)
            else:
                br, bg, bb, _ = px[x, y]
                af = a / 255.0
                px[x, y] = (int(r * af + br * (1 - af)),
                            int(g * af + bg * (1 - af)),
                            int(b * af + bb * (1 - af)), 255)


def fit_glyph(glyph: Image.Image, size: int) -> Image.Image:
    g = glyph.convert("RGBA")
    solid = g.getchannel("A").point(lambda v: 255 if v >= 72 else 0)
    bbox = solid.getbbox()
    if not bbox:
        return Image.new("RGBA", (size, size), (0, 0, 0, 0))
    crop = g.crop(bbox)
    scale = min(size / crop.width, size / crop.height)
    nw = max(1, round(crop.width * scale))
    nh = max(1, round(crop.height * scale))
    small = crop.resize((nw, nh), Image.Resampling.LANCZOS)
    out = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    out.alpha_composite(small, ((size - nw) // 2, (size - nh) // 2))
    return out


def paste_glow(base: Image.Image, glyph: Image.Image, box, glyph_size=21):
    bx, by, size = box
    g = fit_glyph(glyph, glyph_size)
    ox = bx + (size - glyph_size) // 2
    oy = by + (size - glyph_size) // 2
    gp = g.load()
    px = base.load()
    for yy in range(glyph_size):
        for xx in range(glyph_size):
            r, gg, b, a = gp[xx, yy]
            if a < 90:
                continue
            x, y = ox + xx, oy + yy
            if 0 <= x < base.width and 0 <= y < base.height:
                px[x, y] = (r, gg, b, 255)


def generate_one(stem: str, model: str, icon: Image.Image, glyph: Image.Image) -> Image.Image:
    seed = h32(len(stem), sum(ord(c) for c in stem), 1)
    if model == "Ability":
        base, mask = stone_base(64, 64, ABILITY_MASK, seed)
        paste_icon_into_socket(base, icon, (32, 0, 30), (32, 0, 61, 29), mask)
        paste_glow(base, glyph, (4, 38, 26))
        return base
    base, mask = stone_base(96, 32, MODIFIER_MASK, seed)
    paste_icon_into_socket(base, icon, (32, 0, 26), (32, 0, 57, 25), mask)
    paste_glow(base, glyph, (58, 0, 26))
    return base


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true",
                        help="verify generated textures match the files on disk")
    args = parser.parse_args()

    items = sorted(list(ITEM_DIR.glob("RuneCore_Rune_*.json")) +
                   list(ITEM_DIR.glob("RuneCore_Passive_*.json")))
    if len(items) != 46:
        print(f"expected 46 rune item JSONs, found {len(items)}", file=sys.stderr)
        return 1

    with tempfile.TemporaryDirectory(prefix="runecore-rune-glyphs-") as tmpdir:
        tmp = Path(tmpdir)
        changed = 0
        generated = 0
        with tempfile.TemporaryDirectory(prefix="runecore-rune-out-") as outdir:
            out_root = Path(outdir)
            for item_path in items:
                data = json.loads(item_path.read_text())
                stem = item_path.stem
                model = "Modifier" if "Modifier" in data.get("Model", "") else "Ability"
                expected_slot = "Support" if model == "Modifier" else "Core"
                if data.get("Ability", {}).get("Slot") != expected_slot:
                    print(f"slot/model mismatch for {stem}: {data.get('Ability', {}).get('Slot')} / {model}",
                          file=sys.stderr)
                    return 1
                tex_name = Path(data["Texture"]).name
                if tex_name != f"{stem}.png":
                    print(f"unexpected texture name for {stem}: {tex_name}", file=sys.stderr)
                    return 1
                if stem.startswith("RuneCore_Passive_"):
                    icon_dir = ICONS_ROOT / "Passives"
                elif expected_slot == "Core":
                    icon_dir = ICONS_ROOT / "Runes" / "Core"
                else:
                    icon_dir = ICONS_ROOT / "Runes" / "Support"
                icon = Image.open(icon_dir / f"{stem}.png").convert("RGBA")
                glyph = render_vector_glyph(stem, tmp) or extract_raster_glyph(icon)
                atlas = generate_one(stem, model, icon, glyph)
                target = OUT_DIR / tex_name
                tmp_target = out_root / tex_name
                atlas.save(tmp_target, format="PNG", optimize=False)
                generated += 1
                if args.check:
                    if not target.exists() or target.read_bytes() != tmp_target.read_bytes():
                        print(f"drift: {target.relative_to(ROOT)}", file=sys.stderr)
                        changed += 1
                else:
                    if not target.exists() or target.read_bytes() != tmp_target.read_bytes():
                        target.write_bytes(tmp_target.read_bytes())
                        changed += 1
        if args.check:
            if changed:
                print(f"{changed}/{generated} rune 3D textures out of date", file=sys.stderr)
                return 1
            print(f"Rune 3D textures up to date ({generated} files).")
            return 0
        print(f"Generated {generated} rune 3D textures ({changed} updated).")
        return 0


if __name__ == "__main__":
    raise SystemExit(main())
