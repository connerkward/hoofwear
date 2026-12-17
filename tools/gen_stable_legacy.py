#!/usr/bin/env python3
"""SUPERSEDED by gen_stable.py (MM-D484). Legacy 9x9 original generator, kept as the library for STYLES / POOL_MAP / Builder.
Generates the Farrier Stable village templates (original design, no vanilla/Icy assets copied).

For each village style (vanilla, CTOV, Towns and Towers; see STYLES) writes into src/main/resources/data/tradewind_horseshoes/:
  structure/village/farrier_stable_<style>.nbt      jigsaw version for the vanilla village template pools (street entrance + a Farrier villager spawn)
  structure/village/farrier_stable_<style>_ve.nbt   plain version (no jigsaw) for Village Expansion's "work" building catalogue
  structure/village/farrier_villager_<style>.nbt    1x3x1 template holding a Farrier villager, referenced by the stable's spawn jigsaw
  worldgen/template_pool/village/farrier_villager_<style>.json
  vr_structures/farrier_stable_<style>.json          Village Expansion datapack entry (type=work)
  vr_structure_meta/farrier_stable_<style>_ve.json   Village Expansion verified meta (facing 90, 9x8x9, WORK)
Run: python3 tools/gen_stable.py   (needs `pip install nbtlib`)
"""
import json, os
from nbtlib import Compound, List, Int, String, Byte, Double, Float, Short, Long, IntArray, File

OUT = os.path.join(os.path.dirname(__file__), '..', 'src', 'main', 'resources', 'data', 'tradewind_horseshoes')
DATA_VERSION = 3465  # 1.20.1

# material families: name -> (block, stairs, slab). No red clay bricks (Conner, 2026-12-14): stone_brick / mud_brick only.
FAM = {}
def _fam(name, block=None):
    FAM[name] = (block or name, name + '_stairs', name + '_slab')
for w in ('oak', 'spruce', 'birch', 'jungle', 'acacia', 'dark_oak', 'mangrove', 'cherry', 'bamboo'):
    FAM[w] = (w + '_planks', w + '_stairs', w + '_slab')
FAM['bamboo'] = ('bamboo_planks', 'bamboo_stairs', 'bamboo_slab')
for n, blk in (('stone', None), ('deepslate_tile', 'deepslate_tiles'), ('cobblestone', None), ('mossy_cobblestone', None), ('sandstone', None), ('red_sandstone', None), ('smooth_sandstone', None),
               ('smooth_red_sandstone', None), ('stone_brick', 'stone_bricks'),
               ('mud_brick', 'mud_bricks')):
    _fam(n, blk)


def style(shape, wall, roof, base, post, wood, vtype, entr_name=None):
    w, wst, wsl = FAM[wall]
    r, rst, rsl = FAM[roof]
    return dict(shape=shape, plank=w, roof_stair=rst, roof_slab=rsl, roof_block=r, base=base, log=post,
                fence=wood + '_fence', gate=wood + '_fence_gate', door=wood + '_door',
                trapdoor=wood + '_trapdoor', entr=wst, vtype=vtype, entr_name=entr_name)


