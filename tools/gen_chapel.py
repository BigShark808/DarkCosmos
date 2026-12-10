"""Builds data/darkcosmos/structures/drowned_chapel.nbt: a small ruined chapel for the sea floor.
Only solid blocks are written, so water stays inside the ruin. Run: python3 tools/gen_chapel.py"""
import os, random, sys
sys.path.insert(0, os.path.dirname(__file__))
from nbt import IntList, write

W, H, L = 11, 8, 15
rng = random.Random(1031)
palette, index, blocks = [], {}, {}


def state(name, **props):
    key = (name, tuple(sorted(props.items())))
    if key not in index:
        entry = {"Name": name}
        if props:
            entry["Properties"] = {k: str(v) for k, v in props.items()}
        index[key] = len(palette)
        palette.append(entry)
    return index[key]


def put(x, y, z, st, nbt=None):
    blocks[(x, y, z)] = (st, nbt)


BRICK = state("darkcosmos:drowned_bricks")
MOSSY = state("minecraft:mossy_stone_bricks")
CRACK = state("minecraft:cracked_stone_bricks")
BRUISE = state("darkcosmos:bruised_stone")
BONE = state("darkcosmos:bone_plaster")
PRISM = state("minecraft:dark_prismarine")


def wall_block():
    return rng.choice([BRICK, BRICK, BRICK, MOSSY, CRACK])


# Floor, with a bruised-stone aisle and bone inlay.
for x in range(W):
    for z in range(L):
        st = wall_block()
        if x == 5 and 1 <= z <= 9:
            st = BRUISE
        if (x in (4, 6)) and z % 3 == 0 and 1 <= z <= 9:
            st = BONE
        put(x, 0, z, st)

# Walls, broken more the higher they go.
for y in range(1, 5):
    for x in range(W):
        for z in range(L):
            edge = x in (0, W - 1) or z in (0, L - 1)
            if not edge:
                continue
            if z == 0 and 4 <= x <= 6 and y <= 3:
                continue  # doorway
            if x in (0, W - 1) and z in (4, 8, 12) and y in (2, 3):
                continue  # windows
            if y >= 3 and rng.random() < 0.25 * (y - 2):
                continue  # ruin
            put(x, y, z, wall_block())

# Pillars.
for px in (2, 8):
    for pz in (3, 7):
        top = 5 if rng.random() < 0.7 else 3
        for y in range(1, top + 1):
            put(px, y, pz, PRISM if y in (1, top) else BRICK)

# A partly collapsed pitched roof.
for z in range(L):
    if rng.random() < 0.35:
        continue
    for x in range(W):
        y = 5 + min(x, W - 1 - x) // 2
        if y > 7 or rng.random() < 0.2:
            continue
        put(x, y, z, wall_block())

# Altar end: ritual altar with a circle of four candles two blocks out, a glyph stone in the back wall.
put(5, 1, 11, state("darkcosmos:ritual_altar"))
CANDLE = state("minecraft:black_candle", candles=1, lit="false", waterlogged="true")
for cx, cz in ((5, 9), (5, 13), (3, 11), (7, 11)):
    put(cx, 1, cz, CANDLE)
put(5, 2, 14, state("darkcosmos:glyph_stone", worn="false"))
put(5, 1, 14, PRISM)
put(5, 3, 14, PRISM)

# Two reliquary chests, sealed to Dormant players by the mod.
loot = {"id": "minecraft:chest", "LootTable": "darkcosmos:chests/drowned_chapel"}
put(1, 1, 13, state("minecraft:chest", facing="east", type="single", waterlogged="true"), loot)
put(9, 1, 13, state("minecraft:chest", facing="west", type="single", waterlogged="true"), dict(loot))

out_blocks = []
for (x, y, z), (st, nbt) in sorted(blocks.items()):
    b = {"pos": IntList([x, y, z]), "state": st}
    if nbt:
        b["nbt"] = nbt
    out_blocks.append(b)

root = {"DataVersion": 3465, "size": IntList([W, H, L]), "palette": palette, "blocks": out_blocks, "entities": []}
out = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "data", "darkcosmos", "structures", "drowned_chapel.nbt")
write(out, root)
print(len(out_blocks), "blocks,", len(palette), "states")
