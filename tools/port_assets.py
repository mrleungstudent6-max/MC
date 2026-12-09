#!/usr/bin/env python3
"""One-shot asset migration 1.21.1 -> 26.4 for Farmer's Delight. Idempotent.
 - items/<id>.json item model definitions
 - strip neoforge-only keys (render_type, neoforge_data -> light_emission)
 - canvas sign block models/blockstates, 32x32 textures
Run: python3 tools/port_assets.py   (needs Pillow for textures)"""
import json, os, re, glob, sys
ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..')
A = os.path.join(ROOT, 'src/main/resources/assets/farmersdelight')
SRC = os.path.join(ROOT, 'src/main/java/vectorwing/farmersdelight/common/registry/ModItems.java')
DYES = ['white','orange','magenta','light_blue','yellow','lime','pink','gray','light_gray','cyan','purple','blue','brown','green','red','black']

def wj(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w') as f:
        json.dump(obj, f, indent=2); f.write('\n')

# ---- items
src = open(SRC).read()
ids = sorted(set(re.findall(r'(?:registerWithTab|registerHidden|ITEMS\.register)\("([a-z_0-9]+)"', src)))
for i in ids:
    model = {"type": "minecraft:model", "model": f"farmersdelight:item/{i}"}
    if i == 'skillet':
        # TODO(port): ingredient rendering on the pan needs a SpecialModelRenderer; both branches use the plain model for now.
        model = {"type": "minecraft:condition",
                 "property": "minecraft:has_component", "component": "farmersdelight:skillet_ingredient",
                 "on_true": {"type": "minecraft:model", "model": "farmersdelight:item/skillet"},
                 "on_false": {"type": "minecraft:model", "model": "farmersdelight:item/skillet"}}
    wj(f'{A}/items/{i}.json', {"model": model})
print('items:', len(ids))

# ---- model json cleanup
def clean(o):
    if isinstance(o, dict):
        if 'neoforge_data' in o:
            nd = o.pop('neoforge_data')
            lvl = max(nd.get('block_light', 0), nd.get('sky_light', 0))
            if lvl: o['light_emission'] = lvl
        o.pop('render_type', None)
        o.pop('format_version', None)
        for v in o.values(): clean(v)
    elif isinstance(o, list):
        for v in o: clean(v)
for p in glob.glob(f'{A}/models/**/*.json', recursive=True):
    d = json.load(open(p)); clean(d)
    if p.endswith('models/item/skillet.json'): d.pop('overrides', None)
    wj(p, d)
# skillet_cooking used builtin/entity (BEWLR); no longer valid
sc = f'{A}/models/item/skillet_cooking.json'
if os.path.exists(sc): os.remove(sc)

# ---- canvas signs
def pref(c): return '' if c is None else c + '_'
def rot_states(model_fmt, extra=None):
    v = {}
    for r in range(16):
        e = {"model": model_fmt.format(r % 4)}
        y = (r // 4) * 90
        if y: e["y"] = y
        v[f'rotation={r}'] = e
    return v
def facing_states(model):
    return {f'facing={f}': ({"model": model, **({"y": y} if y else {})}) for f, y in [('south',0),('west',90),('north',180),('east',270)]}
for c in [None] + DYES:
    p = pref(c)
    sign_tex, hang_tex = f'farmersdelight:block/{p}canvas_sign', f'farmersdelight:block/{p}hanging_canvas_sign'
    st = {"all": sign_tex, "particle": "minecraft:block/spruce_planks"}
    ht = {"all": hang_tex, "particle": "minecraft:block/stripped_spruce_log"}
    for r in range(4):
        wj(f'{A}/models/block/{p}canvas_sign_rot_{r}.json', {"parent": f"minecraft:block/template_sign_rot_{r}", "textures": st})
        wj(f'{A}/models/block/{p}hanging_canvas_sign_rot_{r}.json', {"parent": f"minecraft:block/template_hanging_sign_rot_{r}", "textures": ht})
        wj(f'{A}/models/block/{p}hanging_canvas_sign_attached_rot_{r}.json', {"parent": f"minecraft:block/template_attached_hanging_sign_rot_{r}", "textures": ht})
    wj(f'{A}/models/block/{p}canvas_wall_sign.json', {"parent": "minecraft:block/template_wall_sign", "textures": st})
    wj(f'{A}/models/block/{p}wall_hanging_canvas_sign.json', {"parent": "minecraft:block/template_wall_hanging_sign", "textures": ht})
    wj(f'{A}/blockstates/{p}canvas_sign.json', {"variants": rot_states(f'farmersdelight:block/{p}canvas_sign_rot_{{}}')})
    wj(f'{A}/blockstates/{p}canvas_wall_sign.json', {"variants": facing_states(f'farmersdelight:block/{p}canvas_wall_sign')})
    hv = {}
    for att in ('false', 'true'):
        fmt = f'farmersdelight:block/{p}hanging_canvas_sign_' + ('attached_' if att == 'true' else '') + 'rot_{}'
        for k, e in rot_states(fmt).items():
            hv[f'attached={att},{k}'] = e
    wj(f'{A}/blockstates/{p}hanging_canvas_sign.json', {"variants": hv})
    wj(f'{A}/blockstates/{p}wall_hanging_canvas_sign.json', {"variants": facing_states(f'farmersdelight:block/{p}wall_hanging_canvas_sign')})
# old stub model
old = f'{A}/models/block/canvas_sign.json'
if os.path.exists(old): os.remove(old)

# ---- sign textures
try:
    from PIL import Image
except ImportError:
    print('Pillow missing: sign textures NOT converted'); sys.exit(0)
def crop(im, box): return im.crop(box)
def standing(old):
    new = Image.new('RGBA', (32, 32), (0,0,0,0))
    def put(box_old, xy): new.paste(old.crop(box_old), xy)
    put((2,2,26,14),(0,2)); put((28,2,52,14),(0,16)); put((2,0,26,2),(0,0)); put((26,0,50,2),(0,28))
    put((26,2,28,14),(24,2)); put((0,2,2,14),(24,16))
    put((2,16,4,30),(28,0)); put((6,16,8,30),(28,16)); put((4,16,6,30),(30,0)); put((0,16,2,30),(30,16)); put((4,14,6,16),(28,30))
    return new
def hanging(old):
    new = Image.new('RGBA', (32, 32), (0,0,0,0))
    def put(box_old, xy): new.paste(old.crop(box_old), xy)
    # board (old origin 0,12 -> new 0,14)
    new.paste(old.crop((0,12,32,24)), (0,14))
    # plank
    put((4,4,20,6),(0,4)); put((4,0,20,4),(0,0)); put((24,4,40,6),(0,7)); put((20,4,24,6),(16,4)); put((0,4,4,6),(16,7)); put((20,0,36,4),(0,9))
    # chains
    put((0,6,6,12),(22,7)); put((6,6,12,10),(28,8)); put((14,6,26,12),(20,0))
    return new
def gui_sign(old):
    # 24x26 backdrop: front board over post area
    new = Image.new('RGBA', (24, 26), (0,0,0,0))
    new.paste(old.crop((2,2,26,14)), (0,0))
    new.paste(old.crop((2,16,4,30)).crop((0,0,2,14)), (11,12))
    return new
for p in sorted(glob.glob(f'{A}/textures/entity/signs/canvas*.png')):
    n = os.path.basename(p)[:-4]; c = n[len('canvas_'):] if n != 'canvas' else None
    im = Image.open(p).convert('RGBA')
    standing(im).save(f'{A}/textures/block/{pref(c)}canvas_sign.png')
    gs = gui_sign(im); os.makedirs(f'{A}/textures/gui/signs', exist_ok=True); gs.save(f'{A}/textures/gui/signs/canvas' + ('' if c is None else '_' + c) + '.png')
for p in sorted(glob.glob(f'{A}/textures/entity/signs/hanging/canvas*.png')):
    n = os.path.basename(p)[:-4]; c = n[len('canvas_'):] if n != 'canvas' else None
    hanging(Image.open(p).convert('RGBA')).save(f'{A}/textures/block/{pref(c)}hanging_canvas_sign.png')
print('textures done')
