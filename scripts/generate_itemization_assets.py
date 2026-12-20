#!/usr/bin/env python3
"""Generate procedural RuneAlchemy augment and Enchanting Bench assets.

The previous augment/bench models mapped tiny UV rectangles (some only a few
pixels wide) and left most of their textures unused, which produced broken /
flat visuals in game. This script builds fresh, deterministic procedural assets
using the same approach as the ForjaRunica generator: real per-face UV atlas
packing, rich procedural albedo materials with baked edge/height lighting and
emissive highlights, valid Hytale ``.blockymodel`` geometry, and matching 64x64
item/block icons.

Generated outputs:
  * Common/Items/Itemization/RuneCore_Augment.blockymodel
  * Common/Items/Itemization/RuneCore_Augment_*_Texture.png (5)
  * Common/Icons/Items/RuneCore/RuneAlchemy/RuneCore_Augment_*.png (5)
  * icons/runealchemy/RuneCore_Augment_*.png (5 gallery copies)
  * Common/Blocks/Itemization/RuneCore_Enchanting_Bench.blockymodel
  * Common/Blocks/Itemization/RuneCore_Enchanting_Bench_Texture.png
  * Common/Icons/Items/RuneCore/RuneAlchemy/RuneCore_Enchanting_Bench.png
  * icons/runealchemy/RuneCore_Enchanting_Bench.png

The item JSONs keep the same IDs/recipes/interactions. Held items are authored
directly in native item units (``R-Attachment`` root, bottom grounded at y=0,
``Scale`` 1.0) because Hytale renders the hand model without applying the item
JSON ``Scale``; the atlas keeps 4x pixel density for crisp per-face textures:
  * each RuneCore_Augment_*.json: "Scale": 1.0 (baked item units)
  * RuneCore_Enchanting_Bench.json: BlockType."CustomModelScale": 0.5
    (2x model units, same footprint)

Item icons live under ``Common/Icons/Items/RuneCore/RuneAlchemy/``. Existing icon PNGs at
those paths are preserved as editable source art; only missing icons fall back to
the procedural drawing helpers, while the ``icons/runealchemy/`` gallery copies are
always kept byte-identical to the RuneCore icons.

Requires Python 3 with numpy and Pillow.

Usage:
    python3 scripts/generate_itemization_assets.py
    python3 scripts/generate_itemization_assets.py --check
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

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "src/main/resources"
ITEM_DIR = RES / "Server/Item/Items/Custom/Itemization"
AUG_MODEL = RES / "Common/Items/Itemization/RuneCore_Augment.blockymodel"
BENCH_MODEL = RES / "Common/Blocks/Itemization/RuneCore_Enchanting_Bench.blockymodel"
ICON_DIR = RES / "Common/Icons/Items/RuneCore/RuneAlchemy"
GALLERY_DIR = ROOT / "icons/runealchemy"

FACES = ["back", "right", "front", "left", "top", "bottom"]
# Hytale's textureLayout mirror flags are edge selectors, not just a UV flip:
# when mirror.x/y is true, the offset is the right/bottom edge of the sampled
# rectangle and the rectangle grows left/up from it. Our packed atlases always
# store each face rectangle top-left at offset and already paint every face in
# its final orientation, so all generated faces must keep mirror false.
MIRROR = {face: (False, False) for face in FACES}

AUGMENTS = [
    # id suffix, symbol, crystal dark/mid/light/highlight/glyph, trim high/mid/dark
    ("AddAffix", "add", ("#0d3557", "#1d79b8", "#55c8ff", "#c7f4ff", "#fff4c2"),
     ("#ffe39a", "#c9953d", "#4d3417")),
    ("RerollAffix", "swap", ("#35145e", "#7a36bd", "#cf8bff", "#f1d9ff", "#fff1c4"),
     ("#e8d4a8", "#9b7b45", "#3c2c18")),
    ("RerollValues", "percent", ("#0f4a33", "#229966", "#6ef0a8", "#dcffe9", "#fff7c9"),
     ("#ffe6a3", "#c49a46", "#473317")),
    ("UpgradeRank", "chevrons", ("#5a1a16", "#c24a25", "#ff9a4d", "#ffe1bd", "#fff6c8"),
     ("#ffdb8a", "#c18a32", "#4d3014")),
    ("UpgradeTier", "star", ("#2b1d69", "#6245c4", "#b398ff", "#efe6ff", "#fff6cd"),
     ("#ffe59a", "#c69737", "#463116")),
]


def rgb(h: str) -> np.ndarray:
    return np.array([int(h[i:i + 2], 16) / 255.0 for i in (1, 3, 5)], dtype=np.float64)


def sstep(a, b, x):
    t = np.clip((x - a) / (b - a), 0, 1)
    return t * t * (3 - 2 * t)


def L3(a, b, t):
    t = np.clip(t, 0, 1)[..., None]
    return a * (1 - t) + b * t


def _h(ix, iy, seed):
    n = (ix.astype(np.int64) * 374761393 + iy.astype(np.int64) * 668265263 + seed * 2246822519) & 0xFFFFFFFF
    n = ((n ^ (n >> 13)) * 1274126177) & 0xFFFFFFFF
    return ((n ^ (n >> 16)) & 0xFFFF) / 65535.0


def vnoise(x, y, seed=0):
    xi, yi = np.floor(x), np.floor(y)
    xf, yf = x - xi, y - yi
    u, v = xf * xf * (3 - 2 * xf), yf * yf * (3 - 2 * yf)
    a = _h(xi, yi, seed)
    b = _h(xi + 1, yi, seed)
    c = _h(xi, yi + 1, seed)
    d = _h(xi + 1, yi + 1, seed)
    return a + (b - a) * u + (c - a) * v + (a - b - c + d) * u * v


def fbm(x, y, seed=0, octaves=4):
    val, amp, freq = 0.0, 0.5, 1.0
    for i in range(octaves):
        val = val + amp * vnoise(x * freq, y * freq, seed + i * 17)
        amp *= 0.5
        freq *= 2
    return val / (1 - 0.5 ** octaves)


def sd_rbox(X, Y, cx, cy, hw, hh, r=0):
    qx, qy = np.abs(X - cx) - hw + r, np.abs(Y - cy) - hh + r
    return np.hypot(np.maximum(qx, 0), np.maximum(qy, 0)) + np.minimum(np.maximum(qx, qy), 0) - r


def sd_circ(X, Y, cx, cy, r):
    return np.hypot(X - cx, Y - cy) - r


def sd_seg(X, Y, x0, y0, x1, y1, w):
    px, py, dx, dy = X - x0, Y - y0, x1 - x0, y1 - y0
    t = np.clip((px * dx + py * dy) / (dx * dx + dy * dy + 1e-9), 0, 1)
    return np.hypot(px - t * dx, py - t * dy) - w


def face_wh(face, size):
    x, y, z = size
    return (x, y) if face in ("front", "back") else (z, y) if face in ("left", "right") else (x, z)


def qmul(a, b):
    return (a[3] * b[0] + a[0] * b[3] + a[1] * b[2] - a[2] * b[1],
            a[3] * b[1] - a[0] * b[2] + a[1] * b[3] + a[2] * b[0],
            a[3] * b[2] + a[0] * b[1] - a[1] * b[0] + a[2] * b[3],
            a[3] * b[3] - a[0] * b[0] - a[1] * b[1] - a[2] * b[2])


def quat(ex, ey, ez):
    h = lambda a: (math.sin(math.radians(a) / 2), math.cos(math.radians(a) / 2))
    (sx, cx), (sy, cy), (sz, cz) = h(ex), h(ey), h(ez)
    return qmul(qmul((sx, 0, 0, cx), (0, sy, 0, cy)), (0, 0, sz, cz))


class Atlas:
    """Deterministic shelf-packed per-face texture atlas."""

    def __init__(self, width, height, scale, regions):
        self.W, self.H, self.S = width, height, scale
        self.placements = {}
        self.size = {}
        rects = []
        for key, size in regions.items():
            self.size[key] = tuple(size)
            for face in FACES:
                w, h = face_wh(face, size)
                rects.append((key, face, int(w * scale), int(h * scale)))
        rects.sort(key=lambda r: (-r[3], -r[2], r[0], r[1]))
        x = y = pad = 1
        row_h = 0
        for key, face, w, h in rects:
            if x + w + pad > width:
                x = pad
                y += row_h + pad
                row_h = 0
            if y + h + pad > height:
                raise RuntimeError(f"atlas {width}x{height} too small for {key}/{face}")
            self.placements[(key, face)] = (x, y, w, h)
            x += w + pad
            row_h = max(row_h, h)
        self.alb = np.zeros((height, width, 4), dtype=np.float64)

    def paint(self, shader):
        for (key, face), rect in self.placements.items():
            surf = Surf(self, key, face, rect)
            shader(surf)
            surf.done()

    def image(self):
        a = self.alb.copy()
        a[..., :3] = np.clip(a[..., :3], 0, 1)
        return Image.fromarray((a * 255 + 0.5).astype(np.uint8), "RGBA")


class Surf:
    def __init__(self, atlas, key, face, rect):
        self.A, self.key, self.face = atlas, key, face
        self.S = atlas.S
        x0, y0, w, h = rect
        self.r = rect
        self.W, self.H = w / self.S, h / self.S
        self.aa = 1.0 / self.S
        self.X, self.Y = np.meshgrid((np.arange(w) + 0.5) / self.S, (np.arange(h) + 0.5) / self.S)
        self.alb = np.zeros((h, w, 3), dtype=np.float64)
        self.hgt = np.zeros((h, w), dtype=np.float64)
        self.emi = np.zeros((h, w, 3), dtype=np.float64)
        self.edge = 0.10
        self.ao = 0.12

    def cov(self, sd):
        return np.clip(0.5 - sd / self.aa, 0, 1)

    def layer(self, m, col=None, hnew=None, hadd=None, emi=None):
        if col is not None:
            m3 = m[..., None]
            self.alb = self.alb * (1 - m3) + np.asarray(col) * m3
        if hnew is not None:
            self.hgt = self.hgt * (1 - m) + hnew * m
        if hadd is not None:
            self.hgt = self.hgt + hadd * m
        if emi is not None:
            self.emi = np.maximum(self.emi, np.asarray(emi) * m[..., None])

    def rivet(self, cx, cy, r, hi, lo, hz=0.5):
        if cx - r < 0.2 or cx + r > self.W - 0.2 or cy - r < 0.2 or cy + r > self.H - 0.2:
            return
        d = np.hypot(self.X - cx, self.Y - cy)
        m = self.cov(d - r)
        self.layer(self.cov(d - r - 0.5) * 0.4 * (1 - m), self.alb * 0.55)
        lit = np.clip(0.5 + 0.5 * ((cx - self.X) + (cy - self.Y)) / (1.4 * r), 0, 1)
        self.layer(m, L3(lo, hi, lit), hadd=np.sqrt(np.clip(1 - (d / r) ** 2, 0, 1)) * hz)

    def inset_line(self, margin=0.8, r=0.7, dark=0.55):
        if self.W < 2 * margin + 0.5 or self.H < 2 * margin + 0.5:
            return
        m = self.cov(np.abs(sd_rbox(self.X, self.Y, self.W / 2, self.H / 2,
                                    self.W / 2 - margin, self.H / 2 - margin, r)) - 0.13)
        self.layer(m, self.alb * dark, hadd=-0.18)

    def rune(self, cx, cy, size, gi, col, emi=0.0):
        glyphs = [
            [(0.3, 0.1, 0.3, 0.9), (0.3, 0.45, 0.75, 0.2), (0.3, 0.7, 0.75, 0.45)],
            [(0.3, 0.1, 0.3, 0.9), (0.3, 0.1, 0.7, 0.3), (0.7, 0.3, 0.3, 0.5), (0.3, 0.5, 0.7, 0.9)],
            [(0.2, 0.1, 0.8, 0.9), (0.8, 0.1, 0.2, 0.9)],
            [(0.5, 0.1, 0.5, 0.9), (0.2, 0.35, 0.5, 0.1), (0.8, 0.35, 0.5, 0.1)],
            [(0.5, 0.1, 0.5, 0.9), (0.2, 0.3, 0.5, 0.5), (0.5, 0.5, 0.8, 0.3)],
        ]
        m = np.zeros_like(self.X)
        for x0, y0, x1, y1 in glyphs[gi % len(glyphs)]:
            sd = sd_seg(self.X, self.Y, cx + (x0 - 0.5) * size, cy + (y0 - 0.5) * size,
                        cx + (x1 - 0.5) * size, cy + (y1 - 0.5) * size,
                        max(size * 0.045, 0.13))
            m = np.maximum(m, self.cov(sd))
        self.layer(m, col, hadd=-0.2, emi=np.asarray(col) * emi if emi else None)

    def done(self):
        x0, y0, w, h = self.r
        d = np.minimum(np.minimum(self.X, self.Y), np.minimum(self.W - self.X, self.H - self.Y))
        hl = 1 - sstep(0, 0.55, d)
        ao = 1 - sstep(0, 2.4, d)
        alb = self.alb * (1 - self.ao * ao[..., None])
        alb = alb + (1 - alb) * self.edge * hl[..., None]
        # Bake directional height/normal lighting and emissive glow into the single
        # albedo map used by Hytale items/blocks.
        hg = self.hgt - (1 - sstep(0, 0.9, d)) * 0.35
        gy, gx = np.gradient(hg, 1.0 / self.S)
        lit = np.clip(0.94 + (-gx * 0.55 + gy * 0.55), 0.68, 1.28)
        alb = np.clip(alb * lit[..., None], 0, 1)
        if self.emi.max() > 0.01:
            alb = np.clip(alb + self.emi * 0.16, 0, 1)
        A = self.A
        A.alb[y0:y0 + h, x0:x0 + w, :3] = alb
        A.alb[y0:y0 + h, x0:x0 + w, 3] = 1


# ---------------------------------------------------------------- materials
def wood(s, seed=1, light="#b58a55", dark="#4f3220", plank=8.0, along="x", joint=24.0):
    X, Y = (s.X, s.Y) if along == "x" else (s.Y, s.X)
    r = np.floor(Y / plank)
    lv = Y - r * plank
    z = np.zeros_like(r)
    tint, off = _h(r, z + seed, 7), _h(r, z + seed, 11) * joint
    jx = (X + off) % joint
    t = fbm(X * 0.22 + r * 13.1, Y * 1.7, seed, 4)
    ring = np.sin((Y * 1.3 + t * 8 + tint * 5) * np.pi) * 0.5 + 0.5
    fine = vnoise(X * 1.4, Y * 11, seed + 3)
    v = np.clip(0.45 * t + 0.30 * ring + 0.25 * fine + (tint - 0.5) * 0.3 + 0.08, 0, 1)
    col = L3(rgb(dark), rgb(light), v)
    kd = np.hypot(((X + off * 2) % 48 - 24) * 0.6, (lv - plank / 2) * 1.4)
    km = (1 - sstep(1.3, 2.6, kd)) * (_h(r, z + seed, 31) > 0.65)
    col = L3(col, rgb(dark) * 0.75, km * (0.45 + 0.4 * (np.sin(kd * 3.4) * 0.5 + 0.5)))
    g = np.maximum(1 - sstep(0.1, 0.7, lv), 1 - sstep(0.1, 0.6, jx))
    g = np.maximum(g, 1 - sstep(0.1, 0.6, plank - lv))
    col = col * (1 - 0.6 * g)[..., None]
    return col, (t - 0.5) * 0.14 + (fine - 0.5) * 0.08 - 0.55 * g - 0.12 * km


def metal(s, hi, mid, dark, seed=1, along="x", scratch=0.5, rust=0.0, patina=0.0, pit=0.3):
    X, Y = s.X, s.Y
    u, v = (X, Y) if along == "x" else (Y, X)
    st = fbm(u * 0.14, v * 8.0, seed, 4)
    lg = fbm(X * 0.07, Y * 0.07, seed + 9, 3)
    fn = vnoise(X * 0.9, Y * 0.9, seed + 2)
    t = np.clip((0.5 * st + 0.32 * lg + 0.18 * fn - 0.25) * 1.7, 0, 1)
    col = np.where((t < 0.5)[..., None], L3(dark, mid, t * 2), L3(mid, hi, (t - 0.5) * 2))
    sc = (vnoise(u * 0.22, v * 22, seed + 5) > 0.9) * scratch
    col = col + (1 - col) * 0.35 * sc[..., None]
    pits = (vnoise(X * 2.4, Y * 2.4, seed + 8) > 0.82) * pit
    col = col * (1 - 0.35 * pits[..., None])
    if rust > 0:
        m = sstep(0.55, 0.68, fbm(X * 0.22, Y * 0.22, seed + 12, 4)) * rust
        col = L3(col, rgb("#7a3b1d") * (0.7 + 0.5 * vnoise(X * 2, Y * 2, seed + 4))[..., None], m)
    if patina > 0:
        m = sstep(0.58, 0.72, fbm(X * 0.18, Y * 0.18, seed + 20, 4)) * patina
        col = L3(col, rgb("#3f9a82") * (0.75 + 0.4 * vnoise(X * 1.5, Y * 1.5, seed + 6))[..., None], m)
    return col, (st - 0.5) * 0.05 - pits * 0.05


def rock(s, seed=1, light="#5a5280", dark="#1c1a2b"):
    f = fbm(s.X * 0.35, s.Y * 0.35, seed, 5)
    col = L3(rgb(dark), rgb(light), f * 1.3 - 0.1)
    cr = 1 - sstep(0.0, 0.035, np.abs(fbm(s.X * 0.22 + 5, s.Y * 0.22, seed + 4, 3) - 0.5))
    col = col * (1 - 0.7 * cr)[..., None]
    return col, (f - 0.5) * 0.3 - 0.4 * cr


def fabric(u, v, ca, cb, seam, gore=4.0):
    i = np.floor(u / gore)
    lx = (u - i * gore) / gore
    base = L3(ca, cb, (i % 2 == 0).astype(float))
    weave = 0.5 + 0.5 * np.sin(u * np.pi * 2) * np.sin(v * np.pi * 2)
    bulge = 1 - (2 * lx - 1) ** 2
    col = base * ((0.78 + 0.22 * bulge) * (0.93 + 0.07 * weave))[..., None]
    sm = 1 - sstep(0, 0.22, np.minimum(lx, 1 - lx) * gore)
    col = L3(col, seam, sm * 0.9)
    col = col + (sm * ((v * 2) % 2 < 1) * 0.5)[..., None] * 0.25
    return col, bulge * 0.45 + weave * 0.05 - 0.5 * sm, sm


def setm(s, mat):
    s.alb, s.hgt = mat


# ---------------------------------------------------------------- augment model
S_AUG = 4
# Held items are emitted directly in native item units (baked), because the item
# JSON Scale field is not applied to the model rendered in the hand.
HELD_ITEM_MODEL_SCALE = 0.8
AUG_ATLAS_SIZE = 256
AUG_REGIONS = {
    "core": (7, 9, 6),
    "tip": (3, 4, 3),
    "shardL": (3, 6, 3),
    "shardR": (3, 5, 3),
    "collar": (8, 2, 7),
    "base": (10, 2, 8),
}
AUG_BOXES = [
    # name, key, size, position, rotation
    ("Core", "core", (7, 9, 6), (0, -0.2, 0), None),
    ("Tip", "tip", (3, 4, 3), (0, 6.2, 0), (0, 45, 0)),
    ("Shard_L", "shardL", (3, 6, 3), (-5.2, -0.8, 0.4), (0, 45, -12)),
    ("Shard_R", "shardR", (3, 5, 3), (5.2, -1.2, -0.2), (0, 45, 12)),
    ("Collar", "collar", (8, 2, 7), (0, -4.6, 0), None),
    ("Base", "base", (10, 2, 8), (0, -6.8, 0), None),
]


def crystal_color(s, pal, shade=1.0):
    dark, mid, light, hi, _ = [rgb(c) for c in pal]
    W, H = s.W, s.H
    u, v = s.X / W, s.Y / H
    n = fbm(s.X * 0.9, s.Y * 0.55, 17, 4)
    fac = 0.52 + 0.30 * (1 - u) + 0.22 * (1 - v) + 0.22 * (n - 0.5)
    fac = np.clip(fac * shade, 0, 1)
    col = L3(dark, mid, np.clip(fac * 1.7, 0, 1))
    col = L3(col, light, np.clip((fac - 0.52) * 2.1, 0, 1))
    # Crystal facet cuts (bright + dark edges)
    cx, cy = W / 2, H / 2
    for x0, y0, x1, y1, mode in [
        (cx, 0.25, cx, H - 0.25, "dark"),
        (0.7, H * 0.55, W - 0.7, H * 0.38, "light"),
        (0.7, H * 0.28, W * 0.55, H - 0.5, "dark"),
    ]:
        m = s.cov(sd_seg(s.X, s.Y, x0, y0, x1, y1, 0.12))
        if mode == "dark":
            col = L3(col, dark * 0.72, m * 0.45)
        else:
            col = L3(col, hi, m * 0.30)
    # Bright inner highlight streak
    mh = s.cov(sd_seg(s.X, s.Y, cx - W * 0.22, H * 0.16, cx - W * 0.18, H * 0.58, 0.25))
    col = L3(col, hi, mh * 0.45)
    # Dark inner border
    inner = s.cov(np.abs(sd_rbox(s.X, s.Y, W / 2, H / 2, W / 2 - 0.35, H / 2 - 0.35, 0.5)) - 0.12)
    col = L3(col, dark * 0.45, inner * 0.7)
    s.alb = col
    s.hgt = (n - 0.5) * 0.30 + (1 - u) * 0.22
    s.emi = np.maximum(s.emi, hi * (np.clip((fac - 0.72) * 2.0, 0, 1))[..., None] * 0.55)


def draw_aug_symbol(s, pal, symbol):
    _, _, _, _, glyph = [rgb(c) for c in pal]
    shadow = np.array([0.05, 0.045, 0.09])
    cx, cy = s.W / 2, s.H / 2 - 0.1
    W, H = s.W, s.H

    def apply(col, extra):
        if symbol == "add":
            w = 0.48 + extra
            m = np.maximum(
                s.cov(sd_seg(s.X, s.Y, cx - 1.55, cy, cx + 1.55, cy, w)),
                s.cov(sd_seg(s.X, s.Y, cx, cy - 1.85, cx, cy + 1.85, w)),
            )
            s.layer(m, col, hadd=-0.16)
        elif symbol == "swap":
            w = 0.34 + extra
            m = np.zeros_like(s.X)
            m = np.maximum(m, s.cov(sd_seg(s.X, s.Y, cx - 1.9, cy - 1.15, cx + 1.35, cy - 1.15, w)))
            m = np.maximum(m, s.cov(sd_seg(s.X, s.Y, cx + 1.35, cy - 1.15, cx + 0.35, cy - 2.05, w)))
            m = np.maximum(m, s.cov(sd_seg(s.X, s.Y, cx + 1.35, cy - 1.15, cx + 0.35, cy - 0.25, w)))
            m = np.maximum(m, s.cov(sd_seg(s.X, s.Y, cx + 1.9, cy + 1.15, cx - 1.35, cy + 1.15, w)))
            m = np.maximum(m, s.cov(sd_seg(s.X, s.Y, cx - 1.35, cy + 1.15, cx - 0.35, cy + 0.25, w)))
            m = np.maximum(m, s.cov(sd_seg(s.X, s.Y, cx - 1.35, cy + 1.15, cx - 0.35, cy + 2.05, w)))
            s.layer(m, col, hadd=-0.14)
        elif symbol == "percent":
            w = 0.27 + extra
            m = np.zeros_like(s.X)
            for ox, oy in ((cx - 1.25, cy - 1.35), (cx + 1.25, cy + 1.35)):
                m = np.maximum(m, s.cov(np.abs(sd_circ(s.X, s.Y, ox, oy, 0.72)) - w * 0.85))
            m = np.maximum(m, s.cov(sd_seg(s.X, s.Y, cx - 1.55, cy + 1.85, cx + 1.55, cy - 1.85, w)))
            s.layer(m, col, hadd=-0.14)
        elif symbol == "chevrons":
            w = 0.31 + extra
            m = np.zeros_like(s.X)
            for dy in (-1.55, 0.0, 1.55):
                m = np.maximum(m, s.cov(sd_seg(s.X, s.Y, cx - 1.65, cy + dy + 0.85, cx, cy + dy - 0.55, w)))
                m = np.maximum(m, s.cov(sd_seg(s.X, s.Y, cx, cy + dy - 0.55, cx + 1.65, cy + dy + 0.85, w)))
            s.layer(m, col, hadd=-0.15)
        elif symbol == "star":
            w = 0.42 + extra
            m = s.cov(np.abs(s.X - cx) + np.abs(s.Y - cy) - 1.75)
            m = np.maximum(m, s.cov(sd_seg(s.X, s.Y, cx - 2.25, cy, cx + 2.25, cy, w * 0.8)))
            m = np.maximum(m, s.cov(sd_seg(s.X, s.Y, cx, cy - 2.35, cx, cy + 2.35, w * 0.8)))
            # small crown tier ticks above
            m = np.maximum(m, s.cov(sd_seg(s.X, s.Y, cx - 0.95, cy - 2.95, cx, cy - 3.45, 0.23 + extra)))
            m = np.maximum(m, s.cov(sd_seg(s.X, s.Y, cx + 0.95, cy - 2.95, cx, cy - 3.45, 0.23 + extra)))
            s.layer(m, col, hadd=-0.14)

    apply(shadow, 0.18)
    apply(glyph, 0.0)


def paint_augment(s, pal, symbol):
    k, f = s.key, s.face
    gold = (rgb("#ffe39a"), rgb("#c9953d"), rgb("#4d3417"))
    iron = (rgb("#9aa6b8"), rgb("#526074"), rgb("#242b38"))
    if k == "base":
        if f == "top":
            setm(s, metal(s, *gold, seed=4, pit=0.25))
            ring = s.cov(np.abs(sd_rbox(s.X, s.Y, s.W / 2, s.H / 2, s.W / 2 - 1.2, s.H / 2 - 1.2, 0.8)) - 0.18)
            s.layer(ring, iron[2], hadd=-0.5)
            for cx, cy in ((1.6, 1.6), (s.W - 1.6, 1.6), (1.6, s.H - 1.6), (s.W - 1.6, s.H - 1.6)):
                s.rivet(cx, cy, 0.55, gold[0], gold[2], 0.4)
        else:
            setm(s, metal(s, *gold, seed=3, pit=0.35))
            s.inset_line(0.55, 0.4, 0.55)
            if s.W >= 4:
                for cx in (1.2, s.W - 1.2):
                    s.rivet(cx, s.H / 2, 0.45, gold[0], gold[2], 0.35)
    elif k == "collar":
        setm(s, metal(s, *gold, seed=7, patina=0.08))
        s.inset_line(0.45, 0.35, 0.52)
        if f in ("front", "back", "left", "right") and s.W >= 3:
            c = rgb(pal[3])
            mm = s.cov(sd_seg(s.X, s.Y, 1.1, s.H / 2, s.W - 1.1, s.H / 2, 0.22))
            s.layer(mm, c, hadd=-0.18, emi=c * 0.8)
            for x in (1.2, s.W / 2, s.W - 1.2):
                s.rivet(x, s.H / 2 if x != s.W / 2 else s.H / 2, 0.38, gold[0], gold[2], 0.25)
    elif k == "core":
        shade = {"front": 1.06, "back": 0.90, "left": 0.84, "right": 0.96, "top": 1.22, "bottom": 0.68}.get(f, 1.0)
        crystal_color(s, pal, shade)
        if f in ("front", "back"):
            draw_aug_symbol(s, pal, symbol)
            # tiny sparkles
            for sx, sy in ((1.0, 1.0), (s.W - 1.0, s.H - 1.4), (s.W - 1.3, 1.8)):
                d = np.hypot(s.X - sx, s.Y - sy)
                s.layer(s.cov(d - 0.2), rgb(pal[3]), emi=rgb(pal[3]) * 0.8)
    elif k in ("tip", "shardL", "shardR"):
        shade = {"front": 1.05, "back": 0.90, "left": 0.86, "right": 0.98, "top": 1.20, "bottom": 0.70}.get(f, 1.0)
        crystal_color(s, pal, shade * {"tip": 1.05, "shardL": 0.93, "shardR": 0.98}[k])
    else:
        setm(s, metal(s, *iron, seed=5))


# ---------------------------------------------------------------- bench model
S_BENCH = 2
BENCH_ATLAS_SIZE = 512
# Proportions matched to native Hytale benches (~64 wide x ~53 tall x ~32 deep).
BENCH_REGIONS = {
    "foundation": (60, 3, 32),
    "leg": (6, 22, 6),
    "tabletop": (64, 3, 34),
    "cloth": (38, 1, 24),
    "backboard": (52, 24, 3),
    "shelf": (44, 2, 8),
    "apron": (44, 4, 2),
    "orb_base": (14, 2, 14),
    "orb_cap": (10, 1, 10),
    "orb": (8, 8, 8),
    "candle": (3, 8, 3),
    "flame": (2, 3, 2),
    "tome1": (11, 2, 8),
    "tome2": (10, 2, 8),
    "inkpot": (4, 4, 4),
}
BENCH_BOXES = [
    ("Foundation", "foundation", (60, 3, 32), (0, 1.5, 0)),
    ("Leg_FL", "leg", (6, 22, 6), (-23, 14.0, -11)),
    ("Leg_FR", "leg", (6, 22, 6), (23, 14.0, -11)),
    ("Leg_BL", "leg", (6, 22, 6), (-23, 14.0, 11)),
    ("Leg_BR", "leg", (6, 22, 6), (23, 14.0, 11)),
    ("Tabletop", "tabletop", (64, 3, 34), (0, 26.5, 0)),
    ("RuneCloth", "cloth", (38, 1, 24), (0, 28.5, 0.5)),
    ("Backboard", "backboard", (52, 24, 3), (0, 40.0, -15.5)),
    ("Shelf", "shelf", (44, 2, 8), (0, 38.5, -11.0)),
    ("Apron", "apron", (44, 4, 2), (0, 23.0, 16.0)),
    ("OrbBase", "orb_base", (14, 2, 14), (0, 30.0, 0.5)),
    ("OrbCap", "orb_cap", (10, 1, 10), (0, 32.5, 0.5)),
    ("Orb", "orb", (8, 8, 8), (0, 37.0, 0.5)),
    ("Candle_L", "candle", (3, 8, 3), (-23, 33.0, 11.0)),
    ("Flame_L", "flame", (2, 3, 2), (-23, 38.5, 11.0)),
    ("Candle_R", "candle", (3, 8, 3), (23, 33.0, 11.0)),
    ("Flame_R", "flame", (2, 3, 2), (23, 38.5, 11.0)),
    ("Tome_1", "tome1", (11, 2, 8), (-13, 30.0, -5.0)),
    ("Tome_2", "tome2", (10, 2, 8), (13, 30.0, 2.0)),
    ("Inkpot", "inkpot", (4, 4, 4), (-8, 31.0, 5.0)),
]


def cloth_sigil(s):
    W, H = s.W, s.H
    cx, cy = W / 2, H / 2
    gold = rgb("#f0cc72")
    teal = rgb("#7ef4ff")
    # border
    border = s.cov(np.abs(sd_rbox(s.X, s.Y, cx, cy, W / 2 - 1.4, H / 2 - 1.4, 0.7)) - 0.22)
    s.layer(border, gold, hadd=0.24, emi=gold * 0.25)
    inner_border = s.cov(np.abs(sd_rbox(s.X, s.Y, cx, cy, W / 2 - 2.2, H / 2 - 2.2, 0.5)) - 0.10)
    s.layer(inner_border, rgb("#24133f"), hadd=-0.18)
    # central arcane circle + rays + star
    rad = min(W, H) * 0.24
    ring = s.cov(np.abs(sd_circ(s.X, s.Y, cx, cy, rad)) - 0.24)
    s.layer(ring, gold, hadd=0.18, emi=gold * 0.30)
    ring2 = s.cov(np.abs(sd_circ(s.X, s.Y, cx, cy, rad * 0.68)) - 0.12)
    s.layer(ring2, teal, hadd=0.10, emi=teal * 0.55)
    for i in range(8):
        a = i * math.pi / 4
        x0, y0 = cx + rad * 0.28 * math.cos(a), cy + rad * 0.28 * math.sin(a)
        x1, y1 = cx + rad * 0.95 * math.cos(a), cy + rad * 0.95 * math.sin(a)
        s.layer(s.cov(sd_seg(s.X, s.Y, x0, y0, x1, y1, 0.12)), gold, hadd=0.08, emi=gold * 0.2)
    star = s.cov(np.abs(s.X - cx) + np.abs(s.Y - cy) - rad * 0.34)
    s.layer(star, teal, hadd=0.22, emi=teal * 1.0)
    s.layer(s.cov(sd_circ(s.X, s.Y, cx, cy, rad * 0.14)), rgb("#ffffff"), hadd=0.22, emi=rgb("#ffffff") * 0.9)


def paint_bench(s):
    k, f = s.key, s.face
    gold = (rgb("#f4d27a"), rgb("#b98534"), rgb("#4a3114"))
    bronze = (rgb("#e6b56f"), rgb("#9c6a34"), rgb("#3b2512"))
    iron = (rgb("#9aa5b5"), rgb("#556274"), rgb("#252c38"))
    if k == "foundation":
        if f == "bottom":
            setm(s, metal(s, *iron, seed=2, rust=0.25, pit=0.5))
        else:
            setm(s, metal(s, *iron, seed=1, rust=0.18, pit=0.45))
            s.inset_line(1.0, 0.7, 0.55)
            if f in ("front", "back"):
                trim = s.cov(np.abs(sd_rbox(s.X, s.Y, s.W / 2, s.H / 2, s.W / 2 - 1.4, s.H / 2 - 0.55, 0.3)) - 0.10)
                s.layer(trim, gold[1] * 0.8, hadd=0.2)
            if f in ("front", "back", "left", "right"):
                for x in np.arange(3.0, s.W - 2.0, 7.0):
                    s.rivet(x, s.H / 2 if f in ("front", "back") else s.H / 2, 0.55, iron[0], iron[2], 0.35)
    elif k == "leg":
        col, hg = wood(s, 12, "#8c5f3c", "#3a2214", plank=4.0, along="y")
        s.alb, s.hgt = col, hg
        # brass caps / rings
        cap = s.cov(np.abs(s.Y - 1.2) - 0.9)
        s.layer(cap, gold[1], hadd=0.34)
        cap2 = s.cov(np.abs(s.Y - (s.H - 1.2)) - 0.7)
        s.layer(cap2, gold[2], hadd=0.28)
        if s.W >= 4:
            s.rivet(s.W / 2, 1.2, 0.5, gold[0], gold[2], 0.35)
    elif k == "tabletop":
        if f == "top":
            col, hg = wood(s, 4, "#9b6a43", "#3f2516", plank=6.0, along="x", joint=40.0)
            s.alb, s.hgt = col, hg
            # marquetry border + inner line
            b1 = s.cov(np.abs(sd_rbox(s.X, s.Y, s.W / 2, s.H / 2, s.W / 2 - 2.2, s.H / 2 - 2.2, 1.2)) - 0.28)
            s.layer(b1, gold[1], hadd=0.20)
            b2 = s.cov(np.abs(sd_rbox(s.X, s.Y, s.W / 2, s.H / 2, s.W / 2 - 3.8, s.H / 2 - 3.8, 0.8)) - 0.15)
            s.layer(b2, rgb("#e0b765"), hadd=0.12)
            # corner brass inlays
            for cx, cy in ((4, 4), (s.W - 4, 4), (4, s.H - 4), (s.W - 4, s.H - 4)):
                d = np.abs(s.X - cx) + np.abs(s.Y - cy)
                s.layer(s.cov(d - 1.4), gold[2] * 0.9, hadd=0.18)
                s.layer(s.cov(d - 0.7), gold[0] * 0.9, hadd=0.2)
        elif f == "bottom":
            setm(s, wood(s, 6, "#6a452b", "#2a170d", plank=7.0, along="x"))
        else:
            col, hg = wood(s, 5, "#8a5a38", "#352014", plank=7.0, along="x")
            s.alb, s.hgt = col, hg
            # gold trim stripe along top edge
            edge = s.cov(np.abs(s.Y - 0.55) - 0.30)
            s.layer(edge, gold[1], hadd=0.25)
            low = s.cov(np.abs(s.Y - (s.H - 0.55)) - 0.28)
            s.layer(low, bronze[2], hadd=0.2)
            if f in ("front", "back") and s.W >= 12:
                for x in (3.0, s.W / 2, s.W - 3.0):
                    s.rivet(x, s.H / 2, 0.5, gold[0], gold[2], 0.4)
    elif k == "cloth":
        ca, cb, seam = rgb("#2d1b59"), rgb("#503294"), rgb("#e6bd64")
        if f in ("top", "bottom"):
            col, hg, sm = fabric(s.X, s.Y, ca, cb, seam, 4.0)
            s.alb, s.hgt = col, hg
            if f == "top":
                cloth_sigil(s)
        else:
            s.alb = np.ones_like(s.X)[..., None] * ca * 0.9
            s.hgt = np.zeros_like(s.X)
            tr = s.cov(np.abs(s.Y - 0.5) - 0.18)
            s.layer(tr, seam * 0.85, hadd=0.2)
            if s.W >= 3:
                for x in (1.0, s.W - 1.0):
                    s.layer(s.cov(sd_circ(s.X, s.Y, x, 0.5, 0.28)), rgb("#7ef4ff"), hadd=0.1, emi=rgb("#7ef4ff") * 0.5)
    elif k == "backboard":
        if f in ("front", "back"):
            col, hg = wood(s, 14, "#7e5335", "#2e1b10", plank=6.0, along="x")
            s.alb, s.hgt = col, hg
            if f == "front":
                # recessed dark panel + gold border + teal arcane sigil
                inset = s.cov(sd_rbox(s.X, s.Y, s.W / 2, s.H / 2, s.W / 2 - 2.0, s.H / 2 - 1.8, 1.0))
                s.layer(inset, rgb("#1b2230"), hadd=-0.45)
                border = s.cov(np.abs(sd_rbox(s.X, s.Y, s.W / 2, s.H / 2, s.W / 2 - 2.5, s.H / 2 - 2.3, 0.8)) - 0.30)
                s.layer(border, gold[1], hadd=0.25)
                border2 = s.cov(np.abs(sd_rbox(s.X, s.Y, s.W / 2, s.H / 2, s.W / 2 - 3.2, s.H / 2 - 3.0, 0.6)) - 0.12)
                s.layer(border2, gold[0] * 0.9, hadd=0.15)
                cx, cy = s.W / 2, s.H / 2
                teal = rgb("#78f2ff")
                rad = min(s.W, s.H) * 0.25
                s.layer(s.cov(np.abs(sd_circ(s.X, s.Y, cx, cy, rad)) - 0.22), gold[1], hadd=0.18, emi=gold[1] * 0.15)
                s.layer(s.cov(np.abs(sd_circ(s.X, s.Y, cx, cy, rad * 0.68)) - 0.14), teal, hadd=0.12, emi=teal * 0.65)
                for i in range(6):
                    a = i * math.pi / 3 + math.pi / 6
                    s.rune(cx + rad * 0.85 * math.cos(a), cy + rad * 0.85 * math.sin(a), rad * 0.34, i, gold[0], 0.25)
                s.layer(s.cov(np.abs(s.X - cx) + np.abs(s.Y - cy) - rad * 0.37), teal, hadd=0.16, emi=teal * 0.85)
                s.layer(s.cov(sd_circ(s.X, s.Y, cx, cy, rad * 0.15)), rgb("#ffffff"), hadd=0.16, emi=rgb("#ffffff") * 0.8)
            else:
                s.inset_line(2.0, 0.8, 0.55)
        else:
            col, hg = wood(s, 15, "#7a5034", "#2c190f", plank=4.0, along="y")
            s.alb, s.hgt = col, hg
            edge = s.cov(np.abs(s.X - 0.5) - 0.28)
            s.layer(edge, gold[1], hadd=0.22)
    elif k == "shelf":
        if f == "top":
            col, hg = wood(s, 17, "#986b46", "#3b2315", plank=5.0, along="x")
            s.alb, s.hgt = col, hg
            edge = s.cov(np.abs(s.Y - 0.5) - 0.24)
            s.layer(edge, gold[0] * 0.85, hadd=0.2)
        else:
            col, hg = wood(s, 16, "#845738", "#331e12", plank=4.0, along="x")
            s.alb, s.hgt = col, hg
            if f == "front":
                line = s.cov(np.abs(s.Y - s.H / 2) - 0.12)
                s.layer(line, gold[2] * 0.9, hadd=0.1)
    elif k == "apron":
        if f in ("front", "back"):
            col, hg = wood(s, 18, "#7f5335", "#2f1b10", plank=4.0, along="x")
            s.alb, s.hgt = col, hg
            if f == "front":
                border = s.cov(np.abs(sd_rbox(s.X, s.Y, s.W / 2, s.H / 2, s.W / 2 - 1.3, s.H / 2 - 0.55, 0.3)) - 0.13)
                s.layer(border, gold[1], hadd=0.22)
                cx, cy = s.W / 2, s.H / 2
                teal = rgb("#7df0ff")
                # handle + rune
                s.layer(s.cov(sd_rbox(s.X, s.Y, cx, cy, 4.2, 0.50, 0.45)), gold[2], hadd=0.35)
                s.layer(s.cov(sd_rbox(s.X, s.Y, cx, cy - 0.08, 3.5, 0.23, 0.2)), gold[0], hadd=0.35)
                for x in (4.8, s.W - 4.8):
                    s.rivet(x, cy, 0.48, gold[0], gold[2], 0.35)
                s.layer(s.cov(np.abs(s.X - cx) + np.abs(s.Y - cy) - 1.35), teal * 0.75, hadd=0.12, emi=teal * 0.45)
        else:
            col, hg = wood(s, 19, "#6f482f", "#2a170d", plank=3.0, along="y")
            s.alb, s.hgt = col, hg
    elif k in ("orb_base", "orb_cap"):
        setm(s, metal(s, *bronze if k == "orb_base" else gold, seed=21 if k == "orb_base" else 22, patina=0.08))
        s.inset_line(0.8 if k == "orb_base" else 0.55, 0.6, 0.55)
        if f in ("top", "bottom"):
            cx, cy = s.W / 2, s.H / 2
            ring = s.cov(np.abs(sd_circ(s.X, s.Y, cx, cy, s.W * 0.30)) - 0.28)
            s.layer(ring, gold[2], hadd=-0.45)
            if k == "orb_base":
                gl = rgb("#6ff1ff")
                s.layer(s.cov(np.abs(sd_circ(s.X, s.Y, cx, cy, s.W * 0.33)) - 0.10), gl, hadd=0.05, emi=gl * 0.65)
        else:
            if f in ("front", "back", "left", "right") and s.W >= 4:
                for x in (1.6, s.W / 2, s.W - 1.6):
                    s.rivet(x, s.H / 2, 0.42, gold[0], gold[2], 0.3)
    elif k == "orb":
        # crystalline arcane orb painted on every cube face; front/back read as a bright sphere
        X, Y, W, H = s.X, s.Y, s.W, s.H
        u, v = (X / W - 0.5) * 2, (Y / H - 0.5) * 2
        rad = np.clip(np.hypot(u, v), 0, 1.3)
        core = np.clip(1 - rad, 0, 1)
        dark, mid, light, hi = rgb("#123a6a"), rgb("#2a92c9"), rgb("#67e6f7"), rgb("#f4ffff")
        col = L3(dark, mid, core * 1.15)
        col = L3(col, light, np.clip((core - 0.35) * 1.7, 0, 1))
        col = L3(col, hi, np.clip((core - 0.72) * 2.2, 0, 1))
        # specular highlight upper-left
        hl = np.clip(1 - np.hypot(u + 0.42, v + 0.45) / 0.55, 0, 1)
        col = L3(col, rgb("#ffffff"), np.clip(hl * 1.3, 0, 1))
        s.alb = col
        s.hgt = core * 0.55
        s.emi = np.maximum(s.emi, light * (0.35 + 0.65 * core)[..., None])
        if f in ("front", "back"):
            # arcane swirl + sparkles
            r = np.hypot(X - W / 2, Y - H / 2)
            swirl = s.cov(np.abs(np.sin(np.arctan2(Y - H / 2, X - W / 2) * 2.0 + r * 1.6) * 0.8) - 0.22) * (r < W * 0.36)
            s.layer(swirl * 0.45, rgb("#d7fbff"), emi=rgb("#d7fbff") * 0.8)
            for sx, sy in ((1.4, 5.4), (5.4, 1.8), (5.8, 5.0)):
                d = np.hypot(X - sx, Y - sy)
                s.layer(s.cov(d - 0.16), rgb("#ffffff"), emi=rgb("#ffffff") * 0.9)
    elif k == "candle":
        if f == "top":
            setm(s, metal(s, *gold, seed=24))
            s.layer(s.cov(sd_circ(s.X, s.Y, s.W / 2, s.H / 2, s.W * 0.24)), rgb("#2a1c14"), hadd=-0.4)
        elif f == "bottom":
            s.alb = np.ones_like(s.X)[..., None] * rgb("#b8a27a") * 0.8
        else:
            wax = rgb("#efe3c2")
            dark = rgb("#b6a37c")
            grad = np.clip(0.45 + 0.4 * (1 - s.X / s.W) + 0.15 * (1 - s.Y / s.H), 0, 1)
            s.alb = L3(dark, wax, grad)
            s.hgt = (vnoise(s.X * 2.2, s.Y * 1.3, 5) - 0.5) * 0.22
            # melted wax drip
            drip = s.cov(np.abs(s.X - s.W * 0.5) - 0.16) * (s.Y < s.H * 0.45)
            s.layer(drip, wax * 1.05, hadd=0.25)
            wick = s.cov(sd_seg(s.X, s.Y, s.W / 2, 0.0, s.W / 2, 0.55, 0.12))
            s.layer(wick, rgb("#2a1d12"), hadd=0.1)
    elif k == "flame":
        X, Y, W, H = s.X, s.Y, s.W, s.H
        u, v = X / W, Y / H
        core = np.clip(1 - np.abs(u - 0.5) * 2.0, 0, 1) * np.clip(v * 1.1, 0, 1)
        col = L3(rgb("#ff4a1c"), rgb("#ff9d22"), np.clip(v * 1.4, 0, 1))
        col = L3(col, rgb("#ffe56b"), np.clip((core - 0.25) * 1.8, 0, 1))
        col = L3(col, rgb("#fff8d8"), np.clip((core - 0.68) * 2.4, 0, 1))
        s.alb = col
        s.hgt = core * 0.25
        s.emi = col * 1.2
    elif k in ("tome1", "tome2"):
        cover = rgb("#7b2331") if k == "tome1" else rgb("#24496f")
        dark = rgb("#3a1119") if k == "tome1" else rgb("#101f36")
        if f in ("top", "bottom"):
            col, hg = np.zeros_like(s.X), np.zeros_like(s.X)
            n = fbm(s.X * 0.7, s.Y * 0.7, 31 if k == "tome1" else 32, 3)
            s.alb = L3(dark, cover, 0.35 + 0.65 * n)
            s.hgt = (n - 0.5) * 0.12
            if f == "top":
                border = s.cov(np.abs(sd_rbox(s.X, s.Y, s.W / 2, s.H / 2, s.W / 2 - 0.7, s.H / 2 - 0.7, 0.35)) - 0.12)
                s.layer(border, gold[1], hadd=0.2)
                cx, cy = s.W / 2, s.H / 2
                s.layer(s.cov(np.abs(sd_circ(s.X, s.Y, cx, cy, 1.35)) - 0.14), gold[0] * 0.9, hadd=0.18)
                s.layer(s.cov(sd_circ(s.X, s.Y, cx, cy, 0.55)), rgb("#7ef4ff") if k == "tome1" else rgb("#ffd27a"), hadd=0.15, emi=rgb("#7ef4ff") * 0.5)
        else:
            # page block with leather spine band on one edge
            paper = rgb("#eadab4")
            line = 0.5 + 0.5 * np.sin(s.Y * np.pi * 2.0)
            s.alb = paper * (0.82 + 0.18 * line)[..., None]
            s.hgt = line * 0.08
            spine = s.cov(sd_rbox(s.X, s.Y, 0.9, s.H / 2, 0.9, s.H / 2 + 0.2, 0.2))
            s.layer(spine, cover * 0.85, hadd=0.2)
            band = s.cov(np.abs(s.Y - s.H / 2) - 0.18) * spine
            s.layer(band, gold[1], hadd=0.18)
    elif k == "inkpot":
        if f == "top":
            setm(s, metal(s, *iron, seed=41))
            s.layer(s.cov(sd_circ(s.X, s.Y, s.W / 2, s.H / 2, s.W * 0.34)), rgb("#2a124c"), hadd=-0.55, emi=rgb("#7a48ff") * 0.35)
            s.layer(s.cov(np.abs(sd_circ(s.X, s.Y, s.W / 2, s.H / 2, s.W * 0.34)) - 0.10), gold[1], hadd=0.1)
        else:
            setm(s, metal(s, *iron, seed=40, pit=0.45))
            s.inset_line(0.35, 0.25, 0.55)
    else:
        setm(s, metal(s, *iron, seed=50))


# ---------------------------------------------------------------- models
def mknode(nid, name, size, pos, rot, key, atlas, model_scale=None):
    """Build one box node.

    ``atlas.S`` controls atlas pixels per authored unit and is independent from
    the model-unit scale. Held items pass ``model_scale=0.8`` (native item units)
    because Hytale does not apply the item JSON ``Scale`` to the held model; the
    previous 4x geometry + ``Scale: 0.2`` compensation rendered huge and below
    the player's feet. Block/projectile callers keep the default atlas scale.
    """
    q = quat(*rot) if rot else (0, 0, 0, 1)
    tl = {}
    geom_scale = atlas.S if model_scale is None else model_scale
    assert tuple(atlas.size[key]) == tuple(size), f"{name}: {size} != {atlas.size[key]}"
    for face in FACES:
        x, y, _, _ = atlas.placements[(key, face)]
        mx, my = MIRROR.get(face, (False, False))
        tl[face] = {"offset": {"x": x, "y": y}, "mirror": {"x": mx, "y": my}, "angle": 0}
    return {
        "id": str(nid),
        "name": name,
        "position": {"x": pos[0] * geom_scale, "y": pos[1] * geom_scale, "z": pos[2] * geom_scale},
        "orientation": {"x": round(q[0], 5), "y": round(q[1], 5), "z": round(q[2], 5), "w": round(q[3], 5)},
        "shape": {
            "type": "box",
            "offset": {"x": 0, "y": 0, "z": 0},
            "stretch": {"x": 1, "y": 1, "z": 1},
            "settings": {"isPiece": False, "size": {"x": size[0] * geom_scale, "y": size[1] * geom_scale, "z": size[2] * geom_scale}},
            "textureLayout": tl,
            "unwrapMode": "custom",
            "visible": True,
            "doubleSided": False,
            "shadingMode": "standard",
        },
        "children": [],
    }


def qrot_local(q, v):
    x, y, z, w = q
    vx, vy, vz = v
    cx = y * vz - z * vy
    cy = z * vx - x * vz
    cz = x * vy - y * vx
    tx = cx + w * vx
    ty = cy + w * vy
    tz = cz + w * vz
    return (vx + 2 * (y * tz - z * ty), vy + 2 * (z * tx - x * tz), vz + 2 * (x * ty - y * tx))


def node_bounds(children):
    """Axis-aligned bounds of direct box children (positions/orientations included)."""
    lo = [float("inf")] * 3
    hi = [float("-inf")] * 3
    for node in children:
        shape = node.get("shape", {})
        size = shape.get("settings", {}).get("size") or {}
        if shape.get("type") != "box" or not all(k in size for k in "xyz"):
            continue
        pos = node.get("position", {})
        px, py, pz = pos.get("x", 0), pos.get("y", 0), pos.get("z", 0)
        ori = node.get("orientation", {})
        q = (ori.get("x", 0), ori.get("y", 0), ori.get("z", 0), ori.get("w", 1))
        hx, hy, hz = size["x"] / 2, size["y"] / 2, size["z"] / 2
        for sx in (-1, 1):
            for sy in (-1, 1):
                for sz in (-1, 1):
                    r = qrot_local(q, (sx * hx, sy * hy, sz * hz))
                    w = (px + r[0], py + r[1], pz + r[2])
                    for i in range(3):
                        lo[i] = min(lo[i], w[i])
                        hi[i] = max(hi[i], w[i])
    return lo, hi


def ground_item_nodes(children):
    """Put the lowest vertex on y=0 (palm/pivot) like native held ingredients."""
    lo, hi = node_bounds(children)
    shift = -lo[1]
    if abs(shift) > 1e-9:
        for node in children:
            pos = node.get("position")
            if pos is not None:
                y = round(pos.get("y", 0) + shift, 4)
                pos["y"] = 0.0 if y == 0 else y
    return node_bounds(children)


def root_node(name, is_piece, children):
    return {
        "id": "1",
        "name": name,
        "position": {"x": 0, "y": 0, "z": 0},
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
        "children": children,
    }


def build_models():
    aug_atlas = Atlas(AUG_ATLAS_SIZE, AUG_ATLAS_SIZE, S_AUG, AUG_REGIONS)
    aug_children = [mknode(i, name, size, pos, rot, key, aug_atlas, model_scale=HELD_ITEM_MODEL_SCALE)
                    for i, (name, key, size, pos, rot) in enumerate(AUG_BOXES, start=2)]
    ground_item_nodes(aug_children)
    aug_doc = {"nodes": [root_node("R-Attachment", True, aug_children)]}

    bench_atlas = Atlas(BENCH_ATLAS_SIZE, BENCH_ATLAS_SIZE, S_BENCH, BENCH_REGIONS)
    bench_children = [mknode(i, name, size, pos, None, key, bench_atlas)
                      for i, (name, key, size, pos) in enumerate(BENCH_BOXES, start=2)]
    bench_doc = {"nodes": [root_node("bench_root", False, bench_children)]}
    return aug_atlas, aug_doc, bench_atlas, bench_doc


# ---------------------------------------------------------------- icons
def ss_draw(draw_fn, scale=4):
    img = Image.new("RGBA", (64 * scale, 64 * scale), (0, 0, 0, 0))
    draw_fn(img, scale)
    return img.resize((64, 64), Image.Resampling.LANCZOS)


def poly_outline(d, pts, fill, outline, width):
    d.polygon(pts, fill=fill)
    d.line(pts + [pts[0]], fill=outline, width=width, joint="curve")


def mix(c1, c2, t):
    return tuple(int(c1[i] * (1 - t) + c2[i] * t) for i in range(3)) + (255,)


def draw_icon_symbol(d, symbol, scale, cx, cy, col, outline):
    def pt(x, y):
        return (cx + x * scale, cy + y * scale)

    def stroke(points, width, color):
        d.line([pt(x, y) for x, y in points], fill=color, width=int(width * scale), joint="curve")
        r = int(width * scale / 2)
        for x, y in points:
            xx, yy = pt(x, y)
            d.ellipse((xx - r, yy - r, xx + r, yy + r), fill=color)

    if symbol == "add":
        segs = [[(-4, 0), (4, 0)], [(0, -5), (0, 5)]]
        for pts in segs:
            stroke(pts, 3.4, outline)
        for pts in segs:
            stroke(pts, 1.9, col)
    elif symbol == "swap":
        segs = [[(-5, -3), (3.6, -3)], [(3.6, -3), (1.2, -5.1)], [(3.6, -3), (1.2, -0.9)],
                [(5, 3), (-3.6, 3)], [(-3.6, 3), (-1.2, 0.9)], [(-3.6, 3), (-1.2, 5.1)]]
        for pts in segs:
            stroke(pts, 2.8, outline)
        for pts in segs:
            stroke(pts, 1.4, col)
    elif symbol == "percent":
        for xx, yy in ((-3.0, -3.0), (3.0, 3.0)):
            x, y = pt(xx, yy)
            r = 2.1 * scale
            d.ellipse((x - r, y - r, x + r, y + r), outline=outline, width=int(2.8 * scale))
            d.ellipse((x - r, y - r, x + r, y + r), outline=col, width=int(1.4 * scale))
        stroke([(-4.2, 4.3), (4.2, -4.3)], 2.6, outline)
        stroke([(-4.2, 4.3), (4.2, -4.3)], 1.4, col)
    elif symbol == "chevrons":
        paths = [[(-4.2, 1.2), (0, -2.4), (4.2, 1.2)], [(-4.2, 5.2), (0, 1.6), (4.2, 5.2)],
                 [(-4.2, -2.8), (0, -6.4), (4.2, -2.8)]]
        for pts in paths:
            stroke(pts, 3.2, outline)
        for pts in paths:
            stroke(pts, 1.7, col)
    elif symbol == "star":
        pts = [(0, -7.0), (1.8, -1.8), (7.0, 0), (1.8, 1.8), (0, 7.0), (-1.8, 1.8), (-7.0, 0), (-1.8, -1.8)]
        scaled = [pt(x, y) for x, y in pts]
        poly_outline(d, scaled, col, outline, int(2.8 * scale))
        c = pt(0, 0)
        r = 2.2 * scale
        d.ellipse((c[0] - r, c[1] - r, c[0] + r, c[1] + r), fill=(255, 255, 255, 255))


def draw_augment_icon(palette, symbol):
    dark, mid, light, hi, glyph = [tuple(int(c[i:i + 2], 16) for i in (1, 3, 5)) for c in palette]
    trim = {"AddAffix": ("#ffe39a", "#c9953d", "#4d3417"),
            "RerollAffix": ("#ead7b0", "#a98955", "#3f2e1b"),
            "RerollValues": ("#ffe7a6", "#c9a04a", "#493318"),
            "UpgradeRank": ("#ffdc8e", "#c48c35", "#4c2f14"),
            "UpgradeTier": ("#ffe7a0", "#c69a39", "#463015")}[symbol_map_name(symbol)]
    trim_hi, trim_mid, trim_dark = [tuple(int(c[i:i + 2], 16) for i in (1, 3, 5)) for c in trim]
    outline = (20, 17, 28, 255)

    def draw(img, S):
        d = ImageDraw.Draw(img)
        # shadow
        d.ellipse((64, 216, 200, 248), fill=(8, 8, 14, 130))
        # side shards
        left = [(73, 96), (43, 126), (48, 184), (76, 222), (97, 186), (92, 116)]
        poly_outline(d, left, dark + (255,), outline, 5 * S)
        d.polygon([(73, 96), (57, 124), (61, 180), (76, 222), (87, 186)], fill=mix(dark, mid, 0.55))
        d.polygon([(73, 96), (55, 125), (65, 132)], fill=mix(mid, light, 0.55))
        right = [(184, 90), (214, 118), (214, 174), (183, 220), (160, 185), (166, 112)]
        poly_outline(d, right, dark + (255,), outline, 5 * S)
        d.polygon([(184, 90), (205, 121), (203, 172), (183, 220), (174, 184)], fill=mix(mid, light, 0.45))
        d.polygon([(184, 90), (202, 121), (186, 119)], fill=mix(light, hi, 0.55))
        # central crystal
        crystal = [(128, 22), (170, 64), (176, 118), (164, 186), (128, 234), (92, 186), (80, 118), (86, 64)]
        poly_outline(d, crystal, mid + (255,), outline, 6 * S)
        # facets
        d.polygon([(128, 22), (86, 64), (80, 118), (92, 186), (128, 234), (114, 132)], fill=mix(dark, mid, 0.35))
        d.polygon([(128, 22), (170, 64), (176, 118), (164, 186), (128, 234), (143, 130)], fill=mix(mid, light, 0.55))
        d.polygon([(128, 38), (145, 88), (137, 148), (128, 212), (117, 148), (114, 86)], fill=mix(light, hi, 0.35)[:3] + (220,))
        d.line([(128, 22), (128, 234)], fill=outline, width=3 * S)
        d.line([(80, 118), (176, 118)], fill=mix(light, hi, 0.5)[:3] + (180,), width=2 * S)
        # collar / band
        band = [(80, 174), (176, 174), (181, 194), (160, 214), (96, 214), (75, 194)]
        poly_outline(d, band, trim_mid + (255,), outline, 5 * S)
        d.polygon([(84, 177), (172, 177), (168, 187), (88, 187)], fill=trim_hi + (255,))
        d.line([(80, 200), (176, 200)], fill=trim_dark + (255,), width=3 * S)
        for xx in (96, 128, 160):
            d.ellipse((xx - 5, 194, xx + 5, 204), fill=trim_dark + (255,), outline=outline, width=2 * S)
            d.ellipse((xx - 3, 195, xx + 1, 199), fill=trim_hi + (255,))
        # base plinth
        base = [(86, 214), (170, 214), (182, 240), (74, 240)]
        poly_outline(d, base, (74, 60, 69, 255), outline, 5 * S)
        d.polygon([(88, 217), (168, 217), (174, 229), (82, 229)], fill=(116, 94, 92, 255))
        # sparkles
        for sx, sy, r in ((62, 78, 4), (198, 74, 4), (198, 188, 3), (54, 180, 3)):
            d.polygon([(sx, sy - r * 2), (sx + r, sy), (sx, sy + r * 2), (sx - r, sy)], fill=trim_hi + (220,))
        draw_icon_symbol(d, symbol, S, 128, 114, glyph + (255,), outline)
        # inner shine on symbol + crystal top highlight
        d.line([(103, 66), (99, 104)], fill=(255, 255, 255, 120), width=2 * S)

    return ss_draw(draw, 4)


def symbol_map_name(symbol):
    return {"add": "AddAffix", "swap": "RerollAffix", "percent": "RerollValues",
            "chevrons": "UpgradeRank", "star": "UpgradeTier"}[symbol]



def draw_bench_icon():
    def draw(img, S):
        d = ImageDraw.Draw(img)
        outline = (19, 15, 22, 255)
        # shadow
        d.ellipse((28, 218, 230, 250), fill=(8, 8, 14, 135))
        # backboard
        board = [(66, 66), (190, 62), (194, 140), (62, 144)]
        poly_outline(d, board, (54, 34, 25, 255), outline, 3 * S)
        d.polygon([(72, 74), (184, 70), (187, 133), (69, 137)], fill=(25, 32, 48, 255))
        d.line([(74, 76), (183, 72), (186, 131), (71, 135), (74, 76)], fill=(192, 144, 66, 255), width=3 * S)
        # board sigil
        for r, col, w in ((25, (200, 157, 82, 255), 3), (17, (111, 242, 255, 255), 3), (6, (240, 254, 255, 255), 3)):
            cx, cy = 130, 103
            d.ellipse((cx - r, cy - r, cx + r, cy + r), outline=col, width=w * S)
        for i in range(8):
            a = i * math.pi / 4
            d.line([(130 + 8 * math.cos(a), 103 + 8 * math.sin(a)),
                    (130 + 24 * math.cos(a), 103 + 24 * math.sin(a))], fill=(212, 170, 90, 255), width=2 * S)
        # legs (behind apron)
        for x0, x1, y0, y1 in ((48, 68, 172, 242), (204, 224, 164, 234)):
            leg = [(x0, y0), (x1, y0 - 2), (x1 - 2, y1), (x0 + 2, y1 + 2)]
            poly_outline(d, leg, (92, 59, 38, 255), outline, 3 * S)
            d.polygon([(x0 + 4, y0 + 8), (x0 + 14, y0 + 7), (x0 + 14, y1 - 2), (x0 + 5, y1)], fill=(122, 82, 52, 255))
            d.rectangle((x0 + 1, y1 - 12, x1 - 1, y1 - 5), fill=(190, 143, 66, 255))
            d.line([(x0 + 5, y0 + 28), (x0 + 5, y1 - 20)], fill=(56, 35, 22, 255), width=2 * S)
        # apron front
        apron = [(52, 164), (212, 154), (210, 186), (54, 196)]
        poly_outline(d, apron, (104, 68, 42, 255), outline, 3 * S)
        d.line([(60, 172), (204, 162), (203, 180), (61, 189), (60, 172)], fill=(206, 160, 76, 255), width=3 * S)
        d.polygon([(133, 162), (145, 173), (133, 185), (121, 174)], fill=(111, 242, 255, 255), outline=(26, 39, 58, 255))
        d.line([(133, 166), (133, 181)], fill=(255, 255, 255, 210), width=2 * S)
        # tabletop top
        top = [(70, 117), (190, 108), (236, 150), (28, 174)]
        side = [(28, 174), (236, 150), (234, 168), (30, 192)]
        poly_outline(d, side, (58, 35, 23, 255), outline, 3 * S)
        poly_outline(d, top, (112, 72, 45, 255), outline, 3 * S)
        # wood top edge highlight/border
        inner = [(75, 121), (187, 113), (224, 148), (40, 168)]
        d.line(inner + [inner[0]], fill=(203, 158, 78, 255), width=3 * S)
        # purple rune cloth
        cloth = [(82, 126), (174, 120), (204, 148), (48, 164)]
        poly_outline(d, cloth, (49, 29, 91, 255), (36, 21, 65, 255), 4 * S)
        d.line([(86, 129), (172, 124), (196, 146), (54, 160), (86, 129)], fill=(230, 190, 106, 255), width=2 * S)
        cx, cy = 132, 143
        d.ellipse((cx - 15, cy - 8, cx + 15, cy + 9), outline=(126, 244, 255, 255), width=2 * S)
        d.polygon([(cx, cy - 10), (cx + 6, cy), (cx, cy + 10), (cx - 6, cy)], fill=(126, 244, 255, 255))
        d.ellipse((cx - 3, cy - 3, cx + 3, cy + 3), fill=(255, 255, 255, 255))
        # candles
        for cx, base_y, h in ((92, 118, 34), (174, 108, 34)):
            w = 11
            body = (cx - w // 2, base_y - h, cx + w // 2, base_y + 6)
            d.rounded_rectangle(body, radius=4, fill=(238, 225, 194, 255), outline=outline, width=4 * S)
            d.rectangle((cx - 2, base_y - h + 3, cx + 1, base_y + 1), fill=(255, 246, 220, 255))
            d.line([(cx - 2, base_y - h + 4), (cx - 2, base_y - h + 13)], fill=(176, 157, 119, 255), width=2 * S)
            d.line([(cx, base_y - h - 4), (cx, base_y - h)], fill=(50, 34, 22, 255), width=2 * S)
            # flame glow and flame
            d.ellipse((cx - 16, base_y - h - 34, cx + 16, base_y - h - 2), fill=(255, 152, 40, 50))
            d.polygon([(cx, base_y - h - 27), (cx + 8, base_y - h - 12), (cx + 4, base_y - h - 3), (cx - 4, base_y - h - 3), (cx - 8, base_y - h - 12)],
                      fill=(255, 131, 31, 255), outline=(107, 38, 12, 255))
            d.polygon([(cx, base_y - h - 19), (cx + 4, base_y - h - 10), (cx, base_y - h - 5), (cx - 4, base_y - h - 10)],
                      fill=(255, 232, 102, 255))
        # orb pedestal + orb
        ped = [(110, 120), (154, 115), (164, 136), (100, 142)]
        poly_outline(d, ped, (176, 132, 61, 255), outline, 3 * S)
        d.polygon([(112, 124), (151, 120), (155, 129), (106, 134)], fill=(246, 208, 125, 255))
        d.rectangle((118, 108, 148, 122), fill=(128, 90, 42, 255), outline=outline, width=4 * S)
        # orb halo
        d.ellipse((92, 44, 176, 128), fill=(85, 220, 255, 42))
        d.ellipse((102, 53, 166, 117), fill=(37, 144, 198, 255), outline=outline, width=5 * S)
        d.ellipse((108, 58, 160, 110), fill=(83, 218, 245, 255))
        d.ellipse((114, 62, 143, 91), fill=(190, 247, 255, 255))
        d.ellipse((120, 67, 134, 81), fill=(255, 255, 255, 255))
        d.arc((112, 62, 156, 108), 25, 300, fill=(225, 252, 255, 255), width=2 * S)
        # tomes on cloth
        tome1 = [(58, 154), (88, 147), (99, 157), (69, 165)]
        poly_outline(d, tome1, (126, 35, 51, 255), outline, 3 * S)
        d.line([(64, 154), (88, 149)], fill=(240, 205, 124, 255), width=2 * S)
        tome2 = [(176, 139), (201, 134), (211, 144), (185, 151)]
        poly_outline(d, tome2, (35, 74, 111, 255), outline, 3 * S)
        d.line([(181, 140), (201, 136)], fill=(242, 208, 128, 255), width=2 * S)
        # ink pot
        d.ellipse((50, 172, 66, 188), fill=(46, 46, 62, 255), outline=outline, width=4 * S)
        d.ellipse((53, 172, 63, 179), fill=(122, 78, 220, 255))
        # sparkles
        for sx, sy in ((42, 72), (214, 60), (222, 122), (40, 128)):
            d.polygon([(sx, sy - 5), (sx + 2, sy), (sx, sy + 5), (sx - 2, sy)], fill=(255, 235, 170, 230))
            d.polygon([(sx, sy - 5), (sx + 2, sy), (sx, sy + 5), (sx - 2, sy)], fill=(255, 235, 170, 230))

    return ss_draw(draw, 4)


# ---------------------------------------------------------------- main
def png_bytes(img):
    buf = io.BytesIO()
    img.save(buf, format="PNG")
    return buf.getvalue()


def verify_scale_flags():
    for suffix, _, _, _ in AUGMENTS:
        p = ITEM_DIR / f"RuneCore_Augment_{suffix}.json"
        data = json.loads(p.read_text())
        if abs(float(data.get("Scale", 0)) - 1.0) > 1e-6:
            raise RuntimeError(f"{p.name} must set \"Scale\": 1.0 (baked native item units)")
    bench = json.loads((ITEM_DIR / "RuneCore_Enchanting_Bench.json").read_text())
    if abs(float(bench["BlockType"].get("CustomModelScale", 0)) - 0.5) > 1e-6:
        raise RuntimeError("RuneCore_Enchanting_Bench.json must set BlockType.CustomModelScale = 0.5")


def clean_negative_zero(value):
    if isinstance(value, float) and value == 0.0:
        return 0.0
    if isinstance(value, dict):
        return {k: clean_negative_zero(v) for k, v in value.items()}
    if isinstance(value, list):
        return [clean_negative_zero(v) for v in value]
    return value


def write_or_check(path: Path, data: bytes, check: bool):
    if check:
        if not path.exists() or path.read_bytes() != data:
            return 1
        return 0
    if not path.exists() or path.read_bytes() != data:
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(data)
        return 1
    return 0


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()

    verify_scale_flags()
    aug_atlas, aug_doc, bench_atlas, bench_doc = build_models()
    changed = 0
    total = 0

    def emit(path: Path, data: bytes):
        nonlocal changed, total
        total += 1
        changed += write_or_check(path, data, args.check)

    emit(AUG_MODEL, (json.dumps(clean_negative_zero(aug_doc), indent=2) + "\n").encode())
    emit(BENCH_MODEL, (json.dumps(clean_negative_zero(bench_doc), indent=2) + "\n").encode())

    for suffix, symbol, crystal, trim in AUGMENTS:
        atlas = Atlas(AUG_ATLAS_SIZE, AUG_ATLAS_SIZE, S_AUG, AUG_REGIONS)
        atlas.paint(lambda s, crystal=crystal, symbol=symbol: paint_augment(s, crystal, symbol))
        emit(RES / f"Common/Items/Itemization/RuneCore_Augment_{suffix}_Texture.png", png_bytes(atlas.image()))

    bench_tex = Atlas(BENCH_ATLAS_SIZE, BENCH_ATLAS_SIZE, S_BENCH, BENCH_REGIONS)
    bench_tex.paint(paint_bench)
    emit(RES / "Common/Blocks/Itemization/RuneCore_Enchanting_Bench_Texture.png",
         png_bytes(bench_tex.image()))

    for suffix, symbol, crystal, trim in AUGMENTS:
        name = f"RuneCore_Augment_{suffix}.png"
        icon_path = ICON_DIR / name
        icon_data = icon_path.read_bytes() if icon_path.exists() else png_bytes(draw_augment_icon(crystal, symbol))
        emit(icon_path, icon_data)
        emit(GALLERY_DIR / name, icon_data)

    bench_name = "RuneCore_Enchanting_Bench.png"
    bench_icon_path = ICON_DIR / bench_name
    bench_icon_data = bench_icon_path.read_bytes() if bench_icon_path.exists() else png_bytes(draw_bench_icon())
    emit(bench_icon_path, bench_icon_data)
    emit(GALLERY_DIR / bench_name, bench_icon_data)

    if args.check:
        if changed:
            print(f"{changed}/{total} RuneAlchemy visual assets out of date", file=sys.stderr)
            return 1
        print(f"RuneAlchemy visual assets up to date ({total} files).")
        return 0
    print(f"Generated {total} RuneAlchemy visual assets ({changed} updated).")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
