#!/usr/bin/env python3
"""
JAPPA Syrup / Sauce Bottle Texture Auto-Upgrader
------------------------------------------------
Upgrades 16x16 slim glass syrup-bottle textures (including empty bottles such as
syrup_empty.png) to crisp JAPPA glass + cork + translucent glossy liquid style.

Usage:
    python3 scripts/jappa_syrup_upgrader.py <input_png_or_dir> <output_png_or_dir>
"""

import colorsys
import os
import sys
from PIL import Image

GLASS_CORK_PAL = {
    '1': (242, 249, 255, 255),  # crisp glass specular highlight (left rim & reflection)
    '2': (204, 224, 242, 255),  # cool light glass edge
    '3': (155, 180, 204, 255),  # cool shaded glass edge (right/bottom)
    '4': (120, 145, 173, 255),  # deep glass base rim
    'C': (219, 121, 86, 255),   # cork top highlight
    'c': (176, 78, 46, 255),    # cork midtone / shaded
    'k': (135, 48, 24, 255),    # cork deep shadow inside neck
    't': (209, 178, 171, 255),  # cork seen through glass lip
}

SYRUP_TEMPLATE = [
    "................",
    "................",
    ".......Cc.......",
    "......1tt2......",
    "......1ck3......",
    "......1..3......",
    "......1..3......",
    "......1..3......",
    ".....1hlbm3.....",
    ".....1l1bm3.....",
    ".....2b1ms3.....",
    ".....2bmsm3.....",
    ".....2msms3.....",
    ".....2ssms4.....",
    "......3444......",
    "................",
]

SYRUP_EMPTY_TEMPLATE = [
    "................",
    "................",
    ".......Cc.......",
    "......1tt2......",
    "......1ck3......",
    "......1..3......",
    "......1..3......",
    "......1..3......",
    ".....1....3.....",
    ".....1.1..3.....",
    ".....2.1..3.....",
    ".....2....3.....",
    ".....2....3.....",
    ".....2....4.....",
    "......3444......",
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

def jappa_liquid(base_rgb, dv, ds):
    h, s, v = rgb_to_hsv_deg(*base_rgb)
    if s < 0.10:
        nh = 225.0 if dv < 0 else 48.0
        ns = clamp(s + (-dv) * 0.28 if dv < 0 else s * 0.5, 0.0, 0.25)
        return hsv_deg_to_rgba(nh, ns, clamp(v + dv * 0.75, 0.16, 0.99))
    if dv < 0:
        if 15 <= h <= 75:
            nh = max(14.0, h + dv * 34.0)  # golden/amber syrup deepens toward rich caramel-red
        elif 75 < h <= 165:
            nh = (h - dv * 22.0) % 360.0
        else:
            diff = ((255.0 - h + 180.0) % 360.0) - 180.0
            nh = (h + (-dv) * 20.0 * max(-1.0, min(1.0, diff / 90.0))) % 360.0
    else:
        diff = ((52.0 - h + 180.0) % 360.0) - 180.0
        nh = (h + dv * 18.0 * max(-1.0, min(1.0, diff / 100.0))) % 360.0
    return hsv_deg_to_rgba(nh, clamp(s + ds, 0.05, 0.97), clamp(v + dv, 0.15, 0.99))

def is_empty_bottle(im):
    opaque_inside = sum(
        1 for y in range(8, 14) for x in range(6, 10)
        if im.getpixel((x, y))[3] >= 128
    )
    return opaque_inside <= 4

def sample_liquid(im):
    rs, gs, bs = [], [], []
    for y in range(8, 14):
        for x in range(6, 10):
            r, g, b, a = im.getpixel((x, y))
            if a < 128:
                continue
            # Exclude pure white/grey glass highlight pixels when sampling liquid
            _, s, v = rgb_to_hsv_deg(r, g, b)
            if v > 0.82 and s < 0.12:
                continue
            rs.append(r); gs.append(g); bs.append(b)
    if not rs:
        # Fallback for white/milk syrup
        for y in range(8, 14):
            for x in range(6, 10):
                r, g, b, a = im.getpixel((x, y))
                if a >= 128:
                    rs.append(r); gs.append(g); bs.append(b)
    rs.sort(); gs.sort(); bs.sort()
    m = len(rs) // 2
    return (rs[m], gs[m], bs[m])

def upgrade_syrup_empty():
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(SYRUP_EMPTY_TEMPLATE):
        for x, ch in enumerate(row):
            if ch != '.':
                im.putpixel((x, y), GLASS_CORK_PAL[ch])
    return im

def upgrade_syrup(old_im):
    if is_empty_bottle(old_im):
        return upgrade_syrup_empty()
    liq = sample_liquid(old_im)
    pal = dict(GLASS_CORK_PAL)
    pal.update({
        'h': jappa_liquid(liq, +0.18, -0.22),  # glossy top meniscus highlight
        'l': jappa_liquid(liq, +0.09, -0.08),  # lit syrup
        'b': jappa_liquid(liq,  0.00,  0.00),  # midtone syrup
        'm': jappa_liquid(liq, -0.14, +0.06),  # rich shaded syrup
        's': jappa_liquid(liq, -0.28, +0.10),  # deep bottom/bubble shadow
    })
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(SYRUP_TEMPLATE):
        for x, ch in enumerate(row):
            if ch != '.':
                im.putpixel((x, y), pal[ch])
    return im

def process_path(in_path, out_path):
    if os.path.isdir(in_path):
        os.makedirs(out_path, exist_ok=True)
        for fn in sorted(os.listdir(in_path)):
            if fn.lower().endswith(".png"):
                res = upgrade_syrup(Image.open(os.path.join(in_path, fn)).convert("RGBA"))
                res.save(os.path.join(out_path, fn))
                print(f"[OK] {fn}")
    else:
        os.makedirs(os.path.dirname(os.path.abspath(out_path)), exist_ok=True)
        res = upgrade_syrup(Image.open(in_path).convert("RGBA"))
        res.save(out_path)
        print(f"[OK] {os.path.basename(out_path)}")

if __name__ == "__main__":
    if len(sys.argv) < 3:
        print("Usage: python3 jappa_syrup_upgrader.py <input_png_or_dir> <output_png_or_dir>")
        sys.exit(1)
    process_path(sys.argv[1], sys.argv[2])
