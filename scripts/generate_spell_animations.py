#!/usr/bin/env python3
"""Generate the 25 unique first-person RuneCore spellcast animations.

Outputs:
  Common/Characters/Animations/RuneCore/FirstPerson/<spell>_FPS.blockyanim
  Server/Item/Animations/RuneCore_SpellFirstPerson.json
  Server/Item/RootInteractions/RuneCore/Anims/Root_RuneCore_SpellAnim_<spell>.json

The first-person skeleton uses the same player arm bones as the stock spellbook/item
animations. Base arm poses are taken from Hytale 0.9.0-pre.2's stock
Cast_Push_FPS/Idle_FPS assets; each spell starts and ends at that neutral pose so the
animation blends back into the held item's normal first-person state.
"""
from __future__ import annotations

import json
import math
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RESOURCES = ROOT / "src/main/resources"
ANIM_DIR = RESOURCES / "Common/Characters/Animations/RuneCore/FirstPerson"
ANIM_SET = RESOURCES / "Server/Item/Animations/RuneCore_SpellFirstPerson.json"
ROOT_DIR = RESOURCES / "Server/Item/RootInteractions/RuneCore/Anims"
ANIM_SET_ID = "RuneCore_SpellFirstPerson"
ROOT_PREFIX = "Root_RuneCore_SpellAnim_"
# Third-person casts keep Hytale's stock spellbook push animation. Without an explicit
# ThirdPerson entry the client warns "Missing third person animation for item" and the
# caster's third-person model can be left without a valid cast animation.
THIRD_PERSON = "Characters/Animations/Items/Dual_Handed/Spellbook/Attacks/Cast_Push_Charged/Cast_Push_Charged.blockyanim"
THIRD_PERSON_MOVING = "Characters/Animations/Items/Dual_Handed/Spellbook/Attacks/Cast_Push_Charged/Cast_Push_Charged_Moving.blockyanim"


def pascal_spell(spell: str) -> str:
    return "_".join(part[:1].upper() + part[1:] for part in spell.split("_"))

# Neutral two-hand first-person pose from stock Cast_Push_FPS/Item Idle_FPS.
R_POS = (-46.0, -33.0, 64.0)
L_POS = (46.0, -33.0, 64.0)
R_ARM = (-0.4787, 0.1033, -0.0309, 0.8714)
L_ARM = (0.0, 0.0, 0.0, 1.0)
R_FOREARM = (-0.2412, 0.0, 0.0, 0.9705)
L_FOREARM = (0.0, 0.0, 0.0, 1.0)
R_HAND = (0.0898, -0.0737, 0.0183, 0.9931)
L_HAND = (0.0, 0.0, 0.0, 1.0)


def turn(q, axis, deg):
    """Multiply a normalized quaternion by a local-axis rotation."""
    if abs(deg) < 1e-9:
        return q
    x, y, z, w = q
    s, c = math.sin(math.radians(deg) / 2.0), math.cos(math.radians(deg) / 2.0)
    a, b, d = [s if i == axis else 0.0 for i in range(3)]
    v = (
        w * a + x * c + y * d - z * b,
        w * b - x * c + y * c + z * a,
        w * d + x * b - y * a + z * c,
        w * c - x * a - y * b - z * d,
    )
    n = math.sqrt(sum(x * x for x in v))
    return tuple(round(x / n, 7) for x in v)


def q(v):
    n = math.sqrt(sum(x * x for x in v))
    if n < 1e-9:
        raise ValueError("zero quaternion")
    return dict(zip("xyzw", [round(x / n, 7) for x in v]))


def add(a, b):
    return tuple(x + y for x, y in zip(a, b))


def key(t, dx, dy, dz, rx, ry, rz, elbow, wx, wy, wz):
    return (t, (dx, dy, dz), (rx, ry, rz), elbow, (wx, wy, wz))


