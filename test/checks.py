"""The tests. Each one gets `start`, which starts a server (and the game) with the settings it needs.

A check has a name that says what players would notice. Checks wait until something happens, with a generous limit, so a
slow machine can't fail them. In the flat world the ground is at y=-61 and the first free block above it at y=-60.
"""
import json
import math
import re
import time
import zipfile

import numpy as np
from PIL import Image

import prepare
import world

GROUND = -61
TIERS = ("light", "ashfall", "ashstorm")
SEEDS = {"wheat": "wheat_seeds", "carrots": "carrot", "potatoes": "potato", "beetroots": "beetroot_seeds",
         "melon": "melon_seeds", "pumpkin": "pumpkin_seeds"}


def number(text, pattern):
    match = re.search(pattern, text)
    return float(match[1]) if match else math.nan


def count(items, item):
    """How many of an item are in what `data get ... Items` shows. Before 1.20.5 a count looks like 'Count: 3b'."""
    return [int(n) for n in re.findall(r"[Cc]ount: (\d+)", items)] if f'"{item}"' in items else items


def silk_touch(game, tool):
    if game.minecraft < (1, 20, 5):
        return f'{tool}{{Enchantments:[{{id:"minecraft:silk_touch",lvl:1}}]}}'
    levels = '{"minecraft:silk_touch":1}'
    return f"{tool}[enchantments={levels if game.new else '{levels:' + levels + '}'}]"


def dig(game, x, y, z, tool="minecraft:iron_pickaxe"):
    """What a block drops, as the items in a chest."""
    game.put(0, -50, 0, "minecraft:air")
    game.put(0, -50, 0, "minecraft:chest")
    game.command(f"loot insert 0 -50 0 mine {x} {y} {z} {tool}")
    return game.command("data get block 0 -50 0 Items")


def has_ash_lung(game):
    data = game.player("data get entity {}")
    # 1.20.1 saves effects as numbers, and Ash Lung is the only one without an end.
    return "Duration: -1" in data if game.minecraft < (1, 20, 2) else "ash_lung" in data


def attribute(game, name):
    """The player's speed or armour. 1.21.2 took 'generic.' out of the names."""
    prefix = "minecraft:" if game.new else "minecraft:generic."
    return number(game.player(f"attribute {{}} {prefix}{name} get"), r"is (\d+\.\d+)")


# ----------------------------------------------------------------------------------- storms