# One entry per village style. Keys: plain vanilla names, ctov_<style> (ChoiceTheorem's Overhauled Village 3.4.14),
# tnt_<style> (Towns and Towers 1.12). shape: gable | flat | hip. Pool -> style mapping lives in POOL_MAP below.
STYLES = {
    # --- vanilla
    'plains':  style('gable', 'oak', 'oak', 'cobblestone', 'oak_log', 'oak', 'plains'),
    'taiga':   style('gable', 'spruce', 'spruce', 'cobblestone', 'spruce_log', 'spruce', 'taiga'),
    'snowy':   style('gable', 'spruce', 'spruce', 'cobblestone', 'spruce_log', 'spruce', 'snow'),
    'savanna': style('gable', 'acacia', 'acacia', 'cobblestone', 'acacia_log', 'acacia', 'savanna'),
    'desert':  style('flat', 'smooth_sandstone', 'sandstone', 'sandstone', 'cut_sandstone', 'jungle', 'desert'),
    # --- CTOV
    'ctov_beach':           style('hip', 'birch', 'bamboo', 'sandstone', 'birch_log', 'birch', 'plains'),
    'ctov_christmas':       style('gable', 'spruce', 'stone_brick', 'stone_bricks', 'spruce_log', 'spruce', 'snow'),
    'ctov_desert':          style('flat', 'smooth_sandstone', 'sandstone', 'sandstone', 'cut_sandstone', 'jungle', 'desert'),
    'ctov_desert_oasis':    style('hip', 'smooth_sandstone', 'bamboo', 'sandstone', 'jungle_log', 'bamboo', 'desert'),
    'ctov_halloween':       style('gable', 'dark_oak', 'dark_oak', 'stone_bricks', 'dark_oak_log', 'dark_oak', 'plains'),
    'ctov_jungle':          style('hip', 'jungle', 'bamboo', 'mossy_cobblestone', 'jungle_log', 'jungle', 'jungle'),
    'ctov_jungle_tree':     style('hip', 'bamboo', 'jungle', 'mossy_cobblestone', 'jungle_log', 'bamboo', 'jungle'),
    'ctov_mesa':            style('flat', 'smooth_red_sandstone', 'red_sandstone', 'red_sandstone', 'acacia_log', 'acacia', 'desert'),
    'ctov_mesa_fortified':  style('flat', 'mud_brick', 'mud_brick', 'stone_bricks', 'dark_oak_log', 'dark_oak', 'desert'),
    'ctov_mountain':        style('gable', 'spruce', 'stone_brick', 'cobblestone', 'spruce_log', 'spruce', 'taiga'),
    'ctov_mountain_alpine': style('gable', 'birch', 'dark_oak', 'cobblestone', 'dark_oak_log', 'dark_oak', 'snow'),
    'ctov_mushroom':        style('hip', 'oak', 'stone_brick', 'cobblestone', 'oak_log', 'oak', 'plains'),
    'ctov_plains':          style('gable', 'birch', 'oak', 'cobblestone', 'oak_log', 'oak', 'plains'),
    'ctov_plains_fortified': style('gable', 'oak', 'cobblestone', 'stone_bricks', 'oak_log', 'oak', 'plains'),
    'ctov_savanna':         style('gable', 'acacia', 'dark_oak', 'cobblestone', 'acacia_log', 'acacia', 'savanna'),
    'ctov_savanna_na':      style('hip', 'acacia', 'acacia', 'sandstone', 'acacia_log', 'acacia', 'savanna'),
    'ctov_snowy_igloo':     style('hip', 'spruce', 'stone_brick', 'stone_bricks', 'spruce_log', 'spruce', 'snow'),
    'ctov_swamp':           style('gable', 'mangrove', 'mangrove', 'mossy_cobblestone', 'mangrove_log', 'mangrove', 'swamp'),
    'ctov_swamp_fortified': style('gable', 'dark_oak', 'mangrove', 'mossy_stone_bricks', 'dark_oak_log', 'dark_oak', 'swamp'),
    'ctov_taiga':           style('gable', 'spruce', 'spruce', 'cobblestone', 'spruce_log', 'spruce', 'taiga'),
    'ctov_taiga_fortified': style('gable', 'spruce', 'stone_brick', 'stone_bricks', 'spruce_log', 'spruce', 'taiga'),
    # --- Towns and Towers (kaisyn:village/...)
    'tnt_badlands_pueblo':        style('flat', 'smooth_red_sandstone', 'red_sandstone', 'red_sandstone', 'acacia_log', 'acacia', 'desert'),
    'tnt_birch_forest_romanian':  style('gable', 'birch', 'dark_oak', 'cobblestone', 'birch_log', 'birch', 'plains'),
    'tnt_flower_forest_japanese': style('hip', 'birch', 'dark_oak', 'stone_bricks', 'dark_oak_log', 'cherry', 'plains'),
    'tnt_forest_ruins':           style('gable', 'oak', 'oak', 'mossy_cobblestone', 'oak_log', 'oak', 'plains'),
    'tnt_jungle_tribal':          style('hip', 'bamboo', 'jungle', 'mossy_cobblestone', 'jungle_log', 'bamboo', 'jungle'),
    'tnt_meadow_swiss':           style('gable', 'oak', 'dark_oak', 'stone_bricks', 'dark_oak_log', 'dark_oak', 'plains'),
    'tnt_mushroom_fields_fantasy': style('hip', 'cherry', 'stone_brick', 'cobblestone', 'cherry_log', 'cherry', 'plains'),
    'tnt_old_growth_taiga_polish': style('gable', 'spruce', 'oak', 'cobblestone', 'spruce_log', 'spruce', 'taiga'),
    'tnt_snowy_taiga_viking':     style('gable', 'dark_oak', 'spruce', 'stone_bricks', 'dark_oak_log', 'spruce', 'snow'),
    'tnt_sparse_jungle_polynesian': style('hip', 'bamboo', 'jungle', 'sandstone', 'jungle_log', 'bamboo', 'jungle'),
    'tnt_swamp_boat':             style('gable', 'spruce', 'dark_oak', 'mud_bricks', 'spruce_log', 'dark_oak', 'swamp'),
    'tnt_wooded_badlands_tipi':   style('hip', 'jungle', 'acacia', 'red_sandstone', 'acacia_log', 'acacia', 'desert'),
    'tnt_classic':                style('gable', 'oak', 'cobblestone', 'cobblestone', 'oak_log', 'oak', 'plains'),
    'tnt_iberian':                style('flat', 'smooth_sandstone', 'mud_brick', 'cobblestone', 'dark_oak_log', 'dark_oak', 'savanna'),
    'tnt_mediterranean':          style('flat', 'sandstone', 'mud_brick', 'stone_bricks', 'dark_oak_log', 'dark_oak', 'savanna'),
    'tnt_rustic':                 style('gable', 'oak', 'spruce', 'cobblestone', 'spruce_log', 'spruce', 'plains'),
    'tnt_swedish':                style('gable', 'stone_brick', 'dark_oak', 'stone_bricks', 'birch_log', 'birch', 'taiga'),
    'tnt_tudor':                  style('gable', 'birch', 'dark_oak', 'stone_bricks', 'dark_oak_log', 'dark_oak', 'plains'),
    # --- Epic villages datapack (tradewind_epic:village/<biome>/houses; counted from its 253 NBTs, tools/style-variants/census_families.py)
    'epic_plains':   style('gable', 'spruce', 'spruce', 'stone_bricks', 'oak_log', 'spruce', 'plains'),
    'epic_desert':   style('flat', 'dark_oak', 'mud_brick', 'sandstone', 'jungle_log', 'dark_oak', 'desert'),
    'epic_savanna':  style('gable', 'birch', 'spruce', 'cobblestone', 'acacia_log', 'spruce', 'savanna'),
    'epic_snowy':    style('gable', 'spruce', 'stone', 'cobblestone', 'spruce_log', 'spruce', 'snow'),
    'epic_taiga':    style('gable', 'spruce', 'spruce', 'mossy_cobblestone', 'spruce_log', 'spruce', 'taiga'),
    # --- tidal-towns (joshie:village/ocean/houses): oak walls and logs, spruce roof and fences, cobblestone footing
    'tidal_ocean':   style('gable', 'oak', 'spruce', 'cobblestone', 'oak_log', 'spruce', 'plains'),
    # --- chinese-village datapack (chinese:village/houses): dark oak timber, deepslate-tile roof, stone-brick plinth. Suzhou palette;
    #     spawns only in that datapack's towns (its own connector name chinese:building_entrance).
    'suzhou':        style('hip', 'dark_oak', 'deepslate_tile', 'stone_bricks', 'dark_oak_log', 'dark_oak', 'plains', entr_name='chinese:building_entrance'),
}

