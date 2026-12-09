#!/usr/bin/env python3
"""Structure/key sanity checks of converted data against 26.4 formats."""
import json, glob, sys, os
R = sys.argv[1] if len(sys.argv) > 1 else '/home/user/mc/src/main/resources/data'
errs = []
def e(f, m): errs.append(f'{os.path.relpath(f, R)}: {m}')
COND = {'inverted','any_of','all_of','random_chance','random_chance_with_enchanted_bonus','entity_properties','killed_by_player','entity_scores','match_block','match_tool','table_bonus','survives_explosion','damage_source_properties','location_check','weather_check','time_check','int_value_check','float_value_check','enchantment_active_check','environment_attribute_check'}
def chk_cond(f, c):
    if isinstance(c, str): return
    if 'condition' in c or 'type' not in c: e(f, f'bad condition {c}'); return
    if c['type'].replace('minecraft:','') not in COND: e(f, f'unknown condition {c["type"]}')
    for t in c.get('terms', []): chk_cond(f, t)
    if 'term' in c: chk_cond(f, c['term'])
    if c['type'].endswith('entity_properties'):
        for k in c.get('predicate', {}):
            if ':' not in k: e(f, f'entity predicate key {k}')
def chk_funcs(f, m):
    for fn in (m if isinstance(m, list) else [m]):
        if 'function' in fn or 'conditions' in fn or 'type' not in fn: e(f, f'bad function {fn}')
        if 'condition' in fn: chk_cond(f, fn['condition'])
def chk_node(f, n):
    if 'conditions' in n or 'functions' in n: e(f, 'old conditions/functions key')
    if 'condition' in n: chk_cond(f, n['condition'])
    if 'modifier' in n: chk_funcs(f, n['modifier'])
for f in glob.glob(R + '/*/loot_table/**/*.json', recursive=True):
    d = json.load(open(f)); chk_node(f, d)
    def ent(x):
        chk_node(f, x)
        for c in x.get('children', []): ent(c)
    for p in d.get('pools', []):
        chk_node(f, p)
        if 'bonus_rolls' in p and p['bonus_rolls'] == 0: e(f, 'bonus_rolls 0')
        if not isinstance(p['rolls'], (int, dict)) or isinstance(p['rolls'], bool): e(f, f'rolls {p["rolls"]}')
        for x in p['entries']: ent(x)
for f in glob.glob(R + '/*/loot_modifiers/*.json'):
    for c in json.load(open(f)).get('conditions', []): chk_cond(f, c)
def ing_ok(f, x):
    if isinstance(x, str): return
    if isinstance(x, list):
        if not all(isinstance(i, str) and not i.startswith('#') for i in x): e(f, f'list ingredient with tag/object {x}')
    elif isinstance(x, dict):
        if 'fabric:type' not in x: e(f, f'object ingredient {x}')
    else: e(f, f'bad ingredient {x}')
for f in glob.glob(R + '/*/recipe/**/*.json', recursive=True):
    d = json.load(open(f))
    for k in ('ingredient', 'tool', 'template', 'base', 'addition'):
        if k in d: ing_ok(f, d[k])
    for i in d.get('ingredients', []): ing_ok(f, i)
    for i in d.get('key', {}).values(): ing_ok(f, i)
    if 'neoforge:conditions' in d: e(f, 'neoforge conditions')
for f in glob.glob(R + '/*/advancement/**/*.json', recursive=True):
    d = json.load(open(f))
    for k, c in d['criteria'].items():
        cs = c.get('conditions', {})
        if 'recipe' in cs: e(f, 'recipe key')
        for kk in ('player', 'location', 'entity', 'source'):
            if kk in cs:
                if isinstance(cs[kk], list): e(f, f'{kk} is list')
                else: chk_cond(f, cs[kk])
    bg = d.get('display', {}).get('background', '')
    if bg.endswith('.png') or 'textures/' in bg: e(f, 'background path')
for f in glob.glob(R + '/*/worldgen/feature/*.json'):
    s = open(f).read()
    if '"config"' in s or 'Name' in s or 'simple_state_provider' in s: e(f, 'old feature format')
for f in glob.glob(R + '/**/*.json', recursive=True):
    if 'neoforge:' in open(f).read(): e(f, 'neoforge: reference')
print('\n'.join(errs) or 'OK'); sys.exit(1 if errs else 0)
