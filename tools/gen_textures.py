"""Generates placeholder 16x16 textures in the Dark Cosmos palette.
Run: python3 tools/gen_textures.py  (needs Pillow). Replace any output with hand-made art later;
the script never overwrites a file whose name is listed in KEEP."""
import os, random, sys
from PIL import Image

sys.path.insert(0, os.path.dirname(__file__))
from palette import PALETTE as P

ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "main", "resources", "assets", "darkcosmos", "textures")
KEEP = set()


def save(img, kind, name):
    path = os.path.join(ROOT, kind, name + ".png")
    if name in KEEP and os.path.exists(path):
        return
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)


def noise(colors, seed, weights=None):
    r = random.Random(seed)
    img = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            img.putpixel((x, y), P[r.choices(colors, weights)[0]] + (255,))
    return img


def bricks(seed):
    r = random.Random(seed)
    img = noise(["teal_1", "teal_2", "stone_1"], seed, [5, 3, 2])
    for y in range(16):
        for x in range(16):
            row = y // 4
            off = 4 if row % 2 else 0
            if y % 4 == 3 or (x + off) % 8 == 7:
                img.putpixel((x, y), P["abyss"] + (255,))
            elif r.random() < 0.08:
                img.putpixel((x, y), P["moss_1"] + (255,))
    return img


GLYPH = [
    "................",
    "................",
    "....#......#....",
    "....#.####.#....",
    "....#.#..#.#....",
    ".....##..##.....",
    "......#..#......",
    "...####..####...",
    "......#..#......",
    ".....#....#.....",
    "....#..##..#....",
    "....#.#..#.#....",
    ".....#....#.....",
    "................",
    "................",
    "................",
]


def glyph_stone(worn, side):
    img = noise(["stone_1", "stone_2", "stone_0", "moss_1"], 7 if side else 8, [5, 3, 2, 1])
    if side:
        col = P["stone_3"] if worn else P["glyph"]
        dark = P["stone_1"] if worn else P["teal_2"]
        for y, line in enumerate(GLYPH):
            for x, ch in enumerate(line):
                if ch == "#":
                    img.putpixel((x, y), (col if (x + y) % 3 else dark) + (255,))
    return img


def item_sprite(pixels, mapping):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, line in enumerate(pixels):
        for x, ch in enumerate(line):
            if ch in mapping:
                img.putpixel((x, y), P[mapping[ch]] + (255,))
    return img


RUBBING_KIT = [
    "................",
    "..bbbbbbbbbb....",
    "..bwwwwwwwwb....",
    "..bwwwwwwwwb....",
    "..bwwwwwwwwb....",
    "..bwwwwwwwwb....",
    "..bwwwwwwwwb....",
    "..bbbbbbbbbb....",
    "...........cc...",
    "..........cCc...",
    ".........cCc....",
    "........cCc.....",
    ".......cCc......",
    "......ccc.......",
    "................",
    "................",
]
GLYPH_RUBBING = [
    "................",
    "..bbbbbbbbbbbb..",
    "..bwwwwwwwwwwb..",
    "..bwwkwwwwkwwb..",
    "..bwwkwkkwkwwb..",
    "..bwwwkwwkwwwb..",
    "..bwkkkwwkkkwb..",
    "..bwwwkwwkwwwb..",
    "..bwwkwkkwkwwb..",
    "..bwwkwwwwkwwb..",
    "..bwwwwwwwwwwb..",
    "..bwwwwwwwwwwb..",
    "..bbbbbbbbbbbb..",
    "................",
    "................",
    "................",
]
CODEX = [
    "................",
    "...bbbbbbbbbb...",
    "..bTTTTTTTTTTb..",
    "..bTtttttttTwb..",
    "..bTtTTTTTtTwb..",
    "..bTtTggTTtTwb..",
    "..bTtTgTgTtTwb..",
    "..bTtTTggTtTwb..",
    "..bTtTTTTTtTwb..",
    "..bTtttttttTwb..",
    "..bTTTTTTTTTwb..",
    "..bTTTTTTTTTwb..",
    "...bbbbbbbbbbb..",
    "................",
    "................",
    "................",
]
WARD_CHARM = [
    "................",
    "......ssss......",
    ".....s....s.....",
    ".....s....s.....",
    "......s..s......",
    ".......ss.......",
    "......bbbb......",
    ".....bTTTTb.....",
    "....bTTggTTb....",
    "....bTgGGgTb....",
    "....bTTggTTb....",
    ".....bTTTTb.....",
    "......bbbb......",
    "................",
    "................",
    "................",
]
DRAUGHT = [
    "................",
    "......bbbb......",
    ".......cc.......",
    ".......ww.......",
    "......w..w......",
    ".....w....w.....",
    "....wPPPPPPw....",
    "....wPppPPPw....",
    "....wPPPPpPw....",
    "....wPPPPPPw....",
    ".....wPPPPw.....",
    "......wwww......",
    "................",
    "................",
    "................",
    "................",
]


FORBIDDEN_PAGE = [
    "................",
    "...bbbbbbbbb....",
    "...bwwwwwwwwb...",
    "...bwkkwkwwwb...",
    "...bwwwwwwwwb...",
    "...bwkwkkkwwb...",
    "...bwwwwwwwb....",
    "...bwkkwkwwwb...",
    "...bwwwwwwwwwb..",
    "...bwkwwkkwwwb..",
    "...bwwwwwwwwb...",
    "....bwwwwwwwb...",
    ".....bbbbbbbb...",
    "................",
    "................",
    "................",
]
EYE = [
    "................",
    "................",
    ".....bbbbbb.....",
    "...bbTTTTTTbb...",
    "..bTTwwwwwwTTb..",
    ".bTwwwggggwwwTb.",
    ".bTwwgGGGGgwwTb.",
    ".bTwwgGvvGgwwTb.",
    ".bTwwgGvvGgwwTb.",
    ".bTwwgGGGGgwwTb.",
    ".bTwwwggggwwwTb.",
    "..bTTwwwwwwTTb..",
    "...bbTTTTTTbb...",
    ".....bbbbbb.....",
    "................",
    "................",
]


