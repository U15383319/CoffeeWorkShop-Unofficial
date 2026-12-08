#!/usr/bin/env python3
"""
Minecraft Dessert & Cake Series JAPPA Texture Auto-Upgrader (Full 23-Texture Support)
-------------------------------------------------------------------------------------
Automatically upgrades up to 23 textures per flavor series to 16x16 JAPPA style:
  [Cake & Jiggy Series - 6 textures]
    - jiggy_cake_<flavor>_raw.png, cake_<flavor>.png, cake_<flavor>_roll.png,
      cake_<flavor>_slices.png, jiggy_cake_<flavor>.png, jiggy_cake_<flavor>_model.png
  [Cake Sponge Series - 7 textures]
    - cake_sponge_<flavor>.png, cake_sponge_<flavor>_base.png, cake_sponge_<flavor>_model.png,
      cake_sponge_<flavor>_raw.png, cake_sponge_<flavor>_plate_model.png,
      cake_sponge_<flavor>_plate_raw.png, cake_sponge_<flavor>_slices.png
  [Mousse & Muffin Series - 5 textures]
    - mousse_<flavor>.png, mousse_<flavor>_model.png, mousse_<flavor>_raw.png,
      muffin_<flavor>.png, muffin_<flavor>_raw.png
  [Extra Dessert & Ingredient Series - 5 textures]
    - cream_<flavor>.png, pie_<flavor>.png, icecream_<flavor>.png,
      iron_bowl_batter_<flavor>.png, cookie_icecream_<flavor>.png

Usage:
    # Single flavor
    python3 scripts/jappa_cake_upgrader.py <flavor_name> <input_dir> <output_dir> \
        [--only cake|sponge|mousse_muffin|extra|all] [--no-preview] [--preview-dir DIR]

    # Batch all Coffee Workshop flavors (including plain & special-named templates; skips berry/lemon by default)
    python3 scripts/jappa_cake_upgrader.py --batch <input_dir> <output_dir> [--include-handcrafted] [--no-preview]
"""

import argparse
import colorsys
import math
import os
import sys
from PIL import Image, ImageDraw

# ============================================================
# 1. SHARED FIXED JAPPA METALLIC PAN / TRAY PALETTE
#    Aligned with vanilla MC 1.14+ JAPPA iron (bucket / iron_ingot)
# ============================================================
PAN_PAL = {
    '0': '#2b2d33',  # deep iron outline (shadow/bottom-right)
    '1': '#474a52',  # lighter iron outline (lit top-left)
    '2': '#5d6068',  # pan dark shadow / inner tray wall dark
    '3': '#80838b',  # pan mid shadow / inner tray wall mid
    '4': '#a9acb3',  # pan midtone
    '5': '#d2d4d8',  # pan light
    '6': '#f0f1f4',  # pan specular highlight
}

# Previous steel-blue PAN_PAL (used for lossless remapping of handcrafted berry/lemon packs)
LEGACY_STEEL_PAN_PAL = {
    '0': '#2a2e3d',
    '1': '#495066',
    '2': '#5e6880',
    '3': '#808ca6',
    '4': '#a6b2c9',
    '5': '#cbd5e6',
    '6': '#edf2fa',
}


# Shared JAPPA Fluted Paper Muffin Liner Palette (warm roasted kraft/cocoa brown)
LINER_PAL = {
    'K': '#2b100b',  # deep espresso outline (bottom/right)
    'k': '#4a1d13',  # lit warm brown outline (top-left)
    'a': '#592014',  # fluted groove shadow (right)
    'c': '#732c1c',  # fluted groove mid / ridge shadow
    'd': '#913c26',  # fluted ridge midtone
    'f': '#b35436',  # fluted ridge lit highlight (left)
}


# Shared JAPPA Baked Pie Crust Palette (warm golden-amber crust)
CRUST_PAL = {
    '1': '#ffca78',  # JAPPA vanilla pie bright buttery crust highlight
    '2': '#ebb25d',  # JAPPA vanilla pie golden crust midtone
    '3': '#d49b45',  # JAPPA vanilla pie shaded crust side
    '4': '#a77156',  # JAPPA vanilla pie lit toasted cinnamon outer rim
    '5': '#71501c',  # JAPPA vanilla pie deep toasted brown shadow rim
}

# Shared JAPPA Cookie Bowl Palette (warm toasted biscuit + chocolate chips)
COOKIE_PAL = {
    '1': '#f5b462',  # cookie highlight
    '2': '#de8b3c',  # cookie midtone
    '3': '#b56324',  # cookie shadow
    '4': '#6e3514',  # chocolate chip / deep crease
    '5': '#3d1b0c',  # cookie outline
}