# ---- host-palette override (2026-12-15, "attached buildings did not match the village palette"): every wood / stone / roof role of a
# style that has its own palette comes from tradewind-lib/src/main/resources/tradewind/palettes/<pal>.json (curated from tools/style-compat/census.json), not from the
# hand-set rows above. tnt_* rows (no palette, no census; the pal_name fallback is only ground/path) stay hand-set.
# CTOV variants without their own palette file use VARIANT_ROLES (top census picks, tools/style-compat/census.json ctov.<variant>.build).
_PALDIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..', 'tradewind-lib', 'src', 'main', 'resources', 'tradewind', 'palettes')
_PAL_OF = {'christmas': 'taiga', 'halloween': 'taiga', 'desert_oasis': 'desert', 'mesa_fortified': 'mesa', 'mushroom': 'plains', 'snowy_igloo': 'snowy',
           'savanna_na': 'savanna', 'jungle_tree': 'jungle', 'swamp_fortified': 'swamp', 'mountain_alpine': 'mountain', 'plains_fortified': 'plains',
           'taiga_fortified': 'taiga'}
VARIANT_ROLES = {   # planks, log, fence wood, roof wood-or-stone, stone
    'christmas': ('dark_oak', 'spruce', 'dark_oak', 'spruce', 'deepslate_bricks'),
    'halloween': ('dark_oak', 'dark_oak', 'dark_oak', 'dark_oak', 'deepslate_bricks'),
    'desert_oasis': ('spruce', 'oak', 'spruce', 'smooth_sandstone', 'smooth_sandstone'),
    'mesa_fortified': ('spruce', 'oak', 'spruce', 'smooth_red_sandstone', 'smooth_red_sandstone'),
    'mountain_alpine': ('dark_oak', 'spruce', 'dark_oak', 'dark_oak', 'stone_bricks'),
    'mushroom': ('spruce', 'oak', 'spruce', 'spruce', 'stone_bricks'),
    'plains_fortified': ('spruce', 'oak', 'oak', 'brick', 'stone_bricks'),   # roof: ctov plains_fortified is brick_stairs 314 / spruce 486 (census); red brick allowed here (Conner, 2026-12-16)
    'savanna_na': ('oak', 'acacia', 'spruce', 'spruce', 'stone_bricks'),
    'swamp_fortified': ('mangrove', 'mangrove', 'dark_oak', 'dark_oak', 'deepslate_bricks'),
    'taiga_fortified': ('spruce', 'spruce', 'spruce', 'spruce', 'deepslate_bricks'),
}
FAM['brick'] = ('bricks', 'brick_stairs', 'brick_slab')   # red clay brick: ONLY for host-matching roofs (ctov plains_fortified), Conner 2026-12-16
FAM['deepslate_brick'] = ('deepslate_bricks', 'deepslate_brick_stairs', 'deepslate_brick_slab')
_CUT = {'cut_sandstone': 'sandstone', 'cut_red_sandstone': 'red_sandstone'}   # no cut_* stairs/walls in vanilla