def K(t, dx=0, dy=0, dz=0, rx=0, ry=0, rz=0, elbow=0, wx=0, wy=0, wz=0):
    return key(t, dx, dy, dz, rx, ry, rz, elbow, wx, wy, wz)


BASE = K(0)
# Every gesture uses all four limbs. Keys are (time, pos offset, arm rotation, elbow bend,
# wrist rotation). The time of the final key is filled from duration when omitted below.
GESTURES = {
    "fireball": (42,
        [K(0), K(9, 7, 4, -8, -22, -8, -12, 16, -10, -8, 18), K(17, -8, 2, 13, 26, 8, 18, -8, 18, 8, -22),
         K(27, -6, -4, 14, 14, 4, 16, 0, 8, 4, -10), BASE],
        [K(0), K(9, -7, 1, 5, 4, 8, 8, 8, 3, 8, -6), K(17, 8, 0, -3, -4, -8, -8, -8, -3, -8, 6),
         K(27, 5, -2, 1, 0, 0, 0, 0, 0, 0, 0), BASE]),
    "toxic_bolt": (34,
        [K(0), K(7, 9, 3, -4, 6, 24, -16, 16, 10, 28, -8), K(13, -9, 1, 11, 0, -26, 22, -10, -16, -30, 12),
         K(20, -3, -6, 12, 6, -8, 15, 3, -6, -8, 8), BASE],
        [K(0), K(7, -4, 1, 4, 0, -8, -7, 7, 0, -10, 6), K(13, 5, 0, -3, 0, 8, 7, -7, 0, 10, -6),
         K(20, 3, -2, 0, 0, 0, 0, 0, 0, 0, 0), BASE]),
    "frost_bolt": (38,
        [K(0), K(10, 11, 4, -7, -12, 8, -6, 19, 0, 8, -8), K(16, -3, 2, 14, 20, -4, 5, -11, 0, -6, 14),
         K(25, -1, 1, 12, 13, 0, 2, -5, 0, -3, 8), BASE],
        [K(0), K(10, -11, 4, -7, -8, -8, 6, 16, 0, -8, 8), K(16, 3, 2, 14, 20, 4, -5, -11, 0, 6, -14),
         K(25, 1, 1, 12, 13, 0, -2, -5, 0, 3, -8), BASE]),
    "mend": (48,
        [K(0), K(12, 10, 13, 2, -13, 5, -5, 18, 0, 6, 10), K(24, 13, 6, -3, 11, 3, -2, 24, 0, 12, 18),
         K(35, 8, 9, 0, -5, 2, -4, 17, 0, 5, 8), BASE],
        [K(0), K(12, -12, 13, 2, -10, -5, 5, 18, 0, -10, -10), K(24, -15, 6, -3, 12, -3, 2, 24, 0, -14, -18),
         K(35, -10, 9, 0, -4, -2, 4, 17, 0, -5, -8), BASE]),
    "entangling_roots": (46,
        [K(0), K(10, -4, 19, -4, -16, 5, -8, 10, 0, 0, 15), K(21, 15, -18, 7, 35, -6, 18, -12, 0, 18, -18),
         K(29, 13, -21, 8, 28, -8, 22, -8, 0, 28, -22), K(37, 4, -4, 2, 8, 0, 5, 0, 0, 8, -5), BASE],
        [K(0), K(10, 4, 19, -4, -16, -5, 8, 10, 0, 0, -15), K(21, -15, -18, 7, 35, 6, -18, -12, 0, -18, 18),
         K(29, -13, -21, 8, 28, 8, -22, -8, 0, -28, 22), K(37, -4, -4, 2, 8, 0, -5, 0, 0, -8, 5), BASE]),
    "toxic_spores": (46,
        [K(0), K(11, 8, -13, -2, 20, 5, 10, 14, 0, 16, 10), K(22, -15, 19, 6, -24, -8, 15, -7, 0, -10, -24),
         K(32, -12, 16, 5, -17, -5, 12, -14, 0, 12, 22), BASE],
        [K(0), K(11, -8, -13, -2, 20, -5, -10, 14, 0, -16, -10), K(22, 15, 19, 6, -24, 8, -15, -7, 0, 10, 24),
         K(32, 12, 16, 5, -17, 5, -12, -14, 0, -12, -22), BASE]),
    "lightning_shock": (34,
        [K(0), K(6, 5, -8, -3, 14, 0, 0, 8, 0, 6, 4), K(12, 8, 30, -2, -34, 5, -12, 12, 0, -10, -8),
         K(19, 7, 29, -2, -32, 4, -10, 11, 0, -8, -7), K(26, 3, 8, 0, -8, 0, -2, 3, 0, 0, -1), BASE],
        [K(0), K(6, -4, -4, 5, -8, 0, 0, 8, 0, 0, 8), K(12, -8, -2, 4, 10, 4, 4, 7, 0, 0, -10),
         K(19, -7, -2, 4, 9, 4, 4, 7, 0, 0, -9), K(26, -3, 0, 1, 2, 1, 2, 2, 0, 0, -2), BASE]),
    "ice_lance": (40,
        [K(0), K(10, 11, 4, -14, -10, -15, -8, 36, 0, -16, -10), K(17, 4, 2, 17, 20, 12, 10, -8, 0, 20, 22),
         K(27, 2, 1, 15, 15, 8, 6, -4, 0, 13, 15), BASE],
        [K(0), K(10, -12, 3, 8, 5, -10, -4, 5, 0, 8, 8), K(17, 10, 2, -5, -3, 8, 5, 12, 0, 12, -14),
         K(27, 7, 1, -3, -2, 6, 4, 8, 0, 8, -10), BASE]),
    "wind_blade": (38,
        [K(0), K(8, 16, 4, -4, 5, 30, -22, 14, 0, 10, 8), K(15, -18, 0, 11, 0, -36, 34, 8, 0, -20, 26),
         K(23, -14, -2, 8, 0, -24, 22, 11, 0, -8, 12), BASE],
        [K(0), K(8, -10, 2, 0, 0, -22, 16, 10, 0, -8, -6), K(15, 12, -2, 6, 0, 22, -20, 12, 0, 14, -22),
         K(23, 8, -1, 4, 0, 14, -12, 7, 0, 6, -10), BASE]),
    "corruption_orb": (50,
        [K(0), K(12, 12, -8, 5, 8, 8, -18, 20, 0, 22, 12), K(24, 10, 7, 7, 0, -4, 25, 24, 0, 34, 4),
         K(34, -2, 4, 15, -10, -4, 8, 0, 0, 8, 18), K(42, 4, 2, 6, -3, 0, 2, 5, 0, 2, 5), BASE],
        [K(0), K(12, -12, -8, 5, 8, -8, 18, 20, 0, -22, -12), K(24, -10, 7, 7, 0, 4, -25, 24, 0, -34, -4),
         K(34, 2, 4, 15, -10, 4, -8, 0, 0, -8, -18), K(42, -4, 2, 6, -3, 0, -2, 5, 0, -2, -5), BASE]),
    "healing_aura": (54,
        [K(0), K(14, 6, 17, 3, -14, 5, -8, 14, 0, 8, 6), K(27, -14, 23, 2, -6, 0, 16, -8, 0, 4, 14),
         K(39, -10, 20, 1, 2, 0, 10, -4, 0, 2, 10), BASE],
        [K(0), K(14, -6, 17, 3, -14, -5, 8, 14, 0, -8, -6), K(27, 14, 23, 2, -6, 0, -16, -8, 0, -4, -14),
         K(39, 10, 20, 1, 2, 0, -10, -4, 0, -2, -10), BASE]),
    "vulnerable_mark": (44,
        [K(0), K(8, 8, 11, 5, 0, 18, 8, 15, 0, 7, 6), K(14, -8, 8, 6, 0, -24, 16, 12, 0, -16, -8),
         K(20, 10, 4, 7, 0, 28, -16, 10, 0, 20, 10), K(27, 8, 2, 15, 24, 6, 4, -8, 0, 12, 18),
         K(35, 4, 1, 9, 12, 3, 2, 2, 0, 6, 10), BASE],
        [K(0), K(8, -5, 4, 5, 0, -4, 0, 10, 0, 0, 4), K(14, -5, 3, 5, 0, -4, 0, 10, 0, 0, 4),
         K(27, -8, 2, 6, 14, 0, -4, 8, 0, 5, 6), K(35, -4, 1, 3, 6, 0, -2, 3, 0, 2, 3), BASE]),
    "healing_totem": (46,
        [K(0), K(10, 5, 20, -2, -14, 2, -6, 10, 0, 6, 5), K(21, 10, -18, 6, 26, 0, 10, 18, 0, 14, 14),
         K(30, 12, -16, 7, 22, 0, 16, 20, 0, 22, 18), K(38, 6, -6, 3, 10, 0, 7, 8, 0, 10, 8), BASE],
        [K(0), K(10, -5, 20, -2, -14, -2, 6, 10, 0, -6, -5), K(21, -10, -18, 6, 26, 0, -10, 18, 0, -14, -14),
         K(30, -12, -16, 7, 22, 0, -16, 20, 0, -22, -18), K(38, -6, -6, 3, 10, 0, -7, 8, 0, -10, -8), BASE]),
    "slowness_totem": (48,
        [K(0), K(10, 3, 21, -4, -10, 8, -5, 9, 0, 8, 6), K(22, -10, -15, 6, 30, 6, 10, 16, 0, 18, 16),
         K(34, -12, -17, 7, 25, 4, 12, 20, 0, 24, 20), K(41, -6, -7, 3, 12, 2, 6, 9, 0, 12, 10), BASE],
        [K(0), K(10, -3, 21, -4, -10, -8, 5, 9, 0, -8, -6), K(22, 10, -15, 6, 30, -6, -10, 16, 0, -18, -16),
         K(34, 12, -17, 7, 25, -4, -12, 20, 0, -24, -20), K(41, 6, -7, 3, 12, -2, -6, 9, 0, -12, -10), BASE]),
    "chain_lightning": (42,
        [K(0), K(6, 8, 16, 3, -8, 25, -8, 14, 0, 12, 10), K(12, -13, 10, 7, 4, -36, 16, -6, 0, -20, 22),
         K(19, 11, 8, 8, -2, 38, -16, 10, 0, 24, -22), K(27, 5, 5, 15, 20, 12, 4, -10, 0, 12, 20),
         K(35, 2, 3, 8, 9, 5, 2, 2, 0, 6, 10), BASE],
        [K(0), K(6, -5, -5, 4, 0, 5, 0, 8, 0, 0, -7), K(12, 7, 4, 6, 0, 18, -7, 14, 0, 0, 15),
         K(19, -9, 3, 6, 0, -20, 7, 14, 0, 0, -15), K(27, -4, 2, 5, 9, -5, 2, 8, 0, 0, -8), BASE]),
    "frost_nova": (42,
        [K(0), K(8, 12, 8, -2, -10, 4, -8, 16, 0, 8, 6), K(16, -20, 6, 6, 0, -8, 22, -8, 0, -16, -18),
         K(26, -16, 5, 5, 0, -5, 17, -2, 0, -8, -12), BASE],
        [K(0), K(8, -12, 8, -2, -10, -4, 8, 16, 0, -8, -6), K(16, 20, 6, 6, 0, 8, -22, -8, 0, 16, 18),
         K(26, 16, 5, 5, 0, 5, -17, -2, 0, 8, 12), BASE]),
    "purify": (48,
        [K(0), K(10, 17, 12, 2, 0, 8, -18, 20, 0, 8, 8), K(22, -9, -14, 8, 15, -8, 16, 10, 0, 18, -10),
         K(32, -16, -12, 7, 8, -12, 22, 6, 0, 24, -16), K(41, -6, -4, 2, 2, -3, 7, 2, 0, 8, -6), BASE],
        [K(0), K(10, -17, 12, 2, 0, -8, 18, 20, 0, -8, -8), K(22, 9, -14, 8, 15, 8, -16, 10, 0, -18, 10),
         K(32, 16, -12, 7, 8, 12, -22, 6, 0, -24, 16), K(41, 6, -4, 2, 2, 3, -7, 2, 0, -8, 6), BASE]),
    "tornado": (52,
        [K(0), K(12, 8, -10, 4, 0, 5, 24, 12, 0, 6, 16), K(22, -8, 16, 6, 0, 20, -20, 8, 0, -12, -18),
         K(32, 9, 14, 6, 0, -20, 22, 14, 0, 12, 18), K(42, 4, 10, 3, 0, 0, 8, 8, 0, 4, 6), BASE],
        [K(0), K(12, -8, -8, 4, 0, -5, -24, 12, 0, -6, -16), K(22, 8, 14, 6, 0, -20, 20, 8, 0, 12, 18),
         K(32, -9, 16, 6, 0, 20, -22, 14, 0, -12, -18), K(42, -4, 10, 3, 0, 0, -8, 8, 0, -4, -6), BASE]),
    "blizzard": (54,
        [K(0), K(12, 8, 26, -4, -20, 5, -8, 14, 0, 8, 6), K(24, -10, 2, 15, 20, -5, 8, 6, 0, 16, 18),
         K(36, 6, 4, 13, 8, 0, 15, -2, 0, 8, 12), K(46, 2, 4, 5, 4, 0, 5, 2, 0, 3, 6), BASE],
        [K(0), K(12, -8, 26, -4, -20, -5, 8, 14, 0, -8, -6), K(24, 10, 2, 15, 20, 5, -8, 6, 0, -16, -18),
         K(36, -6, 4, 13, 8, 0, -15, -2, 0, -8, -12), K(46, -2, 4, 5, 4, 0, -5, 2, 0, -3, -6), BASE]),
    "thorns": (40,
        [K(0), K(8, 18, 6, 8, 5, 10, -20, 26, 0, 8, 10), K(14, 16, 8, 7, 0, 5, -18, 30, 0, 12, 16),
         K(20, -18, 4, 2, 0, -15, 27, -10, 0, 16, 28), K(28, -13, 3, 2, 0, -10, 17, -4, 0, 7, 15), BASE],
        [K(0), K(8, -18, 6, 8, 5, -10, 20, 26, 0, -8, -10), K(14, -16, 8, 7, 0, -5, 18, 30, 0, -12, -16),
         K(20, 18, 4, 2, 0, 15, -27, -10, 0, -16, -28), K(28, 13, 3, 2, 0, 10, -17, -4, 0, -7, -15), BASE]),
    "vine_prison": (48,
        [K(0), K(10, 10, 12, 4, 0, 15, 9, 14, 0, 8, 10), K(20, 18, 14, 6, 0, 0, 18, 24, 0, 20, 24),
         K(29, 14, 8, 6, 0, -4, 12, 28, 0, 32, 30), K(37, -3, 4, 6, 0, -3, 4, 4, 0, 8, 8), BASE],
        [K(0), K(10, -10, 12, 4, 0, -15, -9, 14, 0, -8, -10), K(20, -18, 14, 6, 0, 0, -18, 24, 0, -20, -24),
         K(29, -14, 8, 6, 0, 4, -12, 28, 0, -32, -30), K(37, 3, 4, 6, 0, 3, -4, 4, 0, -8, -8), BASE]),
    "fire_trap": (46,
        [K(0), K(8, 4, -14, 6, 22, 4, 5, 14, 0, 10, 8), K(14, 3, -20, 8, 34, 3, 8, 22, 0, 18, 12),
         K(20, 4, -17, 7, 28, 2, 6, 18, 0, 14, 10), K(27, -11, 12, 4, -20, -6, 20, 10, 0, -8, 24),
         K(36, -5, 7, 2, -8, -2, 9, 5, 0, -2, 10), BASE],
        [K(0), K(8, -4, -13, 6, 22, -4, -5, 14, 0, -10, -8), K(14, -4, -15, 6, 24, -3, -5, 16, 0, -10, -8),
         K(27, 8, 5, 3, -4, 4, -8, 8, 0, 6, -8), K(36, 4, 3, 2, -2, 2, -4, 4, 0, 2, -4), BASE]),
    "flamethrower": (56,
        [K(0), K(10, 8, 5, 14, 14, -8, 12, 14, 0, 6, 16), K(22, -6, 6, 15, 12, 16, -10, 15, 0, 12, -20),
         K(34, 14, 4, 14, 14, -24, 18, 13, 0, -8, 22), K(45, 3, 4, 14, 12, -4, 3, 14, 0, 4, 6), BASE],
        [K(0), K(10, -14, 3, 10, 8, -22, 3, 22, 0, 8, -12), K(22, -8, 4, 10, 8, -12, 2, 20, 0, 6, -8),
         K(34, -16, 2, 10, 8, -26, 4, 22, 0, 8, -12), K(45, -10, 2, 8, 6, -15, 2, 16, 0, 4, -6), BASE]),
    "summon": (54,
        [K(0), K(12, 6, 12, 4, 0, 6, 28, 14, 0, 10, 14), K(24, -7, 14, 6, 0, -10, -24, 12, 0, -10, -12),
         K(35, -13, -4, 8, 20, 5, 28, 4, 0, 16, 30), K(45, -7, -4, 5, 10, 2, 12, 2, 0, 8, 12), BASE],
        [K(0), K(12, -6, 8, 4, 0, -6, -28, 12, 0, -10, -14), K(24, 7, 12, 6, 0, 10, 24, 14, 0, 10, 12),
         K(35, 13, -4, 8, 20, -5, -28, 4, 0, -16, -30), K(45, 7, -4, 5, 10, -2, -12, 2, 0, -8, -12), BASE]),
    "void_portal": (52,
        [K(0), K(10, 8, 22, 5, -24, 10, -4, 14, 0, 8, 6), K(20, 6, -16, 10, 30, 2, 6, 20, 0, 12, 14),
         K(30, -16, 2, 8, 4, -8, 20, 10, 0, -8, 26), K(40, -18, 1, 6, 0, -6, 16, 6, 0, -4, 18), BASE],
        [K(0), K(10, -6, -6, 4, 0, -4, -4, 10, 0, -4, -6), K(20, 4, -10, 6, 7, 4, 5, 14, 0, 8, 10),
         K(30, 17, 2, 8, 4, 8, -20, 10, 0, 8, -26), K(40, 16, 1, 6, 0, 6, -16, 6, 0, 4, -18), BASE]),
}


