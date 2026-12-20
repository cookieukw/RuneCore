#!/usr/bin/env python3
"""Generate the six RuneCore projectile models, per-face UV atlases and previews.

The previous projectiles were single flat 64x64 quads stretched far beyond
their hitboxes and facing +Z while Hytale projectiles travel along -Z. This
generator builds deterministic 3D ``.blockymodel`` assets in native model
units (32 units = 1 block, forward = -Z, up = +Y) that fit inside the existing
projectile hitboxes:

  * Fireball        -- crimson/ember dragon head with horns, fangs and a flame mane;
  * Toxic Bolt      -- yellow/black wasp dart with purple wings and venom stinger;
  * Frost Bolt      -- blue/white faceted snow comet with trailing ice shards;
  * Ice Lance       -- long faceted crystalline lance with radiating ice fins;
  * Wind Blade      -- layered turquoise crescent slash with a bright cutting edge;
  * Corruption Orb  -- obsidian-framed void eye with a glowing magenta pupil.

Every box uses packed per-face UV rectangles from a procedural 512x512 atlas
and ``shadingMode: fullbright`` like native Hytale projectiles. Previews and
the contact sheet are software-rendered from the same geometry/atlas, so the
gallery always matches the real assets.

Outputs:
  * Common/VFX/Projectiles/RuneCore_<Name>.blockymodel (6)
  * Common/VFX/Projectiles/RuneCore_<Name>.png (6, 512x512 atlases)
  * icons/projectiles/RuneCore_<Name>.png (6, 192x192 previews)
  * icons/gallery/gallery_projectiles.png (contact sheet)

Requires Python 3 with numpy and Pillow.

Usage:
    python3 scripts/generate_projectile_assets.py
    python3 scripts/generate_projectile_assets.py --check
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
import generate_itemization_assets as G  # packed UV atlas / material helpers

ROOT = SCRIPT_DIR.parent
RES = ROOT / "src/main/resources"
PROJ_DIR = RES / "Common/VFX/Projectiles"
PREVIEW_DIR = ROOT / "icons/projectiles"
GALLERY_DIR = ROOT / "icons/gallery"
GALLERY = GALLERY_DIR / "gallery_projectiles.png"

S = 4
MODEL_SCALE = 4
ATLAS_SIZE = 512
PREVIEW_SIZE = 192
FACES = G.FACES
MIRROR = G.MIRROR

NAMES = ["Fireball", "Toxic_Bolt", "Frost_Bolt", "Ice_Lance", "Wind_Blade", "Corruption_Orb"]
SHADE = {"front": 1.08, "back": 0.92, "left": 0.84, "right": 0.98, "top": 1.18, "bottom": 0.68}


def rgb(h):
    return G.rgb(h)


def L3(a, b, t):
    return G.L3(a, b, t)


def sstep(a, b, x):
    return G.sstep(a, b, x)


def fbm(x, y, seed=0, octaves=4):
    return G.fbm(x, y, seed, octaves)


def vnoise(x, y, seed=0):
    return G.vnoise(x, y, seed)


def sd_rbox(X, Y, cx, cy, hw, hh, r=0):
    return G.sd_rbox(X, Y, cx, cy, hw, hh, r)


def sd_circ(X, Y, cx, cy, r):
    return G.sd_circ(X, Y, cx, cy, r)


def sd_seg(X, Y, x0, y0, x1, y1, w):
    return G.sd_seg(X, Y, x0, y0, x1, y1, w)


def set_tex(s, col, hgt=None, emi=None, shade=None):
    sh = SHADE.get(s.face, 1.0) if shade is None else shade
    s.alb = np.clip(col * sh, 0, 1)
    s.hgt = np.zeros_like(s.X) if hgt is None else hgt
    s.emi = np.zeros_like(s.alb) if emi is None else emi


def border(s, col, margin=0.30, width=0.10, emi=0.0, hadd=0.15):
    if s.W < 2 * margin + 0.4 or s.H < 2 * margin + 0.4:
        return
    m = s.cov(np.abs(sd_rbox(s.X, s.Y, s.W / 2, s.H / 2, s.W / 2 - margin, s.H / 2 - margin, 0.2)) - width)
    s.layer(m, col, hadd=hadd, emi=(np.asarray(col) * emi) if emi is not None else None)


def seg(s, x0, y0, x1, y1, w, col, hadd=-0.12, emi=0.0, alpha=1.0):
    m = s.cov(sd_seg(s.X, s.Y, x0, y0, x1, y1, w)) * alpha
    s.layer(m, col, hadd=hadd, emi=(np.asarray(col) * emi) if emi is not None else None)


def speckles(s, col, count=12, seed=0, size=0.14, emi=0.6):
    W, H = s.W, s.H
    m = np.zeros_like(s.X)
    for i in range(count):
        x = ((i * 73 + seed * 31) % 1000) / 1000.0 * max(0.1, W - 0.7) + 0.35
        y = ((i * 191 + seed * 57) % 1000) / 1000.0 * max(0.1, H - 0.7) + 0.35
        r = size * (0.55 + ((i * 13 + seed) % 5) * 0.13)
        m = np.maximum(m, s.cov(sd_circ(s.X, s.Y, x, y, r)))
    s.layer(m, col, emi=np.asarray(col) * emi)


def star_mask(s, cx, cy, r, w=0.12, arms=6):
    m = np.zeros_like(s.X)
    for i in range(arms):
        a = i * 2 * math.pi / arms + math.pi / 2
        x1, y1 = cx + r * math.cos(a), cy + r * math.sin(a)
        m = np.maximum(m, s.cov(sd_seg(s.X, s.Y, cx, cy, x1, y1, w)))
        bx, by = cx + r * 0.58 * math.cos(a), cy + r * 0.58 * math.sin(a)
        for da in (-0.62, 0.62):
            x2, y2 = bx + r * 0.34 * math.cos(a + da), by + r * 0.34 * math.sin(a + da)
            m = np.maximum(m, s.cov(sd_seg(s.X, s.Y, bx, by, x2, y2, w * 0.72)))
    return m


# ===================================================================== textures
# ---------------------------------------------------------------- fireball
FIRE_DARK = rgb("#2a0509")
FIRE_CRIMSON = rgb("#9b1710")
FIRE_RED = rgb("#e03415")
FIRE_ORANGE = rgb("#ff7418")
FIRE_AMBER = rgb("#ffb12a")
FIRE_YELLOW = rgb("#ffe35a")
FIRE_WHITE = rgb("#fff9d6")
FIRE_OBSIDIAN = rgb("#1a0c15")


def fire_scales(s, seed=1, hot=0.8, base_dark=FIRE_DARK, base_mid=FIRE_CRIMSON, base_light=FIRE_ORANGE, base_hi=FIRE_YELLOW):
    W, H = s.W, s.H
    n = fbm(s.X * 0.75 + seed * 0.7, s.Y * 0.75, seed, 4)
    n2 = fbm(s.X * 1.85 + 3.1, s.Y * 1.85 + seed, seed + 11, 3)
    # overlapping dragon-scale cells
    cx = s.X * 1.15 + 0.5 * np.floor(np.mod(s.Y * 1.35, 2.0))
    cy = s.Y * 1.35
    sx = np.mod(cx, 1.0) - 0.5
    sy = np.mod(cy, 1.0) - 0.5
    cell = np.hypot(sx, sy * 0.85)
    scale_edge = 1 - sstep(0.34, 0.52, 0.5 - cell * 0.0 + np.hypot(sx, sy))
    scale_hi = np.clip(1 - np.hypot(sx + 0.10, sy + 0.12) / 0.34, 0, 1)
    base_v = np.clip(0.20 + 0.50 * n + 0.22 * (1 - s.Y / max(H, 0.1)) + 0.18 * scale_hi, 0, 1)
    col = L3(base_dark, base_mid, np.clip(base_v * 1.65, 0, 1))
    col = L3(col, base_light, np.clip((base_v - 0.38) * 1.9 * hot, 0, 1))
    col = L3(col, base_hi, np.clip((n2 - 0.56) * 1.9 * hot + (base_v - 0.62) * 1.6 * hot, 0, 1))
    col = L3(col, base_dark * 0.78, scale_edge * 0.28)
    # glowing ember fissures
    fissure = np.abs(fbm(s.X * 1.1 + seed, s.Y * 0.8, seed + 23, 3) - 0.5)
    fv = (1 - sstep(0.0, 0.035, fissure)) * hot
    col = L3(col, base_hi, fv * 0.55)
    set_tex(s, col, hgt=(n - 0.5) * 0.34 + (scale_hi - 0.5) * 0.28)
    s.emi = np.maximum(s.emi, base_light * (fv * 0.35 + np.clip((n2 - 0.65) * 1.2, 0, 1) * 0.35 * hot)[..., None])


def fire_flame(s, seed=1, hot=1.0, dark=FIRE_DARK, mid=FIRE_CRIMSON, light=FIRE_ORANGE, hi=FIRE_YELLOW, axis="x"):
    W, H = s.W, s.H
    if axis == "x":
        X, Y, span = s.X, s.Y, max(H, 0.6)
    else:
        X, Y, span = s.Y, s.X, max(W, 0.6)
    n = fbm(s.X * 0.72 + seed, s.Y * 0.58 + seed * 0.5, seed, 4)
    warp = fbm(X * 0.55 + seed * 1.7, Y * 0.45, seed + 7, 3)
    tongue = 0.5 + 0.5 * np.sin((X / max(0.4, span) * 2.4 + warp * 2.8) * math.pi * 2.0)
    core = 0.5 + 0.5 * np.sin((X / max(0.4, span) * 4.1 - warp * 2.2 + 0.35) * math.pi * 2.0)
    v = np.clip(0.12 + 0.40 * n + 0.42 * tongue + 0.18 * (1 - Y / max(0.1, H if axis == "x" else W)) * 0.5, 0, 1)
    col = L3(dark, mid, np.clip(v * 1.55, 0, 1))
    col = L3(col, light, np.clip((v - 0.38) * 2.0 * hot, 0, 1))
    col = L3(col, hi, np.clip((v - 0.60) * 2.4 * hot + (core - 0.72) * 1.4 * hot, 0, 1))
    col = L3(col, FIRE_WHITE, np.clip((v - 0.80) * 2.8 * hot, 0, 1) * 0.75)
    col = L3(col, dark * 0.70, np.clip((0.35 - tongue) * 1.2, 0, 1) * 0.45)
    set_tex(s, col, hgt=(n - 0.5) * 0.28 + tongue * 0.15)
    s.emi = np.maximum(s.emi, hi * (np.clip((v - 0.48) * 1.25 * hot, 0, 1) * 0.75)[..., None])


def paint_fireball(s):
    k, f = s.key, s.face
    W, H = s.W, s.H
    if k == "skull":
        fire_scales(s, seed=3, hot=0.85)
        # glowing brow/temple veins on the sides
        if f in ("left", "right", "top"):
            seg(s, W * 0.2, H * 0.62, W * 0.5, H * 0.42, 0.11, FIRE_AMBER, emi=0.8)
            seg(s, W * 0.52, H * 0.42, W * 0.82, H * 0.56, 0.10, FIRE_YELLOW, emi=0.9)
            s.layer(s.cov(sd_circ(s.X, s.Y, W * 0.26, H * 0.45, 0.22)), FIRE_YELLOW, emi=FIRE_YELLOW * 0.9)
    elif k == "snout":
        fire_scales(s, seed=7, hot=1.0, base_light=FIRE_RED, base_hi=FIRE_AMBER)
        if f in ("front", "back"):
            # nostrils + hot snout ridge + upper teeth row on the axial faces
            for cx in (W * 0.30, W * 0.70):
                s.layer(s.cov(sd_circ(s.X, s.Y, cx, H * 0.36, 0.52)), FIRE_OBSIDIAN, hadd=-0.3)
                s.layer(s.cov(np.abs(sd_circ(s.X, s.Y, cx, H * 0.36, 0.61)) - 0.09), FIRE_AMBER, emi=FIRE_AMBER * 0.85)
            seg(s, W * 0.5, H * 0.58, W * 0.5, H * 0.68, 0.09, FIRE_YELLOW, emi=0.7)
            s.layer(s.cov(sd_rbox(s.X, s.Y, W / 2, H * 0.99, W / 2, H * 0.18, 0.1)), FIRE_OBSIDIAN, hadd=-0.25)
            for i in range(5):
                x = W * (0.14 + i * 0.18)
                s.layer(s.cov(sd_seg(s.X, s.Y, x, H * 0.76, x, H * 0.98, 0.22)), FIRE_WHITE if i % 2 == 0 else FIRE_YELLOW, hadd=0.2, emi=FIRE_WHITE * 0.45)
        elif f in ("left", "right"):
            # bright teeth along the upper jaw edge + glowing mouth seam
            s.layer(s.cov(sd_rbox(s.X, s.Y, W / 2, H * 0.10, W / 2 - 0.15, H * 0.12, 0.1)), FIRE_OBSIDIAN, hadd=-0.25)
            for i in range(5):
                x = W * (0.12 + i * 0.19)
                tri = s.cov(np.maximum(np.abs(s.X - x) * 1.25 - (s.Y - H * 0.16) * 2.2, H * 0.10 - s.Y))
                s.layer(s.cov(sd_seg(s.X, s.Y, x, H * 0.06, x, H * 0.30, 0.24)), FIRE_WHITE if i % 2 == 0 else FIRE_YELLOW, hadd=0.2, emi=FIRE_WHITE * 0.45)
            seg(s, 0.3, H * 0.36, W - 0.3, H * 0.36, 0.10, FIRE_YELLOW, emi=0.85)
        else:
            seg(s, W * 0.25, H * 0.22, W * 0.75, H * 0.22, 0.12, FIRE_AMBER, emi=0.75)
    elif k == "snout_tip":
        fire_scales(s, seed=9, hot=1.15, base_dark=FIRE_RED, base_mid=FIRE_ORANGE, base_light=FIRE_AMBER, base_hi=FIRE_YELLOW)
        if f in ("front", "back"):
            for cx in (W * 0.31, W * 0.69):
                s.layer(s.cov(sd_circ(s.X, s.Y, cx, H * 0.45, 0.58)), FIRE_OBSIDIAN, hadd=-0.3)
                s.layer(s.cov(np.abs(sd_circ(s.X, s.Y, cx, H * 0.45, 0.68)) - 0.11), FIRE_AMBER, emi=FIRE_AMBER * 0.9)
                s.layer(s.cov(sd_circ(s.X, s.Y, cx, H * 0.45, 0.24)), FIRE_YELLOW, emi=FIRE_YELLOW * 0.7)
            seg(s, W * 0.5, H * 0.16, W * 0.5, H * 0.62, 0.11, FIRE_YELLOW, emi=0.85)
        elif f in ("left", "right"):
            s.layer(s.cov(np.abs(s.Y - H * 0.78) - 0.12), FIRE_YELLOW, hadd=0.12, emi=FIRE_YELLOW * 0.6)
        border(s, FIRE_OBSIDIAN, margin=0.22, width=0.10, hadd=-0.2)
    elif k == "jaw":
        fire_scales(s, seed=13, hot=0.55, base_dark=FIRE_OBSIDIAN, base_mid=FIRE_CRIMSON * 0.65, base_light=FIRE_RED, base_hi=FIRE_AMBER)
        if f in ("front", "back", "left", "right"):
            seg(s, 0.3, H * 0.84, W - 0.3, H * 0.84, 0.14, FIRE_ORANGE, emi=0.55)
        border(s, FIRE_OBSIDIAN, margin=0.22, width=0.10, hadd=-0.15)
    elif k == "mouth":
        n = fbm(s.X * 1.3, s.Y * 1.1, 17, 3)
        col = L3(FIRE_ORANGE, FIRE_YELLOW, np.clip(0.4 + 0.6 * n, 0, 1))
        col = L3(col, FIRE_WHITE, np.clip((n - 0.45) * 1.7, 0, 0.8))
        set_tex(s, col, hgt=np.zeros_like(s.X) * 0.1)
        s.emi = col * 1.0
    elif k == "fang":
        grad = np.clip(1.15 - s.Y / max(H, 0.1) * 0.55, 0, 1)
        col = L3(FIRE_AMBER, FIRE_WHITE, np.clip(grad, 0, 1))
        set_tex(s, col, hgt=(vnoise(s.X * 2.2, s.Y * 1.1, 5) - 0.5) * 0.14)
        border(s, FIRE_DARK, margin=0.16, width=0.07, hadd=-0.2)
    elif k == "brow":
        fire_scales(s, seed=19, hot=0.6, base_dark=FIRE_OBSIDIAN, base_mid=rgb("#5e160f"), base_light=FIRE_RED, base_hi=FIRE_ORANGE)
        seg(s, 0.3, H * 0.15, W - 0.3, H * 0.15, 0.12, FIRE_AMBER, emi=0.85)
        border(s, FIRE_OBSIDIAN, margin=0.2, width=0.10, hadd=-0.15)
    elif k == "eye":
        # glowing dragon eye with a dark socket and black vertical slit
        set_tex(s, FIRE_OBSIDIAN, hgt=np.zeros_like(s.X), emi=np.zeros_like(s.alb))
        if f != "top" and f != "bottom":
            cx, cy = W * 0.5, H * 0.5
            rr = min(W, H) * 0.46
            s.layer(s.cov(sd_seg(s.X, s.Y, cx - W * 0.10, cy, cx + W * 0.10, cy, rr)), FIRE_AMBER, hadd=0.14, emi=FIRE_AMBER * 0.75)
            s.layer(s.cov(sd_seg(s.X, s.Y, cx - W * 0.07, cy - H * 0.12, cx + W * 0.07, cy - H * 0.12, rr * 0.62)), FIRE_YELLOW, hadd=0.14, emi=FIRE_YELLOW * 0.95)
            s.layer(s.cov(sd_seg(s.X, s.Y, cx, H * 0.14, cx, H * 0.86, max(0.16, W * 0.17))), rgb("#120305"), hadd=0.16)
            s.layer(s.cov(sd_circ(s.X, s.Y, cx - W * 0.18, cy - H * 0.20, max(0.09, min(W, H) * 0.09))), FIRE_WHITE, emi=FIRE_WHITE * 0.95)
        s.emi = np.maximum(s.emi, FIRE_AMBER * 0.55)
        border(s, FIRE_DARK, margin=0.10, width=0.07, hadd=-0.1)
    elif k == "horn":
        fire_scales(s, seed=23, hot=0.35, base_dark=FIRE_OBSIDIAN, base_mid=rgb("#35101a"), base_light=rgb("#6e2018"), base_hi=FIRE_ORANGE)
        # molten crack lines along the horn
        n = fbm(s.X * 1.3, s.Y * 0.9, 29, 3)
        crack = 1 - sstep(0.0, 0.04, np.abs(n - 0.5))
        s.layer(crack * 0.6, FIRE_AMBER, emi=FIRE_ORANGE * 0.5)
        border(s, rgb("#0d070b"), margin=0.16, width=0.08, hadd=-0.1)
    elif k == "horn_tip":
        grad = np.clip(0.25 + 0.85 * (1 - s.Y / max(H, 0.1)), 0, 1)
        col = L3(FIRE_DARK, FIRE_RED, np.clip(grad * 1.4, 0, 1))
        col = L3(col, FIRE_AMBER, np.clip((grad - 0.43) * 2.0, 0, 1))
        col = L3(col, FIRE_YELLOW, np.clip((grad - 0.72) * 2.4, 0, 1))
        set_tex(s, col, hgt=(vnoise(s.X * 1.6, s.Y * 1.6, 31) - 0.5) * 0.18)
        s.emi = np.maximum(s.emi, FIRE_AMBER * 0.55)
        border(s, FIRE_OBSIDIAN, margin=0.16, width=0.07, hadd=-0.15)
    elif k == "cheek":
        fire_flame(s, seed=37, hot=1.05, axis="x")
        border(s, FIRE_OBSIDIAN, margin=0.18, width=0.08, hadd=-0.15)
    elif k == "crest":
        fire_flame(s, seed=41, hot=1.15, dark=FIRE_DARK, mid=FIRE_RED, light=FIRE_AMBER, hi=FIRE_YELLOW, axis="y")
    elif k == "chin":
        fire_flame(s, seed=43, hot=0.75, dark=FIRE_OBSIDIAN, mid=rgb("#64150d"), light=FIRE_RED, hi=FIRE_ORANGE, axis="x")
    elif k in ("mane", "mane_tail"):
        fire_flame(s, seed=47 if k == "mane" else 53, hot=0.95, axis="x")
        border(s, FIRE_DARK, margin=0.22, width=0.08, hadd=-0.12)
    elif k == "flame_tail1":
        fire_flame(s, seed=57, hot=1.2, dark=FIRE_CRIMSON, mid=FIRE_ORANGE, light=FIRE_AMBER, hi=FIRE_YELLOW, axis="x")
        border(s, FIRE_DARK, margin=0.2, width=0.08, hadd=-0.1)
    elif k == "flame_tip":
        fire_flame(s, seed=59, hot=1.3, dark=FIRE_RED, mid=FIRE_ORANGE, light=FIRE_YELLOW, hi=FIRE_WHITE, axis="x")
    elif k == "flame_wisp":
        fire_flame(s, seed=61, hot=1.1, dark=FIRE_CRIMSON, mid=FIRE_RED, light=FIRE_ORANGE, hi=FIRE_YELLOW, axis="x")
    else:
        fire_scales(s, seed=67)


# ---------------------------------------------------------------- toxic bolt
TOX_PURPLE_DARK = rgb("#1b0734")
TOX_PURPLE = rgb("#58179e")
TOX_VIOLET = rgb("#9a3cf0")
TOX_LILAC = rgb("#d39aff")
TOX_MAGENTA = rgb("#ff53e6")
TOX_PINK = rgb("#ffd0ff")
TOX_YELLOW_DARK = rgb("#7c4a00")
TOX_AMBER = rgb("#d99a00")
TOX_YELLOW = rgb("#ffd21c")
TOX_BRIGHT = rgb("#fff27a")
TOX_BLACK = rgb("#13071d")


def wasp_yellow(s, seed=1, glow=0.65):
    W, H = s.W, s.H
    n = fbm(s.X * 0.8, s.Y * 0.8, seed, 3)
    v = np.clip(0.40 + 0.45 * (1 - s.Y / max(H, 0.1)) + 0.25 * (n - 0.5), 0, 1)
    col = L3(TOX_YELLOW_DARK, TOX_AMBER, np.clip(v * 1.5, 0, 1))
    col = L3(col, TOX_YELLOW, np.clip((v - 0.28) * 1.75, 0, 1))
    col = L3(col, TOX_BRIGHT, np.clip((v - 0.68) * 2.2, 0, 1))
    set_tex(s, col, hgt=(n - 0.5) * 0.16, emi=TOX_YELLOW * (glow * 0.35))
    s.emi = np.maximum(s.emi, TOX_YELLOW * (np.clip((v - 0.52) * 1.2, 0, 1) * glow)[..., None])


def wasp_body(s, seed=1, purple_end=False):
    k, f = s.key, s.face
    W, H = s.W, s.H
    wasp_yellow(s, seed=seed, glow=0.55)
    # black wasp stripes. On side/top faces stripes run across the body (long z axis).
    if f in ("left", "right"):
        axis = s.X / max(W, 0.1)
        bands = ((axis > 0.24) & (axis < 0.40)) | ((axis > 0.64) & (axis < 0.80))
    elif f in ("top", "bottom"):
        axis = s.Y / max(H, 0.1)
        bands = ((axis > 0.24) & (axis < 0.40)) | ((axis > 0.64) & (axis < 0.80))
    else:
        r = np.hypot((s.X - W / 2) / max(W, 0.1), (s.Y - H / 2) / max(H, 0.1))
        bands = (r > 0.36) & (r < 0.48)
    bands = bands.astype(float)
    # soft anti-aliased edges
    s.layer(bands, TOX_BLACK, hadd=-0.25)
    # purple sheen at the segment edges + thin bright highlight
    if f in ("left", "right"):
        for x in (0.04, 0.96):
            s.layer(s.cov(np.abs(s.X - W * x) - 0.14), TOX_PURPLE, hadd=-0.12, emi=TOX_VIOLET * 0.25)
        s.layer(s.cov(sd_seg(s.X, s.Y, W * 0.08, H * 0.20, W * 0.92, H * 0.20, 0.10)), TOX_BRIGHT, hadd=0.16, emi=TOX_BRIGHT * 0.45)
    elif f == "top":
        s.layer(s.cov(sd_seg(s.X, s.Y, W * 0.2, H * 0.12, W * 0.8, H * 0.12, 0.11)), TOX_BRIGHT, hadd=0.16, emi=TOX_BRIGHT * 0.45)
    if purple_end:
        # rear half of the last segment turns violet
        if f in ("left", "right"):
            m = sstep(W * 0.52, W * 0.68, s.X)
        elif f in ("top", "bottom"):
            m = sstep(H * 0.52, H * 0.68, s.Y)
        else:
            m = sstep(0.25, 0.5, np.hypot((s.X - W / 2) / W, (s.Y - H / 2) / H))
        s.layer(m, TOX_PURPLE, hadd=-0.05)
        s.layer(m * np.clip((fbm(s.X * 1.4, s.Y * 1.4, seed + 5, 3) - 0.45) * 1.5, 0, 0.7), TOX_VIOLET, emi=TOX_VIOLET * 0.35)
    border(s, TOX_PURPLE_DARK, margin=0.20, width=0.10, hadd=-0.18)


def paint_toxic(s):
    k, f = s.key, s.face
    W, H = s.W, s.H
    if k in ("body1", "body2", "body3"):
        wasp_body(s, seed={"body1": 2, "body2": 5, "body3": 8}[k], purple_end=(k == "body3"))
    elif k == "venom_sac":
        n = fbm(s.X * 0.8, s.Y * 0.8, 11, 4)
        u, v = s.X / max(W, 0.1), s.Y / max(H, 0.1)
        r = np.hypot(u - 0.5, v - 0.5)
        core = np.clip(1 - r * 1.85, 0, 1)
        col = L3(TOX_PURPLE_DARK, TOX_PURPLE, np.clip(0.30 + 0.55 * n, 0, 1))
        col = L3(col, TOX_VIOLET, np.clip(core * 1.45, 0, 1))
        col = L3(col, TOX_MAGENTA, np.clip((core - 0.42) * 2.0, 0, 1))
        col = L3(col, TOX_PINK, np.clip((core - 0.78) * 2.6, 0, 1))
        set_tex(s, col, hgt=core * 0.35)
        s.emi = np.maximum(s.emi, TOX_MAGENTA * (0.25 + core * 0.5)[..., None])
        # venom swirl lines
        sw = s.cov(np.abs(np.sin(np.arctan2(s.Y - H / 2, s.X - W / 2) * 2.0 + r * 5.0) * 0.8) - 0.16) * (r < 0.62)
        s.layer(sw * 0.45, TOX_PINK, emi=TOX_PINK * 0.6)
    elif k in ("stinger_mid", "stinger_tip"):
        n = fbm(s.X * 1.1, s.Y * 1.1, 15, 3)
        if k == "stinger_tip":
            col = L3(TOX_PURPLE_DARK, TOX_PURPLE, np.clip(0.20 + 0.45 * n, 0, 1))
            col = L3(col, TOX_VIOLET, np.clip((1 - s.Y / max(H, 0.1)) * 0.55 - 0.10, 0, 1) * 0.6)
            set_tex(s, col, hgt=(n - 0.5) * 0.2, emi=TOX_VIOLET * 0.22)
            border(s, TOX_BLACK, margin=0.15, width=0.09, hadd=-0.15)
            if f in ("front", "back"):
                s.layer(s.cov(sd_circ(s.X, s.Y, W * 0.5, H * 0.5, min(W, H) * 0.16)), TOX_MAGENTA, emi=TOX_MAGENTA * 0.85)
                s.layer(s.cov(sd_circ(s.X, s.Y, W * 0.5, H * 0.5, min(W, H) * 0.07)), TOX_PINK, emi=TOX_PINK * 0.9)
        else:
            col = L3(TOX_PURPLE_DARK, TOX_PURPLE, np.clip(0.30 + 0.55 * n, 0, 1))
            col = L3(col, TOX_VIOLET, np.clip((n - 0.40) * 1.6, 0, 1))
            set_tex(s, col, hgt=(n - 0.5) * 0.22, emi=TOX_VIOLET * 0.32)
            border(s, TOX_BLACK, margin=0.15, width=0.08, hadd=-0.15)
            seg(s, 0, H * 0.22, W, H * 0.22, 0.09, TOX_LILAC, emi=TOX_LILAC * 0.55)
    elif k == "barb":
        n = fbm(s.X * 1.2, s.Y * 1.2, 19, 3)
        col = L3(TOX_PURPLE, TOX_VIOLET, np.clip(0.35 + 0.5 * n, 0, 1))
        col = L3(col, TOX_MAGENTA, np.clip((n - 0.5) * 1.5, 0, 1))
        set_tex(s, col, hgt=(n - 0.5) * 0.2, emi=TOX_MAGENTA * 0.35)
        border(s, TOX_PURPLE_DARK, margin=0.15, width=0.07, hadd=-0.15)
    elif k in ("tail_bulb", "tail_tip"):
        n = fbm(s.X * 0.9, s.Y * 0.9, 23, 4)
        if k == "tail_bulb":
            col = L3(TOX_PURPLE_DARK, TOX_PURPLE, np.clip(0.30 + 0.55 * n, 0, 1))
            col = L3(col, TOX_VIOLET, np.clip((n - 0.40) * 1.6, 0, 1))
            set_tex(s, col, hgt=(n - 0.5) * 0.24, emi=TOX_VIOLET * 0.35)
            if f in ("left", "right"):
                for x in (W * 0.28, W * 0.72):
                    s.layer(s.cov(sd_circ(s.X, s.Y, x, H * 0.5, 0.22)), TOX_YELLOW, emi=TOX_YELLOW * 0.8)
            else:
                s.layer(s.cov(sd_circ(s.X, s.Y, W * 0.5, H * 0.5, min(W, H) * 0.20)), TOX_YELLOW, emi=TOX_YELLOW * 0.75)
        else:
            col = L3(TOX_PURPLE_DARK, TOX_PURPLE, np.clip(0.2 + 0.4 * n, 0, 1))
            col = L3(col, TOX_MAGENTA, np.clip(0.25 + 0.65 * (1 - s.Y / max(H, 0.1)) - 0.25 * (1 - n), 0, 1) * 0.8)
            set_tex(s, col, hgt=(n - 0.5) * 0.22, emi=TOX_MAGENTA * 0.45)
            border(s, TOX_BLACK, margin=0.15, width=0.08, hadd=-0.15)
    elif k in ("wing", "wing_small"):
        u, v = s.X / max(W, 0.1), s.Y / max(H, 0.1)
        n = fbm(s.X * 0.9, s.Y * 0.9, 31 if k == "wing" else 37, 3)
        # translucent purple membrane with lilac veins and bright leading edge
        col = L3(TOX_PURPLE_DARK, TOX_PURPLE, np.clip(0.30 + 0.55 * u + 0.25 * n - 0.15, 0, 1))
        col = L3(col, TOX_VIOLET, np.clip((u - 0.25) * 1.3 + 0.25 * (1 - v), 0, 1) * 0.85)
        col = L3(col, TOX_LILAC, np.clip((u - 0.60) * 1.6 + 0.15 * (1 - v), 0, 1) * 0.55)
        set_tex(s, col, hgt=(n - 0.5) * 0.16)
        s.emi = np.maximum(s.emi, TOX_VIOLET * (0.25 + 0.35 * u)[..., None])
        # wing veins
        seg(s, 0.05 * W, H * 0.52, W * 0.96, H * 0.46, max(0.09, H * 0.045), TOX_PINK, emi=0.85)
        seg(s, W * 0.36, H * 0.50, W * 0.52, H * 0.10, max(0.075, H * 0.035), TOX_PINK, emi=0.7)
        seg(s, W * 0.58, H * 0.48, W * 0.80, H * 0.90, max(0.075, H * 0.035), TOX_PINK, emi=0.7)
        seg(s, W * 0.36, H * 0.50, W * 0.20, H * 0.90, max(0.065, H * 0.03), TOX_PINK, emi=0.65)
        border(s, TOX_PURPLE_DARK, margin=0.16, width=0.10, hadd=-0.18)
        # leading edge glow along +x end of wing
        s.layer(s.cov(np.abs(s.X - W * 0.955) - 0.09), TOX_MAGENTA, hadd=0.12, emi=TOX_MAGENTA * 0.75)
    else:
        wasp_yellow(s, seed=41)


# ---------------------------------------------------------------- frost comet / ice
ICE_DARK = rgb("#06235c")
ICE_BLUE = rgb("#155bc0")
ICE_AZURE = rgb("#2b9dec")
ICE_CYAN = rgb("#6fe8ff")
ICE_PALE = rgb("#cdfbff")
ICE_WHITE = rgb("#ffffff")


def crystal_surface(s, seed=1, dark=ICE_DARK, mid=ICE_BLUE, light=ICE_CYAN, hi=ICE_PALE,
                    bright=1.0, facets=2, glow=0.35, longitudinal=False):
    W, H = s.W, s.H
    n = fbm(s.X * 0.85 + seed, s.Y * 0.72 + seed * 0.3, seed, 4)
    n2 = fbm(s.X * 2.0 + 5, s.Y * 1.8 + seed, seed + 9, 3)
    u, v = s.X / max(W, 0.1), s.Y / max(H, 0.1)
    grad = np.clip(0.12 + 0.62 * u + 0.36 * (1 - v) + 0.26 * (n - 0.5), 0, 1)
    col = L3(dark, mid, np.clip(grad * 1.55, 0, 1))
    col = L3(col, light, np.clip((grad - 0.40) * 1.95 * bright, 0, 1))
    col = L3(col, hi, np.clip((grad - 0.70) * 2.3 * bright, 0, 1))
    # facet planes: a dark wedge and a bright wedge split by diagonals
    if facets >= 1:
        m_dark = sstep(0.0, 1.0, np.clip((0.24 + 0.55 * u - 0.85 * v) * 3.0, 0, 1))
        col = L3(col, dark * 0.60, m_dark * 0.45)
        m_light = sstep(0.0, 1.0, np.clip((0.62 - 0.80 * u + 0.45 * v) * 3.0, 0, 1))
        col = L3(col, hi, m_light * 0.23)
    speck = (vnoise(s.X * 3.1, s.Y * 3.1, seed + 17) > 0.93).astype(float)
    col = L3(col, hi, speck * 0.50)
    s.alb = np.clip(col * SHADE.get(s.face, 1.0), 0, 1)
    s.hgt = (n - 0.5) * 0.28 + (1 - u) * 0.10
    s.emi = np.maximum(s.emi, light * (glow * np.clip((grad - 0.42) * 1.25, 0, 1))[..., None])
    if facets >= 2:
        w = max(0.10, min(W, H) * 0.035)
        seg(s, W * 0.12, H * 0.88, W * 0.50, H * 0.16, w, hi, hadd=0.12, emi=glow * 0.55)
        m = s.cov(sd_seg(s.X, s.Y, W * 0.62, H * 0.10, W * 0.90, H * 0.74, w * 0.8))
        s.layer(m * 0.40, dark * 0.58, hadd=-0.10)
        s.layer(s.cov(sd_seg(s.X, s.Y, W * 0.25, H * 0.34, W * 0.78, H * 0.86, w * 0.7)) * 0.30, hi, hadd=0.10)
    if longitudinal:
        if W >= H * 1.4:
            for yy in (H * 0.28, H * 0.72):
                seg(s, W * 0.04, yy, W * 0.96, yy, max(0.085, H * 0.045), hi, hadd=0.14, emi=glow * 0.75)
            seg(s, W * 0.04, H * 0.50, W * 0.96, H * 0.50, max(0.10, H * 0.055), light, hadd=0.12, emi=glow * 0.55)
        elif H >= W * 1.4:
            for xx in (W * 0.28, W * 0.72):
                seg(s, xx, H * 0.04, xx, H * 0.96, max(0.085, W * 0.045), hi, hadd=0.14, emi=glow * 0.75)
            seg(s, W * 0.50, H * 0.04, W * 0.50, H * 0.96, max(0.10, W * 0.055), light, hadd=0.12, emi=glow * 0.55)
        else:
            for off in (0.28, 0.72):
                seg(s, W * off, H * 0.80, W * (off + 0.20), H * 0.20, max(0.085, min(W, H) * 0.045), hi, hadd=0.12, emi=glow * 0.7)
    border(s, dark, margin=0.14, width=0.075, hadd=-0.12)
    s.alb = np.clip(s.alb * bright, 0, 1)


def snowflake_core(s, seed=3, bright=1.0):
    crystal_surface(s, seed=seed, bright=bright, facets=2, glow=0.55)
    W, H = s.W, s.H
    cx, cy = W / 2, H / 2
    rad = min(W, H) * 0.36
    # soft radial glow behind the snowflake
    d = np.hypot(s.X - cx, s.Y - cy) / max(rad, 0.1)
    s.layer(np.clip(1 - d, 0, 1) ** 2 * 0.35, ICE_CYAN, emi=ICE_CYAN * 0.5)
    m = star_mask(s, cx, cy, rad, w=max(0.12, min(W, H) * 0.035), arms=6)
    s.layer(m, ICE_WHITE, hadd=0.18, emi=ICE_WHITE * 0.85)
    inner = star_mask(s, cx, cy, rad * 0.55, w=max(0.08, min(W, H) * 0.022), arms=6)
    s.layer(inner, ICE_PALE, hadd=0.12, emi=ICE_PALE * 0.75)
    s.layer(s.cov(sd_circ(s.X, s.Y, cx, cy, max(0.28, min(W, H) * 0.075))), ICE_WHITE, hadd=0.18, emi=ICE_WHITE * 0.9)
    for i in range(6):
        a = i * math.pi / 3 + math.pi / 2
        tx, ty = cx + rad * math.cos(a), cy + rad * math.sin(a)
        s.layer(s.cov(sd_circ(s.X, s.Y, tx, ty, max(0.13, min(W, H) * 0.03))), ICE_WHITE, emi=ICE_WHITE * 0.9)


def paint_frost(s):
    k, f = s.key, s.face
    W, H = s.W, s.H
    if k == "core":
        if f in ("front", "back"):
            snowflake_core(s, seed=3, bright=1.02)
        else:
            crystal_surface(s, seed=11, facets=2, glow=0.5)
    elif k == "snow_cap":
        crystal_surface(s, seed=17, dark=ICE_AZURE, mid=ICE_CYAN, light=ICE_PALE, hi=ICE_WHITE, bright=1.15, facets=1, glow=0.7)
        # bright central glint on every visible face
        cx, cy = W / 2, H / 2
        d = np.hypot((s.X - cx) / max(W, 0.1), (s.Y - cy) / max(H, 0.1))
        s.layer(np.clip(1 - d * 1.6, 0, 1) ** 2 * 0.55, ICE_WHITE, emi=ICE_WHITE * 0.9)
        if f in ("front", "back"):
            m = star_mask(s, cx, cy, min(W, H) * 0.33, w=max(0.10, min(W, H) * 0.03), arms=6)
            s.layer(m, ICE_WHITE, hadd=0.12, emi=ICE_WHITE * 0.9)
    elif k == "fin":
        crystal_surface(s, seed=23, dark=ICE_BLUE, mid=ICE_AZURE, light=ICE_CYAN, hi=ICE_WHITE, bright=1.1, facets=1, glow=0.65)
        # make the outer tip brighter: whichever end of the face is the +local y side is unknown, so add a center ridge
        seg(s, W * 0.5, H * 0.08, W * 0.5, H * 0.92, max(0.09, min(W, H) * 0.04), ICE_WHITE, emi=ICE_WHITE * 0.65)
    elif k == "tail_base":
        crystal_surface(s, seed=29, dark=ICE_DARK, mid=ICE_BLUE, light=ICE_AZURE, hi=ICE_CYAN, bright=1.0, facets=2, glow=0.5)
        if f in ("front", "back"):
            d = np.hypot(s.X - W / 2, s.Y - H / 2)
            swirl = s.cov(np.abs(np.sin(np.arctan2(s.Y - H / 2, s.X - W / 2) * 3.0 + d * 1.8) * 0.75) - 0.16) * (d < min(W, H) * 0.36)
            s.layer(swirl * 0.45, ICE_CYAN, emi=ICE_CYAN * 0.55)
    elif k == "tail_mid":
        crystal_surface(s, seed=31, dark=ICE_BLUE, mid=ICE_AZURE, light=ICE_CYAN, hi=ICE_PALE, bright=1.05, facets=2, glow=0.6)
        if f in ("front", "back"):
            s.layer(star_mask(s, W / 2, H / 2, min(W, H) * 0.30, w=max(0.08, min(W, H) * 0.028), arms=6) * 0.55, ICE_PALE, emi=ICE_PALE * 0.7)
    elif k == "tail_tip":
        crystal_surface(s, seed=37, dark=ICE_AZURE, mid=ICE_CYAN, light=ICE_PALE, hi=ICE_WHITE, bright=1.12, facets=1, glow=0.8)
        seg(s, W * 0.5, H * 0.1, W * 0.5, H * 0.9, max(0.09, min(W, H) * 0.05), ICE_WHITE, emi=ICE_WHITE * 0.85)
    elif k == "shard":
        crystal_surface(s, seed=41, dark=ICE_BLUE, mid=ICE_AZURE, light=ICE_PALE, hi=ICE_WHITE, bright=1.1, facets=1, glow=0.7, longitudinal=True)
    elif k == "spark":
        crystal_surface(s, seed=47, dark=ICE_CYAN, mid=ICE_PALE, light=ICE_WHITE, hi=ICE_WHITE, bright=1.25, facets=0, glow=0.9)
        s.layer(star_mask(s, W / 2, H / 2, min(W, H) * 0.34, w=max(0.07, min(W, H) * 0.06), arms=4), ICE_WHITE, emi=ICE_WHITE * 0.95)
        border(s, ICE_AZURE, margin=0.12, width=0.07, emi=0.4)
    else:
        crystal_surface(s, seed=53)


def paint_ice_lance(s):
    k, f = s.key, s.face
    if k in ("tip_small", "tip_mid", "tip_big"):
        crystal_surface(s, seed={"tip_small": 5, "tip_mid": 7, "tip_big": 9}[k],
                        dark=ICE_BLUE, mid=ICE_AZURE, light=ICE_CYAN, hi=ICE_WHITE,
                        bright=1.16, facets=2, glow=0.75)
        # bright core glint toward the tip
        W, H = s.W, s.H
        if f in ("front", "back"):
            cx, cy = W / 2, H / 2
            s.layer(s.cov(sd_circ(s.X, s.Y, cx, cy, min(W, H) * 0.16)), ICE_WHITE, hadd=0.15, emi=ICE_WHITE * 0.85)
            s.layer(s.cov(np.abs(sd_circ(s.X, s.Y, cx, cy, min(W, H) * 0.26)) - 0.10), ICE_PALE, emi=ICE_PALE * 0.55)
        else:
            seg(s, W * 0.5, H * 0.08, W * 0.5, H * 0.92, max(0.09, min(W, H) * 0.045), ICE_WHITE, emi=ICE_WHITE * 0.6)
    elif k == "head_base":
        crystal_surface(s, seed=13, dark=ICE_DARK, mid=ICE_BLUE, light=ICE_AZURE, hi=ICE_CYAN, bright=1.05, facets=2, glow=0.6)
        if f in ("front", "back"):
            s.layer(star_mask(s, s.W / 2, s.H / 2, min(s.W, s.H) * 0.30, w=0.11, arms=6) * 0.55, ICE_PALE, emi=ICE_PALE * 0.6)
    elif k in ("shaft_a", "shaft_b", "shaft_c"):
        seed = {"shaft_a": 17, "shaft_b": 19, "shaft_c": 23}[k]
        crystal_surface(s, seed=seed, dark=ICE_DARK, mid=ICE_BLUE, light=ICE_CYAN, hi=ICE_PALE,
                        bright=1.02 if k != "shaft_c" else 0.98, facets=2, glow=0.52, longitudinal=True)
    elif k in ("tail", "tail_tip"):
        crystal_surface(s, seed=29 if k == "tail" else 31, dark=ICE_BLUE, mid=ICE_AZURE, light=ICE_CYAN, hi=ICE_WHITE,
                        bright=1.1, facets=1, glow=0.72, longitudinal=True)
        if f in ("front", "back"):
            s.layer(star_mask(s, s.W / 2, s.H / 2, min(s.W, s.H) * 0.30, w=0.09, arms=6) * 0.6, ICE_WHITE, emi=ICE_WHITE * 0.75)
    elif k == "fin":
        crystal_surface(s, seed=37, dark=ICE_AZURE, mid=ICE_CYAN, light=ICE_PALE, hi=ICE_WHITE,
                        bright=1.14, facets=2, glow=0.72)
        W, H = s.W, s.H
        if W >= H:
            seg(s, W * 0.06, H * 0.5, W * 0.94, H * 0.5, max(0.09, H * 0.10), ICE_WHITE, emi=ICE_WHITE * 0.7)
        else:
            seg(s, W * 0.5, H * 0.06, W * 0.5, H * 0.94, max(0.09, W * 0.10), ICE_WHITE, emi=ICE_WHITE * 0.7)
    elif k == "trail_shard":
        crystal_surface(s, seed=41, dark=ICE_CYAN, mid=ICE_PALE, light=ICE_WHITE, hi=ICE_WHITE,
                        bright=1.16, facets=1, glow=0.85)
    else:
        crystal_surface(s, seed=47)


# ---------------------------------------------------------------- wind blade
WIND_DARK = rgb("#042f3d")
WIND_DEEP = rgb("#075e6d")
WIND_TEAL = rgb("#0e9fa3")
WIND_TURQ = rgb("#18d6c8")
WIND_BRIGHT = rgb("#70ffec")
WIND_WHITE = rgb("#eafffb")


def wind_surface(s, seed=1, strength=1.0, bright=False):
    W, H = s.W, s.H
    n = fbm(s.X * 0.85 + seed, s.Y * 0.7, seed, 4)
    n2 = fbm(s.X * 2.1 + 3, s.Y * 1.5, seed + 5, 3)
    u, v = s.X / max(W, 0.1), s.Y / max(H, 0.1)
    if bright:
        grad = np.clip(0.34 + 0.50 * (1 - v) + 0.30 * u + 0.18 * (n - 0.5), 0, 1)
        col = L3(WIND_DEEP, WIND_TURQ, np.clip(grad * 1.5, 0, 1))
        col = L3(col, WIND_BRIGHT, np.clip((grad - 0.25) * 1.65, 0, 1))
        col = L3(col, WIND_WHITE, np.clip((grad - 0.58) * 2.1, 0, 1))
    else:
        grad = np.clip(0.16 + 0.50 * (1 - v) + 0.26 * u + 0.30 * (n - 0.5), 0, 1)
        col = L3(WIND_DARK, WIND_TEAL, np.clip(grad * 1.45, 0, 1))
        col = L3(col, WIND_TURQ, np.clip((grad - 0.34) * 1.85 * strength, 0, 1))
        col = L3(col, WIND_BRIGHT, np.clip((grad - 0.64) * 2.1 * strength, 0, 1))
        col = L3(col, WIND_WHITE, np.clip((grad - 0.84) * 2.4, 0, 1) * 0.6)
    # flowing wind lines / streaks
    axis = s.X if W >= H else s.Y
    span = max(W, H)
    warp = fbm(s.X * 0.55 + seed, s.Y * 0.55, seed + 9, 3)
    for off, width in ((0.26, 0.11), (0.50, 0.15), (0.74, 0.09)):
        line = np.abs(np.sin((axis / max(span, 0.1) * 2.4 + warp * 1.8 + off) * math.pi))
        m = (1 - sstep(0.0, width, line)) * 0.42
        col = L3(col, WIND_BRIGHT if not bright else WIND_WHITE, m)
    # darker trailing band to add form
    col = L3(col, WIND_DARK, np.clip((v - 0.72) * 1.8, 0, 1) * 0.35)
    set_tex(s, col, hgt=(n - 0.5) * 0.20 + (1 - v) * 0.10)
    s.emi = np.maximum(s.emi, (WIND_BRIGHT if bright else WIND_TURQ) * (0.22 + 0.42 * np.clip((grad - 0.45) * 1.4, 0, 1))[..., None])


def paint_wind(s):
    k, f = s.key, s.face
    if k.startswith("arc_"):
        wind_surface(s, seed=3 + (sum(ord(c) for c in k) % 17), strength=1.04)
        # subtle darker trailing side; no hard per-segment frame so the arc reads as one blade
        s.layer(s.cov(np.abs(s.Y - s.H * 0.10) - 0.07), WIND_TEAL, hadd=-0.05)
    elif k.startswith("edge_"):
        wind_surface(s, seed=17 + (sum(ord(c) for c in k) % 11), strength=1.15, bright=True)
    elif k.startswith("inner_"):
        wind_surface(s, seed=13 + (sum(ord(c) for c in k) % 11), strength=0.72)
        s.layer(s.cov(np.abs(s.Y - s.H * 0.5) - 0.09), WIND_DARK, hadd=-0.08)
    elif k in ("wisp", "wisp_side"):
        wind_surface(s, seed=23 if k == "wisp" else 29, strength=1.05, bright=True)
        border(s, WIND_TEAL, margin=0.14, width=0.07, hadd=-0.08)
    else:
        wind_surface(s, seed=31)


# ---------------------------------------------------------------- corruption orb
VOID_BLACK = rgb("#05030d")
VOID_DARK = rgb("#120827")
VOID_PURPLE = rgb("#32155f")
VOID_VIOLET = rgb("#732dd6")
VOID_BRIGHT = rgb("#ae5cff")
VOID_MAGENTA = rgb("#ff3ed6")
VOID_PINK = rgb("#ff9cf0")
VOID_PALE = rgb("#ffe4ff")


def void_obsidian(s, seed=1):
    W, H = s.W, s.H
    n = fbm(s.X * 0.75 + seed, s.Y * 0.75, seed, 4)
    n2 = fbm(s.X * 1.9 + 5, s.Y * 1.7, seed + 7, 3)
    col = L3(VOID_BLACK, VOID_DARK, np.clip(0.25 + 0.55 * n, 0, 1))
    col = L3(col, VOID_PURPLE, np.clip((n2 - 0.42) * 1.5, 0, 1) * 0.72)
    # violet cosmic veins + hot magenta cracks
    vein = 1 - sstep(0.0, 0.045, np.abs(fbm(s.X * 0.9 + seed * 2, s.Y * 0.9, seed + 13, 3) - 0.5))
    s.alb = np.clip(col * SHADE.get(s.face, 1.0), 0, 1)
    s.hgt = (n - 0.5) * 0.32
    s.layer(vein * 0.70, VOID_VIOLET, hadd=-0.10, emi=VOID_VIOLET * 0.55)
    crack = 1 - sstep(0.0, 0.03, np.abs(fbm(s.X * 1.6 + seed, s.Y * 1.1, seed + 21, 3) - 0.48))
    s.layer(crack * 0.55, VOID_MAGENTA, emi=VOID_MAGENTA * 0.55)
    speckles(s, VOID_BRIGHT, count=10, seed=seed, size=0.11, emi=0.7)
    speckles(s, VOID_PALE, count=5, seed=seed + 3, size=0.075, emi=0.9)
    border(s, VOID_PURPLE, margin=0.14, width=0.08, hadd=0.1)


def void_crystal(s, seed=1, bright=1.0):
    crystal_surface(s, seed=seed, dark=VOID_DARK, mid=VOID_PURPLE, light=VOID_VIOLET, hi=VOID_BRIGHT,
                    bright=bright, facets=2, glow=0.62)
    W, H = s.W, s.H
    # magenta fissures
    crack = 1 - sstep(0.0, 0.035, np.abs(fbm(s.X * 1.5 + seed, s.Y * 1.1, seed + 17, 3) - 0.5))
    s.layer(crack * 0.55, VOID_MAGENTA, emi=VOID_MAGENTA * 0.7)
    speckles(s, VOID_PINK, count=6, seed=seed, size=0.10, emi=0.85)


def void_eye_face(s):
    W, H = s.W, s.H
    cx, cy = W / 2, H / 2
    # Eye_Core is rotated +45 degrees around Z (diamond silhouette); counter-rotate
    # the pattern coordinates so the eye and its vertical magenta slit stay upright.
    X0, Y0 = s.X.copy(), s.Y.copy()
    dx, dy = X0 - cx, Y0 - cy
    c45 = math.sqrt(0.5)
    if s.face == "back":
        # The back face is viewed from -Z (mirrored horizontally relative to +Z).
        s.X = cx - c45 * dx + c45 * dy
        s.Y = cy + c45 * dx + c45 * dy
    else:
        s.X = cx + c45 * dx + c45 * dy
        s.Y = cy - c45 * dx + c45 * dy
    X, Y = s.X - cx, s.Y - cy
    r = np.hypot(X, Y)
    R = min(W, H) * 0.43
    n = fbm(s.X * 1.15, s.Y * 1.15, 61, 4)
    # deep-space sclera
    col = L3(VOID_BLACK, VOID_DARK, np.clip(0.25 + 0.55 * n, 0, 1))
    col = L3(col, VOID_PURPLE, np.clip(1 - r / max(R, 0.1), 0, 1) * 0.35)
    s.alb = np.clip(col * SHADE.get(s.face, 1.0), 0, 1)
    s.hgt = (n - 0.5) * 0.16
    # starfield in the corners outside the iris
    speckles(s, VOID_PALE, count=16, seed=9, size=0.10, emi=0.9)
    speckles(s, VOID_BRIGHT, count=12, seed=13, size=0.085, emi=0.75)
    # outer violet rim
    rim = s.cov(np.abs(sd_circ(s.X, s.Y, cx, cy, R)) - max(0.14, R * 0.055))
    s.layer(rim, VOID_BRIGHT, hadd=0.12, emi=VOID_BRIGHT * 0.8)
    rim2 = s.cov(np.abs(sd_circ(s.X, s.Y, cx, cy, R * 0.94)) - max(0.09, R * 0.03))
    s.layer(rim2, VOID_PALE, hadd=0.1, emi=VOID_PALE * 0.55)
    # iris: dark violet outer to bright purple fibers
    iris = s.cov(sd_circ(s.X, s.Y, cx, cy, R * 0.90))
    ang = np.arctan2(Y, X)
    fibres = 0.5 + 0.5 * np.sin(ang * 15.0 + np.sin(r * max(1.2, R * 0.26)) * 1.5)
    igrad = np.clip(0.20 + 0.50 * (r / max(R, 0.1)) + 0.30 * fibres + 0.20 * (n - 0.5), 0, 1)
    icol = L3(VOID_PURPLE, VOID_VIOLET, np.clip(igrad * 1.55, 0, 1))
    icol = L3(icol, VOID_BRIGHT, np.clip((igrad - 0.45) * 1.85, 0, 1))
    icol = L3(icol, VOID_MAGENTA, np.clip((1 - r / (R * 0.62)) * 0.9 - 0.15, 0, 1) * 0.60)
    s.layer(iris, icol, hadd=0.18, emi=VOID_VIOLET * 0.55)
    # dark limbal ring surrounding the magenta pupil
    limbal = s.cov(np.abs(sd_circ(s.X, s.Y, cx, cy, R * 0.50)) - max(0.14, R * 0.055))
    s.layer(limbal, VOID_BLACK, hadd=-0.12)
    halo = s.cov(np.abs(sd_circ(s.X, s.Y, cx, cy, R * 0.59)) - max(0.07, R * 0.028))
    s.layer(halo, VOID_BRIGHT, hadd=0.08, emi=VOID_BRIGHT * 0.6)
    # magenta pupil: vertical slit with hot pale-pink core
    pw = max(0.42, R * 0.16)
    ph = R * 0.44
    pupil = s.cov(sd_seg(s.X, s.Y, cx, cy - ph, cx, cy + ph, pw))
    pgrad = np.clip(1 - np.abs(s.X - cx) / (pw * 1.15), 0, 1)
    pcol = L3(VOID_MAGENTA, VOID_PINK, np.clip(0.25 + 0.55 * pgrad, 0, 1))
    pcol = L3(pcol, VOID_PALE, np.clip((pgrad - 0.55) * 1.8, 0, 1) * 0.85)
    s.layer(pupil, pcol, hadd=0.14, emi=VOID_MAGENTA * 0.95)
    # bright pupil core and specular marks
    core = s.cov(sd_seg(s.X, s.Y, cx, cy - ph * 0.72, cx, cy + ph * 0.72, max(0.20, pw * 0.34)))
    s.layer(core, VOID_PALE, hadd=0.12, emi=VOID_PALE * 0.95)
    hl = np.clip(1 - np.hypot(s.X - (cx - R * 0.24), s.Y - (cy - R * 0.28)) / max(0.22, R * 0.10), 0, 1)
    s.layer(sstep(0.05, 0.85, hl), VOID_PALE, emi=VOID_PALE * 0.9)
    hl2 = np.clip(1 - np.hypot(s.X - (cx + R * 0.25), s.Y - (cy + R * 0.26)) / max(0.16, R * 0.065), 0, 1)
    s.layer(sstep(0.1, 0.9, hl2), VOID_BRIGHT, emi=VOID_BRIGHT * 0.8)
    s.X, s.Y = X0, Y0
    border(s, VOID_PURPLE, margin=0.14, width=0.085, hadd=0.08)


def void_tendril(s, seed=1, bright_tip=False):
    W, H = s.W, s.H
    n = fbm(s.X * 0.75 + seed, s.Y * 0.62 + seed * 0.3, seed, 4)
    u, v = s.X / max(W, 0.1), s.Y / max(H, 0.1)
    warp = fbm(s.X * 0.55 + seed, s.Y * 0.45, seed + 5, 3)
    tongue = 0.5 + 0.5 * np.sin((s.X * 0.9 + s.Y * 0.45 + warp * 3.0) * math.pi * 1.4)
    grad = np.clip(0.18 + 0.45 * u + 0.38 * (1 - v) + 0.25 * (n - 0.5), 0, 1)
    col = L3(VOID_BLACK, VOID_DARK, np.clip(grad * 1.5, 0, 1))
    col = L3(col, VOID_PURPLE, np.clip((grad - 0.18) * 1.55, 0, 1))
    col = L3(col, VOID_VIOLET, np.clip((grad - 0.40) * 1.75 * (1.15 if bright_tip else 1.0), 0, 1))
    col = L3(col, VOID_BRIGHT, np.clip((grad - 0.62) * 1.95, 0, 1))
    col = L3(col, VOID_MAGENTA, np.clip((grad - 0.78) * 2.1 + (tongue - 0.78) * 0.9, 0, 1) * (1.05 if bright_tip else 0.72))
    col = L3(col, VOID_DARK * 0.7, np.clip((0.38 - tongue) * 1.25, 0, 1) * 0.35)
    # bright vein along the tendril
    col = L3(col, VOID_MAGENTA, s.cov(sd_seg(s.X, s.Y, W * 0.20, H * 0.60, W * 0.82, H * 0.38, max(0.08, min(W, H) * 0.035))) * 0.55)
    set_tex(s, col, hgt=(n - 0.5) * 0.22 + tongue * 0.10)
    s.emi = np.maximum(s.emi, VOID_MAGENTA * (np.clip((grad - 0.62) * 1.1, 0, 1) * 0.55 + (tongue > 0.8) * 0.12)[..., None])
    speckles(s, VOID_PALE, count=5, seed=seed, size=0.085, emi=0.85)


def paint_corruption(s):
    k, f = s.key, s.face
    if k == "eye_core":
        if f in ("front", "back"):
            void_eye_face(s)
        else:
            void_obsidian(s, seed=61)
    elif k == "lid":
        void_obsidian(s, seed=67)
        # bright violet trim along both long edges of the eyelid frame
        W, H = s.W, s.H
        for yy in (H * 0.12, H * 0.88):
            seg(s, W * 0.08, yy, W * 0.92, yy, max(0.09, H * 0.045), VOID_BRIGHT, hadd=0.12, emi=0.65)
        # magenta rune notch at the lid centre
        if f in ("front", "back", "top"):
            s.layer(s.cov(np.abs(s.X - W / 2) * 1.2 + np.abs(s.Y - H / 2) - min(W, H) * 0.28), VOID_MAGENTA, emi=VOID_MAGENTA * 0.75)
    elif k == "shard":
        void_crystal(s, seed=71, bright=1.02)
    elif k == "shard_side":
        void_crystal(s, seed=73, bright=1.08)
    elif k == "tendril":
        void_tendril(s, seed=79, bright_tip=False)
    elif k == "tendril_tip":
        void_tendril(s, seed=83, bright_tip=True)
    else:
        void_obsidian(s, seed=89)


PAINTERS = {
    "Fireball": paint_fireball,
    "Toxic_Bolt": paint_toxic,
    "Frost_Bolt": paint_frost,
    "Ice_Lance": paint_ice_lance,
    "Wind_Blade": paint_wind,
    "Corruption_Orb": paint_corruption,
}


# ===================================================================== geometry
# Each box uses native Hytale model units (32 units = 1 block), forward = -Z.
def fireball_boxes():
    return [
        ("Skull", "skull", (12, 10, 10), (0, 1.8, -0.5), None),
        ("Snout_Bridge", "snout", (7, 4.5, 8), (0, 0.6, -7.4), None),
        ("Snout_Tip", "snout_tip", (5.5, 3.6, 2.5), (0, 1.2, -10.3), None),
        ("Lower_Jaw", "jaw", (6.5, 2.2, 7.5), (0, -3.5, -7.3), (4, 0, 0)),
        ("Mouth_Glow", "mouth", (5.0, 1.0, 5.0), (0, -2.25, -8.0), None),
        ("Fang_L", "fang", (1.2, 2.4, 1.2), (-2.2, -2.35, -10.1), None),
        ("Fang_R", "fang", (1.2, 2.4, 1.2), (2.2, -2.35, -10.1), None),
        ("Brow_L", "brow", (4.2, 2.0, 4.6), (-4.4, 4.7, -4.2), (0, 0, 16)),
        ("Brow_R", "brow", (4.2, 2.0, 4.6), (4.4, 4.7, -4.2), (0, 0, -16)),
        ("Eye_L", "eye", (1.5, 2.4, 3.0), (-6.1, 2.7, -4.2), None),
        ("Eye_R", "eye", (1.5, 2.4, 3.0), (6.1, 2.7, -4.2), None),
        ("Horn_L1", "horn", (2.4, 2.4, 7.5), (-4.3, 7.0, 2.0), (-28, 0, 10)),
        ("Horn_R1", "horn", (2.4, 2.4, 7.5), (4.3, 7.0, 2.0), (-28, 0, -10)),
        ("Horn_L2", "horn_tip", (1.6, 1.6, 5.0), (-5.6, 10.3, 7.3), (-42, 0, 6)),
        ("Horn_R2", "horn_tip", (1.6, 1.6, 5.0), (5.6, 10.3, 7.3), (-42, 0, -6)),
        ("Cheek_L", "cheek", (1.8, 3.0, 5.2), (-6.7, 0.2, 1.6), (0, 22, 12)),
        ("Cheek_R", "cheek", (1.8, 3.0, 5.2), (6.7, 0.2, 1.6), (0, -22, -12)),
        ("Crest_Flame", "crest", (2.6, 5.0, 4.0), (0, 8.2, 0.8), (-18, 0, 0)),
        ("Mane_Core", "mane", (6.5, 5.5, 7.0), (0, 2.2, 6.0), None),
        ("Mane_Upper", "mane", (6.5, 5.5, 7.0), (0, 5.2, 11.0), (-12, 0, 0)),
        ("Mane_Lower", "mane_tail", (4.8, 4.2, 7.0), (0, -0.8, 11.5), (10, 0, 0)),
        ("Flame_Tail_1", "flame_tail1", (3.4, 3.4, 6.2), (-0.6, 2.3, 15.7), (-8, 8, 6)),
        ("Flame_Tail_2", "flame_tip", (2.4, 2.4, 5.2), (0.8, 3.2, 20.4), (0, -8, -10)),
        ("Flame_Wisp_L", "flame_wisp", (2.2, 2.2, 5.2), (-4.6, 0.0, 13.8), (0, -16, 0)),
        ("Flame_Wisp_R", "flame_wisp", (2.2, 2.2, 5.2), (4.6, 0.6, 13.8), (0, 16, 0)),
        ("Chin_Flame", "chin", (2.4, 2.4, 7.0), (0, -4.9, 1.2), (-10, 0, 0)),
    ]


def toxic_boxes():
    return [
        ("Stinger_Tip", "stinger_tip", (2.2, 2.2, 4.6), (0, 0, -7.6), (0, 0, 45)),
        ("Stinger_Mid", "stinger_mid", (2.8, 2.8, 4.2), (0, 0, -4.6), (0, 0, 45)),
        ("Venom_Barb_L", "barb", (1.4, 1.4, 3.0), (-2.0, -0.3, -5.4), (0, 0, 25)),
        ("Venom_Barb_R", "barb", (1.4, 1.4, 3.0), (2.0, -0.3, -5.4), (0, 0, -25)),
        ("Venom_Sac", "venom_sac", (5.0, 4.6, 4.5), (0, 0, -2.2), None),
        ("Abdomen_1", "body1", (6.0, 5.5, 5.5), (0, 0, 1.8), None),
        ("Abdomen_2", "body2", (5.4, 5.0, 5.0), (0, 0, 6.6), None),
        ("Abdomen_3", "body3", (4.4, 4.2, 4.5), (0, 0, 10.9), None),
        ("Tail_Bulb", "tail_bulb", (3.2, 3.2, 4.0), (0, 0, 14.6), None),
        ("Tail_Stinger", "tail_tip", (1.8, 1.8, 4.2), (0, 0, 18.0), (0, 0, 45)),
        ("Wing_L1", "wing", (7.2, 3.2, 0.8), (-5.9, 3.8, 2.6), (0, 20, -24)),
        ("Wing_R1", "wing", (7.2, 3.2, 0.8), (5.9, 3.8, 2.6), (0, -20, 24)),
        ("Wing_L2", "wing_small", (5.0, 2.4, 0.7), (-5.2, 2.2, 5.5), (0, 26, -32)),
        ("Wing_R2", "wing_small", (5.0, 2.4, 0.7), (5.2, 2.2, 5.5), (0, -26, 32)),
    ]


def frost_boxes():
    return [
        ("Comet_Core", "core", (13, 13, 13), (0, 0, -3.6), (0, 0, 45)),
        ("Snow_Cap", "snow_cap", (7.6, 7.6, 3.4), (0, 0, -9.2), (0, 0, 45)),
        ("Ice_Fin_Top", "fin", (4.0, 4.0, 5.8), (0, 7.4, -3.3), (0, 0, 45)),
        ("Ice_Fin_Bottom", "fin", (4.0, 4.0, 5.8), (0, -7.4, -3.3), (0, 0, 45)),
        ("Ice_Fin_L", "fin", (4.0, 4.0, 5.8), (-7.4, 0, -3.3), (0, 0, 45)),
        ("Ice_Fin_R", "fin", (4.0, 4.0, 5.8), (7.4, 0, -3.3), (0, 0, 45)),
        ("Tail_Base", "tail_base", (9.5, 9.5, 8.0), (0, 0, 4.6), (0, 0, 45)),
        ("Tail_Mid", "tail_mid", (7.0, 7.0, 8.0), (0, 0, 11.0), (0, 0, 45)),
        ("Tail_Tip", "tail_tip", (4.0, 4.0, 7.0), (0, 0, 17.8), (0, 0, 45)),
        ("Snow_Shard_L", "shard", (3.0, 3.0, 7.0), (-6.0, 2.8, 9.6), (0, 10, 45)),
        ("Snow_Shard_R", "shard", (3.0, 3.0, 7.0), (6.0, 2.8, 9.6), (0, -10, 45)),
        ("Snow_Shard_L2", "shard", (3.0, 3.0, 7.0), (-3.2, -4.2, 13.8), (0, 8, 45)),
        ("Snow_Shard_R2", "shard", (3.0, 3.0, 7.0), (3.2, -4.2, 13.8), (0, -8, 45)),
        ("Snow_Spark_1", "spark", (1.6, 1.6, 1.6), (-6.9, 4.6, 12.2), (0, 30, 45)),
        ("Snow_Spark_2", "spark", (1.6, 1.6, 1.6), (6.9, -4.4, 15.8), (0, -20, 45)),
        ("Snow_Spark_3", "spark", (1.6, 1.6, 1.6), (-4.4, -6.0, 6.2), (0, 20, 45)),
    ]


def ice_lance_boxes():
    return [
        ("Tip_1", "tip_small", (2.6, 2.6, 3.2), (0, 0, -13.0), (0, 0, 45)),
        ("Tip_2", "tip_mid", (4.6, 4.6, 3.8), (0, 0, -10.9), (0, 0, 45)),
        ("Tip_3", "tip_big", (6.8, 6.8, 4.4), (0, 0, -8.2), (0, 0, 45)),
        ("Head_Base", "head_base", (8.4, 8.4, 5.0), (0, 0, -4.8), (0, 0, 45)),
        ("Shaft_A", "shaft_a", (5.4, 5.4, 10.5), (0, 0, 3.0), (0, 0, 45)),
        ("Shaft_B", "shaft_b", (4.8, 4.8, 10.5), (0, 0, 13.0), (0, 0, 45)),
        ("Shaft_C", "shaft_c", (4.2, 4.2, 10.0), (0, 0, 21.5), (0, 0, 45)),
        ("Tail", "tail", (3.2, 3.2, 4.4), (0, 0, 26.8), (0, 0, 45)),
        ("Tail_Tip", "tail_tip", (1.8, 1.8, 2.4), (0, 0, 28.2), (0, 0, 45)),
        ("Fin_UL", "fin", (1.5, 4.8, 10.0), (-4.9, 4.9, -1.4), (0, 6, 45)),
        ("Fin_UR", "fin", (1.5, 4.8, 10.0), (4.9, 4.9, -1.4), (0, -6, -45)),
        ("Fin_LL", "fin", (1.5, 4.8, 10.0), (-4.9, -4.9, -1.4), (0, 6, 135)),
        ("Fin_LR", "fin", (1.5, 4.8, 10.0), (4.9, -4.9, -1.4), (0, -6, -135)),
        ("Trail_Shard_L", "trail_shard", (1.4, 1.4, 5.0), (-4.2, 1.2, 19.0), (0, 0, 45)),
        ("Trail_Shard_R", "trail_shard", (1.4, 1.4, 5.0), (4.2, -1.2, 21.0), (0, 0, 45)),
    ]


def wind_blade_boxes():
    boxes = []
    cy = -4.8
    R = 11.0
    angles = np.linspace(8.0, 172.0, 17)
    for i, th in enumerate(angles):
        d = abs(th - 90.0) / 82.0
        thk = round(3.4 - 2.7 * (d ** 1.15), 2)
        dep = round(3.5 - 1.6 * (d ** 1.10), 2)
        key = f"arc_{i:02d}"
        a = math.radians(th)
        x, y = R * math.cos(a), cy + R * math.sin(a)
        z = 0.5 + 4.6 * (1 - math.sin(a))
        boxes.append((f"Arc_{i + 1:02d}", key, (3.2, thk, dep), (round(x, 3), round(y, 3), round(z, 3)), (0, 0, round(th - 90.0, 2))))
    Re = 12.55
    for i, th in enumerate(angles):
        d = abs(th - 90.0) / 82.0
        key = f"edge_{i:02d}"
        size = (3.1, round(1.05 - 0.35 * d, 2), round(2.6 - 0.5 * d, 2))
        a = math.radians(th)
        x, y = Re * math.cos(a), cy + Re * math.sin(a)
        z = 0.5 + 4.6 * (1 - math.sin(a)) - 0.35
        boxes.append((f"Edge_{i + 1:02d}", key, size, (round(x, 3), round(y, 3), round(z, 3)), (0, 0, round(th - 90.0, 2))))
    Ri = 9.45
    for i, th in enumerate(np.linspace(20.0, 160.0, 15)):
        key = f"inner_{i:02d}"
        a = math.radians(th)
        x, y = Ri * math.cos(a), cy + Ri * math.sin(a)
        z = 0.5 + 4.6 * (1 - math.sin(a)) + 0.35
        boxes.append((f"Inner_{i + 1:02d}", key, (2.8, 1.45, 2.3), (round(x, 3), round(y, 3), round(z, 3)), (0, 0, round(th - 90.0, 2))))
    return boxes


def corruption_boxes():
    return [
        ("Eye_Core", "eye_core", (16, 16, 11), (0, 0, -3.0), (0, 0, 45)),
        ("Lid_UL", "lid", (8.5, 2.2, 10.5), (-5.2, 6.0, -1.8), (0, 0, 45)),
        ("Lid_UR", "lid", (8.5, 2.2, 10.5), (5.2, 6.0, -1.8), (0, 0, -45)),
        ("Lid_LL", "lid", (8.5, 2.2, 10.5), (-5.2, -6.0, -1.8), (0, 0, -45)),
        ("Lid_LR", "lid", (8.5, 2.2, 10.5), (5.2, -6.0, -1.8), (0, 0, 45)),
        ("Shard_UL", "shard", (2.8, 2.8, 6.0), (-9.6, 7.4, 1.0), (0, 18, 45)),
        ("Shard_UR", "shard", (2.8, 2.8, 6.0), (9.6, 7.4, 1.0), (0, -18, 45)),
        ("Shard_LL", "shard_side", (2.2, 2.2, 6.5), (-9.8, -7.2, 1.2), (0, 14, 45)),
        ("Shard_LR", "shard_side", (2.2, 2.2, 6.5), (9.8, -7.2, 1.2), (0, -14, 45)),
        ("Tendril_TopL", "tendril", (3.0, 3.0, 9.0), (-5.0, 8.8, 7.5), (0, 6, 45)),
        ("Tendril_TopR", "tendril", (3.0, 3.0, 9.0), (5.0, 8.8, 7.5), (0, -6, 45)),
        ("Tendril_BotL", "tendril", (3.0, 3.0, 9.0), (-5.0, -8.8, 8.5), (0, 6, 45)),
        ("Tendril_BotR", "tendril", (3.0, 3.0, 9.0), (5.0, -8.8, 8.5), (0, -6, 45)),
        ("Tendril_MidL", "tendril_tip", (2.0, 2.0, 7.0), (-8.8, 2.8, 8.0), (0, 8, 45)),
        ("Tendril_MidR", "tendril_tip", (2.0, 2.0, 7.0), (8.8, -2.8, 9.0), (0, -8, 45)),
        ("Tendril_Far_Top", "tendril_tip", (2.0, 2.0, 7.0), (0, 8.0, 17.0), (0, 0, 45)),
        ("Tendril_Far_Bot", "tendril_tip", (2.0, 2.0, 7.0), (0, -7.8, 18.0), (0, 0, 45)),
    ]


SPECS = {
    "Fireball": fireball_boxes,
    "Toxic_Bolt": toxic_boxes,
    "Frost_Bolt": frost_boxes,
    "Ice_Lance": ice_lance_boxes,
    "Wind_Blade": wind_blade_boxes,
    "Corruption_Orb": corruption_boxes,
}


# ===================================================================== model writer
class LayoutAtlas:
    """Scale-1 view so boxes are authored directly in native model units."""

    S = 1


def _num(v):
    r = round(float(v), 4)
    return int(r) if r.is_integer() else r


def make_node(nid, name, size, pos, rot, key, atlas):
    q = G.quat(*rot) if rot else (0, 0, 0, 1)
    tl = {}
    for face in FACES:
        x, y, w, h = atlas.placements[(key, face)]
        mx, my = MIRROR.get(face, (False, False))
        tl[face] = {"offset": {"x": x, "y": y}, "mirror": {"x": mx, "y": my}, "angle": 0}
    return {
        "id": str(nid),
        "name": name,
        "children": [],
        "position": {"x": _num(pos[0] * MODEL_SCALE), "y": _num(pos[1] * MODEL_SCALE), "z": _num(pos[2] * MODEL_SCALE)},
        "orientation": {
            "x": round(q[0], 5), "y": round(q[1], 5),
            "z": round(q[2], 5), "w": round(q[3], 5),
        },
        "shape": {
            "type": "box",
            "offset": {"x": 0, "y": 0, "z": 0},
            "stretch": {"x": 1, "y": 1, "z": 1},
            "settings": {"isPiece": False, "size": {
                "x": _num(size[0] * MODEL_SCALE),
                "y": _num(size[1] * MODEL_SCALE),
                "z": _num(size[2] * MODEL_SCALE),
            }},
            "textureLayout": tl,
            "unwrapMode": "custom",
            "visible": True,
            "doubleSided": False,
            "shadingMode": "fullbright",
        },
    }


def root_node(name, children):
    return {
        "id": "1",
        "name": name,
        "children": children,
        "position": {"x": 0, "y": 0, "z": 0},
        "orientation": {"x": 0, "y": 0, "z": 0, "w": 1},
        "shape": {
            "type": "none",
            "offset": {"x": 0, "y": 0, "z": 0},
            "stretch": {"x": 1, "y": 1, "z": 1},
            "settings": {"isPiece": False},
            "textureLayout": {},
            "unwrapMode": "custom",
            "visible": True,
            "doubleSided": False,
            "shadingMode": "flat",
        },
    }


def build_projectile(name):
    raw_boxes = SPECS[name]()
    # Quantize box dimensions to 0.25 native units so model*MODEL_SCALE sizes are
    # whole texture pixels (atlas.S == MODEL_SCALE == 4, 1 model unit = 1 pixel).
    boxes = [
        (bname, key, tuple(round(v * 4) / 4 for v in size), pos, rot)
        for bname, key, size, pos, rot in raw_boxes
    ]
    regions = {}
    for _, key, size, _, _ in boxes:
        if key in regions and tuple(regions[key]) != tuple(size):
            raise RuntimeError(f"{name}: region {key} has conflicting sizes {regions[key]} vs {size}")
        regions[key] = tuple(size)
    atlas = G.Atlas(ATLAS_SIZE, ATLAS_SIZE, S, regions)
    atlas.paint(PAINTERS[name])
    layout = LayoutAtlas()
    layout.placements = atlas.placements
    layout.size = atlas.size
    children = [
        make_node(i, box_name, size, pos, rot, key, layout)
        for i, (box_name, key, size, pos, rot) in enumerate(boxes, start=2)
    ]
    doc = {"nodes": [root_node(f"RuneCore_{name}", children)], "format": "blockymodel", "lod": "auto"}
    return atlas, doc, boxes


# ===================================================================== preview renderer
def quat_rotate(q, v):
    qx, qy, qz, qw = q
    vx, vy, vz = v
    # v' = v + 2 * cross(qv, cross(qv, v) + qw * v)
    cx = qy * vz - qz * vy
    cy = qz * vx - qx * vz
    cz = qx * vy - qy * vx
    tx = cx + qw * vx
    ty = cy + qw * vy
    tz = cz + qw * vz
    return (
        vx + 2.0 * (qy * tz - qz * ty),
        vy + 2.0 * (qz * tx - qx * tz),
        vz + 2.0 * (qx * ty - qy * tx),
    )


def face_geometry(face, hx, hy, hz):
    """Return (normal, TL, TR, BR, BL) in local box space (y up, +Z back)."""
    if face == "front":
        n = (0, 0, 1)
        pts = [(-hx, hy, hz), (hx, hy, hz), (hx, -hy, hz), (-hx, -hy, hz)]
    elif face == "back":
        n = (0, 0, -1)
        pts = [(hx, hy, -hz), (-hx, hy, -hz), (-hx, -hy, -hz), (hx, -hy, -hz)]
    elif face == "right":
        n = (1, 0, 0)
        pts = [(hx, hy, hz), (hx, hy, -hz), (hx, -hy, -hz), (hx, -hy, hz)]
    elif face == "left":
        n = (-1, 0, 0)
        pts = [(-hx, hy, -hz), (-hx, hy, hz), (-hx, -hy, hz), (-hx, -hy, -hz)]
    elif face == "top":
        n = (0, 1, 0)
        pts = [(-hx, hy, -hz), (hx, hy, -hz), (hx, hy, hz), (-hx, hy, hz)]
    else:  # bottom
        n = (0, -1, 0)
        pts = [(-hx, -hy, hz), (hx, -hy, hz), (hx, -hy, -hz), (-hx, -hy, -hz)]
    return n, pts


def render_preview(boxes, atlas, atlas_image, size=PREVIEW_SIZE, zoom=1.0, cam=(1.02, 0.58, -1.48)):
    ss = 2
    W = H = size * ss
    canvas = np.zeros((H, W, 4), dtype=np.uint8)
    atlas_np = np.asarray(atlas_image.convert("RGBA"), dtype=np.uint8)
    # camera basis
    cl = math.sqrt(sum(c * c for c in cam))
    c = tuple(x / cl for x in cam)
    fwd = (-c[0], -c[1], -c[2])
    up_w = (0.0, 1.0, 0.0)
    right = (fwd[1] * up_w[2] - fwd[2] * up_w[1],
             fwd[2] * up_w[0] - fwd[0] * up_w[2],
             fwd[0] * up_w[1] - fwd[1] * up_w[0])
    rl = math.sqrt(sum(x * x for x in right))
    right = tuple(x / rl for x in right)
    true_up = (right[1] * fwd[2] - right[2] * fwd[1],
               right[2] * fwd[0] - right[0] * fwd[2],
               right[0] * fwd[1] - right[1] * fwd[0])

    faces = []
    all_pts = []
    for box_name, key, size_u, pos, rot in boxes:
        q = G.quat(*rot) if rot else (0, 0, 0, 1)
        hx, hy, hz = size_u[0] / 2.0, size_u[1] / 2.0, size_u[2] / 2.0
        for face in FACES:
            n, local_pts = face_geometry(face, hx, hy, hz)
            rn = quat_rotate(q, n)
            if rn[0] * c[0] + rn[1] * c[1] + rn[2] * c[2] <= 0.02:
                continue
            world = []
            for p in local_pts:
                rp = quat_rotate(q, p)
                w = (rp[0] + pos[0], rp[1] + pos[1], rp[2] + pos[2])
                world.append(w)
                all_pts.append(w)
            center = tuple(sum(w[i] for w in world) / 4.0 for i in range(3))
            depth = sum(center[i] * fwd[i] for i in range(3))
            faces.append((depth, key, face, world))
    # fit projected bounds
    proj_all = []
    for p in all_pts:
        sx = sum(p[i] * right[i] for i in range(3))
        sy = sum(p[i] * true_up[i] for i in range(3))
        proj_all.append((sx, sy))
    minx = min(p[0] for p in proj_all)
    maxx = max(p[0] for p in proj_all)
    miny = min(p[1] for p in proj_all)
    maxy = max(p[1] for p in proj_all)
    span = max(maxx - minx, maxy - miny, 0.1)
    scale = (W * 0.78 / span) * zoom
    ox = W / 2 - (minx + maxx) / 2 * scale
    oy = H / 2 + (miny + maxy) / 2 * scale

    def project(p):
        x = sum(p[i] * right[i] for i in range(3))
        y = sum(p[i] * true_up[i] for i in range(3))
        return (ox + x * scale, oy - y * scale)

    faces.sort(key=lambda f: -f[0])
    for depth, key, face, world in faces:
        proj = [project(p) for p in world]
        x0, y0, w, h = atlas.placements[(key, face)]
        p0, p1, _, p3 = proj
        e1 = (p1[0] - p0[0], p1[1] - p0[1])
        e2 = (p3[0] - p0[0], p3[1] - p0[1])
        det = e1[0] * e2[1] - e1[1] * e2[0]
        if abs(det) < 1e-6:
            continue
        bx0 = max(0, int(math.floor(min(p[0] for p in proj))))
        bx1 = min(W - 1, int(math.ceil(max(p[0] for p in proj))))
        by0 = max(0, int(math.floor(min(p[1] for p in proj))))
        by1 = min(H - 1, int(math.ceil(max(p[1] for p in proj))))
        if bx1 < bx0 or by1 < by0:
            continue
        xs = np.arange(bx0, bx1 + 1, dtype=np.float64) + 0.5
        ys = np.arange(by0, by1 + 1, dtype=np.float64) + 0.5
        px, py = np.meshgrid(xs, ys)
        dx = px - p0[0]
        dy = py - p0[1]
        s = (dx * e2[1] - dy * e2[0]) / det
        t = (e1[0] * dy - e1[1] * dx) / det
        # super-sampled edge mask with tiny feather
        eps = 1.5 / max(W, H)
        inside = (s >= -eps) & (s <= 1 + eps) & (t >= -eps) & (t <= 1 + eps)
        if not inside.any():
            continue
        sc = np.clip(s, 0, 1)
        tc = np.clip(t, 0, 1)
        ix = np.clip((x0 + sc * (w - 0.001)).astype(np.int32), x0, x0 + w - 1)
        iy = np.clip((y0 + tc * (h - 0.001)).astype(np.int32), y0, y0 + h - 1)
        src = atlas_np[iy, ix]
        region = canvas[by0:by1 + 1, bx0:bx1 + 1]
        region[inside] = src[inside]
    img = Image.fromarray(canvas, "RGBA").resize((size, size), Image.Resampling.LANCZOS)
    return img


def build_gallery(previews):
    cell = 176
    pad = 12
    cols = 3
    rows = 2
    W = cols * cell + (cols + 1) * pad
    H = rows * cell + (rows + 1) * pad
    canvas = Image.new("RGBA", (W, H), (24, 25, 32, 255))
    for i, name in enumerate(NAMES):
        r, c = divmod(i, cols)
        x = pad + c * (cell + pad)
        y = pad + r * (cell + pad)
        cell_img = Image.new("RGBA", (cell, cell), (34, 37, 48, 255))
        draw = ImageDraw.Draw(cell_img)
        draw.rectangle((0, 0, cell - 1, cell - 1), outline=(50, 55, 70, 255), width=2)
        pv = previews[name].resize((cell - 16, cell - 16), Image.Resampling.LANCZOS)
        cell_img.alpha_composite(pv, (8, 8))
        canvas.alpha_composite(cell_img, (x, y))
    return canvas


# ===================================================================== main
def png_bytes(img):
    buf = io.BytesIO()
    img.save(buf, format="PNG")
    return buf.getvalue()


def write_or_check(path, data, check):
    if check:
        return 0 if path.exists() and path.read_bytes() == data else 1
    if not path.exists() or path.read_bytes() != data:
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(data)
        return 1
    return 0


def check_configs():
    problems = []
    for name in NAMES:
        cfg_path = RES / f"Server/ProjectileConfigs/RuneCore/RuneCore_{name}.json"
        cfg = json.loads(cfg_path.read_text())
        off = cfg.get("SpawnOffset", {})
        if off.get("Z", 0) >= 0:
            problems.append(f"{cfg_path.name}: SpawnOffset.Z must be negative (forward -Z)")
    return problems


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()
    outputs = []
    previews = {}
    for name in NAMES:
        atlas, doc, boxes = build_projectile(name)
        model_path = PROJ_DIR / f"RuneCore_{name}.blockymodel"
        texture_path = PROJ_DIR / f"RuneCore_{name}.png"
        preview_path = PREVIEW_DIR / f"RuneCore_{name}.png"
        texture_img = atlas.image()
        previews[name] = render_preview(boxes, atlas, texture_img)
        outputs.append((model_path, (json.dumps(doc, indent=2) + "\n").encode()))
        outputs.append((texture_path, png_bytes(texture_img)))
        outputs.append((preview_path, png_bytes(previews[name])))
    outputs.append((GALLERY, png_bytes(build_gallery(previews))))
    changed = sum(write_or_check(path, data, args.check) for path, data in outputs)
    if args.check:
        cfg_problems = check_configs()
        if changed or cfg_problems:
            for p in cfg_problems:
                print(p, file=sys.stderr)
            print(f"{changed}/{len(outputs)} projectile assets out of date", file=sys.stderr)
            return 1
        print(f"Projectile visual assets up to date ({len(outputs)} files).")
        return 0
    print(f"Generated {len(outputs)} projectile visual assets ({changed} updated).")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
