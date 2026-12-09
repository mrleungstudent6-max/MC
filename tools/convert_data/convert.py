#!/usr/bin/env python3
"""Convert upstream (1.21.1 / NeoForge) Farmer's Delight data to Minecraft 26.4 + Fabric formats.
Idempotent-ish: run once on a pristine upstream copy. Usage: convert.py <data_dir>"""
import json, sys, os, glob, shutil

ROOT = sys.argv[1] if len(sys.argv) > 1 else '/home/user/mc/src/main/resources/data'
FD = os.path.join(ROOT, 'farmersdelight')
deleted = []

ABILITY_TAG = {  # replaces farmersdelight:item_ability
    'axe_dig': 'minecraft:axes', 'axe_strip': 'minecraft:axes', 'hoe_dig': 'minecraft:hoes',
    'shovel_dig': 'minecraft:shovels', 'pickaxe_dig': 'minecraft:pickaxes',
    'shears_dig': 'c:tools/shear', 'shears_harvest': 'c:tools/shear',
    'knife_dig': 'c:tools/knife', 'knife_harvest': 'c:tools/knife',
}
LOAD_COND = lambda: [{'condition': 'farmersdelight:vanilla_crates_enabled'}]

def load(p):
    with open(p) as f: return json.load(f)
def save(p, d):
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w') as f: json.dump(d, f, indent=2); f.write('\n')
def rm(p):
    os.remove(p); deleted.append(os.path.relpath(p, ROOT))

# ---------- predicates ----------
def entity_pred(p):
    if not isinstance(p, dict): return p
    out = {}
    for k, v in p.items():
        nk = {'type': 'entity_type'}.get(k, k)
        if ':' not in nk: nk = 'minecraft:' + nk
        out[nk] = v
    return out

def collapse(conds):
    conds = [c for c in conds if c]
    if not conds: return None
    return conds[0] if len(conds) == 1 else {'type': 'minecraft:all_of', 'terms': conds}

def cond(c):
    if isinstance(c, str): return c
    if 'type' in c and 'condition' not in c: return c
    c = dict(c); n = c.pop('condition')
    if n == 'neoforge:can_item_perform_ability':
        return {'type': 'minecraft:match_tool', 'predicate': {'items': '#' + ABILITY_TAG[c['ability']]}}
    if n == 'minecraft:block_state_property':
        o = {'type': 'minecraft:match_block', 'blocks': c['block']}
        if c.get('properties'): o['state'] = c['properties']
        return o
    o = {'type': n}
    if n in ('minecraft:any_of', 'minecraft:all_of'):
        o['terms'] = [cond(t) for t in c['terms']]; return o
    if n == 'minecraft:inverted':
        o['term'] = cond(c['term']); return o
    for k, v in c.items():
        o[k] = entity_pred(v) if (n == 'minecraft:entity_properties' and k == 'predicate') else v
    return o

def intprov(v):
    if isinstance(v, float) and v == int(v): return int(v)
    if isinstance(v, dict):
        v = dict(v)
        for k in ('min', 'max', 'value', 'min_inclusive', 'max_inclusive'):
            if k in v: v[k] = intprov(v[k])
    return v

def func(f):
    if 'type' in f and 'function' not in f: return f
    f = dict(f); n = f.pop('function'); o = {'type': n}
    cs = f.pop('conditions', None)
    if cs: o['condition'] = collapse([cond(c) for c in cs])
    for k, v in f.items():
        if (n == 'minecraft:set_count' and k == 'count') or (n == 'minecraft:enchant_with_levels' and k == 'levels'):
            v = intprov(v)
        o[k] = v
    return o

def modifier(fs):
    fs = [func(f) for f in fs]
    return fs[0] if len(fs) == 1 else fs

def common(d):
    d = dict(d)
    if 'conditions' in d:
        c = collapse([cond(x) for x in d.pop('conditions')])
        if c: d['condition'] = c
    if 'functions' in d:
        d['modifier'] = modifier(d.pop('functions'))
    return d

def entry(e):
    e = common(e)
    if 'children' in e: e['children'] = [entry(c) for c in e['children']]
    return e

def pool(p):
    p = common(p)
    p['entries'] = [entry(e) for e in p['entries']]
    p['rolls'] = intprov(p['rolls'])
    if p.get('bonus_rolls') in (0, 0.0): p.pop('bonus_rolls')
    return p

def loot_table(d):
    d = common(d)
    d['pools'] = [pool(p) for p in d.get('pools', [])]
    return d

# ---------- ingredients ----------
def combine(items):
    flat = []
    for i in items:
        if isinstance(i, list): flat += i
        else: flat.append(i)
    if len(flat) == 1: return flat[0]
    if all(isinstance(i, str) and not i.startswith('#') for i in flat): return flat
    return {'fabric:type': 'fabric:any', 'ingredients': flat}

def ing(x):
    if isinstance(x, str): return x
    if isinstance(x, list): return combine([ing(i) for i in x])
    t = x.get('type')
    if 'item' in x: return x['item']
    if 'tag' in x: return '#' + x['tag']
    if t == 'neoforge:compound': return combine([ing(c) for c in x['children']])
    if t == 'neoforge:difference':
        return {'fabric:type': 'fabric:difference', 'base': ing(x['base']), 'subtracted': ing(x['subtracted'])}
    if t == 'farmersdelight:item_ability': return '#' + ABILITY_TAG[x['action']]
    raise ValueError(x)

def tool_ing(t):
    if isinstance(t, list):
        non = [i for i in t if not (isinstance(i, dict) and i.get('type') == 'farmersdelight:item_ability')]
        if non: t = non
    return ing(t)