def storms(start):
    """What the three storms do to the land, crops, the player and mobs, and how it all ends."""
    with start("""
[storms]
light_ashfall_minutes = 0.4
ashfall_minutes = 0.4
ashstorm_minutes = 0.8
aftermath_minutes = 0.1
[ash]
build_up_speed = 2 # ash lands on random spots, and this way it reaches all of them in time
[difficulty]
ash_lung_seconds = 5
crop_damage_chance = 1
[client]
sound_volume = 0.5 # a comment behind a setting
""") as game:
        c, player, block, put, check, check_until = (
            game.command, game.player, game.block, game.put, game.check, game.check_until)
        game.calm_world()
        player("gamemode creative {}")
        player("tp {} 0.5 -60 0.5 0 20")

        # A field in the open at z=3 and one under glass at z=5, fires, and places where ash can or can't settle.
        c(f"fill 3 {GROUND} 4 11 {GROUND} 4 minecraft:water")
        for z in (3, 5):
            c(f"fill 3 {GROUND} {z} 11 {GROUND} {z} minecraft:farmland[moisture=7]")
            c(f"fill 3 -60 {z} 11 -60 {z} minecraft:wheat[age=3]")
        c("fill 2 -57 5 12 -57 5 minecraft:glass")
        put(11, -60, 3, "minecraft:torchflower_crop[age=1]")
        put(10, -60, 3, "minecraft:poppy")
        put(9, -60, 2, "minecraft:melon")
        put(9, -60, 3, "minecraft:attached_melon_stem[facing=north]")
        put(3, -60, -3, "minecraft:campfire[lit=true]")
        put(5, -60, -3, "minecraft:candle[lit=true]")
        put(7, -60, -3, "minecraft:campfire[lit=true]")
        put(7, -55, -3, "minecraft:glass")
        put(18, -60, -3, "minecraft:ice")
        c("fill -6 -60 -6 -4 -57 -4 minecraft:oak_leaves[persistent=true]")
        spots = [(8, -8), (9, -9), (10, -8), (12, -9), (8, -11), (11, -12), (13, -8), (9, -13)]

        def deep():
            """How many of the spots are a full block deep."""
            return sum(block(x, -60, z, "ashfalls:ash_block[natural=true]") for x, z in spots)

        def lung():
            return has_ash_lung(game)

        def health():
            return number(player("data get entity {} Health"), r"data: ([\d.]+)f")

        def heals():
            """How much health the player gets at a time with a full stomach. How often that is depends on the server's lag."""
            player("effect give {} minecraft:saturation 1 20 true")
            player("damage {} 12 minecraft:generic")
            seen, end = [health()], time.time() + 15
            while len(seen) < 5 and time.time() < end:
                now = health()
                if now > seen[-1]:
                    seen.append(now)
            # Two heals can come right after each other, so the smallest step is one of them.
            return round(min((b - a for a, b in zip(seen, seen[1:])), default=0), 2)

        check("status names the days until the next storm",
              re.search(r"Next storm in about \d+\.\d days", c("ashfall status")), c("ashfall status"))
        check("reload answers", "Reloaded" in c("ashfall reload"))
        check("stop says so when there's no storm", "no storm to stop" in c("ashfall stop"))
        player("effect clear {}")
        for state, speed, name in (("minecraft:air", .1, "the player walks at normal speed"),
                                   ("ashfalls:ash_layer[layers=2]", .1, "2 layers of ash don't slow the player"),
                                   ("ashfalls:ash_layer[layers=3]", .085, "3 layers of ash slow the player by 15%"),
                                   ("minecraft:air", .1, "the player is fast again without ash")):
            put(0, -60, 0, state)
            time.sleep(1)
            check_until(name, lambda: abs(attribute(game, "movement_speed") - speed) < 1e-4, 10,
                        lambda: attribute(game, "movement_speed"))

        # Ash Layers that the player puts down in front of them, and a few more. They're there for the rest of the test.
        player("item replace entity {} weapon.mainhand with ashfalls:ash_layer 5")
        player("tp {} 0.5 -60 0.9 0 45")
        time.sleep(1.5)
        game.centre_mouse()

        def stacked():
            """How many layers the player has stacked. A slow game can take one click for a few."""
            return next((n for n in range(1, 8) if block(0, -60, 2, f"ashfalls:ash_layer[layers={n}]")), 0)
        for _ in range(6):
            player("tp {} 0.5 -60 0.9 0 45")
            time.sleep(.6)
            game.click()
            time.sleep(1.5)
            if stacked() >= 2:
                break
        mine = stacked()
        check("the player can stack Ash Layers", mine >= 2, mine)
        game.photo("placed")
        player("item replace entity {} weapon.mainhand with minecraft:air")
        player("tp {} 0.5 -60 0.5 0 20")
        for x in (0, 1, 2, 3):
            put(x, -60, -12, "ashfalls:ash_layer[layers=2,natural=false]")

        def placed():
            """How many of the player's Ash Layers are as they were."""
            return sum(block(x, -60, z, f"ashfalls:ash_layer[layers={layers},natural=false]")
                       for x, z, layers in ((0, 2, mine), (0, -12, 2), (1, -12, 2), (2, -12, 2), (3, -12, 2)))
        check("Ash Layers know that a player placed them", placed() == 5, placed())
        game.rule("randomTickSpeed", "minecraft:random_tick_speed", 30)

        # A Light Ashfall while it rains, because a storm has to stop the rain.
        c("weather rain")
        time.sleep(.5)
        check("a Light Ashfall starts", "Started: Light Ashfall" in c("ashfall start light"))
        check("status shows the time left", re.search(r"Light Ashfall, \d+:\d\d left", c("ashfall status")))
        player("gamemode survival {}")
        check_until("a Light Ashfall leaves 2 layers", lambda: any(
            block(x, -60, z, "ashfalls:ash_layer[layers=2]") for x, z in spots), 22)
        time.sleep(7)
        # Ash is still falling, so this asks for what may never be there. What may be there can change between two questions.
        too_deep = [*(f"ashfalls:ash_layer[layers={n}]" for n in range(3, 9)), "ashfalls:ash_block"]
        check("a Light Ashfall never leaves 3 layers",
              not any(block(x, -60, z, state) for x, z in spots for state in too_deep))
        check("no Ash Lung in a Light Ashfall", not lung())
        game.photo("light")

        # An Ashstorm.
        player("gamemode creative {}")
        c("ashfall start ashstorm")
        c('summon minecraft:zombie 6.5 -60 -10.5 {NoAI:1b,PersistenceRequired:1b,Tags:["z"]}')
        player("gamemode survival {}")
        player("effect give {} minecraft:resistance 600 4 true")
        check_until("Ash Lung sets in", lung, 15)
        fire = c("data get entity @e[tag=z,limit=1] Fire")
        check("undead don't burn in an Ashstorm", re.search(r"data: (-1|0)s", fire), fire)
        game.photo("ashstorm")
        player("effect clear {} minecraft:resistance")
        sick = heals()
        player("item replace entity {} armor.head with ashfalls:cloth_mask")
        check_until("a Cloth Mask cures Ash Lung", lambda: not lung(), 15)
        well = heals()
        check("Ash Lung halves healing", (sick, well) == (.5, 1), (sick, well))
        player("effect give {} minecraft:resistance 600 4 true")
        check_until("an Ashstorm puts out campfires", lambda: block(3, -60, -3, "minecraft:campfire[lit=false]"), 25)
        check_until("an Ashstorm puts out candles", lambda: block(5, -60, -3, "minecraft:candle[lit=false]"), 25)
        check("a campfire under a roof stays lit", block(7, -60, -3, "minecraft:campfire[lit=true]"))
        check_until("crops in the open wither", lambda: any(
            block(x, -60, 3, "ashfalls:withered_crops[seed=wheat]") for x in (4, 5, 6)), 20)
        check_until("soil in the open turns into Ashen Farmland",
                    lambda: block(5, GROUND, 3, "ashfalls:ashen_farmland[harvests=3]"), 20)
        check("wheat under glass doesn't wither", block(5, -60, 5, "minecraft:wheat"))
        check("soil under glass stays farmland", block(5, GROUND, 5, "minecraft:farmland"))
        check("torchflowers never wither",
              block(11, -60, 3, "minecraft:torchflower_crop") or block(11, -60, 3, "minecraft:torchflower"))
        check_until("flowers and stems stay on Ashen Farmland", lambda: all(
            block(x, GROUND, 3, "ashfalls:ashen_farmland") and block(x, -60, 3, plant)
            for x, plant in ((10, "minecraft:poppy"), (9, "minecraft:attached_melon_stem"))), 20)
        check_until("ash gets a full block deep", lambda: deep() >= 2, 30)
        check("a storm doesn't bury Ash Layers that a player placed", placed() == 5, placed())
        check("ash stays thin on leaves", block(-5, -56, -5, "ashfalls:ash_layer")
              and not any(block(-5, -56, -5, f"ashfalls:ash_layer[layers={n}]") for n in range(3, 9)))
        check("ash doesn't settle on ice", block(18, -59, -3, "minecraft:air") and block(18, -60, -3, "minecraft:ice"))
        check("grass survives under ash", all(block(x, GROUND, z, "minecraft:grass_block") for x, z in spots[:2]))

        def equipment():
            return player("data get entity {} Inventory") + (player("data get entity {} equipment") if game.new else "")
        check_until("the mask wears out", lambda: re.search(r'(Damage|"minecraft:damage"): [1-9]', equipment()), 20, equipment)
        game.photo("deep")

        # Afterwards.
        check("stop ends the storm", "The storm has ended" in c("ashfall stop") and "sky is clear" in c("ashfall status"))
        c("weather clear")
        check_until("undead burn again", lambda: re.search(r"data: [1-9]\d*s", c("data get entity @e[tag=z,limit=1] Fire")), 20)
        c("kill @e[tag=z]")
        put(5, -60, 3, "minecraft:wheat[age=6]")
        game.rule("randomTickSpeed", "minecraft:random_tick_speed", 600)
        check_until("a ripe crop uses up a harvest", lambda: block(5, -60, 3, "minecraft:wheat[age=7]")
                    and block(5, GROUND, 3, "ashfalls:ashen_farmland[harvests=2]"), 40)
        put(6, -60, 3, "minecraft:pumpkin_stem[age=0]")
        check_until("stems grow on Ashen Farmland", lambda: not block(6, -60, 3, "minecraft:pumpkin_stem[age=0]")
                    and not block(6, -60, 3, "minecraft:air"), 40)
        game.rule("randomTickSpeed", "minecraft:random_tick_speed", 30)
        c("fill 7 -60 -14 14 -60 -8 ashfalls:ash_block[natural=true]")
        put(1, -60, -9, "ashfalls:ash_block")
        c("weather rain")
        check_until("rain washes ash away", lambda: deep() <= len(spots) - 3, 120)
        check("rain leaves Ash Layers that a player placed", placed() == 5, placed())
        check("rain leaves an Ash Block that a player built", block(1, -60, -9, "ashfalls:ash_block[natural=false]"))
        player("gamemode creative {}")
        game.check_logs()


# ------------------------------------------------------------------------------------ items

