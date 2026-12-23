#!/usr/bin/env python3
"""Generate the RuneCore collection banner (docs/assets/banner.png).

The banner is an inventory-style overview containing every RuneCore category:
9 grimoires, 25 spells, 46 runes (27 core + 11 support + 8 passive), 26 status
effects, 9 world-magic icons, 20 essences, 26 potions, 7 RuneAlchemy icons and
6 spell projectiles. It is drawn from scratch with Pillow using the project's
own icon files.

Usage:
    python3 scripts/generate_banner.py
"""
from __future__ import annotations

import math
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parent.parent
ICONS = ROOT / "icons"
RES_ICONS = ROOT / "src/main/resources/Common/Icons/Items/RuneCore"
OUT = ROOT / "docs/assets/banner.png"

W, H = 3106, 1404
S = 2  # supersampling factor

FONT_SANS = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
FONT_SANS_BOLD = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
FONT_SERIF_BOLD = "/usr/share/fonts/truetype/dejavu/DejaVuSerif-Bold.ttf"

GOLD = (232, 196, 124)
GOLD_DIM = (160, 128, 74)
STEEL = (110, 140, 176)
STEEL_LIGHT = (170, 190, 214)
TEXT = (226, 230, 238)
MUTED = (132, 150, 174)
BG_TOP = (9, 14, 26)
BG_BOTTOM = (15, 26, 43)
PANEL = (17, 27, 43, 242)
PANEL_BORDER = (84, 108, 142, 255)
PANEL_INNER = (160, 128, 74, 85)
SLOT_TOP = (30, 43, 64)
SLOT_BOTTOM = (20, 30, 46)
SLOT_BORDER = (74, 97, 126)

ACCENTS = {
    "grimoires": (176, 138, 236),
    "spells": (112, 174, 236),
    "runes": (232, 190, 104),
    "status": (104, 196, 176),
    "world": (238, 154, 92),
    "alchemy": (146, 206, 132),
    "essences": (112, 198, 210),
    "potions": (228, 118, 138),
    "projectiles": (238, 160, 94),
    "hero": GOLD,
}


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


def make_background() -> Image.Image:
    w, h = W * S, H * S
    yy = np.linspace(0.0, 1.0, h, dtype=np.float32)[:, None]
    xx = np.linspace(0.0, 1.0, w, dtype=np.float32)[None, :]
    top = np.array(BG_TOP, dtype=np.float32)[None, None, :]
    bottom = np.array(BG_BOTTOM, dtype=np.float32)[None, None, :]
    arr = top * (1.0 - yy[..., None]) + bottom * yy[..., None]
    arr = np.repeat(arr, w, axis=1) if arr.shape[1] == 1 else arr

    # soft colored glows
    glows = [
        (0.08, 0.05, 0.42, (58, 86, 140), 0.55),
        (0.86, 0.12, 0.36, (120, 84, 180), 0.34),
        (0.55, 0.96, 0.44, (30, 108, 118), 0.30),
        (0.96, 0.86, 0.34, (168, 114, 46), 0.32),
    ]
    for cx, cy, radius, color, strength in glows:
        dx = (xx - cx) * (w / h)
        dy = yy - cy
        dist = np.sqrt(dx * dx + dy * dy)
        falloff = np.clip(1.0 - dist / radius, 0.0, 1.0) ** 2.1
        c = np.array(color, dtype=np.float32)[None, None, :]
        arr += c * (falloff * strength)[..., None]

    arr = np.clip(arr, 0, 255).astype(np.uint8)
    rgba = np.zeros((h, w, 4), dtype=np.uint8)
    rgba[..., :3] = arr
    rgba[..., 3] = 255
    img = Image.fromarray(rgba, "RGBA")

    # subtle geometric lattice + particles
    overlay = Image.new("RGBA", (w, h), (0, 0, 0, 0))
    d = ImageDraw.Draw(overlay)
    step = P(92)
    for x in range(-h, w + h, step):
        d.line([(x, 0), (x + h, h)], fill=(120, 150, 190, 10), width=max(1, P(1)))
        d.line([(x, 0), (x - h, h)], fill=(120, 150, 190, 8), width=max(1, P(1)))
    # deterministic star specks
    rng = np.random.default_rng(20261223)
    for _ in range(170):
        x = int(rng.integers(0, w))
        y = int(rng.integers(0, h))
        r = int(rng.integers(1, 4) * S)
        shade = int(rng.integers(60, 150))
        col = (min(255, shade + 30), min(255, shade + 40), min(255, shade + 50), int(rng.integers(35, 95)))
        d.ellipse((x - r, y - r, x + r, y + r), fill=col)
    img = Image.alpha_composite(img, overlay)
    return img


