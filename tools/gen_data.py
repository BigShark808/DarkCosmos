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

w(f"{A}/blockstates/ritual_altar.json", {"variants": {"": {"model": f"{M}:block/ritual_altar"}}})
w(f"{A}/models/block/ritual_altar.json", {
    "parent": "minecraft:block/block",
    "textures": {"particle": f"{M}:block/ritual_altar_side", "top": f"{M}:block/ritual_altar_top",
                 "side": f"{M}:block/ritual_altar_side", "bottom": f"{M}:block/drowned_bricks"},
    "elements": [{"from": [1, 0, 1], "to": [15, 12, 15], "faces": {
        "down": {"texture": "#bottom", "cullface": "down"}, "up": {"texture": "#top"},
        "north": {"texture": "#side", "uv": [1, 4, 15, 16]}, "south": {"texture": "#side", "uv": [1, 4, 15, 16]},
        "west": {"texture": "#side", "uv": [1, 4, 15, 16]}, "east": {"texture": "#side", "uv": [1, 4, 15, 16]}}}]})
w(f"{A}/models/item/ritual_altar.json", {"parent": f"{M}:block/ritual_altar"})
w(f"{D}/{M}/loot_tables/blocks/ritual_altar.json", {
    "type": "minecraft:block",
    "pools": [{"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": f"{M}:ritual_altar"}],
               "conditions": [{"condition": "minecraft:survives_explosion"}]}]})

for tag, vals in {"mineable/pickaxe": ["ritual_altar", "glyph_stone", "drowned_bricks", "bruised_stone", "bone_plaster"],
                  "needs_stone_tool": ["glyph_stone"]}.items():
    w(f"{D}/minecraft/tags/blocks/{tag}.json", {"replace": False, "values": [f"{M}:{v}" for v in vals]})

# ---- Items ------------------------------------------------------------------
for egg in ["hollow_watcher", "tidebound", "tidebound_caller", "glyphmite"]:
    w(f"{A}/models/item/{egg}_spawn_egg.json", {"parent": "minecraft:item/template_spawn_egg"})

for i in ["rubbing_kit", "glyph_rubbing", "weathered_codex", "ward_charm", "draught_of_forgetting", "forbidden_page", "eye_of_far_seeing"]:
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
w(f"{R}/ritual_altar.json", {"type": "minecraft:crafting_shaped", "category": "misc",
    "pattern": [" C ", "BGB", "BBB"],
    "key": {"C": {"tag": "minecraft:candles"}, "G": {"item": f"{M}:glyph_rubbing"}, "B": {"item": f"{M}:drowned_bricks"}},
    "result": {"item": f"{M}:ritual_altar"}})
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
# ---- Drowned Chapel ---------------------------------------------------------
w(f"{D}/{M}/worldgen/structure/drowned_chapel.json", {
    "type": "minecraft:jigsaw",
    "biomes": f"#{M}:has_structure/drowned_chapel",
    "step": "surface_structures",
    "spawn_overrides": {},
    "terrain_adaptation": "none",
    "start_pool": f"{M}:drowned_chapel/start",
    "size": 1,
    "start_height": {"absolute": 0},
    "project_start_to_heightmap": "OCEAN_FLOOR_WG",
    "max_distance_from_center": 80,
    "use_expansion_hack": False})
w(f"{D}/{M}/worldgen/template_pool/drowned_chapel/start.json", {
    "fallback": "minecraft:empty",
    "elements": [{"weight": 1, "element": {
        "element_type": "minecraft:single_pool_element",
        "location": f"{M}:drowned_chapel",
        "projection": "rigid",
        "processors": f"{M}:drowned_chapel_decay"}}]})
w(f"{D}/{M}/worldgen/processor_list/drowned_chapel_decay.json", {"processors": [
    {"processor_type": "minecraft:rule", "rules": [
        {"input_predicate": {"predicate_type": "minecraft:random_block_match", "block": f"{M}:drowned_bricks", "probability": 0.15},
         "location_predicate": {"predicate_type": "minecraft:always_true"},
         "output_state": {"Name": "minecraft:mossy_stone_bricks"}}]},
    {"processor_type": "minecraft:block_rot", "integrity": 0.88, "rottable_blocks": f"#{M}:chapel_rottable"}]})
