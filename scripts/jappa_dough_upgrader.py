#!/usr/bin/env python3
"""
JAPPA Sheet / Plate Texture Auto-Upgrader (Dough, Cut Pastry Sheets & Iron Plate)
---------------------------------------------------------------------------------
Upgrades 16x16 sheet/plate textures to crisp JAPPA style:
  - Rolled dough sheets (plate_dough*, plate_ginger) -> soft warm-to-cool dough template
  - Cut pastry sheets (plate_pastry, plate_pastry_raw) -> compact rectangular pastry template
  - Iron plate (plate_iron) -> hard-beveled metallic iron sheet matching vanilla MC 1.14+ iron

Usage:
    python3 scripts/jappa_dough_upgrader.py <input_png_or_dir> <output_png_or_dir>
"""

import colorsys
import os
import sys
from PIL import Image

DOUGH_TEMPLATE = [
    "................",
    "................",
    "....ooo.........",
    "....oHloooo.....",
    "....oHhllbloooo.",
    "...oHhlllbblllo.",
    "...oHllbbbbllbo.",
    "...oHllbbbbbmO..",
    "...olllbbbbbmO..",
    "..oHllbbbbbbmO..",
    "..oHllbbbbbmmO..",
    "..ollbbbbbmmO...",
    "..OOOlbbbbmmO...",
    ".....OOOObbmO...",
    ".........OOO....",
    "................",
]

PASTRY_SHEET_TEMPLATE = [
    "................",
    "................",
    "................",
    "......oooooo....",
    ".....oHhhlllo...",
    ".....oHllbbblO..",
    "....oHllbbbbO...",
    "....oHllbbbmO...",
    "....ollbbbbmO...",
    "....ollbbbmmO...",
    "...oHllbbmmO....",
    "...ollbbbmmO....",
    "....OOOOOO......",
    "................",
    "................",
    "................",
]

IRON_PAL = {
    '0': (0x2b, 0x2d, 0x33, 255),  # deep shadow metal outline (bottom-right)
    '1': (0x47, 0x4a, 0x52, 255),  # lit metal outline (top-left)
    '2': (0x5d, 0x60, 0x68, 255),  # dark bevel / bottom-right metal lip
    '3': (0x80, 0x83, 0x8b, 255),  # shaded brushed metal
    '4': (0xa9, 0xac, 0xb3, 255),  # midtone iron sheet
    '5': (0xd2, 0xd4, 0xd8, 255),  # lit metal face / top-left bevel
    '6': (0xf0, 0xf1, 0xf4, 255),  # bright specular sheen
    '7': (0xff, 0xff, 0xff, 255),  # crisp glint pixel
}

PLATE_IRON_TEMPLATE = [
    "................",
    "................",
    "....111.........",
    "....1651111.....",
    "....17655551111.",
    "...167554445551.",
    "...165544456540.",
    "...15544456540..",
    "...15444565420..",
    "..165445654320..",
    "..155445543320..",
    "..15444433320...",
    "..00043332220...",
    ".....00002220...",
    ".........000....",
    "................",
]

CLOTH_PAL = {
    'h': (0xdb, 0xc1, 0x88, 255),  # lit hemp thread
    'l': (0xc7, 0xa9, 0x6c, 255),  # light burlap fiber
    'b': (0xb3, 0x91, 0x54, 255),  # burlap midtone
    'w': (0x9c, 0x79, 0x40, 255),  # woven cross-thread groove
    'm': (0x87, 0x64, 0x31, 255),  # shaded cloth fold
    'o': (0x75, 0x53, 0x26, 255),  # lit hem outline
    'O': (0x54, 0x39, 0x18, 255),  # shaded hem outline
}

BAG_CLOTH_TEMPLATE = [
    "................",
    "................",
    "....ooo.........",
    "....ohloooo.....",
    "....ohblwbloooo.",
    "...ohlblwblhblo.",
    "...olwbwblbwlbO.",
    "...ohblbwbwbmO..",
    "...olwblwbwbmO..",
    "..ohblwbwblbmO..",
    "..olwbwblbwmmO..",
    "..olblwbwmmmO...",
    "..OOObwbmwmwO...",
    ".....OOOOmmwO...",
    ".........OOO....",
    "................",
]

def clamp(x, lo=0.0, hi=1.0):
    return max(lo, min(hi, x))

def rgb_to_hsv_deg(r, g, b):
    h, s, v = colorsys.rgb_to_hsv(r / 255.0, g / 255.0, b / 255.0)
    return h * 360.0, s, v

def hsv_deg_to_rgba(h_deg, s, v):
    r, g, b = colorsys.hsv_to_rgb((h_deg % 360.0) / 360.0, clamp(s), clamp(v))
    return (int(round(r * 255)), int(round(g * 255)), int(round(b * 255)), 255)