def draw_spaced(d: ImageDraw.ImageDraw, xy: tuple[float, float], text: str,
                fnt: ImageFont.FreeTypeFont, fill, spacing: float, anchor: str = "la") -> float:
    x, y = xy[0] * S, xy[1] * S
    total = sum(d.textlength(ch, font=fnt) for ch in text) + P(spacing) * max(0, len(text) - 1)
    if anchor.startswith("m"):
        x -= total / 2
    elif anchor.startswith("r"):
        x -= total
    for ch in text:
        d.text((x, y), ch, font=fnt, fill=fill, anchor="l" + anchor[1:])
        x += d.textlength(ch, font=fnt) + P(spacing)
    return total / S


def draw_panel(d: ImageDraw.ImageDraw, box: tuple[int, int, int, int], title: str,
               count: int, accent: tuple[int, int, int], subtitle: str | None = None) -> tuple[int, int, int, int]:
    x, y, w, h = box
    r = P(16)
    d.rounded_rectangle((P(x), P(y), P(x + w), P(y + h)), radius=r, fill=PANEL,
                        outline=PANEL_BORDER, width=max(2, P(1.5)))
    d.rounded_rectangle((P(x + 5), P(y + 5), P(x + w - 5), P(y + h - 5)), radius=P(12),
                        outline=PANEL_INNER, width=max(1, P(1)))
    # top accent glow strip
    d.rounded_rectangle((P(x + 18), P(y + 12), P(x + 18 + 72), P(y + 16)), radius=P(2), fill=accent + (235,))
    # title
    ft = font(FONT_SANS_BOLD, 23)
    tx = x + 22
    draw_spaced(d, (tx, y + 24), title.upper(), ft, accent, 2.4)
    # count pill (right side)
    fc = font(FONT_SANS_BOLD, 17)
    cnt_text = str(count)
    tw = d.textlength(cnt_text, font=fc) / S
    pill_w = max(40, tw + 26)
    pill_x = x + w - 20 - pill_w
    d.rounded_rectangle((P(pill_x), P(y + 20), P(pill_x + pill_w), P(y + 50)), radius=P(15),
                        fill=accent + (42,), outline=accent + (180,), width=max(1, P(1.2)))
    d.text((P(pill_x + pill_w / 2), P(y + 35)), cnt_text, font=fc, fill=accent, anchor="mm")
    if subtitle:
        fs = font(FONT_SANS, 14)
        d.text((P(tx), P(y + 54)), subtitle, font=fs, fill=MUTED, anchor="la")
    return x, y, w, h


def draw_slot(d: ImageDraw.ImageDraw, x: float, y: float, cell: float, icon: Path,
              accent: tuple[int, int, int], pad_ratio: float = 0.16) -> None:
    # vertical-ish two-tone slot background
    top = P(y)
    bottom = P(y + cell)
    d.rounded_rectangle((P(x), top, P(x + cell), bottom), radius=P(11),
                        fill=SLOT_TOP + (255,), outline=SLOT_BORDER + (255,), width=max(1, P(1.4)))
    # bottom shade + accent foot
    d.rounded_rectangle((P(x + 6), P(y + cell - 11), P(x + cell - 6), P(y + cell - 6)), radius=P(3),
                        fill=accent + (120,))
    # tiny top highlight
    d.line([(P(x + 9), P(y + 5)), (P(x + cell - 9), P(y + 5))],
           fill=(150, 176, 208, 55), width=max(1, P(1)))
    pad = cell * pad_ratio
    size = cell - pad * 2
    try:
        icon_im = Image.open(icon).convert("RGBA")
    except Exception:
        return
    target_px = P(size)
    icon_im = icon_im.resize((target_px, target_px), Image.Resampling.LANCZOS)
    # composite with alpha on the main canvas later (we draw slots onto an overlay)
    SLOT_ICONS.append((icon_im, P(x + pad), P(y + pad)))