def items(start):
    """Drops and recipes of everything in the jar, the Ash Vane, the Ashen Cloak, Smoked Glass, Potash and grey plants."""
    with start("""
[storms]
enabled = false
light_ashfall_minutes = 5
ashfall_minutes = 5
ashstorm_minutes = 0.25
aftermath_minutes = 5
[ash]
build_up_speed = 0
[difficulty]
ash_lung_seconds = 5
""") as game:
        c, player, block, put, check, check_until = (
            game.command, game.player, game.block, game.put, game.check, game.check_until)
        game.calm_world()
        player("gamemode creative {}")
        player("tp {} 0.5 -60 0.5 0 20")
        game.rule("randomTickSpeed", "minecraft:random_tick_speed", 0)
        drops(game)
        for recipe in game.recipes():
            player(f"recipe take {{}} ashfalls:{recipe}")
            answer = player(f"recipe give {{}} ashfalls:{recipe}")
            check(f"the recipe {recipe} works", "Unlocked 1" in answer, answer)
        languages(game)
        vane(game)
        cloak(game)

        # A daylight detector in a stone box, under a window.
        for i, window in enumerate(("minecraft:glass", "ashfalls:smoked_glass", "ashfalls:ash_bricks")):
            x = 20 + 4 * i
            c(f"fill {x - 1} -60 7 {x + 1} -58 9 minecraft:stone")
            put(x, -59, 8, "minecraft:air")
            put(x, -58, 8, window)
            put(x, -60, 8, "minecraft:daylight_detector")

        def light():
            return [next((p for p in range(16) if block(20 + 4 * i, -60, 8, f"minecraft:daylight_detector[power={p}]")), None)
                    for i in range(3)]
        check_until("Smoked Glass lets some light through", lambda: light() == [15, 9, 0], 15, light)

        potash(game)
        grey_plants(game)
        masks(game)
        # The last one, because its storm leaves the plants grey.
        farmers(game)
        game.check_logs()


def drops(game):
    check, put = game.check, game.put
    blocks = game.blocks()
    check("every block has a loot table", blocks and set(blocks) == set(game.drops()), (blocks, game.drops()))
    # A stone block below, because layers need something to lie on.
    put(0, -52, 4, "minecraft:stone")
    special = {"ash_layer", "ashen_farmland", "withered_crops", "smoked_glass", "smoked_glass_pane"}
    for name in blocks:
        put(0, -51, 4, f"ashfalls:{name}")
        if name not in special:
            found = dig(game, 0, -51, 4)
            check(f"{name} drops itself", count(found, f"ashfalls:{name}") == [1], found)
        elif name.startswith("smoked_glass"):
            found, silk = dig(game, 0, -51, 4), dig(game, 0, -51, 4, silk_touch(game, "minecraft:iron_pickaxe"))
            check(f"{name} needs Silk Touch", "ashfalls" not in found and count(silk, f"ashfalls:{name}") == [1], (found, silk))
    put(0, -51, 4, "ashfalls:ashen_farmland")
    found = dig(game, 0, -51, 4)
    check("Ashen Farmland drops dirt", count(found, "minecraft:dirt") == [1], found)
    put(0, -51, 4, "ashfalls:ash_layer[layers=5]")
    found = dig(game, 0, -51, 4, "minecraft:iron_shovel")
    check("5 layers of ash give 3 Ash Piles", count(found, "ashfalls:ash_pile") == [3], found)
    found = dig(game, 0, -51, 4, silk_touch(game, "minecraft:iron_shovel"))
    check("5 layers of ash with Silk Touch give 5 layers", count(found, "ashfalls:ash_layer") == [5], found)
    put(0, -51, 4, "ashfalls:ash_brick_slab[type=double]")
    found = dig(game, 0, -51, 4)
    check("a double slab drops 2 slabs", count(found, "ashfalls:ash_brick_slab") == [2], found)
    put(0, -51, 4, "minecraft:air")
    put(0, -52, 4, "minecraft:farmland")
    for crop, seed in SEEDS.items():
        put(0, -51, 4, f"ashfalls:withered_crops[seed={crop}]")
        found = dig(game, 0, -51, 4)
        check(f"withered {crop} drops one {seed}", count(found, f"minecraft:{seed}") == [1], found)
    put(0, -51, 4, "minecraft:air")


def vane(game):
    """The Ash Vane, with redstone next to it at x=9, and a comparator that reads it at x=11."""
    c, block, put, check = game.command, game.block, game.put, game.check
    put(10, -60, 8, "ashfalls:ash_vane")
    put(9, -60, 8, "minecraft:redstone_wire")
    put(11, -60, 8, "minecraft:comparator[facing=west]")
    put(12, -60, 8, "minecraft:redstone_wire")

    def power(x):
        return next((p for p in range(16) if block(x, -60, 8, f"minecraft:redstone_wire[power={p}]")), None)

    def vane_is(name, signal, comparator, state):
        game.check_until(name, lambda: block(10, -60, 8, f"ashfalls:ash_vane[{state}]")
                         and (power(9), power(12)) == (signal, comparator), 10, lambda: (power(9), power(12)))
    vane_is("the Ash Vane is quiet without a storm", 0, 0, "storm=0,warning=false")
    for i, tier in enumerate(TIERS, 1):
        answer = c(f"ashfall warn {tier}")
        check(f"warn announces the storm ({tier})", "On its way" in answer, answer)
        vane_is(f"the Ash Vane gives {5 * i} before it ({tier})", 5 * i, 5 * i, f"storm={i},warning=true")
    check("status says when a storm arrives", re.search(r"Ashstorm arrives in \d+:\d\d", c("ashfall status")), c("ashfall status"))
    c("ashfall start ashfall")
    vane_is("only a comparator reads the Ash Vane during a storm", 0, 10, "storm=2,warning=false")
    c("save-all flush")
    storm = {}
    game.until(lambda: storm.update(world.storm(game.world) or {}) or "wind" in storm, 10)
    if check("the wind is saved", "wind" in storm, storm):
        x, z = -math.cos(storm["wind"]), -math.sin(storm["wind"])
        facing = ("east" if x > 0 else "west") if abs(x) > abs(z) else ("south" if z > 0 else "north")
        check("the Ash Vane points into the wind", block(10, -60, 8, f"ashfalls:ash_vane[facing={facing}]"), (storm, facing))


def cloak(game):
    """Shulkers see 16 blocks far, and open up completely when they've seen someone. This one is 13 blocks away."""
    c, player, check = game.command, game.player, game.check
    player("gamemode survival {}")
    player("effect give {} minecraft:resistance 600 4 true")
    player("tp {} 0.5 -60 -20.5 0 20")

    def seen(seconds):
        c("summon minecraft:shulker 13.5 -60 -20.5 {AttachFace:0b,PersistenceRequired:1b}")
        found = game.until(lambda: "100b" in c("data get entity @e[type=minecraft:shulker,limit=1] Peek"), seconds)
        c("kill @e[type=minecraft:shulker]")
        c("kill @e[type=minecraft:shulker_bullet]")
        return found
    player("item replace entity {} armor.chest with ashfalls:ashen_cloak")
    game.check_until("the Ashen Cloak gives 2 armour", lambda: attribute(game, "armor") == 2, 8)
    check("the Ashen Cloak hides the player in a storm", not seen(9))
    player("item replace entity {} armor.chest with minecraft:leather_chestplate")
    check("other clothes don't hide the player", seen(20))
    player("item replace entity {} armor.chest with ashfalls:ashen_cloak")
    c("ashfall stop")
    check("the Ashen Cloak does nothing without a storm", seen(20))
    player("gamemode creative {}")
    player("effect clear {}")
    player("tp {} 0.5 -60 0.5 0 20")