# ============================================================
# 2. FINALIZED JAPPA SEMANTIC TEMPLATES (16x16)
# ============================================================
TEMPLATES = {
    # --- Cake & Jiggy Series (6) ---
    "raw": [
        "................",
        "................",
        "................",
        "................",
        "................",
        ".aaaaaaaaakkkkk.",
        "afffeeedddddccbk",
        "afeeeedddddddcbk",
        "aeedddddddddccbk",
        "addcccccccbbbbbk",
        "1110000000000000",
        "1665544443332220",
        "1665544443332220",
        "1555444433332220",
        ".11110000000000.",
        "................",
    ],
    "model": [
        "................",
        "................",
        "................",
        "................",
        ".uuuuuuuuuuoooo.",
        "uhhhllllbbbbbmmo",
        "uhhllllbbbbbbmmo",
        "ulllbbbbbbbbbmso",
        "ubbbmmmmmmmmssso",
        "0ssssssssssssss0",
        "1110000000000000",
        "1665544443332220",
        "1665544443332220",
        "1555444433332220",
        ".11110000000000.",
        "................",
    ],
    "cake": [
        "................",
        "....oooooooo....",
        "..ooDBBBBBBDoo..",
        ".oDHHHrBBBrHHDo.",
        "oDHHBHHHHHBHBHDo",
        "oDBHBrHBBHHrHHHo",
        "oDHBHHHBHHHHBHDo",
        "oDBBBHBBBBBBHDDo",
        "OBBBBBBBDBDDDDDO",
        "OMDBBBBBDDDDDDOP",
        "OMSLBBBDDDBDSPOP",
        "OMMMJDSMMJDMSSOP",
        ".OMLLLLMMSSJJMP.",
        "..OOMLLLLMMJPP..",
        "....PPPPPPPP....",
        "................",
    ],
    "roll": [
        "..........ooooO.",
        ".........ohlblbO",
        "........ohllbbmO",
        ".......ollhlbmsO",
        "......ohllbbmmsO",
        ".....ohllbbmmssO",
        "....ohllbbmmssO.",
        "...ohllbbmmssO..",
        "..oooollbbmsO...",
        ".olbblommmsO....",
        "olbWWbmomsO.....",
        "obWWcWbmsO......",
        "obWecWbsO.......",
        "OmWwwbmO........",
        ".OmbbmO.........",
        "..OOOO..........",
    ],
    "slices": [
        "................",
        "................",
        ".....oo.........",
        "....ohfo........",
        "...ohffgo.......",
        "..ohffrggo......",
        "..ohffggggo.....",
        "..oGfggfggGO....",
        "..oLGgGgGggGO...",
        "..OMWGMGgGGOO...",
        "..OMLWWCGMMGO...",
        "...OOMLMWCCSO...",
        "......OOOMSSO...",
        ".........OOOO...",
        "................",
        "................",
    ],
    "jiggy": [
        "................",
        "................",
        "................",
        "......oooo......",
        "....oowvuuoo....",
        "..oowvuuuuttoo..",
        ".owvuuuutttttto.",
        ".orruuutttttTTo.",
        ".OhlrrttttTTbbO.",
        ".OhllprrTTpbbBO.",
        ".OllpppppppbbbO.",
        ".OllppppppbbbBO.",
        "..OOpppppbbBOO..",
        "....OOppbbOO....",
        "......OOOO......",
        "................",
    ],

    # --- Cake Sponge Series (7) ---
    "sponge": [
        "................",
        "....oooooooo....",
        "..oobbbbbbbboo..",
        ".obbhbbbbbhbbbo.",
        "obbbmbbhbbbmbbbo",
        "obhbbbbbmbbbbhbo",
        "obbbhbbbbbbmbbbo",
        "obmbbbbhbbbbbmbo",
        "ombbhbbbbbhbbbmO",
        "ombbbbbmbbbbhbbO",
        "ombmbbbbhbbmbbsO",
        "OmbbhbbbbbbbbbsO",
        ".OmmbmbbhbbmssO.",
        "..OOmmbbbbssOO..",
        "....OOOOOOOO....",
        "................",
    ],
    "sponge_base": [
        "................",
        "................",
        "................",
        "................",
        "................",
        ".......oo.......",
        ".....oohlOO.....",
        "...oohllbbmOO...",
        ".oohllbbbbbmmOO.",
        "ohllbbbbbbbbbmmO",
        "OddlbbbbbbbbmDDO",
        "OmmddbbbbbbDDssO",
        ".OOmmddbbDDssOO.",
        "...OOmmDDssOO...",
        ".....OOmsOO.....",
        ".......OO.......",
    ],
    "sponge_model": [
        "................",
        ".....ooooOO.....",
        "...oobbbbbboo...",
        ".oobhbbbbbhbboo.",
        "obbbmbbhbbbmbbbO",
        "obhbbbbbmbbbbhbO",
        "obbbhbbbbbbmbbbO",
        "1bmbbbbhbbbbbbm0",
        "110bbhbbbbbhbm00",
        "16500bbmbbbb0020",
        "1655400000033220",
        "1665544443332220",
        ".11655444433220.",
        "...1154444300...",
        ".....000000.....",
        "................",
    ],
    "sponge_raw": [
        "................",
        "................",
        "................",
        ".....111100.....",
        "...11feeedd00...",
        ".11feeeedddcc00.",
        "1feeeddddddddcb0",
        "1eeddddddddddcb0",
        "110ddddddddccb00",
        "16500dddddcb0020",
        "1655400000033220",
        "1665544443332220",
        ".11655444433220.",
        "...1154444300...",
        ".....000000.....",
        "................",
    ],
    "sponge_plate_model": [
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        ".11111111100000.",
        "1hhlllbbbbbbmmo.",
        "1hlllbbbbbbbbmo.",
        "1lllbbbbmmmmss0.",
        "1110000000000000",
        "1665544443332220",
        ".11110000000000.",
        "................",
    ],
    "sponge_plate_raw": [
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        ".11111111100000.",
        "1222233333444440",
        "1ffeeedddddddcb0",
        "1eeedddddccccbb0",
        "1110000000000000",
        "1665544443332220",
        ".11110000000000.",
        "................",
    ],
    "sponge_slices": [
        "................",
        "................",
        ".....oo.........",
        "....obho........",
        "...obbbmo.......",
        "..obhbbbbo......",
        "..obbmbhbbo.....",
        "..oeeebbbbmO....",
        "..oLbbEEbbmbO...",
        "..OMLbmmEEbhOO..",
        "..OMLLbmbbEEsO..",
        "...OOMLLbmbmsO..",
        "......OOOMmssO..",
        ".........OOOO...",
        "................",
        "................",
    ],

    # --- Mousse Series (3) ---
    "mousse": [
        "................",
        "....oooooooo....",
        "..oottTTTTuuoo..",
        ".otttTTTuuTTTto.",
        "ottTTTuuTTTtttTo",
        "oTTTuuTTTtttTTuo",
        "oDuuTTTtttTTuuDo",
        "o1DDTtttTTuuDD2o",
        "o111DDDDDDDD222O",
        "o10000011111222O",
        "o10000011111222O",
        "OL110001111222MO",
        ".OLL11111112MMO.",
        "..OOLLLLLLMMOO..",
        "....OOOOOOOO....",
        "................",
    ],
    "mousse_model": [
        "................",
        ".....oooooo.....",
        "...oottTTuuoo...",
        ".ootttTTuuTTtoo.",
        "ottTTuuTTtttTTto",
        "oTTuuTTtttTTuuTo",
        "oDuuTTtttTTuuDDo",
        "1bDDTtttTTuuDDc0",
        "110bDDDDDDDDcc00",
        "16500baaaabc0020",
        "1655400000033220",
        "1665544443332220",
        ".11655444433220.",
        "...1154444300...",
        ".....000000.....",
        "................",
    ],
    "mousse_raw": [
        "................",
        "................",
        "................",
        ".....111100.....",
        "...11Ghlbbb00...",
        ".11Ghllbbbbmm00.",
        "1Ghlbbbbbbbbmmb0",
        "1hlbbbbbbbbmmms0",
        "110bbbbbbbmmms00",
        "16500bbbbbms0020",
        "1655400000033220",
        "1665544443332220",
        ".11655444433220.",
        "...1154444300...",
        ".....000000.....",
        "................",
    ],

    # --- Muffin Series (2) ---
    "muffin": [
        "................",
        ".....oooooO.....",
        "....ohllbbbO....",
        "...ohllbbxbbO...",
        "..ohlxbbbbbbmO..",
        ".ohllbbbxxbbmmO.",
        ".olbbbbbbbbmmmO.",
        "..obbbbbbbbmmmO.",
        "..ombbbbbbmmmsO.",
        "...kmmbbbbmmsK..",
        "....KfmcdmcK....",
        "....KfdcdcaK....",
        "....KfdcdcaK....",
        ".....KKdcKK.....",
        ".......KK.......",
        "................",
    ],
    "muffin_raw": [
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "....kpqrrqKK....",
        "...kfdqrcccaK...",
        "...kfdqccdcaK...",
        "....KfdcdcaK....",
        "....KfdcdcaK....",
        "....KfdcdcaK....",
        ".....KKdcKK.....",
        ".......KK.......",
        "................",
    ],

    # --- Extra Dessert & Ingredient Series (5) ---
    "cream": [
        "................",
        "........o.......",
        "......oolo......",
        ".....oWWhbo.....",
        "....oWWWhlbo....",
        "...oWWWhllblo...",
        "..oWWWhllbbllo..",
        ".oWWhllbbWWllbo.",
        ".oWWllbbWWWhlbo.",
        "..ooWWbbbWWloo..",
        "....oWWlWooo....",
        ".d...ooo....d...",
        "dWd........dWd..",
        ".dWd........d...",
        "..d.............",
        "................",
    ],
    "pie": [
        "................",
        "................",
        "................",
        "................",
        ".....444444.....",
        "...4411122244...",
        "..422lbbbbl224..",
        ".42lbblhhlbbl24.",
        ".42bhHlsShlbb15.",
        ".4lhmsSshlbbl15.",
        ".4smmsSHbbbl125.",
        ".5mms55l1111235.",
        "..555.53222235..",
        "......5322355...",
        ".......5555.....",
        "................",
    ],
    "icecream": [
        "................",
        "................",
        "......oooo......",
        "....oolhhlbo....",
        "...olhhllWWmO...",
        "...ohhlbbWbmo...",
        "..olhWlbmmmmsO..",
        "..ohWWbllbbmsO..",
        "..OhbbllllbmsO..",
        "..OmllhWWbbmsO..",
        "...ObbWWbbmmO...",
        "...OmbbbmmmsO...",
        "....OOmmmmOO....",
        "......OOOO......",
        "................",
        "................",
    ],
    "iron_bowl_batter": [
        "................",
        "................",
        "................",
        "....11111100....",
        "...1ffeeeddc0...",
        "..1ffeedddddc0..",
        "..1feedddddcb0..",
        "..10eedddccb00..",
        "..150000000020..",
        "..146544443220..",
        "...1465444320...",
        "...1454444320...",
        "....14444320....",
        ".....044330.....",
        "......0000......",
        "................",
    ],
    "cookie_icecream": [
        "......oooo......",
        "....oolhhlbo....",
        "...olhhllWWmO...",
        "...ohhlbbWbmo...",
        "..olhWlbmmmmsO..",
        ".2ohWWbllbbmsO2.",
        ".4OhbbllllbmsO2.",
        ".2OmllhWWbbmsO2.",
        ".21ObbbbbbmmO12.",
        ".3ObmmObmObmmO3.",
        ".53OO1OO1O1OO35.",
        "..533222242335..",
        "...5533333355...",
        ".....555555.....",
        "................",
        "................",
    ],

    # --- Empty Iron Containers & Molds (7) ---
    "iron_bowl": [
        "................",
        "................",
        "................",
        "....11111100....",
        "...1223333430...",
        "..122333334430..",
        "..122333344430..",
        "..102333334400..",
        "..150000000020..",
        "..146544443220..",
        "...1465444320...",
        "...1454444320...",
        "....14444320....",
        ".....044330.....",
        "......0000......",
        "................",
    ],
    "cake_model": [
        "................",
        "................",
        "................",
        ".....111100.....",
        "...1123333300...",
        ".11223333334300.",
        "1222333333344430",
        "1222333333444430",
        "1102333333444000",
        "1650033333400020",
        "1655400000033220",
        "1665544443332220",
        ".11655444433220.",
        "...1154444300...",
        ".....000000.....",
        "................",
    ],
    "cake_model_square": [
        "................",
        "................",
        "................",
        "................",
        "................",
        ".11111111100000.",
        "1222333333344430",
        "1222333333344430",
        "1222333333444430",
        "1222333333444430",
        "1110000000000000",
        "1665544443332220",
        "1665544443332220",
        "1555444433332220",
        ".11110000000000.",
        "................",
    ],
    "cake_model_plate": [
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        ".11111111100000.",
        "1222333333344430",
        "1222333333344430",
        "1222333333444430",
        "1222333333444430",
        "1110000000000000",
        "1665544443332220",
        ".11110000000000.",
        "................",
    ],
    "small_model": [
        "................",
        "................",
        "................",
        "................",
        "................",
        ".....111100.....",
        "....12333430....",
        "...1223334430...",
        "...1223334430...",
        "...1023334400...",
        "...1500000020...",
        "...1665443220...",
        "...1565443220...",
        "....14443220....",
        ".....000000.....",
        "................",
    ],
    "mixing_bowl": [
        "................",
        "................",
        "................",
        ".....111100.....",
        "....12233430....",
        "...1223334430...",
        "...1223344430...",
        "...1023344000...",
        "...1500000020...",
        "...1465443220...",
        "....14644320....",
        ".....144320.....",
        "......0000......",
        "................",
        "................",
        "................",
    ],
    "mooncake_model": [
        "................",
        "................",
        "................",
        "................",
        "................",
        ".....111100.....",
        "....12333430....",
        "...1223334430...",
        "...1223334430...",
        "...1023334400...",
        "...1500000020...",
        "...1665443220...",
        "...1555443220...",
        "....10000000....",
        "................",
        "................",
    ],
}

