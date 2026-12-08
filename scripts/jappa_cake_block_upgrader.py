#!/usr/bin/env python3
"""
Minecraft Placed Cake Block JAPPA Texture Auto-Upgrader (23 Cakes / 92 Textures)
--------------------------------------------------------------------------------
Generates 16x16 JAPPA-style block textures (top, side, inner, bottom) aligned
with vanilla Minecraft 1.20.1 cake geometry (14x14 top/bottom, 14x8 side/inner)
and harmonized with Coffee Workshop's upgraded JAPPA item palettes.

Families covered:
  1. Sponge Cakes (9 flavors x 4 = 36):
     cake_sponge, cake_sponge_{berry,carrot,chocolate,coffee,lemon,pumpkin,redvelvet,tea}
  2. Frosted / Glazed Cakes (6 flavors x 4 = 24):
     cake_berry, cake_carrot, cake_coffee, cake_harvest, cake_lemon, cake_tea
  3. Mousse Cakes (4 flavors x 4 = 16):
     mousse_berry, mousse_chocolate, mousse_coffee, mousse_lemon
  4. Signature Custom Cakes (4 cakes x 4 = 16):
     cake_cheese, cake_redvelvet, cake_schwarzwald, tiramisu

Usage:
    python scripts/jappa_cake_block_upgrader.py <output_dir>
"""

import argparse
import os
from PIL import Image


def hex_rgba(h: str):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), 255)


def build_grid(grid, pal):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = im.load()
    assert len(grid) == 16
    for y, row in enumerate(grid):
        assert len(row) == 16, f"row {y} len {len(row)}"
        for x, ch in enumerate(row):
            if ch != ".":
                px[x, y] = hex_rgba(pal[ch])
    return im


# ============================================================
# 1. VANILLA 1.20.1 JAPPA STRUCTURAL TEMPLATES
# ============================================================

# Exact vanilla 1.20.1 cake_bottom organic baked-crust pore pattern (tones 0..3)
VANILLA_BOTTOM_GRID = [
    "................",
    ".11223221222211.",
    ".12222222222321.",
    ".22211012221212.",
    ".23121111011122.",
    ".22110111111022.",
    ".21111121121123.",
    ".22101111110122.",
    ".23111101111222.",
    ".22211111121221.",
    ".12220111110122.",
    ".22111121011123.",
    ".22211111221222.",
    ".12122322222221.",
    ".11222221232211.",
    "................",
]

# Soft fluffy baked sponge top (14x14, tones 0..4: 0=caramelized corner, 1=rim, 2=crumb shadow/pore, 3=main sponge, 4=fluffy highlight)
SPONGE_TOP_GRID = [
    "................",
    ".01122222222110.",
    ".12333433343321.",
    ".13344332334331.",
    ".23433333333432.",
    ".23332344333332.",
    ".23433333234332.",
    ".23333433333322.",
    ".23233334333432.",
    ".23334333323332.",
    ".23433233334332.",
    ".23333334333332.",
    ".13343333343321.",
    ".12333233333221.",
    ".01122222222110.",
    "................",
]

# Sponge side (14x8, tones 0..4)
SPONGE_SIDE_GRID = [
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    ".12334444443321.",
    ".12344344344321.",
    ".02334443443320.",
    ".01343444434310.",
    ".02334424443320.",
    ".01234444343210.",
    ".01233344333210.",
    ".00111222211100.",
]

# Sponge inner cut cross-section (14x8, tones 0..5: 5=crust rim, 4=lit crumb, 3=mid crumb, 2=crumb pore, 1=layer seam, 0=deep shadow)
SPONGE_INNER_GRID = [
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    ".45555555555554.",
    ".54334323433445.",
    ".53433343323335.",
    ".52112111211215.",
    ".53433234334335.",
    ".53323433323435.",
    ".52333233433225.",
    ".40011001110004.",
]