def masks(game):
    """A datapack makes a golden helmet work as a mask."""
    player, check = game.player, game.check
    pack = game.world / "datapacks/masks"
    tag = pack / f"data/ashfalls/tags/item{'s' if game.minecraft < (1, 21) else ''}/ash_masks.json"
    tag.parent.mkdir(parents=True)
    tag.write_text('{"values": ["minecraft:golden_helmet"]}')
    (pack / "pack.mcmeta").write_text(json.dumps({"pack": {
        "description": "Test", "pack_format": 15, "supported_formats": [15, 9999], "min_format": 15, "max_format": 9999}}))
    game.command("reload")
    time.sleep(3)
    player("gamemode survival {}")
    player("effect give {} minecraft:resistance 600 4 true")
    player("item replace entity {} armor.head with minecraft:golden_helmet")
    player("tp {} 0.5 -60 -20.5 0 20")
    game.command("ashfall start ashfall")
    time.sleep(9)
    # The next check shows that ash reaches the player here.
    check("headgear from the tag ash_masks keeps Ash Lung away", not has_ash_lung(game))
    player("item replace entity {} armor.head with minecraft:iron_helmet")
    game.check_until("other helmets don't keep Ash Lung away", lambda: has_ash_lung(game), 15)
    player("item replace entity {} armor.head with ashfalls:cloth_mask")
    game.check_until("the Cloth Mask still works with such a datapack", lambda: not has_ash_lung(game), 15)
    game.command("ashfall stop")
    player("item replace entity {} armor.head with minecraft:air")
    player("gamemode creative {}")
    player("effect clear {}")


def languages(game):
    """Every translation has the same texts as the English one, with a place for the same words."""
    with zipfile.ZipFile(game.jar) as jar:
        texts = {name: json.loads(jar.read(f"assets/ashfalls/lang/{name}.json"))
                 for name in game.files(r"assets/ashfalls/lang/(\w+)\.json")}
    english = texts.pop("en_us")
    game.check("there are translations", len(texts) >= 6, list(texts))
    for name, found in texts.items():
        wrong = [key for key in {*english, *found} if key not in english or not found.get(key, "").strip()
                 or found[key].count("%s") != english[key].count("%s") or found[key].count("%") != english[key].count("%")]
        game.check(f"the translation {name} is complete", not wrong, wrong)


def potash(game):
    """Potash from dispensers and by hand: crops on Ashen Farmland at z=20, on normal farmland at z=28."""
    c, player, block, put, check = game.command, game.player, game.block, game.put, game.check
    amount = "Count:{}b" if game.minecraft < (1, 20, 5) else "count:{}"

    def feed(x, y, z, what, number=1):
        """A dispenser that's switched on, facing north."""
        item = f'{{Slot:0b,id:"{what}",{amount.format(number)}}}'
        put(x, y, z, f"minecraft:dispenser[facing=north]{{Items:[{item}]}}")
        put(x, -60, z + (1 if y == -60 else 0), "minecraft:redstone_block")

    def age(x, z):
        return next((a for a in range(8) if block(x, -60, z, f"minecraft:wheat[age={a}]")), -1)
    c(f"fill -20 {GROUND} 20 -4 {GROUND} 20 ashfalls:ashen_farmland[harvests=3,moisture=7]")
    c(f"fill -20 {GROUND} 28 -4 {GROUND} 28 minecraft:farmland[moisture=7]")
    rows = range(-20, -8, 2)
    for x in rows:
        for z in (20, 28):
            put(x, -60, z, "minecraft:wheat[age=0]")
            feed(x, -60, z + 1, "ashfalls:potash", 2)
    put(-6, -60, 20, "minecraft:wheat[age=6]")
    feed(-6, -60, 21, "minecraft:bone_meal")
    put(-4, -60, 20, "minecraft:wheat[age=7]")
    feed(-4, -60, 21, "ashfalls:potash")
    c("fill -2 -62 26 2 -62 28 minecraft:dirt")
    c("fill -2 -61 26 2 -61 28 minecraft:water")
    feed(0, -61, 29, "ashfalls:potash", 5)
    time.sleep(1.5)
    rich, poor = [age(x, 20) for x in rows], [age(x, 28) for x in rows]
    check("Potash works twice on Ashen Farmland", all(a >= 4 for a in rich), rich)
    check("Potash works like bone meal elsewhere", all(2 <= a <= 5 for a in poor), poor)
    check("bone meal on Ashen Farmland uses up a harvest",
          age(-6, 20) == 7 and block(-6, GROUND, 20, "ashfalls:ashen_farmland[harvests=2]"))
    check("a ripe crop takes no Potash", block(-4, GROUND, 20, "ashfalls:ashen_farmland[harvests=3]")
          and count(c("data get block -4 -60 21 Items"), "ashfalls:potash") == [1])
    left = [count(c(f"data get block {x} {y} {z} Items"), "ashfalls:potash")
            for x, y, z in ((-20, -60, 21), (-20, -60, 29), (0, -61, 29))]
    check("a dispenser uses one Potash, also in water", left == [[1], [1], [4]], left)

    player("gamemode survival {}")
    put(2, GROUND, 2, "ashfalls:ashen_farmland[harvests=3,moisture=7]")
    put(2, -60, 2, "minecraft:wheat[age=0]")
    player("item replace entity {} weapon.mainhand with ashfalls:potash 5")
    player("tp {} 2.5 -60 0.9 0 45")
    time.sleep(1.5)
    game.centre_mouse()
    player("tp {} 2.5 -60 0.9 0 45")
    time.sleep(.6)
    game.click()
    game.check_until("players can use Potash by hand", lambda: age(2, 2) >= 4
                     and count(player("data get entity {} SelectedItem"), "ashfalls:potash") == [4], 8,
                     lambda: (age(2, 2), player("data get entity {} SelectedItem")))
    player("gamemode creative {}")
    put(14, -60, 0, "minecraft:furnace")
    c("item replace block 14 -60 0 container.0 with ashfalls:ash_pile 2")
    c("item replace block 14 -60 0 container.1 with minecraft:coal")
    game.check_until("a furnace makes Potash", lambda: '"ashfalls:potash"' in c("data get block 14 -60 0 Items"), 30)


