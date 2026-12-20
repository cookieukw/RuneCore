#!/usr/bin/env python3
"""
Generate tinted potion icons from the preserved base potion PNGs.

Inputs (read-only source art):
  Common/Icons/Items/RuneCore/Potions/Base/PotionSmall.png
  Common/Icons/Items/RuneCore/Potions/Base/PotionMedium.png

Outputs:
  PotionSmall.png  -> Common/Icons/Items/RuneCore/Potions/Throwable/Weapon_Bomb_Potion_{name}.png
  PotionMedium.png -> Common/Icons/Items/RuneCore/Potions/Drinkable/Potion_Drinkable_{name}.png

Usage:
  python3 scripts/generate_potion_icons.py
  python3 scripts/generate_potion_icons.py --check
"""

import argparse
import io
import os

import numpy as np
from PIL import Image

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
ICONS_ROOT = os.path.join(BASE_DIR, "../src/main/resources/Common/Icons/Items/RuneCore/Potions")
BASE_ICONS_DIR = os.path.join(ICONS_ROOT, "Base")
THROWABLE_DIR = os.path.join(ICONS_ROOT, "Throwable")
DRINKABLE_DIR = os.path.join(ICONS_ROOT, "Drinkable")
SMALL_ICON = os.path.join(BASE_ICONS_DIR, "PotionSmall.png")
MEDIUM_ICON = os.path.join(BASE_ICONS_DIR, "PotionMedium.png")

POTION_COLORS = {
    "Bleeding":        (204, 34,  34),
    "Blindness":       (26,  26,  46),
    "Burn":            (255, 102, 0),
    "Decay":           (74,  55,  40),
    "Fire_Resistance": (232, 93,  4),
    "Frozen":          (136, 221, 255),
    "Glowing":         (255, 255, 170),
    "Haste":           (255, 170, 0),
    "High_Jump":       (102, 255, 102),
    "Instant_Damage":  (102, 0,   102),
    "Instant_Health":  (255, 51,  51),
    "Invisibility":    (204, 204, 238),
    "Jump_Boost":      (34,  204, 85),
    "Levitation":      (187, 136, 255),
    "Mining_Fatigue":  (139, 105, 20),
    "Nausea":          (153, 255, 51),
    "Night_Vision":    (0,   170, 204),
    "Poison":          (51,  170, 51),
    "Regeneration":    (255, 102, 170),
    "Resistance":      (136, 136, 170),
    "Slow_Falling":    (170, 221, 255),
    "Slowness":        (51,  68,  136),
    "Speed":           (51,  153, 255),
    "Strength":        (170, 0,   0),
    "Water_Breathing": (34,  170, 170),
    "Weakness":        (136, 136, 51),
}


def tint_potion(source_img, color):
    img = source_img.copy().convert("RGBA")
    pixels = np.array(img, dtype=np.float32)

    r, g, b, a = pixels[:,:,0], pixels[:,:,1], pixels[:,:,2], pixels[:,:,3]
    luminance = 0.299 * r + 0.587 * g + 0.114 * b

    is_visible = a > 10
    max_c = np.maximum(np.maximum(r, g), b)
    min_c = np.minimum(np.minimum(r, g), b)
    chroma = max_c - min_c
    is_saturated = (chroma > 30) & is_visible

    is_gray = (~is_saturated) & is_visible
    is_dark_gray = is_gray & (luminance < 80)
    mask = is_saturated & ~is_dark_gray

    tr, tg, tb = color
    for ch_idx, tint_val in enumerate([tr, tg, tb]):
        channel = pixels[:,:,ch_idx]
        tinted = np.clip((luminance / 255.0) * tint_val * 1.1, 0, 255)
        channel[mask] = tinted[mask]

    return Image.fromarray(pixels.astype(np.uint8), "RGBA")


def png_bytes(img):
    buf = io.BytesIO()
    img.save(buf, format="PNG")
    return buf.getvalue()


def generate_set(source_path, prefix, output_dir, label, check):
    if not os.path.exists(source_path):
        print(f"  SKIP {label}: {source_path} not found")
        return 0, 0

    source = Image.open(source_path).convert("RGBA")
    print(f"\n{label}: {os.path.basename(source_path)} ({source.size[0]}x{source.size[1]})")

    count = 0
    changed = 0
    for name, color in POTION_COLORS.items():
        output_path = os.path.join(output_dir, f"{prefix}{name}.png")
        data = png_bytes(tint_potion(source, color))
        if check:
            ok = os.path.exists(output_path) and open(output_path, "rb").read() == data
            if not ok:
                print(f"  DRIFT {prefix}{name}.png")
                changed += 1
        else:
            if not (os.path.exists(output_path) and open(output_path, "rb").read() == data):
                os.makedirs(output_dir, exist_ok=True)
                with open(output_path, "wb") as f:
                    f.write(data)
                changed += 1
            print(f"  {prefix}{name}.png  {color}")
        count += 1
    return count, changed


def main():
    parser = argparse.ArgumentParser(description="Generate tinted potion icons from the base potion art.")
    parser.add_argument("--check", action="store_true",
                        help="verify generated potion icons match the files on disk")
    args = parser.parse_args()
    total = 0
    changed = 0
    count, c = generate_set(SMALL_ICON, "Weapon_Bomb_Potion_", THROWABLE_DIR, "Throwable (small)", args.check)
    total += count; changed += c
    count, c = generate_set(MEDIUM_ICON, "Potion_Drinkable_", DRINKABLE_DIR, "Drinkable (medium)", args.check)
    total += count; changed += c
    if args.check:
        if changed:
            print(f"\n{changed}/{total} potion icons out of date", file=sys.stderr)
            return 1
        print(f"\nPotion icons up to date ({total} files).")
        return 0
    print(f"\nDone! Generated {total} icons total ({changed} updated).")
    return 0


if __name__ == "__main__":
    import sys
    raise SystemExit(main())