# Fix exact 16-char width on sponge_model rows 7,8 and sponge_plate_model rows 9,10,11 (matching original x=0..15)
TEMPLATES["sponge_model"][7] = "1bmbbbbhbbbbbbm0"
TEMPLATES["sponge_model"][8] = "110bbbbbbbbbmm00"
TEMPLATES["sponge_plate_model"][9]  = "1hhlllbbbbbbmmo0".replace("mmo0", "mmmo")
TEMPLATES["sponge_plate_model"][10] = "1hlllbbbbbbbbmmo"
TEMPLATES["sponge_plate_model"][11] = "1lllbbbbmmmmsss0"
TEMPLATES["sponge_plate_model"][9]  = "1hhlllbbbbbbmmm0"
TEMPLATES["sponge_plate_model"][10] = "1hlllbbbbbbbbmm0"
TEMPLATES["sponge_plate_model"][11] = "1lllbbbbmmmmsss0"

# ============================================================
# 3. COLOR UTILITIES & JAPPA HUE-SHIFTING ENGINE
# ============================================================
def hex_to_rgba(h):
    h = h.lstrip('#')
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), 255)

def clamp(x, lo=0.0, hi=1.0):
    return max(lo, min(hi, x))

def rgb_to_hsv_deg(r, g, b):
    h, s, v = colorsys.rgb_to_hsv(r / 255.0, g / 255.0, b / 255.0)
    return h * 360.0, s, v

def hsv_deg_to_rgb(h_deg, s, v):
    r, g, b = colorsys.hsv_to_rgb((h_deg % 360.0) / 360.0, clamp(s), clamp(v))
    return (int(round(r * 255)), int(round(g * 255)), int(round(b * 255)), 255)

def median_rgb(img, coords, min_alpha=128):
    rs, gs, bs = [], [], []
    for x, y in coords:
        r, g, b, a = img.getpixel((x, y))
        if a >= min_alpha:
            rs.append(r); gs.append(g); bs.append(b)
    if not rs:
        return (180, 180, 180)
    rs.sort(); gs.sort(); bs.sort()
    m = len(rs) // 2
    return (rs[m], gs[m], bs[m])

def jappa_hue_shift(h_deg, delta_light):
    h = h_deg % 360.0
    if delta_light < 0:
        if 20 <= h <= 78:
            # Yellow / lemon / cream -> shift shadows decisively toward warm honey/amber (avoid olive-khaki!)
            return max(24.0, h + delta_light * 42.0)
        elif 78 < h <= 165:
            return (h - delta_light * 22.0) % 360.0
        else:
            diff = ((255.0 - h + 180.0) % 360.0) - 180.0
            step = max(-1.0, min(1.0, diff / 90.0))
            return (h + (-delta_light) * 20.0 * step) % 360.0
    else:
        if 20 <= h <= 78:
            diff = 58.0 - h
            return (h + delta_light * 0.4 * diff) % 360.0
        else:
            diff = ((55.0 - h + 180.0) % 360.0) - 180.0
            step = max(-1.0, min(1.0, diff / 110.0))
            return (h + delta_light * 16.0 * step) % 360.0

def make_jappa_color(base_rgb, dv, ds, hue_strength=1.0, neutral_cool_shadow=True):
    h, s, v = rgb_to_hsv_deg(*base_rgb)
    if s < 0.12:
        if dv < 0 and neutral_cool_shadow:
            new_h = 228.0 if h < 15 or h > 345 or s < 0.04 else h
            new_s = clamp(s + (-dv) * 0.35, 0.0, 0.28)
            new_v = clamp(v + dv * 0.75, 0.18, 0.99)
            return hsv_deg_to_rgb(new_h, new_s, new_v)
        else:
            new_h = 48.0 if s < 0.05 else h
            new_s = clamp(s * 0.5, 0.0, 0.08)
            new_v = clamp(v + dv * 0.5, 0.2, 1.0)
            return hsv_deg_to_rgb(new_h, new_s, new_v)

    new_h = jappa_hue_shift(h, dv * hue_strength)
    sat_boost = (0.14 if s < 0.55 else 0.08) if (25 <= h <= 75 and dv < 0) else 0.0
    new_s = clamp(s + ds + sat_boost, 0.05, 0.96)
    new_v = clamp(v + dv, 0.14, 0.99)
    return hsv_deg_to_rgb(new_h, new_s, new_v)

def color_dist(c1, c2):
    return math.sqrt(sum((a - b) ** 2 for a, b in zip(c1[:3], c2[:3])))

def render_template(grid, pal):
    assert len(grid) == 16
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(grid):
        assert len(row) == 16, f"Row {y} len {len(row)} != 16: {row}"
        for x, ch in enumerate(row):
            if ch == '.':
                continue
            val = pal[ch]
            im.putpixel((x, y), hex_to_rgba(val) if isinstance(val, str) else val)
    return im

def harmonize_jappa_sponge_base(rgb):
    """Soften overly saturated 1.12 cake bases (e.g. Sat 0.96 -> ~0.82) to match JAPPA placed blocks."""
    h, s, v = rgb_to_hsv_deg(*rgb)
    if s > 0.84 and v > 0.50:
        s = 0.81 + (s - 0.84) * 0.12
        v = min(0.90, v + 0.05)
        return hsv_deg_to_rgb(h, s, v)[:3]
    return rgb

def harmonize_jappa_cream(rgb):
    """Warm cool blue-gray 1.12 near-white frostings/creams to match JAPPA placed cream blocks."""
    h, s, v = rgb_to_hsv_deg(*rgb)
    if v > 0.80 and s < 0.12:
        return (252, 248, 232)
    return rgb