def jappa_dough_color(base_rgb, dv, ds):
    h, s, v = rgb_to_hsv_deg(*base_rgb)
    if s < 0.10:
        nh = 225.0 if dv < 0 else 48.0
        ns = clamp(s + (-dv) * 0.25 if dv < 0 else s * 0.5, 0.0, 0.22)
        return hsv_deg_to_rgba(nh, ns, clamp(v + dv * 0.70, 0.20, 0.99))
    if dv < 0:
        if 20 <= h <= 78:
            # Pale yellow dough -> shift shadows cleanly toward warm honey-wheat (never olive!)
            nh = max(24.0, h + dv * 46.0)
        elif 78 < h <= 165:
            nh = (h - dv * 22.0) % 360.0
        else:
            diff = ((255.0 - h + 180.0) % 360.0) - 180.0
            nh = (h + (-dv) * 20.0 * max(-1.0, min(1.0, diff / 90.0))) % 360.0
    else:
        nh = h + dv * 6.0 if (20 <= h <= 78) else h
    sat_boost = (0.16 if s < 0.50 else 0.08) if (20 <= h <= 75 and dv < 0) else 0.0
    return hsv_deg_to_rgba(nh, clamp(s + ds + sat_boost, 0.04, 0.95), clamp(v + dv, 0.18, 0.99))

def sample_median(im, coords):
    rs, gs, bs = [], [], []
    for x, y in coords:
        r, g, b, a = im.getpixel((x, y))
        if a >= 128:
            rs.append(r); gs.append(g); bs.append(b)
    if not rs:
        return (232, 220, 149)
    rs.sort(); gs.sort(); bs.sort()
    m = len(rs) // 2
    return (rs[m], gs[m], bs[m])

def upgrade_plate_iron():
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(PLATE_IRON_TEMPLATE):
        for x, ch in enumerate(row):
            if ch != '.':
                im.putpixel((x, y), IRON_PAL[ch])
    return im

def upgrade_bag_cloth():
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(BAG_CLOTH_TEMPLATE):
        for x, ch in enumerate(row):
            if ch != '.':
                im.putpixel((x, y), CLOTH_PAL[ch])
    return im

def upgrade_pastry_sheet(old_im):
    base = sample_median(old_im, [(x, y) for y in range(5, 11) for x in range(5, 11)])
    pal = {
        'H': jappa_dough_color(base, +0.08, -0.18),
        'h': jappa_dough_color(base, +0.05, -0.10),
        'l': jappa_dough_color(base, +0.02, -0.04),
        'b': jappa_dough_color(base, -0.02,  0.00),
        'm': jappa_dough_color(base, -0.10, +0.08),
        'o': jappa_dough_color(base, -0.16, +0.12),
        'O': jappa_dough_color(base, -0.28, +0.18),
    }
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(PASTRY_SHEET_TEMPLATE):
        for x, ch in enumerate(row):
            if ch != '.':
                im.putpixel((x, y), pal[ch])
    return im

def upgrade_dough(old_im, filename=""):
    stem = os.path.splitext(os.path.basename(filename))[0].lower()
    if stem == "plate_iron":
        return upgrade_plate_iron()
    if stem == "bag_cloth":
        return upgrade_bag_cloth()
    # Auto-detect compact pastry sheet silhouette (plate_pastry / plate_pastry_raw)
    opaque = {(x, y) for y in range(16) for x in range(16) if old_im.getpixel((x, y))[3] >= 128}
    pastry_mask = {(x, y) for y, r in enumerate(PASTRY_SHEET_TEMPLATE) for x, ch in enumerate(r) if ch != '.'}
    dough_mask = {(x, y) for y, r in enumerate(DOUGH_TEMPLATE) for x, ch in enumerate(r) if ch != '.'}
    if len(opaque ^ pastry_mask) < len(opaque ^ dough_mask):
        return upgrade_pastry_sheet(old_im)

    base = sample_median(old_im, [(x, y) for y in range(5, 11) for x in range(4, 12)])
    pal = {
        'H': jappa_dough_color(base, +0.08, -0.18),  # soft flour-dusted top-left highlight
        'h': jappa_dough_color(base, +0.05, -0.10),  # lit dough edge
        'l': jappa_dough_color(base, +0.02, -0.04),  # light dough surface
        'b': jappa_dough_color(base, -0.02,  0.00),  # midtone dough surface
        'm': jappa_dough_color(base, -0.10, +0.08),  # rolled underside shadow
        'o': jappa_dough_color(base, -0.16, +0.12),  # soft lit wheat outline (top-left)
        'O': jappa_dough_color(base, -0.28, +0.18),  # warm shaded outline (bottom-right)
    }
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(DOUGH_TEMPLATE):
        for x, ch in enumerate(row):
            if ch != '.':
                im.putpixel((x, y), pal[ch])
    return im

def process_path(in_path, out_path):
    if os.path.isdir(in_path):
        os.makedirs(out_path, exist_ok=True)
        for fn in sorted(os.listdir(in_path)):
            if fn.lower().endswith(".png"):
                res = upgrade_dough(Image.open(os.path.join(in_path, fn)).convert("RGBA"), fn)
                res.save(os.path.join(out_path, fn))
                print(f"[OK] {fn}")
    else:
        os.makedirs(os.path.dirname(os.path.abspath(out_path)), exist_ok=True)
        res = upgrade_dough(Image.open(in_path).convert("RGBA"), in_path)
        res.save(out_path)
        print(f"[OK] {os.path.basename(out_path)}")

if __name__ == "__main__":
    if len(sys.argv) < 3:
        print("Usage: python3 jappa_dough_upgrader.py <input_png_or_dir> <output_png_or_dir>")
        sys.exit(1)
    process_path(sys.argv[1], sys.argv[2])