def farmers(game):
    """Two pens without normal farmland: in one farmers have seeds and an empty field, in the other a withered field."""
    c, block, put, check = game.command, game.block, game.put, game.check
    amount = "Count:5b" if game.minecraft < (1, 20, 5) else "count:5"
    seeds = f'{{id:"minecraft:wheat_seeds",{amount}}}'
    empty, withered = [(-29, -3), (-28, -3), (-27, -3)], [(-29, -15), (-28, -15), (-27, -15)]
    for z in (-3, -15):
        c(f"fill -31 -60 {z - 2} -25 -58 {z + 2} minecraft:glass")
        c(f"fill -30 -60 {z - 1} -26 -58 {z + 1} minecraft:air")
        c(f"fill -29 {GROUND} {z} -27 {GROUND} {z} ashfalls:ashen_farmland[harvests=3,moisture=7]")
        # In the walls, because villagers who jump off a composter trample the field.
        for x in (-31, -25):
            put(x, -60, z, "minecraft:composter")
    for (x, z), crop in zip(withered, ("wheat", "carrots", "melon")):
        put(x, -60, z, f"ashfalls:withered_crops[seed={crop}]")

    def setting(value):
        settings = game.config.read_text()
        game.config.write_text(re.sub(r"(farmers_clear_withered_crops = )\w+", rf"\g<1>{value}", settings))
        c("ashfall reload")

    def still_withered():
        return [block(x, -60, z, "ashfalls:withered_crops") for x, z in withered]

    def replanted():
        """The first two spots have a young crop. Which one depends on the seed that the farmer picks first."""
        return all(any(block(x, -60, z, f"minecraft:{crop}[age=0]") for crop in ("wheat", "carrots")) for x, z in withered[:2])

    def seen(field):
        """What grows there, whether it still stands on Ashen Farmland, and what the farmers carry."""
        return ([next((crop for crop in ("air", "wheat", "carrots") if block(x, -60, z, f"minecraft:{crop}")), "?") for x, z in field],
                [block(x, GROUND, z, "ashfalls:ashen_farmland") for x, z in field],
                c("execute as @e[tag=farmer] run data get entity @s Inventory"))

    def hire(z, more=""):
        """Two farmers, because each of them decides at random what to do next. Only summoned ones need CanPickUpLoot."""
        for side in (-1, 1):
            c(f"summon minecraft:villager -27.5 -60 {z + side + .5} {{PersistenceRequired:1b,CanPickUpLoot:1b,Xp:1,Tags:[\"farmer\"],{more}"
              "VillagerData:{profession:\"minecraft:farmer\",level:2,type:\"minecraft:plains\"}}")
    setting("false")
    hire(-15)
    hire(-3, f"Inventory:[{seeds}],")
    game.check_until("farmers plant on a field of only Ashen Farmland",
                     lambda: all(block(x, -60, z, "minecraft:wheat") for x, z in empty), 180,
                     lambda: seen(empty))
    check("farmers leave Withered Crops alone when that's turned off", still_withered() == [True] * 3, still_withered())
    c("ashfall start ashfall")
    setting("true")
    time.sleep(20)
    check("farmers don't clear Withered Crops while ash falls on them", still_withered() == [True] * 3, still_withered())
    c("ashfall stop")
    game.check_until("farmers clear Withered Crops after a storm and plant again", replanted, 180, lambda: seen(withered))
    check("farmers leave withered melon stems, which they can't plant", still_withered()[2])
    c("kill @e[tag=farmer]")
    c("kill @e[type=minecraft:item]")


def grey_plants(game):
    """Grass and four kinds of leaves lose their colour in a storm and get it back in two days."""
    c, check = game.command, game.check
    c("fill -8 -52 30 8 -52 62 minecraft:barrier")
    # Nothing can push a spectator, and that would move the picture.
    game.player("gamemode spectator {}")
    game.player("tp {} 0.0 -60 42.5 0 18")
    time.sleep(4)
    width, height = game.size
    boxes = [(300, 270, 560, 340)]
    for i in range(4):
        middle = width / 2 + (3 - 2 * i) * height * .113
        boxes.append((int(middle - 18), 190, int(middle + 18), 250))

    def colour(name):
        """How strong the colours of the grass and the leaves are, 0 to 1."""
        picture, strength = Image.open(game.photo(name)).convert("RGB"), []
        for box in boxes:
            pixel = picture.crop(box).resize((1, 1), Image.BOX).getpixel((0, 0))
            strength.append(round((max(pixel) - min(pixel)) / max(1, max(pixel)), 2))
        return strength

    def becomes(name, picture, good, seconds=40):
        """Waits for the colours to be right. They can take a while to change on screen."""
        seen = []
        game.check_until(name, lambda: seen.append(colour(picture)) or good(seen[-1]), seconds, lambda: (green, seen[-3:]))
        return seen[-1]

    def leaves():
        """The places on screen where the leaves are."""
        picture = Image.open(game.photo("plants-green")).convert("L")
        return [np.asarray(picture.crop(box), dtype=int) for box in boxes[1:]]
    bare = leaves()
    for i, wood in enumerate(("oak", "spruce", "birch", "jungle")):
        c(f"fill {-4 + 2 * i} -60 47 {-3 + 2 * i} -58 47 minecraft:{wood}_leaves[persistent=true]")
    # The game draws them when it gets to it, and every later picture is compared with the one that's made now.
    game.check_until("all leaves are on screen", lambda: all(
        (abs(now - before) > 8).mean() > .3 for now, before in zip(leaves(), bare)), 40)
    time.sleep(1)
    green = colour("plants-green")
    check("grass and leaves are green", green[0] > .3 and min(green) > .15, green)
    c("ashfall start ashstorm")
    time.sleep(11.5)
    c("ashfall stop")
    grey = becomes("grass and leaves turn grey in a storm", "plants-grey",
                   lambda now: all(b < .45 * a for a, b in zip(green, now)))
    settings = game.config.read_text()
    without = settings.replace("excluded_biomes = []", 'excluded_biomes = ["minecraft:plains"]')
    check("there's a setting for biomes without ash", without != settings)
    game.config.write_text(without)
    c("ashfall reload")
    becomes("grass and leaves stay green in a biome without ash", "plants-no-ash",
            lambda now: all(abs(a - b) < .06 for a, b in zip(green, now)))
    game.config.write_text(settings)
    c("ashfall reload")
    c("time add 24000")
    becomes("grass and leaves have half their colour back after a day", "plants-half",
            lambda now: all(b + .04 < n < a - .04 for a, b, n in zip(green, grey, now)))
    c("time add 24000")
    becomes("grass and leaves are green again after two days", "plants-back",
            lambda now: all(abs(a - b) < .05 for a, b in zip(green, now)))


# ------------------------------------------------------------------------------------- glow

