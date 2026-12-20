#!/usr/bin/env python3
"""Generate the Arcane Staff model, texture and icon.

The old staff was a tiny 8-box model (~57 units tall) using a flat 128x128
texture, while native Hytale staffs are ~140-145 units tall and expose
``R-Attachment``/``Origin_Projectile``/``Origin_Item`` nodes for hand holding
and projectile origins. This generator builds a native-proportioned 18-box
arcane staff (dark violet lacquered shaft, gold/bronze fittings, a glowing
faceted crystal held by two curved prongs) on a packed 256x256 per-face UV
atlas, plus a matching 64x64 diagonal icon.

Outputs:
  * Common/Items/Itemization/RuneCore_Arcane_Staff.blockymodel
  * Common/Items/Itemization/RuneCore_Arcane_Staff_Texture.png (256x256)
  * Common/Icons/Items/RuneCore/RuneAlchemy/RuneCore_Weapon_Arcane_Staff.png (64x64)
  * icons/runealchemy/RuneCore_Weapon_Arcane_Staff.png (gallery copy)

The item icon lives under ``Common/Icons/Items/RuneCore/RuneAlchemy/``. An existing icon
is preserved as editable source art (the procedural icon is only a fallback when the
file is missing), and the ``icons/runealchemy/`` gallery copy is kept byte-identical.

Requires Python 3 with numpy and Pillow.

Usage:
    python3 scripts/generate_arcane_staff_assets.py
    python3 scripts/generate_arcane_staff_assets.py --check
"""
from __future__ import annotations

import argparse
import io
import json
import math
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw

SCRIPT_DIR = Path(__file__).resolve().parent
if str(SCRIPT_DIR) not in sys.path:
    sys.path.insert(0, str(SCRIPT_DIR))
import generate_itemization_assets as G  # packed UV atlas/model/icon helpers

ROOT = SCRIPT_DIR.parent
RES = ROOT / "src/main/resources"
ITEM_JSON = RES / "Server/Item/Items/Custom/Itemization/RuneCore_Weapon_Arcane_Staff.json"
MODEL = RES / "Common/Items/Itemization/RuneCore_Arcane_Staff.blockymodel"
TEXTURE = RES / "Common/Items/Itemization/RuneCore_Arcane_Staff_Texture.png"
ICON = RES / "Common/Icons/Items/RuneCore/RuneAlchemy/RuneCore_Weapon_Arcane_Staff.png"
GALLERY = ROOT / "icons/runealchemy/RuneCore_Weapon_Arcane_Staff.png"

S = 2
ATLAS_SIZE = 256
REGIONS = {
    "shaft": (5, 100, 5),
    "grip": (6, 24, 6),
    "ring": (7, 2, 7),
    "pommel": (6, 6, 6),
    "band": (6, 3, 6),
    "collar": (10, 4, 10),
    "headcore": (7, 6, 7),
    "crystal": (9, 13, 9),
    "prong": (3, 14, 3),
    "shard": (3, 6, 3),
    "spark": (2, 4, 2),
}
BOXES = [
    # name, region key, size, position, rotation (degrees, XYZ)
    ("Pommel", "pommel", (6, 6, 6), (0, -10, 0), None),
    ("Shaft", "shaft", (5, 100, 5), (0, 37, 0), None),
    ("Grip", "grip", (6, 24, 6), (0, 3, 0), None),
    ("Ring_Lower", "ring", (7, 2, 7), (0, -11.5, 0), None),
    ("Ring_Upper", "ring", (7, 2, 7), (0, 15.5, 0), None),
    ("Shaft_Band", "band", (6, 3, 6), (0, 68, 0), None),
    ("Head_Collar", "collar", (10, 4, 10), (0, 89, 0), None),
    ("Head_Core", "headcore", (7, 6, 7), (0, 93, 0), None),
    ("Arcane_Crystal", "crystal", (9, 13, 9), (0, 108, 0), (0, 0, 45)),
    ("Prong_L1", "prong", (3, 14, 3), (-7, 99, 0), (0, 0, 28)),
    ("Prong_L2", "prong", (3, 14, 3), (-11.5, 109, 0), None),
    ("Prong_L3", "prong", (3, 14, 3), (-9.5, 119.5, 0), (0, 0, -30)),
    ("Prong_R1", "prong", (3, 14, 3), (7, 99, 0), (0, 0, -28)),
    ("Prong_R2", "prong", (3, 14, 3), (11.5, 109, 0), None),
    ("Prong_R3", "prong", (3, 14, 3), (9.5, 119.5, 0), (0, 0, 30)),
    ("Crown_Shard", "shard", (3, 6, 3), (0, 121, 0), (0, 45, 45)),
    ("Spark_L", "spark", (2, 4, 2), (-4.8, 121, 1.5), (0, 0, 30)),
    ("Spark_R", "spark", (2, 4, 2), (4.8, 121, -1.5), (0, 0, -30)),
]