def make_track(base_quat, keys, base_pos, kind):
    orient = []
    pos = []
    for t, delta, rot, elbow, wrist in keys:
        qq = base_quat
        if kind == "arm":
            qq = turn(turn(turn(qq, 0, rot[0]), 1, rot[1]), 2, rot[2])
        elif kind == "forearm":
            if elbow:
                qq = turn(qq, 0, -elbow)
        elif kind == "hand":
            if wrist:
                qq = turn(turn(turn(qq, 0, wrist[0]), 1, wrist[1]), 2, wrist[2])
        orient.append({"time": t, "delta": q(qq), "interpolationType": "smooth"})
        if kind == "arm":
            p = add(base_pos, delta)
            pos.append({"time": t, "delta": {"x": round(p[0], 4), "y": round(p[1], 4), "z": round(p[2], 4)}, "interpolationType": "smooth"})
    return {
        "position": pos,
        "orientation": orient,
        "shapeStretch": [], "shapeVisible": [], "shapeUvOffset": []
    }


def build_animation(spell, duration, rkeys, lkeys):
    # Ensure keys end at duration if authored last key isn't at duration.
    def fix(keys):
        out = list(keys)
        if out[-1] == BASE:
            out[-1] = (duration,) + BASE[1:]
        if out[-1][0] != duration:
            last = out[-1]
            out.append((duration,) + last[1:])
        return out
    rkeys = fix(rkeys)
    lkeys = fix(lkeys)
    return {
        "duration": duration,
        "holdLastKeyframe": False,
        "formatVersion": 1,
        "nodeAnimations": {
            "R-Arm": make_track(R_ARM, rkeys, R_POS, "arm"),
            "L-Arm": make_track(L_ARM, lkeys, L_POS, "arm"),
            "R-Forearm": make_track(R_FOREARM, rkeys, (0, 0, 0), "forearm"),
            "L-Forearm": make_track(L_FOREARM, lkeys, (0, 0, 0), "forearm"),
            "R-Hand": make_track(R_HAND, rkeys, (0, 0, 0), "hand"),
            "L-Hand": make_track(L_HAND, lkeys, (0, 0, 0), "hand"),
        }
    }


