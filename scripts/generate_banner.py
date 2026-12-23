#!/usr/bin/env python3
"""Generate the RuneCore collection banner (docs/assets/banner.png).

Clean, flat inventory-board style overview containing every RuneCore category:
9 grimoires, 25 spells, 46 runes (27 core + 11 support + 8 passive), 26 status
effects, 9 world-magic icons, 20 essences, 26 potions, 7 RuneAlchemy icons and
6 spell projectiles. It is drawn from scratch with Pillow using the project's
own icon files.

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

W, H = 3106, 1232
S = 2  # supersampling factor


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
IVORY = (226, 220, 208)
MUTED = (128, 143, 162)
STEEL = (96, 118, 146)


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
    total = sum(d.textlength(ch, font=fnt) for ch in text) + P(spacing) * max(0, len(text) - 1)
    for ch in text:
        d.text((x, y), ch, font=fnt, fill=fill, anchor="la")
        x += d.textlength(ch, font=fnt) + P(spacing)
    return total / S


def draw_panel(d: ImageDraw.ImageDraw, box: tuple[int, int, int, int], title: str, count: int) -> None:
    x, y, w, h = box
    d.rounded_rectangle((P(x), P(y), P(x + w), P(y + h)), radius=P(9),
                        fill=PANEL, outline=PANEL_BORDER, width=max(2, P(1.1)))
    d.rounded_rectangle((P(x + 4), P(y + 4), P(x + w - 4), P(y + h - 4)), radius=P(6),
                        outline=PANEL_LINE + (70,), width=max(1, P(1)))
    # title with small brass diamond marker
    mx, my = x + 28, y + 32
    d.polygon([(P(mx), P(my - 5)), (P(mx + 5), P(my)), (P(mx), P(my + 5)), (P(mx - 5), P(my))], fill=GOLD)
    ft = font(FONT_LABEL, 25)
    draw_spaced(d, (x + 42, y + 22), title.upper(), ft, GOLD, 1.6)
    fc = font(FONT_LABEL, 18)
    d.text((P(x + w - 22), P(y + 34)), str(count), font=fc, fill=MUTED, anchor="rm")


def draw_slot(d: ImageDraw.ImageDraw, x: float, y: float, cell: float, icon: Path,
              pad_ratio: float = 0.14) -> None:
    d.rounded_rectangle((P(x), P(y), P(x + cell), P(y + cell)), radius=P(5),
                        fill=SLOT, outline=SLOT_BORDER + (255,), width=max(1, P(1.1)))
    pad = cell * pad_ratio
    size = cell - pad * 2
    try:
        icon_im = Image.open(icon).convert("RGBA")
    except Exception:
        return
    target_px = P(size)
    icon_im = icon_im.resize((target_px, target_px), Image.Resampling.LANCZOS)
    SLOT_ICONS.append((icon_im, P(x + pad), P(y + pad)))


def draw_grid(d: ImageDraw.ImageDraw, x: float, y: float, icons: list[Path], cols: int,
              cell: float, gap: float, pad_ratio: float = 0.14) -> tuple[float, float]:
    for i, icon in enumerate(icons):
        r, c = divmod(i, cols)
        draw_slot(d, x + c * (cell + gap), y + r * (cell + gap), cell, icon, pad_ratio)
    w, h = grid_size(len(icons), cols, cell, gap)
    return w, h


def grid_size(n: int, cols: int, cell: float, gap: float) -> tuple[float, float]:
    rows = math.ceil(n / cols) if n else 0
    return cols * cell + max(0, cols - 1) * gap, rows * cell + max(0, rows - 1) * gap


def group_label(d: ImageDraw.ImageDraw, x: float, y: float, text: str, width: float) -> None:
    fg = font(FONT_LABEL, 16)
    tw = draw_spaced(d, (x, y), text, fg, MUTED, 1.8)
    line_x = x + tw + 12
    if line_x < x + width - 8:
        d.line([(P(line_x), P(y + 11)), (P(x + width), P(y + 11))],
               fill=SLOT_BORDER + (255,), width=max(1, P(1)))


def logo_mark(height: int) -> Image.Image:
    raw = Image.open(ICONS / "logo" / "runecore-logo.png").convert("RGB")
    arr = list(raw.getdata())
    out = Image.new("RGBA", raw.size, (0, 0, 0, 0))
    px = out.load()
    w, h = raw.size
    for y in range(h):
        for x in range(w):
            r, g, b = arr[y * w + x]
            lum = max(r, g, b)
            a = int(max(0.0, min(1.0, (lum - 46.0) / 120.0)) ** 1.4 * 255)
            if a:
                px[x, y] = (244, 234, 212, a)
    side = P(height)
    return out.resize((side, side), Image.Resampling.LANCZOS)


def draw_header(d: ImageDraw.ImageDraw) -> None:
    bx, by, bs = 54, 32, 102
    d.rounded_rectangle((P(bx), P(by), P(bx + bs), P(by + bs)), radius=P(10),
                        fill=(18, 26, 38), outline=(112, 97, 67), width=max(2, P(1.2)))
    logo = logo_mark(80)
    SLOT_ICONS.append((logo, P(bx + (bs - 80) / 2), P(by + (bs - 80) / 2)))

    fx = bx + bs + 30
    f_title = font(FONT_TITLE, 92)
    d.text((P(fx), P(by + 2)), "RuneCore", font=f_title, fill=GOLD, anchor="la")

    ly = 164
    d.line([(P(54), P(ly)), (P(W / 2 - 20), P(ly))], fill=PANEL_LINE, width=max(1, P(1.1)))
    d.line([(P(W / 2 + 20), P(ly)), (P(W - 54), P(ly))], fill=PANEL_LINE, width=max(1, P(1.1)))
    d.polygon([(P(W / 2), P(ly - 7)), (P(W / 2 + 9), P(ly)), (P(W / 2), P(ly + 7)), (P(W / 2 - 9), P(ly))],
              outline=GOLD, width=max(1, P(1.2)))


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

    margin = 54
    gap = 22
    top = 190

    # ---------- Row 1 ----------
    row1_h = 630
    grim_w = 404
    spells_w = 584
    runes_w = 790
    right_w = W - margin * 2 - grim_w - spells_w - runes_w - gap * 3  # 1154

    # Grimoires (3x3)
    gx = margin
    draw_panel(d, (gx, top, grim_w, row1_h), "Grimoires", len(cats["grimoires"]))
    gw, gh = grid_size(len(cats["grimoires"]), 3, 112, 12)
    draw_grid(d, gx + (grim_w - gw) / 2, top + 66 + (row1_h - 88 - gh) / 2,
              cats["grimoires"], 3, 112, 12, pad_ratio=0.05)

    # Spells (5x5)
    sx = gx + grim_w + gap
    sw_, sh_ = grid_size(len(cats["spells"]), 5, 100, 10)
    draw_panel(d, (sx, top, spells_w, row1_h), "Spells", len(cats["spells"]))
    draw_grid(d, sx + (spells_w - sw_) / 2, top + 66 + (row1_h - 88 - sh_) / 2,
              cats["spells"], 5, 100, 10, pad_ratio=0.075)

    # Runes column: Core on top, Support + Passive below
    rx = sx + spells_w + gap
    core_h = 330
    draw_panel(d, (rx, top, runes_w, core_h), "Core runes", len(cats["core"]))
    cw_, ch_ = grid_size(len(cats["core"]), 9, 76, 7)
    draw_grid(d, rx + (runes_w - cw_) / 2, top + 68 + (core_h - 94 - ch_) / 2,
              cats["core"], 9, 76, 7, pad_ratio=0.14)

    sp_y = top + core_h + gap
    sp_h = row1_h - core_h - gap
    draw_panel(d, (rx, sp_y, runes_w, sp_h), "Support & passive",
               len(cats["support"]) + len(cats["passive"]))
    support_w, _ = grid_size(len(cats["support"]), 6, 66, 8)
    passive_w, _ = grid_size(len(cats["passive"]), 4, 66, 8)
    sub_gap = 20
    total_sub = support_w + sub_gap + passive_w
    sub_x = rx + (runes_w - total_sub) / 2
    label_y = sp_y + 66
    group_label(d, sub_x, label_y, "SUPPORT", support_w)
    group_label(d, sub_x + support_w + sub_gap, label_y, "PASSIVE", passive_w)
    grid_y = label_y + 34
    draw_grid(d, sub_x, grid_y, cats["support"], 6, 66, 8, pad_ratio=0.15)
    draw_grid(d, sub_x + support_w + sub_gap, grid_y, cats["passive"], 4, 66, 8, pad_ratio=0.15)

    # Right column: Status effects + World magic & RuneAlchemy
    rgx = rx + runes_w + gap
    status_h = 252
    draw_panel(d, (rgx, top, right_w, status_h), "Status effects", len(cats["status"]))
    stw, sth = grid_size(len(cats["status"]), 13, 78, 8)
    draw_grid(d, rgx + (right_w - stw) / 2, top + 64 + (status_h - 84 - sth) / 2,
              cats["status"], 13, 78, 8, pad_ratio=0.10)

    rel_y = top + status_h + gap
    rel_h = row1_h - status_h - gap
    draw_panel(d, (rgx, rel_y, right_w, rel_h), "World magic & RuneAlchemy",
               len(cats["world"]) + len(cats["alchemy"]))
    w_cell, w_gap = 104, 12
    world_w, _ = grid_size(len(cats["world"]), 5, w_cell, w_gap)
    alch_w, _ = grid_size(len(cats["alchemy"]), 4, w_cell, w_gap)
    rel_sub_gap = 24
    rel_total = world_w + rel_sub_gap + alch_w
    rel_x = rgx + (right_w - rel_total) / 2
    rel_label_y = rel_y + 68
    group_label(d, rel_x, rel_label_y, "WORLD MAGIC", world_w)
    group_label(d, rel_x + world_w + rel_sub_gap, rel_label_y, "RUNEALCHEMY", alch_w)
    rel_grid_y = rel_label_y + 36
    draw_grid(d, rel_x, rel_grid_y, cats["world"], 5, w_cell, w_gap, pad_ratio=0.13)
    draw_grid(d, rel_x + world_w + rel_sub_gap, rel_grid_y, cats["alchemy"], 4, w_cell, w_gap, pad_ratio=0.13)

    # ---------- Row 2 ----------
    row2_y = top + row1_h + gap
    row2_h = 362
    ess_w, pot_w, proj_w = 1092, 1404, 458

    # Essences (10x2)
    ex = margin
    draw_panel(d, (ex, row2_y, ess_w, row2_h), "Essences", len(cats["essences"]))
    ew_, eh_ = grid_size(len(cats["essences"]), 10, 96, 8)
    draw_grid(d, ex + (ess_w - ew_) / 2, row2_y + 64 + (row2_h - 84 - eh_) / 2,
              cats["essences"], 10, 96, 8, pad_ratio=0.12)

    # Potions (13x2)
    px = ex + ess_w + gap
    draw_panel(d, (px, row2_y, pot_w, row2_h), "Potions", len(cats["potions"]))
    pw_, ph_ = grid_size(len(cats["potions"]), 13, 98, 6)
    draw_grid(d, px + (pot_w - pw_) / 2, row2_y + 64 + (row2_h - 84 - ph_) / 2,
              cats["potions"], 13, 98, 6, pad_ratio=0.12)

    # Spell projectiles (3x2)
    prx = px + pot_w + gap
    draw_panel(d, (prx, row2_y, proj_w, row2_h), "Spell projectiles", len(cats["projectiles"]))
    prw, prh = grid_size(len(cats["projectiles"]), 3, 130, 10)
    draw_grid(d, prx + (proj_w - prw) / 2, row2_y + 64 + (row2_h - 84 - prh) / 2,
              cats["projectiles"], 3, 130, 10, pad_ratio=0.05)

    # subtle outer frame
    d.rounded_rectangle((P(18), P(18), P(W - 18), P(H - 18)), radius=P(10),
                        outline=PANEL_LINE + (140,), width=max(1, P(1)))

    img = Image.alpha_composite(img, overlay)
    for icon_im, px_, py_ in SLOT_ICONS:
        img.alpha_composite(icon_im, (px_, py_))

    return img.resize((W, H), Image.Resampling.LANCZOS)


def main() -> int:
    banner = build().convert("RGB")
    OUT.parent.mkdir(parents=True, exist_ok=True)
    banner.save(OUT, format="PNG", optimize=True)
    print(f"Wrote {OUT} ({banner.width}x{banner.height}, {OUT.stat().st_size / 1024:.0f} KB)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