def _roof_slab_of(stairs): return stairs[:-len('_stairs')] + '_slab'


def apply_host_palettes():
    for name, s in STYLES.items():
        if name.startswith('tnt_'): continue
        pk = name[5:] if name.startswith('ctov_') else None
        pal = ('ctov_' + _PAL_OF.get(pk, pk)) if pk else name
        r = json.load(open(os.path.join(_PALDIR, pal + '.json')))['roles']
        planks, log, fw, roof, stone = r['planks'], r['log'], r['wood'], r['roof'], r['stone']
        if pk in VARIANT_ROLES:
            pw, lw, fwood, rf, stone = VARIANT_ROLES[pk]
            planks, log, fw = pw + '_planks', lw + '_log', fwood
            roof = rf + '_stairs'
            r = dict(r, stripped_log='stripped_' + log, door=fw + '_door', trapdoor=fw + '_trapdoor', fence=fw + '_fence')
        stone = _CUT.get(stone, stone)
        stem = roof[:-len('_stairs')]
        s.update(plank=planks, log=log, stripped=r['stripped_log'], fence=r['fence'], gate=r['fence'] + '_gate', door=r['door'], trapdoor=r['trapdoor'],
                 roof_stair=roof, roof_slab=_roof_slab_of(roof), roof_block=FAM[stem][0] if stem in FAM else planks, base=stone)
apply_host_palettes()

# Not covered on purpose: ctov underground (cave village), TnT piglin (nether hoglin village), nilotic (floor connectors),
# wandering-trader camp; TnT lighthouse/grove/savanna-plateau/snowy-slopes/sunflower-farm styles have no house pool.

# template-pool id -> style key. The mod also auto-detects unknown "village/**/house(s)" pools at runtime (see VillagePools).
POOL_MAP = {f'minecraft:village/{k}/houses': k for k in ('plains', 'desert', 'savanna', 'snowy', 'taiga')}
for k in STYLES:
    if k.startswith('ctov_'):
        POOL_MAP[f'ctov:village/{k[5:]}/house'] = k
    elif k.startswith('tnt_'):
        n = k[4:]
        ex = n in ('classic', 'iberian', 'mediterranean', 'rustic', 'swedish', 'tudor')
        if n == 'mediterranean':
            POOL_MAP['kaisyn:village/exclusives/mediterranean/houses/regular'] = k
        else:
            POOL_MAP[f"kaisyn:village/{'exclusives/' if ex else ''}{n}/houses"] = k
