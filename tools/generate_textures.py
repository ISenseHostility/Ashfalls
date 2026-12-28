#!/usr/bin/env python3
"""Draws every texture in the mod. Needs Pillow and numpy.

    python3 tools/generate_textures.py
"""
import random
from pathlib import Path

import numpy as np
from PIL import Image

SRC = Path(__file__).resolve().parent.parent / "src"
ASH = ["#4f4a47", "#605b57", "#6f6965", "#7e7873", "#8f8983"]
CLEAR = (0, 0, 0, 0)


def rgba(color):
    return tuple(int(color[i:i + 2], 16) for i in (1, 3, 5)) + (255,)


def save(image, path, layer="shared"):
    file = SRC / layer / "resources" / path
    file.parent.mkdir(parents=True, exist_ok=True)
    image.save(file)


def draw(rows, palette):
    """Turns rows of characters into an image. A dot or space is transparent."""
    size = len(rows)
    image = Image.new("RGBA", (len(rows[0]), size), CLEAR)
    for y, row in enumerate(rows):
        assert len(row) == len(rows[0]), (y, row)
        for x, char in enumerate(row):
            if char not in ". ":
                image.putpixel((x, y), rgba(palette[char]))
    return image


def smooth_noise(seed, cells, size=16):
    """Noise from -1 to 1 that tiles without a seam."""
    grid = np.random.default_rng(seed).uniform(-1, 1, (cells, cells))
    at = np.arange(size) * cells / size
    low = at.astype(int)
    part = at - low
    part = part * part * (3 - 2 * part)
    high = (low + 1) % cells
    rows = grid[low] * (1 - part)[:, None] + grid[high] * part[:, None]
    return rows[:, low] * (1 - part) + rows[:, high] * part


def shades(values, colors):
    """Maps values from 0 to 1 onto a list of colours."""
    image = Image.new("RGBA", values.shape[::-1])
    for (y, x), value in np.ndenumerate(values):
        image.putpixel((x, y), rgba(colors[int(np.clip(value * len(colors), 0, len(colors) - 1))]))
    return image


def ash():
    grain = np.random.default_rng(5).uniform(-1, 1, (16, 16))
    image = shades(0.60 + 0.20 * smooth_noise(3, 4) + 0.17 * grain, ASH)
    for x, y in ((3, 2), (12, 6), (6, 11)):
        image.putpixel((x, y), rgba("#4b4643"))
    save(image, "assets/ashfalls/textures/block/ash_block.png")


def scaled(color, factor):
    return tuple(int(np.clip(c * factor, 0, 255)) for c in rgba(color)[:3]) + (255,)


def bricks():
    rng = random.Random(11)
    image = Image.new("RGBA", (16, 16), rgba("#8b857f"))
    for x, y in np.ndindex(16, 16):
        image.putpixel((x, y), scaled("#857f79", rng.uniform(0.93, 1.05)))
    for row in range(4):
        for start in (0, 8):
            left = start + (4 if row % 2 else 0)
            tone = rng.uniform(0.90, 1.10)
            for dx in range(7):
                for dy in range(3):
                    light = {0: 1.16, 1: 1.0, 2: 0.84}[dy] * (0.94 if dx == 6 else 1) * rng.uniform(0.95, 1.05)
                    image.putpixel(((left + dx) % 16, row * 4 + dy), scaled("#5a524e", tone * light))
    save(image, "assets/ashfalls/textures/block/ash_bricks.png")


def chiseled_bricks():
    rows = [
        "LLLLLLLLLLLLLLLM",
        "LMMMMMMMMMMMMMMD",
        "LMDDDDDDDDDDDDLD",
        "LMDBBBBBBBBBBMLD",
        "LMDBBBBHBBBBBMLD",
        "LMDBBBHHBBBBBMLD",
        "LMDBBBHHHBBBBMLD",
        "LMDBBHHHHBHBBMLD",
        "LMDBBHhHHHHBBMLD",
        "LMDBHHhhHHHBBMLD",
        "LMDBHHhhhHHBBMLD",
        "LMDBBHHhhHHBBMLD",
        "LMDBBBHHHHBBBMLD",
        "LMMMMMMMMMMMMMLD",
        "LMLLLLLLLLLLLLLD",
        "MDDDDDDDDDDDDDDD",
    ]
    image = draw(rows, dict(L="#736a65", M="#5f5753", D="#3f3936", B="#4b4441", H="#9b948d", h="#b9b2aa"))
    rng = random.Random(2)
    for x, y in np.ndindex(16, 16):
        r, g, b, _ = image.getpixel((x, y))
        f = rng.uniform(0.96, 1.04)
        image.putpixel((x, y), (int(r * f), int(g * f), int(b * f), 255))
    save(image, "assets/ashfalls/textures/block/chiseled_ash_bricks.png")


