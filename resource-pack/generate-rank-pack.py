#!/usr/bin/env python3
"""
Wilderness Bound — Free Rank Icons Resource Pack Generator (Minecraft 26.3 / Format 97.1)
Implements CraftedCroix's free Nautical-style rank icon method with custom Wilderness Bound glyphs (\uE001-\uE008).
"""
import hashlib
import json
import os
import zipfile
from PIL import Image

ROOT = os.path.dirname(os.path.abspath(__file__))
ASSETS_DIR = os.path.join(ROOT, "src", "assets", "minecraft", "textures", "font")
FONT_DIR = os.path.join(ROOT, "src", "assets", "minecraft", "font")
ZIP_PATH = os.path.join(ROOT, "wilderness-bound-ranks.zip")
SHA1_PATH = os.path.join(ROOT, "sha1.txt")

# Crisp 8x8 pixel-art sprites scaled 2x cleanly (8x16 canvas for crisp Minecraft font alignment)
# Palette: '.' = transparent, single hex chars
PALETTES = {
    "owner": {
        "1": (255, 215, 0, 255),    # Gold
        "2": (255, 244, 150, 255),  # Light Gold
        "3": (46, 204, 113, 255),   # Emerald
        "4": (20, 83, 45, 255),     # Dark Pine
    },
    "admin": {
        "1": (231, 76, 60, 255),    # Crimson
        "2": (255, 255, 255, 255),  # Bright Steel
        "3": (149, 165, 166, 255),  # Iron Gray
    },
    "moderator": {
        "1": (46, 204, 113, 255),   # Emerald
        "2": (174, 255, 195, 255),  # Mint highlight
        "3": (20, 83, 45, 255),     # Forest dark
    },
    "helper": {
        "1": (52, 211, 153, 255),   # Teal Mint
        "2": (236, 253, 245, 255),  # White Mint
    },
    "builder": {
        "1": (230, 126, 34, 255),   # Amber / Gold
        "2": (245, 176, 65, 255),   # Bright Amber
        "3": (189, 195, 199, 255),  # Steel head
    },
    "vip": {
        "1": (241, 196, 15, 255),   # Gold
        "2": (255, 249, 196, 255),  # Sparkle
        "3": (46, 204, 113, 255),   # Emerald core
    },
    "explorer": {
        "1": (39, 174, 96, 255),    # Pine Green
        "2": (130, 224, 170, 255),  # Mint Tip
        "3": (212, 175, 55, 255),   # Compass Gold
    },
    "default": {
        "1": (149, 165, 166, 255),  # Stone Silver
        "2": (189, 195, 199, 255),  # Light Silver
    },
}

SPRITES = {
    "owner": [          # Crown with emerald gem
        "........",
        ".1....1.",
        "12.11.21",
        "12211221",
        "11111111",
        "14433441",
        "11111111",
        "........",
    ],
    "admin": [          # Crossed blades / admin crest
        "2......2",
        "12....21",
        ".12..21.",
        "..1221..",
        "...11...",
        ".12..21.",
        "11....11",
        "........",
    ],
    "moderator": [      # Pine shield
        "..1111..",
        ".122221.",
        ".121121.",
        ".122221.",
        ".133331.",
        "..1331..",
        "...33...",
        "........",
    ],
    "helper": [         # Plus / Mint cross
        "...11...",
        "...22...",
        ".112211.",
        ".122221.",
        ".112211.",
        "...22...",
        "...11...",
        "........",
    ],
    "builder": [        # Hammer / Pickaxe
        "..3333..",
        "..2332..",
        "...11...",
        "..1.1...",
        ".1...1..",
        "1....1..",
        "........",
        "........",
    ],
    "vip": [            # 4-point gold star / diamond
        "...1....",
        "...2....",
        "..121...",
        "1123211.",
        "..121...",
        "...2....",
        "...1....",
        "........",
    ],
    "explorer": [       # Pine tree / compass arrow
        "...2....",
        "..121...",
        ".12221..",
        "1122221.",
        ".11211..",
        "...3....",
        "...3....",
        "........",
    ],
    "default": [        # Small sprout / chevron
        "........",
        "........",
        "...2....",
        "..121...",
        ".12.21..",
        "........",
        "........",
        "........",
    ],
}


def render_sprite(name: str, rows: list[str], palette: dict[str, tuple]) -> Image.Image:
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    pixels = img.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in palette:
                color = palette[ch]
                # Scale 8x8 -> 16x16 cleanly (2x2 blocks per pixel)
                for dy in range(2):
                    for dx in range(2):
                        pixels[x * 2 + dx, y * 2 + dy] = color
    return img


def main() -> None:
    os.makedirs(ASSETS_DIR, exist_ok=True)
    os.makedirs(FONT_DIR, exist_ok=True)

    providers = []
    glyph_map = {}
    for idx, (name, rows) in enumerate(SPRITES.items(), start=1):
        img = render_sprite(name, rows, PALETTES[name])
        out_png = os.path.join(ASSETS_DIR, f"rank_{name}.png")
        img.save(out_png, format="PNG")
        char = chr(0xE000 + idx)
        glyph_map[name] = f"\\u{0xE000 + idx:04X}"
        providers.append({
            "type": "bitmap",
            "file": f"minecraft:font/rank_{name}.png",
            "ascent": 7,
            "height": 8,
            "chars": [char],
        })

    # Valid Minecraft 26.3 (Resource Pack format 97.1) pack.mcmeta
    pack_mcmeta = {
        "pack": {
            "description": [
                {"text": "Wilderness Bound ", "color": "green", "bold": True},
                {"text": "Rank Icons Pack (26.3)", "color": "gray"},
            ],
            "min_format": [97, 0],
            "max_format": [97, 1],
        }
    }
    with open(os.path.join(ROOT, "src", "pack.mcmeta"), "w", encoding="utf-8") as f:
        json.dump(pack_mcmeta, f, indent=2)

    font_json = {"providers": providers}
    with open(os.path.join(FONT_DIR, "default.json"), "w", encoding="utf-8") as f:
        json.dump(font_json, f, indent=2)

    # Package clean ZIP ready to host via HTTPS & reference in server.properties
    with zipfile.ZipFile(ZIP_PATH, "w", zipfile.ZIP_DEFLATED) as zf:
        for dirpath, _, filenames in os.walk(os.path.join(ROOT, "src")):
            for fn in sorted(filenames):
                full = os.path.join(dirpath, fn)
                arc = os.path.relpath(full, os.path.join(ROOT, "src"))
                zf.write(full, arc)

    # Compute exact SHA-1 (Minecraft server.properties requires lowercase hex SHA-1)
    with open(ZIP_PATH, "rb") as f:
        sha1 = hashlib.sha1(f.read()).hexdigest()

    with open(SHA1_PATH, "w", encoding="utf-8") as f:
        f.write(sha1 + "\n")

    print("Built:", ZIP_PATH)
    print("SHA-1:", sha1)
    print("Glyph map:", json.dumps(glyph_map, indent=2))


if __name__ == "__main__":
    main()