def glow(start, mode=""):
    """The glow of lights in ash fog, measured in a ring around a light at night. Mode is '', 'fabulous' or 'off'."""
    with start(f"""
[storms]
enabled = false
ashfall_minutes = 20
aftermath_minutes = 0
warning_seconds = 0
[ash]
build_up_speed = 0
foliage_recovery_days = 0
[difficulty]
ashstorms_put_out_fires = false
[client]
sound_volume = 0
lantern_glow = {0 if mode == "off" else 1}
""", view=5, options="graphicsMode:2\nimprovedTransparency:true" if mode == "fabulous" else "") as game:
        c, player, check = game.command, game.player, game.check
        width, height = game.size
        y, x = np.mgrid[0:height, 0:width]
        distance = np.hypot(x - width / 2, y - 248)
        ring = (distance > 32) & (distance < 52) & (y < 240)
        last = [None]

        def pixels(name):
            return np.asarray(Image.open(game.photo(name)).convert("RGB")).astype(float)

        def look(name="now"):
            """The colour of the fog around the light."""
            last[0] = np.median(pixels(name)[ring], axis=0)
            return last[0]

        def light(state, where="0 -58 2"):
            c(f"setblock {where} minecraft:{state}")

        def shows(name, good, seconds=15):
            return game.check_until(name, lambda: good(look()), seconds, lambda: (base, last[0]))

        def edge(name):
            """How much of the glow ends within one thin ring around the light. A soft glow fades over many of them."""
            photos = []
            for _ in range(3):
                red, rings = pixels(name)[..., 0], []
                for near in range(24, 150, 3):
                    part = red[(distance >= near) & (distance < near + 3) & (y < 225)]
                    rings.append(np.clip(part, 0, np.percentile(part, 97)).mean())
                photos.append(rings)
            # The middle of three photos, because ash flies through the picture.
            rings = np.median(photos, axis=0)
            return round(float((rings[:-1] - rings[1:]).max() / max(rings[0] - rings[-1], .1)), 2), round(rings[0] - rings[-1])

        def warmth(colour):
            return colour[0] - colour[2]

        def posts():
            c("fill 0 -60 2 0 -59 2 minecraft:oak_fence")
        game.calm_world(18000)
        c("difficulty peaceful")
        player("gamemode spectator {}")
        posts()
        light("lantern")
        player("tp {} 0.5 -59 -5.5 0 0")
        time.sleep(6)
        base = look("clear").max()
        check("no glow in clear weather", base < 40, base)

        def dark(p):
            return p.max() < base + 9

        def warm(p):
            return p[0] > base + 22 and p[0] > p[1] + 8 and p[1] > p[2] + 4
        c("ashfall start ashfall")
        if mode == "off":
            time.sleep(9)
            check("no glow when it's turned off", dark(look("off")), last[0])
            game.check_logs()
            return
        shows("a lantern has a warm glow", warm, 25)
        time.sleep(4)
        look("lantern")
        light("redstone_lamp[lit=true]")
        shows("a redstone lamp has no glow", dark)
        light("soul_lantern")
        shows("a soul lantern glows blue", lambda p: p[2] > base + 15 and p[2] > p[0] + 8)
        light("torch")
        shows("a torch has a warm glow", warm)
        light("redstone_torch")
        shows("a redstone torch glows red", lambda p: p[0] > base + 12 and p[0] > p[1] * 2)
        if game.new:
            light("copper_torch")
            shows("a copper torch glows green", lambda p: p[1] > base + 15 and p[1] > p[0] + 8)
        light("candle[candles=4]")
        shows("candles that aren't lit have no glow", dark)
        light("candle[candles=4,lit=true]")
        shows("lit candles have a warm glow", warm)
        light("candle[candles=1,lit=true]")
        time.sleep(4)
        step, strength = edge("faint")
        check("a faint glow has no hard edge", step < .3 and strength > 10, (step, strength))
        light("jack_o_lantern[facing=north]")
        shows("a jack o'lantern has a warm glow", warm)

        def compared(name, with_light, good):
            """Compares the warmth of the picture with a light that glows to that with one that doesn't."""
            c(f"setblock 0 -58 2 minecraft:{with_light}")
            time.sleep(4)
            a = look(name)
            light("redstone_lamp[lit=true]")
            time.sleep(4)
            b = look()
            return good(a, b), (a, b)
        c("fill -3 -60 -8 3 -55 2 minecraft:stone hollow")
        good, info = compared("room", "jack_o_lantern[facing=north]", lambda a, b: warmth(a) < warmth(b) + 5)
        check("a jack o'lantern in the wall of a room has no glow inside", good, info)
        c("fill -3 -60 -8 3 -55 2 minecraft:air")
        posts()
        light("lantern")
        shows("a new lantern glows right away", warm)
        light("stone", "0 -58 0")
        light("stone", "0 -57 0")
        good, info = compared("wall", "lantern", lambda a, b: warmth(a) < warmth(b) + 5)
        check("no glow through a wall", good, info)
        light("lantern")
        light("glass", "0 -58 0")
        light("glass", "0 -57 0")
        shows("a lantern glows through glass", warm)
        c("fill 0 -58 0 0 -57 0 minecraft:air")
        c("fill -3 -60 0 3 -55 5 minecraft:stone hollow")
        c("fill -3 -60 0 3 -56 0 minecraft:tinted_glass")
        posts()
        light("lantern")
        time.sleep(4)
        inside = look("inside")
        c("fill -3 -60 0 3 -55 5 minecraft:air")
        posts()
        light("lantern")
        shows("a lantern glows in the open again", warm)
        check("a lantern behind dark glass in a closed room has no glow", warmth(inside) < warmth(last[0]) * .4, (inside, last[0]))
        c("fill -1 -58 -7 1 -57 -4 minecraft:water")
        shows("no glow from under water", lambda p: p[0] <= p[2] + 4)
        c("fill -1 -58 -7 1 -57 -4 minecraft:air")
        shows("the glow is back above water", warm)
        c("ashfall stop")
        shows("the glow ends with the storm", dark, 25)
        game.check_logs()


def glow_fabulous(start):
    """The glow with the best graphics setting, which draws see-through things in another way."""
    glow(start, "fabulous")


def glow_off(start):
    """The glow when it's turned off."""
    glow(start, "off")


# ------------------------------------------------------------------------------- other mods