POOL_MAP.update({f'tradewind_epic:village/{k}/houses': f'epic_{k}' for k in ('plains', 'desert', 'savanna', 'snowy', 'taiga')})
POOL_MAP['joshie:village/ocean/houses'] = 'tidal_ocean'
POOL_MAP['chinese:village/houses'] = 'suzhou'
# Ride-in clearance for a mounted player (horse ~1.6 + rider ~ 3 blocks; horse 1.4 wide):
# doorway >= 3 high (2-high door + open transom), ceiling >= 3 everywhere on the door-to-door aisle
# (walls y1..4, roof deck at ROOF_Y=5, hanging lantern at y4 leaves 3), aisle >= 2 wide.
# Checked by tools/measure_stable.py (run after regenerating).
WALL_TOP = 4
ROOF_Y = WALL_TOP + 1
SX, SY, SZ = 9, ROOF_Y + 3, 9
ENTR_Z = 4


def style_tweak(b, style):
    """ctov_beach (Conner, 2026-12-16, 'stable does not match town style'): the village's houses are stripped-jungle-log walls (census 784 of ~1200 wood blocks)
    under dark spruce-brown roofs and spruce fences, not tan jungle planks. Walls above the ground layer: jungle_planks (y>=1) and stone walling (cut_sandstone/cobblestone/stone_bricks, y>=2, plinth stays) -> stripped_jungle_log (axis y);
    roof stairs/slabs: jungle -> spruce. Other styles untouched."""
    if style != 'ctov_beach': return b
    snap = {pos: (b.palette[i][1], b.palette[i][2], nbt) for pos, (i, nbt) in b.blocks.items()}
    for (x, y, z), (nm, pr, nbt) in snap.items():
        if (nm == 'jungle_planks' and y >= 1) or (nm in ('cut_sandstone', 'cobblestone', 'stone_bricks') and y >= 2):   # stone plinth (y 0-1) stays, the walls above are log
            b.set(x, y, z, 'stripped_jungle_log', {'axis': 'y'}, nbt)
        elif nm in ('jungle_stairs', 'jungle_slab'): b.set(x, y, z, 'spruce' + nm[len('jungle'):], pr, nbt)
    return b


class Builder:
    def __init__(self):
        self.palette, self.blocks = [], {}

    def idx(self, name, props=None):
        key = (name, tuple(sorted((props or {}).items())))
        if key not in [p[0] for p in self.palette]:
            self.palette.append((key, name, props or {}))
        return [p[0] for p in self.palette].index(key)

    def set(self, x, y, z, name, props=None, nbt=None):
        self.blocks[(x, y, z)] = (self.idx(name, props), nbt)

    def fill(self, x1, y1, z1, x2, y2, z2, name, props=None):
        for x in range(x1, x2 + 1):
            for y in range(y1, y2 + 1):
                for z in range(z1, z2 + 1):
                    self.set(x, y, z, name, props)

    def to_nbt(self, size, entities=None):
        pal = List[Compound]([Compound({'Name': String('minecraft:' + n if ':' not in n else n),
                                        **({'Properties': Compound({k: String(v) for k, v in pr.items()})} if pr else {})})
                              for _, n, pr in self.palette])
        blocks = List[Compound]()
        for (x, y, z), (i, nbt) in sorted(self.blocks.items()):
            b = Compound({'pos': List[Int]([Int(x), Int(y), Int(z)]), 'state': Int(i)})
            if nbt: b['nbt'] = nbt
            blocks.append(b)
        root = Compound({'size': List[Int]([Int(v) for v in size]), 'palette': pal, 'blocks': blocks,
                         'entities': entities or List[Compound](), 'DataVersion': Int(DATA_VERSION)})
        return File(root, gzipped=True)


def jigsaw(name, target, pool, final_state, joint):
    return Compound({'id': String('minecraft:jigsaw'), 'name': String(name), 'target': String(target), 'pool': String(pool),
                     'final_state': String(final_state), 'joint': String(joint)})


def stair(name, facing):
    return name, {'facing': facing, 'half': 'bottom', 'shape': 'straight', 'waterlogged': 'false'}


def slab(b, x, y, z, name, typ='bottom'):
    b.set(x, y, z, name, {'type': typ, 'waterlogged': 'false'})