def sponge_ramp(base):
    base = harmonize_jappa_sponge_base(base)
    return {
        'h': make_jappa_color(base, +0.22, -0.16),  # top-left warm highlight
        'l': make_jappa_color(base, +0.11, -0.07),  # lit sponge
        'b': make_jappa_color(base,  0.00,  0.00),  # midtone sponge
        'm': make_jappa_color(base, -0.11, +0.05),  # shaded sponge
        's': make_jappa_color(base, -0.22, +0.10),  # deep shadow sponge
        'e': make_jappa_color(base, -0.08, +0.04),  # subtle lit ridge/arc
        'E': make_jappa_color(base, -0.17, +0.08),  # subtle shaded ridge/arc
        'o': make_jappa_color(base, -0.32, +0.14),  # lit outline
        'O': make_jappa_color(base, -0.45, +0.18),  # dark outline
    }

def raw_batter_ramp(base):
    return {
        'f': make_jappa_color(base, +0.12, -0.22),  # glossy specular
        'e': make_jappa_color(base, +0.06, -0.10),  # light
        'd': make_jappa_color(base,  0.00,  0.00),  # midtone
        'c': make_jappa_color(base, -0.09, +0.06),  # mid-shadow
        'b': make_jappa_color(base, -0.19, +0.12),  # shadow
        'a': make_jappa_color(base, -0.34, +0.16),  # lit rim outline
        'k': make_jappa_color(base, -0.46, +0.20),  # shaded rim outline
    }

# ============================================================
# 4. PER-TEXTURE AUTOMATED UPGRADERS (13 TEXTURES)
# ============================================================
def upgrade_raw(old_im):
    base = median_rgb(old_im, [(x, y) for y in range(6, 9) for x in range(2, 14)])
    pal = {k: hex_to_rgba(v) for k, v in PAN_PAL.items()}
    pal.update(raw_batter_ramp(base))
    return render_template(TEMPLATES["raw"], pal)

def upgrade_model(old_im):
    base = median_rgb(old_im, [(x, y) for y in range(5, 9) for x in range(2, 14)])
    pal = {k: hex_to_rgba(v) for k, v in PAN_PAL.items()}
    pal.update({
        'h': make_jappa_color(base, +0.22, -0.16),
        'l': make_jappa_color(base, +0.12, -0.08),
        'b': make_jappa_color(base,  0.00,  0.00),
        'm': make_jappa_color(base, -0.12, +0.06),
        's': make_jappa_color(base, -0.24, +0.12),
        'u': make_jappa_color(base, -0.32, +0.14),
        'o': make_jappa_color(base, -0.46, +0.18),
    })
    return render_template(TEMPLATES["model"], pal)

def upgrade_jiggy(old_im):
    top = median_rgb(old_im, [(x, y) for y in range(4, 7) for x in range(4, 12)])
    body = median_rgb(old_im, [(x, y) for y in range(10, 13) for x in range(4, 12)])
    pal = {
        'w': make_jappa_color(top,  +0.20, -0.14),
        'v': make_jappa_color(top,  +0.10, -0.06),
        'u': make_jappa_color(top,   0.00,  0.00),
        't': make_jappa_color(top,  -0.12, +0.06),
        'T': make_jappa_color(top,  -0.24, +0.12),
        'r': make_jappa_color(top,  -0.16, +0.08),
        'o': make_jappa_color(top,  -0.34, +0.16),
        'O': make_jappa_color(top,  -0.48, +0.20),
        'h': make_jappa_color(body, +0.14, -0.26),
        'l': make_jappa_color(body, +0.06, -0.12),
        'p': make_jappa_color(body,  0.00,  0.00),
        'b': make_jappa_color(body, -0.14, +0.08),
        'B': make_jappa_color(body, -0.26, +0.14),
    }
    return render_template(TEMPLATES["jiggy"], pal)

def upgrade_roll(old_im):
    sponge = median_rgb(old_im, [(x, y) for y in range(2, 7) for x in range(7, 14) if old_im.getpixel((x, y))[3] > 128])
    cream = median_rgb(old_im, [(x, y) for y in range(11, 13) for x in range(2, 6)])
    pal = {
        'h': make_jappa_color(sponge, +0.22, -0.18),
        'l': make_jappa_color(sponge, +0.11, -0.08),
        'b': make_jappa_color(sponge,  0.00,  0.00),
        'm': make_jappa_color(sponge, -0.13, +0.06),
        's': make_jappa_color(sponge, -0.26, +0.12),
        'e': make_jappa_color(sponge, -0.18, +0.08),
        'o': make_jappa_color(sponge, -0.34, +0.16),
        'O': make_jappa_color(sponge, -0.50, +0.20),
        'W': make_jappa_color(cream,  +0.04, -0.04),
        'w': make_jappa_color(cream,  -0.06, +0.04),
        'c': make_jappa_color(cream,  -0.18, +0.10),
    }
    return render_template(TEMPLATES["roll"], pal)

def build_cake_from_colors(top, base, dot_color=None):
    """Generate a JAPPA decorated cake icon directly from TEMPLATES['cake'] using explicit RGB colors."""
    top = harmonize_jappa_cream(top)
    base = harmonize_jappa_sponge_base(base)
    pal = {
        'H': make_jappa_color(top,  +0.06, -0.06),  # bright cream peak
        'B': make_jappa_color(top,  -0.02, +0.02),  # soft cream swirl ridge
        'D': make_jappa_color(top,  -0.08, +0.06),  # cream front shade & drips
        'o': make_jappa_color(top,  -0.18, +0.10),  # 1px top frosting rim
        'L': make_jappa_color(base, +0.08, -0.05),  # bright left-center sponge
        'M': make_jappa_color(base,  0.00,  0.00),  # mid sponge
        'S': make_jappa_color(base, -0.10, +0.05),  # right-center sponge
        'J': make_jappa_color(base, -0.20, +0.09),  # deep right sponge / under-drip shadow
        'O': make_jappa_color(base, -0.36, +0.14),  # far-left outline
        'P': make_jappa_color(base, -0.48, +0.18),  # far-right & bottom outline
    }
    if dot_color is not None:
        pal['r'] = make_jappa_color(dot_color, +0.08, -0.04)
    else:
        pal['r'] = pal['B']
    return render_template(TEMPLATES["cake"], pal)

def upgrade_cake(old_im):
    top = median_rgb(old_im, [(x, y) for y in range(4, 7) for x in range(5, 11)])
    base = median_rgb(old_im, [(x, y) for y in range(11, 13) for x in range(4, 12)])
    # Scan top oval for saturated contrasting dots (catches redvelvet crumbs as well as berry dots)
    top_dots = [
        old_im.getpixel((x, y))[:3]
        for y in range(2, 8) for x in range(3, 13)
        if old_im.getpixel((x, y))[3] >= 128
        and color_dist(old_im.getpixel((x, y))[:3], top) > 55.0
        and rgb_to_hsv_deg(*old_im.getpixel((x, y))[:3])[1] > 0.25
    ]
    if len(top_dots) >= 2:
        rs = sorted(c[0] for c in top_dots)
        gs = sorted(c[1] for c in top_dots)
        bs = sorted(c[2] for c in top_dots)
        m = len(rs) // 2
        dot_color = (rs[m], gs[m], bs[m])
        has_dots = True
    else:
        dot_coords = [(6, 3), (9, 3), (4, 4), (11, 4), (4, 6), (11, 6), (6, 7), (9, 7)]
        dot_color = median_rgb(old_im, dot_coords)
        has_dots = color_dist(dot_color, top) > 45.0

    return build_cake_from_colors(top, base, dot_color if has_dots else None)

