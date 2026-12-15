#!/usr/bin/env python3
"""Generates the Inn village templates (placeholder design pending the canonical inn pick, MM-199; original, no copied builds).

Writes into src/main/resources/data/tradewind_horseshoes/:
  structure/village/inn_<style>.nbt                 jigsaw house for the village house pools (street entrance + Innkeeper spawn)
  structure/village/innkeeper_villager_<vtype>.nbt  1x3x1 template holding an Innkeeper, referenced by the inn's spawn jigsaw
  worldgen/template_pool/village/innkeeper_villager_<vtype>.json
Styles: the five vanilla village styles; InnPools maps CTOV / Towns and Towers pools onto the nearest one.
Run: python3 tools/gen_inn.py   (no dependencies: tiny NBT writer below)
"""
import gzip, json, os, struct

OUT = os.path.join(os.path.dirname(__file__), '..', 'src', 'main', 'resources', 'data', 'tradewind_horseshoes')
DATA_VERSION = 3955  # 1.21.1

# ---- minimal NBT writer: values are (tag_id, payload) ----
def B(v): return (1, v)
def I(v): return (3, v)
def F(v): return (5, v)
def D(v): return (6, v)
def S(v): return (8, v)
def L(tid, items): return (9, (tid, items))
def C(d): return (10, d)

def _payload(tid, v, out):
    if tid == 1: out += struct.pack('>b', v)
    elif tid == 3: out += struct.pack('>i', v)
    elif tid == 5: out += struct.pack('>f', v)
    elif tid == 6: out += struct.pack('>d', v)
    elif tid == 8:
        b = v.encode('utf-8'); out += struct.pack('>H', len(b)) + b
    elif tid == 9:
        et, items = v
        out += struct.pack('>bi', et if items else (et or 0), len(items))
        for it in items: _payload(et, it[1], out)
    elif tid == 10:
        for k, (t, p) in v.items():
            kb = k.encode('utf-8'); out += struct.pack('>bH', t, len(kb)) + kb; _payload(t, p, out)
        out += b'\x00'
    else: raise ValueError(tid)

def save(root, path):
    out = bytearray(b'\x0a\x00\x00'); _payload(10, root, out)
    with gzip.open(path, 'wb') as f: f.write(bytes(out))

class Builder:
    def __init__(self): self.blocks = {}
    def set(self, x, y, z, name, props=None, nbt=None):
        self.blocks[(x, y, z)] = (name if ':' in name else 'minecraft:' + name, tuple(sorted((props or {}).items())), nbt)
    def to_nbt(self, size, entities=()):
        palette, idx, blocks = [], {}, []
        for pos, (name, props, nbt) in sorted(self.blocks.items(), key=lambda kv: (kv[0][1], kv[0][2], kv[0][0])):
            key = (name, props)
            if key not in idx:
                idx[key] = len(palette)
                e = {'Name': S(name)}
                if props: e['Properties'] = C({k: S(v) for k, v in props})
                palette.append(C(e))
            b = {'pos': L(3, [I(c) for c in pos]), 'state': I(idx[key])}
            if nbt: b['nbt'] = C(nbt)
            blocks.append(C(b))
        return {'DataVersion': I(DATA_VERSION), 'size': L(3, [I(s) for s in size]), 'palette': L(10, palette),
                'blocks': L(10, blocks), 'entities': L(10, list(entities))}

def jigsaw(name, target, pool, final_state, joint):
    return {'id': S('minecraft:jigsaw'), 'name': S(name), 'target': S(target), 'pool': S(pool),
            'final_state': S(final_state), 'joint': S(joint), 'placement_priority': I(0), 'selection_priority': I(0)}