def roof_gable(b, s):
    """Gable along z: eave stairs at x=0/6, second tier x=1/5, ridge at x=3."""
    P, RS, RB, R = s['plank'], s['roof_stair'], s['roof_block'], ROOF_Y
    for x in range(1, 6):
        for z in range(1, 8): b.set(x, R, z, P)
    for z in range(0, 9):
        b.set(0, R, z, *stair(RS, 'east'))
        b.set(6, R, z, *stair(RS, 'west'))
        b.set(1, R + 1, z, *stair(RS, 'east'))
        b.set(5, R + 1, z, *stair(RS, 'west'))
        for x in (2, 3, 4): b.set(x, R + 1, z, RB)
        b.set(2, R + 2, z, *stair(RS, 'east'))
        b.set(4, R + 2, z, *stair(RS, 'west'))
        b.set(3, R + 2, z, RB)


def roof_flat(b, s):
    """Flat adobe/terrace roof: slab overhang ring, solid deck, low parapet."""
    P, RB, RSL, R = s['plank'], s['roof_block'], s['roof_slab'], ROOF_Y
    for x in range(1, 6):
        for z in range(1, 8): b.set(x, R, z, RB)
    for x in range(0, 7):
        for z in range(0, 9):
            if x in (0, 6) or z in (0, 8): slab(b, x, R, z, RSL)
    for x in range(1, 6):
        for z in range(1, 8):
            if x in (1, 5) or z in (1, 7): slab(b, x, R + 1, z, RSL)
    # protruding roof beams (vigas) on the street-facing wall
    for z in (2, 6): b.set(0, R - 1, z, s['log'], {'axis': 'x'} if 'log' in s['log'] else None)


def _ring(b, y, x1, x2, z1, z2, RS, RB):
    for x in range(x1, x2 + 1):
        b.set(x, y, z1, *stair(RS, 'south')); b.set(x, y, z2, *stair(RS, 'north'))
    for z in range(z1, z2 + 1):
        b.set(x1, y, z, *stair(RS, 'east')); b.set(x2, y, z, *stair(RS, 'west'))
    for x, z in ((x1, z1), (x2, z1), (x1, z2), (x2, z2)):
        b.set(x, y, z, RB)


def roof_hip(b, s):
    """Hip (pyramid) roof: three shrinking stair rings, full-block corners."""
    P, RS, RB, R = s['plank'], s['roof_stair'], s['roof_block'], ROOF_Y
    for x in range(1, 6):
        for z in range(1, 8): b.set(x, R, z, P)
    _ring(b, R, 0, 6, 0, 8, RS, RB)
    for x in range(2, 5):
        for z in range(2, 7): b.set(x, R + 1, z, RB)
    _ring(b, R + 1, 1, 5, 1, 7, RS, RB)
    for z in range(3, 6): b.set(3, R + 2, z, RB)
    _ring(b, R + 2, 2, 4, 2, 6, RS, RB)
    for z in range(3, 6): b.set(3, R + 2, z, RB)


ROOFS = {'gable': roof_gable, 'flat': roof_flat, 'hip': roof_hip}