def upgrade_slices(old_im):
    glaze = harmonize_jappa_cream(median_rgb(old_im, [(x, y) for y in range(4, 7) for x in range(4, 9)]))
    sponge = harmonize_jappa_sponge_base(median_rgb(old_im, [(x, y) for y in range(10, 12) for x in range(6, 11)]))
    _, gs, gv = rgb_to_hsv_deg(*glaze)
    if gv > 0.78:
        cream_base = glaze
    else:
        # Use a subtle lighter tint of the sponge instead of forcing lavender-white
        cream_base = make_jappa_color(sponge, +0.10, -0.08)[:3]

    # Detect saturated topping dots (e.g., classic strawberry dots on vanilla cake_slices)
    top_dots = [
        old_im.getpixel((x, y))[:3]
        for y in range(3, 8) for x in range(3, 11)
        if old_im.getpixel((x, y))[3] >= 128
        and color_dist(old_im.getpixel((x, y))[:3], glaze) > 70.0
        and rgb_to_hsv_deg(*old_im.getpixel((x, y))[:3])[1] > 0.35
    ]
    if len(top_dots) >= 2:
        rs = sorted(c[0] for c in top_dots)
        gs_l = sorted(c[1] for c in top_dots)
        bs = sorted(c[2] for c in top_dots)
        m = len(rs) // 2
        dot_col = (rs[m], gs_l[m], bs[m])
        dot_rgba = make_jappa_color(dot_col, +0.06, -0.04)
        grid = list(TEMPLATES["slices"])
        grid[4] = "...ohfrgo......."
        grid[6] = "..ohffgrggo....."
    else:
        dot_rgba = make_jappa_color(glaze, +0.04, -0.04)
        grid = TEMPLATES["slices"]

    pal = {
        'h': make_jappa_color(glaze,  +0.14, -0.10),
        'f': make_jappa_color(glaze,  +0.04, -0.04),
        'g': make_jappa_color(glaze,  -0.08, +0.05),
        'G': make_jappa_color(glaze,  -0.20, +0.10),
        'o': make_jappa_color(glaze,  -0.38, +0.14),
        'L': make_jappa_color(sponge, +0.12, -0.08),
        'M': make_jappa_color(sponge,  0.00,  0.00),
        'S': make_jappa_color(sponge, -0.16, +0.08),
        'O': make_jappa_color(sponge, -0.46, +0.16),
        'W': make_jappa_color(cream_base, +0.05, -0.05),
        'C': make_jappa_color(cream_base, -0.12, +0.06),
        'r': dot_rgba,
    }
    return render_template(grid, pal)

# --- Sponge Variant Upgraders (7) ---
def upgrade_sponge(old_im):
    base = harmonize_jappa_sponge_base(median_rgb(old_im, [(x, y) for y in range(4, 11) for x in range(4, 12)]))
    pal = {
        'h': make_jappa_color(base, +0.12, -0.18),  # sparse bright sponge crumb highlight
        'l': make_jappa_color(base,  0.00,  0.00),
        'b': make_jappa_color(base,  0.00,  0.00),  # main sponge base (aligned with placed block)
        'm': make_jappa_color(base, -0.11, +0.06),  # soft darker sponge pores & gentle wrap
        's': make_jappa_color(base, -0.24, +0.10),  # lower-right edge shadow
        'o': make_jappa_color(base, -0.36, +0.12),  # upper 1px baked outline
        'O': make_jappa_color(base, -0.48, +0.16),  # lower/bottom 1px baked outline
    }
    return render_template(TEMPLATES["sponge"], pal)

def upgrade_sponge_base(old_im):
    base = median_rgb(old_im, [(x, y) for y in range(8, 11) for x in range(4, 12)])
    pal = sponge_ramp(base)
    pal.update({
        'h': make_jappa_color(base, +0.25, -0.18),  # brighter lit top-left of diamond sheet
        'l': make_jappa_color(base, +0.14, -0.09),  # lit top surface
        'd': make_jappa_color(base, -0.22, +0.10),  # crisp JAPPA front-left bevel edge
        'D': make_jappa_color(base, -0.30, +0.14),  # crisp JAPPA front-right bevel edge
        'm': make_jappa_color(base, -0.14, +0.06),  # shaded left side thickness
        's': make_jappa_color(base, -0.24, +0.12),  # shaded right side thickness
    })
    return render_template(TEMPLATES["sponge_base"], pal)

def upgrade_sponge_model(old_im):
    base = harmonize_jappa_sponge_base(median_rgb(old_im, [(x, y) for y in range(3, 8) for x in range(4, 12)]))
    pal = {k: hex_to_rgba(v) for k, v in PAN_PAL.items()}
    pal.update({
        'h': make_jappa_color(base, +0.12, -0.18),  # sparse bright sponge crumb
        'b': make_jappa_color(base,  0.00,  0.00),  # main sponge base
        'm': make_jappa_color(base, -0.11, +0.06),  # soft darker sponge pores
        'o': make_jappa_color(base, -0.36, +0.12),  # upper 1px outline
        'O': make_jappa_color(base, -0.48, +0.16),  # right/lower 1px outline
    })
    return render_template(TEMPLATES["sponge_model"], pal)

def upgrade_sponge_raw(old_im):
    base = median_rgb(old_im, [(x, y) for y in range(5, 8) for x in range(4, 12)])
    pal = {k: hex_to_rgba(v) for k, v in PAN_PAL.items()}
    pal.update(raw_batter_ramp(base))
    return render_template(TEMPLATES["sponge_raw"], pal)

def upgrade_sponge_plate_model(old_im):
    base = median_rgb(old_im, [(x, y) for y in range(9, 12) for x in range(2, 14)])
    pal = {k: hex_to_rgba(v) for k, v in PAN_PAL.items()}
    pal.update(sponge_ramp(base))
    return render_template(TEMPLATES["sponge_plate_model"], pal)

def upgrade_sponge_plate_raw(old_im):
    base = median_rgb(old_im, [(x, y) for y in range(10, 12) for x in range(2, 14)])
    pal = {k: hex_to_rgba(v) for k, v in PAN_PAL.items()}
    pal.update(raw_batter_ramp(base))
    return render_template(TEMPLATES["sponge_plate_raw"], pal)

def upgrade_sponge_slices(old_im):
    base = harmonize_jappa_sponge_base(median_rgb(old_im, [(x, y) for y in range(4, 7) for x in range(4, 9)]))
    pal = sponge_ramp(base)
    pal.update({
        'h': make_jappa_color(base, +0.14, -0.18),  # sparse bright crumb highlight
        'b': make_jappa_color(base,  0.00,  0.00),  # main sponge body
        'm': make_jappa_color(base, -0.11, +0.06),  # soft darker sponge pore
        'e': make_jappa_color(base, -0.18, +0.08),  # soft bevel edge (lit)
        'E': make_jappa_color(base, -0.26, +0.12),  # soft bevel edge (shaded)
        'L': make_jappa_color(base, +0.06, -0.04),  # lit cut side face
        'M': make_jappa_color(base, -0.09, +0.05),  # mid cut side face
    })
    return render_template(TEMPLATES["sponge_slices"], pal)


# --- Mousse & Muffin Variant Upgraders (5) ---
def mousse_ramp(base):
    """Silky, glossy JAPPA ramp for chilled mousse (distinct from matte sponge)."""
    return {
        'G': make_jappa_color(base, +0.26, -0.45),  # crisp glossy specular sheen
        'h': make_jappa_color(base, +0.16, -0.22),  # bright silky highlight
        'l': make_jappa_color(base, +0.08, -0.10),  # lit mousse
        'b': make_jappa_color(base,  0.00,  0.00),  # midtone mousse
        'm': make_jappa_color(base, -0.13, +0.04),  # shaded mousse
        's': make_jappa_color(base, -0.26, +0.08),  # deep shadow mousse
        'e': make_jappa_color(base, -0.09, +0.03),  # subtle lit top-rim arc
        'E': make_jappa_color(base, -0.18, +0.06),  # subtle shaded top-rim arc
        'o': make_jappa_color(base, -0.36, +0.10),  # lit outline
        'O': make_jappa_color(base, -0.48, +0.14),  # dark outline
    }

def upgrade_mousse(old_im):
    base = median_rgb(old_im, [(x, y) for y in range(3, 10) for x in range(4, 12)])
    pal = {
        'o': make_jappa_color(base, -0.34, +0.10),  # crisp upper 1px outline
        'O': make_jappa_color(base, -0.48, +0.14),  # crisp lower & bottom 1px outline
        't': make_jappa_color(base, -0.05, +0.02),  # misty highlight ribbon
        'T': make_jappa_color(base, -0.11, +0.05),  # main velvety top
        'u': make_jappa_color(base, -0.16, +0.07),  # misty valley
        'D': make_jappa_color(base, -0.22, +0.09),  # symmetric 1px top/side dividing arc
        '0': make_jappa_color(base, +0.12, -0.18),  # bright silky highlight
        '1': make_jappa_color(base, +0.06, -0.08),  # main bright silky mousse
        '2': make_jappa_color(base, -0.02, +0.02),  # right-side soft shade
        'L': make_jappa_color(base, -0.25, +0.10),  # deeper base center
        'M': make_jappa_color(base, -0.34, +0.12),  # deeper base right/edges
    }
    return render_template(TEMPLATES["mousse"], pal)