# style: wall planks, corner log, base, roof block/slab, door/fence wood, villager type
STYLES = {
    'plains':  dict(wall='oak_planks', log='oak_log', base='cobblestone', roof='oak_planks', slab='oak_slab', wood='oak', vtype='plains'),
    'taiga':   dict(wall='spruce_planks', log='spruce_log', base='cobblestone', roof='spruce_planks', slab='spruce_slab', wood='spruce', vtype='taiga'),
    'snowy':   dict(wall='spruce_planks', log='spruce_log', base='cobblestone', roof='spruce_planks', slab='spruce_slab', wood='spruce', vtype='snow'),
    'savanna': dict(wall='acacia_planks', log='acacia_log', base='cobblestone', roof='acacia_planks', slab='acacia_slab', wood='acacia', vtype='savanna'),
    'desert':  dict(wall='smooth_sandstone', log='cut_sandstone', base='sandstone', roof='smooth_sandstone', slab='smooth_sandstone_slab', wood='jungle', vtype='desert'),
}
# Every other village style in gen_stable.STYLES (CTOV, TnT, Epic, tidal, Chinese): same inn, that style's blocks. The five originals above stay hand-set.
def _from_stable():
    import importlib.util
    here = os.path.dirname(os.path.abspath(__file__))
    src = os.path.join(here, 'gen_stable.py')
    if not os.path.exists(src): src = os.path.join(here, 'gen_stable_legacy.py')  # public export: own original style table
    sp = importlib.util.spec_from_file_location('gen_stable', src)
    m = importlib.util.module_from_spec(sp); sp.loader.exec_module(m)
    out = {}
    for name, st in m.STYLES.items():
        if name in STYLES: continue
        out[name] = dict(wall=st['plank'], log=st['log'], base=st['base'], roof=st['roof_block'], slab=st['roof_slab'],
                         wood=st['fence'][:-len('_fence')], vtype=st['vtype'], entr_name=st['entr_name'])
    return out
try:
    STYLES.update(_from_stable())
except ImportError:
    print('nbtlib missing: only the five vanilla inns generated')
SX, SY, SZ, ENTR_Z = 10, 7, 9, 4

def build_inn(s):
    b = Builder()
    vt = s['vtype']
    for x in range(1, SX):
        for z in range(SZ):
            edge = x in (1, SX - 1) or z in (0, SZ - 1)
            b.set(x, 0, z, s['base'] if edge else s['wall'])
            if edge:
                corner = x in (1, SX - 1) and z in (0, SZ - 1)
                for y in range(1, 4):
                    window = y == 2 and not corner and (z in (2, 6) and x in (1, SX - 1) or x in (3, 7) and z in (0, SZ - 1))
                    b.set(x, y, z, s['log'] if corner else ('glass_pane' if window else s['wall']),
                          ({'north': 'false', 'south': 'false', 'east': 'false', 'west': 'false', 'waterlogged': 'false'} if window else None))
            b.set(x, 4, z, s['roof'])
            if not edge: b.set(x, 5, z, s['slab'], {'type': 'bottom', 'waterlogged': 'false'})
    # glass panes: connect along their wall
    for (x, y, z), (n, p, _) in list(b.blocks.items()):
        if n.endswith('glass_pane'):
            axis = {'north': 'true', 'south': 'true'} if x in (1, SX - 1) else {'east': 'true', 'west': 'true'}
            props = dict(p); props.update(axis); b.set(x, y, z, 'glass_pane', props)
    # door in the west wall, street side
    d = s['wood'] + '_door'
    b.set(1, 1, ENTR_Z, d, {'facing': 'east', 'half': 'lower', 'hinge': 'left', 'open': 'false', 'powered': 'false'})
    b.set(1, 2, ENTR_Z, d, {'facing': 'east', 'half': 'upper', 'hinge': 'left', 'open': 'false', 'powered': 'false'})
    b.set(1, 3, ENTR_Z, s['wall'])
    # common room: counter (Innkeeper job block + stop anchor), lantern, barrel, a table
    b.set(5, 1, 2, 'tradewind_horseshoes:inn_counter')
    b.set(4, 1, 2, s['wood'] + '_stairs' if s['wood'] != 'jungle' else 'jungle_stairs', {'facing': 'south', 'half': 'top', 'shape': 'straight', 'waterlogged': 'false'})
    b.set(5, 2, 2, 'lantern', {'hanging': 'false', 'waterlogged': 'false'})
    b.set(8, 1, 1, 'barrel', {'facing': 'up', 'open': 'false'})
    b.set(3, 1, 7, s['wood'] + '_fence', {'north': 'false', 'south': 'false', 'east': 'false', 'west': 'false', 'waterlogged': 'false'})
    b.set(3, 2, 7, 'lantern', {'hanging': 'false', 'waterlogged': 'false'})
    # two guest beds along the east side
    for z in (5, 7):
        b.set(6, 1, z, 'red_bed' if z == 5 else 'white_bed', {'facing': 'east', 'part': 'foot', 'occupied': 'false'})
        b.set(7, 1, z, 'red_bed' if z == 5 else 'white_bed', {'facing': 'east', 'part': 'head', 'occupied': 'false'})
    b.set(8, 1, 6, 'chest', {'facing': 'west', 'type': 'single', 'waterlogged': 'false'})
    # street connection + Innkeeper spawn (same connectors as the Farrier Stable)
    en = s.get('entr_name')
    b.set(0, 0, ENTR_Z, 'jigsaw', {'orientation': 'west_up'},
          jigsaw(en, en, 'minecraft:empty', f"minecraft:{s['base']}", 'aligned') if en else
          jigsaw('minecraft:building_entrance', 'minecraft:empty', 'minecraft:empty', f"minecraft:{s['base']}", 'rollable'))
    b.set(3, 0, ENTR_Z, 'jigsaw', {'orientation': 'up_north'},
          jigsaw('minecraft:bottom', 'minecraft:bottom', f'tradewind_horseshoes:village/innkeeper_villager_{vt}', f"minecraft:{s['wall']}", 'rollable'))
    for x in range(SX):
        for y in range(SY):
            for z in range(SZ):
                if (x, y, z) not in b.blocks: b.set(x, y, z, 'air')
    return b.to_nbt((SX, SY, SZ))

