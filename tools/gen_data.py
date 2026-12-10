"""Writes the mod's hand-maintained JSON: models, blockstates, recipes, loot, tags,
advancements and worldgen. Run: python3 tools/gen_data.py"""
import json, os

ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources")
A = os.path.join(ROOT, "assets", "darkcosmos")
D = os.path.join(ROOT, "data")
M = "darkcosmos"


def w(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w") as f:
        json.dump(obj, f, indent=2)
        f.write("\n")


# ---- Blocks -----------------------------------------------------------------
for b in ["drowned_bricks", "bruised_stone", "bone_plaster"]:
    w(f"{A}/blockstates/{b}.json", {"variants": {"": {"model": f"{M}:block/{b}"}}})
    w(f"{A}/models/block/{b}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"{M}:block/{b}"}})
    w(f"{A}/models/item/{b}.json", {"parent": f"{M}:block/{b}"})
    w(f"{D}/{M}/loot_tables/blocks/{b}.json", {
        "type": "minecraft:block",
        "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": f"{M}:{b}"}],
                   "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

w(f"{A}/blockstates/glyph_stone.json", {"variants": {
    "worn=false": {"model": f"{M}:block/glyph_stone"},
    "worn=true": {"model": f"{M}:block/glyph_stone_worn"}}})
for name, side in [("glyph_stone", "glyph_stone"), ("glyph_stone_worn", "glyph_stone_worn")]:
    w(f"{A}/models/block/{name}.json", {"parent": "minecraft:block/cube_column",
                                        "textures": {"side": f"{M}:block/{side}", "end": f"{M}:block/glyph_stone_top"}})
w(f"{A}/models/item/glyph_stone.json", {"parent": f"{M}:block/glyph_stone"})
# Glyph Stones are not farmable: breaking one gives mossy cobblestone unless silk-touched.
w(f"{D}/{M}/loot_tables/blocks/glyph_stone.json", {
    "type": "minecraft:block",
    "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [{
        "type": "minecraft:alternatives", "children": [
            {"type": "minecraft:item", "name": f"{M}:glyph_stone",
             "conditions": [{"condition": "minecraft:match_tool", "predicate": {
                 "enchantments": [{"enchantment": "minecraft:silk_touch", "levels": {"min": 1}}]}}]},
            {"type": "minecraft:item", "name": "minecraft:mossy_cobblestone"}]}],
        "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

for tag, vals in {"mineable/pickaxe": ["glyph_stone", "drowned_bricks", "bruised_stone", "bone_plaster"],
                  "needs_stone_tool": ["glyph_stone"]}.items():
    w(f"{D}/minecraft/tags/blocks/{tag}.json", {"replace": False, "values": [f"{M}:{v}" for v in vals]})

# ---- Items ------------------------------------------------------------------
for i in ["rubbing_kit", "glyph_rubbing", "weathered_codex", "ward_charm", "draught_of_forgetting"]:
    w(f"{A}/models/item/{i}.json", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{M}:item/{i}"}})

w(f"{D}/{M}/tags/items/calming_foods.json", {"replace": False, "values": [
    "minecraft:honey_bottle", "minecraft:sweet_berries", "minecraft:glow_berries", "minecraft:pumpkin_pie",
    "minecraft:cookie", "minecraft:mushroom_stew", "minecraft:suspicious_stew", "minecraft:milk_bucket"]})

# ---- Recipes ----------------------------------------------------------------
R = f"{D}/{M}/recipes"
w(f"{R}/rubbing_kit.json", {"type": "minecraft:crafting_shapeless", "category": "misc",
    "ingredients": [{"item": "minecraft:paper"}, {"item": "minecraft:paper"}, {"tag": "minecraft:coals"}, {"item": "minecraft:string"}],
    "result": {"item": f"{M}:rubbing_kit"}})
w(f"{R}/weathered_codex.json", {"type": "minecraft:crafting_shapeless", "category": "misc",
    "ingredients": [{"item": "minecraft:book"}, {"item": "minecraft:ink_sac"}, {"item": f"{M}:glyph_rubbing"}],
    "result": {"item": f"{M}:weathered_codex"}})
w(f"{R}/ward_charm.json", {"type": "minecraft:crafting_shaped", "category": "equipment",
    "pattern": [" S ", "SAS", " I "],
    "key": {"S": {"item": "minecraft:string"}, "A": {"item": "minecraft:amethyst_shard"}, "I": {"item": "minecraft:iron_ingot"}},
    "result": {"item": f"{M}:ward_charm"}})
w(f"{R}/draught_of_forgetting.json", {"type": "minecraft:crafting_shapeless", "category": "misc",
    "ingredients": [{"item": "minecraft:honey_bottle"}, {"item": "minecraft:lily_of_the_valley"}, {"item": "minecraft:sugar"}],
    "result": {"item": f"{M}:draught_of_forgetting"}})
w(f"{R}/drowned_bricks.json", {"type": "minecraft:crafting_shaped", "category": "building",
    "pattern": ["SK", "KS"], "key": {"S": {"item": "minecraft:stone_bricks"}, "K": {"item": "minecraft:kelp"}},
    "result": {"item": f"{M}:drowned_bricks", "count": 4}})
w(f"{R}/bruised_stone.json", {"type": "minecraft:crafting_shaped", "category": "building",
    "pattern": ["SS", "SA"], "key": {"S": {"item": "minecraft:stone"}, "A": {"item": "minecraft:amethyst_shard"}},
    "result": {"item": f"{M}:bruised_stone", "count": 3}})
w(f"{R}/bone_plaster.json", {"type": "minecraft:crafting_shaped", "category": "building",
    "pattern": ["BB", "BC"], "key": {"B": {"item": "minecraft:bone_meal"}, "C": {"item": "minecraft:clay_ball"}},
    "result": {"item": f"{M}:bone_plaster", "count": 2}})

# ---- Advancements (granted by code) -----------------------------------------
ADV = f"{D}/{M}/advancements"
w(f"{ADV}/awakened.json", {
    "display": {"icon": {"item": f"{M}:weathered_codex"},
                "title": {"translate": "advancement.darkcosmos.awakened.title"},
                "description": {"translate": "advancement.darkcosmos.awakened.desc"},
                "background": "minecraft:textures/block/deepslate_tiles.png",
                "frame": "task", "show_toast": True, "announce_to_chat": False, "hidden": True},
    "criteria": {"granted": {"trigger": "minecraft:impossible"}}})
icons = ["glyph_rubbing", "ward_charm", "glyph_stone", "weathered_codex", "draught_of_forgetting"]
for step in range(1, 6):
    w(f"{ADV}/insight_{step}.json", {
        "parent": f"{M}:" + ("awakened" if step == 1 else f"insight_{step - 1}"),
        "display": {"icon": {"item": f"{M}:{icons[step - 1]}"},
                    "title": {"translate": f"advancement.darkcosmos.insight_{step}.title"},
                    "description": {"translate": f"advancement.darkcosmos.insight_{step}.desc"},
                    "frame": "goal" if step < 5 else "challenge", "show_toast": True,
                    "announce_to_chat": False, "hidden": True},
        "criteria": {"granted": {"trigger": "minecraft:impossible"}}})

# ---- Worldgen ---------------------------------------------------------------
w(f"{D}/{M}/worldgen/configured_feature/glyph_stone.json", {"type": f"{M}:glyph_stone", "config": {}})
w(f"{D}/{M}/worldgen/placed_feature/glyph_stone.json", {
    "feature": f"{M}:glyph_stone",
    "placement": [
        {"type": "minecraft:rarity_filter", "chance": 40},
        {"type": "minecraft:in_square"},
        {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"},
        {"type": "minecraft:biome"}]})
w(f"{D}/{M}/forge/biome_modifier/add_glyph_stone.json", {
    "type": "forge:add_features",
    "biomes": "#minecraft:is_overworld",
    "features": f"{M}:glyph_stone",
    "step": "surface_structures"})
print("ok")