def build_stable(style, s, with_jigsaw):
    b = Builder()
    P, L, B = s['plank'], s['log'], s['base']
    # foundation ring + floor (y=0 is village ground level)
    b.fill(1, 0, 1, 5, 0, 7, B)
    b.fill(2, 0, 2, 4, 0, 6, P)
    # walls: cobble course (y1) then planks, corner posts
    for y in (1,):
        for x in range(1, 6):
            for z in (1, 7): b.set(x, y, z, B)
        for z in range(1, 8):
            for x in (1, 5): b.set(x, y, z, B)
    for y in range(2, WALL_TOP + 1):
        for x in range(1, 6):
            for z in (1, 7): b.set(x, y, z, P)
        for z in range(1, 8):
            for x in (1, 5): b.set(x, y, z, P)
    for x, z in ((1, 1), (5, 1), (1, 7), (5, 7)):
        for y in range(1, WALL_TOP + 1): b.set(x, y, z, L, {'axis': 'y'} if 'log' in L else None)
    # windows (open wooden shutters, no glass)
    for (x, z, facing) in ((3, 1, 'south'), (3, 7, 'north'), (1, 2, 'east'), (1, 6, 'east'), (5, 2, 'west'), (5, 6, 'west')):
        b.set(x, 2, z, s['trapdoor'], {'facing': facing, 'half': 'bottom', 'open': 'true', 'powered': 'false', 'waterlogged': 'false'})
    # doors: west (street) and east (paddock). Facing = side the door faces when closed.
    b.set(1, 1, ENTR_Z, s['door'], {'facing': 'west', 'half': 'lower', 'hinge': 'left', 'open': 'false', 'powered': 'false'})
    b.set(1, 2, ENTR_Z, s['door'], {'facing': 'west', 'half': 'upper', 'hinge': 'left', 'open': 'false', 'powered': 'false'})
    b.set(5, 1, ENTR_Z, s['door'], {'facing': 'east', 'half': 'lower', 'hinge': 'left', 'open': 'false', 'powered': 'false'})
    b.set(5, 2, ENTR_Z, s['door'], {'facing': 'east', 'half': 'upper', 'hinge': 'left', 'open': 'false', 'powered': 'false'})
    # open transom above each door: doorway is 3 high so a mounted player rides through
    for x in (1, 5): b.set(x, 3, ENTR_Z, 'air')
    ROOFS[s['shape']](b, s)
    # interior: farrier station + anvil + barrel + bed + lantern
    b.set(4, 1, 2, 'tradewind_horseshoes:farrier_station')
    b.set(4, 1, 3, 'anvil', {'facing': 'east'})
    b.set(2, 1, 2, 'barrel', {'facing': 'up', 'open': 'false'})
    b.set(2, 1, 6, 'red_bed', {'facing': 'south', 'occupied': 'false', 'part': 'foot'})
    b.set(2, 1, 7, 'red_bed', {'facing': 'south', 'occupied': 'false', 'part': 'head'})
    b.set(3, WALL_TOP, 4, 'lantern', {'hanging': 'true', 'waterlogged': 'false'})
    # paddock east of the workshop (x=6..8): packed dirt floor, fence ring, hay, trough, gate
    b.fill(6, 0, 1, 8, 0, 7, 'coarse_dirt')
    fence = {'east': 'false', 'north': 'false', 'south': 'false', 'waterlogged': 'false', 'west': 'false'}
    for x in range(6, 9):
        for z in (1, 7): b.set(x, 1, z, s['fence'], fence)
    for z in range(1, 8):
        b.set(8, 1, z, s['fence'], fence)
    b.set(8, 1, 4, s['gate'], {'facing': 'east', 'in_wall': 'false', 'open': 'false', 'powered': 'false'})
    b.set(7, 1, 2, 'hay_block', {'axis': 'y'})
    b.set(7, 1, 3, 'hay_block', {'axis': 'x'})
    b.set(7, 1, 6, 'water_cauldron', {'level': '3'})
    # street connection and interior villager spawn
    entr_state = f"minecraft:{s['entr']}[facing=east,half=bottom,shape=straight,waterlogged=false]"
    if with_jigsaw:
        # same connector every vanilla/CTOV/TnT house uses: name building_entrance, target+pool empty (the street's jigsaw targets our name)
        if s['entr_name']:   # a village with its own connector name (the Chinese datapack): name = target, aligned
            b.set(0, 0, ENTR_Z, 'jigsaw', {'orientation': 'west_up'},
                  jigsaw(s['entr_name'], s['entr_name'], 'minecraft:empty', entr_state, 'aligned'))
        else:
            b.set(0, 0, ENTR_Z, 'jigsaw', {'orientation': 'west_up'},
                  jigsaw('minecraft:building_entrance', 'minecraft:empty', 'minecraft:empty', entr_state, 'rollable'))
        b.set(3, 0, ENTR_Z, 'jigsaw', {'orientation': 'up_north'},
              jigsaw('minecraft:bottom', 'minecraft:bottom', f"tradewind_horseshoes:village/farrier_villager_{VKEY[s['vtype']]}", f"minecraft:{P}", 'rollable'))
    else:
        b.set(0, 0, ENTR_Z, s['entr'], {'facing': 'east', 'half': 'bottom', 'shape': 'straight', 'waterlogged': 'false'})
    # fill the rest of the bounding box with air so the template clears vegetation/terrain
    for x in range(SX):
        for y in range(SY):
            for z in range(SZ):
                if (x, y, z) not in b.blocks: b.set(x, y, z, 'air')
    return b.to_nbt((SX, SY, SZ))


