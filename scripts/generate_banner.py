#!/usr/bin/env python3
"""Generate the RuneCore collection banner (docs/assets/banner.png).

Clean inventory-board style overview rendered at 3840x2160 (4K / 16:9 Full HD
aspect). It contains every RuneCore category: 9 grimoires, 25 spells, 46 runes
(27 core + 11 support + 8 passive), 26 status effects, 9 world-magic icons,
20 essences, 26 potions, 7 RuneAlchemy icons and 6 spell projectiles. Drawn
from scratch with Pillow using the project's own icon files.

Usage:
    python3 scripts/generate_banner.py
"""
from __future__ import annotations

import math
import shutil
import subprocess
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parent.parent
ICONS = ROOT / "icons"
RES_ICONS = ROOT / "src/main/resources/Common/Icons/Items/RuneCore"
OUT = ROOT / "docs/assets/banner.png"

W, H = 3840, 2160
S = 1  # native 4K render


def font_from_family(family: str, fallback: str) -> str:
    if shutil.which("fc-match"):
        try:
            out = subprocess.check_output(
                ["fc-match", "-f", "%{file}", family],
                text=True, stderr=subprocess.DEVNULL,
            ).strip()
            if out and Path(out).exists():
                return out
        except (subprocess.CalledProcessError, OSError):
            pass
    return fallback


FONT_TITLE = font_from_family(
    "Medieval Sharp:style=Bold",
    "/usr/share/fonts/truetype/dejavu/DejaVuSerif-Bold.ttf",
)
FONT_LABEL = font_from_family(
    "Brunson",
    "/usr/share/fonts/truetype/lato/Lato-Bold.ttf",
)

# Restrained palette: flat midnight charcoal, muted brass/ivory, slate borders.
BG = (13, 20, 31)
PANEL = (19, 27, 39)
PANEL_BORDER = (63, 78, 96)
PANEL_LINE = (112, 97, 67)
SLOT = (25, 34, 47)
SLOT_BORDER = (49, 63, 81)
GOLD = (222, 190, 132)
MUTED = (128, 143, 162)


def font(path: str, size: float) -> ImageFont.FreeTypeFont:
    return ImageFont.truetype(path, max(1, int(round(size * S))))


def P(v: float) -> int:
    return int(round(v * S))


def files(folder: Path, pattern: str = "*.png") -> list[Path]:
    return sorted(p for p in folder.glob(pattern) if p.is_file())


def load_categories() -> dict[str, list[Path]]:
    return {
        "grimoires": files(ICONS / "grimoires", "RuneCore_Grimoire_*.png"),
        "spells": files(ICONS / "spells"),
        "core": files(RES_ICONS / "Runes/Core"),
        "support": files(RES_ICONS / "Runes/Support"),
        "passive": files(RES_ICONS / "Passives"),
        "status": files(ICONS / "128x"),
        "world": files(ICONS / "worldmagic"),
        "alchemy": files(ICONS / "runealchemy"),
        "essences": files(ICONS / "essences"),
        "potions": files(ICONS / "potions"),
        "projectiles": files(ICONS / "projectiles"),
    }


SLOT_ICONS: list[tuple[Image.Image, int, int]] = []


def draw_spaced(d: ImageDraw.ImageDraw, xy: tuple[float, float], text: str,
                fnt: ImageFont.FreeTypeFont, fill, spacing: float) -> float:
    x, y = xy[0] * S, xy[1] * S
    total = 0.0
    for ch in text:
        d.text((x, y), ch, font=fnt, fill=fill, anchor="la")
        adv = d.textlength(ch, font=fnt)
        x += adv + P(spacing)
        total += adv + P(spacing)
    return (total - P(spacing)) / S if text else 0.0


def draw_panel(d: ImageDraw.ImageDraw, box: tuple[int, int, int, int], title: str) -> None:
    x, y, w, h = box
    d.rounded_rectangle((P(x), P(y), P(x + w), P(y + h)), radius=P(12),
                        fill=PANEL, outline=PANEL_BORDER, width=max(1, P(1.6)))
    d.rounded_rectangle((P(x + 6), P(y + 6), P(x + w - 6), P(y + h - 6)), radius=P(8),
                        outline=PANEL_LINE + (65,), width=max(1, P(1.2)))
    ft = font(FONT_LABEL, 30)
    draw_spaced(d, (x + 28, y + 24), title.upper(), ft, GOLD, 2.0)


def draw_slot(d: ImageDraw.ImageDraw, x: float, y: float, cell: float, icon: Path,
              pad_ratio: float = 0.14) -> None:
    d.rounded_rectangle((P(x), P(y), P(x + cell), P(y + cell)), radius=P(7),
                        fill=SLOT, outline=SLOT_BORDER + (255,), width=max(1, P(1.5)))
    pad = cell * pad_ratio
    size = cell - pad * 2
    try:
        icon_im = Image.open(icon).convert("RGBA")
    except Exception:
        return
    target_px = P(size)
    icon_im = icon_im.resize((target_px, target_px), Image.Resampling.LANCZOS)
    SLOT_ICONS.append((icon_im, P(x + pad), P(y + pad)))