def upgrade_mousse_model(old_im):
    base = median_rgb(old_im, [(x, y) for y in range(3, 8) for x in range(4, 12)])
    pal = {k: hex_to_rgba(v) for k, v in PAN_PAL.items()}
    pal.update({
        'o': make_jappa_color(base, -0.34, +0.10),  # crisp upper 1px outline
        't': make_jappa_color(base, -0.05, +0.02),  # misty highlight ribbon
        'T': make_jappa_color(base, -0.11, +0.05),  # main velvety top
        'u': make_jappa_color(base, -0.16, +0.07),  # misty valley
        'D': make_jappa_color(base, -0.22, +0.09),  # symmetric 1px dividing arc
        'a': make_jappa_color(base, +0.12, -0.18),  # bright silky mousse side highlight
        'b': make_jappa_color(base, +0.06, -0.08),  # main bright silky mousse side
        'c': make_jappa_color(base, -0.02, +0.02),  # right-side soft mousse shade
    })
    return render_template(TEMPLATES["mousse_model"], pal)

def upgrade_mousse_raw(old_im):
    base = median_rgb(old_im, [(x, y) for y in range(5, 8) for x in range(4, 12)])
    pal = {k: hex_to_rgba(v) for k, v in PAN_PAL.items()}
    pal.update(mousse_ramp(base))
    return render_template(TEMPLATES["mousse_raw"], pal)

def upgrade_muffin(old_im):
    top_dome = median_rgb(old_im, [(x, y) for y in range(2, 6) for x in range(4, 11)])
    lower_dome = median_rgb(old_im, [(x, y) for y in range(7, 9) for x in range(3, 13)])
    # Preserve two-tone frosted muffins (e.g., red velvet: white frosting cap + red velvet base)
    if color_dist(top_dome, lower_dome) > 85.0:
        chunk = median_rgb(old_im, [(5, 4), (9, 3), (8, 5), (9, 5)])
        has_chunks = color_dist(chunk, top_dome) > 35.0
        pal = {k: hex_to_rgba(v) for k, v in LINER_PAL.items()}
        pal.update({
            'h': make_jappa_color(top_dome, +0.16, -0.18),
            'l': make_jappa_color(top_dome, +0.08, -0.08),
            'b': make_jappa_color(top_dome,  0.00,  0.00),
            'm': make_jappa_color(top_dome, -0.12, +0.05),
            's': make_jappa_color(top_dome, -0.22, +0.08),
            'o': make_jappa_color(top_dome, -0.34, +0.10),
            'O': make_jappa_color(top_dome, -0.44, +0.14),
            'H': make_jappa_color(lower_dome, +0.16, -0.14),
            'L': make_jappa_color(lower_dome, +0.08, -0.06),
            'B': make_jappa_color(lower_dome,  0.00,  0.00),
            'M': make_jappa_color(lower_dome, -0.14, +0.06),
            'S': make_jappa_color(lower_dome, -0.26, +0.10),
            'R': make_jappa_color(lower_dome, -0.42, +0.16),
            'x': make_jappa_color(chunk, -0.04, +0.04) if has_chunks else make_jappa_color(lower_dome, -0.10, +0.06),
        })
        grid = [
            "................",
            ".....oooooO.....",
            "....ohllbbbO....",
            "...ohllbbxbbO...",
            "..ohlxbbbbbbmO..",
            ".ohllbbbxxbbmmO.",
            ".RHLlbblbbbBMMR.",
            "..RHLbBbbBBMMR..",
            "..RMHBBBBMMMSR..",
            "...kMMBBBBMMSK..",
            "....KfmcdmcK....",
            "....KfdcdcaK....",
            "....KfdcdcaK....",
            ".....KKdcKK.....",
            ".......KK.......",
            "................",
        ]
        return render_template(grid, pal)

    dome = median_rgb(old_im, [(x, y) for y in range(3, 8) for x in range(4, 12)])
    chunk = median_rgb(old_im, [(5, 4), (9, 3), (8, 5), (9, 5)])
    has_chunks = color_dist(chunk, dome) > 35.0
    pal = {k: hex_to_rgba(v) for k, v in LINER_PAL.items()}
    pal.update({
        'h': make_jappa_color(dome, +0.18, -0.22),
        'l': make_jappa_color(dome, +0.09, -0.10),
        'b': make_jappa_color(dome,  0.00,  0.00),
        'm': make_jappa_color(dome, -0.13, +0.06),
        's': make_jappa_color(dome, -0.26, +0.10),
        'o': make_jappa_color(dome, -0.36, +0.12),
        'O': make_jappa_color(dome, -0.48, +0.16),
        'x': make_jappa_color(chunk, -0.04, +0.04) if has_chunks else make_jappa_color(dome, -0.13, +0.06),
    })
    return render_template(TEMPLATES["muffin"], pal)

def upgrade_muffin_raw(old_im):
    batter = median_rgb(old_im, [(5, 7), (6, 7), (7, 7), (8, 7), (9, 7), (6, 8), (7, 8)])
    pal = {k: hex_to_rgba(v) for k, v in LINER_PAL.items()}
    pal.update({
        'p': make_jappa_color(batter, +0.08, -0.16),  # glossy raw batter highlight
        'q': make_jappa_color(batter,  0.00,  0.00),  # raw batter midtone
        'r': make_jappa_color(batter, -0.12, +0.08),  # raw batter shaded edge
    })
    return render_template(TEMPLATES["muffin_raw"], pal)

MOUSSE_MUFFIN_UPGRADERS = {
    "mousse":       ("mousse_{flavor}.png",       upgrade_mousse),
    "mousse_model": ("mousse_{flavor}_model.png", upgrade_mousse_model),
    "mousse_raw":   ("mousse_{flavor}_raw.png",   upgrade_mousse_raw),
    "muffin":       ("muffin_{flavor}.png",       upgrade_muffin),
    "muffin_raw":   ("muffin_{flavor}_raw.png",   upgrade_muffin_raw),
}


# --- Extra Dessert & Ingredient Upgraders (5) ---
def upgrade_cream(old_im):
    base = median_rgb(old_im, [(x, y) for y in range(4, 9) for x in range(3, 12)])
    _, bs, bv = rgb_to_hsv_deg(*base)
    # Dark creams (chocolate, coffee) and rich saturated custards: preserve full base color instead of washing to pastel
    if bv < 0.65 or bs >= 0.45:
        pal = {
            'W': make_jappa_color(base, +0.24, -0.22),
            'h': make_jappa_color(base, +0.14, -0.10),
            'l': make_jappa_color(base, +0.04, -0.02),
            'b': make_jappa_color(base, -0.08, +0.06),
            'd': make_jappa_color(base, -0.14, +0.10),
            'o': make_jappa_color(base, -0.26, +0.14),
        }
        return render_template(TEMPLATES["cream"], pal)
    rim = median_rgb(old_im, [(x, y) for y in range(2, 11) for x in range(1, 14) if old_im.getpixel((x, y))[3] > 128 and rgb_to_hsv_deg(*old_im.getpixel((x, y))[:3])[1] > 0.25])
    # Use rim hue with soft pastel saturation for cream ramp
    rh, rs, rv = rgb_to_hsv_deg(*rim)
    tint_base = hsv_deg_to_rgb(rh, min(rs * 0.42, 0.32), 0.90)[:3]
    pal = {
        'W': make_jappa_color(tint_base, +0.10, -0.24),  # creamy near-white peak
        'h': make_jappa_color(tint_base, +0.05, -0.14),  # bright pastel cream
        'l': make_jappa_color(tint_base, -0.02, -0.04),  # cream midtone
        'b': make_jappa_color(tint_base, -0.12, +0.10),  # cream soft shadow fold
        'd': make_jappa_color(tint_base, -0.18, +0.18),  # cream droplet outline
        'o': make_jappa_color(tint_base, -0.32, +0.26),  # soft colored outline
    }
    return render_template(TEMPLATES["cream"], pal)