def rgb(h):
    return G.rgb(h)


def socket_node(nid, name, pos, is_piece=False):
    return {
        "id": str(nid),
        "name": name,
        "position": {"x": pos[0], "y": pos[1], "z": pos[2]},
        "orientation": {"x": 0, "y": 0, "z": 0, "w": 1},
        "shape": {
            "type": "none",
            "offset": {"x": 0, "y": 0, "z": 0},
            "stretch": {"x": 1, "y": 1, "z": 1},
            "settings": {"isPiece": is_piece},
            "textureLayout": {},
            "unwrapMode": "custom",
            "visible": True,
            "doubleSided": False,
            "shadingMode": "flat",
        },
        "children": [],
    }


def crystal_paint(s, small=False):
    dark, mid, light, hi, accent = rgb("#131f59"), rgb("#2d6fe0"), rgb("#76d8ff"), rgb("#f3fdff"), rgb("#c08aff")
    W, H = s.W, s.H
    u, v = s.X / W, s.Y / H
    n = G.fbm(s.X * 1.1, s.Y * 0.7, 53, 4)
    fac = np.clip((0.46 + 0.34 * (1 - u) + 0.25 * (1 - v) + 0.20 * (n - 0.5)) * 1.15, 0, 1)
    col = G.L3(dark, mid, np.clip(fac * 1.65, 0, 1))
    col = G.L3(col, light, np.clip((fac - 0.48) * 2.05, 0, 1))
    col = G.L3(col, accent, np.clip((fac - 0.78) * 1.8, 0, 0.45))
    shade = {"front": 1.08, "back": 0.88, "left": 0.82, "right": 0.96, "top": 1.20, "bottom": 0.68}.get(s.face, 1.0)
    if not small:
        cx, cy = W / 2, H / 2
        for x0, y0, x1, y1, mode in [
            (cx, 0.4, cx, H - 0.4, "dark"),
            (1.0, H * 0.62, W - 1.0, H * 0.36, "light"),
            (1.0, H * 0.30, W * 0.58, H - 0.6, "dark"),
            (W * 0.72, H * 0.28, W * 0.30, H - 0.8, "light"),
        ]:
            m = s.cov(G.sd_seg(s.X, s.Y, x0, y0, x1, y1, 0.10))
            col = G.L3(col, dark * 0.62 if mode == "dark" else hi, m * (0.48 if mode == "dark" else 0.32))
    s.alb = np.clip(col * shade, 0, 1)
    s.hgt = (n - 0.5) * 0.30 + (1 - u) * 0.20
    glow = np.clip((fac - 0.68) * 2.2, 0, 1)
    s.emi = np.maximum(s.emi, light * (0.55 * glow)[..., None])
    if not small and s.face in ("front", "back"):
        cx, cy = W / 2, H / 2
        hot = np.clip(1 - np.hypot((s.X - cx) / 2.1, (s.Y - cy) / 3.0), 0, 1) ** 1.6
        s.layer(G.sstep(0.18, 0.95, hot), light, emi=light * 0.95)
        star = np.abs(s.X - cx) * 1.15 + np.abs(s.Y - cy) * 0.72
        s.layer(s.cov(np.abs(star - 1.6) - 0.14), hi, hadd=0.10, emi=hi * 0.9)
        s.layer(s.cov(np.abs(s.X - cx) * 1.4 + np.abs(s.Y - cy) * 0.9 - 0.50), hi, hadd=0.12, emi=hi * 0.95)
        for ox, oy in ((-2.3, -2.6), (2.2, -2.3), (-2.0, 2.7), (2.4, 2.5)):
            s.layer(s.cov(G.sd_circ(s.X, s.Y, cx + ox, cy + oy, 0.20)), hi, emi=hi * 0.9)
    inner = s.cov(G.sd_rbox(s.X, s.Y, W / 2, H / 2, W / 2 - 0.30, H / 2 - 0.30, 0.35))
    s.layer(inner * 0.08, hi, hadd=0.1)