def grid_size(n: int, cols: int, cell: float, gap: float) -> tuple[float, float]:
    rows = math.ceil(n / cols) if n else 0
    return cols * cell + max(0, cols - 1) * gap, rows * cell + max(0, rows - 1) * gap


def draw_grid(d: ImageDraw.ImageDraw, x: float, y: float, icons: list[Path], cols: int,
              cell: float, gap: float, pad_ratio: float = 0.14) -> tuple[float, float]:
    for i, icon in enumerate(icons):
        r, c = divmod(i, cols)
        draw_slot(d, x + c * (cell + gap), y + r * (cell + gap), cell, icon, pad_ratio)
    return grid_size(len(icons), cols, cell, gap)


def group_label(d: ImageDraw.ImageDraw, x: float, y: float, text: str) -> None:
    fg = font(FONT_LABEL, 20)
    draw_spaced(d, (x, y), text, fg, MUTED, 2.2)


def logo_mark(height: int) -> Image.Image:
    raw = Image.open(ICONS / "logo" / "runecore-logo.png").convert("RGB")
    w, h = raw.size
    out = Image.new("RGBA", raw.size, (0, 0, 0, 0))
    px = out.load()
    for y in range(h):
        for x in range(w):
            r, g, b = raw.getpixel((x, y))
            lum = max(r, g, b)
            a = int(max(0.0, min(1.0, (lum - 46.0) / 120.0)) ** 1.4 * 255)
            if a:
                px[x, y] = (244, 234, 212, a)
    side = P(height)
    return out.resize((side, side), Image.Resampling.LANCZOS)


def draw_header(d: ImageDraw.ImageDraw) -> None:
    bx, by, bs = 100, 58, 150
    d.rounded_rectangle((P(bx), P(by), P(bx + bs), P(by + bs)), radius=P(14),
                        fill=(18, 26, 38), outline=(112, 97, 67), width=max(1, P(1.8)))
    logo = logo_mark(118)
    SLOT_ICONS.append((logo, P(bx + (bs - 118) / 2), P(by + (bs - 118) / 2)))

    fx = bx + bs + 42
    f_title = font(FONT_TITLE, 150)
    d.text((P(fx), P(by + 4)), "RuneCore", font=f_title, fill=GOLD, anchor="la")

    ly = 258
    d.line([(P(100), P(ly)), (P(W / 2 - 28), P(ly))], fill=PANEL_LINE, width=max(1, P(1.6)))
    d.line([(P(W / 2 + 28), P(ly)), (P(W - 100), P(ly))], fill=PANEL_LINE, width=max(1, P(1.6)))
    d.polygon([(P(W / 2), P(ly - 11)), (P(W / 2 + 13), P(ly)), (P(W / 2), P(ly + 11)), (P(W / 2 - 13), P(ly))],
              outline=GOLD, width=max(1, P(1.8)))


