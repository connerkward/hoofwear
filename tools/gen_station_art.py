#!/usr/bin/env python3
"""Original pixel art for the Farrier Station block (no vanilla/Icy's assets copied).
Writes top/side/front/bottom 16x16 textures + the block model into src/main/resources/assets/tradewind_horseshoes/.
Run: python3 tools/gen_station_art.py   (needs Pillow)"""
import json, math, os, random
from PIL import Image

A = os.path.join(os.path.dirname(__file__), '..', 'src', 'main', 'resources', 'assets', 'tradewind_horseshoes')
W = [(160, 120, 70, 255), (132, 95, 54, 255), (104, 72, 40, 255), (74, 50, 28, 255)]   # wood light..dark
I = [(46, 48, 58, 255), (78, 82, 94, 255), (126, 130, 144, 255), (186, 190, 202, 255)]  # iron dark..light
HOT = (214, 120, 48, 255)
HOT2 = (240, 170, 80, 255)
LEATHER = (96, 60, 38, 255)


def img():
    return Image.new('RGBA', (16, 16), (0, 0, 0, 0))


def wood(im, rows=((0, 15),), seam=(5, 10), seed=1):
    r = random.Random(seed)
    for y in range(16):
        for x in range(16):
            band = 0 if y < seam[0] else 1 if y < seam[1] else 0
            c = W[1 if (x + band) % 8 < 7 else 2]
            if r.random() < 0.18: c = W[0]
            if y in seam: c = W[3]
            if y == 15: c = W[3]
            im.putpixel((x, y), c)


def horseshoe(im, cx, cy, pal=I, open_up=True, r_out=3.4, r_in=1.6, shadow=None):
    """Ring with a 80-degree opening (up or down), light from the top-left; optional drop shadow."""
    def cells():
        for y in range(16):
            for x in range(16):
                dx, dy = x - cx, y - cy
                d = math.hypot(dx, dy)
                if not (r_in <= d <= r_out): continue
                ang = math.degrees(math.atan2(-dy if open_up else dy, dx))  # 90 = toward the opening
                if abs(ang - 90) < 40: continue
                yield x, y, dx, dy, d
    if shadow:
        for x, y, *_ in cells():
            if x + 1 < 16 and y + 1 < 16: im.putpixel((x + 1, y + 1), shadow)
    for x, y, dx, dy, d in cells():
        lit = (dx + dy) < -0.5
        edge = d > r_out - 0.9
        im.putpixel((x, y), pal[3] if (lit and edge) else pal[2] if lit else pal[1] if edge else pal[0])
    for x, y, dx, dy, d in cells():           # nail holes along the middle of the ring
        if abs(d - (r_in + r_out) / 2) < 0.3 and (round(dx) + round(dy)) % 3 == 0 and abs(dx) > 0.5 and (dy > 0.5) == open_up:
            im.putpixel((x, y), (20, 20, 26, 255))


def front():
    im = img(); wood(im, seed=3)
    for x in range(16):                       # iron strap on top
        im.putpixel((x, 0), I[1]); im.putpixel((x, 1), I[0])
    for x in (0, 7, 8, 15): im.putpixel((x, 0), I[2])
    for cx in (4, 11):                        # two hung horseshoes on pegs
        im.putpixel((cx - 2, 3), I[3]); im.putpixel((cx + 2, 3), I[3])
        horseshoe(im, cx, 7, shadow=W[3])
    for x in range(2, 14):                    # rasp on a rail
        im.putpixel((x, 11), I[2] if x % 2 else I[1])
    for x in range(10, 14):
        im.putpixel((x, 12), LEATHER)
    return im


def side():
    im = img(); wood(im, seed=7)
    for x in range(16):
        im.putpixel((x, 0), I[1]); im.putpixel((x, 1), I[0])
    for y in range(2, 15):                    # iron corner straps
        im.putpixel((0, y), I[0]); im.putpixel((15, y), I[0])
    for y in (4, 11):
        for x in range(1, 15): im.putpixel((x, y), W[3])
    for x, y in ((3, 7), (12, 7)): im.putpixel((x, y), I[2])
    return im


def top():
    im = img()
    for y in range(16):
        for x in range(16):
            edge = x in (0, 15) or y in (0, 15)
            im.putpixel((x, y), I[1] if edge else I[0])
    for x in range(1, 15):                    # worn highlight
        im.putpixel((x, 1), I[2])
    for y in range(2, 14):
        im.putpixel((1, y), I[2])
    horseshoe(im, 8, 8, pal=((150, 70, 30, 255), HOT, HOT2, (255, 214, 130, 255)), open_up=False, r_out=4.6, r_in=2.2, shadow=(24, 25, 31, 255))
    for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)): im.putpixel((x, y), I[3])  # rivets
    return im


def bottom():
    im = img(); wood(im, seam=(8, 8), seed=9)
    for x in range(16):
        for y in range(16):
            r, g, b, a = im.getpixel((x, y)); im.putpixel((x, y), (int(r * .75), int(g * .75), int(b * .75), a))
    return im


def main():
    d = os.path.join(A, 'textures', 'block'); os.makedirs(d, exist_ok=True)
    for n, f in (('top', top), ('side', side), ('front', front), ('bottom', bottom)):
        f().save(os.path.join(d, f'farrier_station_{n}.png'))
    old = os.path.join(d, 'farrier_station.png')
    if os.path.exists(old): os.remove(old)
    t = lambda n: f'tradewind_horseshoes:block/farrier_station_{n}'
    model = {'parent': 'minecraft:block/cube', 'textures': {
        'particle': t('side'), 'down': t('bottom'), 'up': t('top'), 'north': t('front'), 'south': t('front'),
        'east': t('side'), 'west': t('side')}}
    json.dump(model, open(os.path.join(A, 'models', 'block', 'farrier_station.json'), 'w'), indent=1)
    print('farrier station art written')


if __name__ == '__main__':
    main()