def upgrade_brownie_raw(old_im):
    # Brownie batter sits lower in the square pan (y=8..9)
    base = median_rgb(old_im, [(x, y) for y in range(8, 10) for x in range(2, 14)])
    pal = {k: hex_to_rgba(v) for k, v in PAN_PAL.items()}
    pal.update(raw_batter_ramp(base))
    return render_template(TEMPLATES["raw"], pal)

def upgrade_brownie_model(old_im):
    # Baked brownie sits at y=6..8 in the square pan
    base = median_rgb(old_im, [(x, y) for y in range(6, 9) for x in range(2, 14)])
    pal = {k: hex_to_rgba(v) for k, v in PAN_PAL.items()}
    pal.update({
        'h': make_jappa_color(base, +0.22, -0.16),
        'l': make_jappa_color(base, +0.12, -0.08),
        'b': make_jappa_color(base,  0.00,  0.00),
        'm': make_jappa_color(base, -0.12, +0.06),
        's': make_jappa_color(base, -0.24, +0.12),
        'u': make_jappa_color(base, -0.32, +0.14),
        'o': make_jappa_color(base, -0.46, +0.18),
    })
    return render_template(TEMPLATES["model"], pal)

def upgrade_pie(old_im):
    fill = median_rgb(old_im, [(x, y) for y in range(6, 10) for x in range(4, 12)])
    pal = {k: hex_to_rgba(v) for k, v in CRUST_PAL.items()}
    pal.update({
        'H': make_jappa_color(fill, +0.22, -0.24),  # top cut-lip bright highlight
        'h': make_jappa_color(fill, +0.14, -0.14),  # plump center filling light
        'l': make_jappa_color(fill, +0.06, -0.06),  # mid-light filling
        'b': make_jappa_color(fill, -0.02,  0.00),  # outer-ring filling midtone
        'm': make_jappa_color(fill, -0.12, +0.12),  # exposed left cut-wall rich filling
        's': make_jappa_color(fill, -0.24, +0.16),  # shaded cut-wall filling
        'S': make_jappa_color(fill, -0.34, +0.18),  # deepest inner-corner crease
    })
    return render_template(TEMPLATES["pie"], pal)

def icecream_ramp(base):
    return {
        'W': make_jappa_color(base, +0.16, -0.26),  # creamy highlight
        'h': make_jappa_color(base, +0.08, -0.14),  # bright scoop
        'l': make_jappa_color(base, +0.02, -0.04),  # mid-light scoop
        'b': make_jappa_color(base, -0.06, +0.04),  # midtone scoop
        'm': make_jappa_color(base, -0.16, +0.10),  # shaded scoop
        's': make_jappa_color(base, -0.26, +0.14),  # deep shadow scoop
        'o': make_jappa_color(base, -0.30, +0.16),  # lit outline
        'O': make_jappa_color(base, -0.44, +0.20),  # dark outline
    }

def upgrade_icecream(old_im):
    base = median_rgb(old_im, [(x, y) for y in range(4, 11) for x in range(4, 12)])
    return render_template(TEMPLATES["icecream"], icecream_ramp(base))

def upgrade_iron_bowl_batter(old_im):
    base = median_rgb(old_im, [(x, y) for y in range(5, 8) for x in range(4, 12)])
    pal = {k: hex_to_rgba(v) for k, v in PAN_PAL.items()}
    pal.update(raw_batter_ramp(base))
    return render_template(TEMPLATES["iron_bowl_batter"], pal)

def upgrade_cookie_icecream(old_im):
    base = median_rgb(old_im, [(x, y) for y in range(2, 8) for x in range(4, 12)])
    pal = {k: hex_to_rgba(v) for k, v in COOKIE_PAL.items()}
    pal.update(icecream_ramp(base))
    return render_template(TEMPLATES["cookie_icecream"], pal)

EXTRA_UPGRADERS = {
    "cream":            ("cream_{flavor}.png",            upgrade_cream),
    "pie":              ("pie_{flavor}.png",              upgrade_pie),
    "icecream":         ("icecream_{flavor}.png",         upgrade_icecream),
    "iron_bowl_batter": ("iron_bowl_batter_{flavor}.png", upgrade_iron_bowl_batter),
    "cookie_icecream":  ("cookie_icecream_{flavor}.png",  upgrade_cookie_icecream),
}

CAKE_UPGRADERS = {
    "raw":    ("jiggy_cake_{flavor}_raw.png",   upgrade_raw),
    "cake":   ("cake_{flavor}.png",             upgrade_cake),
    "roll":   ("cake_{flavor}_roll.png",        upgrade_roll),
    "slices": ("cake_{flavor}_slices.png",      upgrade_slices),
    "jiggy":  ("jiggy_cake_{flavor}.png",       upgrade_jiggy),
    "model":  ("jiggy_cake_{flavor}_model.png", upgrade_model),
}

SPONGE_UPGRADERS = {
    "sponge":             ("cake_sponge_{flavor}.png",             upgrade_sponge),
    "sponge_base":        ("cake_sponge_{flavor}_base.png",        upgrade_sponge_base),
    "sponge_model":       ("cake_sponge_{flavor}_model.png",       upgrade_sponge_model),
    "sponge_raw":         ("cake_sponge_{flavor}_raw.png",         upgrade_sponge_raw),
    "sponge_plate_model": ("cake_sponge_{flavor}_plate_model.png", upgrade_sponge_plate_model),
    "sponge_plate_raw":   ("cake_sponge_{flavor}_plate_raw.png",   upgrade_sponge_plate_raw),
    "sponge_slices":      ("cake_sponge_{flavor}_slices.png",      upgrade_sponge_slices),
}

BATCH_FLAVORS = [
    "chocolate", "coffee", "carrot", "pumpkin", "redvelvet", "tea",
    "apple", "melon", "caramel", "vanilla", "milk", "cream",
    "harvest", "schwarzwald", "cheese",
]

def upgrade_empty_container(template_key):
    def _fn(_old_im):
        pal = {k: hex_to_rgba(v) for k, v in PAN_PAL.items()}
        return render_template(TEMPLATES[template_key], pal)
    return _fn

def remap_legacy_pan_palette(im):
    """Losslessly remap steel-blue pan/cup pixels (cake & souffle packs) to vanilla-iron PAN_PAL."""
    lut = {hex_to_rgba(LEGACY_STEEL_PAN_PAL[k]): hex_to_rgba(PAN_PAL[k]) for k in PAN_PAL}
    # Extended steel-blue shades used by souffle ramekin textures
    lut.update({
        hex_to_rgba("#566078"): hex_to_rgba("#5d6068"),
        hex_to_rgba("#727e99"): hex_to_rgba("#7a7d85"),
        hex_to_rgba("#8f9cb8"): hex_to_rgba("#9699a1"),
        hex_to_rgba("#aebad1"): hex_to_rgba("#b5b8bf"),
        hex_to_rgba("#d0daeb"): hex_to_rgba("#d6d8dc"),
        hex_to_rgba("#eef3fa"): hex_to_rgba("#f0f1f4"),
    })
    out = im.convert("RGBA").copy()
    px = out.load()
    for y in range(out.height):
        for x in range(out.width):
            c = px[x, y]
            if c in lut:
                px[x, y] = lut[c]
    return out

