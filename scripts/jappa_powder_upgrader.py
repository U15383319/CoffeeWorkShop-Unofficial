#!/usr/bin/env python3
"""
JAPPA Powder / Dust / Yeast Texture Auto-Upgrader
-------------------------------------------------
Upgrades 16x16 powder-mound textures (e.g. yeast, spices, flour, cocoa_powder,
coffee_powder, chocolate_chip, ice_slag, soda) to crisp JAPPA granular pixel-art style,
preserving distinct hues across pale white/cyan/cool-gray powders.

Usage:
    python3 scripts/jappa_powder_upgrader.py <input_png_or_dir> <output_png_or_dir>
"""

import colorsys
import os
import sys
from PIL import Image

POWDER_TEMPLATE = [
    "................",
    "................",
    "................",
    ".......oo.......",
    "......ohboO.....",
    "....oohlbmbO....",
    "..oohllbmhblOO..",
    ".oHhlbmbblbmblO.",
    ".OllbmblmblbbmO.",
    "..OOlbblmmbmsOO.",
    "....OlbmmOOO....",
    ".o...OOO....o...",
    "olo........olo..",
    ".olo........o...",
    "..o.............",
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

def jappa_color(base_rgb, dv, ds):
    h, s, v = rgb_to_hsv_deg(*base_rgb)
    if s < 0.04:
        # Pure neutral white (e.g. flour): crisp neutral-warm paper/wheat shadows instead of strong blue
        nh = 40.0 if dv >= 0 else 35.0
        ns = clamp(0.03 + (-dv) * 0.06 if dv < 0 else 0.01, 0.0, 0.08)
        return hsv_deg_to_rgba(nh, ns, clamp(v + dv * 0.72, 0.22, 0.99))
    if s < 0.22 and 165 <= h <= 230:
        # Pale cool powders (e.g. cyan ice_slag ~188 deg, cool gray-blue soda ~208 deg): preserve original hue
        nh = h + ((-dv) * 10.0 if dv < 0 else 0.0)
        ns = clamp(s + (-dv) * 0.36 if dv < 0 else s * 0.65, 0.04, 0.38)
        return hsv_deg_to_rgba(nh, ns, clamp(v + dv * 0.72, 0.20, 0.99))
    if dv < 0:
        if 20 <= h <= 78:
            nh = max(22.0, h + dv * 38.0)
        elif 78 < h <= 165:
            nh = (h - dv * 22.0) % 360.0
        else:
            diff = ((255.0 - h + 180.0) % 360.0) - 180.0
            nh = (h + (-dv) * 20.0 * max(-1.0, min(1.0, diff / 90.0))) % 360.0
    else:
        diff = ((55.0 - h + 180.0) % 360.0) - 180.0
        nh = (h + dv * 14.0 * max(-1.0, min(1.0, diff / 110.0))) % 360.0
    sat_boost = 0.08 if (20 <= h <= 75 and dv < 0) else 0.0
    return hsv_deg_to_rgba(nh, clamp(s + ds + sat_boost, 0.04, 0.95), clamp(v + dv, 0.14, 0.99))

def sample_median(im, coords):
    rs, gs, bs = [], [], []
    for x, y in coords:
        r, g, b, a = im.getpixel((x, y))
        if a >= 128:
            rs.append(r); gs.append(g); bs.append(b)
    if not rs:
        return (190, 155, 110)
    rs.sort(); gs.sort(); bs.sort()
    m = len(rs) // 2
    return (rs[m], gs[m], bs[m])

def upgrade_powder(old_im):
    base = sample_median(old_im, [(x, y) for y in range(5, 10) for x in range(3, 13)])
    _, bs, bv = rgb_to_hsv_deg(*base)
    if bs < 0.08:
        tinted = [
            old_im.getpixel((x, y))[:3]
            for y in range(4, 11) for x in range(2, 14)
            if old_im.getpixel((x, y))[3] >= 128 and rgb_to_hsv_deg(*old_im.getpixel((x, y))[:3])[1] >= 0.06
        ]
        if len(tinted) >= 8:
            rs = sorted(c[0] for c in tinted)
            gs = sorted(c[1] for c in tinted)
            bs_l = sorted(c[2] for c in tinted)
            m = len(rs) // 2
            th, ts, _ = rgb_to_hsv_deg(rs[m], gs[m], bs_l[m])
            base = hsv_deg_to_rgba(th, min(ts * 0.85, 0.16), max(bv, 0.93))[:3]
    pal = {
        'H': jappa_color(base, +0.20, -0.14),  # bright top-left granule highlight
        'h': jappa_color(base, +0.13, -0.08),  # lit powder ridge
        'l': jappa_color(base, +0.06, -0.04),  # light powder
        'b': jappa_color(base,  0.00,  0.00),  # midtone powder
        'm': jappa_color(base, -0.10, +0.05),  # granular pocket shadow
        's': jappa_color(base, -0.18, +0.08),  # deep lower-right mound shadow
        'o': jappa_color(base, -0.26, +0.10),  # lit outline
        'O': jappa_color(base, -0.38, +0.14),  # shaded bottom-right outline
    }
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(POWDER_TEMPLATE):
        for x, ch in enumerate(row):
            if ch != '.':
                im.putpixel((x, y), pal[ch])
    return im

def process_path(in_path, out_path):
    if os.path.isdir(in_path):
        os.makedirs(out_path, exist_ok=True)
        for fn in sorted(os.listdir(in_path)):
            if fn.lower().endswith(".png"):
                res = upgrade_powder(Image.open(os.path.join(in_path, fn)).convert("RGBA"))
                res.save(os.path.join(out_path, fn))
                print(f"[OK] {fn}")
    else:
        os.makedirs(os.path.dirname(os.path.abspath(out_path)), exist_ok=True)
        res = upgrade_powder(Image.open(in_path).convert("RGBA"))
        res.save(out_path)
        print(f"[OK] {os.path.basename(out_path)}")

if __name__ == "__main__":
    if len(sys.argv) < 3:
        print("Usage: python3 jappa_powder_upgrader.py <input_png_or_dir> <output_png_or_dir>")
        sys.exit(1)
    process_path(sys.argv[1], sys.argv[2])