SLOT_ICONS: list[tuple[Image.Image, int, int]] = []


def draw_grid(d: ImageDraw.ImageDraw, x: float, y: float, icons: list[Path], cols: int,
              cell: float, gap: float, accent: tuple[int, int, int], pad_ratio: float = 0.16) -> tuple[float, float]:
    for i, icon in enumerate(icons):
        r, c = divmod(i, cols)
        draw_slot(d, x + c * (cell + gap), y + r * (cell + gap), cell, icon, accent, pad_ratio)
    rows = math.ceil(len(icons) / cols) if icons else 0
    w = cols * cell + max(0, cols - 1) * gap
    h = rows * cell + max(0, rows - 1) * gap
    return w, h


def grid_size(n: int, cols: int, cell: float, gap: float) -> tuple[float, float]:
    rows = math.ceil(n / cols) if n else 0
    return cols * cell + max(0, cols - 1) * gap, rows * cell + max(0, rows - 1) * gap


def group_label(d: ImageDraw.ImageDraw, x: float, y: float, text: str, accent, width: float) -> None:
    fg = font(FONT_SANS_BOLD, 15)
    tw = draw_spaced(d, (x, y), text, fg, accent, 2.0)
    line_x = x + tw + 14
    if line_x < x + width - 10:
        d.line([(P(line_x), P(y + 10)), (P(x + width), P(y + 10))], fill=accent + (80,), width=max(1, P(1)))


def logo_mark(height: int) -> Image.Image:
    raw = Image.open(ICONS / "logo" / "runecore-logo.png").convert("RGB")
    arr = np.asarray(raw, dtype=np.float32)
    lum = arr.max(axis=2)
    # remove the dark navy background, keep the bright mark and tint it warm white
    alpha = np.clip((lum - 46.0) / 120.0, 0.0, 1.0)
    alpha = (alpha ** 1.4) * 255.0
    out = np.zeros((arr.shape[0], arr.shape[1], 4), dtype=np.uint8)
    out[..., 0] = 248
    out[..., 1] = 240
    out[..., 2] = 220
    out[..., 3] = np.clip(alpha, 0, 255).astype(np.uint8)
    im = Image.fromarray(out, "RGBA")
    side = P(height)
    return im.resize((side, side), Image.Resampling.LANCZOS)


def draw_header(d: ImageDraw.ImageDraw, cats: dict[str, list[Path]]) -> None:
    # logo badge
    bx, by, bs = 54, 34, 118
    d.rounded_rectangle((P(bx), P(by), P(bx + bs), P(by + bs)), radius=P(22),
                        fill=(20, 31, 50, 245), outline=GOLD_DIM + (255,), width=max(2, P(1.6)))
    d.rounded_rectangle((P(bx + 6), P(by + 6), P(bx + bs - 6), P(by + bs - 6)), radius=P(17),
                        outline=(220, 180, 100, 70), width=max(1, P(1)))
    logo = logo_mark(92)
    # queue logo for compositing after main draw
    SLOT_ICONS.append((logo, P(bx + (bs - 92) / 2), P(by + (bs - 92) / 2)))

    tx = bx + bs + 30
    # small overline
    draw_spaced(d, (tx, by + 8), "ELEMENTAL MAGIC FOR HYTALE", font(FONT_SANS_BOLD, 17), STEEL, 3.4)
    # title
    f_title = font(FONT_SERIF_BOLD, 74)
    d.text((P(tx), P(by + 30)), "RuneCore", font=f_title, fill=GOLD, anchor="la")
    # subtitle / counts line
    counts = (
        f"{len(cats['spells'])} SPELLS  ·  {len(cats['core']) + len(cats['support']) + len(cats['passive'])} RUNES"
        f"  ·  {len(cats['grimoires'])} GRIMOIRES  ·  {len(cats['essences'])} ESSENCES"
        f"  ·  {len(cats['potions'])} POTIONS  ·  {len(cats['status'])} EFFECTS"
        f"  ·  {len(cats['world'])} RELICS  ·  {len(cats['alchemy'])} RUNEALCHEMY"
        f"  ·  {len(cats['projectiles'])} PROJECTILES"
    )
    draw_spaced(d, (tx, by + 114), counts, font(FONT_SANS_BOLD, 16), MUTED, 1.2)

    # version badge at right
    bw, bh = 236, 76
    bx2 = W - 54 - bw
    by2 = by + 20
    d.rounded_rectangle((P(bx2), P(by2), P(bx2 + bw), P(by2 + bh)), radius=P(18),
                        fill=(24, 36, 56, 240), outline=GOLD_DIM + (220,), width=max(2, P(1.4)))
    d.text((P(bx2 + bw / 2), P(by2 + 25)), "VERSION 2.0.0", font=font(FONT_SANS_BOLD, 22), fill=GOLD, anchor="mm")
    d.text((P(bx2 + bw / 2), P(by2 + 53)), "PRE-RELEASE", font=font(FONT_SANS, 14), fill=MUTED, anchor="mm")

    # separator with center diamond
    ly = 170
    d.line([(P(54), P(ly)), (P(W / 2 - 22), P(ly))], fill=GOLD_DIM + (180,), width=max(1, P(1.4)))
    d.line([(P(W / 2 + 22), P(ly)), (P(W - 54), P(ly))], fill=GOLD_DIM + (180,), width=max(1, P(1.4)))
    d.polygon([(P(W / 2), P(ly - 8)), (P(W / 2 + 10), P(ly)), (P(W / 2), P(ly + 8)), (P(W / 2 - 10), P(ly))],
              outline=GOLD + (255,), width=max(1, P(1.5)))


