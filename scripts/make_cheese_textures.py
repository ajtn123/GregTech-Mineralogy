# SPDX-License-Identifier: LGPL-3.0-only
# Adapted from ajtn123/Stellaris-Far-Orbits, scripts/make_textures.py at c759af172fa4.
# Copyright (c) 2026 aoi
"""Draw the cheese block and food textures with Pillow. No input images are needed."""
from pathlib import Path

from PIL import Image, ImageDraw

ASSETS = Path(__file__).resolve().parents[1] / "src/main/resources/assets/gregtech_mineralogy/textures"


def main():
    (ASSETS / "block").mkdir(parents=True, exist_ok=True)
    block = Image.new("RGB", (16, 16), "#edb545")
    draw = ImageDraw.Draw(block)
    for y in range(16):
        for x in range(16):
            delta = (x * 13 + y * 7 + x * y) % 13
            draw.point((x, y), (237 + delta, 181 + delta, 62 + delta))
    for x, y, size in ((1, 2, 3), (9, 1, 2), (6, 7, 2), (12, 6, 3), (2, 12, 2), (9, 11, 3)):
        draw.ellipse((x, y, x + size, y + size + 1), fill="#ffe38e")
        draw.ellipse((x, y, x + size, y + size), fill="#c67722")
        draw.point((x + 1, y), fill="#9e501d")
    block.save(ASSETS / "block/cheese_block.png", optimize=True)

    # A small wedge with a bright top and a darker rind.
    wedge = Image.new("RGBA", (16, 16))
    draw = ImageDraw.Draw(wedge)
    draw.polygon([(0, 8), (10, 2), (14, 4), (15, 7), (15, 12), (1, 14), (0, 13)], fill="#713e1c")
    draw.polygon([(1, 9), (10, 3), (13, 4), (14, 7)], fill="#ffe486")
    draw.polygon([(1, 9), (14, 7), (14, 11), (1, 13)], fill="#efa82e")
    draw.line([(1, 9), (14, 7)], fill="#fff0a8")
    for x, y in ((4, 10), (10, 9), (9, 5)):
        draw.rectangle((x, y, x + 1, y + 1), fill="#b5601c")
        draw.point((x, y + 1), fill="#d3821c")
    (ASSETS / "item").mkdir(exist_ok=True)
    wedge.save(ASSETS / "item/cheese.png", optimize=True)


if __name__ == "__main__":
    main()