def recipe(d):
    d = dict(d)
    if 'neoforge:conditions' in d:
        d.pop('neoforge:conditions'); d['fabric:load_conditions'] = LOAD_COND()
    t = d.get('type')
    if 'key' in d: d['key'] = {k: ing(v) for k, v in d['key'].items()}
    if 'ingredient' in d: d['ingredient'] = ing(d['ingredient'])
    if 'ingredients' in d: d['ingredients'] = [ing(i) for i in d['ingredients']]
    for k in ('template', 'base', 'addition'):
        if k in d: d[k] = ing(d[k])
    if 'tool' in d: d['tool'] = tool_ing(d['tool'])
    if isinstance(d.get('result'), dict) and d['result'].get('count') == 1: d['result'].pop('count')
    return d

# ---------- advancements ----------
def dmg(p):
    p = dict(p)
    for k in ('direct_entity', 'source_entity'):
        if k in p: p[k] = entity_pred(p[k])
    if 'tags' in p:
        p['tags'] = [dict(t, id=('#' + t['id'] if not t['id'].startswith('#') else t['id'])) for t in p['tags']]
    return p

def criterion(c):
    c = dict(c)
    cs = c.get('conditions')
    if cs:
        cs = dict(cs)
        if 'recipe' in cs: cs['recipes'] = cs.pop('recipe')
        for k in ('player', 'location', 'entity', 'source'):
            if k in cs and isinstance(cs[k], list):
                v = collapse([cond(x) for x in cs[k]])
                if v: cs[k] = v
                else: del cs[k]
        if 'damage' in cs:
            dm = dict(cs['damage'])
            if 'type' in dm: dm['type'] = dmg(dm['type'])
            if 'source_entity' in dm: dm['source_entity'] = entity_pred(dm['source_entity'])
            cs['damage'] = dm
        c['conditions'] = cs
    return c

def advancement(d):
    d = dict(d)
    if 'neoforge:conditions' in d:
        d.pop('neoforge:conditions'); d['fabric:load_conditions'] = LOAD_COND()
    d['criteria'] = {k: criterion(v) for k, v in d['criteria'].items()}
    disp = d.get('display')
    if disp:
        ic = disp['icon']
        if ic.get('count') == 1: ic.pop('count')
        bg = disp.get('background')
        if bg and bg.endswith('.png'):
            ns, p = bg.split(':'); disp['background'] = ns + ':' + p[len('textures/'):-4]
    return d

# ---------- worldgen ----------
def state(s):
    o = {'id': s['Name']}
    if 'Properties' in s: o['properties'] = s['Properties']
    return o

def provider(p):
    t = p['type']
    if t == 'minecraft:simple_state_provider': return state(p['state'])
    if t == 'minecraft:randomized_int_state_provider':
        return {'type': 'minecraft:randomized_int', 'source': provider(p['source']),
                'property': p['property'], 'values': p['values']}
    raise ValueError(t)

def placed_inline(p):
    return {'feature': feature(p['feature']), 'placement': p['placement']}

def feature(f):
    t = f['type']; c = f.get('config', {})
    if t == 'minecraft:simple_block':
        return {'type': t, 'to_place': provider(c['to_place'])}
    if t in ('farmersdelight:wild_crop', 'farmersdelight:wild_rice'):
        o = {'type': t}
        if t == 'farmersdelight:wild_rice': c = {k: v for k, v in c.items() if k != 'feature'}  # unused upstream
        for k, v in c.items():
            o[k] = placed_inline(v) if k in ('primary_feature', 'secondary_feature', 'floor_feature') else \
                   (placed_inline(v) if k == 'feature' else v)
        return o
    if t == 'minecraft:random_patch':
        # random_patch no longer exists in 26.4; sandy shrub patch is unused by any placed feature
        inner = feature(c['feature']['feature'])
        return inner
    raise ValueError(t)

def convert_all():
    # loot tables
    for p in glob.glob(FD + '/loot_table/**/*.json', recursive=True):
        save(p, loot_table(load(p)))
    # loot modifiers
    for p in glob.glob(FD + '/loot_modifiers/*.json'):
        d = load(p)
        if d['type'] == 'farmersdelight:add_loot_table': rm(p); continue
        d['conditions'] = [cond(c) for c in d.get('conditions', [])]
        save(p, d)
    nf = os.path.join(ROOT, 'neoforge')
    for p in glob.glob(nf + '/loot_modifiers/*.json') + glob.glob(nf + '/data_maps/**/*.json', recursive=True):
        rm(p)
    # recipes
    for p in glob.glob(FD + '/recipe/**/*.json', recursive=True): save(p, recipe(load(p)))
    # advancements
    for p in glob.glob(FD + '/advancement/**/*.json', recursive=True): save(p, advancement(load(p)))
    # biome modifiers
    for p in glob.glob(FD + '/neoforge/biome_modifier/*.json'):
        shutil.move(p, os.path.join(FD, 'biome_modifier', os.path.basename(p)))
        os.makedirs(os.path.join(FD, 'biome_modifier'), exist_ok=True)
    # worldgen: configured_feature -> feature (registry renamed), flattened
    for p in glob.glob(FD + '/worldgen/configured_feature/*.json'):
        d = feature(load(p))
        save(os.path.join(FD, 'worldgen/feature', os.path.basename(p)), d)
        os.remove(p)

if __name__ == '__main__':
    convert_all()
    print('deleted:'); [print(' ', x) for x in deleted]