def metal_with_trim(s, metal, trim, seed, inset=0.5):
    s.alb, s.hgt = G.metal(s, *metal, seed=seed, patina=0.05, pit=0.24)
    s.inset_line(inset, 0.35, 0.55)
    # subtle bright centre bevel line for small fittings
    W, H = s.W, s.H
    if W >= 3 and H >= 2:
        line = s.cov(np.abs(s.Y - H * 0.28) - 0.08)
        s.layer(line, trim, hadd=0.12, emi=trim * 0.18)


def paint_staff(s):
    k, f = s.key, s.face
    W, H = s.W, s.H
    gold = (rgb("#ffe59b"), rgb("#c8963e"), rgb("#4a3114"))
    bronze = (rgb("#e3ac69"), rgb("#986334"), rgb("#382310"))
    steel = (rgb("#c9c4e8"), rgb("#6d6595"), rgb("#241f3c"))
    if k == "shaft":
        col, hg = G.wood(s, 71, "#5a3b7e", "#190f26", plank=16.0, along="y", joint=44.0)
        s.alb, s.hgt = col, hg
        if f in ("front", "back"):
            # gold pinstripes and a glowing arcane channel down the shaft
            for x in (0.55, W - 0.55):
                s.layer(s.cov(np.abs(s.X - x) - 0.12), gold[1], hadd=0.12, emi=gold[1] * 0.15)
            channel = s.cov(np.abs(s.X - W / 2) - 0.16)
            s.layer(channel, rgb("#17122b"), hadd=-0.30)
            rune = np.zeros_like(s.X)
            for i, y in enumerate(np.arange(12.0, H - 7.0, 9.0)):
                rune = np.maximum(rune, s.cov(G.sd_seg(s.X, s.Y, W / 2, y - 1.6, W / 2, y + 1.6, 0.20)))
                rune = np.maximum(rune, s.cov(G.sd_seg(s.X, s.Y, W / 2, y, W / 2 + 0.65, y - 0.75, 0.16)))
                if i % 2 == 0:
                    rune = np.maximum(rune, s.cov(G.sd_seg(s.X, s.Y, W / 2, y + 0.2, W / 2 - 0.65, y - 0.55, 0.16)))
            s.layer(rune, rgb("#8feaff"), hadd=-0.10, emi=rgb("#8feaff") * 0.85)
        elif f in ("left", "right"):
            for x in (0.45, W - 0.45):
                s.layer(s.cov(np.abs(s.X - x) - 0.10), gold[2] * 0.9, hadd=0.10)
    elif k == "grip":
        wrap = 0.5 + 0.5 * np.sin((s.X * 1.35 + s.Y * 1.5) * math.pi / 2.3)
        col = G.L3(rgb("#21152e"), rgb("#4a3267"), np.clip(wrap * 0.9 + 0.08, 0, 1))
        s.alb, s.hgt = col, (wrap - 0.5) * 0.32
        seam = s.cov(np.abs(((s.X + s.Y * 0.9) % 4.0) - 2.0) - 0.16)
        s.layer(seam, rgb("#b78a42"), hadd=0.18, emi=rgb("#b78a42") * 0.15)
        for y in (0.7, H - 0.7):
            s.layer(s.cov(np.abs(s.Y - y) - 0.22), gold[1], hadd=0.22)
    elif k == "ring":
        metal_with_trim(s, gold, gold[0], seed=73, inset=0.32)
        if f in ("front", "back", "left", "right"):
            s.rivet(W / 2, H / 2, max(0.25, min(W, H) * 0.20), gold[0], gold[2], 0.32)
    elif k == "band":
        metal_with_trim(s, bronze, gold[0], seed=75, inset=0.34)
        if f in ("front", "back"):
            s.layer(s.cov(np.abs(s.X - W / 2) - 0.22), rgb("#7fe7ff"), hadd=0.12, emi=rgb("#7fe7ff") * 0.75)
    elif k == "pommel":
        if f in ("top", "bottom"):
            s.alb, s.hgt = G.metal(s, *gold, seed=77, patina=0.05)
            s.inset_line(0.45, 0.35, 0.55)
            r = min(W, H) * 0.25
            d = np.abs(s.X - W / 2) * 0.84 + np.abs(s.Y - H / 2) - r
            s.layer(s.cov(d), rgb("#7fe7ff"), hadd=0.16, emi=rgb("#7fe7ff") * 0.75)
            s.layer(s.cov(d + 0.24), rgb("#f2fdff"), hadd=0.14, emi=rgb("#f2fdff") * 0.75)
        else:
            metal_with_trim(s, bronze, gold[0], seed=78, inset=0.52)
            cx, cy = W / 2, H / 2
            d = np.abs(s.X - cx) * 0.84 + np.abs(s.Y - cy) - min(W, H) * 0.25
            s.layer(s.cov(d), rgb("#6fdfff"), hadd=0.14, emi=rgb("#6fdfff") * 0.75)
            s.layer(s.cov(d + 0.26), rgb("#f1fdff"), hadd=0.12, emi=rgb("#f1fdff") * 0.75)
    elif k == "collar":
        metal_with_trim(s, gold, gold[0], seed=80, inset=0.62)
        if f in ("front", "back", "left", "right"):
            cx, cy = W / 2, H / 2
            notch = s.cov(G.sd_rbox(s.X, s.Y, cx, cy, W * 0.20, H * 0.18, 0.18))
            s.layer(notch, rgb("#221b3a"), hadd=-0.35)
            glint = s.cov(G.sd_rbox(s.X, s.Y, cx, cy, W * 0.11, H * 0.09, 0.10))
            s.layer(glint, rgb("#8deaff"), hadd=0.10, emi=rgb("#8deaff") * 0.85)
            for x in (1.0, W - 1.0):
                s.rivet(x, cy, 0.30, gold[0], gold[2], 0.30)
        else:
            s.layer(s.cov(G.sd_circ(s.X, s.Y, W / 2, H / 2, W * 0.25)), rgb("#20182f"), hadd=-0.35)
            s.layer(s.cov(G.sd_circ(s.X, s.Y, W / 2, H / 2, W * 0.16)), rgb("#f1d27c"), hadd=0.12, emi=rgb("#f1d27c") * 0.3)
    elif k == "headcore":
        metal_with_trim(s, steel, gold[1], seed=82, inset=0.42)
        if f in ("front", "back"):
            cx, cy = W / 2, H / 2
            star = np.abs(s.X - cx) * 1.1 + np.abs(s.Y - cy) * 0.8
            s.layer(s.cov(star - 1.15), rgb("#2a2144"), hadd=-0.25)
            s.layer(s.cov(np.abs(star - 1.15) - 0.12), gold[0], hadd=0.12, emi=gold[0] * 0.35)
            s.layer(s.cov(star - 0.46), rgb("#8feaff"), hadd=0.12, emi=rgb("#8feaff") * 0.9)
    elif k == "prong":
        s.alb, s.hgt = G.metal(s, *steel, seed=84, patina=0.04, pit=0.22)
        if f in ("front", "back"):
            # bronze edging and a glowing rune seam down each prong
            for x in (0.42, W - 0.42):
                s.layer(s.cov(np.abs(s.X - x) - 0.10), gold[1], hadd=0.12, emi=gold[1] * 0.15)
            seam = np.zeros_like(s.X)
            for y in np.arange(3.0, H - 2.5, 2.8):
                seam = np.maximum(seam, s.cov(G.sd_seg(s.X, s.Y, W / 2, y - 0.9, W / 2, y + 0.9, 0.18)))
            s.layer(seam, rgb("#8feaff"), hadd=-0.10, emi=rgb("#8feaff") * 0.8)
        elif f == "top":
            s.layer(s.cov(G.sd_rbox(s.X, s.Y, W / 2, H / 2, W * 0.28, H * 0.25, 0.2)), gold[1], hadd=0.10, emi=gold[1] * 0.25)
    elif k in ("crystal", "shard", "spark"):
        crystal_paint(s, small=(k != "crystal"))