SPECIAL_TARGETS = {
    "cake_roll.png":               upgrade_roll,
    "cake_slices.png":             upgrade_slices,
    "jiggy_cake.png":              upgrade_jiggy,
    "jiggy_cake_model.png":        upgrade_model,
    "jiggy_cake_raw.png":          upgrade_raw,
    "cake_sponge.png":             upgrade_sponge,
    "cake_sponge_base.png":        upgrade_sponge_base,
    "cake_sponge_model.png":       upgrade_sponge_model,
    "cake_sponge_raw.png":         upgrade_sponge_raw,
    "cake_sponge_plate_model.png": upgrade_sponge_plate_model,
    "cake_sponge_plate_raw.png":   upgrade_sponge_plate_raw,
    "cake_sponge_slices.png":      upgrade_sponge_slices,
    "muffin.png":                  upgrade_muffin,
    "muffin_raw.png":              upgrade_muffin_raw,
    "iron_bowl_batter.png":        upgrade_iron_bowl_batter,
    "iron_bowl_batter_red.png":    upgrade_iron_bowl_batter,
    "iron_bowl_cheese.png":        upgrade_iron_bowl_batter,
    "iron_bowl_egg.png":           upgrade_iron_bowl_batter,
    "cake_cheese_raw.png":         upgrade_sponge_raw,
    "cake_cheese_model.png":       upgrade_sponge_model,
    "brownie_raw.png":             upgrade_brownie_raw,
    "brownie_model.png":           upgrade_brownie_model,
    "tiramisu_raw.png":            upgrade_raw,
    "tiramisu_model.png":          upgrade_model,
    "custard.png":                 upgrade_cream,
    # Empty iron molds & bowls aligned with PAN_PAL
    "iron_bowl.png":               upgrade_empty_container("iron_bowl"),
    "cake_model.png":              upgrade_empty_container("cake_model"),
    "cake_model_square.png":       upgrade_empty_container("cake_model_square"),
    "cake_model_plate.png":        upgrade_empty_container("cake_model_plate"),
    "small_model.png":             upgrade_empty_container("small_model"),
    "mixing_bowl.png":             upgrade_empty_container("mixing_bowl"),
    "mooncake_model.png":          upgrade_empty_container("mooncake_model"),
}

def _save_preview_sheet(results, out_path, label_strip=""):
    scale = 12
    cell = 16 * scale
    pad = 20
    cols = len(results)
    sheet = Image.new("RGBA", (cols * (cell + pad) + pad, 2 * (cell + pad + 24) + pad + 20), (35, 39, 46, 255))
    draw = ImageDraw.Draw(sheet)
    for c, (fname, o_im, n_im) in enumerate(results):
        x0 = pad + c * (cell + pad)
        short = fname[:-4].replace(label_strip, "sponge") if label_strip else fname[:-4]
        for row_idx, (prefix, img, col_txt) in enumerate([
            ("OLD", o_im, (210, 210, 210, 255)),
            ("NEW", n_im, (130, 230, 170, 255)),
        ]):
            y0 = pad + row_idx * (cell + pad + 24)
            draw.text((x0, y0), f"{prefix}: {short}", fill=col_txt)
            for yy in range(0, cell, 12):
                for xx in range(0, cell, 12):
                    col = (205, 205, 205, 255) if ((xx // 12 + yy // 12) % 2 == 0) else (165, 165, 165, 255)
                    draw.rectangle([x0 + xx, y0 + 20 + yy, x0 + xx + 11, y0 + 20 + yy + 11], fill=col)
            sheet.alpha_composite(img.resize((cell, cell), Image.NEAREST), (x0, y0 + 20))
    os.makedirs(os.path.dirname(os.path.abspath(out_path)), exist_ok=True)
    sheet.save(out_path)
    print(f"[PREVIEW] {out_path}")

def _process_one(fname, fn, in_dir, out_dir):
    in_path = os.path.join(in_dir, fname)
    if not os.path.exists(in_path):
        return None
    old_im = Image.open(in_path).convert("RGBA")
    new_im = fn(old_im)
    out_path = os.path.join(out_dir, fname)
    new_im.save(out_path)
    colors = len([c for c in set(new_im.getdata()) if c[3] > 0])
    orig_alpha = [(x, y) for y in range(16) for x in range(16) if old_im.getpixel((x, y))[3] >= 128]
    new_alpha = [(x, y) for y in range(16) for x in range(16) if new_im.getpixel((x, y))[3] >= 128]
    adiff = len(set(orig_alpha) ^ set(new_alpha))
    print(f"[OK] {fname}: {new_im.size}, {colors} colors, alpha_diff={adiff}")
    return (fname, old_im, new_im)

def upgrade_flavor(flavor, in_dir, out_dir, mode="all", save_preview=True, preview_dir=None):
    os.makedirs(out_dir, exist_ok=True)
    if mode == "cake":
        target_map = CAKE_UPGRADERS
        preview_name = f"cake_{flavor}_auto_preview.png"
    elif mode == "sponge":
        target_map = SPONGE_UPGRADERS
        preview_name = f"cake_sponge_{flavor}_jappa_preview.png"
    elif mode == "mousse_muffin":
        target_map = MOUSSE_MUFFIN_UPGRADERS
        preview_name = f"mousse_muffin_{flavor}_jappa_preview.png"
    elif mode == "extra":
        target_map = EXTRA_UPGRADERS
        preview_name = f"extra_{flavor}_jappa_preview.png"
    else:
        target_map = {**CAKE_UPGRADERS, **SPONGE_UPGRADERS, **MOUSSE_MUFFIN_UPGRADERS, **EXTRA_UPGRADERS}
        preview_name = f"all_{flavor}_auto_preview.png"

    results = []
    for key, (pattern, fn) in target_map.items():
        fname = pattern.format(flavor=flavor)
        res = _process_one(fname, fn, in_dir, out_dir)
        if res is None:
            print(f"[SKIP] Missing {fname}")
        else:
            results.append(res)

    if save_preview and results:
        pdir = preview_dir or out_dir
        _save_preview_sheet(results, os.path.join(pdir, preview_name), f"cake_sponge_{flavor}")
    return results

def upgrade_batch(in_dir, out_dir, include_handcrafted=False, save_preview=False, preview_dir=None):
    os.makedirs(out_dir, exist_ok=True)
    flavors = (["berry", "lemon"] if include_handcrafted else []) + BATCH_FLAVORS
    all_upgraders = {**CAKE_UPGRADERS, **SPONGE_UPGRADERS, **MOUSSE_MUFFIN_UPGRADERS, **EXTRA_UPGRADERS}
    processed = {}
    for fl in flavors:
        fl_results = []
        for _, (pattern, fn) in all_upgraders.items():
            fname = pattern.format(flavor=fl)
            if fname in processed:
                continue
            res = _process_one(fname, fn, in_dir, out_dir)
            if res is not None:
                processed[fname] = res
                fl_results.append(res)
        if save_preview and fl_results:
            pdir = preview_dir or out_dir
            _save_preview_sheet(fl_results, os.path.join(pdir, f"all_{fl}_auto_preview.png"), f"cake_sponge_{fl}")

    special_results = []
    for fname, fn in SPECIAL_TARGETS.items():
        if fname in processed:
            continue
        res = _process_one(fname, fn, in_dir, out_dir)
        if res is not None:
            processed[fname] = res
            special_results.append(res)
    if save_preview and special_results:
        pdir = preview_dir or out_dir
        _save_preview_sheet(special_results, os.path.join(pdir, "all_special_auto_preview.png"))

    print(f"[BATCH DONE] Generated {len(processed)} textures into {out_dir}")
    return processed

def main():
    parser = argparse.ArgumentParser(description="Coffee Workshop JAPPA Dessert Texture Upgrader")
    parser.add_argument("args", nargs="+", help="<flavor> <in_dir> <out_dir>, or with --batch: <in_dir> <out_dir>")
    parser.add_argument("--batch", action="store_true", help="Upgrade all Coffee Workshop flavors and special-named series")
    parser.add_argument("--include-handcrafted", action="store_true", help="With --batch, also regenerate berry and lemon")
    parser.add_argument("--only", choices=["cake", "sponge", "mousse_muffin", "extra", "all"], default="all")
    parser.add_argument("--no-preview", action="store_true", help="Do not save comparison preview PNGs")
    parser.add_argument("--preview-dir", default=None, help="Directory to write comparison preview PNGs")
    parsed = parser.parse_args()

    if parsed.batch:
        if len(parsed.args) != 2:
            parser.error("--batch expects exactly 2 positional arguments: <in_dir> <out_dir>")
        in_dir, out_dir = parsed.args
        upgrade_batch(
            in_dir,
            out_dir,
            include_handcrafted=parsed.include_handcrafted,
            save_preview=not parsed.no_preview and parsed.preview_dir is not None,
            preview_dir=parsed.preview_dir,
        )
    else:
        if len(parsed.args) != 3:
            parser.error("Single-flavor mode expects 3 positional arguments: <flavor> <in_dir> <out_dir>")
        flavor, in_dir, out_dir = parsed.args
        upgrade_flavor(
            flavor,
            in_dir,
            out_dir,
            mode=parsed.only,
            save_preview=not parsed.no_preview,
            preview_dir=parsed.preview_dir,
        )

if __name__ == "__main__":
    main()