def build_villager(vtype):
    b = Builder()
    b.set(0, 1, 0, 'air'); b.set(0, 2, 0, 'air')
    b.set(0, 0, 0, 'jigsaw', {'orientation': 'down_south'}, jigsaw('minecraft:bottom', 'minecraft:bottom', 'minecraft:empty', 'minecraft:structure_void', 'rollable'))
    v = {'id': S('minecraft:villager'), 'Age': I(0), 'Health': F(20.0), 'PersistenceRequired': B(0), 'CanPickUpLoot': B(1),
         'VillagerData': C({'profession': S('tradewind_horseshoes:innkeeper'), 'level': I(1), 'type': S('minecraft:' + vtype)}),
         'Xp': I(0), 'Rotation': L(5, [F(48.8), F(0.0)]), 'OnGround': B(1), 'Inventory': L(10, [])}
    ent = C({'nbt': C(v), 'blockPos': L(3, [I(0), I(1), I(0)]), 'pos': L(6, [D(0.5), D(1.0), D(0.5)])})
    return b.to_nbt((1, 3, 1), [ent])

def main():
    for d in ('structure/village', 'worldgen/template_pool/village'):
        os.makedirs(os.path.join(OUT, d), exist_ok=True)
    for vt in sorted({s['vtype'] for s in STYLES.values()}):
        save(build_villager(vt), os.path.join(OUT, f'structure/village/innkeeper_villager_{vt}.nbt'))
        pool = {'name': f'tradewind_horseshoes:village/innkeeper_villager_{vt}', 'fallback': 'minecraft:empty', 'elements': [
            {'weight': 1, 'element': {'element_type': 'minecraft:legacy_single_pool_element',
                                      'location': f'tradewind_horseshoes:village/innkeeper_villager_{vt}', 'processors': 'minecraft:empty', 'projection': 'rigid'}}]}
        with open(os.path.join(OUT, f'worldgen/template_pool/village/innkeeper_villager_{vt}.json'), 'w') as f: json.dump(pool, f, indent=2)
    for name, s in STYLES.items():
        save(build_inn(s), os.path.join(OUT, f'structure/village/inn_{name}.nbt'))
    print('generated', len(STYLES), 'inn styles')

if __name__ == '__main__':
    main()
