#!/usr/bin/env python3
"""Checks that every model/texture/blockstate/item-definition reference in assets/farmersdelight resolves.
minecraft: references are checked against the 26.4 client jar when found (loom cache), else skipped.
Usage: python3 tools/validate_assets/validate_assets.py [--jar path/to/client.jar]"""
import json, os, sys, glob, zipfile
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', '..')
A = os.path.join(ROOT, 'src/main/resources/assets/farmersdelight')
jar = None
if '--jar' in sys.argv: jar = sys.argv[sys.argv.index('--jar') + 1]
else:
    c = glob.glob(os.path.join(ROOT, '.gradle/loom-cache/minecraftMaven/net/minecraft/minecraft-clientOnly-*/*/*.jar'))
    c = [x for x in c if 'sources' not in x]
    jar = c[0] if c else None
vanilla = set(zipfile.ZipFile(jar).namelist()) if jar else None
errors = []
print('vanilla jar:', jar)
def split(ref):
    return ref.split(':', 1) if ':' in ref else ['minecraft', ref]
def exists(ref, kind, ext):
    ns, p = split(ref)
    rel = f'{kind}/{p}.{ext}'
    if ns == 'farmersdelight': return os.path.exists(f'{A}/{rel}')
    if ns == 'minecraft': return vanilla is None or f'assets/minecraft/{rel}' in vanilla
    return True
def chk(where, ref, kind, ext):
    if ref.startswith('#'): return
    if not exists(ref, kind, ext): errors.append(f'{where}: missing {kind}/{ref}.{ext}')
def rel(p): return os.path.relpath(p, A)
for p in glob.glob(f'{A}/models/**/*.json', recursive=True):
    d = json.load(open(p))
    if 'parent' in d and not d['parent'].startswith('builtin/'): chk(rel(p), d['parent'], 'models', 'json')
    for k, v in d.get('textures', {}).items(): chk(rel(p) + f'[{k}]', v, 'textures', 'png')
    for e in d.get('elements', []):
        for bad in ('neoforge_data',):
            if bad in e: errors.append(f'{rel(p)}: forbidden key {bad}')
    if 'render_type' in d: errors.append(f'{rel(p)}: render_type key')
def walk_models(o, where):
    if isinstance(o, dict):
        if o.get('type') == 'minecraft:model' and 'model' in o: chk(where, o['model'], 'models', 'json')
        for v in o.values(): walk_models(v, where)
    elif isinstance(o, list):
        for v in o: walk_models(v, where)
for p in glob.glob(f'{A}/items/*.json'): walk_models(json.load(open(p)), rel(p))
def bs_models(o, where):
    if isinstance(o, dict):
        if 'model' in o and isinstance(o['model'], str): chk(where, o['model'], 'models', 'json')
        for v in o.values(): bs_models(v, where)
    elif isinstance(o, list):
        for v in o: bs_models(v, where)
for p in glob.glob(f'{A}/blockstates/*.json'): bs_models(json.load(open(p)), rel(p))
for p in glob.glob(f'{A}/particles/*.json'):
    for t in json.load(open(p)).get('textures', []): chk(rel(p), t, 'textures/particle', 'png')
# every registered item needs an item definition
import re
src = open(os.path.join(ROOT, 'src/main/java/vectorwing/farmersdelight/common/registry/ModItems.java')).read()
for i in set(re.findall(r'(?:registerWithTab|registerHidden|ITEMS\.register)\("([a-z_0-9]+)"', src)):
    if not os.path.exists(f'{A}/items/{i}.json'): errors.append(f'items/{i}.json missing')
print('\n'.join(sorted(errors)) or 'OK'); print(len(errors), 'problem(s)'); sys.exit(1 if errors else 0)