# Exact vanilla 1.20.1 cake_side dripping frosting + sponge (f0..f3=frosting shadow..highlight, s0..s4=sponge dark..light)
FROSTED_SIDE_GRID = [
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    ".12333333333321.",
    ".12333333333321.",
    ".11233322333211.",
    ".01bc21cc21bc10.",
    ".acddcdedddacca.",
    ".abdeeeeedeedba.",
    ".acdbdeedeeedca.",
    ".aabbbbbbbbbbaa.",
]
# Map symbols for FROSTED_SIDE_GRID: 0..3 -> frosting f0..f3; a..e -> sponge s0..s4

# Exact vanilla 1.20.1 cake_inner frosting cap + cut sponge (0..3=frosting f0..f3, a..f=inner sponge i0..i5)
FROSTED_INNER_GRID = [
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    ".02331220211220.",
    ".2e11ebbbbe2ee2.",
    ".fed2cddcdcddef.",
    ".fdcdccdddeedcf.",
    ".fbaabbbabbbbbf.",
    ".fedddcedbbcdaf.",
    ".fddcdccdcccdcf.",
    ".faabbabbbbaaaf.",
]

# Clean creamy frosted top (derived from vanilla 1.20.1 cake_top: soft rim 1, very subtle swirl 2, bright frosting 3)
FROSTED_TOP_CLEAN_GRID = [
    "................",
    ".11222333322211.",
    ".12333333333321.",
    ".23333222333332.",
    ".23332333323332.",
    ".23233333333332.",
    ".33233233233233.",
    ".33233333333233.",
    ".33233333233233.",
    ".33323233232333.",
    ".23332223332332.",
    ".23333333332332.",
    ".23322333323332.",
    ".12333222333321.",
    ".11222333322211.",
    "................",
]

# Berry decorated frosted top (symmetric circular crown of 8 crisp 2x2 alternating ruby & indigo berries inside x=2..13, y=2..13)
# R=ruby berry hi, r=ruby dark, B=blueberry hi, b=blueberry mid, d=blueberry dark
FROSTED_TOP_BERRY_GRID = [
    "................",
    ".11222333322211.",
    ".123333Rr333321.",
    ".233bB3rR3bB332.",
    ".233bd3333bd332.",
    ".23333233233332.",
    ".33Rr333333Rr33.",
    ".33rR333333rR33.",
    ".33333333333333.",
    ".33bB333333bB33.",
    ".23bd323323bd32.",
    ".233333Rr333332.",
    ".2333bBrRbB3332.",
    ".1233bd33bd3321.",
    ".11222333322211.",
    "................",
]

# Mousse misty-silk top (14x14, richer/deeper than side, snow+terracotta misty-silk JAPPA pattern)
# Tones 0..5: 0=corners, 1=1px soft rim, 2=mist valley, 3=main velvety top, 4=mist wave, 5=mist sheen
MOUSSE_TOP_GRID = [
    "................",
    ".01111111111110.",
    ".13433455543221.",
    ".13322344543331.",
    ".12333334433341.",
    ".12333344333441.",
    ".13334443334431.",
    ".13344333344331.",
    ".13443334443221.",
    ".14433344332231.",
    ".14333443323331.",
    ".13334433333431.",
    ".13234333344431.",
    ".12233334443321.",
    ".01111111111110.",
    "................",
]

# Mousse side: faithful 6:2 split — bright silky mousse body (y=8..13, tones A..D, brighter than top)
# over distinct deeper 2px base layer (y=14..15, tones a..c)
MOUSSE_SIDE_GRID = [
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    ".DCBBAAAAAABBCD.",
    ".DCBBBBBBBBBBCD.",
    ".DCBAAAAAAAABCD.",
    ".DCBBBBBBBBBBCD.",
    ".DCCBBBBBBBBCCD.",
    ".DCCBBAAAABBCCD.",
    ".cbabccccccbabc.",
    ".ccbbbbbbbbbbcc.",
]