def draw_hero(d: ImageDraw.ImageDraw, box: tuple[int, int, int, int], cats: dict[str, list[Path]]) -> None:
    x, y, w, h = box
    accent = ACCENTS["hero"]
    total_pieces = sum(len(v) for v in cats.values())
    draw_panel(d, box, "Collection overview", total_pieces, accent)
    # decorative concentric rings
    cx, cy = x + w - 150, y + h / 2
    for radius, alpha in ((190, 26), (140, 36), (92, 48), (52, 66)):
        d.ellipse((P(cx - radius), P(cy - radius), P(cx + radius), P(cy + radius)),
                  outline=accent + (alpha,), width=max(1, P(1.4)))
    for ang in range(0, 360, 45):
        a = math.radians(ang)
        r1, r2 = 150, 178
        d.line([(P(cx + math.cos(a) * r1), P(cy + math.sin(a) * r1)),
                (P(cx + math.cos(a) * r2), P(cy + math.sin(a) * r2))], fill=accent + (54,), width=max(1, P(1.2)))
    logo = logo_mark(116)
    SLOT_ICONS.append((logo, P(cx - 58), P(cy - 58)))

    tx = x + 34
    d.text((P(tx), P(y + 82)), "THE COMPLETE", font=font(FONT_SANS_BOLD, 18), fill=STEEL)
    d.text((P(tx), P(y + 108)), "ELEMENTAL", font=font(FONT_SERIF_BOLD, 52), fill=TEXT)
    d.text((P(tx), P(y + 172)), "COLLECTION", font=font(FONT_SERIF_BOLD, 52), fill=GOLD)
    d.line([(P(tx), P(y + 246)), (P(tx + 330), P(y + 246))], fill=GOLD_DIM + (160,), width=max(1, P(1.2)))
    lines = [
        f"{len(cats['spells'])} spells · {len(cats['core'])} core runes · {len(cats['support'])} supports · {len(cats['passive'])} passives",
        f"{len(cats['grimoires'])} themed grimoires · {len(cats['essences'])} essences · {len(cats['potions'])} potions",
        f"{len(cats['world'])} world relics · {len(cats['alchemy'])} rune-alchemy icons · {len(cats['projectiles'])} projectiles · {len(cats['status'])} effects",
    ]
    fy = y + 274
    for line in lines:
        d.text((P(tx), P(fy)), line, font=font(FONT_SANS, 18), fill=STEEL_LIGHT)
        fy += 34
    d.text((P(tx), P(y + h - 64)), "Everything crafted, drawn and animated from scratch.", font=font(FONT_SANS, 16), fill=MUTED)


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

    img = make_background()
    overlay = Image.new("RGBA", img.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(overlay)

    draw_header(d, cats)

    margin = 54
    gap = 22
    top = 194

    # ---------- Row 1 ----------
    row1_h = 632
    grim_w = 352
    spells_w = 584
    runes_w = 790
    right_w = W - margin * 2 - grim_w - spells_w - runes_w - gap * 3  # 1206

    # Grimoires (3x3)
    gx = margin
    draw_panel(d, (gx, top, grim_w, row1_h), "Grimoires", len(cats["grimoires"]), ACCENTS["grimoires"],
               "Nine themed spellbooks")
    cell, cgap = 96, 10
    gw, gh = grid_size(len(cats["grimoires"]), 3, cell, cgap)
    draw_grid(d, gx + (grim_w - gw) / 2, top + 132 + (row1_h - 160 - gh) / 2,
              cats["grimoires"], 3, cell, cgap, ACCENTS["grimoires"], pad_ratio=0.06)
    f_cap = font(FONT_SANS, 14)
    d.text((P(gx + grim_w / 2), P(top + row1_h - 36)), "ABSORB TO UNLOCK ALL SPELLS", font=font(FONT_SANS_BOLD, 12),
           fill=MUTED, anchor="mm")

    # Spells (5x5)
    sx = gx + grim_w + gap
    sw_, sh_ = grid_size(len(cats["spells"]), 5, 102, 10)
    spells_panel_h = max(row1_h, 52 + sh_ + 40)
    draw_panel(d, (sx, top, spells_w, spells_panel_h), "Spells", len(cats["spells"]), ACCENTS["spells"],
               "25 grimoire spells")
    draw_grid(d, sx + (spells_w - sw_) / 2, top + 76 + (spells_panel_h - 90 - sh_) / 2,
              cats["spells"], 5, 102, 10, ACCENTS["spells"], pad_ratio=0.075)

    # Runes column (Core on top, Support + Passive below)
    rx = sx + spells_w + gap
    core_h = 330
    draw_panel(d, (rx, top, runes_w, core_h), "Core runes", len(cats["core"]), ACCENTS["runes"],
               "Weapon abilities")
    cw_, ch_ = grid_size(len(cats["core"]), 9, 74, 8)
    draw_grid(d, rx + (runes_w - cw_) / 2, top + 76 + (core_h - 92 - ch_) / 2,
              cats["core"], 9, 74, 8, ACCENTS["runes"], pad_ratio=0.14)

    sp_y = top + core_h + gap
    sp_h = row1_h - core_h - gap
    draw_panel(d, (rx, sp_y, runes_w, sp_h), "Support & passive", len(cats["support"]) + len(cats["passive"]),
               ACCENTS["runes"], None)
    inner_x = rx + 24
    label_y = sp_y + 62
    # two groups side by side
    support_w, _ = grid_size(len(cats["support"]), 6, 66, 8)
    passive_w, _ = grid_size(len(cats["passive"]), 4, 66, 8)
    sub_gap = 22
    total_sub = support_w + sub_gap + passive_w
    sub_x = rx + (runes_w - total_sub) / 2
    group_label(d, sub_x, label_y, "SUPPORT · " + str(len(cats["support"])), ACCENTS["runes"], support_w)
    group_label(d, sub_x + support_w + sub_gap, label_y, "PASSIVE · " + str(len(cats["passive"])),
                ACCENTS["runes"], passive_w)
    grid_y = label_y + 36
    draw_grid(d, sub_x, grid_y, cats["support"], 6, 66, 8, ACCENTS["runes"], pad_ratio=0.15)
    draw_grid(d, sub_x + support_w + sub_gap, grid_y, cats["passive"], 4, 66, 8, ACCENTS["runes"], pad_ratio=0.15)

    # Right column (Status effects on top, World Magic + RuneAlchemy below)
    rgx = rx + runes_w + gap
    status_h = 264
    draw_panel(d, (rgx, top, right_w, status_h), "Status effects", len(cats["status"]), ACCENTS["status"],
               "Buffs & debuffs")
    stw, sth = grid_size(len(cats["status"]), 13, 81, 8)
    draw_grid(d, rgx + (right_w - stw) / 2, top + 76 + (status_h - 92 - sth) / 2,
              cats["status"], 13, 81, 8, ACCENTS["status"], pad_ratio=0.10)

    rel_y = top + status_h + gap
    rel_h = row1_h - status_h - gap
    draw_panel(d, (rgx, rel_y, right_w, rel_h), "World magic & RuneAlchemy",
               len(cats["world"]) + len(cats["alchemy"]), ACCENTS["world"], None)
    w_cell = 102
    w_gap = 12
    world_w, _ = grid_size(len(cats["world"]), 5, w_cell, w_gap)
    alch_w, _ = grid_size(len(cats["alchemy"]), 4, w_cell, w_gap)
    rel_sub_gap = 28
    rel_total = world_w + rel_sub_gap + alch_w
    rel_x = rgx + (right_w - rel_total) / 2
    rel_label_y = rel_y + 62
    group_label(d, rel_x, rel_label_y, "WORLD MAGIC · " + str(len(cats["world"])), ACCENTS["world"], world_w)
    group_label(d, rel_x + world_w + rel_sub_gap, rel_label_y, "RUNEALCHEMY · " + str(len(cats["alchemy"])),
                ACCENTS["alchemy"], alch_w)
    rel_grid_y = rel_label_y + 38
    draw_grid(d, rel_x, rel_grid_y, cats["world"], 5, w_cell, w_gap, ACCENTS["world"], pad_ratio=0.12)
    draw_grid(d, rel_x + world_w + rel_sub_gap, rel_grid_y, cats["alchemy"], 4, w_cell, w_gap,
              ACCENTS["alchemy"], pad_ratio=0.12)

    # ---------- Row 2 ----------
    row2_y = top + row1_h + gap
    ess_w = 604
    pot_w = 806
    proj_w = 518
    hero_w = W - margin * 2 - ess_w - pot_w - proj_w - gap * 3
    ess_h = 52 + 446 + 40
    pot_h = 52 + 438 + 40
    row2_h = max(ess_h, pot_h)

    # Essences (5x4)
    ex = margin
    draw_panel(d, (ex, row2_y, ess_w, row2_h), "Essences", len(cats["essences"]), ACCENTS["essences"],
               "Elemental drops")
    ew_, eh_ = grid_size(len(cats["essences"]), 5, 104, 10)
    draw_grid(d, ex + (ess_w - ew_) / 2, row2_y + 76 + (row2_h - 96 - eh_) / 2,
              cats["essences"], 5, 104, 10, ACCENTS["essences"], pad_ratio=0.12)

    # Potions (7x4)
    px = ex + ess_w + gap
    draw_panel(d, (px, row2_y, pot_w, row2_h), "Potions", len(cats["potions"]), ACCENTS["potions"],
               "Alchemy Bench brews")
    pw_, ph_ = grid_size(len(cats["potions"]), 7, 102, 8)
    draw_grid(d, px + (pot_w - pw_) / 2, row2_y + 76 + (row2_h - 96 - ph_) / 2,
              cats["potions"], 7, 102, 8, ACCENTS["potions"], pad_ratio=0.12)

    # Projectiles (3x2)
    prx = px + pot_w + gap
    draw_panel(d, (prx, row2_y, proj_w, row2_h), "Spell projectiles", len(cats["projectiles"]), ACCENTS["projectiles"],
               "Custom 3D models")
    prw, prh = grid_size(len(cats["projectiles"]), 3, 150, 12)
    draw_grid(d, prx + (proj_w - prw) / 2, row2_y + 76 + (row2_h - 96 - prh) / 2,
              cats["projectiles"], 3, 150, 12, ACCENTS["projectiles"], pad_ratio=0.06)

    # Hero card
    hx = prx + proj_w + gap
    draw_hero(d, (hx, row2_y, hero_w, row2_h), cats)

    # outer subtle border
    d.rounded_rectangle((P(18), P(18), P(W - 18), P(H - 18)), radius=P(22),
                        outline=(180, 146, 86, 120), width=max(1, P(1.4)))

    img = Image.alpha_composite(img, overlay)

    # composite icons on top of slots/panels
    for icon_im, px_, py_ in SLOT_ICONS:
        img.alpha_composite(icon_im, (px_, py_))

    final = img.resize((W, H), Image.Resampling.LANCZOS)
    return final


def main() -> int:
    banner = build().convert("RGB")
    OUT.parent.mkdir(parents=True, exist_ok=True)
    banner.save(OUT, format="PNG", optimize=True)
    print(f"Wrote {OUT} ({banner.width}x{banner.height}, {OUT.stat().st_size / 1024:.0f} KB)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