def build() -> Image.Image:
    SLOT_ICONS.clear()
    cats = load_categories()
    expect = {
        "grimoires": 9, "spells": 25, "core": 27, "support": 11, "passive": 8,
        "status": 26, "world": 9, "alchemy": 7, "essences": 20, "potions": 26, "projectiles": 6,
    }
    for key, n in expect.items():
        if len(cats[key]) != n:
            raise RuntimeError(f"Expected {n} icons for {key}, found {len(cats[key])}")

    img = Image.new("RGBA", (W * S, H * S), BG + (255,))
    overlay = Image.new("RGBA", img.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(overlay)

    draw_header(d)

    margin = 100
    gap = 30
    top = 290

    # ---------- Row 1 ----------
    row1_h = 1080
    grim_w, spells_w, runes_w = 520, 740, 1020
    right_w = W - margin * 2 - grim_w - spells_w - runes_w - gap * 3  # 1270

    # Grimoires (3x3)
    gx = margin
    draw_panel(d, (gx, top, grim_w, row1_h), "Grimoires")
    gw, gh = grid_size(len(cats["grimoires"]), 3, 140, 12)
    draw_grid(d, gx + (grim_w - gw) / 2, top + 84 + (row1_h - 112 - gh) / 2,
              cats["grimoires"], 3, 140, 12, pad_ratio=0.06)

    # Spells (5x5)
    sx = gx + grim_w + gap
    draw_panel(d, (sx, top, spells_w, row1_h), "Spells")
    sw_, sh_ = grid_size(len(cats["spells"]), 5, 128, 12)
    draw_grid(d, sx + (spells_w - sw_) / 2, top + 84 + (row1_h - 112 - sh_) / 2,
              cats["spells"], 5, 128, 12, pad_ratio=0.075)

    # Runes column: Core on top, Support + Passive below
    rx = sx + spells_w + gap
    core_h = 635
    draw_panel(d, (rx, top, runes_w, core_h), "Core runes")
    cw_, ch_ = grid_size(len(cats["core"]), 7, 120, 10)
    draw_grid(d, rx + (runes_w - cw_) / 2, top + 86 + (core_h - 112 - ch_) / 2,
              cats["core"], 7, 120, 10, pad_ratio=0.14)

    sp_y = top + core_h + gap
    sp_h = row1_h - core_h - gap
    draw_panel(d, (rx, sp_y, runes_w, sp_h), "Support & passive")
    support_w, _ = grid_size(len(cats["support"]), 6, 86, 8)
    passive_w, _ = grid_size(len(cats["passive"]), 4, 86, 8)
    sub_gap = 26
    total_sub = support_w + sub_gap + passive_w
    sub_x = rx + (runes_w - total_sub) / 2
    label_y = sp_y + 86
    group_label(d, sub_x, label_y, "SUPPORT")
    group_label(d, sub_x + support_w + sub_gap, label_y, "PASSIVE")
    grid_y = label_y + 40
    draw_grid(d, sub_x, grid_y, cats["support"], 6, 86, 8, pad_ratio=0.15)
    draw_grid(d, sub_x + support_w + sub_gap, grid_y, cats["passive"], 4, 86, 8, pad_ratio=0.15)

    # Right column: Status effects + World magic + RuneAlchemy
    rgx = rx + runes_w + gap
    status_h = 280
    draw_panel(d, (rgx, top, right_w, status_h), "Status effects")
    stw, sth = grid_size(len(cats["status"]), 13, 84, 8)
    draw_grid(d, rgx + (right_w - stw) / 2, top + 82 + (status_h - 104 - sth) / 2,
              cats["status"], 13, 84, 8, pad_ratio=0.10)

    world_y = top + status_h + gap
    alch_w, alch_h = 4 * 124 + 3 * 12, 2 * 124 + 12
    world_h = row1_h - status_h - gap * 2 - alch_h - 96  # sized so alchemy panel fits nicely
    world_h = max(260, world_h)
    alch_panel_h = row1_h - status_h - gap * 2 - world_h
    # World magic (5x2)
    draw_panel(d, (rgx, world_y, right_w, world_h), "World magic")
    ww, wh = grid_size(len(cats["world"]), 5, 120, 12)
    draw_grid(d, rgx + (right_w - ww) / 2, world_y + 82 + (world_h - 102 - wh) / 2,
              cats["world"], 5, 120, 12, pad_ratio=0.13)

    alch_y = world_y + world_h + gap
    draw_panel(d, (rgx, alch_y, right_w, alch_panel_h), "RuneAlchemy")
    aw, ah = alch_w, alch_h
    draw_grid(d, rgx + (right_w - aw) / 2, alch_y + 74 + (alch_panel_h - 94 - ah) / 2,
              cats["alchemy"], 4, 124, 12, pad_ratio=0.13)

    # ---------- Row 2 ----------
    row2_y = top + row1_h + gap
    row2_h = 700
    ess_w, pot_w, proj_w = 1300, 1710, 570

    # Essences (5x4)
    ex = margin
    draw_panel(d, (ex, row2_y, ess_w, row2_h), "Essences")
    ew_, eh_ = grid_size(len(cats["essences"]), 5, 140, 12)
    draw_grid(d, ex + (ess_w - ew_) / 2, row2_y + 82 + (row2_h - 102 - eh_) / 2,
              cats["essences"], 5, 140, 12, pad_ratio=0.14)

    # Potions (9x3)
    px = ex + ess_w + gap
    draw_panel(d, (px, row2_y, pot_w, row2_h), "Potions")
    pw_, ph_ = grid_size(len(cats["potions"]), 9, 150, 12)
    draw_grid(d, px + (pot_w - pw_) / 2, row2_y + 80 + (row2_h - 100 - ph_) / 2,
              cats["potions"], 9, 150, 12, pad_ratio=0.14)

    # Spell projectiles (2x3)
    prx = px + pot_w + gap
    draw_panel(d, (prx, row2_y, proj_w, row2_h), "Spell projectiles")
    prw, prh = grid_size(len(cats["projectiles"]), 2, 190, 12)
    draw_grid(d, prx + (proj_w - prw) / 2, row2_y + 80 + (row2_h - 100 - prh) / 2,
              cats["projectiles"], 2, 190, 12, pad_ratio=0.05)

    # subtle outer frame
    d.rounded_rectangle((P(28), P(28), P(W - 28), P(H - 28)), radius=P(14),
                        outline=PANEL_LINE + (140,), width=max(1, P(1.4)))

    img = Image.alpha_composite(img, overlay)
    for icon_im, px_, py_ in SLOT_ICONS:
        img.alpha_composite(icon_im, (px_, py_))

    return img


def main() -> int:
    banner = build().convert("RGB")
    OUT.parent.mkdir(parents=True, exist_ok=True)
    banner.save(OUT, format="PNG", optimize=True)
    print(f"Wrote {OUT} ({banner.width}x{banner.height}, {OUT.stat().st_size / 1024:.0f} KB)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
