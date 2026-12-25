#!/usr/bin/env python3
"""Generates all JSON resources (models, item definitions, recipes, advancements, tags, languages).

Usage: python3 tools/gen_resources.py [upstream lang dir]
The upstream lang dir is only needed to import the original translations again.
"""
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent / "src"
MOD = "constructionwand"
COMMON, LEGACY, MODERN = (ROOT / d / "resources" for d in ("common", "legacy", "modern"))
WANDS = ["stone_wand", "iron_wand", "diamond_wand", "infinity_wand"]
CORES = {"core_angel": 0xE9B115, "core_destruction": 0xFF0000}


def write(base, path, data):
    f = base / path
    f.parent.mkdir(parents=True, exist_ok=True)
    f.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")


# --- Models ---
for name in CORES:
    write(COMMON, f"assets/{MOD}/models/item/{name}.json",
          {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MOD}:item/{name}"}})
    write(MODERN, f"assets/{MOD}/items/{name}.json", {"model": {"type": "minecraft:model", "model": f"{MOD}:item/{name}"}})

for name in WANDS:
    base = {"parent": "minecraft:item/handheld", "textures": {"layer0": f"{MOD}:item/{name}"}}
    core = {"parent": "minecraft:item/handheld", "textures": {"layer0": f"{MOD}:item/{name}", "layer1": f"{MOD}:item/overlay_core"}}
    write(COMMON, f"assets/{MOD}/models/item/{name}_core.json", core)
    write(MODERN, f"assets/{MOD}/models/item/{name}.json", base)
    write(LEGACY, f"assets/{MOD}/models/item/{name}.json",
          base | {"overrides": [{"predicate": {f"{MOD}:using_core": 1.0}, "model": f"{MOD}:item/{name}_core"}]})

    # 1.21.4+: the selected core is read from the custom data that WandOptions writes
    model = {"type": "minecraft:model", "model": f"{MOD}:item/{name}"}
    for core_name, color in CORES.items():
        model = {
            "type": "minecraft:condition",
            "property": "minecraft:component",
            "predicate": "minecraft:custom_data",
            "value": '{wand_options:{core:"%s:%s"}}' % (MOD, core_name),
            "on_true": {"type": "minecraft:model", "model": f"{MOD}:item/{name}_core",
                        "tints": [{"type": "minecraft:constant", "value": 0xFFFFFF}, {"type": "minecraft:constant", "value": color}]},
            "on_false": model,
        }
    write(MODERN, f"assets/{MOD}/items/{name}.json", {"model": model})

# --- Recipes ---
WAND_PATTERN = ["  X", " # ", "#  "]
# 1.21.11 added spears, which use the original wand pattern with the same materials
NEW_WAND_PATTERN = [" XX", " # ", "#  "]
SPEAR_CONFLICT = {"stone_wand", "iron_wand", "diamond_wand"}
CORE_PATTERN = [" #X", "#O#", "X# "]
STICK = "#c:rods/wooden"
RECIPES = {
    "stone_wand": ("tools", WAND_PATTERN, {"X": "#minecraft:stone_tool_materials", "#": STICK}, "X"),
    "iron_wand": ("tools", WAND_PATTERN, {"X": "#c:ingots/iron", "#": STICK}, "X"),
    "diamond_wand": ("tools", WAND_PATTERN, {"X": "#c:gems/diamond", "#": STICK}, "X"),
    "infinity_wand": ("tools", WAND_PATTERN, {"X": "#c:nether_stars", "#": STICK}, "X"),
    "core_angel": ("misc", CORE_PATTERN, {"O": "#c:feathers", "X": "#c:ingots/gold", "#": "#c:glass_panes"}, "O"),
    "core_destruction": ("misc", CORE_PATTERN, {"O": "#c:storage_blocks/diamond", "X": "minecraft:diamond_pickaxe", "#": "#c:glass_panes"}, "O"),
}


def old_ingredient(s):
    return {"tag": s[1:]} if s.startswith("#") else {"item": s}


for name, (cat, pattern, key, unlock) in RECIPES.items():
    recipe = {"type": "minecraft:crafting_shaped", "category": "equipment" if cat == "tools" else "misc", "pattern": pattern}
    result = {"id": f"{MOD}:{name}", "count": 1}
    write(MODERN, f"data/{MOD}/recipe/{name}.json", recipe | {"key": key, "result": result}
          | ({"pattern": NEW_WAND_PATTERN} if name in SPEAR_CONFLICT else {}))
    write(LEGACY, f"data/{MOD}/recipe/{name}.json", recipe | {"key": {k: old_ingredient(v) for k, v in key.items()}, "result": result})
    write(COMMON, f"data/{MOD}/advancement/recipes/{cat}/{name}.json", {
        "parent": "minecraft:recipes/root",
        "criteria": {
            "has_item": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": key[unlock]}]}},
            "has_the_recipe": {"trigger": "minecraft:recipe_unlocked", "conditions": {"recipe": f"{MOD}:{name}"}},
        },
        "requirements": [["has_the_recipe", "has_item"]],
        "rewards": {"recipes": [f"{MOD}:{name}"]},
    })
write(COMMON, f"data/{MOD}/recipe/wand_upgrade.json", {"type": f"{MOD}:wand_upgrade"})

# Not provided by every loader version. Tags are merged, so this does not replace anything.
write(COMMON, "data/c/tags/item/feathers.json", {"values": ["minecraft:feather"]})
write(COMMON, "data/c/tags/item/nether_stars.json", {"values": ["minecraft:nether_star"]})

# --- Pack metadata ---
write(LEGACY, "pack.mcmeta", {"pack": {"description": "Construction Wand", "pack_format": 48, "supported_formats": [34, 48]}})
write(MODERN, "pack.mcmeta", {"pack": {"description": "Construction Wand", "min_format": 82, "max_format": 200}})

# --- Languages ---
LANG = COMMON / f"assets/{MOD}/lang"
if len(sys.argv) > 1:
    for f in Path(sys.argv[1]).glob("*.json"):
        write(COMMON, f"assets/{MOD}/lang/{f.name}", json.loads(f.read_text(encoding="utf-8")))

for f in (Path(__file__).resolve().parent / "lang").glob("*.json"):
    target = LANG / f.name
    old = json.loads(target.read_text(encoding="utf-8")) if target.exists() else {}
    old = {k: v for k, v in old.items() if not k.startswith(f"{MOD}.config.")}
    write(COMMON, f"assets/{MOD}/lang/{f.name}", old | json.loads(f.read_text(encoding="utf-8")))
print("done")