w(f"{D}/{M}/worldgen/structure_set/drowned_chapel.json", {
    "structures": [{"structure": f"{M}:drowned_chapel", "weight": 1}],
    "placement": {"type": "minecraft:random_spread", "spacing": 34, "separation": 12, "salt": 918273645}})
w(f"{D}/{M}/tags/worldgen/biome/has_structure/drowned_chapel.json", {"replace": False, "values": [
    "minecraft:ocean", "minecraft:deep_ocean", "minecraft:lukewarm_ocean", "minecraft:deep_lukewarm_ocean",
    "minecraft:cold_ocean", "minecraft:deep_cold_ocean", "minecraft:warm_ocean"]})
w(f"{D}/{M}/tags/worldgen/structure/eye_reveals.json", {"replace": False, "values": [f"{M}:drowned_chapel"]})
w(f"{D}/{M}/tags/blocks/chapel_rottable.json", {"replace": False, "values": [
    f"{M}:drowned_bricks", "minecraft:mossy_stone_bricks", "minecraft:cracked_stone_bricks"]})
w(f"{D}/{M}/loot_tables/chests/drowned_chapel.json", {
    "type": "minecraft:chest",
    "pools": [
        {"rolls": {"type": "minecraft:uniform", "min": 1, "max": 2}, "bonus_rolls": 0,
         "entries": [{"type": "minecraft:item", "name": f"{M}:forbidden_page"}]},
        {"rolls": {"type": "minecraft:uniform", "min": 3, "max": 6}, "bonus_rolls": 0, "entries": [
            {"type": "minecraft:item", "name": "minecraft:prismarine_shard", "weight": 10,
             "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 4}}]},
            {"type": "minecraft:item", "name": "minecraft:gold_nugget", "weight": 10,
             "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 2, "max": 7}}]},
            {"type": "minecraft:item", "name": "minecraft:bone", "weight": 8,
             "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 3}}]},
            {"type": "minecraft:item", "name": "minecraft:black_candle", "weight": 6,
             "functions": [{"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": 1, "max": 4}}]},
            {"type": "minecraft:item", "name": "minecraft:spider_eye", "weight": 5},
            {"type": "minecraft:item", "name": f"{M}:glyph_rubbing", "weight": 4},
            {"type": "minecraft:item", "name": "minecraft:nautilus_shell", "weight": 2},
            {"type": "minecraft:item", "name": f"{M}:ward_charm", "weight": 1}]}]})

# ---- Creatures -----------------------------------------------------------------
w(f"{D}/{M}/tags/blocks/snuffable.json", {"replace": False, "values": [
    "minecraft:torch", "minecraft:wall_torch", "minecraft:soul_torch", "minecraft:soul_wall_torch",
    "minecraft:lantern", "minecraft:soul_lantern", "#minecraft:candles", "minecraft:campfire", "minecraft:soul_campfire"]})
ent_loot = {
    "hollow_watcher": [("minecraft:ender_pearl", 0, 1), (f"{M}:forbidden_page", 0, 1)],
    "tidebound": [("minecraft:rotten_flesh", 0, 2), ("minecraft:prismarine_shard", 0, 1)],
    "tidebound_caller": [("minecraft:rotten_flesh", 0, 2), ("minecraft:arrow", 0, 2)],
    "glyphmite": [("minecraft:glowstone_dust", 0, 1)],
}
for e, drops in ent_loot.items():
    w(f"{D}/{M}/loot_tables/entities/{e}.json", {"type": "minecraft:entity", "pools": [
        {"rolls": 1, "bonus_rolls": 0, "entries": [{"type": "minecraft:item", "name": item, "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": lo, "max": hi}},
            {"function": "minecraft:looting_enchant", "count": {"type": "minecraft:uniform", "min": 0, "max": 1}}]}]}
        for item, lo, hi in drops]})

# ---- Damage -------------------------------------------------------------------
w(f"{D}/{M}/damage_type/hallucination.json", {"message_id": "darkcosmos.hallucination", "exhaustion": 0.0, "scaling": "never"})
w(f"{D}/minecraft/tags/damage_type/bypasses_armor.json", {"replace": False, "values": [f"{M}:hallucination"]})
print("ok")