# Mousse inner cut: faithful 6:2 split — smooth cut mousse interior (y=8..13) over 2px deeper base (y=14..15)
MOUSSE_INNER_GRID = [
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    "................",
    ".CBBBAAAAAABBBC.",
    ".CBBBBBBBBBBBBC.",
    ".CBAAAAAAAAAABC.",
    ".CBBBBBBBBBBBBC.",
    ".CCBBBBBBBBBBCC.",
    ".CBBBBAAAABBBBC.",
    ".baaaaaaaaaaaab.",
    ".cbbbbbbbbbbbbc.",
]

# Mousse bottom: clean, bright, velvety mousse underside (tones x=corners, y=1px rim & subtle specks, z=main)
MOUSSE_BOTTOM_GRID = [
    "................",
    ".xyyyyyyyyyyyyx.",
    ".yzzzzzzzzzzzzy.",
    ".yzzzzyzzzzzzzy.",
    ".yzzzzzzzzyzzzy.",
    ".yzzyzzzzzzzzzy.",
    ".yzzzzzyzzzzzzy.",
    ".yzzzzzzzzzyzzy.",
    ".yzzzyzzzzzzzzy.",
    ".yzzzzzzzyzzzzy.",
    ".yzzzzzzzzzzzzy.",
    ".yzzyzzzzzyzzzy.",
    ".yzzzzzyzzzzzzy.",
    ".yzzzzzzzzzzzzy.",
    ".xyyyyyyyyyyyyx.",
    "................",
]


# ============================================================
# 2. HARMONIZED JAPPA FLAVOR PALETTES (aligned with item icons)
# ============================================================

# Each sponge flavor has:
#   top/side (5 tones 0..4: dark toasted rim -> fluffy highlight)
#   inner (6 tones 0..5: deep shadow -> crust rim)
#   bottom (4 tones 0..3: deep pore -> toasted crust)
SPONGE_FLAVORS = {
    "plain": {
        "name": "cake_sponge",
        "s": ["#6e3112", "#8a421b", "#a85625", "#c46e34", "#d9884a"],
        "i": ["#52220b", "#632b11", "#783818", "#8f451f", "#a8572a", "#bc6a36"],
        "b": ["#5c2910", "#733517", "#85401d", "#9c4e25"],
    },
    "berry": {
        "name": "cake_sponge_berry",
        "s": ["#341857", "#482473", "#603591", "#784bae", "#9366c9"],
        "i": ["#240f40", "#321854", "#44236e", "#552f85", "#693f9c", "#7d52b3"],
        "b": ["#2b134a", "#3d1e63", "#4e297a", "#613891"],
    },
    "carrot": {
        "name": "cake_sponge_carrot",
        "s": ["#853507", "#a8480a", "#c95d10", "#e3781e", "#f59638"],
        "i": ["#662504", "#7d3107", "#99400b", "#b34f10", "#cc6218", "#de7928"],
        "b": ["#732c06", "#8f3a08", "#a8490c", "#bf5913"],
    },
    "chocolate": {
        "name": "cake_sponge_chocolate",
        "s": ["#2b1407", "#3d1e0c", "#522a13", "#69381c", "#824b2b"],
        "i": ["#1f0d04", "#2b1407", "#381c0c", "#472511", "#593018", "#6b3c20"],
        "b": ["#241005", "#331809", "#42210e", "#542c15"],
    },
    "coffee": {
        "name": "cake_sponge_coffee",
        "s": ["#4d2106", "#6b310a", "#8a4310", "#ab5918", "#c77228"],
        "i": ["#381704", "#4a2006", "#5e2b09", "#75380e", "#8c4614", "#a3571d"],
        "b": ["#421c05", "#592708", "#70340c", "#874212"],
    },
    "lemon": {
        "name": "cake_sponge_lemon",
        "s": ["#8c6b08", "#ab870c", "#c9a516", "#e3c22b", "#f5dc51"],
        "i": ["#6e5205", "#856608", "#9e7d0e", "#b89516", "#cfad23", "#e0c238"],
        "b": ["#7a5c07", "#96740a", "#b08c12", "#c7a31e"],
    },
    "pumpkin": {
        "name": "cake_sponge_pumpkin",
        "s": ["#7a3d06", "#99510a", "#ba6b12", "#d9891e", "#eda739"],
        "i": ["#5c2b04", "#733907", "#8c490c", "#a65b12", "#bf701b", "#d48528"],
        "b": ["#6b3405", "#854409", "#9e550f", "#b56718"],
    },
    "redvelvet": {
        "name": "cake_sponge_redvelvet",
        "s": ["#570c0d", "#751416", "#941d1e", "#b32929", "#cc413d"],
        "i": ["#3d0708", "#520b0d", "#6b1214", "#82181a", "#9c2223", "#b3302f"],
        "b": ["#4a090a", "#631012", "#7a1719", "#912022"],
    },
    "tea": {
        "name": "cake_sponge_tea",
        "s": ["#2e6914", "#40851d", "#56a327", "#70bf36", "#8fd64d"],
        "i": ["#1f4f0c", "#2c6313", "#3a781b", "#4b8f24", "#5ea630", "#73bd3e"],
        "b": ["#265910", "#357018", "#468721", "#599e2d"],
    },
}