def farmland():
    furrow = [0.70, 0.84, 0.97, 1.06, 1.10, 1.02, 0.92, 0.78] * 2
    for name, soil, flecks in (("ashen_farmland", "#7d6a5c", ASH[3:]), ("ashen_farmland_moist", "#46362c", ASH[1:4])):
        rng = random.Random(9)
        image = Image.new("RGBA", (16, 16))
        for y, x in np.ndindex(16, 16):
            # Ash gathers between the ridges.
            ashy = rng.random() < (0.38 if furrow[x] < 0.9 else 0.14)
            color = rng.choice(flecks) if ashy else soil
            image.putpixel((x, y), scaled(color, furrow[x] * rng.uniform(0.93, 1.07)))
        save(image, f"assets/ashfalls/textures/block/{name}.png")


def withered_crops():
    rows = [
        "................",
        "................",
        "................",
        "................",
        "................",
        "...cc.......cc..",
        "..c..b.....b..c.",
        ".c...b..c..b...c",
        ".c...a.c.b.a...c",
        "..c..a...b.a..c.",
        ".....ab..a.a....",
        ".cb..aab.aba..b.",
        "...b.a.aba.a.b..",
        "....ba.aa..ab...",
        "..b..aaba.ba.b..",
        "...abaaaabaaba..",
    ]
    save(draw(rows, dict(a="#4a3d31", b="#66543f", c="#877153")), "assets/ashfalls/textures/block/withered_crops.png")


def ash_pile():
    rows = [
        "................",
        "................",
        "................",
        "................",
        ".......oo.......",
        "......o43o......",
        ".....o4432o.....",
        "....o443431o....",
        "....o434321o....",
        "...o44343221o...",
        "..o4434323121o..",
        "..o3443232211o..",
        ".o434323231211o.",
        ".o332322121111o.",
        "..oo11111111oo..",
        "....oooooooo....",
    ]
    save(draw(rows, {"o": "#3a3634", "1": ASH[1], "2": ASH[2], "3": ASH[3], "4": "#a39d96"}),
         "assets/ashfalls/textures/item/ash_pile.png")


CLOTH = {"o": "#6b5f4e", "l": "#e6dcc6", "c": "#d0c4ab", "d": "#a99c83", "s": "#8c7f68"}


def cloth_mask():
    rows = [
        "................",
        "................",
        "................",
        "s..............s",
        ".s.oooooooooo.s.",
        "..oollllllllloo.",
        "..olcccccccccdo.",
        "..odddddddddddo.",
        "..olcccccccccdo.",
        "..olcccccccccdo.",
        "..odddddddddddo.",
        "..oocccccccccoo.",
        ".s..occcccccdo.s",
        "s....ooooooooo..",
        "................",
        "................",
    ]
    save(draw(rows, CLOTH), "assets/ashfalls/textures/item/cloth_mask.png")