def build_model():
    atlas = G.Atlas(ATLAS_SIZE, ATLAS_SIZE, S, REGIONS)
    # BOXES are authored in native model units (Scale 1). G.mknode multiplies by
    # atlas.S, so use a scale-1 layout view while keeping the S=2 UV placements.
    class LayoutAtlas:
        S = 1

    layout = LayoutAtlas()
    layout.placements = atlas.placements
    layout.size = atlas.size
    children = [
        socket_node(2, "Origin_Projectile", (0, 109, 0), is_piece=False),
        socket_node(3, "Origin_Item", (0, -4, 0), is_piece=False),
    ]
    for idx, (name, key, size, pos, rot) in enumerate(BOXES, start=4):
        children.append(G.mknode(idx, name, size, pos, rot, key, layout))
    return atlas, {"nodes": [G.root_node("R-Attachment", True, children)]}


def draw_icon():
    def draw(img, scale):
        d = ImageDraw.Draw(img)
        Sx = scale
        outline = (18, 13, 30, 255)
        shaft_dark = (38, 24, 58, 255)
        shaft_mid = (75, 48, 108, 255)
        shaft_light = (125, 86, 165, 255)
        gold_hi = (255, 230, 155, 255)
        gold_mid = (198, 148, 62, 255)
        gold_dark = (74, 48, 18, 255)
        steel_hi = (208, 203, 239, 255)
        steel_mid = (109, 102, 154, 255)
        steel_dark = (41, 34, 67, 255)
        cyan = (119, 230, 255, 255)
        pale = (238, 253, 255, 255)
        violet = (188, 137, 255, 255)
        # soft shadow under the staff
        d.ellipse((38, 206, 214, 250), fill=(8, 7, 16, 120))
        # diagonal shaft from lower-left grip to upper-right crystal
        shaft = [(46, 222), (58, 200), (168, 58), (188, 42), (204, 48), (194, 68), (84, 210), (66, 228)]
        G.poly_outline(d, shaft, shaft_mid, outline, 5 * Sx)
        d.polygon([(56, 206), (166, 62), (180, 48), (172, 70), (62, 214)], fill=shaft_light)
        d.polygon([(48, 221), (58, 204), (70, 218), (66, 227)], fill=shaft_dark)
        d.line([(62, 198), (170, 56)], fill=(230, 205, 255, 160), width=2 * Sx)
        # gold / bronze fittings along the shaft
        for (cx, cy, w, h, ang) in [(70, 188, 13, 8, -53), (86, 168, 9, 6, -53), (119, 126, 11, 8, -53),
                                     (160, 73, 15, 10, -53), (178, 51, 15, 9, -53)]:
            pts = []
            a = math.radians(ang)
            for dx, dy in ((-w/2, -h/2), (w/2, -h/2), (w/2, h/2), (-w/2, h/2)):
                pts.append((cx + dx * math.cos(a) - dy * math.sin(a), cy + dx * math.sin(a) + dy * math.cos(a)))
            G.poly_outline(d, pts, gold_mid, outline, 3 * Sx)
            inset = [(pt[0] * 0.78 + cx * 0.22, pt[1] * 0.78 + cy * 0.22) for pt in pts]
            d.polygon(inset, fill=gold_hi)
        # rune glints on the shaft
        for x, y in ((96, 152), (112, 131), (140, 96)):
            d.line([(x, y), (x + 7, y + 5)], fill=cyan, width=2 * Sx)
        # pommel gem
        d.polygon([(42, 222), (50, 210), (62, 218), (56, 234), (44, 236)], fill=steel_mid, outline=outline)
        d.polygon([(48, 222), (52, 215), (58, 220), (54, 230)], fill=violet)
        # head: dark collar + curved gold prongs + crystal
        collar = [(156, 68), (176, 54), (194, 62), (174, 78)]
        G.poly_outline(d, collar, gold_mid, outline, 4 * Sx)
        d.polygon([(160, 68), (176, 58), (188, 63), (174, 74)], fill=gold_hi)
        # glow halo
        d.ellipse((160, 12, 236, 88), fill=(105, 205, 255, 38))
        # left prong and right prong (steel with gold edges)
        prong_l = [(170, 70), (158, 48), (160, 27), (172, 16), (178, 26), (170, 42), (176, 64)]
        prong_r = [(184, 62), (198, 43), (216, 36), (228, 43), (220, 52), (204, 53), (192, 72)]
        G.poly_outline(d, prong_l, steel_mid, outline, 4 * Sx)
        d.line([(166, 58), (164, 34), (173, 22)], fill=gold_hi, width=3 * Sx)
        d.line([(170, 64), (167, 46)], fill=steel_hi, width=2 * Sx)
        G.poly_outline(d, prong_r, steel_mid, outline, 4 * Sx)
        d.line([(190, 64), (203, 50), (219, 44)], fill=gold_hi, width=3 * Sx)
        d.line([(192, 60), (201, 52)], fill=steel_hi, width=2 * Sx)
        # crown shard
        G.poly_outline(d, [(198, 18), (206, 28), (198, 40), (190, 28)], cyan, outline, 3 * Sx)
        d.line([(198, 22), (198, 36)], fill=pale, width=2 * Sx)
        # central crystal diamond
        crystal = [(186, 34), (206, 54), (194, 82), (174, 74), (164, 56)]
        G.poly_outline(d, crystal, violet, outline, 5 * Sx)
        d.polygon([(186, 39), (198, 54), (192, 73), (178, 69), (170, 56)], fill=cyan)
        d.polygon([(186, 46), (194, 56), (190, 67), (180, 64), (176, 56)], fill=pale)
        d.polygon([(185, 52), (190, 58), (185, 66), (181, 59)], fill=(255, 255, 255, 255))
        d.line([(186, 34), (186, 80)], fill=(255, 255, 255, 170), width=2 * Sx)
        # floating sparkles
        for sx, sy, r in ((150, 26, 4), (228, 82, 4), (220, 140, 3), (108, 44, 3), (58, 142, 3)):
            d.polygon([(sx, sy - r * 2), (sx + r, sy), (sx, sy + r * 2), (sx - r, sy)], fill=pale)

    return G.ss_draw(draw, 4)