# Frosting palettes (4 tones 0..3: edge shadow -> bright cream)
FROSTING_PALS = {
    "cream_white":  ["#c7cbd6", "#dde0e8", "#f0f1f5", "#fcfcfd"],
    "cream_warm":   ["#dfd0b2", "#f0e3c6", "#faf1d9", "#fffdf5"],
    "cream_lemon":  ["#dbd4ab", "#ede7c0", "#f7f3d5", "#fffff2"],
    "cream_berry":  ["#6e4896", "#875fb0", "#a27ac9", "#be9be0"],
    "cream_coffee": ["#7a4c30", "#966242", "#b37b58", "#cc9674"],
    "cream_harvest":["#75420c", "#945714", "#b37020", "#cf8c32"],
}

FROSTED_CAKES = [
    # (output_prefix, sponge_key, frosting_key, top_kind)
    ("cake_berry",   "berry",   "cream_berry",   "berry"),
    ("cake_carrot",  "carrot",  "cream_warm",    "clean"),
    ("cake_coffee",  "coffee",  "cream_coffee",  "clean"),
    ("cake_harvest", "pumpkin", "cream_harvest", "clean"),
    ("cake_lemon",   "lemon",   "cream_lemon",   "clean"),
    ("cake_tea",     "tea",     "cream_white",   "clean"),
]

# Mousse flavors (top misty-silk richer than bright silky side; 6:2 deeper base; clean mousse bottom):
#   "t": 6 top misty-silk tones (0..5: corner -> rim -> valley -> main -> wave -> sheen)
#   "s": 4 bright silky side mousse tones (A=highlight, B=main, C=mid, D=1px edge wrap)
#   "c": 3 deeper 2px base tones (a=bright base, b=mid base, c=edge/corner base)
#   "b": 3 clean mousse bottom tones (x=corner, y=rim/speck, z=main bright underside)
MOUSSE_FLAVORS = {
    "mousse_berry": {
        "t": ["#4a1b6e", "#5b2485", "#6a2e99", "#7839ab", "#8545ba", "#9252c7"],
        "s": ["#c88ef7", "#b775f0", "#a35de0", "#8e48cc"],
        "c": ["#63288f", "#531f7a", "#421663"],
        "b": ["#8a47c2", "#a263d9", "#b57be8"],
    },
    "mousse_chocolate": {
        "t": ["#301509", "#3d1c0d", "#4a2311", "#572b16", "#64331c", "#703c23"],
        "s": ["#a3623d", "#915331", "#7e4425", "#6b371d"],
        "c": ["#451e0e", "#38170a", "#2b1107"],
        "b": ["#66351c", "#7a4427", "#8c5233"],
    },
    "mousse_coffee": {
        "t": ["#5c3010", "#6e3b15", "#7f461b", "#8f5121", "#9e5c29", "#ad6832"],
        "s": ["#dea059", "#d18f45", "#c27d34", "#ad6b28"],
        "c": ["#733d15", "#61310f", "#4f260b"],
        "b": ["#a6682c", "#ba7a3a", "#cc8c4b"],
    },
    "mousse_lemon": {
        "t": ["#a4941a", "#b6a622", "#c6b62a", "#d2c230", "#dccd38", "#e5d741"],
        "s": ["#fef87e", "#f8f066", "#eee454", "#e0d442"],
        "c": ["#b09e20", "#a08e1a", "#8c7a14"],
        "b": ["#d2c636", "#e4da48", "#f2ea5c"],
    },
}


