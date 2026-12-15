#!/usr/bin/env python3
"""Original Farrier profession overlay (64x64, villager layout): leather apron with tool belt, horseshoes + hammer,
crossed back straps, sooty leather cuffs, red forehead band. Painted over the biome 'type' layer, so it works in every biome.
Run: python3 tools/gen_farrier_skin.py   (needs Pillow)"""
import json, os, random
from PIL import Image

OUT = os.path.join(os.path.dirname(__file__), '..', 'src', 'main', 'resources', 'assets', 'tradewind_horseshoes',
                   'textures', 'entity', 'villager', 'profession')
LEATHER = (118, 76, 42, 255); LEATHER_D = (78, 50, 28, 255); LEATHER_L = (146, 98, 58, 255)
BELT = (58, 38, 24, 255); BRASS = (214, 176, 66, 255)
IRON = (132, 136, 150, 255); IRON_D = (70, 74, 86, 255); IRON_L = (196, 200, 212, 255)
WOOD = (150, 104, 60, 255)
BAND = (186, 58, 40, 255); BAND_D = (130, 38, 28, 255)
SOOT = (28, 28, 34, 150)

im = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
rnd = random.Random(5)


def px(x, y, c): im.putpixel((x, y), c)


def face(x0, y0, w, h):
    """local painter for a face whose top-left is (x0, y0)"""
    return lambda fx, fy, c: px(x0 + fx, y0 + fy, c) if 0 <= fx < w and 0 <= fy < h and x0 + fx < 64 and y0 + fy < 64 else None


# ---- jacket (body robe) UV: front (6,44) 8x20, right (0,44) 6x20, left (14,44) 6x20, back (20,44) 8x20, top (6,38) 8x6
front = face(6, 44, 8, 20)
for fy in range(1, 20):                                    # apron bib + skirt, 6 wide
    for fx in range(1, 7):
        edge = fx in (1, 6) or fy == 19
        front(fx, fy, LEATHER_D if edge else (LEATHER_L if (fx + fy) % 7 == 0 else LEATHER))
for fx in (2, 5): front(fx, 0, LEATHER_D)                   # neck straps
for fx in range(8): front(fx, 9, BELT)                      # tool belt
front(3, 9, BRASS); front(4, 9, BRASS)
for ox in (0, 5):                                           # a horseshoe on each hip (open end up)
    for fy, row in ((10, '#.#'), (11, '#.#'), (12, '.#.')):
        for i, ch in enumerate(row):
            if ch == '#': front(ox + i, fy, IRON_L if (i == 0 and fy == 10) else IRON)
for fy in range(13, 17):                                    # hammer in the apron pocket
    front(3, fy, LEATHER_D); front(4, fy, LEATHER_D) if fy == 13 else None
front(4, 11, WOOD); front(4, 12, WOOD); front(4, 13, WOOD)
for fx in (3, 4, 5): front(fx, 10, IRON_D if fx == 3 else IRON)
for fx in range(2, 6): front(fx, 16, LEATHER_D)             # pocket bottom seam
for _ in range(9):                                          # soot / forge scorch on the apron
    front(rnd.randint(1, 6), rnd.randint(13, 18), SOOT)

back = face(20, 44, 8, 20)
for fy in range(0, 20):
    for fx in range(8):
        if fy >= 9 and 1 <= fx <= 6: back(fx, fy, LEATHER if fy < 19 else LEATHER_D)
for i in range(9):                                          # crossed straps
    back(1 + round(i * 5 / 8), i, LEATHER_D); back(6 - round(i * 5 / 8), i, LEATHER_D)
for fx in range(8): back(fx, 9, BELT)
back(3, 10, LEATHER_D); back(4, 10, LEATHER_D); back(2, 11, LEATHER_D); back(5, 11, LEATHER_D)  # apron-tie bow

for ox in (0, 14):                                          # sides: belt + strap
    s = face(ox, 44, 6, 20)
    for fx in range(6): s(fx, 9, BELT)
    for fy in range(0, 9): s(2, fy, LEATHER_D)

top = face(6, 38, 8, 6)
for fx in (1, 2, 5, 6):
    for fy in range(6): top(fx, fy, LEATHER_D)

# ---- crossed arms (44,22) 8x4x4: front (48,26) 8x4, left/right (44,26)/(56,26) 4x4, back (60,26) 8x4
for (ox, oy, w) in ((48, 26, 8), (60, 26, 8), (44, 26, 4), (56, 26, 4)):
    a = face(ox, oy, w, 4)
    for fy in range(4):
        for fx in (0, 1, w - 2, w - 1): a(fx, fy, LEATHER_D if fx in (0, w - 1) else LEATHER)
    for _ in range(3): a(rnd.randint(2, max(2, w - 3)), rnd.randint(0, 3), SOOT)

# ---- head band (head UV 0,0: left (0,8) 8x10, front (8,8) 8x10, right (16,8) 8x10, back (24,8) 8x10)
for ox in (0, 8, 16, 24):
    h = face(ox, 8, 8, 10)
    for fx in range(8):
        h(fx, 1, BAND); h(fx, 2, BAND_D if fx % 3 == 0 else BAND)
back_h = face(24, 8, 8, 10)
for fx, fy in ((5, 3), (6, 3), (5, 4), (6, 5)): back_h(fx, fy, BAND)   # knot tails
front_h = face(8, 8, 8, 10)
front_h(1, 8, SOOT); front_h(2, 8, SOOT); front_h(6, 7, SOOT)           # sooty cheeks

os.makedirs(OUT, exist_ok=True)
im.save(os.path.join(OUT, 'farrier.png'))
json.dump({'villager': {'hat': 'none'}}, open(os.path.join(OUT, 'farrier.png.mcmeta'), 'w'))
print('farrier profession overlay written')