def worn_mask(size, head_width, face_height):
    """The mask as it sits on the head: cloth over the lower face, tapering to a band at the back."""
    image = Image.new("RGBA", size, CLEAR)
    depth, top = 8, 8
    bottom = top + face_height
    cloth = {0: "l", 1: "c", 2: "d", 3: "c"}

    def put(x, y, char):
        image.putpixel((x, y), rgba(CLOTH[char]))

    front = depth
    for x in range(head_width):
        for row in range(4):
            edge = row == 3 and x in (0, head_width - 1)
            put(front + x, bottom - 4 + row, "s" if edge else cloth[row])
    for step in range(depth):
        rows = 4 if step < 3 else 3 if step < 5 else 1
        for side in (front - 1 - step, front + head_width + step):
            for row in range(4 - rows, 4) if rows > 1 else (2,):
                put(side, bottom - 4 + row if rows > 1 else bottom - 3, cloth[row] if rows > 1 else "s")
    back = front + head_width + depth
    for x in range(head_width):
        put(back + x, bottom - 3, "s")
    put(back + head_width // 2, bottom - 2, "s")
    return image


def worn_masks():
    adult = worn_mask((64, 32), 8, 8)
    save(adult, "assets/minecraft/textures/models/armor/ashfalls_cloth_mask_layer_1.png", "mc/1.20.1")
    save(adult, "assets/ashfalls/textures/models/armor/cloth_mask_layer_1.png", "mc/1.21.1")
    save(adult, "assets/ashfalls/textures/entity/equipment/humanoid/cloth_mask.png", "mc/26")
    save(worn_mask((64, 64), 9, 8), "assets/ashfalls/textures/entity/equipment/humanoid_baby/cloth_mask.png", "mc/26")


def plaster_base():
    """Limewash darkened by ash: pale, slightly blotchy, with trowel marks."""
    grain = np.random.default_rng(31).uniform(-1, 1, (16, 16))
    values = 0.55 + 0.22 * smooth_noise(17, 4) + 0.10 * smooth_noise(18, 8) + 0.09 * grain
    image = shades(values, ["#aaa49b", "#b2aca2", "#b9b3a9", "#bfb9af", "#c5bfb5"])
    for x, y in ((2, 3), (3, 3), (10, 6), (11, 7), (5, 12), (6, 12), (13, 13)):
        image.putpixel((x, y), rgba("#a19b92"))
    return image


WOODS = {
    # edge, dark, middle, light
    "oak": ["#6b5332", "#86683d", "#9f7f4c", "#b3925a"],
    "spruce": ["#3f2d18", "#553d22", "#6b4e2d", "#7d5d37"],
    "dark_oak": ["#22150a", "#321f10", "#432b17", "#533820"],
}


def plaster():
    base = plaster_base()
    save(base, "assets/ashfalls/textures/block/ashen_plaster.png")
    for wood, tones in WOODS.items():
        for style in ("framed", "braced"):
            save(timber(base.copy(), tones, style == "braced"), f"assets/ashfalls/textures/block/{wood}_{style}_ashen_plaster.png")


def timber(image, tones, braced):
    """Beams of 3 pixels around the edge. Two blocks side by side make one beam of 6."""
    rng = random.Random(4)
    edge, dark, middle, light = tones
    beams = {}

    def grain(along):
        return light if along % 7 == 3 else rng.choice((middle, middle, middle, dark, light))

    if braced:
        for step in range(3, 13):
            for start in (step, 15 - step):
                for across, tone in ((-1, edge), (0, None), (1, None), (2, edge)):
                    x = start + across - (0 if start == step else 1)
                    if 3 <= x <= 12:
                        beams[x, step] = tone or grain(step)
    for along in range(16):
        for depth in (0, 1, 2):
            tone = edge if depth == 2 and 2 < along < 13 else None
            # The upright beams run through, the level ones sit between them.
            beams[along, depth] = tone or grain(along)
            beams[along, 15 - depth] = tone or grain(along + 3)
    for along in range(16):
        for depth in (0, 1, 2):
            tone = edge if depth == 2 else None
            beams[depth, along] = tone or grain(along + 1)
            beams[15 - depth, along] = tone or grain(along + 5)
    for (x, y), tone in beams.items():
        image.putpixel((x, y), scaled(tone, rng.uniform(0.97, 1.03)))
    if not braced:
        # A little shade under the beams.
        for along in range(3, 13):
            for x, y in ((along, 3), (3, along)):
                image.putpixel((x, y), tuple(int(c * 0.86) for c in image.getpixel((x, y))[:3]) + (255,))
    return image


def smoked_glass():
    haze = smooth_noise(41, 4)
    image = Image.new("RGBA", (16, 16))
    for y, x in np.ndindex(16, 16):
        border = x in (0, 15) or y in (0, 15)
        tone = scaled("#3f3a37" if border else "#5b5450", 1 + 0.10 * haze[y, x])
        image.putpixel((x, y), tone[:3] + (215 if border else int(142 + 20 * haze[y, x]),))
    for x, y in ((3, 5), (4, 4), (5, 3), (4, 6), (5, 5), (6, 4), (10, 12), (11, 11), (12, 10)):
        image.putpixel((x, y), (138, 131, 124, 165))
    save(image, "assets/ashfalls/textures/block/smoked_glass.png")
    # Seen from its narrow side.
    side = Image.new("RGBA", (16, 16), CLEAR)
    for y in range(16):
        for x in (7, 8):
            side.putpixel((x, y), rgba("#4a4441" if y in (0, 15) else "#5f5854")[:3] + (225,))
    save(side, "assets/ashfalls/textures/block/smoked_glass_pane_top.png")


def metal(colors, seed):
    grain = np.random.default_rng(seed).uniform(-1, 1, (16, 16))
    return shades(0.5 + 0.22 * smooth_noise(seed, 4) + 0.16 * grain, colors)


def ash_vane():
    save(metal(["#8a4530", "#a5563c", "#bf6a4b", "#d17f5c", "#e09a75"], 51), "assets/ashfalls/textures/block/ash_vane.png")
    save(metal(["#8b8b8b", "#9d9d9d", "#b2b2b2", "#c6c6c6"], 52), "assets/ashfalls/textures/block/ash_vane_post.png")
    save(metal(["#ff5a26", "#ff7a33", "#ff9b48", "#ffc067"], 53), "assets/ashfalls/textures/block/ash_vane_glow.png")
    rows = [
        "................",
        ".........oo.....",
        "........occo....",
        ".oooooooocclo...",
        ".ollllllllllco..",
        ".occcccccclllco.",
        ".odddddddddddco.",
        ".ooooooooddddo..",
        "......oi.oddo...",
        "......oi..oo....",
        "......oi........",
        "......oi........",
        "....ooiioo......",
        "...oiiiiiio.....",
        "...ojjjjjjo.....",
        "....oooooo......",
    ]
    save(draw(rows, dict(o="#4b2a20", c="#c8714f", l="#e6a17c", d="#a5563c", i="#c0c0c0", j="#8d8d8d")),
         "assets/ashfalls/textures/item/ash_vane.png")


def potash():
    rows = [
        "................",
        "................",
        "................",
        "................",
        "................",
        ".......oo.......",
        ".....oowwoo.....",
        "....owwlwwlo....",
        "...owlwwpwwwo...",
        "...owwpwwlwlwo..",
        "..owlwwlwwpwwo..",
        "..owpwwwpwwlwpo.",
        ".owwlwpwwlwwplo.",
        ".oplwpllpplpllo.",
        "..oooooooooooo..",
        "................",
    ]
    save(draw(rows, dict(o="#8b7f74", w="#f1ece4", l="#d9cfc3", p="#c9a99a")), "assets/ashfalls/textures/item/potash.png")


CLOAK = {"o": "#2f2b29", "l": "#8b847d", "c": "#6d6661", "d": "#57514d", "s": "#45403d", "b": "#b98a4a", "h": "#d8ad67"}


def ashen_cloak():
    rows = [
        "................",
        ".....oooooo.....",
        "...ooldssdloo...",
        "..olcldssdlclo..",
        ".olccclbhlcccdo.",
        ".olcccdbbdcccdo.",
        ".olccdcdscdccdo.",
        ".olccdcdscdccdo.",
        ".occcdcdscdccdo.",
        ".occdccdsccdcdo.",
        ".occdccdsccdcdo.",
        ".occdcddsdcdcdo.",
        ".ocddcdosdcddso.",
        ".odcdsdoodsdcdo.",
        "..odoodo.oddoo..",
        "...o..o...oo....",
    ]
    save(draw(rows, CLOAK), "assets/ashfalls/textures/item/ashen_cloak.png")


def worn_cloak(size, body, *arms):
    """
    The cloak on the chest layer of armour: folds of cloth with a ragged hem and a brass clasp.

    body and arms are (left, top, width, height, depth) of each box's texture.
    """
    image = Image.new("RGBA", size, CLEAR)
    rng = random.Random(8)

    def box(left, top, width, height, depth, hem):
        around = 2 * (width + depth)
        for x in range(around):
            fold = (0, 1, 2, 1, 1, 2, 3, 2)[x % 8]
            end = height - hem - rng.choice((0, 0, 1, 2) if hem == 0 else (0, 0, 1, 1))
            for y in range(end):
                shade = "lcds"[min(3, max(0, fold + (1 if y > height * 0.7 else 0) - (1 if y < 2 else 0)))]
                image.putpixel((left + x, top + depth + y), scaled(CLOAK[shade], rng.uniform(0.95, 1.05)))
        for x in range(width):
            for y in range(depth):
                image.putpixel((left + depth + x, top + y), scaled(CLOAK["l"], rng.uniform(0.92, 1.04)))

    box(*body, 0)
    for arm in arms:
        box(*arm, arm[3] // 4)
    left, top, width, height, depth = body
    middle = left + depth + width // 2
    # The front hangs open below the clasp.
    for y in range(3, height):
        for x in (middle - 1, middle):
            if image.getpixel((x, top + depth + y))[3]:
                image.putpixel((x, top + depth + y), rgba(CLOAK["o"]) if y < height * 0.6 else CLEAR)
    for x, y, tone in ((middle - 1, 1, "h"), (middle, 1, "b"), (middle - 1, 2, "b"), (middle, 2, "b")):
        image.putpixel((x, top + depth + y), rgba(CLOAK[tone]))
    return image


def worn_cloaks():
    adult = worn_cloak((64, 32), (16, 16, 8, 12, 4), (40, 16, 4, 12, 4))
    save(adult, "assets/minecraft/textures/models/armor/ashfalls_ashen_cloak_layer_1.png", "mc/1.20.1")
    save(adult, "assets/ashfalls/textures/models/armor/ashen_cloak_layer_1.png", "mc/1.21.1")
    save(adult, "assets/ashfalls/textures/entity/equipment/humanoid/ashen_cloak.png", "mc/26")
    baby = worn_cloak((64, 64), (0, 17, 6, 5, 3), (30, 25, 2, 5, 3), (30, 17, 2, 5, 3))
    save(baby, "assets/ashfalls/textures/entity/equipment/humanoid_baby/ashen_cloak.png", "mc/26")


def flakes():
    """Greyscale, because the game tints them."""
    shapes = [
        ["........", "........", "...ab...", "..aab...", "..abc...", "...c....", "........", "........"],
        ["........", "........", "..a.....", "..aab...", "...abb..", "....bc..", "........", "........"],
        ["........", "........", "........", "...ab...", "...bc...", "........", "........", "........"],
        ["........", "...a....", "..aab...", "..babb..", "...bbc..", "...cb...", "........", "........"],
    ]
    for number, rows in enumerate(shapes):
        save(draw(rows, dict(a="#ffffff", b="#dedede", c="#b4b4b4")), f"assets/ashfalls/textures/particle/ash_flake_{number}.png")


def light_glow(size=64, columns=4, rows=4):
    """Halo around a light in 16 stages, each three quarters as strong as the one before. The game does not draw
    anything fainter than a tenth. So that no halo ends in a hard edge, fainter parts thin out into dots instead."""
    middle = (size - 1) / 2
    y, x = np.mgrid[0:size, 0:size]
    distance = np.hypot(x - middle, y - middle) / (size / 2)
    chance = scattered(size)
    # Still above a tenth when LanternGlow draws a stage at three quarters.
    dot = 0.14
    sheet = np.zeros((size * rows, size * columns, 4))
    for stage in range(columns * rows):
        # Close to a bell curve, but reaches zero at the edge.
        glow = 0.62 * 0.75 ** stage * np.clip(1 - distance ** 2, 0, 1) ** 3
        alpha = np.where(glow >= dot, glow, np.where(chance * dot < glow, dot, 0))
        shade = 0.25 + 0.75 * np.clip(1 - distance, 0, 1)
        top, left = stage // columns * size, stage % columns * size
        sheet[top:top + size, left:left + size] = np.dstack([shade, shade, shade, alpha])
    save(Image.fromarray(np.uint8(np.round(sheet * 255)), "RGBA"), "assets/ashfalls/textures/particle/light_glow.png")


def scattered(size):
    """Every value from 0 to 1 once, spread so that the pixels below any value lie evenly apart."""
    y, x = np.mgrid[0:size, 0:size]
    y, x = np.minimum(y, size - y), np.minimum(x, size - x)
    push = np.exp(-(x ** 2 + y ** 2) / (2 * 1.9 ** 2))
    field = np.random.default_rng(11).uniform(0, 0.01, (size, size))
    order = np.zeros((size, size))
    taken = np.zeros((size, size), bool)
    for rank in range(size * size):
        spot = np.unravel_index(np.argmin(np.where(taken, np.inf, field)), field.shape)
        taken[spot] = True
        order[spot] = (rank + 0.5) / (size * size)
        field += np.roll(push, spot, (0, 1))
    return order


def ash_lung():
    rows = [
        "..................",
        "........oo........",
        "........tt........",
        "........tt........",
        "....oo..tt..oo....",
        "...oppo.tt.oppo...",
        "..oplppottopllpo..",
        "..olpppttttppppo..",
        ".oplppgpoopgpplpo.",
        ".olppggpoopppgppo.",
        ".opppgppoopggpppo.",
        ".oppggppoopgggppo.",
        ".opgggpo..opgggpo.",
        ".opgggo....ogggpo.",
        ".oggoo......ooggo.",
        "..oo..........oo..",
        "..................",
        "..................",
    ]
    save(draw(rows, dict(o="#4a2f31", t="#c9a59c", p="#b57a76", l="#d8a49c", g="#4b4644")),
         "assets/ashfalls/textures/mob_effect/ash_lung.png")


def icon():
    """A volcano at dusk with ash drifting over a village roof."""
    size = 64
    rng = random.Random(21)
    sky = ["#2c211f", "#3a2925", "#4d322a", "#663d2f", "#824a34", "#9c5a3b"]
    image = Image.new("RGBA", (size, size))
    for y, x in np.ndindex(size, size):
        band = y / 46 * len(sky) + (0.5 if (x + y) % 2 else 0) - 0.25
        image.putpixel((x, y), rgba(sky[int(np.clip(band, 0, len(sky) - 1))]))

    def dot(x, y, color):
        if 0 <= x < size and 0 <= y < size:
            image.putpixel((int(x), int(y)), rgba(color))

    # Ash plume leaning with the wind.
    for step in range(420):
        t = rng.random()
        radius = 2.5 + t * 13
        angle, spread = rng.uniform(0, 6.28), rng.random() ** 0.5
        cx, cy = 33 + t * 20, 21 - t * 17
        px, py = cx + np.cos(angle) * radius * spread, cy + np.sin(angle) * radius * spread * 0.7
        color = "#77706a" if np.sin(angle) < -0.3 else "#5a5450" if np.sin(angle) < 0.4 else "#443f3c"
        for ox, oy in ((0, 0), (1, 0), (0, 1), (1, 1)):
            dot(px + ox, py + oy, color)
    # Mountain.
    for y in range(20, 52):
        half = 4 + (y - 20) * 0.62 + ((y - 20) / 13) ** 2
        for x in range(int(32 - half), int(32 + half) + 1):
            lit = x < 32 - half * 0.15 + rng.uniform(-1.5, 1.5)
            dot(x, y, "#4a3f3b" if lit else "#332b29")
    for x in range(28, 37):
        dot(x, 20, "#ff9a3d" if 29 < x < 35 else "#d9582b")
        dot(x, 21, "#d9582b" if x % 3 else "#ff9a3d")
    lava = 32
    for y in range(22, 39):
        lava += rng.choice((-1, 0, 0, 1))
        dot(lava, y, "#ffb24d" if y < 27 else "#e0622d" if y < 33 else "#9c3a20")
        if y < 30:
            dot(lava + 1, y, "#d9582b")
    # Ash-covered ground.
    for x in range(size):
        top = 50 + round(1.6 * np.sin(x / 7) + 0.8 * np.sin(x / 3.1))
        for y in range(top, size):
            shade = 4 if y == top else 3 if y < top + 3 else 2 if y < top + 8 else 1
            dot(x, y, ASH[max(0, shade - (rng.random() < 0.18))])
    # House with a lit window.
    for y in range(47, 57):
        for x in range(8, 21):
            dot(x, y, "#5a4434" if x not in (8, 14, 20) and y not in (47, 56) else "#3a2b22")
    for row in range(8):
        for x in range(6 + row, 23 - row):
            dot(x, 47 - row, "#8f8983" if x in (6 + row, 7 + row, 22 - row, 21 - row) or row == 7 else "#6f6965")
    for x, y in ((11, 50), (12, 50), (11, 51), (12, 51), (17, 50), (18, 50), (17, 51), (18, 51)):
        dot(x, y, "#ffc861")
    # Falling flakes.
    for _ in range(85):
        dot(rng.randrange(size), rng.randrange(size), rng.choice(["#b9b2aa", "#a39d96", "#8f8983"]))
    big = image.resize((256, 256), Image.NEAREST)
    save(big, "assets/ashfalls/icon.png")
    save(big, "ashfalls_logo.png", "forge/common")


if __name__ == "__main__":
    for make in (ash, bricks, chiseled_bricks, farmland, withered_crops, ash_pile, cloth_mask, worn_masks,
                 plaster, smoked_glass, ash_vane, potash, ashen_cloak, worn_cloaks, flakes, light_glow, ash_lung, icon):
        make()