# ============================================================
# 3. FAMILY GENERATORS
# ============================================================

def generate_sponge_cake(out_dir, spec):
    prefix = spec["name"]
    s_pal = {str(i): c for i, c in enumerate(spec["s"])}
    i_pal = {str(i): c for i, c in enumerate(spec["i"])}
    b_pal = {str(i): c for i, c in enumerate(spec["b"])}

    build_grid(SPONGE_TOP_GRID, s_pal).save(os.path.join(out_dir, f"{prefix}_top.png"))
    build_grid(SPONGE_SIDE_GRID, s_pal).save(os.path.join(out_dir, f"{prefix}_side.png"))
    build_grid(SPONGE_INNER_GRID, i_pal).save(os.path.join(out_dir, f"{prefix}_inner.png"))
    build_grid(VANILLA_BOTTOM_GRID, b_pal).save(os.path.join(out_dir, f"{prefix}_bottom.png"))


def generate_frosted_cake(out_dir, prefix, sponge_key, frost_key, top_kind):
    sp = SPONGE_FLAVORS[sponge_key]
    fr = FROSTING_PALS[frost_key]

    # Top
    top_pal = {str(i): c for i, c in enumerate(fr)}
    if top_kind == "berry":
        top_pal.update({
            "R": "#e83b4a",  # ruby berry highlight
            "r": "#a3172e",  # ruby berry shadow
            "B": "#4f6de0",  # blueberry highlight
            "b": "#293ba3",  # blueberry mid
            "d": "#181d63",  # blueberry shadow
        })
        top_grid = FROSTED_TOP_BERRY_GRID
    else:
        top_grid = FROSTED_TOP_CLEAN_GRID
    build_grid(top_grid, top_pal).save(os.path.join(out_dir, f"{prefix}_top.png"))

    # Side (vanilla dripping curtain + sponge)
    side_pal = {str(i): fr[i] for i in range(4)}
    for i, ch in enumerate("abcde"):
        side_pal[ch] = sp["s"][i]
    build_grid(FROSTED_SIDE_GRID, side_pal).save(os.path.join(out_dir, f"{prefix}_side.png"))

    # Inner (vanilla frosting cap + porous cut sponge)
    inner_pal = {str(i): fr[i] for i in range(4)}
    for i, ch in enumerate("abcdef"):
        inner_pal[ch] = sp["i"][i]
    build_grid(FROSTED_INNER_GRID, inner_pal).save(os.path.join(out_dir, f"{prefix}_inner.png"))

    # Bottom (vanilla baked crust)
    b_pal = {str(i): c for i, c in enumerate(sp["b"])}
    build_grid(VANILLA_BOTTOM_GRID, b_pal).save(os.path.join(out_dir, f"{prefix}_bottom.png"))


def generate_mousse_cake(out_dir, prefix, spec):
    t_pal = {str(i): c for i, c in enumerate(spec["t"])}
    side_pal = {}
    for i, ch in enumerate("ABCD"):
        side_pal[ch] = spec["s"][i]
    for i, ch in enumerate("abc"):
        side_pal[ch] = spec["c"][i]
    b_pal = {ch: spec["b"][i] for i, ch in enumerate("xyz")}

    build_grid(MOUSSE_TOP_GRID, t_pal).save(os.path.join(out_dir, f"{prefix}_top.png"))
    build_grid(MOUSSE_SIDE_GRID, side_pal).save(os.path.join(out_dir, f"{prefix}_side.png"))
    build_grid(MOUSSE_INNER_GRID, side_pal).save(os.path.join(out_dir, f"{prefix}_inner.png"))
    build_grid(MOUSSE_BOTTOM_GRID, b_pal).save(os.path.join(out_dir, f"{prefix}_bottom.png"))


