# SPDX-License-Identifier: LGPL-3.0-only
# Adapted from GTOCEuM's Stellaris-Far-Orbits scripts/generate_resources.py at 6a47663004a4.
# Storage recipes follow Terrarium's Ad Astra 1.15.21 data (MIT).
"""Generate cheese resources. GT8 generates the ore blocks from materials."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1] / "src/main/resources"
NS = "gregtech_mineralogy"
ASSETS = ROOT / "assets" / NS
DATA = ROOT / "far_orbits/data"
CHEESE = f"{NS}:cheese"
BLOCK = f"{NS}:cheese_block"


def write(path, data):
    content = (json.dumps(data, indent=2, ensure_ascii=False) + "\n").encode("utf-8")
    if not path.exists() or path.read_bytes() != content:
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(content)


def assets():
    for key, model in (("cheese", f"{NS}:item/cheese"), ("cheese_block", f"{NS}:block/cheese_block")):
        write(ASSETS / f"items/{key}.json", {"model": {"type": "minecraft:model", "model": model}})
    write(ASSETS / "models/item/cheese.json", {
        "parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/cheese"},
    })
    cube = f"{NS}:block/cheese_block"
    write(ASSETS / "models/block/cheese_block.json", {
        "parent": "minecraft:block/cube_all", "textures": {"all": cube},
    })
    write(ASSETS / "blockstates/cheese_block.json", {"variants": {"": {"model": cube}}})


def languages():
    for lang, cheese, block in (("en_us", "Cheese", "Cheese Block"), ("zh_cn", "奶酪", "奶酪块")):
        path = ASSETS / f"lang/{lang}.json"
        # Preserve the names of the other 28 veins.
        entries = json.loads(path.read_bytes()) if path.exists() else {}
        entries[f"item.{NS}.cheese"] = cheese
        entries[f"block.{NS}.cheese_block"] = block
        entries[f"material.{NS}.cheese"] = cheese
        english = lang == "en_us"
        entries["gtceu.jei.ore_vein.moon/moon_cheese_vein"] = "Moon Cheese Vein" if english else "月球奶酪矿脉"
        entries[f"tag_prefix.{NS}.moon_stone"] = "Moon %s Ore" if english else "月球%s矿石"
        write(path, entries)


def storage():
    write(DATA.parent / "pack.mcmeta", {"pack": {
        "description": "GregTech Mineralogy (far_orbits)", "min_format": [101, 1], "max_format": [101, 1],
    }})
    # GT8 resolves the edible raw ore and its packed form through the common tags.
    write(DATA / "c/tags/item/raw_materials/cheese.json", {"replace": False, "values": [CHEESE]})
    for kind in ("block", "item"):
        write(DATA / f"c/tags/{kind}/storage_blocks/raw_cheese.json", {"replace": False, "values": [BLOCK]})
    write(DATA / "minecraft/tags/block/mineable/axe.json", {"replace": False, "values": [BLOCK]})
    write(DATA / NS / "loot_table/blocks/cheese_block.json", {
        "type": "minecraft:block", "random_sequence": f"{NS}:blocks/cheese_block",
        "pools": [{
            "rolls": 1.0, "bonus_rolls": 0.0,
            "entries": [{"type": "minecraft:item", "name": BLOCK}],
            "conditions": [{"condition": "minecraft:survives_explosion"}],
        }],
    })
    write(DATA / NS / "recipe/cheese_block.json", {
        "type": "minecraft:crafting_shaped", "category": "misc", "pattern": ["###"] * 3,
        "key": {"#": CHEESE}, "result": {"id": BLOCK},
    })
    write(DATA / NS / "recipe/cheese_from_block.json", {
        "type": "minecraft:crafting_shapeless", "category": "misc",
        "ingredients": [BLOCK], "result": {"id": CHEESE, "count": 9},
    })


if __name__ == "__main__":
    assets()
    languages()
    storage()
