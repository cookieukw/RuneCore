#!/usr/bin/env python3
"""Generate the World Magic artifact, world rune and Rune Altar visuals.

The old artifacts shared one small generic crystal model/texture set, world
runes reused the flat native RuneStone model with a 64x64 texture, and the
altar used a fragmented 9-box model with a 128x128 texture. This script builds
deterministic procedural assets using real packed per-face UV atlases, rich
albedo materials with baked edge/height lighting, valid Hytale
``.blockymodel`` geometry and matching 64x64 icons:

  * Ember Heart  — faceted crimson/ember heart in a bronze/gold cage;
  * Frost Sigil  — six-arm snowflake sigil over an engraved frost medallion;
  * Gale Feather — tilted teal/gold wind feather with layered vane blades;
  * Void Eye     — obsidian-framed eye with a magenta/violet void iris;
  * Ember/Frost/Storm/Void World Runes — dedicated elemental rune tablets;
  * Rune Altar   — stepped arcane dais with four crystal pylons and a
                   floating central crystal.

IDs, recipes, cooldowns, rituals and right-click interactions stay untouched.
Artifacts and world runes are authored directly in native held-item units
(``Scale: 1.0``, ``R-Attachment`` root, bottom grounded at y=0) because Hytale
does not apply the item JSON ``Scale`` to the model rendered in the hand; the
atlas still uses 4x pixel density for crisp per-face textures. The altar keeps
``Blocks/RuneAltar.blockymodel`` / ``Blocks/RuneAltar_texture.png`` and uses
``BlockType.CustomModelScale: 0.5`` with solid, embedded, non-coplanar boxes.

Outputs:
  * Common/Items/World/RuneCore_Artifact_{EmberHeart,FrostSigil,GaleFeather,VoidEye}.blockymodel
  * Common/Items/World/RuneCore_Artifact_{...}_Texture.png (256x256)
  * Common/Icons/Items/RuneCore/WorldMagic/RuneCore_Artifact_{...}.png (64x64)
  * icons/worldmagic/RuneCore_Artifact_{...}.png (gallery copies)
  * Common/Items/World/RuneCore_WorldRune_{Ember,Frost,Storm,Void}.blockymodel
  * Common/Items/World/RuneCore_WorldRune_{...}_Texture.png (256x256)
  * Common/Icons/Items/RuneCore/WorldMagic/RuneCore_WorldRune_{...}.png (64x64)
  * icons/worldmagic/RuneCore_WorldRune_{...}.png (gallery copies)
  * Common/Blocks/RuneAltar.blockymodel
  * Common/Blocks/RuneAltar_texture.png (512x512)
  * Common/Icons/Items/RuneCore/WorldMagic/RuneCore_RuneAltar.png (64x64)
  * icons/worldmagic/RuneCore_RuneAltar.png (gallery copy)

World Magic icons live under ``Common/Icons/Items/RuneCore/WorldMagic/``. Existing
icon PNGs at those paths are preserved as editable source art; only missing icons
fall back to the procedural drawing helpers, while the ``icons/worldmagic/``
gallery copies are always kept byte-identical to the RuneCore icons.

Requires Python 3 with numpy and Pillow.

Usage:
    python3 scripts/generate_artifact_assets.py
    python3 scripts/generate_artifact_assets.py --check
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
import generate_itemization_assets as G  # reusable procedural atlas/model helpers

ROOT = SCRIPT_DIR.parent
RES = ROOT / "src/main/resources"
ITEM_DIR = RES / "Server/Item/Items/Custom/World"
TEX_DIR = RES / "Common/Items/World"
ICON_DIR = RES / "Common/Icons/Items/RuneCore/WorldMagic"
GALLERY_DIR = ROOT / "icons/worldmagic"

S = 4
ATLAS_SIZE = 256


def rot_xy(x, y, deg):
    a = math.radians(deg)
    return (x * math.cos(a) - y * math.sin(a), x * math.sin(a) + y * math.cos(a))


# ---------------------------------------------------------------- shared texture helpers
def crystal_surface(s, dark, mid, light, hi, seed=0, center_glow=0.0):
    W, H = s.W, s.H
    u, v = s.X / W, s.Y / H
    n = G.fbm(s.X * 0.8, s.Y * 0.55, seed, 4)
    fac = np.clip((0.50 + 0.32 * (1 - u) + 0.24 * (1 - v) + 0.22 * (n - 0.5)) * 1.15, 0, 1)
    col = G.L3(G.rgb(dark), G.rgb(mid), np.clip(fac * 1.7, 0, 1))
    col = G.L3(col, G.rgb(light), np.clip((fac - 0.50) * 2.1, 0, 1))
    # crystal facet cuts
    cx, cy = W / 2, H / 2
    for x0, y0, x1, y1, mode in [
        (cx, 0.2, cx, H - 0.2, "dark"),
        (0.4, H * 0.62, W - 0.4, H * 0.34, "light"),
        (0.4, H * 0.28, W * 0.56, H - 0.4, "dark"),
    ]:
        m = s.cov(G.sd_seg(s.X, s.Y, x0, y0, x1, y1, 0.10))
        if mode == "dark":
            col = G.L3(col, G.rgb(dark) * 0.65, m * 0.45)
        else:
            col = G.L3(col, G.rgb(hi), m * 0.28)
    if center_glow > 0:
        d = np.hypot(s.X - cx, s.Y - cy) / max(0.5, min(W, H) * 0.5)
        g = np.clip(1 - d, 0, 1) ** 1.7 * center_glow
        col = G.L3(col, G.rgb(hi), np.clip(g, 0, 1))
    s.alb = col
    s.hgt = (n - 0.5) * 0.28 + (1 - u) * 0.20
    s.emi = np.maximum(s.emi, G.rgb(light) * (np.clip((fac - 0.72) * 2.0, 0, 1) * 0.5)[..., None])


def inner_bevel(s, col, width=0.35):
    W, H = s.W, s.H
    if W < 2 * width + 0.4 or H < 2 * width + 0.4:
        return
    m = s.cov(np.abs(G.sd_rbox(s.X, s.Y, W / 2, H / 2, W / 2 - width, H / 2 - width, 0.5)) - 0.12)
    s.layer(m, col, hadd=-0.18)


def speckles(s, col, count=18, seed=0, size=0.16, emi=0.5):
    W, H = s.W, s.H
    m = np.zeros_like(s.X)
    for i in range(count):
        x = ((i * 73 + seed * 31) % 1000) / 1000.0 * (W - 0.8) + 0.4
        y = ((i * 191 + seed * 57) % 1000) / 1000.0 * (H - 0.8) + 0.4
        r = size * (0.55 + ((i * 13 + seed) % 5) * 0.12)
        m = np.maximum(m, s.cov(G.sd_circ(s.X, s.Y, x, y, r)))
    s.layer(m, col, emi=np.asarray(col) * emi if emi else None)


# ---------------------------------------------------------------- Ember Heart
EMBER_REGIONS = {
    "heart": (7, 7, 5),
    "lobe": (5, 5, 5),
    "band": (9, 2, 7),
    "bail": (3, 3, 2),
    "spark": (2, 3, 2),
}


def ember_boxes():
    return [
        ("Heart_Core", "heart", (7, 7, 5), (0, -0.4, 0), (0, 0, 45)),
        ("Heart_Lobe_L", "lobe", (5, 5, 5), (-2.6, 2.7, 0), (0, 0, 45)),
        ("Heart_Lobe_R", "lobe", (5, 5, 5), (2.6, 2.7, 0), (0, 0, 45)),
        ("Cage_Band", "band", (9, 2, 7), (0, -2.0, 0), None),
        ("Cage_Bail", "bail", (3, 3, 2), (0, 6.1, 0), (0, 0, 45)),
        ("Ember_Spark_L", "spark", (2, 3, 2), (-6.2, 5.0, 0), (0, 0, -25)),
        ("Ember_Spark_R", "spark", (2, 3, 2), (6.0, 5.5, 0), (0, 0, 22)),
    ]


def paint_ember(s):
    k, f = s.key, s.face
    gold = (G.rgb("#ffe08a"), G.rgb("#c78b34"), G.rgb("#4a2e12"))
    bronze = (G.rgb("#df9b5c"), G.rgb("#8f4f27"), G.rgb("#2e170b"))
    if k == "heart":
        shade = {"front": 1.10, "back": 0.92, "left": 0.82, "right": 0.96, "top": 1.20, "bottom": 0.68}.get(f, 1.0)
        crystal_surface(s, "#3c0809", "#a81712", "#ff6418", "#ffe27a", seed=11, center_glow=0.72)
        s.alb = np.clip(s.alb * shade, 0, 1)
        if f in ("front", "back"):
            cx, cy = s.W / 2, s.H / 2
            # hot inner heart-flame glow + branching magma fissures
            hot = np.clip(1 - np.hypot((s.X - cx) / 1.5, (s.Y - cy + 0.2) / 1.9), 0, 1)
            s.layer(G.sstep(0.15, 0.95, hot), G.rgb("#ffb52e"), emi=G.rgb("#ff8a22") * 1.2)
            s.layer(G.sstep(0.50, 1.0, hot), G.rgb("#fff5bd"), emi=G.rgb("#fff5bd") * 1.1)
            for x0, y0, x1, y1 in [
                (cx, cy - 1.8, cx - 1.1, cy - 2.6), (cx, cy + 1.6, cx + 1.2, cy + 2.4),
                (cx - 1.9, cy, cx - 2.8, cy + 0.9), (cx + 1.8, cy - 0.2, cx + 2.8, cy - 1.0),
            ]:
                line = s.cov(G.sd_seg(s.X, s.Y, x0, y0, x1, y1, 0.10))
                s.layer(line, G.rgb("#ffb239"), emi=G.rgb("#ff7a1a") * 0.9)
            inner_bevel(s, G.rgb("#3c0809"))
    elif k == "lobe":
        shade = {"front": 1.06, "back": 0.90, "left": 0.82, "right": 0.98, "top": 1.18, "bottom": 0.68}.get(f, 1.0)
        crystal_surface(s, "#4c0909", "#b51b13", "#ff6e1d", "#ffe586", seed=13, center_glow=0.45 if f in ("front", "back") else 0.15)
        s.alb = np.clip(s.alb * shade, 0, 1)
        if f in ("front", "back"):
            inner_bevel(s, G.rgb("#470808"))
            # ember sparks/flecks
            speckles(s, G.rgb("#ffe690"), count=5, seed=7, size=0.15, emi=0.8)
    elif k == "spark":
        crystal_surface(s, "#5a1206", "#d14612", "#ffb33c", "#fff6c2", seed=17, center_glow=0.5)
        inner_bevel(s, G.rgb("#521006"))
    elif k == "band":
        if f in ("top", "bottom"):
            setm = None
            G.setm(s, G.metal(s, *gold, seed=4, patina=0.08))
            ring = s.cov(np.abs(G.sd_rbox(s.X, s.Y, s.W / 2, s.H / 2, s.W / 2 - 1.2, s.H / 2 - 1.0, 0.6)) - 0.16)
            s.layer(ring, bronze[2], hadd=-0.35)
            for cx, cy in ((1.4, 1.4), (s.W - 1.4, 1.4), (1.4, s.H - 1.4), (s.W - 1.4, s.H - 1.4)):
                s.rivet(cx, cy, 0.48, gold[0], gold[2], 0.35)
        else:
            G.setm(s, G.metal(s, *bronze, seed=5, patina=0.15))
            s.inset_line(0.55, 0.4, 0.52)
            if f in ("front", "back"):
                cx = s.W / 2
                gem = np.abs(s.X - cx) + np.abs(s.Y - s.H / 2) - 0.72
                s.layer(s.cov(gem), G.rgb("#ff8d24"), hadd=0.22, emi=G.rgb("#ff7a1a") * 0.8)
                s.layer(s.cov(gem + 0.38), G.rgb("#ffe9a8"), hadd=0.2, emi=G.rgb("#ffd478") * 0.7)
            for x in (1.2, s.W - 1.2):
                s.rivet(x, s.H / 2, 0.4, gold[0], gold[2], 0.3)
    elif k == "bail":
        G.setm(s, G.metal(s, *gold, seed=8, patina=0.08))
        s.inset_line(0.4, 0.3, 0.5)
        if f in ("front", "back"):
            s.layer(s.cov(G.sd_circ(s.X, s.Y, s.W / 2, s.H / 2, s.H * 0.23)), G.rgb("#3a200a"), hadd=-0.45)
    else:
        G.setm(s, G.metal(s, *bronze, seed=9))


# ---------------------------------------------------------------- Frost Sigil
FROST_REGIONS = {
    "frond": (2, 9, 2),
    "hub": (6, 6, 4),
    "tip": (2, 2, 2),
    "plate": (8, 8, 2),
}


def frost_boxes():
    boxes = [
        ("Sigil_Plate", "plate", (8, 8, 2), (0, 0, -1.5), (0, 0, 45)),
        ("Frost_Hub", "hub", (6, 6, 4), (0, 0, 0.25), (0, 0, 45)),
        ("Frond_V", "frond", (2, 9, 2), (0, 0, 0), None),
        ("Frond_60", "frond", (2, 9, 2), (0, 0, 0), (0, 0, 60)),
        ("Frond_120", "frond", (2, 9, 2), (0, 0, 0), (0, 0, 120)),
    ]
    for i in range(6):
        a = math.radians(i * 60 + 90)
        boxes.append((f"Frost_Tip_{i + 1}", "tip", (2, 2, 2),
                      (round(5.25 * math.cos(a), 3), round(5.25 * math.sin(a), 3), 0.2), (0, 0, 45)))
    return boxes


def paint_frost(s):
    k, f = s.key, s.face
    silver = (G.rgb("#eef8ff"), G.rgb("#98b5cb"), G.rgb("#30465c"))
    gold = (G.rgb("#ffe69b"), G.rgb("#c39745"), G.rgb("#493315"))
    if k in ("frond", "tip"):
        shade = {"front": 1.08, "back": 0.90, "left": 0.84, "right": 0.98, "top": 1.20, "bottom": 0.68}.get(f, 1.0)
        crystal_surface(s, "#102f5b", "#2d81c9", "#7de5ff", "#f4ffff", seed=23 if k == "frond" else 25, center_glow=0.35 if k == "tip" else 0.12)
        s.alb = np.clip(s.alb * shade, 0, 1)
        if k == "frond" and f in ("front", "back"):
            # bright central ice ridge and frost chevrons
            ridge = s.cov(G.sd_seg(s.X, s.Y, s.W / 2, 0.35, s.W / 2, s.H - 0.35, 0.16))
            s.layer(ridge, G.rgb("#e9fdff"), emi=G.rgb("#d8fbff") * 0.7)
            for y in (2.0, 4.0, 6.0):
                c = s.cov(G.sd_seg(s.X, s.Y, s.W * 0.5, y, s.W * 0.16, y + 0.8, 0.10))
                s.layer(c, G.rgb("#d2f6ff"), hadd=0.12, emi=G.rgb("#c8f4ff") * 0.5)
            inner_bevel(s, G.rgb("#0c274e"))
        elif k == "tip":
            inner_bevel(s, G.rgb("#0d2a55"))
            if f in ("front", "back"):
                s.layer(s.cov(G.sd_circ(s.X, s.Y, s.W / 2, s.H / 2, s.W * 0.22)), G.rgb("#ffffff"), emi=G.rgb("#ffffff") * 0.9)
    elif k == "hub":
        shade = {"front": 1.09, "back": 0.92, "left": 0.84, "right": 0.96, "top": 1.18, "bottom": 0.68}.get(f, 1.0)
        crystal_surface(s, "#0d2b59", "#2577c7", "#79e7ff", "#f7ffff", seed=29, center_glow=0.55 if f in ("front", "back") else 0.25)
        s.alb = np.clip(s.alb * shade, 0, 1)
        inner_bevel(s, G.rgb("#0b254e"))
        if f in ("front", "back"):
            cx, cy = s.W / 2, s.H / 2
            # six-point frost star rune
            for i in range(6):
                a = math.radians(i * 60 + 30)
                x1, y1 = cx + 2.15 * math.cos(a), cy + 2.15 * math.sin(a)
                s.layer(s.cov(G.sd_seg(s.X, s.Y, cx, cy, x1, y1, 0.15)), G.rgb("#e8fdff"), hadd=0.14, emi=G.rgb("#d4f9ff") * 0.8)
                bx, by = cx + 1.25 * math.cos(a), cy + 1.25 * math.sin(a)
                for da in (-0.55, 0.55):
                    x2, y2 = bx + 0.62 * math.cos(a + da), by + 0.62 * math.sin(a + da)
                    s.layer(s.cov(G.sd_seg(s.X, s.Y, bx, by, x2, y2, 0.10)), G.rgb("#d6f8ff"), hadd=0.1, emi=G.rgb("#d6f8ff") * 0.6)
            s.layer(s.cov(G.sd_circ(s.X, s.Y, cx, cy, 0.55)), G.rgb("#ffffff"), hadd=0.18, emi=G.rgb("#ffffff") * 1.0)
    elif k == "plate":
        if f in ("front", "back"):
            G.setm(s, G.metal(s, *silver, seed=31, patina=0.08))
            inner = s.cov(G.sd_rbox(s.X, s.Y, s.W / 2, s.H / 2, s.W / 2 - 0.9, s.H / 2 - 0.9, 0.7))
            s.layer(inner, G.rgb("#132c50"), hadd=-0.4)
            border = s.cov(np.abs(G.sd_rbox(s.X, s.Y, s.W / 2, s.H / 2, s.W / 2 - 0.85, s.H / 2 - 0.85, 0.6)) - 0.14)
            s.layer(border, silver[0] * 0.92, hadd=0.22)
            cx, cy = s.W / 2, s.H / 2
            ring = s.cov(np.abs(G.sd_circ(s.X, s.Y, cx, cy, 2.35)) - 0.12)
            s.layer(ring, G.rgb("#7be9ff"), emi=G.rgb("#7be9ff") * 0.55)
            for i in range(8):
                a = i * math.pi / 4
                s.layer(s.cov(G.sd_seg(s.X, s.Y, cx + 0.8 * math.cos(a), cy + 0.8 * math.sin(a),
                                       cx + 2.35 * math.cos(a), cy + 2.35 * math.sin(a), 0.08)),
                        G.rgb("#69d9ff"), hadd=0.06, emi=G.rgb("#69d9ff") * 0.4)
            speckles(s, G.rgb("#dffcff"), count=8, seed=3, size=0.12, emi=0.7)
        else:
            G.setm(s, G.metal(s, *silver, seed=32, patina=0.15))
            s.inset_line(0.35, 0.25, 0.5)


# ---------------------------------------------------------------- Gale Feather
FEATHER_REGIONS = {
    "shaft": (1, 14, 1),
    "barb": (2, 6, 1),
    "barbLong": (2, 7, 1),
    "crest": (2, 5, 1),
    "cap": (1, 2, 1),
    "gem": (2, 2, 2),
}


def feather_boxes():
    tilt = -21.0
    raw = [
        ("Quill_Shaft", "shaft", (1, 14, 1), (0, 0, 0), 0.0),
        ("Vane_L1", "barb", (2, 6, 1), (-2.3, 5.2, 0), 51.0),
        ("Vane_L2", "barbLong", (2, 7, 1), (-3.1, 2.5, 0), 56.0),
        ("Vane_L3", "barbLong", (2, 7, 1), (-3.1, -0.3, 0), 62.0),
        ("Vane_L4", "barb", (2, 6, 1), (-2.3, -3.0, 0), 69.0),
        ("Vane_R1", "barb", (2, 6, 1), (2.1, 5.0, -0.05), -49.0),
        ("Vane_R2", "barbLong", (2, 7, 1), (3.0, 2.4, -0.05), -55.0),
        ("Vane_R3", "barbLong", (2, 7, 1), (3.0, -0.4, -0.05), -61.0),
        ("Vane_R4", "barb", (2, 6, 1), (2.2, -3.1, -0.05), -68.0),
        ("Vane_Crest", "crest", (2, 5, 1), (0, 6.4, 0), 0.0),
        ("Quill_Cap", "cap", (1, 2, 1), (0, -6.7, 0), 0.0),
        ("Feather_Gem", "gem", (2, 2, 2), (0, -7.5, 0), 45.0),
    ]
    boxes = []
    for name, key, size, (x, y, z), rz in raw:
        rx, ry = rot_xy(x, y, tilt)
        boxes.append((name, key, size, (round(rx, 3), round(ry, 3), z), (0, 0, rz + tilt)))
    return boxes


def feather_vane(s, bright=1.0):
    W, H = s.W, s.H
    u, v = s.X / W, s.Y / H
    n = G.fbm(s.X * 1.2, s.Y * 0.7, 37, 3)
    # gradient from dark teal edge to bright cyan/white centre ridge
    edge = np.abs(u - 0.5) * 2.0
    col = G.L3(G.rgb("#0a4a50"), G.rgb("#19a6a0"), np.clip(0.30 + 0.65 * (1 - edge) + 0.2 * (n - 0.5), 0, 1))
    col = G.L3(col, G.rgb("#76eee1"), np.clip((1 - edge - 0.30) * 1.7, 0, 1) * 0.78)
    # feather barb striations
    waves = 0.5 + 0.5 * np.sin((s.Y * 2.4 + s.X * 3.6 + n * 2.5) * np.pi)
    lines = G.sstep(0.62, 0.95, waves)
    col = G.L3(col, G.rgb("#d9fff7"), lines * 0.36)
    ridge = s.cov(G.sd_seg(s.X, s.Y, W / 2, 0.25, W / 2, H - 0.25, 0.11))
    col = G.L3(col, G.rgb("#effffb"), ridge * 0.75)
    dark = s.cov(np.abs(G.sd_rbox(s.X, s.Y, W / 2, H / 2, W / 2 - 0.18, H / 2 - 0.18, 0.25)) - 0.07)
    col = G.L3(col, G.rgb("#06363d"), dark * 0.55)
    s.alb = np.clip(col * bright, 0, 1)
    s.hgt = (n - 0.5) * 0.15 + (1 - edge) * 0.35 + ridge * 0.25
    s.emi = np.maximum(s.emi, G.rgb("#8ff5e8") * (lines * 0.25)[..., None] + G.rgb("#d9fff7") * (ridge * 0.35)[..., None])


def paint_feather(s):
    k, f = s.key, s.face
    gold = (G.rgb("#ffe7a0"), G.rgb("#c7973f"), G.rgb("#4a3314"))
    if k in ("barb", "barbLong", "crest"):
        shade = {"front": 1.06, "back": 0.92, "left": 0.86, "right": 0.96, "top": 1.12, "bottom": 0.78}.get(f, 1.0)
        feather_vane(s, shade * (1.1 if k == "crest" else 1.0))
        if f == "top":
            s.layer(np.full_like(s.X, 0.35), G.rgb("#c7fff7"), hadd=-0.1) if False else None
    elif k == "shaft":
        if f in ("front", "back", "left", "right"):
            G.setm(s, G.metal(s, *gold, seed=41, along="y", pit=0.2))
            groove = s.cov(np.abs(s.X - s.W / 2) - 0.12)
            s.layer(groove, gold[2], hadd=-0.3)
            if f in ("front", "back"):
                for y in np.arange(1.0, s.H - 0.5, 2.2):
                    s.layer(s.cov(G.sd_seg(s.X, s.Y, s.W * 0.25, y, s.W * 0.75, y + 0.25, 0.07)), gold[0], hadd=0.1)
        else:
            G.setm(s, G.metal(s, *gold, seed=42))
    elif k == "cap":
        G.setm(s, G.metal(s, *gold, seed=43, patina=0.08))
        s.inset_line(0.3, 0.2, 0.45)
        if f in ("front", "back"):
            s.layer(s.cov(G.sd_circ(s.X, s.Y, s.W / 2, s.H / 2, 0.24)), G.rgb("#9df9ee"), emi=G.rgb("#7df3e7") * 0.8)
    elif k == "gem":
        shade = {"front": 1.08, "back": 0.92, "left": 0.86, "right": 0.96, "top": 1.15, "bottom": 0.76}.get(f, 1.0)
        crystal_surface(s, "#0b4750", "#159f9b", "#6de9df", "#f0fffc", seed=47, center_glow=0.55)
        s.alb = np.clip(s.alb * shade, 0, 1)
        inner_bevel(s, G.rgb("#083b43"))
        if f in ("front", "back"):
            cx, cy = s.W / 2, s.H / 2
            swirl = s.cov(np.abs(np.sin(np.arctan2(s.Y - cy, s.X - cx) * 1.5 + np.hypot(s.X - cx, s.Y - cy) * 2.5) * 0.75) - 0.16) * (np.hypot(s.X - cx, s.Y - cy) < 0.75)
            s.layer(swirl * 0.55, G.rgb("#eafffb"), emi=G.rgb("#eafffb") * 0.8)
    else:
        G.setm(s, G.metal(s, *gold, seed=48))


# ---------------------------------------------------------------- Void Eye
VOID_REGIONS = {
    "core": (7, 7, 5),
    "wing": (4, 2, 2),
    "claw": (3, 2, 3),
    "shard": (2, 3, 2),
}


def void_boxes():
    return [
        ("Void_Core", "core", (7, 7, 5), (0, 0, 0), (0, 0, 45)),
        ("Void_Wing_L", "wing", (4, 2, 2), (-5.45, 0.0, -0.1), (0, 0, 45)),
        ("Void_Wing_R", "wing", (4, 2, 2), (5.45, 0.0, -0.1), (0, 0, 45)),
        ("Void_Claw_TL", "claw", (3, 2, 3), (-3.9, 4.35, -0.25), (0, 0, 34)),
        ("Void_Claw_TR", "claw", (3, 2, 3), (3.9, 4.35, -0.25), (0, 0, -34)),
        ("Void_Claw_BL", "claw", (3, 2, 3), (-3.7, -4.25, -0.25), (0, 0, -34)),
        ("Void_Claw_BR", "claw", (3, 2, 3), (3.7, -4.25, -0.25), (0, 0, 34)),
        ("Void_Shard_L", "shard", (2, 3, 2), (-7.4, 3.2, -0.2), (0, 0, -20)),
        ("Void_Shard_R", "shard", (2, 3, 2), (7.4, -3.2, -0.2), (0, 0, 20)),
    ]


def void_obsidian(s, seed=53):
    col, hg = G.rock(s, seed=seed, light="#4d3982", dark="#0d0c1a")
    s.alb, s.hgt = col, hg
    # violet cosmic veins and star specks
    n = G.fbm(s.X * 0.5, s.Y * 0.5, seed + 4, 3)
    vein = 1 - G.sstep(0.0, 0.045, np.abs(n - 0.5))
    s.layer(vein * 0.6, G.rgb("#b46dff"), hadd=-0.12, emi=G.rgb("#b46dff") * 0.5)
    speckles(s, G.rgb("#efdcff"), count=5, seed=seed, size=0.14, emi=0.8)
    inner_bevel(s, G.rgb("#090812"))


def void_eye_face(s):
    W, H = s.W, s.H
    cx, cy = W / 2, H / 2
    X, Y = s.X - cx, s.Y - cy
    r = np.hypot(X, Y)
    n = G.fbm(s.X * 1.3, s.Y * 1.3, 61, 3)
    # deep-space sclera
    col = G.L3(G.rgb("#080913"), G.rgb("#20163d"), np.clip(0.25 + 0.55 * n, 0, 1))
    col = G.L3(col, G.rgb("#3f2673"), np.clip(1 - r / 4.2, 0, 1) * 0.45)
    s.alb = col
    s.hgt = (n - 0.5) * 0.15
    # starfield
    speckles(s, G.rgb("#e8dcff"), count=22, seed=9, size=0.09, emi=0.9)
    # outer iris
    iris_outer = s.cov(G.sd_circ(s.X, s.Y, cx, cy, 2.65))
    ring_grad = np.clip(0.45 + 0.35 * np.sin(np.arctan2(Y, X) * 9.0 + r * 2.0) + 0.25 * (1 - r / 2.65), 0, 1)
    iris_col = G.L3(G.rgb("#43146f"), G.rgb("#b642ff"), ring_grad)
    iris_col = G.L3(iris_col, G.rgb("#ff70ee"), np.clip((1 - r / 2.65) * 1.45 - 0.25, 0, 1) * 0.55)
    s.layer(iris_outer, iris_col, hadd=0.2, emi=G.rgb("#a33cff") * 0.55)
    # bright inner limbal ring
    ring1 = s.cov(np.abs(G.sd_circ(s.X, s.Y, cx, cy, 2.68)) - 0.14)
    s.layer(ring1, G.rgb("#f0c6ff"), hadd=0.12, emi=G.rgb("#f0c6ff") * 0.75)
    ring2 = s.cov(np.abs(G.sd_circ(s.X, s.Y, cx, cy, 2.10)) - 0.11)
    s.layer(ring2, G.rgb("#7de9ff"), hadd=0.10, emi=G.rgb("#7de9ff") * 0.65)
    # radial iris fibres
    ang = np.arctan2(Y, X)
    fibres = s.cov(np.abs(np.sin(ang * 11.0 + np.sin(r * 3.0))) - 0.15) * (r < 2.05) * (r > 0.85)
    s.layer(fibres * 0.45, G.rgb("#e2b9ff"), emi=G.rgb("#d6a4ff") * 0.6)
    # vertical slit pupil
    pupil = s.cov(G.sd_seg(s.X, s.Y, cx, cy - 1.65, cx, cy + 1.65, 0.58))
    s.layer(pupil, G.rgb("#040308"), hadd=0.1)
    pupil_rim = s.cov(np.abs(G.sd_seg(s.X, s.Y, cx, cy - 1.65, cx, cy + 1.65, 0.72)) - 0.095)
    s.layer(pupil_rim * (1 - pupil), G.rgb("#d7a2ff"), emi=G.rgb("#c47bff") * 0.8)
    # highlights
    hl = np.clip(1 - np.hypot(s.X - (cx - 0.95), s.Y - (cy - 1.05)) / 0.60, 0, 1)
    s.layer(G.sstep(0.1, 0.9, hl), G.rgb("#ffffff"), emi=G.rgb("#ffffff") * 0.9)
    hl2 = np.clip(1 - np.hypot(s.X - (cx + 0.9), s.Y - (cy + 1.0)) / 0.32, 0, 1)
    s.layer(G.sstep(0.2, 0.9, hl2), G.rgb("#a9f2ff"), emi=G.rgb("#a9f2ff") * 0.7)
    inner_bevel(s, G.rgb("#05040a"))


def paint_void(s):
    k, f = s.key, s.face
    if k == "core":
        if f in ("front", "back"):
            void_eye_face(s)
        else:
            void_obsidian(s, seed=55)
    elif k in ("wing", "claw"):
        void_obsidian(s, seed=57 if k == "wing" else 59)
    elif k == "shard":
        shade = {"front": 1.08, "back": 0.90, "left": 0.84, "right": 0.98, "top": 1.16, "bottom": 0.70}.get(f, 1.0)
        crystal_surface(s, "#20123f", "#6e34c4", "#cf8bff", "#f4e2ff", seed=63, center_glow=0.45)
        s.alb = np.clip(s.alb * shade, 0, 1)
        inner_bevel(s, G.rgb("#1a0d36"))
    else:
        void_obsidian(s, seed=65)


# ---------------------------------------------------------------- world runes
WORLD_RUNE_ATLAS = 256


def _segs(s, segs, w):
    m = np.zeros_like(s.X)
    for x0, y0, x1, y1 in segs:
        m = np.maximum(m, s.cov(G.sd_seg(s.X, s.Y, x0, y0, x1, y1, w)))
    return m


def _ring_mask(s, cx, cy, r, w):
    return s.cov(np.abs(G.sd_circ(s.X, s.Y, cx, cy, r)) - w)


def _diamond_mask(s, cx, cy, rx, ry, w=0.0):
    sd = (np.abs(s.X - cx) / rx + np.abs(s.Y - cy) / ry - 1.0) * min(rx, ry) * 0.72
    return s.cov(np.abs(sd) - w) if w > 0 else s.cov(sd)


def glyph_masks(s, kind, cx, cy, sc, wextra=0.0):
    W = 0.19 * sc + wextra
    X, Y = s.X, s.Y
    if kind == "ember":
        m = _segs(s, [
            (cx, cy + 1.80 * sc, cx, cy - 1.95 * sc),
            (cx, cy - 1.95 * sc, cx - 1.02 * sc, cy + 0.15 * sc),
            (cx, cy - 1.95 * sc, cx + 1.02 * sc, cy + 0.15 * sc),
            (cx - 0.55 * sc, cy + 1.05 * sc, cx, cy + 0.05 * sc),
            (cx + 0.55 * sc, cy + 1.05 * sc, cx, cy + 0.05 * sc),
        ], W)
        m = np.maximum(m, s.cov(np.abs(np.abs(X - cx) * 0.84 + np.abs(Y - cy) - 1.85 * sc) - (0.15 * sc + wextra)))
        m = np.maximum(m, s.cov(G.sd_circ(X, Y, cx, cy, max(0.05, 0.38 * sc - wextra * 0.4))))
        return m
    if kind == "frost":
        m = np.zeros_like(X)
        for i in range(6):
            a = math.radians(i * 60 + 30)
            x1, y1 = cx + 2.15 * sc * math.cos(a), cy + 2.15 * sc * math.sin(a)
            m = np.maximum(m, s.cov(G.sd_seg(X, Y, cx, cy, x1, y1, W)))
            bx, by = cx + 1.25 * sc * math.cos(a), cy + 1.25 * sc * math.sin(a)
            for da in (-0.62, 0.62):
                x2, y2 = bx + 0.72 * sc * math.cos(a + da), by + 0.72 * sc * math.sin(a + da)
                m = np.maximum(m, s.cov(G.sd_seg(X, Y, bx, by, x2, y2, W * 0.78)))
        m = np.maximum(m, s.cov(G.sd_circ(X, Y, cx, cy, max(0.05, 0.38 * sc - wextra * 0.4))))
        return m
    if kind == "storm":
        m = _segs(s, [
            (cx + 0.92 * sc, cy - 2.18 * sc, cx - 0.42 * sc, cy - 0.32 * sc),
            (cx - 0.42 * sc, cy - 0.32 * sc, cx + 0.62 * sc, cy - 0.14 * sc),
            (cx + 0.62 * sc, cy - 0.14 * sc, cx - 0.88 * sc, cy + 2.18 * sc),
        ], W * 1.12)
        m = np.maximum(m, _segs(s, [
            (cx - 2.15 * sc, cy - 1.35 * sc, cx - 1.35 * sc, cy - 0.55 * sc),
            (cx - 1.55 * sc, cy - 1.85 * sc, cx - 1.05 * sc, cy - 1.25 * sc),
            (cx + 1.30 * sc, cy + 0.65 * sc, cx + 2.15 * sc, cy + 1.45 * sc),
            (cx + 1.75 * sc, cy + 0.35 * sc, cx + 2.25 * sc, cy + 0.95 * sc),
        ], W * 0.80))
        return m
    # void
    m = np.maximum(_ring_mask(s, cx, cy, 2.05 * sc, 0.17 * sc + wextra),
                   _ring_mask(s, cx, cy, 1.05 * sc, 0.14 * sc + wextra))
    m = np.maximum(m, s.cov(G.sd_seg(X, Y, cx, cy - 1.25 * sc, cx, cy + 1.25 * sc, max(0.05, 0.34 * sc - wextra * 0.3))))
    for ox, oy in ((-2.25, -2.25), (2.25, -2.25), (-2.25, 2.25), (2.25, 2.25)):
        m = np.maximum(m, s.cov(G.sd_circ(X, Y, cx + ox * sc, cy + oy * sc, max(0.04, 0.18 * sc - wextra * 0.3))))
    return m


def chisel_stone(s, seed, light, dark, shade=1.0):
    col, hg = G.rock(s, seed=seed, light=light, dark=dark)
    n = G.fbm(s.X * 0.65, s.Y * 0.32, seed + 7, 4)
    col = G.L3(col, G.rgb(light), np.clip((n - 0.35) * 0.55, 0, 1) * 0.38)
    seams = 0.5 + 0.5 * np.sin(s.Y * 1.8 + G.fbm(s.X * 0.35, s.Y * 0.35, seed + 11, 3) * 5.0)
    col = col * (0.94 + 0.06 * seams)[..., None]
    chips = 1 - G.sstep(0.0, 0.035, np.abs(G.fbm(s.X * 1.2, s.Y * 1.2, seed + 13, 2) - 0.5))
    col = G.L3(col, G.rgb(dark) * 0.65, chips * 0.5)
    s.alb = np.clip(col * shade, 0, 1)
    s.hgt = hg * 1.1


def draw_sigil(s, cx, cy, rad, gold, glow_col, rays=8, glow=0.65):
    s.layer(_ring_mask(s, cx, cy, rad, 0.20), gold, hadd=0.22, emi=gold * 0.25)
    s.layer(_ring_mask(s, cx, cy, rad * 0.72, 0.12), glow_col, hadd=0.12, emi=glow_col * glow)
    for i in range(rays):
        a = i * 2 * math.pi / rays + math.pi / rays
        x0, y0 = cx + rad * 0.34 * math.cos(a), cy + rad * 0.34 * math.sin(a)
        x1, y1 = cx + rad * 0.94 * math.cos(a), cy + rad * 0.94 * math.sin(a)
        s.layer(s.cov(G.sd_seg(s.X, s.Y, x0, y0, x1, y1, 0.10)), gold, hadd=0.07, emi=gold * 0.22)
    d = np.abs(s.X - cx) + np.abs(s.Y - cy)
    s.layer(s.cov(np.abs(d - rad * 0.34) - 0.11), glow_col, hadd=0.22, emi=glow_col * glow)
    s.layer(s.cov(d - rad * 0.17), G.rgb("#ffffff"), hadd=0.18, emi=G.rgb("#ffffff") * glow * 0.85)


def paint_rune_tablet(s, spec):
    kind = spec["kind"]
    trim = [G.rgb(c) for c in spec["trim"]]
    glyph = G.rgb(spec["glyph"])
    core = G.rgb(spec["glyph_core"])
    shade = {"front": 1.08, "back": 0.90, "left": 0.82, "right": 0.96, "top": 1.20, "bottom": 0.66}.get(s.face, 1.0)
    W, H = s.W, s.H
    if s.face in ("front", "back"):
        chisel_stone(s, spec["seed"] + (0 if s.face == "front" else 3),
                     spec["stone"][0], spec["stone"][1], shade)
        border = s.cov(np.abs(G.sd_rbox(s.X, s.Y, W / 2, H / 2, W / 2 - 0.55, H / 2 - 0.55, 0.42)) - 0.11)
        s.layer(border, trim[2] * 0.9, hadd=-0.26)
        inner_glow = s.cov(np.abs(G.sd_rbox(s.X, s.Y, W / 2, H / 2, W / 2 - 0.72, H / 2 - 0.72, 0.35)) - 0.045)
        s.layer(inner_glow, trim[1] * 0.85, hadd=-0.05, emi=trim[1] * 0.20)
        for x, y in ((0.62, 0.62), (W - 0.62, 0.62), (0.62, H - 0.62), (W - 0.62, H - 0.62)):
            s.rivet(x, y, 0.25, trim[0], trim[2], 0.32)
        cx, cy = W / 2, H / 2 + 0.1
        halo = np.clip(1 - np.hypot((s.X - cx) / (W * 0.34), (s.Y - cy) / (H * 0.30)), 0, 1) ** 2
        s.layer(halo * 0.42, glyph, emi=glyph * 0.45)
        sc = min(W, H) * 0.155
        wide = glyph_masks(s, kind, cx, cy, sc, 0.13)
        fine = glyph_masks(s, kind, cx, cy, sc, 0.0)
        inner = glyph_masks(s, kind, cx, cy, sc, -0.045)
        s.layer(wide, G.rgb("#0c0a13"), hadd=-0.42)
        s.layer(fine, glyph, hadd=-0.20, emi=glyph * 0.95)
        s.layer(inner, core, hadd=-0.10, emi=core * 0.9)
    elif s.face in ("left", "right"):
        chisel_stone(s, spec["seed"] + 5, spec["stone"][0], spec["stone"][1], shade)
        band = s.cov(np.abs(s.X - W / 2) - 0.34)
        s.layer(band, trim[2] * 0.9, hadd=0.12)
        band_hi = s.cov(np.abs(s.X - W / 2) - 0.13)
        s.layer(band_hi, trim[0] * 0.9, hadd=0.16)
        for yy in (H * 0.22, H * 0.50, H * 0.78):
            s.layer(s.cov(G.sd_seg(s.X, s.Y, W / 2 - 0.38, yy, W / 2 + 0.38, yy + 0.28, 0.10)),
                    glyph, hadd=-0.1, emi=glyph * 0.65)
    else:
        chisel_stone(s, spec["seed"] + 7, spec["stone"][0], spec["stone"][1], shade)
        border = s.cov(np.abs(G.sd_rbox(s.X, s.Y, W / 2, H / 2, W / 2 - 0.42, H / 2 - 0.42, 0.30)) - 0.09)
        s.layer(border, trim[2] * 0.9, hadd=-0.25)
        line = s.cov(G.sd_seg(s.X, s.Y, 0.65, H / 2, W - 0.65, H / 2, 0.17))
        s.layer(line, glyph, hadd=0.05, emi=glyph * 0.7)


def paint_rune_cap(s, spec):
    trim = [G.rgb(c) for c in spec["trim"]]
    gem = [G.rgb(c) for c in spec["gem"]]
    W, H = s.W, s.H
    G.setm(s, G.metal(s, *trim, seed=spec["seed"] + 21, patina=0.05, pit=0.25))
    s.inset_line(0.42, 0.30, 0.55)
    if s.face in ("front", "back"):
        cx, cy = W / 2, H / 2
        r = max(0.55, min(W, H) * 0.30)
        d = np.abs(s.X - cx) * 0.84 + np.abs(s.Y - cy) - r
        s.layer(s.cov(d), gem[2], hadd=0.28, emi=gem[2] * 0.85)
        s.layer(s.cov(d + 0.25), gem[3], hadd=0.26, emi=gem[3] * 0.75)
    elif s.face in ("top", "bottom"):
        cx, cy = W / 2, H / 2
        rr = min(W, H) * 0.32
        s.layer(_ring_mask(s, cx, cy, rr, 0.17), trim[2] * 0.9, hadd=-0.28)
        s.layer(s.cov(G.sd_circ(s.X, s.Y, cx, cy, rr * 0.48)), gem[2], hadd=0.20, emi=gem[2] * 0.75)
        s.layer(s.cov(G.sd_circ(s.X, s.Y, cx, cy, rr * 0.22)), gem[3], hadd=0.16, emi=gem[3] * 0.8)
    else:
        for yy in (0.65, H - 0.65):
            s.rivet(W / 2, yy, 0.30, trim[0], trim[2], 0.3)


def paint_rune_gem(s, spec):
    kind = spec["kind"]
    pal = spec["gem"]
    dark, mid, light, hi, glyph = [G.rgb(c) for c in pal]
    shade = {"front": 1.08, "back": 0.90, "left": 0.84, "right": 0.98, "top": 1.16, "bottom": 0.68}.get(s.face, 1.0)
    crystal_surface(s, pal[0], pal[1], pal[2], pal[3], seed=spec["seed"] + 31,
                    center_glow=0.62 if s.face in ("front", "back") else 0.18)
    s.alb = np.clip(s.alb * shade, 0, 1)
    inner_bevel(s, dark, width=0.24)
    if s.face in ("front", "back"):
        cx, cy = s.W / 2, s.H / 2
        sc = min(s.W, s.H) * 0.165
        m = glyph_masks(s, kind, cx, cy, sc, 0.0)
        s.layer(m, glyph, hadd=0.08, emi=glyph * 0.85)
        if kind == "void":
            slit = s.cov(G.sd_seg(s.X, s.Y, cx, cy - 0.36 * sc * 2.6, cx, cy + 0.36 * sc * 2.6, 0.10 * sc))
            s.layer(slit, G.rgb("#f4e8ff"), hadd=0.1, emi=G.rgb("#f4e8ff") * 0.85)


def paint_rune_shard(s, spec):
    pal = spec["gem"]
    shade = {"front": 1.06, "back": 0.90, "left": 0.84, "right": 0.96, "top": 1.18, "bottom": 0.70}.get(s.face, 1.0)
    crystal_surface(s, pal[0], pal[1], pal[2], pal[3], seed=spec["seed"] + 37, center_glow=0.35)
    s.alb = np.clip(s.alb * shade, 0, 1)
    inner_bevel(s, G.rgb(pal[0]), width=0.20)
    if spec["kind"] == "storm" and s.face in ("front", "back"):
        ridge = s.cov(G.sd_seg(s.X, s.Y, s.W * 0.25, s.H * 0.78, s.W * 0.78, s.H * 0.22, 0.10))
        s.layer(ridge, G.rgb(spec["glyph_core"]), hadd=0.08, emi=G.rgb(spec["glyph_core"]) * 0.75)


def paint_world_rune(s, spec):
    if s.key == "tablet":
        paint_rune_tablet(s, spec)
    elif s.key == "cap":
        paint_rune_cap(s, spec)
    elif s.key in ("gem", "boss", "eye"):
        paint_rune_gem(s, spec)
    else:
        paint_rune_shard(s, spec)


# World rune specs are filled after the icon helpers below.
WORLD_RUNES = {}


# ---------------------------------------------------------------- rune altar
S_ALTAR = 2
ALTAR_ATLAS_SIZE = 512
# Proportions matched to native Hytale benches (ArcaneTable ~75x68x32; Alchemy ~64x53x32).
ALTAR_REGIONS = {
    "dais": (70, 6, 36),
    "tier": (60, 7, 28),
    "step": (24, 4, 5),
    "body": (44, 19, 22),
    "tabletop": (60, 6, 28),
    "runic": (36, 2, 16),
    "pillar": (6, 24, 6),
    "pcap": (9, 4, 9),
    "pcrystal": (5, 7, 5),
    "crystal": (12, 16, 12),
    "shard": (3, 5, 3),
}
# Solid volumes: thick plinth/tiers/tabletop, every stacked piece overlaps 1 unit
# into its support (so no two face planes coincide and there is no z-fighting),
# and the front step sits 0.25 units ahead of the plinth face (adjacent faces do
# not share a plane). Crystal/pillar ornaments are separated by at least 1 unit.
ALTAR_BOXES = [
    ("Dais", "dais", (70, 6, 36), (0, 3.0, 0), None),
    ("Tier", "tier", (60, 7, 28), (0, 8.5, 0), None),
    ("FrontStep", "step", (24, 4, 5), (0, 2.0, 20.75), None),
    ("Body", "body", (44, 19, 22), (0, 20.5, 0), None),
    ("Tabletop", "tabletop", (60, 6, 28), (0, 32.0, 0), None),
    ("RunicSlab", "runic", (36, 2, 16), (0, 35.0, 0), None),
    ("Pillar_FL", "pillar", (6, 24, 6), (-25, 46.0, -9), None),
    ("Pillar_FR", "pillar", (6, 24, 6), (25, 46.0, -9), None),
    ("Pillar_BL", "pillar", (6, 24, 6), (-25, 46.0, 9), None),
    ("Pillar_BR", "pillar", (6, 24, 6), (25, 46.0, 9), None),
    ("PillarCap_FL", "pcap", (9, 4, 9), (-25, 59.0, -9), None),
    ("PillarCap_FR", "pcap", (9, 4, 9), (25, 59.0, -9), None),
    ("PillarCap_BL", "pcap", (9, 4, 9), (-25, 59.0, 9), None),
    ("PillarCap_BR", "pcap", (9, 4, 9), (25, 59.0, 9), None),
    ("CapCrystal_FL", "pcrystal", (5, 7, 5), (-25, 63.5, -9), (0, 45, 0)),
    ("CapCrystal_FR", "pcrystal", (5, 7, 5), (25, 63.5, -9), (0, 45, 0)),
    ("CapCrystal_BL", "pcrystal", (5, 7, 5), (-25, 63.5, 9), (0, 45, 0)),
    ("CapCrystal_BR", "pcrystal", (5, 7, 5), (25, 63.5, 9), (0, 45, 0)),
    ("AltarCrystal", "crystal", (12, 16, 12), (0, 48.0, 0), (0, 45, 0)),
    ("OrbitShard_L", "shard", (3, 5, 3), (-17.0, 48.0, 3.0), (0, 0, 25)),
    ("OrbitShard_R", "shard", (3, 5, 3), (17.0, 48.0, -3.0), (0, 0, -25)),
]


def validate_altar_geometry():
    """Reject coincident/coplanar overlapping faces in the solid altar block."""
    axis_boxes = []
    for name, _, size, pos, rot in ALTAR_BOXES:
        if min(size) < 2:
            raise RuntimeError(f"altar {name} is thinner than 2 units: {size}")
        lo = [pos[i] - size[i] / 2 for i in range(3)]
        hi = [pos[i] + size[i] / 2 for i in range(3)]
        if lo[1] < -1e-9:
            raise RuntimeError(f"altar {name} extends below ground: {lo[1]}")
        if rot is None:
            axis_boxes.append((name, lo, hi))
    eps = 1e-9
    for i in range(len(axis_boxes)):
        n1, lo1, hi1 = axis_boxes[i]
        for j in range(i + 1, len(axis_boxes)):
            n2, lo2, hi2 = axis_boxes[j]
            for axis in range(3):
                others = [a for a in range(3) if a != axis]
                for c1 in (lo1[axis], hi1[axis]):
                    for c2 in (lo2[axis], hi2[axis]):
                        if abs(c1 - c2) > eps:
                            continue
                        overlap = all(min(hi1[a], hi2[a]) - max(lo1[a], lo2[a]) > eps for a in others)
                        equal = all(abs(lo1[a] - lo2[a]) <= eps and abs(hi1[a] - hi2[a]) <= eps for a in others)
                        if overlap or equal:
                            raise RuntimeError(f"altar coplanar overlapping faces: {n1} and {n2} on axis {axis}")
    full_lo = [min((pos[k] - size[k] / 2) for _, _, size, pos, _ in ALTAR_BOXES) for k in range(3)]
    full_hi = [max((pos[k] + size[k] / 2) for _, _, size, pos, _ in ALTAR_BOXES) for k in range(3)]
    return full_lo, full_hi


def paint_altar(s):
    k, f = s.key, s.face
    gold = (G.rgb("#ffe39a"), G.rgb("#c4923d"), G.rgb("#4b3114"))
    bronze = (G.rgb("#e0aa66"), G.rgb("#96622f"), G.rgb("#3a2411"))
    iron = (G.rgb("#9aa6b8"), G.rgb("#526074"), G.rgb("#242b38"))
    stone_light, stone_dark = "#77708f", "#211e30"
    glow = G.rgb("#9a6bff")
    cyan = G.rgb("#7df0ff")
    W, H = s.W, s.H
    if k == "dais":
        if f == "top":
            chisel_stone(s, 71, "#8a83a4", "#262236", 1.04)
            border = s.cov(np.abs(G.sd_rbox(s.X, s.Y, W / 2, H / 2, W / 2 - 1.6, H / 2 - 1.4, 1.0)) - 0.30)
            s.layer(border, gold[1], hadd=0.20, emi=gold[1] * 0.15)
            border2 = s.cov(np.abs(G.sd_rbox(s.X, s.Y, W / 2, H / 2, W / 2 - 2.6, H / 2 - 2.2, 0.8)) - 0.12)
            s.layer(border2, bronze[2] * 0.9, hadd=-0.22)
            draw_sigil(s, W / 2, H / 2, min(W, H) * 0.31, gold[0], glow, rays=12, glow=0.65)
            for cx, cy in ((3.4, 3.4), (W - 3.4, 3.4), (3.4, H - 3.4), (W - 3.4, H - 3.4)):
                s.rivet(cx, cy, 0.62, gold[0], gold[2], 0.4)
        elif f == "bottom":
            chisel_stone(s, 72, "#504b64", "#15131f", 0.85)
        else:
            chisel_stone(s, 73, stone_light, stone_dark, 0.94)
            s.inset_line(1.1, 0.8, 0.52)
            band = s.cov(np.abs(s.Y - 0.55) - 0.28)
            s.layer(band, gold[2] * 0.9, hadd=0.22)
            if f in ("front", "back"):
                for i in range(0, 8):
                    x = 3.2 + i * (W - 6.4) / 7.0
                    s.rune(x, H * 0.52, 1.3, i, gold[1] * 0.9, 0.25)
            else:
                for i in range(0, 5):
                    x = 3.0 + i * (W - 6.0) / 4.0
                    s.rune(x, H * 0.52, 1.3, i + 2, gold[1] * 0.9, 0.25)
                for x in (3.0, W - 3.0):
                    s.rivet(x, H / 2, 0.52, gold[0], gold[2], 0.34)
    elif k == "tier":
        if f == "top":
            chisel_stone(s, 76, "#827b9c", "#221e31", 1.06)
            border = s.cov(np.abs(G.sd_rbox(s.X, s.Y, W / 2, H / 2, W / 2 - 1.3, H / 2 - 1.2, 0.8)) - 0.24)
            s.layer(border, gold[1], hadd=0.20)
            inner = s.cov(np.abs(G.sd_rbox(s.X, s.Y, W / 2, H / 2, W / 2 - 2.1, H / 2 - 1.8, 0.6)) - 0.10)
            s.layer(inner, glow * 0.65, hadd=-0.15, emi=glow * 0.35)
            draw_sigil(s, W / 2, H / 2, min(W, H) * 0.33, gold[0], cyan, rays=8, glow=0.7)
        elif f == "bottom":
            chisel_stone(s, 77, "#4a4560", "#14121e", 0.85)
        else:
            chisel_stone(s, 78, stone_light, stone_dark, 0.96)
            s.inset_line(0.85, 0.6, 0.52)
            trim = s.cov(np.abs(s.Y - 0.55) - 0.25)
            s.layer(trim, gold[1] * 0.9, hadd=0.2)
            if f in ("front", "back"):
                for i in range(0, 6):
                    x = 3.0 + i * (W - 6.0) / 5.0
                    s.rune(x, H * 0.52, 1.25, i + 1, gold[0] * 0.9, 0.25)
            else:
                for i in range(0, 4):
                    x = 2.8 + i * (W - 5.6) / 3.0
                    s.rune(x, H * 0.52, 1.25, i + 3, gold[0] * 0.9, 0.25)
    elif k == "step":
        if f == "top":
            chisel_stone(s, 81, "#8e87a8", "#282439", 1.05)
            edge = s.cov(np.abs(G.sd_rbox(s.X, s.Y, W / 2, H / 2, W / 2 - 0.65, H / 2 - 0.55, 0.35)) - 0.14)
            s.layer(edge, gold[1], hadd=0.22)
            sig = _ring_mask(s, W / 2, H * 0.45, 1.15, 0.12)
            s.layer(sig, glow, hadd=0.1, emi=glow * 0.8)
            s.layer(_diamond_mask(s, W / 2, H * 0.45, 0.7, 0.7), cyan, hadd=0.12, emi=cyan * 0.8)
        elif f == "bottom":
            chisel_stone(s, 82, "#4a4560", "#14121e", 0.85)
        else:
            chisel_stone(s, 83, stone_light, stone_dark, 0.94)
            band = s.cov(np.abs(s.Y - 0.45) - 0.18)
            s.layer(band, gold[2] * 0.9, hadd=0.18)
    elif k == "body":
        if f in ("front", "back"):
            chisel_stone(s, 86 if f == "front" else 87, "#696181", "#1c192a", 1.0)
            panel = s.cov(G.sd_rbox(s.X, s.Y, W / 2, H / 2, W / 2 - 1.7, H / 2 - 1.5, 0.9))
            s.layer(panel, G.rgb("#171327"), hadd=-0.42)
            border = s.cov(np.abs(G.sd_rbox(s.X, s.Y, W / 2, H / 2, W / 2 - 2.1, H / 2 - 1.9, 0.8)) - 0.22)
            s.layer(border, gold[1], hadd=0.24)
            border2 = s.cov(np.abs(G.sd_rbox(s.X, s.Y, W / 2, H / 2, W / 2 - 2.65, H / 2 - 2.4, 0.6)) - 0.10)
            s.layer(border2, gold[0] * 0.85, hadd=0.14, emi=gold[0] * 0.18)
            draw_sigil(s, W / 2, H / 2, min(W, H) * 0.30, gold[0], glow, rays=8, glow=0.8)
            for x in (1.5, W - 1.5):
                for y in (1.4, H - 1.4):
                    s.rivet(x, y, 0.45, gold[0], gold[2], 0.34)
        elif f == "bottom":
            chisel_stone(s, 88, "#48425c", "#14121e", 0.84)
        else:
            chisel_stone(s, 89, stone_light, stone_dark, 0.95)
            for yy in (0.95, H - 0.95):
                band = s.cov(np.abs(s.Y - yy) - 0.30)
                s.layer(band, gold[1] * 0.85, hadd=0.22)
                line = s.cov(np.abs(s.Y - yy) - 0.10)
                s.layer(line, gold[0] * 0.9, hadd=0.16, emi=gold[0] * 0.2)
            for x in (W * 0.32, W * 0.68):
                s.rune(x, H * 0.5, 1.9, int(x) % 5, cyan * 0.9, 0.65)
    elif k == "tabletop":
        if f == "top":
            chisel_stone(s, 91, "#8f88aa", "#28243a", 1.08)
            border = s.cov(np.abs(G.sd_rbox(s.X, s.Y, W / 2, H / 2, W / 2 - 1.5, H / 2 - 1.3, 0.9)) - 0.28)
            s.layer(border, gold[1], hadd=0.22, emi=gold[1] * 0.14)
            inner_line = s.cov(np.abs(G.sd_rbox(s.X, s.Y, W / 2, H / 2, W / 2 - 2.2, H / 2 - 1.9, 0.7)) - 0.11)
            s.layer(inner_line, bronze[2] * 0.9, hadd=-0.18)
            draw_sigil(s, W / 2, H / 2, min(W, H) * 0.32, gold[0], glow, rays=8, glow=0.72)
            for cx, cy in ((3.2, 3.2), (W - 3.2, 3.2), (3.2, H - 3.2), (W - 3.2, H - 3.2)):
                s.rivet(cx, cy, 0.58, gold[0], gold[2], 0.36)
        elif f == "bottom":
            chisel_stone(s, 92, "#46405a", "#13111d", 0.84)
        else:
            chisel_stone(s, 93, stone_light, stone_dark, 0.96)
            band = s.cov(np.abs(s.Y - 0.55) - 0.28)
            s.layer(band, gold[1], hadd=0.24)
            low = s.cov(np.abs(s.Y - (H - 0.55)) - 0.24)
            s.layer(low, bronze[2], hadd=0.2)
            if f in ("front", "back"):
                for i in range(0, 6):
                    x = 3.0 + i * (W - 6.0) / 5.0
                    s.rune(x, H * 0.52, 1.15, i + 2, gold[0] * 0.9, 0.30)
            else:
                for i in range(0, 4):
                    x = 3.0 + i * (W - 6.0) / 3.0
                    s.rune(x, H * 0.52, 1.15, i + 4, cyan * 0.8, 0.45)
    elif k == "runic":
        if f == "top":
            s.alb = G.L3(G.rgb("#16122c"), G.rgb("#362660"), np.clip(0.35 + 0.45 * G.fbm(s.X * 0.6, s.Y * 0.6, 94, 3), 0, 1))
            s.hgt = (G.fbm(s.X * 0.8, s.Y * 0.8, 95, 3) - 0.5) * 0.15
            border = s.cov(np.abs(G.sd_rbox(s.X, s.Y, W / 2, H / 2, W / 2 - 0.9, H / 2 - 0.75, 0.55)) - 0.16)
            s.layer(border, gold[0], hadd=0.22, emi=gold[0] * 0.5)
            inner = s.cov(np.abs(G.sd_rbox(s.X, s.Y, W / 2, H / 2, W / 2 - 1.5, H / 2 - 1.25, 0.4)) - 0.08)
            s.layer(inner, cyan, hadd=0.10, emi=cyan * 0.8)
            draw_sigil(s, W / 2, H / 2, min(W, H) * 0.32, gold[0], cyan, rays=12, glow=1.0)
            # extra orbiting rune glyphs
            for i in range(6):
                a = i * math.pi / 3 + math.pi / 6
                s.rune(W / 2 + min(W, H) * 0.42 * math.cos(a), H / 2 + min(W, H) * 0.42 * math.sin(a),
                       0.95, i, gold[0], 0.7)
        elif f == "bottom":
            chisel_stone(s, 96, "#3d3757", "#11101a", 0.82)
        else:
            chisel_stone(s, 97, "#4c4568", "#19162a", 0.92)
            strip = s.cov(np.abs(s.Y - s.H * 0.5) - 0.16)
            s.layer(strip, cyan * 0.85, hadd=0.08, emi=cyan * 0.75)
            edge = s.cov(np.abs(s.Y - 0.32) - 0.11)
            s.layer(edge, gold[0], hadd=0.16, emi=gold[0] * 0.4)
    elif k == "pillar":
        if f in ("top", "bottom"):
            chisel_stone(s, 101, "#837ca0", "#252136", 1.0)
            line = s.cov(np.abs(G.sd_rbox(s.X, s.Y, W / 2, H / 2, W / 2 - 0.45, H / 2 - 0.45, 0.25)) - 0.09)
            s.layer(line, gold[2], hadd=-0.2)
            s.layer(_diamond_mask(s, W / 2, H / 2, 0.95, 0.95), glow, hadd=0.15, emi=glow * 0.75)
        else:
            chisel_stone(s, 102, "#7a7396", "#221e31", 0.94)
            for yy in (0.75, H - 0.75):
                cap = s.cov(np.abs(s.Y - yy) - 0.42)
                s.layer(cap, gold[1], hadd=0.25)
                cap_hi = s.cov(np.abs(s.Y - yy) - 0.13)
                s.layer(cap_hi, gold[0], hadd=0.18, emi=gold[0] * 0.25)
            if f in ("front", "back"):
                slit = s.cov(G.sd_seg(s.X, s.Y, W / 2, 2.1, W / 2, H - 2.1, 0.14))
                s.layer(slit, cyan, hadd=0.08, emi=cyan * 0.85)
                for yy in (3.4, H / 2, H - 3.4):
                    s.layer(_diamond_mask(s, W / 2, yy, 0.46, 0.62), glow, hadd=0.14, emi=glow * 0.75)
    elif k == "pcap":
        G.setm(s, G.metal(s, *gold, seed=104, patina=0.05, pit=0.25))
        s.inset_line(0.5, 0.35, 0.56)
        if f == "top":
            cx, cy = W / 2, H / 2
            s.layer(s.cov(G.sd_rbox(s.X, s.Y, cx, cy, W * 0.27, H * 0.27, 0.35)), G.rgb("#241c33"), hadd=-0.45)
            s.layer(_ring_mask(s, cx, cy, min(W, H) * 0.30, 0.13), cyan, hadd=0.12, emi=cyan * 0.8)
            s.layer(s.cov(G.sd_circ(s.X, s.Y, cx, cy, min(W, H) * 0.13)), glow, hadd=0.16, emi=glow * 0.8)
        else:
            if f in ("front", "back"):
                cx, cy = W / 2, H / 2
                d = np.abs(s.X - cx) * 0.84 + np.abs(s.Y - cy) - min(W, H) * 0.28
                s.layer(s.cov(d), glow, hadd=0.25, emi=glow * 0.85)
                s.layer(s.cov(d + 0.20), cyan, hadd=0.22, emi=cyan * 0.75)
            for x in (0.9, W - 0.9):
                s.rivet(x, H / 2, 0.26, gold[0], gold[2], 0.28)
    elif k == "pcrystal":
        shade = {"front": 1.08, "back": 0.90, "left": 0.84, "right": 0.98, "top": 1.2, "bottom": 0.7}.get(f, 1.0)
        crystal_surface(s, "#2a1466", "#7040d8", "#b784ff", "#f5e8ff", seed=107, center_glow=0.55)
        s.alb = np.clip(s.alb * shade, 0, 1)
        inner_bevel(s, G.rgb("#22105a"), width=0.22)
    elif k == "crystal":
        shade = {"front": 1.08, "back": 0.90, "left": 0.82, "right": 0.96, "top": 1.2, "bottom": 0.68}.get(f, 1.0)
        crystal_surface(s, "#122a67", "#2f7ee0", "#7bd8ff", "#f2fbff", seed=109, center_glow=0.78)
        s.alb = np.clip(s.alb * shade, 0, 1)
        inner_bevel(s, G.rgb("#10235a"), width=0.30)
        if f in ("front", "back"):
            cx, cy = W / 2, H / 2
            halo = np.clip(1 - np.hypot((s.X - cx) / (W * 0.32), (s.Y - cy) / (H * 0.32)), 0, 1) ** 1.6
            s.layer(halo * 0.65, G.rgb("#c8f6ff"), emi=G.rgb("#c8f6ff") * 0.85)
            for i in range(6):
                a = i * math.pi / 3 + math.pi / 6
                s.layer(s.cov(G.sd_seg(s.X, s.Y, cx, cy,
                                       cx + W * 0.30 * math.cos(a), cy + H * 0.22 * math.sin(a), 0.10)),
                        G.rgb("#d9fbff"), hadd=0.08, emi=G.rgb("#d9fbff") * 0.65)
    elif k == "shard":
        shade = {"front": 1.06, "back": 0.90, "left": 0.84, "right": 0.96, "top": 1.18, "bottom": 0.7}.get(f, 1.0)
        crystal_surface(s, "#2a1466", "#7040d8", "#b784ff", "#f5e8ff", seed=112, center_glow=0.5)
        s.alb = np.clip(s.alb * shade, 0, 1)
        inner_bevel(s, G.rgb("#22105a"), width=0.19)
    else:
        G.setm(s, G.metal(s, *iron, seed=115))


# ---------------------------------------------------------------- icons
def _icon_shadow(d, S):
    d.ellipse((52, 216, 204, 248), fill=(8, 8, 14, 125))


def draw_ember_icon():
    def draw(img, S):
        d = ImageDraw.Draw(img)
        dark = (31, 8, 12, 255)
        deep = (95, 15, 13, 255)
        red = (198, 34, 18, 255)
        orange = (255, 112, 27, 255)
        gold = (255, 203, 77, 255)
        hot = (255, 242, 174, 255)
        bronze = (168, 103, 39, 255)
        bronze_hi = (255, 212, 113, 255)
        _icon_shadow(d, S)
        # top pendant bail
        d.ellipse((105, 24, 151, 70), outline=dark, width=11 * S)
        d.ellipse((105, 24, 151, 70), outline=bronze_hi, width=6 * S)
        d.ellipse((117, 36, 139, 58), fill=(0, 0, 0, 0))
        # heart silhouette
        pts = [(128, 224), (63, 159), (43, 122), (46, 88), (69, 62), (99, 56), (128, 80),
               (157, 56), (187, 62), (210, 88), (213, 122), (193, 159)]
        G.poly_outline(d, pts, red, dark, 7 * S)
        # inner darker edge/facets
        d.polygon([(128, 210), (76, 154), (60, 119), (66, 94), (88, 76), (108, 72), (128, 94)], fill=deep)
        d.polygon([(128, 210), (180, 154), (196, 119), (190, 94), (168, 76), (148, 72), (128, 94)], fill=orange)
        # bright core
        for r, col in ((64, orange), (44, gold), (25, hot), (11, (255, 250, 228, 255))):
            d.ellipse((128 - r, 138 - r, 128 + r, 138 + r), fill=col)
        # flame-like facets
        d.polygon([(128, 62), (146, 104), (137, 140), (151, 190), (128, 208), (107, 186), (119, 140), (111, 104)], fill=(255, 168, 48, 255))
        d.polygon([(128, 78), (137, 112), (131, 142), (139, 180), (128, 197), (118, 176), (124, 140), (120, 110)], fill=gold)
        d.polygon([(128, 104), (134, 133), (128, 160), (122, 132)], fill=hot)
        # cage band
        band = [(49, 168), (207, 168), (190, 198), (178, 210), (78, 210), (66, 198)]
        G.poly_outline(d, band, bronze, dark, 6 * S)
        d.polygon([(61, 172), (195, 172), (186, 184), (70, 184)], fill=bronze_hi)
        d.line([(68, 197), (188, 197)], fill=dark, width=4 * S)
        for xx in (88, 128, 168):
            d.ellipse((xx - 7, 186, xx + 7, 200), fill=dark)
            d.ellipse((xx - 4, 188, xx + 2, 194), fill=bronze_hi)
        # center gem on band
        d.polygon([(128, 177), (141, 190), (128, 204), (115, 190)], fill=orange, outline=dark)
        d.polygon([(128, 183), (135, 190), (128, 198), (121, 190)], fill=hot)
        # sparks
        for sx, sy, r, col in ((52, 72, 5, gold), (202, 66, 5, gold), (218, 148, 4, orange), (36, 146, 4, orange), (128, 16, 4, hot)):
            d.polygon([(sx, sy - r * 2), (sx + r, sy), (sx, sy + r * 2), (sx - r, sy)], fill=col)

    return G.ss_draw(draw, 4)


def draw_frost_icon():
    def draw(img, S):
        d = ImageDraw.Draw(img)
        outline = (13, 22, 44, 255)
        navy = (22, 55, 99, 255)
        blue = (47, 132, 206, 255)
        cyan = (117, 231, 255, 255)
        white = (242, 255, 255, 255)
        silver = (205, 226, 240, 255)
        _icon_shadow(d, S)
        # octagonal medallion background
        octa = [(78, 58), (178, 58), (220, 100), (220, 156), (178, 198), (78, 198), (36, 156), (36, 100)]
        G.poly_outline(d, octa, navy, outline, 8 * S)
        inner = [(81, 66), (175, 66), (210, 103), (210, 153), (175, 190), (81, 190), (46, 153), (46, 103)]
        d.polygon(inner, fill=(19, 49, 93, 255))
        d.line(inner + [inner[0]], fill=silver, width=3 * S)
        # snowflake arms
        cx, cy = 128, 128
        for i in range(6):
            a = math.radians(i * 60 + 30)
            x1, y1 = cx + 78 * math.cos(a), cy + 78 * math.sin(a)
            d.line([(cx, cy), (x1, y1)], fill=outline, width=14 * S)
            d.line([(cx, cy), (x1, y1)], fill=cyan, width=8 * S)
            d.line([(cx, cy), (x1, y1)], fill=white, width=3 * S)
            # side branches
            bx, by = cx + 47 * math.cos(a), cy + 47 * math.sin(a)
            for da in (-0.62, 0.62):
                x2, y2 = bx + 27 * math.cos(a + da), by + 27 * math.sin(a + da)
                d.line([(bx, by), (x2, y2)], fill=outline, width=10 * S)
                d.line([(bx, by), (x2, y2)], fill=cyan, width=5 * S)
                d.line([(bx, by), (x2, y2)], fill=white, width=2 * S)
            # diamond tip
            tx, ty = cx + 78 * math.cos(a), cy + 78 * math.sin(a)
            d.polygon([(tx, ty - 13), (tx + 10, ty), (tx, ty + 13), (tx - 10, ty)], fill=white, outline=outline)
        # central ice gem
        d.polygon([(128, 82), (166, 128), (128, 174), (90, 128)], fill=blue, outline=outline)
        d.polygon([(128, 93), (154, 128), (128, 163), (102, 128)], fill=cyan)
        d.polygon([(128, 104), (143, 128), (128, 152), (113, 128)], fill=white)
        # sparkles
        for sx, sy, r in ((52, 76, 4), (204, 76, 4), (206, 180, 4), (50, 180, 4), (128, 36, 3)):
            d.polygon([(sx, sy - r * 2), (sx + r, sy), (sx, sy + r * 2), (sx - r, sy)], fill=white)

    return G.ss_draw(draw, 4)


def draw_feather_icon():
    def draw(img, S):
        d = ImageDraw.Draw(img)
        outline = (9, 42, 49, 255)
        dark = (10, 78, 82, 255)
        teal = (24, 164, 156, 255)
        cyan = (103, 235, 222, 255)
        pale = (227, 255, 250, 255)
        gold = (247, 211, 122, 255)
        gold_dark = (126, 86, 34, 255)
        _icon_shadow(d, S)
        # curved feather spine from bottom-left to top-right
        spine = [(72, 205), (91, 171), (116, 136), (144, 99), (172, 66), (196, 42)]
        # build vane outline around the spine
        left_edge = [(58, 194), (66, 158), (88, 122), (116, 87), (150, 58), (186, 34), (198, 38),
                     (186, 60), (166, 82), (144, 108), (122, 136), (102, 164), (86, 194)]
        right_edge = [(86, 198), (96, 166), (118, 132), (144, 100), (174, 70), (200, 50), (202, 66),
                      (190, 92), (168, 118), (144, 148), (120, 176), (102, 200)]
        G.poly_outline(d, left_edge, teal, outline, 5 * S)
        G.poly_outline(d, right_edge, cyan, outline, 5 * S)
        # inner highlight facets
        d.polygon([(86, 176), (98, 139), (129, 99), (169, 56), (187, 39), (174, 67), (143, 101), (113, 137)], fill=(151, 247, 237, 255))
        d.polygon([(104, 175), (123, 140), (151, 104), (184, 66), (195, 49), (180, 82), (153, 117), (129, 151)], fill=pale)
        # dark notch/barbs lines
        for (x0, y0, x1, y1) in [(88, 158, 107, 137), (105, 132, 126, 109), (126, 104, 146, 82),
                                 (147, 80, 168, 58), (63, 178, 82, 160), (78, 152, 99, 130),
                                 (100, 122, 121, 99), (123, 94, 145, 71), (147, 68, 171, 48)]:
            d.line([(x0, y0), (x1, y1)], fill=dark, width=2 * S)
        # spine
        d.line(spine, fill=outline, width=11 * S)
        d.line(spine, fill=gold, width=6 * S)
        d.line([(78, 197), (92, 169), (117, 134), (146, 97), (173, 64), (194, 43)], fill=(255, 245, 194, 255), width=2 * S)
        # gold quill cap and gem
        d.polygon([(54, 216), (69, 194), (85, 204), (72, 228)], fill=gold_dark, outline=outline)
        d.polygon([(59, 214), (70, 198), (79, 205), (69, 222)], fill=gold)
        d.polygon([(66, 228), (58, 242), (76, 236), (78, 224)], fill=cyan, outline=outline)
        # wind swirls and sparkles
        for pts, col, w in [([(120, 60), (150, 44), (180, 48), (196, 62)], pale, 2), ([(30, 150), (46, 130), (74, 130)], pale, 2),
                            ([(196, 176), (216, 162), (222, 140)], cyan, 2)]:
            d.line(pts, fill=col, width=w * S, joint="curve")
        for sx, sy, r in ((48, 96, 4), (210, 96, 4), (210, 190, 3), (146, 26, 3)):
            d.polygon([(sx, sy - r * 2), (sx + r, sy), (sx, sy + r * 2), (sx - r, sy)], fill=pale)

    return G.ss_draw(draw, 4)


def draw_void_icon():
    def draw(img, S):
        d = ImageDraw.Draw(img)
        outline = (8, 6, 15, 255)
        obsidian = (25, 20, 43, 255)
        obsidian_hi = (74, 55, 122, 255)
        dark_violet = (35, 17, 64, 255)
        violet = (120, 51, 203, 255)
        magenta = (216, 84, 255, 255)
        lilac = (241, 213, 255, 255)
        cyan = (130, 235, 255, 255)
        white = (255, 255, 255, 255)
        _icon_shadow(d, S)
        # obsidian claws / frame
        for pts in [[(36, 80), (74, 72), (93, 91), (60, 105)], [(176, 91), (195, 72), (222, 80), (198, 106)],
                    [(37, 176), (63, 150), (94, 166), (61, 190)], [(196, 165), (220, 176), (197, 192), (164, 170)]]:
            G.poly_outline(d, pts, obsidian, outline, 5 * S)
            d.line([pts[1], pts[2]], fill=obsidian_hi, width=2 * S)
        # almond eye outer shape
        eye = [(24, 128), (63, 85), (128, 64), (193, 85), (232, 128), (193, 171), (128, 192), (63, 171)]
        G.poly_outline(d, eye, dark_violet, outline, 8 * S)
        inner = [(40, 128), (73, 95), (128, 77), (183, 95), (216, 128), (183, 161), (128, 179), (73, 161)]
        d.polygon(inner, fill=(17, 14, 35, 255))
        d.line(inner + [inner[0]], fill=obsidian_hi, width=3 * S)
        # iris rings
        cx, cy = 128, 128
        for r, col, w in ((58, outline, 9), (58, violet, 4), (47, dark_violet, 0), (44, magenta, 5)):
            if col == dark_violet:
                d.ellipse((cx - r, cy - r, cx + r, cy + r), fill=dark_violet)
            else:
                d.ellipse((cx - r, cy - r, cx + r, cy + r), outline=col, width=(w * S if w else 1))
        # radial iris streaks
        for i in range(18):
            a = i * math.pi / 9
            r0, r1 = 31 + (i % 3) * 3, 52 - (i % 4) * 2
            col = lilac if i % 2 == 0 else magenta
            d.line([(cx + r0 * math.cos(a), cy + r0 * math.sin(a)), (cx + r1 * math.cos(a), cy + r1 * math.sin(a))],
                   fill=col, width=2 * S)
        d.ellipse((cx - 31, cy - 31, cx + 31, cy + 31), fill=(57, 23, 104, 255), outline=cyan, width=4 * S)
        d.ellipse((cx - 24, cy - 24, cx + 24, cy + 24), fill=(112, 42, 188, 255))
        # vertical slit pupil
        d.ellipse((cx - 12, cy - 38, cx + 12, cy + 38), fill=(4, 3, 8, 255), outline=lilac, width=3 * S)
        d.ellipse((cx - 6, cy - 30, cx + 6, cy + 30), fill=(0, 0, 0, 255))
        # glints
        d.ellipse((cx - 38, cy - 32, cx - 18, cy - 12), fill=white)
        d.ellipse((cx + 18, cy + 18, cx + 29, cy + 29), fill=cyan)
        d.ellipse((cx - 46, cy + 22, cx - 38, cy + 30), fill=lilac)
        # starfield specks inside sclera
        for sx, sy, r in ((72, 116, 2), (186, 112, 2), (86, 148, 2), (170, 150, 2), (128, 86, 2), (128, 174, 2)):
            d.ellipse((sx - r, sy - r, sx + r, sy + r), fill=lilac)
        # floating violet shards
        for pts in [[(48, 48), (60, 30), (72, 48), (60, 66)], [(188, 206), (200, 188), (212, 206), (200, 224)]]:
            G.poly_outline(d, pts, violet, outline, 4 * S)
            d.line([pts[1], pts[3]], fill=lilac, width=2 * S)

    return G.ss_draw(draw, 4)


    # ------------------------------------------------------------ world rune icons
def _rgba(h, a=255):
    return tuple(int(h[i:i + 2], 16) for i in (1, 3, 5)) + (a,)


def _draw_world_rune_glyph(d, kind, S, cx, cy, cfg):
    outline = cfg["outline"]
    main = cfg["glyph"]
    core = cfg["glyph_core"]
    dim = cfg["glyph_dim"]
    if kind == "ember":
        diamond = [(cx, cy - 48), (cx + 46, cy), (cx, cy + 50), (cx - 46, cy)]
        d.line(diamond + [diamond[0]], fill=outline, width=16 * S)
        d.line(diamond + [diamond[0]], fill=main, width=10 * S)
        d.line(diamond + [diamond[0]], fill=core, width=4 * S)
        flame = [(cx, cy - 32), (cx + 20, cy + 2), (cx + 12, cy + 24), (cx, cy + 38),
                 (cx - 12, cy + 24), (cx - 20, cy + 2)]
        G.poly_outline(d, flame, main, outline, 4 * S)
        d.polygon([(cx, cy - 16), (cx + 10, cy + 4), (cx + 6, cy + 18), (cx, cy + 28),
                   (cx - 6, cy + 18), (cx - 10, cy + 4)], fill=cfg["glyph_core"])
        d.polygon([(cx, cy - 4), (cx + 4, cy + 8), (cx, cy + 20), (cx - 4, cy + 8)], fill=(255, 255, 255, 255))
    elif kind == "frost":
        for i in range(6):
            a = math.radians(i * 60 + 30)
            x1, y1 = cx + 48 * math.cos(a), cy + 48 * math.sin(a)
            d.line([(cx, cy), (x1, y1)], fill=outline, width=14 * S)
            d.line([(cx, cy), (x1, y1)], fill=main, width=8 * S)
            d.line([(cx, cy), (x1, y1)], fill=core, width=3 * S)
            bx, by = cx + 29 * math.cos(a), cy + 29 * math.sin(a)
            for da in (-0.62, 0.62):
                x2, y2 = bx + 22 * math.cos(a + da), by + 22 * math.sin(a + da)
                d.line([(bx, by), (x2, y2)], fill=outline, width=10 * S)
                d.line([(bx, by), (x2, y2)], fill=main, width=5 * S)
                d.line([(bx, by), (x2, y2)], fill=core, width=2 * S)
            tx, ty = cx + 48 * math.cos(a), cy + 48 * math.sin(a)
            d.polygon([(tx, ty - 10), (tx + 8, ty), (tx, ty + 10), (tx - 8, ty)], fill=core, outline=outline)
        d.polygon([(cx, cy - 24), (cx + 20, cy), (cx, cy + 24), (cx - 20, cy)], fill=main, outline=outline)
        d.polygon([(cx, cy - 14), (cx + 11, cy), (cx, cy + 14), (cx - 11, cy)], fill=core)
    elif kind == "storm":
        bolt = [(cx + 16, cy - 56), (cx - 28, cy + 2), (cx - 2, cy + 6),
                (cx - 20, cy + 56), (cx + 34, cy - 8), (cx + 8, cy - 12), (cx + 30, cy - 56)]
        G.poly_outline(d, bolt, main, outline, 6 * S)
        d.polygon([(cx + 16, cy - 46), (cx - 12, cy - 4), (cx + 4, cy), (cx - 8, cy + 38),
                   (cx + 20, cy - 8), (cx + 2, cy - 10), (cx + 22, cy - 44)], fill=core)
        for pts in ([(cx - 44, cy - 30), (cx - 30, cy - 16), (cx - 40, cy - 2)],
                    [(cx + 38, cy + 10), (cx + 48, cy + 24), (cx + 38, cy + 40)]):
            d.line(pts, fill=outline, width=10 * S, joint="curve")
            d.line(pts, fill=dim, width=5 * S, joint="curve")
    else:
        for r in (44, 24):
            d.ellipse((cx - r, cy - r, cx + r, cy + r), outline=outline, width=11 * S)
            d.ellipse((cx - r, cy - r, cx + r, cy + r), outline=main, width=6 * S)
            d.ellipse((cx - r, cy - r, cx + r, cy + r), outline=core if r == 24 else dim, width=2 * S)
        d.ellipse((cx - 16, cy - 44, cx + 16, cy + 44), fill=outline)
        d.ellipse((cx - 12, cy - 40, cx + 12, cy + 40), fill=(4, 3, 8, 255), outline=core, width=3 * S)
        d.ellipse((cx - 5, cy - 30, cx + 5, cy + 30), fill=(0, 0, 0, 255))
        d.ellipse((cx - 30, cy - 34, cx - 12, cy - 16), fill=(255, 255, 255, 255))
        d.ellipse((cx + 18, cy + 14, cx + 28, cy + 24), fill=core)
        for sx, sy, r in ((cx - 54, cy - 50, 4), (cx + 52, cy - 44, 3), (cx - 50, cy + 48, 3), (cx + 54, cy + 48, 4)):
            d.polygon([(sx, sy - r * 2), (sx + r, sy), (sx, sy + r * 2), (sx - r, sy)], fill=core)


def draw_world_rune_icon(kind, cfg):
    def draw(img, S):
        d = ImageDraw.Draw(img)
        outline = cfg["outline"]
        stone_dark, stone_mid, stone_light = cfg["stone"]
        trim_hi, trim_mid, trim_dark = cfg["trim"]
        main, core, dim = cfg["glyph"], cfg["glyph_core"], cfg["glyph_dim"]
        _icon_shadow(d, S)
        # elemental side pieces behind the tablet
        if kind == "ember":
            for pts in ([(42, 88), (58, 62), (72, 92), (56, 118)], [(186, 116), (204, 92), (216, 124), (198, 150)],
                        [(42, 168), (54, 148), (64, 174), (50, 192)]):
                G.poly_outline(d, pts, main, outline, 4 * S)
                d.line([pts[0], pts[2]], fill=core, width=2 * S)
        elif kind == "frost":
            for pts in ([(44, 112), (58, 82), (70, 114), (56, 142)], [(188, 124), (202, 94), (216, 126), (202, 152)]):
                G.poly_outline(d, pts, main, outline, 4 * S)
                d.line([pts[0], pts[2]], fill=core, width=2 * S)
        elif kind == "storm":
            for pts in ([(34, 88), (62, 100), (50, 114), (72, 130), (46, 146)],
                        [(222, 92), (194, 106), (208, 120), (184, 134), (210, 148)]):
                G.poly_outline(d, pts, main, outline, 4 * S)
                d.line(pts, fill=core, width=3 * S, joint="curve")
        else:
            for pts in ([(52, 62), (64, 82), (52, 104), (40, 82)], [(204, 152), (216, 172), (204, 194), (192, 172)]):
                G.poly_outline(d, pts, main, outline, 4 * S)
                d.polygon(pts, fill=dim)
                d.line([pts[0], pts[2]], fill=core, width=2 * S)
        # tablet body
        body = [(74, 40), (182, 40), (198, 60), (198, 194), (180, 220), (76, 220), (58, 194), (58, 60)]
        G.poly_outline(d, body, stone_mid, outline, 8 * S)
        d.polygon([(72, 46), (96, 46), (96, 214), (78, 214), (64, 192), (64, 62)], fill=stone_dark)
        d.polygon([(160, 46), (184, 46), (192, 62), (192, 192), (178, 214), (160, 214)], fill=stone_light)
        d.polygon([(96, 46), (160, 46), (160, 214), (96, 214)], fill=stone_mid)
        frame = [(80, 52), (176, 52), (188, 66), (188, 188), (174, 208), (82, 208), (68, 188), (68, 66)]
        d.line(frame + [frame[0]], fill=trim_dark, width=5 * S)
        d.line(frame + [frame[0]], fill=trim_mid, width=2 * S)
        # arcane glyph
        _draw_world_rune_glyph(d, kind, S, 128, 131, cfg)
        # stone highlight and cracks
        d.line([(100, 58), (100, 86)], fill=mix_tuple(stone_light, (255, 255, 255, 255), 0.45), width=2 * S)
        d.line([(164, 176), (170, 196)], fill=stone_dark, width=2 * S)
        # top cap
        top_cap = [(66, 24), (190, 24), (198, 42), (58, 42)]
        G.poly_outline(d, top_cap, trim_mid, outline, 6 * S)
        d.polygon([(72, 28), (184, 28), (189, 36), (67, 36)], fill=trim_hi)
        d.line([(64, 40), (192, 40)], fill=trim_dark, width=3 * S)
        d.polygon([(128, 25), (138, 33), (128, 41), (118, 33)], fill=main, outline=outline)
        d.polygon([(128, 28), (133, 33), (128, 38), (123, 33)], fill=core)
        # bottom cap
        bottom_cap = [(58, 216), (198, 216), (188, 238), (68, 238)]
        G.poly_outline(d, bottom_cap, trim_mid, outline, 6 * S)
        d.polygon([(66, 220), (190, 220), (183, 230), (73, 230)], fill=trim_hi)
        d.line([(66, 234), (190, 234)], fill=trim_dark, width=3 * S)
        # rivets
        for xx, yy in ((74, 68), (182, 68), (74, 198), (182, 198)):
            d.ellipse((xx - 5, yy - 5, xx + 5, yy + 5), fill=trim_dark, outline=outline, width=2 * S)
            d.ellipse((xx - 2, yy - 3, xx + 1, yy), fill=trim_hi)
        # sparkles
        for sx, sy, r in cfg["sparkles"]:
            d.polygon([(sx, sy - r * 2), (sx + r, sy), (sx, sy + r * 2), (sx - r, sy)], fill=core)
            if r >= 4:
                d.ellipse((sx - 2, sy - 2, sx + 2, sy + 2), fill=(255, 255, 255, 255))

    return G.ss_draw(draw, 4)


def mix_tuple(c1, c2, t):
    return tuple(int(c1[i] * (1 - t) + c2[i] * t) for i in range(3)) + (255,)


def draw_altar_icon():
    def draw(img, S):
        d = ImageDraw.Draw(img)
        outline = (17, 13, 28, 255)
        stone_dark = (43, 37, 66, 255)
        stone_mid = (89, 81, 124, 255)
        stone_light = (139, 130, 174, 255)
        gold_hi = (255, 226, 146, 255)
        gold_mid = (194, 142, 58, 255)
        gold_dark = (72, 47, 18, 255)
        violet = (153, 102, 255, 255)
        cyan = (123, 239, 255, 255)
        dim_cyan = (61, 137, 180, 255)
        white = (244, 252, 255, 255)
        _icon_shadow(d, S)
        # soft glow behind the central crystal
        d.ellipse((70, 28, 186, 142), fill=(111, 198, 255, 42))
        d.ellipse((88, 46, 168, 126), fill=(169, 119, 255, 38))

        def pillar(x0, top_y, bottom_y, width, back=False):
            x1 = x0 + width
            d.rounded_rectangle((x0, top_y, x1, bottom_y), radius=5,
                                fill=stone_mid if not back else stone_dark, outline=outline, width=5 * S)
            d.rectangle((x0 + width * 0.18, top_y + 14, x0 + width * 0.50, bottom_y - 10),
                        fill=stone_light if not back else stone_mid)
            d.line([(x0 + width * 0.68, top_y + 24), (x0 + width * 0.68, bottom_y - 18)],
                   fill=cyan if not back else dim_cyan, width=3 * S)
            # gold bands
            for yy in (top_y + 8, bottom_y - 12):
                d.rectangle((x0 - 3, yy, x1 + 3, yy + 9), fill=gold_mid, outline=outline, width=3 * S)
                d.line([(x0, yy + 2), (x1, yy + 2)], fill=gold_hi, width=2 * S)
            # cap
            cap = [(x0 - 6, top_y - 10), (x1 + 6, top_y - 10), (x1 + 3, top_y + 3), (x0 - 3, top_y + 3)]
            G.poly_outline(d, cap, gold_mid, outline, 4 * S)
            d.line([(x0 - 2, top_y - 7), (x1 + 2, top_y - 7)], fill=gold_hi, width=2 * S)
            # pylon crystal
            cx = (x0 + x1) / 2
            cy = top_y - 26
            crystal = [(cx, cy - 19), (cx + 11, cy), (cx, cy + 19), (cx - 11, cy)]
            d.ellipse((cx - 18, cy - 18, cx + 18, cy + 18), fill=(159, 113, 255, 48))
            G.poly_outline(d, crystal, violet, outline, 4 * S)
            d.polygon([(cx, cy - 14), (cx + 5, cy), (cx, cy + 14), (cx - 5, cy)], fill=cyan)
            d.line([(cx, cy - 14), (cx, cy + 14)], fill=white, width=2 * S)

        # back pillars (further out so the central crystal reads clearly)
        pillar(64, 78, 146, 22, back=True)
        pillar(170, 78, 146, 22, back=True)
        # central floating crystal
        cx, cy = 128, 84
        crystal = [(128, 20), (157, 58), (164, 88), (128, 132), (92, 88), (99, 58)]
        G.poly_outline(d, crystal, (88, 63, 178, 255), outline, 8 * S)
        d.polygon([(128, 26), (99, 58), (92, 88), (128, 126), (118, 74)], fill=(43, 86, 170, 255))
        d.polygon([(128, 26), (157, 58), (164, 88), (128, 126), (140, 74)], fill=(74, 167, 232, 255))
        d.polygon([(128, 44), (146, 72), (140, 92), (128, 112), (116, 92), (110, 72)], fill=cyan)
        d.polygon([(128, 56), (136, 74), (128, 96), (120, 74)], fill=(239, 252, 255, 255))
        d.line([(128, 20), (128, 132)], fill=(226, 250, 255, 180), width=2 * S)
        # tabletop top face (isometric rhombus)
        top = [(24, 154), (128, 132), (232, 154), (128, 178)]
        G.poly_outline(d, top, stone_mid, outline, 7 * S)
        d.polygon([(32, 154), (128, 136), (224, 154), (128, 172)], fill=(105, 97, 146, 255))
        inner = [(58, 154), (128, 140), (198, 154), (128, 168)]
        G.poly_outline(d, inner, (31, 24, 56, 255), gold_mid, 3 * S)
        # glowing rune circle on the tabletop
        cx, cy = 128, 154
        for r, col, w in ((25, gold_hi, 2), (16, cyan, 2), (7, white, 2)):
            d.ellipse((cx - r, cy - r * 0.42, cx + r, cy + r * 0.42), outline=col, width=w * S)
        for i in range(8):
            a = i * math.pi / 4
            d.line([(cx + 8 * math.cos(a), cy + 3.5 * math.sin(a)),
                    (cx + 23 * math.cos(a), cy + 10 * math.sin(a))], fill=gold_hi, width=2 * S)
        # tabletop front/right thickness
        left_side = [(24, 154), (128, 178), (128, 194), (24, 168)]
        right_side = [(232, 154), (128, 178), (128, 194), (232, 168)]
        G.poly_outline(d, left_side, stone_dark, outline, 5 * S)
        G.poly_outline(d, right_side, (60, 53, 89, 255), outline, 5 * S)
        d.line([(29, 160), (125, 182)], fill=gold_mid, width=3 * S)
        d.line([(227, 160), (131, 182)], fill=gold_dark, width=3 * S)
        # front pillars
        pillar(40, 98, 164, 24)
        pillar(192, 98, 164, 24)
        # body / pedestal under the tabletop
        body = [(74, 188), (182, 188), (188, 206), (68, 206)]
        G.poly_outline(d, body, stone_dark, outline, 6 * S)
        d.polygon([(82, 191), (174, 191), (178, 202), (76, 202)], fill=(58, 50, 88, 255))
        d.line([(84, 193), (172, 193)], fill=gold_mid, width=2 * S)
        # carved sigil on the body
        d.polygon([(128, 190), (145, 197), (128, 204), (111, 197)], fill=violet, outline=outline)
        d.polygon([(128, 193), (137, 197), (128, 201), (119, 197)], fill=cyan)
        # upper and lower dais steps
        step2 = [(58, 206), (198, 206), (210, 220), (46, 220)]
        G.poly_outline(d, step2, stone_mid, outline, 6 * S)
        d.polygon([(68, 209), (190, 209), (195, 216), (63, 216)], fill=stone_light)
        d.line([(60, 218), (196, 218)], fill=gold_mid, width=2 * S)
        dais = [(40, 220), (216, 220), (230, 238), (26, 238)]
        G.poly_outline(d, dais, stone_dark, outline, 7 * S)
        d.polygon([(48, 223), (208, 223), (215, 232), (41, 232)], fill=(64, 57, 95, 255))
        d.line([(44, 235), (212, 235)], fill=gold_mid, width=3 * S)
        # small rune ticks on the dais
        for i in range(0, 9):
            xx = 52 + i * 20
            col = cyan if i % 2 == 0 else gold_hi
            d.line([(xx, 226), (xx + 6, 230)], fill=col, width=2 * S)
        # floating shards beside the central crystal
        for cx, cy, col in ((78, 48, cyan), (180, 44, violet), (164, 118, cyan)):
            pts = [(cx, cy - 14), (cx + 8, cy), (cx, cy + 14), (cx - 8, cy)]
            G.poly_outline(d, pts, col, outline, 3 * S)
            d.line([(cx, cy - 10), (cx, cy + 10)], fill=white, width=2 * S)
        # sparkles
        for sx, sy, r in ((208, 58, 4), (44, 70, 3), (222, 124, 3), (32, 112, 3), (128, 12, 3)):
            d.polygon([(sx, sy - r * 2), (sx + r, sy), (sx, sy + r * 2), (sx - r, sy)], fill=gold_hi)
            d.ellipse((sx - 2, sy - 2, sx + 2, sy + 2), fill=white)

    return G.ss_draw(draw, 4)


# ---------------------------------------------------------------- world rune definitions
def ember_rune_boxes():
    return [
        ("Tablet", "tablet", (7, 9, 3), (0, -0.3, 0), None),
        ("Cap_Top", "cap", (8, 2, 4), (0, 4.7, 0), None),
        ("Cap_Bottom", "cap", (8, 2, 4), (0, -5.3, 0), None),
        ("Ember_Gem", "gem", (4, 4, 2), (0, 0.25, 1.75), (0, 0, 45)),
        ("Ember_Shard_L", "shard", (2, 3, 2), (-4.55, 1.7, 0), (0, 0, -22)),
        ("Ember_Shard_R", "shard", (2, 3, 2), (4.55, 1.7, 0), (0, 0, 22)),
    ]


def frost_rune_boxes():
    return [
        ("Tablet", "tablet", (7, 9, 3), (0, -0.3, 0), None),
        ("Cap_Top", "cap", (8, 2, 4), (0, 4.7, 0), None),
        ("Cap_Bottom", "cap", (8, 2, 4), (0, -5.3, 0), None),
        ("Frost_Boss", "boss", (4, 4, 2), (0, 0.4, 1.75), (0, 0, 45)),
        ("Frost_Icicle_L", "icicle", (2, 5, 2), (-4.55, 1.6, 0), (0, 0, 12)),
        ("Frost_Icicle_R", "icicle", (2, 5, 2), (4.55, 1.6, 0), (0, 0, -12)),
        ("Frost_Drop", "drop", (2, 3, 2), (0, -6.75, 0), (0, 0, 45)),
    ]


def storm_rune_boxes():
    return [
        ("Tablet", "tablet", (7, 9, 3), (0, -0.3, 0), None),
        ("Cap_Top", "cap", (8, 2, 4), (0, 4.7, 0), None),
        ("Cap_Bottom", "cap", (8, 2, 4), (0, -5.3, 0), None),
        ("Storm_Gem", "gem", (4, 4, 2), (0, 0.25, 1.75), (0, 0, 45)),
        ("Storm_Wing_L", "wing", (3, 6, 2), (-4.6, 1.7, 0), (0, 0, 24)),
        ("Storm_Wing_R", "wing", (3, 6, 2), (4.6, 1.7, 0), (0, 0, -24)),
    ]


def void_rune_boxes():
    return [
        ("Tablet", "tablet", (7, 9, 3), (0, -0.3, 0), None),
        ("Cap_Top", "cap", (8, 2, 4), (0, 4.7, 0), None),
        ("Cap_Bottom", "cap", (8, 2, 4), (0, -5.3, 0), None),
        ("Void_Eye", "eye", (4, 4, 2), (0, 0.4, 1.75), (0, 0, 45)),
        ("Void_Shard_L", "shard", (2, 3, 2), (-4.55, 1.8, 0), (0, 45, 45)),
        ("Void_Shard_R", "shard", (2, 3, 2), (4.55, 1.8, 0), (0, 45, -45)),
    ]


WORLD_RUNES = {
    "Ember": {
        "kind": "ember",
        "seed": 201,
        "regions": {"tablet": (7, 9, 3), "cap": (8, 2, 4), "gem": (4, 4, 2), "shard": (2, 3, 2)},
        "boxes": ember_rune_boxes,
        "stone": ("#6d4a48", "#241417"),
        "trim": ("#ffd98a", "#b4762e", "#45260f"),
        "gem": ("#3c0809", "#a81712", "#ff6418", "#ffe27a", "#fff2b0"),
        "glyph": "#ff9a32",
        "glyph_core": "#fff5bd",
        "icon": {
            "outline": (31, 13, 18, 255),
            "stone": ((35, 17, 22, 255), (87, 38, 42, 255), (124, 62, 56, 255)),
            "trim": ((255, 224, 145, 255), (181, 117, 46, 255), (68, 38, 15, 255)),
            "glyph": (255, 132, 38, 255), "glyph_core": (255, 243, 184, 255), "glyph_dim": (197, 60, 21, 255),
            "sparkles": ((44, 62, 5), (208, 54, 5), (222, 176, 4), (36, 172, 4), (128, 12, 4)),
        },
    },
    "Frost": {
        "kind": "frost",
        "seed": 211,
        "regions": {"tablet": (7, 9, 3), "cap": (8, 2, 4), "boss": (4, 4, 2),
                    "icicle": (2, 5, 2), "drop": (2, 3, 2)},
        "boxes": frost_rune_boxes,
        "stone": ("#587e9c", "#132438"),
        "trim": ("#eef9ff", "#93b7cf", "#2d4760"),
        "gem": ("#102f5b", "#2d81c9", "#7de5ff", "#f4ffff", "#ffffff"),
        "glyph": "#8feeff",
        "glyph_core": "#ffffff",
        "icon": {
            "outline": (13, 24, 48, 255),
            "stone": ((22, 47, 78, 255), (52, 105, 151, 255), (96, 164, 204, 255)),
            "trim": ((240, 253, 255, 255), (149, 190, 216, 255), (42, 74, 102, 255)),
            "glyph": (113, 236, 255, 255), "glyph_core": (250, 255, 255, 255), "glyph_dim": (55, 148, 209, 255),
            "sparkles": ((46, 66, 4), (210, 52, 4), (218, 184, 4), (38, 180, 4), (128, 14, 3)),
        },
    },
    "Storm": {
        "kind": "storm",
        "seed": 221,
        "regions": {"tablet": (7, 9, 3), "cap": (8, 2, 4), "gem": (4, 4, 2), "wing": (3, 6, 2)},
        "boxes": storm_rune_boxes,
        "stone": ("#4a6280", "#121c30"),
        "trim": ("#ffe6a3", "#c28f3e", "#4a3114"),
        "gem": ("#0a3f5e", "#1b86b8", "#69d8f5", "#f4fdff", "#fff3b5"),
        "glyph": "#ffe06a",
        "glyph_core": "#ffffff",
        "icon": {
            "outline": (14, 25, 43, 255),
            "stone": ((25, 38, 61, 255), (62, 86, 121, 255), (105, 132, 168, 255)),
            "trim": ((255, 231, 160, 255), (195, 145, 61, 255), (71, 47, 17, 255)),
            "glyph": (255, 216, 96, 255), "glyph_core": (255, 253, 224, 255), "glyph_dim": (86, 209, 243, 255),
            "sparkles": ((40, 64, 4), (214, 52, 4), (220, 178, 4), (38, 178, 3), (128, 12, 3)),
        },
    },
    "Void": {
        "kind": "void",
        "seed": 231,
        "regions": {"tablet": (7, 9, 3), "cap": (8, 2, 4), "eye": (4, 4, 2), "shard": (2, 3, 2)},
        "boxes": void_rune_boxes,
        "stone": ("#4b3d70", "#110d20"),
        "trim": ("#d9c7ff", "#8470b0", "#2c2246"),
        "gem": ("#1b0c3f", "#6027bd", "#c27dff", "#f6e4ff", "#d9a8ff"),
        "glyph": "#d38bff",
        "glyph_core": "#ffffff",
        "icon": {
            "outline": (13, 9, 22, 255),
            "stone": ((24, 18, 43, 255), (59, 45, 94, 255), (99, 78, 143, 255)),
            "trim": ((221, 204, 255, 255), (137, 114, 181, 255), (46, 33, 73, 255)),
            "glyph": (192, 126, 255, 255), "glyph_core": (247, 233, 255, 255), "glyph_dim": (124, 72, 209, 255),
            "sparkles": ((44, 62, 4), (210, 52, 4), (220, 180, 4), (38, 174, 3), (128, 12, 3)),
        },
    },
}


# ---------------------------------------------------------------- artifact definitions
ARTIFACTS = {
    "EmberHeart": {
        "regions": EMBER_REGIONS,
        "boxes": ember_boxes,
        "paint": paint_ember,
        "icon": draw_ember_icon,
    },
    "FrostSigil": {
        "regions": FROST_REGIONS,
        "boxes": frost_boxes,
        "paint": paint_frost,
        "icon": draw_frost_icon,
    },
    "GaleFeather": {
        "regions": FEATHER_REGIONS,
        "boxes": feather_boxes,
        "paint": paint_feather,
        "icon": draw_feather_icon,
    },
    "VoidEye": {
        "regions": VOID_REGIONS,
        "boxes": void_boxes,
        "paint": paint_void,
        "icon": draw_void_icon,
    },
}


def clean_negative_zero(value):
    """Normalize IEEE negative zero so generated JSON never serializes ``-0.0``."""
    if isinstance(value, float) and value == 0.0:
        return 0.0
    if isinstance(value, dict):
        return {k: clean_negative_zero(v) for k, v in value.items()}
    if isinstance(value, list):
        return [clean_negative_zero(v) for v in value]
    return value


def png_bytes(img):
    buf = io.BytesIO()
    img.save(buf, format="PNG")
    return buf.getvalue()


def verify_json_contract(name):
    path = ITEM_DIR / f"RuneCore_Artifact_{name}.json"
    data = json.loads(path.read_text())
    if data.get("Model") != f"Items/World/RuneCore_Artifact_{name}.blockymodel":
        raise RuntimeError(f"{path.name} must point at its dedicated artifact model")
    if abs(float(data.get("Scale", 0)) - 1.0) > 1e-6:
        raise RuntimeError(f"{path.name} must set \"Scale\": 1.0 (baked native item units)")
    if data.get("Texture") != f"Items/World/RuneCore_Artifact_{name}_Texture.png":
        raise RuntimeError(f"{path.name} texture path mismatch")
    if data.get("Icon") != f"Icons/Items/RuneCore/WorldMagic/RuneCore_Artifact_{name}.png":
        raise RuntimeError(f"{path.name} icon path mismatch")


def verify_world_rune_contract(name):
    path = ITEM_DIR / f"RuneCore_WorldRune_{name}.json"
    data = json.loads(path.read_text())
    if data.get("Model") != f"Items/World/RuneCore_WorldRune_{name}.blockymodel":
        raise RuntimeError(f"{path.name} must point at its dedicated world rune model")
    if abs(float(data.get("Scale", 0)) - 1.0) > 1e-6:
        raise RuntimeError(f"{path.name} must set \"Scale\": 1.0 (baked native item units)")
    if data.get("Texture") != f"Items/World/RuneCore_WorldRune_{name}_Texture.png":
        raise RuntimeError(f"{path.name} texture path mismatch")
    if data.get("Icon") != f"Icons/Items/RuneCore/WorldMagic/RuneCore_WorldRune_{name}.png":
        raise RuntimeError(f"{path.name} icon path mismatch")


def verify_altar_contract():
    path = ITEM_DIR / "RuneCore_RuneAltar.json"
    data = json.loads(path.read_text())
    block = data.get("BlockType", {})
    if block.get("CustomModel") != "Blocks/RuneAltar.blockymodel":
        raise RuntimeError(f"{path.name} must keep Blocks/RuneAltar.blockymodel")
    textures = block.get("CustomModelTexture", [])
    if len(textures) != 1 or textures[0].get("Texture") != "Blocks/RuneAltar_texture.png":
        raise RuntimeError(f"{path.name} must keep Blocks/RuneAltar_texture.png")
    if abs(float(block.get("CustomModelScale", 0)) - 0.5) > 1e-6:
        raise RuntimeError(f"{path.name} must set BlockType.CustomModelScale = 0.5")
    if data.get("Icon") != "Icons/Items/RuneCore/WorldMagic/RuneCore_RuneAltar.png":
        raise RuntimeError(f"{path.name} icon path mismatch")
    interactions = block.get("Interactions", {}).get("Use", {}).get("Interactions", [])
    if not interactions or interactions[0].get("Type") != "RuneCore_UseAltar":
        raise RuntimeError(f"{path.name} must keep RuneCore_UseAltar interaction")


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
    for name in ARTIFACTS:
        verify_json_contract(name)
    for name in WORLD_RUNES:
        verify_world_rune_contract(name)
    verify_altar_contract()
    validate_altar_geometry()
    changed = 0
    total = 0

    def emit(path, data):
        nonlocal changed, total
        total += 1
        changed += write_or_check(path, data, args.check)

    for name, spec in ARTIFACTS.items():
        atlas = G.Atlas(ATLAS_SIZE, ATLAS_SIZE, S, spec["regions"])
        boxes = spec["boxes"]()
        children = [G.mknode(i, n, size, pos, rot, key, atlas, model_scale=G.HELD_ITEM_MODEL_SCALE)
                    for i, (n, key, size, pos, rot) in enumerate(boxes, start=2)]
        G.ground_item_nodes(children)
        model = {"nodes": [G.root_node("R-Attachment", True, children)]}
        emit(TEX_DIR / f"RuneCore_Artifact_{name}.blockymodel",
             (json.dumps(clean_negative_zero(model), indent=2) + "\n").encode())

        tex_atlas = G.Atlas(ATLAS_SIZE, ATLAS_SIZE, S, spec["regions"])
        tex_atlas.paint(spec["paint"])
        emit(TEX_DIR / f"RuneCore_Artifact_{name}_Texture.png", png_bytes(tex_atlas.image()))

        icon_name = f"RuneCore_Artifact_{name}.png"
        icon_path = ICON_DIR / icon_name
        icon_data = icon_path.read_bytes() if icon_path.exists() else png_bytes(spec["icon"]())
        emit(icon_path, icon_data)
        emit(GALLERY_DIR / icon_name, icon_data)

    for name, spec in WORLD_RUNES.items():
        atlas = G.Atlas(WORLD_RUNE_ATLAS, WORLD_RUNE_ATLAS, S, spec["regions"])
        boxes = spec["boxes"]()
        children = [G.mknode(i, n, size, pos, rot, key, atlas, model_scale=G.HELD_ITEM_MODEL_SCALE)
                    for i, (n, key, size, pos, rot) in enumerate(boxes, start=2)]
        G.ground_item_nodes(children)
        model = {"nodes": [G.root_node("R-Attachment", True, children)]}
        emit(TEX_DIR / f"RuneCore_WorldRune_{name}.blockymodel",
             (json.dumps(clean_negative_zero(model), indent=2) + "\n").encode())

        tex_atlas = G.Atlas(WORLD_RUNE_ATLAS, WORLD_RUNE_ATLAS, S, spec["regions"])
        tex_atlas.paint(lambda s, spec=spec: paint_world_rune(s, spec))
        emit(TEX_DIR / f"RuneCore_WorldRune_{name}_Texture.png", png_bytes(tex_atlas.image()))

        icon_name = f"RuneCore_WorldRune_{name}.png"
        icon_path = ICON_DIR / icon_name
        icon_data = icon_path.read_bytes() if icon_path.exists() else png_bytes(draw_world_rune_icon(spec["kind"], spec["icon"]))
        emit(icon_path, icon_data)
        emit(GALLERY_DIR / icon_name, icon_data)

    altar_atlas = G.Atlas(ALTAR_ATLAS_SIZE, ALTAR_ATLAS_SIZE, S_ALTAR, ALTAR_REGIONS)
    altar_children = [G.mknode(i, n, size, pos, rot, key, altar_atlas)
                      for i, (n, key, size, pos, rot) in enumerate(ALTAR_BOXES, start=2)]
    altar_model = {"nodes": [G.root_node("altar_root", False, altar_children)]}
    emit(RES / "Common/Blocks/RuneAltar.blockymodel",
         (json.dumps(clean_negative_zero(altar_model), indent=2) + "\n").encode())

    altar_tex = G.Atlas(ALTAR_ATLAS_SIZE, ALTAR_ATLAS_SIZE, S_ALTAR, ALTAR_REGIONS)
    altar_tex.paint(paint_altar)
    emit(RES / "Common/Blocks/RuneAltar_texture.png", png_bytes(altar_tex.image()))

    altar_name = "RuneCore_RuneAltar.png"
    altar_icon_path = ICON_DIR / altar_name
    altar_icon_data = altar_icon_path.read_bytes() if altar_icon_path.exists() else png_bytes(draw_altar_icon())
    emit(altar_icon_path, altar_icon_data)
    emit(GALLERY_DIR / altar_name, altar_icon_data)

    if args.check:
        if changed:
            print(f"{changed}/{total} world magic visual assets out of date", file=sys.stderr)
            return 1
        print(f"World magic visual assets up to date ({total} files).")
        return 0
    print(f"Generated {total} world magic visual assets ({changed} updated).")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