# ============================================================
# 4. SIGNATURE CUSTOM CAKES (4 CAKES / 16 TEXTURES)
# ============================================================

CHEESE_TOP_GRID = [
    "................",
    ".11222222222110.",
    ".12333332222210.",
    ".23443333222210.",
    ".23433322222210.",
    ".23332222222210.",
    ".23322222222110.",
    ".22222222222110.",
    ".22222222222110.",
    ".22222222221110.",
    ".22222222211110.",
    ".22222222111110.",
    ".12222221111100.",
    ".11222111110000.",
    ".00111110000000.",
    "................",
]

def generate_cake_cheese(out_dir):
    # Golden caramelized baked top + thick velvety creamy-yellow body + toasted graham cracker crust
    top_pal = {
        "0": "#8f490b",  # caramelized baked edge
        "1": "#b36212",  # toasted amber rim
        "2": "#cc7a18",  # warm golden-brown baked sheen
        "3": "#e09424",  # golden center highlight
        "4": "#edae3b",  # sunlit baked center glow
    }
    build_grid(CHEESE_TOP_GRID, top_pal).save(os.path.join(out_dir, "cake_cheese_top.png"))

    # Side: caramelized thin top lip (y=8), thick pale creamy cheesecake (y=9..13), graham crust (y=14..15)
    cheese_side_grid = [
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        ".tTTUUUUUUUUTTt.",
        ".23444444444332.",
        ".23444444443321.",
        ".12344444433221.",
        ".12333443332210.",
        ".11223333222100.",
        ".abccddccddcbba.",
        ".aabbbccccbbbaa.",
    ]
    cheese_inner_grid = [
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        ".tTTUUUUUUUUTTt.",
        ".23443444434332.",
        ".23344434443321.",
        ".12344344434221.",
        ".12333443332210.",
        ".11223333222100.",
        ".abccddccddcbba.",
        ".aabbbccccbbbaa.",
    ]
    cheese_pal = {
        "t": "#9c510d",
        "T": "#c47214",
        "U": "#de8e22",
        "0": "#bfa04c",
        "1": "#d9bb66",
        "2": "#ebd283",
        "3": "#f7e4a3",
        "4": "#fff2c2",
        "a": "#693511",
        "b": "#85481a",
        "c": "#a35e26",
        "d": "#bd7535",
    }
    build_grid(cheese_side_grid, cheese_pal).save(os.path.join(out_dir, "cake_cheese_side.png"))
    build_grid(cheese_inner_grid, cheese_pal).save(os.path.join(out_dir, "cake_cheese_inner.png"))

    b_pal = {"0": "#61300f", "1": "#7d4217", "2": "#995621", "3": "#b36b2e"}
    build_grid(VANILLA_BOTTOM_GRID, b_pal).save(os.path.join(out_dir, "cake_cheese_bottom.png"))