def png_bytes(img):
    buf = io.BytesIO()
    img.save(buf, format="PNG")
    return buf.getvalue()


def verify_json_contract():
    data = json.loads(ITEM_JSON.read_text())
    if data.get("Model") != "Items/Itemization/RuneCore_Arcane_Staff.blockymodel":
        raise RuntimeError("staff JSON model path mismatch")
    if data.get("Texture") != "Items/Itemization/RuneCore_Arcane_Staff_Texture.png":
        raise RuntimeError("staff JSON texture path mismatch")
    if data.get("Icon") != "Icons/Items/RuneCore/RuneAlchemy/RuneCore_Weapon_Arcane_Staff.png":
        raise RuntimeError("staff JSON icon path mismatch")


def write_or_check(path, data, check):
    if check:
        return 0 if path.exists() and path.read_bytes() == data else 1
    if not path.exists() or path.read_bytes() != data:
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(data)
        return 1
    return 0


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()
    verify_json_contract()
    atlas, model = build_model()
    texture_atlas = G.Atlas(ATLAS_SIZE, ATLAS_SIZE, S, REGIONS)
    texture_atlas.paint(paint_staff)
    icon_data = ICON.read_bytes() if ICON.exists() else png_bytes(draw_icon())
    outputs = [
        (MODEL, (json.dumps(model, indent=2) + "\n").encode()),
        (TEXTURE, png_bytes(texture_atlas.image())),
        (ICON, icon_data),
        (GALLERY, icon_data),
    ]
    changed = sum(write_or_check(path, data, args.check) for path, data in outputs)
    if args.check:
        if changed:
            print(f"{changed}/{len(outputs)} Arcane Staff assets out of date", file=sys.stderr)
            return 1
        print(f"Arcane Staff visual assets up to date ({len(outputs)} files).")
        return 0
    print(f"Generated {len(outputs)} Arcane Staff visual assets ({changed} updated).")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