def sodium(start):
    """Fog, grey plants and the glow of a lantern with Sodium, which draws the land in its own way."""
    with start("""
[storms]
enabled = false
ashfall_minutes = 20
ashstorm_minutes = 0.25
aftermath_minutes = 0
[ash]
build_up_speed = 0
[client]
particle_density = 0
""", view=8, sodium=True) as game:
        c, player, check = game.command, game.player, game.check
        check("Sodium is running", "Loaded configuration file for Sodium" in game.game_text())
        game.calm_world()
        c("difficulty peaceful")
        player("gamemode spectator {}")
        # This comes first, because every storm leaves the plants grey for a while.
        grey_plants(game)

        # A white wall that's 32 blocks away, further than anyone sees in an Ashstorm.
        c("time set 6000")
        c("fill -40 -60 -32 40 -40 -32 minecraft:white_concrete")
        player("tp {} 0.5 -58 0.5 180 0")
        time.sleep(6)
        width, height = game.size

        def wall(name):
            """The wall and the sky above it, as brightness from 0 to 255."""
            picture = Image.open(game.photo(name)).convert("L")
            return [float(np.asarray(picture.crop((width // 2 + 40, y, width // 2 + 200, y + 20))).mean())
                    for y in (height // 2 - 40, 10)]
        clear = wall("wall-clear")
        c("ashfall start ashstorm")
        seen = []
        game.check_until("the land disappears in ash fog", lambda: seen.append(wall("wall-ash")) or
                         abs(seen[-1][0] - seen[-1][1]) < 12 and seen[-1][0] < clear[0] - 40, 14, lambda: (clear, seen[-3:]))
        c("ashfall stop")
        game.check_until("the land is back after the storm", lambda: abs(wall("wall-back")[0] - clear[0]) < 12, 40)
        c("fill -40 -60 -32 40 -40 -32 minecraft:air")

        # A lantern at night, in a ring around it.
        c("time set 18000")
        player("tp {} 0.5 -59 -5.5 0 0")
        c("fill 0 -60 2 0 -59 2 minecraft:oak_fence")
        game.put(0, -58, 2, "minecraft:lantern")
        y, x = np.mgrid[0:height, 0:width]
        distance = np.hypot(x - width / 2, y - 248)
        ring = (distance > 32) & (distance < 52) & (y < 240)

        def warmth(name):
            red, _, blue = np.median(np.asarray(Image.open(game.photo(name)).convert("RGB")).astype(float)[ring], axis=0)
            return red - blue
        time.sleep(4)
        before = warmth("lantern-clear")
        c("ashfall start ashfall")
        game.check_until("a lantern glows in ash fog", lambda: warmth("lantern-ash") > before + 15, 25,
                         lambda: (before, warmth("lantern-ash")))
        game.check_logs()


# ----------------------------------------------------------------------------------- photos

def looks(start):
    """A storm that comes by itself, and photos of the sky and of everything the mod adds. Have a look at them."""
    with start("[storms]\nenabled = false\n", view=8, size=(1280, 720)) as game:
        c, player, put = game.command, game.player, game.put
        game.calm_world(5000)
        player("gamemode creative {}")
        c("difficulty peaceful")
        c("difficulty easy")
        for x, state in enumerate((
                "chiseled_ash_bricks", "ash_bricks", "ash_brick_stairs[facing=north]", "ash_brick_slab", "ash_brick_wall",
                "ash_brick_wall", "ash_block", "ash_layer[layers=6]", "ash_layer[layers=3]", "ash_layer")):
            put(5 - x, -60, 6, f"ashfalls:{state}")
        put(0, -59, 6, "ashfalls:ash_brick_wall")
        for x, crop in enumerate(SEEDS):
            put(5 - x, GROUND, 3, f"ashfalls:ashen_farmland[moisture={7 * (x % 2)}]")
            put(5 - x, -60, 3, f"ashfalls:withered_crops[seed={crop}]")
        put(-1, GROUND, 3, "ashfalls:ashen_farmland[moisture=7]")
        put(-1, -60, 3, "minecraft:wheat[age=7]")

        def model(kind, x, y, z, more=""):
            c(f'summon minecraft:{kind} {x} {y} {z} {{Tags:["m"],{more}Rotation:[180f,0f]}}')
        for x, kind, more in ((-2.5, "armor_stand", "ShowArms:1b,"), (-4, "zombie", "NoAI:1b,IsBaby:0b,"),
                              (-5.2, "zombie", "NoAI:1b,IsBaby:1b,")):
            model(kind, x, -60, 4.5, more)
        c("item replace entity @e[tag=m] armor.head with ashfalls:cloth_mask")
        c("item replace entity @e[tag=m] armor.chest with ashfalls:ashen_cloak")
        for i, item in enumerate(("ash_pile", "potash", "cloth_mask", "ashen_cloak", "ash_vane", "ash_layer", "smoked_glass_pane",
                                  "ash_brick_stairs", "oak_framed_ashen_plaster")):
            player(f"item replace entity {{}} hotbar.{i} with ashfalls:{item} 1")
        player("tp {} 0.5 -58.6 -0.6 0 24")
        time.sleep(9)
        game.photo("ash-blocks")

        c("fill 6 -60 -8 -6 -57 -8 ashfalls:ashen_plaster")
        plasters = [f"{wood}_{style}" for wood in ("oak", "spruce", "dark_oak") for style in ("framed", "braced")]
        for i, plaster in enumerate(plasters):
            c(f"fill {6 - 2 * i} -60 -8 {5 - 2 * i} -58 -8 ashfalls:{plaster}_ashen_plaster")
        for x, y, z, state in ((6, -60, -5, "smoked_glass"), (5, -60, -5, "smoked_glass"), (6, -59, -5, "smoked_glass"),
                               (3, -60, -5, "smoked_glass_pane[east=true,west=true]"),
                               (2, -60, -5, "smoked_glass_pane[west=true,east=true]"), (-1, -60, -5, "ash_vane")):
            put(x, y, z, f"ashfalls:{state}")
        put(5, -59, -5, "minecraft:glass")
        player("tp {} 0.5 -58.4 -0.4 180 14")
        time.sleep(6)
        game.photo("building-blocks")
        c("kill @e[tag=m]")

        c("time set 1700")
        player("tp {} 0.5 -60 0.5 -90 -18")
        game.config.write_text("""
[storms]
min_days_between = 0.01
max_days_between = 0.01
warning_seconds = 20
light_ashfall_chance = 0
ashfall_chance = 0
ashstorm_chance = 100
ashstorm_minutes = 0.4
aftermath_minutes = 0.6
""")
        c("ashfall reload")
        # The next storm was planned with the old settings. Ending one plans it again.
        c("ashfall start light")
        c("ashfall stop")
        for part, says, seconds in (("warning", "Ashstorm arrives", 40), ("storm", "Ashstorm, ", 40),
                                    ("aftermath", "Ashstorm has passed", 50)):
            game.check_until(f"the {part} comes by itself", lambda: says in c("ashfall status"), seconds,
                             lambda: c("ashfall status"))
            time.sleep(12)
            game.photo(part)
        game.check_logs()


# ------------------------------------------------------------------------ saving and loading

def settings_in(text):
    """Every setting in a config file, by its section and name."""
    found, section = {}, ""
    for line in text.splitlines():
        if line.startswith("["):
            section = line.strip("[]")
        elif " = " in line and not line.startswith("#"):
            name, value = line.split(" = ", 1)
            found[f"{section}.{name}"] = value
    return found


def default_settings(game):
    game.config.unlink(missing_ok=True)
    game.command("ashfall reload")
    return settings_in(game.config.read_text())


def seconds_left(status):
    match = re.search(r"(\d+):(\d\d)", status)
    return int(match[1]) * 60 + int(match[2]) if match else math.nan


def days_left(status):
    return number(status, r"about ([\d.]+) days")


def restart(start):
    """The config file, and storms and their timer when the server restarts."""
    wrong = "[storms]\nmin_days_between = 2\nashfall_chance = lots\n"
    with start(wrong, client=False) as game:
        c, check = game.command, game.check
        log = "\n".join(game.lines)
        check("the log names the setting with a mistake", "storms.ashfall_chance" in log and "invalid" in log)
        check("the file with the mistake stays as it is", game.config.read_text() == wrong)
        defaults = default_settings(game)
        check("a missing file is written with every setting", len(defaults) >= 36, defaults)
        game.config.write_text("[storms]\nmin_days_between = 2\n")
        c("ashfall reload")
        now = settings_in(game.config.read_text())
        check("missing settings are added, and yours stays", now == {**defaults, "storms.min_days_between": "2"}, now)
        lists(game)
        c("ashfall start ashfall")
        before = c("ashfall status")
        time.sleep(3)
        game.stop_server()
        game.lines.clear()
        game.start_server()
        after = c("ashfall status")
        check("a storm goes on after a restart", "Ashfall, " in after
              and 0 <= seconds_left(before) - seconds_left(after) <= 60, (before, after))
        c("ashfall stop")
        before = c("ashfall status")
        game.stop_server()
        game.lines.clear()
        game.start_server()
        after = c("ashfall status")
        check("the wait for the next storm goes on after a restart",
              abs(days_left(before) - days_left(after)) <= .2, (before, after))
        game.check_logs()


def lists(game):
    """Settings with a list, and what status says when no storm comes by itself. The flat world is all plains."""
    c, check = game.command, game.check
    c("forceload add 0 0")
    game.put(4, -55, 4, "ashfalls:ash_vane")

    def ash_falls(setting):
        """Whether the Ash Vane, which only looks at its own biome, sees a storm coming."""
        game.config.write_text(f"[storms]\n{setting}\n")
        c("ashfall reload")
        c("ashfall stop")
        game.until(lambda: game.block(4, -55, 4, "ashfalls:ash_vane[storm=0]"), 8)
        c("ashfall warn ashfall")
        return game.until(lambda: game.block(4, -55, 4, "ashfalls:ash_vane[storm=2,warning=true]"), 4)
    for name, setting, good in (
            ("ash falls in a biome without minecraft: in front", 'biomes = ["plains"]', True),
            ("ash doesn't fall in an excluded biome without minecraft: in front", 'excluded_biomes = ["plains"]', False),
            ("ash falls in a dimension without minecraft: in front", 'dimensions = ["overworld"]', True),
            ("a tag can stand in single quotes", "excluded_biomes = ['#minecraft:is_overworld'] # all of them", False),
            ("a list can go over several lines",
             'excluded_biomes = [ # none of these\n  "minecraft:desert",\n  # a comment\n  "#is_overworld", # but this one\n]', False),
            ("a list without an end is left out", 'biomes = [\n  "desert",\nwarning_seconds = 30', True)):
        check(name, ash_falls(setting) == good, setting)
        if "several lines" in name:
            now = settings_in(game.config.read_text())["storms.excluded_biomes"]
            check("the file shows the full names", now == '["minecraft:desert", "#minecraft:is_overworld"]', now)
    check("the setting after a list without an end still counts", 20 < seconds_left(c("ashfall status")) <= 30, c("ashfall status"))

    game.config.write_text("[storms]\nenabled = false\n")
    c("ashfall reload")
    c("ashfall stop")
    check("status says when storms are turned off", "don't start by themselves" in c("ashfall status"), c("ashfall status"))
    game.config.write_text("")
    c("ashfall reload")
    check("status names the days again when they're on", days_left(c("ashfall status")) > 0, c("ashfall status"))
    game.rule("doWeatherCycle", "minecraft:advance_weather", "false")
    check("status says when the weather stands still", "don't start by themselves" in c("ashfall status"), c("ashfall status"))
    game.rule("doWeatherCycle", "minecraft:advance_weather", "true")


def upgrade(start, last_release):
    """Opens a world from the last release, with its config, and checks that nothing is lost."""
    version, jars = last_release
    # Without a file, the old version writes its defaults.
    with start(None, client=False, jars=jars, version=version) as old:
        c = old.command
        defaults = settings_in(old.config.read_text())
        yours = {"storms.min_days_between": "3", "storms.ashfall_minutes": "20", "client.sound_volume": "0.3",
                 "storms.excluded_biomes": '["minecraft:desert"]'}

        def configure(more):
            values, text = {**yours, **more}, []
            for section in ("storms", "ash", "difficulty", "client"):
                text += [f"[{section}]", *(f"{k.split('.')[1]} = {v}" for k, v in values.items() if k.startswith(section + "."))]
            old.config.write_text("\n".join(text) + "\n")
            c("ashfall reload")
        # Ash only falls near players, so the ash that fell is put down by hand.
        configure({"ash.build_up_speed": "0"})
        # Dry farmland turns into dirt by itself, at random.
        old.rule("randomTickSpeed", "minecraft:random_tick_speed", 0)
        c("forceload add -16 -32 31 31")
        old.calm_world()
        states = [name for name in old.blocks() if name != "withered_crops"]
        states += ["ash_layer[layers=6]", "ash_block[natural=true]", "ash_brick_stairs[facing=north]",
                   "ash_brick_slab[type=top]", "smoked_glass_pane[east=true,west=true]"]
        for i, state in enumerate(states):
            old.put(-14 + 2 * (i % 14), -60, 8 + 2 * (i // 14), f"ashfalls:{state}")
        for i, crop in enumerate(SEEDS):
            old.put(-14 + 2 * i, GROUND, 20, "ashfalls:ashen_farmland[moisture=7]")
            old.put(-14 + 2 * i, -60, 20, f"ashfalls:withered_crops[seed={crop}]")
        c("ashfall start ashfall")
        time.sleep(4)
        status = c("ashfall status")
        old.stop_server()
        old_settings = settings_in(old.config.read_text())
        before = world.blocks(old.world)
        kinds = {state.split("[")[0] for state in before.values()}
        old.check(f"{version} saved a world with every block", kinds == {f"ashfalls:{name}" for name in old.blocks()}
                  and len(before) == len(states) + 2 * len(SEEDS), (kinds, len(before)))

    with start(None, client=False, keep=True) as game:
        c, check = game.command, game.check
        now = c("ashfall status")
        check("the storm goes on in the new version", "Ashfall, " in now
              and 0 <= seconds_left(status) - seconds_left(now) <= 60, (status, now))
        settings = settings_in(game.config.read_text())
        changed = {k: (v, settings.get(k)) for k, v in old_settings.items() if settings.get(k) != v}
        check("no setting is lost or changed", old_settings and not changed, changed)
        time.sleep(3)
        by_kind = {}
        for place, state in before.items():
            by_kind.setdefault(state, []).append((place, state))
        # Farmland dries out by itself, so its moisture doesn't count.
        lost = [(place, state) for found in by_kind.values() for place, state in found[:3]
                if not game.block(*place, re.sub(r"moisture=\d,|,moisture=\d", "", state))]
        check("every kind of block is still there in the game", not lost, lost[:8])
        game.put(4, -55, 4, "ashfalls:ash_vane")
        c("ashfall warn ashfall")
        game.check_until("the next storm can come", lambda: game.block(4, -55, 4, "ashfalls:ash_vane[storm=2,warning=true]"), 8)
        c("ashfall stop")
        fresh = default_settings(game)
        changed = {k: (v, fresh.get(k)) for k, v in defaults.items() if fresh.get(k) != v}
        check("the defaults are the same", defaults and not changed, changed)
        game.check_logs()
        game.stop_server()
        after = world.blocks(game.world)
        lost = [(place, state) for place, state in before.items() if place not in after]
        check("old Ash Layers count as fallen ash", any("ash_layer[" in state for state in before.values()) and all(
            "natural=true" in after.get(place, "") for place, state in before.items() if "ash_layer[" in state))
        check("no block is lost on disk", not lost, (len(before), len(lost), lost[:3]))


def singleplayer(start):
    """A world opened without a server. A storm comes by itself, and it's saved when the game closes."""
    config = """
[storms]
min_days_between = 0.01
max_days_between = 0.01
warning_seconds = 3
light_ashfall_chance = 0
ashfall_chance = 100
ashstorm_chance = 0
ashfall_minutes = 5
"""
    with start(config, client=False) as game:
        game.stop_server()
        saves = game.game_folder / "saves"
        world.copy(game.world, saves / "test")
        game.server = None
        game.start_game("--join-world", "test")
        # The game saves the world every so often, and closing it does too.
        game.until(lambda: re.search(r"joined the game|logged in with entity id", game.game_text()), 300)
        time.sleep(45)
        game.photo("storm")
        game.check_logs()
        game.stop()
        storm = world.storm(saves / "test") or {}
        game.check("a storm came by itself and was saved", storm.get("phase") == 2 and storm.get("tier") == 1, storm)


# Which tests run where. The others would only repeat what a test above already shows.
EVERYWHERE = (storms, items, glow, looks, restart, upgrade)


def tests_for(target, oldest, newest):
    tests = list(EVERYWHERE)
    if target.loader == "fabric":
        tests.append(singleplayer)
        if target.minecraft in (oldest, newest):
            tests.append(glow_off)
    if target.loader == "neoforge":
        tests.append(glow_fabulous)
    if prepare.has_sodium(target):
        tests.append(sodium)
    return tests


ALL = (*EVERYWHERE, singleplayer, glow_off, glow_fabulous, sodium)