def generate_cake_redvelvet(out_dir):
    # Top: snowy cream-cheese frosting sprinkled with crisp crimson red-velvet crumbs
    rv_top_grid = [
        "................",
        ".11223333332211.",
        ".1233333333r321.",
        ".233rR112233332.",
        ".23332233323R32.",
        ".3312333333r333.",
        ".331332R3233233.",
        ".3r2333rR333233.",
        ".33233333223133.",
        ".333232332321r3.",
        ".333321r2332133.",
        ".23R33333331233.",
        ".23r212332R3332.",
        ".12333112333321.",
        ".11223333333221.",
        "................",
    ]
    rv_top_pal = {
        "0": "#c7cbd6", "1": "#dde0e8", "2": "#f0f1f5", "3": "#fcfcfd",
        "R": "#b32428", "r": "#7d1216",
    }
    build_grid(rv_top_grid, rv_top_pal).save(os.path.join(out_dir, "cake_redvelvet_top.png"))

    # Side: iconic all-white smooth cream-cheese frosting wall
    rv_side_grid = [
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        ".12333333333321.",
        ".12333333333321.",
        ".12333233323321.",
        ".12233333333221.",
        ".01233323333210.",
        ".01223333322210.",
        ".01122222222110.",
        ".00011111111000.",
    ]
    rv_frost_pal = {"0": "#b8bdc9", "1": "#d2d6e0", "2": "#e9ebf0", "3": "#fafbfd"}
    build_grid(rv_side_grid, rv_frost_pal).save(os.path.join(out_dir, "cake_redvelvet_side.png"))

    # Inner: crisp snowy frosting outer shell framing lush layered crimson red-velvet crumb + creamy center filling!
    rv_inner_grid = [
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        ".12333333333321.",
        ".2edcedceddece2.",
        ".2dceecdecedcd2.",
        ".21233333333212.",
        ".2cddecdceecdc2.",
        ".2dcecdedcdced2.",
        ".2bcdcbbcdcbcb2.",
        ".1abbbabbbbaaa1.",
    ]
    rv_inner_pal = dict(rv_frost_pal)
    rv_sp = SPONGE_FLAVORS["redvelvet"]["i"]
    for i, ch in enumerate("abcdef"):
        rv_inner_pal[ch] = rv_sp[i]
    build_grid(rv_inner_grid, rv_inner_pal).save(os.path.join(out_dir, "cake_redvelvet_inner.png"))

    b_pal = {str(i): c for i, c in enumerate(SPONGE_FLAVORS["redvelvet"]["b"])}
    build_grid(VANILLA_BOTTOM_GRID, b_pal).save(os.path.join(out_dir, "cake_redvelvet_bottom.png"))


def generate_cake_schwarzwald(out_dir):
    # Rich dark chocolate ganache & grated cocoa shavings exterior + layered dark cocoa/cherry inner slice
    sw_top_grid = [
        "................",
        ".01122222222110.",
        ".12322322232221.",
        ".12243221223421.",
        ".22322232222232.",
        ".23221224321222.",
        ".22232222223222.",
        ".22422312232212.",
        ".22223222422322.",
        ".21232212223222.",
        ".22322422322232.",
        ".22223222212322.",
        ".12342232232221.",
        ".12222122322321.",
        ".01122222222110.",
        "................",
    ]
    sw_pal = {
        "0": "#1a0c06",  # deepest dark chocolate shadow
        "1": "#29140a",  # dark cocoa ganache
        "2": "#3b1e10",  # rich chocolate shaving mid
        "3": "#4f2a17",  # warm dark cocoa highlight
        "4": "#663921",  # subtle glossy chocolate flake edge
    }
    build_grid(sw_top_grid, sw_pal).save(os.path.join(out_dir, "cake_schwarzwald_top.png"))

    sw_side_grid = [
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        ".12343433434321.",
        ".12332343323321.",
        ".01233323332310.",
        ".01223422342210.",
        ".01232233223210.",
        ".01123322332110.",
        ".00122233222100.",
        ".00011111111000.",
    ]
    build_grid(sw_side_grid, sw_pal).save(os.path.join(out_dir, "cake_schwarzwald_side.png"))

    # Inner: dark chocolate ganache shell + dark cocoa sponge + subtle cherry-jam/cream middle layer!
    sw_inner_grid = [
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        ".12334333433321.",
        ".23212232212232.",
        ".22122122221222.",
        ".2crrccrrcrrcc2.",
        ".23221223221222.",
        ".22122322122322.",
        ".21012112112102.",
        ".10001100110001.",
    ]
    sw_inner_pal = dict(sw_pal)
    sw_inner_pal.update({
        "c": "#d9d2cc",  # subtle whipped cream accent
        "r": "#8c1c28",  # rich Black Forest cherry filling
    })
    build_grid(sw_inner_grid, sw_inner_pal).save(os.path.join(out_dir, "cake_schwarzwald_inner.png"))

    b_pal = {"0": "#1f0e06", "1": "#2e160a", "2": "#3d1f10", "3": "#4f2a17"}
    build_grid(VANILLA_BOTTOM_GRID, b_pal).save(os.path.join(out_dir, "cake_schwarzwald_bottom.png"))