def fill(img, box, colors, seed, weights=None):
    r = random.Random(seed)
    x0, y0, x1, y1 = box
    for y in range(y0, y1):
        for x in range(x0, x1):
            img.putpixel((x, y), P[r.choices(colors, weights)[0]] + (255,))


def humanoid(name, skin, cloth, face, seed):
    """64x64 texture for the vanilla zombie-shaped placeholder model (top half only, hat left clear)."""
    img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    fill(img, (0, 0, 32, 16), skin, seed)          # head
    fill(img, (16, 16, 40, 32), cloth, seed + 1)   # body
    fill(img, (40, 16, 56, 32), skin, seed + 2)    # arms
    fill(img, (0, 16, 16, 32), cloth, seed + 3)    # legs
    for (x, y), c in face.items():                  # head front face is x 8-15, y 8-15
        img.putpixel((8 + x, 8 + y), P[c] + (255,))
    save(img, "entity", name)


def main():
    save(glyph_stone(False, True), "block", "glyph_stone")
    save(glyph_stone(True, True), "block", "glyph_stone_worn")
    save(glyph_stone(False, False), "block", "glyph_stone_top")
    save(bricks(11), "block", "drowned_bricks")
    save(noise(["bruise_1", "bruise_2", "bruise_0", "stone_1"], 12, [5, 3, 2, 2]), "block", "bruised_stone")
    save(noise(["bone_1", "bone_2", "bone_0", "bone_3"], 13, [5, 4, 2, 1]), "block", "bone_plaster")
    save(item_sprite(RUBBING_KIT, {"b": "bone_0", "w": "bone_2", "c": "abyss", "C": "stone_2"}), "item", "rubbing_kit")
    save(item_sprite(GLYPH_RUBBING, {"b": "bone_0", "w": "bone_2", "k": "abyss"}), "item", "glyph_rubbing")
    save(item_sprite(CODEX, {"b": "void", "T": "bruise_1", "t": "bruise_3", "g": "glyph", "w": "bone_1"}), "item", "weathered_codex")
    save(item_sprite(WARD_CHARM, {"s": "stone_4", "b": "abyss", "T": "teal_2", "g": "teal_4", "G": "candle"}), "item", "ward_charm")
    save(item_sprite(DRAUGHT, {"b": "rust_1", "c": "bone_1", "w": "stone_5", "P": "bruise_2", "p": "bruise_4"}), "item", "draught_of_forgetting")

    save(item_sprite(FORBIDDEN_PAGE, {"b": "bone_0", "w": "bone_1", "k": "teal_1"}), "item", "forbidden_page")
    save(item_sprite(EYE, {"b": "void", "T": "bruise_1", "w": "bone_2", "g": "teal_3", "G": "glyph", "v": "void"}), "item", "eye_of_far_seeing")

    top = noise(["bruise_1", "bruise_0", "stone_1"], 21, [5, 3, 2])
    for i in range(3, 13):
        for j in (3, 12):
            top.putpixel((i, j), P["glyph"] + (255,)); top.putpixel((j, i), P["glyph"] + (255,))
    for (x, y) in [(7, 7), (8, 7), (7, 8), (8, 8)]:
        top.putpixel((x, y), P["candle"] + (255,))
    save(top, "block", "ritual_altar_top")
    side = bricks(22)
    for x in range(16):
        side.putpixel((x, 4), P["bruise_3"] + (255,))
    save(side, "block", "ritual_altar_side")

    hollow_face = {(1, 3): "void", (2, 3): "void", (1, 4): "void", (2, 4): "void",
                   (5, 3): "void", (6, 3): "void", (5, 4): "void", (6, 4): "void",
                   (3, 6): "abyss", (4, 6): "abyss", (3, 7): "void", (4, 7): "void"}
    humanoid("hollow_watcher", ["bone_2", "bone_1", "bone_3"], ["abyss", "night", "void"], hollow_face, 31)
    tide_face = {(1, 3): "glyph", (6, 3): "glyph", (2, 6): "teal_0", (3, 6): "teal_0", (4, 6): "teal_0", (5, 6): "teal_0"}
    humanoid("tidebound", ["teal_2", "teal_3", "moss_1"], ["teal_1", "moss_0", "stone_1"], tide_face, 41)
    humanoid("tidebound_caller", ["teal_2", "teal_3", "moss_1"], ["bruise_1", "bruise_2", "bruise_0"], tide_face, 51)
    mite = Image.new("RGBA", (64, 32), (0, 0, 0, 0))
    fill(mite, (0, 0, 64, 32), ["bruise_0", "bruise_1", "abyss", "glyph"], 61, [6, 4, 3, 1])
    save(mite, "entity", "glyphmite")

    # Palette swatch for art tools: 8x4 grid of 4px squares.
    sw = Image.new("RGBA", (32, 16))
    for i, c in enumerate(P.values()):
        x, y = (i % 8) * 4, (i // 8) * 4
        for dy in range(4):
            for dx in range(4):
                sw.putpixel((x + dx, y + dy), c + (255,))
    sw.save(os.path.join(os.path.dirname(__file__), "palette.png"))


if __name__ == "__main__":
    main()