def main():
    ANIM_DIR.mkdir(parents=True, exist_ok=True)
    ROOT_DIR.mkdir(parents=True, exist_ok=True)
    # Remove stale generated files but leave hand-authored resources untouched.
    for old in ANIM_DIR.glob("*_FPS.blockyanim"):
        old.unlink()
    for old in ROOT_DIR.glob(f"{ROOT_PREFIX}*.json"):
        old.unlink()

    animations = {}
    for spell, (duration, rkeys, lkeys) in GESTURES.items():
        anim = build_animation(spell, duration, rkeys, lkeys)
        rel = f"Characters/Animations/RuneCore/FirstPerson/{spell}_FPS.blockyanim"
        anim_path = RESOURCES / "Common" / rel
        anim_path.parent.mkdir(parents=True, exist_ok=True)
        anim_path.write_text(json.dumps(anim, indent=2) + "\n", encoding="utf-8")
        animations[spell] = {
            "FirstPerson": rel,
            "ThirdPerson": THIRD_PERSON,
            "ThirdPersonMoving": THIRD_PERSON_MOVING,
            "Speed": 1.0,
            "BlendingDuration": 0.08,
            "Looping": False
        }
        root = {
            "RequireNewClick": False,
            "Cooldown": {"Cooldown": 0.0, "SkipCooldownReset": True},
            "Interactions": [
                {
                    "Type": "Simple",
                    "RunTime": round(duration / 60.0, 4),
                    "Effects": {
                        "ItemPlayerAnimationsId": ANIM_SET_ID,
                        "ItemAnimationId": spell,
                        "ClearAnimationOnFinish": False
                    }
                }
            ]
        }
        (ROOT_DIR / f"{ROOT_PREFIX}{pascal_spell(spell)}.json").write_text(json.dumps(root, indent=2) + "\n", encoding="utf-8")

    ANIM_SET.parent.mkdir(parents=True, exist_ok=True)
    ANIM_SET.write_text(json.dumps({
        "Parent": "Item",
        "Animations": animations
    }, indent=2) + "\n", encoding="utf-8")

    # Basic invariant checks, also useful outside the game.
    assert len(GESTURES) == 25, f"expected 25 spells, got {len(GESTURES)}"
    assert len(animations) == 25
    assert len({(v[0], tuple(v[1]), tuple(v[2])) for v in GESTURES.values()}) == 25
    print(f"Generated {len(GESTURES)} first-person spell animations, {ANIM_SET_ID} and {len(GESTURES)} root interactions.")


if __name__ == "__main__":
    main()