def generate_tiramisu(out_dir):
    # Top: velvety dusted cocoa powder
    tir_top_pal = {
        "0": "#241008",
        "1": "#361a0e",
        "2": "#4a2515",
        "3": "#5e311d",
        "4": "#703e27",
    }
    build_grid(SPONGE_TOP_GRID, tir_top_pal).save(os.path.join(out_dir, "tiramisu_top.png"))

    # Side & Inner: iconic layered mascarpone cheese + espresso-soaked ladyfinger stripes!
    tir_side_grid = [
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        ".12333433433321.",  # cocoa dusting
        ".mMMMNNNNNNMMMm.",  # mascarpone layer 1 (bright)
        ".kmmMMMMMMMMmmk.",  # mascarpone layer 1 (shaded)
        ".12322332232321.",  # espresso ladyfinger middle layer
        ".mMMMNNNNNNMMMm.",  # mascarpone layer 2 (bright)
        ".kmmMMMMMMMMmmk.",  # mascarpone layer 2 (shaded)
        ".12323323323221.",  # espresso ladyfinger bottom layer
        ".00111222211100.",  # base shadow
    ]
    tir_inner_grid = [
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        ".12334333433321.",
        ".mMMNNMNNMNNMMm.",
        ".kmmMMmMMmMMmmk.",
        ".12123223212321.",
        ".mMMNNMNNMNNMMm.",
        ".kmmMMmMMmMMmmk.",
        ".12231232231221.",
        ".00110122101100.",
    ]
    tir_pal = {
        "0": "#210e07", "1": "#33170c", "2": "#472213", "3": "#5c2f1b", "4": "#703c25",
        "k": "#c9a55d", "m": "#e0bf77", "M": "#f0d592", "N": "#fae7b4",
    }
    build_grid(tir_side_grid, tir_pal).save(os.path.join(out_dir, "tiramisu_side.png"))
    build_grid(tir_inner_grid, tir_pal).save(os.path.join(out_dir, "tiramisu_inner.png"))

    b_pal = {"0": "#291208", "1": "#3d1d0f", "2": "#522916", "3": "#66361f"}
    build_grid(VANILLA_BOTTOM_GRID, b_pal).save(os.path.join(out_dir, "tiramisu_bottom.png"))


def generate_all(out_dir: str):
    os.makedirs(out_dir, exist_ok=True)
    count = 0

    for spec in SPONGE_FLAVORS.values():
        generate_sponge_cake(out_dir, spec)
        count += 4

    for prefix, sponge_key, frost_key, top_kind in FROSTED_CAKES:
        generate_frosted_cake(out_dir, prefix, sponge_key, frost_key, top_kind)
        count += 4

    for prefix, spec in MOUSSE_FLAVORS.items():
        generate_mousse_cake(out_dir, prefix, spec)
        count += 4

    generate_cake_cheese(out_dir)
    generate_cake_redvelvet(out_dir)
    generate_cake_schwarzwald(out_dir)
    generate_tiramisu(out_dir)
    count += 16

    return count


def main():
    parser = argparse.ArgumentParser(description="Generate 92 JAPPA placed cake block textures.")
    parser.add_argument("output_dir", help="Target directory for the 92 PNG files")
    args = parser.parse_args()
    n = generate_all(args.output_dir)
    print(f"Generated {n} placed cake block textures into {args.output_dir}")


if __name__ == "__main__":
    main()