def build_villager(s):
    b = Builder()
    b.set(0, 1, 0, 'air'); b.set(0, 2, 0, 'air')
    b.set(0, 0, 0, 'jigsaw', {'orientation': 'down_south'}, jigsaw('minecraft:bottom', 'minecraft:bottom', 'minecraft:empty', 'minecraft:structure_void', 'rollable'))
    villager = Compound({
        'id': String('minecraft:villager'), 'Age': Int(0), 'Health': Float(20.0), 'PersistenceRequired': Byte(0), 'CanPickUpLoot': Byte(1),
        'VillagerData': Compound({'profession': String('tradewind_horseshoes:farrier'), 'level': Int(1), 'type': String('minecraft:' + s['vtype'])}),
        'Xp': Int(0), 'Rotation': List[Float]([Float(48.8), Float(0.0)]), 'Motion': List[Double]([Double(0.0), Double(-0.0784), Double(0.0)]),
        'OnGround': Byte(1), 'Inventory': List[Compound]()})
    ents = List[Compound]([Compound({'nbt': villager, 'blockPos': List[Int]([Int(0), Int(1), Int(0)]),
                                     'pos': List[Double]([Double(0.5), Double(1.0), Double(0.5)])})])
    return b.to_nbt((1, 3, 1), ents)


VKEY = {'plains': 'plains', 'desert': 'desert', 'savanna': 'savanna', 'snow': 'snowy', 'taiga': 'taiga', 'jungle': 'jungle', 'swamp': 'swamp'}
VANILLA = ('plains', 'desert', 'savanna', 'snowy', 'taiga')


def main():
    for d in ('structure/village', 'worldgen/template_pool/village', 'vr_structures', 'vr_structure_meta'):
        os.makedirs(os.path.join(OUT, d), exist_ok=True)
    # one villager-spawn template + pool per villager type
    done = set()
    for style, s in STYLES.items():
        k = VKEY[s['vtype']]
        if k not in done:
            done.add(k)
            build_villager(s).save(os.path.join(OUT, f'structure/village/farrier_villager_{k}.nbt'))
            pool = {'name': f'tradewind_horseshoes:village/farrier_villager_{k}', 'fallback': 'minecraft:empty', 'elements': [
                {'weight': 1, 'element': {'element_type': 'minecraft:legacy_single_pool_element',
                                          'location': f'tradewind_horseshoes:village/farrier_villager_{k}',
                                          'processors': 'minecraft:empty', 'projection': 'rigid'}}]}
            json.dump(pool, open(os.path.join(OUT, f'worldgen/template_pool/village/farrier_villager_{k}.json'), 'w'), indent=2)
    for style, s in STYLES.items():
        build_stable(style, s, True).save(os.path.join(OUT, f'structure/village/farrier_stable_{style}.nbt'))
        if style in VANILLA:  # Village Expansion catalogue entries only for the vanilla biome categories
            build_stable(style, s, False).save(os.path.join(OUT, f'structure/village/farrier_stable_{style}_ve.nbt'))
            ve = {'type': 'work', 'structure': f'tradewind_horseshoes:village/farrier_stable_{style}_ve', 'categories': [style], 'weight': 2}
            json.dump(ve, open(os.path.join(OUT, f'vr_structures/farrier_stable_{style}.json'), 'w'), indent=2)
            # VE wants verified meta (facing/size/type); entrance on the west side like vanilla's plains_small_house_1 (facing 90)
            meta = {'key': f'tradewind_horseshoes:village/farrier_stable_{style}_ve', 'verified': True, 'facing': 90,
                    'width': SX, 'height': SY, 'depth': SZ, 'yOffset': 0, 'type': 'WORK', 'subtype': '', 'variantOf': ''}
            json.dump(meta, open(os.path.join(OUT, f'vr_structure_meta/farrier_stable_{style}_ve.json'), 'w'), indent=2)
    # pool -> style table read by VillagePools at server start
    res = os.path.join(OUT, '..', '..', 'farrier_village_styles.json')
    json.dump({'pools': POOL_MAP, 'styles': sorted(STYLES)}, open(res, 'w'), indent=1)
    print('generated', len(STYLES), 'styles,', len(POOL_MAP), 'pool mappings')


if __name__ == '__main__':
    main()
