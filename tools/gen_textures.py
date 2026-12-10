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
