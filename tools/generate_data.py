#!/usr/bin/env python3
"""Writes the mod's models, recipes, loot tables and tags into src/.

The same content is needed in several formats because Minecraft changed its data files between
versions. Edit this file and run it again instead of editing the generated files by hand:

    python3 tools/generate_data.py
"""
import json
import shutil
from pathlib import Path

SRC = Path(__file__).resolve().parent.parent / "src"
MOD = "ashfalls"
BRICK_SET = {"stairs": "ash_brick_stairs", "slab": "ash_brick_slab", "wall": "ash_brick_wall"}
WOODS = ("oak", "spruce", "dark_oak")
FRAMES = [f"{wood}_{style}_ashen_plaster" for wood in WOODS for style in ("framed", "braced")]
SEEDS = {
    "wheat": "wheat_seeds", "carrots": "carrot", "potatoes": "potato",
    "beetroots": "beetroot_seeds", "melon": "melon_seeds", "pumpkin": "pumpkin_seeds",
}


def mod(name):
    return f"{MOD}:{name}"


def mc(name):
    return f"minecraft:{name}"


def write(layer, path, data):
    file = SRC / layer / "resources" / path
    file.parent.mkdir(parents=True, exist_ok=True)
    file.write_text(json.dumps(data, indent=2) + "\n")


# --------------------------------------------------------------------------------- models

def block_model(name, parent, **textures):
    write("shared", f"assets/{MOD}/models/block/{name}.json",
          {"parent": parent, "textures": {k: mod(f"block/{v}") for k, v in textures.items()}})


def blockstate(name, variants=None, multipart=None):
    write("shared", f"assets/{MOD}/blockstates/{name}.json",
          {"multipart": multipart} if multipart else {"variants": variants})


def variant(model, **options):
    return {"model": mod(f"block/{model}"), **options}


def models():
    block_model("ash_block", "minecraft:block/cube_all", all="ash_block")
    for height in range(2, 16, 2):
        block_model(f"ash_layer_height{height}", f"minecraft:block/snow_height{height}",
                    particle="ash_block", texture="ash_block")
    blockstate("ash_block", {"": variant("ash_block")})
    blockstate("ash_layer", {f"layers={n}": variant("ash_block" if n == 8 else f"ash_layer_height{n * 2}")
                             for n in range(1, 9)})

    # Written out in full because the vanilla farmland template was renamed in 26.4.
    for name in ("ashen_farmland", "ashen_farmland_moist"):
        side = {"uv": [0, 1, 16, 16], "texture": "#dirt"}
        faces = {d: {**side, "cullface": d} for d in ("north", "south", "west", "east")}
        faces["down"] = {"uv": [0, 0, 16, 16], "texture": "#dirt", "cullface": "down"}
        faces["up"] = {"uv": [0, 0, 16, 16], "texture": "#top"}
        write("shared", f"assets/{MOD}/models/block/{name}.json", {
            "parent": "minecraft:block/block",
            "textures": {"particle": "#dirt", "dirt": "minecraft:block/dirt", "top": mod(f"block/{name}")},
            "elements": [{"from": [0, 0, 0], "to": [16, 15, 16], "faces": faces}],
        })
    blockstate("ashen_farmland", {f"moisture={n}": variant("ashen_farmland_moist" if n == 7 else "ashen_farmland")
                                  for n in range(8)})

    # Forge and NeoForge read render_type before 26.1. Fabric sets it in code, and 26.1 works it out by itself.
    write("shared", f"assets/{MOD}/models/block/withered_crops.json",
          {"parent": "minecraft:block/crop", "render_type": "minecraft:cutout",
           "textures": {"crop": mod("block/withered_crops")}})
    blockstate("withered_crops", {"": variant("withered_crops")})

    for name in ("ash_bricks", "chiseled_ash_bricks", "ashen_plaster", *FRAMES):
        block_model(name, "minecraft:block/cube_all", all=name)
        blockstate(name, {"": variant(name)})
    sides = dict(bottom="ash_bricks", top="ash_bricks", side="ash_bricks")
    block_model("ash_brick_stairs", "minecraft:block/stairs", **sides)
    block_model("ash_brick_stairs_inner", "minecraft:block/inner_stairs", **sides)
    block_model("ash_brick_stairs_outer", "minecraft:block/outer_stairs", **sides)
    block_model("ash_brick_slab", "minecraft:block/slab", **sides)
    block_model("ash_brick_slab_top", "minecraft:block/slab_top", **sides)
    block_model("ash_brick_wall_post", "minecraft:block/template_wall_post", wall="ash_bricks")
    block_model("ash_brick_wall_side", "minecraft:block/template_wall_side", wall="ash_bricks")
    block_model("ash_brick_wall_side_tall", "minecraft:block/template_wall_side_tall", wall="ash_bricks")
    block_model("ash_brick_wall_inventory", "minecraft:block/wall_inventory", wall="ash_bricks")
    blockstate("ash_brick_stairs", stairs_variants())
    blockstate("ash_brick_slab", {
        "type=bottom": variant("ash_brick_slab"),
        "type=double": variant("ash_bricks"),
        "type=top": variant("ash_brick_slab_top"),
    })
    parts = [{"when": {"up": "true"}, "apply": variant("ash_brick_wall_post")}]
    for height, model in (("low", "ash_brick_wall_side"), ("tall", "ash_brick_wall_side_tall")):
        for y, side in enumerate(("north", "east", "south", "west")):
            turn = {"y": y * 90} if y else {}
            parts.append({"when": {side: height}, "apply": variant(model, uvlock=True, **turn)})
    blockstate("ash_brick_wall", multipart=parts)

    glass_models()
    vane_models()
    for name in ("ash_pile", "potash", "cloth_mask", "ashen_cloak", "ash_vane"):
        write("shared", f"assets/{MOD}/models/item/{name}.json",
              {"parent": "minecraft:item/generated", "textures": {"layer0": mod(f"item/{name}")}})
        write("mc/26", f"assets/{MOD}/items/{name}.json", item_definition(f"item/{name}"))
    shown_as = {"ash_layer": "ash_layer_height2", "ash_brick_wall": "ash_brick_wall_inventory"}
    for name in ("ash_layer", "ash_block", "ash_bricks", "chiseled_ash_bricks", *BRICK_SET.values(),
                 "ashen_plaster", *FRAMES, "smoked_glass"):
        model = f"block/{shown_as.get(name, name)}"
        write("mc/1.x", f"assets/{MOD}/models/item/{name}.json", {"parent": mod(model)})
        write("mc/26", f"assets/{MOD}/items/{name}.json", item_definition(model))

    for name in ("cloth_mask", "ashen_cloak"):
        layer = [{"texture": mod(name)}]
        write("mc/26", f"assets/{MOD}/equipment/{name}.json", {"layers": {"humanoid": layer, "humanoid_baby": layer}})


def glass_models():
    """See-through models name their layer in one way before 26.1 and in another since."""
    def model(kind, name, parent, **textures):
        write("mc/1.x", f"assets/{MOD}/models/{kind}/{name}.json", {
            "parent": parent, "render_type": "minecraft:translucent",
            "textures": {k: mod(f"block/{v}") for k, v in textures.items()}})
        write("mc/26", f"assets/{MOD}/models/{kind}/{name}.json", {
            "parent": parent,
            "textures": {k: {"sprite": mod(f"block/{v}"), "force_translucent": True} for k, v in textures.items()}})

    model("block", "smoked_glass", "minecraft:block/cube_all", all="smoked_glass")
    blockstate("smoked_glass", {"": variant("smoked_glass")})
    for part in ("post", "side", "side_alt", "noside", "noside_alt"):
        model("block", f"smoked_glass_pane_{part}", f"minecraft:block/template_glass_pane_{part}",
              pane="smoked_glass", edge="smoked_glass_pane_top")
    # Same rotations as every vanilla pane.
    parts = [{"apply": variant("smoked_glass_pane_post")}]
    for present, shape in (("true", {"north": ("side", 0), "east": ("side", 90), "south": ("side_alt", 0), "west": ("side_alt", 90)}),
                           ("false", {"north": ("noside", 0), "east": ("noside_alt", 0), "south": ("noside_alt", 90), "west": ("noside", 270)})):
        for side, (part, y) in shape.items():
            parts.append({"when": {side: present}, "apply": variant(f"smoked_glass_pane_{part}", **({"y": y} if y else {}))})
    blockstate("smoked_glass_pane", multipart=parts)
    model("item", "smoked_glass_pane", "minecraft:item/generated", layer0="smoked_glass")
    write("mc/26", f"assets/{MOD}/items/smoked_glass_pane.json", item_definition("item/smoked_glass_pane"))


def vane_models():
    """An arrow on an iron post. Its head and the ball on top glow while a storm is on its way."""
    def box(x0, y0, z0, x1, y1, z1, texture):
        faces = {d: {"texture": f"#{texture}"} for d in ("north", "south", "west", "east", "up", "down")}
        return {"from": [x0, y0, z0], "to": [x1, y1, z1], "faces": faces}

    elements = [
        box(5, 0, 5, 11, 1, 11, "post"),
        box(6.5, 1, 6.5, 9.5, 2, 9.5, "post"),
        box(7.5, 2, 7.5, 8.5, 13, 8.5, "post"),
        box(4, 7, 7.5, 12, 8, 8.5, "post"),
        box(7.5, 7, 4, 8.5, 8, 12, "post"),
        box(7, 13, 7, 9, 15, 9, "tip"),
        box(7.49, 10, 3, 8.51, 11, 14, "copper"),
        box(7.5, 8, 3, 8.5, 13, 4, "tip"),
        box(7.5, 9, 2, 8.5, 12, 3, "tip"),
        box(7.5, 10, 1, 8.5, 11, 2, "tip"),
        box(7.5, 9, 12, 8.5, 12, 13, "copper"),
        box(7.5, 8, 13, 8.5, 13, 15, "copper"),
    ]
    for name, tip in (("ash_vane", "ash_vane"), ("ash_vane_warning", "ash_vane_glow")):
        write("shared", f"assets/{MOD}/models/block/{name}.json", {
            "parent": "minecraft:block/block", "ambientocclusion": False,
            "textures": {"particle": mod("block/ash_vane"), "copper": mod("block/ash_vane"),
                         "post": mod("block/ash_vane_post"), "tip": mod(f"block/{tip}")},
            "elements": elements,
        })
    variants = {}
    for y, facing in enumerate(("north", "east", "south", "west")):
        turn = {"y": y * 90} if y else {}
        variants[f"facing={facing},warning=false"] = variant("ash_vane", **turn)
        variants[f"facing={facing},warning=true"] = variant("ash_vane_warning", **turn)
    blockstate("ash_vane", variants)


def item_definition(model):
    return {"model": {"type": "minecraft:model", "model": mod(model)}}


def stairs_variants():
    """Same rotations as every vanilla stair."""
    variants = {}
    facings = {"east": 0, "south": 90, "west": 180, "north": 270}
    for facing, base in facings.items():
        for half in ("bottom", "top"):
            for shape in ("straight", "inner_left", "inner_right", "outer_left", "outer_right"):
                y = base
                if half == "bottom" and shape.endswith("left"):
                    y -= 90
                if half == "top" and shape.endswith("right"):
                    y += 90
                y %= 360
                model = "ash_brick_stairs" + {"s": "", "i": "_inner", "o": "_outer"}[shape[0]]
                options = {}
                if half == "top":
                    options["x"] = 180
                if y:
                    options["y"] = y
                if options:
                    options["uvlock"] = True
                variants[f"facing={facing},half={half},shape={shape}"] = variant(model, **options)
    return variants


# ----------------------------------------------------------------- recipes and advancements

class Format:
    """How one range of Minecraft versions writes its data files."""

    def __init__(self, layer, plural=False, plain_ingredients=False, new_loot=False):
        self.layer = layer
        self.plural = plural
        self.plain_ingredients = plain_ingredients
        self.new_loot = new_loot

    def folder(self, name):
        return f"data/{MOD}/{name}{'s' if self.plural else ''}"

    # recipes
    def ingredient(self, item):
        if self.plain_ingredients:
            return item
        return {"tag": item[1:]} if item.startswith("#") else {"item": item}

    def result(self, item, count):
        return {"item" if self.plural else "id": item, "count": count}

    def recipe(self, name, tab, unlocked_by, data):
        write(self.layer, f"{self.folder('recipe')}/{name}.json", data)
        # 26.3 renamed the field that names the recipe.
        recipe_key = "recipes" if self.new_loot else "recipe"
        items = [unlocked_by] if self.plural else unlocked_by
        write(self.layer, f"{self.folder('advancement')}/recipes/{tab}/{name}.json", {
            "parent": "minecraft:recipes/root",
            "criteria": {
                "has_the_recipe": {"trigger": "minecraft:recipe_unlocked", "conditions": {recipe_key: mod(name)}},
                "has_ingredient": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [{"items": items}]}},
            },
            "requirements": [["has_the_recipe", "has_ingredient"]],
            "rewards": {"recipes": [mod(name)]},
        })

    def shaped(self, name, tab, unlocked_by, category, pattern, key, result, count=1):
        self.recipe(name, tab, unlocked_by, {
            "type": "minecraft:crafting_shaped", "category": category, "pattern": pattern,
            "key": {k: self.ingredient(v) for k, v in key.items()}, "result": self.result(result, count),
        })

    def shapeless(self, name, tab, unlocked_by, category, ingredients, result, count=1):
        self.recipe(name, tab, unlocked_by, {
            "type": "minecraft:crafting_shapeless", "category": category,
            "ingredients": [self.ingredient(i) for i in ingredients], "result": self.result(result, count),
        })

    def stonecutting(self, ingredient, result, count=1):
        name = f"{result.split(':')[1]}_from_{ingredient.split(':')[1]}_stonecutting"
        data = {"type": "minecraft:stonecutting", "ingredient": self.ingredient(ingredient)}
        data.update({"result": result, "count": count} if self.plural else {"result": self.result(result, count)})
        self.recipe(name, "building_blocks", ingredient, data)

    def smelting(self, name, tab, ingredient, result, experience):
        self.recipe(name, tab, ingredient, {
            "type": "minecraft:smelting", "category": "misc", "ingredient": self.ingredient(ingredient),
            "result": result if self.plural else {"id": result}, "experience": experience, "cookingtime": 200,
        })

    # loot tables
    def when(self, *conditions):
        """Conditions for a pool or entry."""
        if not conditions:
            return {}
        if not self.new_loot:
            return {"conditions": list(conditions)}
        assert len(conditions) == 1
        return {"condition": conditions[0]}

    def survives_explosion(self):
        return {"type" if self.new_loot else "condition": "minecraft:survives_explosion"}

    def state(self, block, **properties):
        if self.new_loot:
            return {"type": "minecraft:match_block", "blocks": block, "state": properties}
        return {"condition": "minecraft:block_state_property", "block": block, "properties": properties}

    def silk_touch(self):
        if self.new_loot:
            return "minecraft:tool/can_silk_touch"
        if self.plural:
            predicate = {"enchantments": [{"enchantment": "minecraft:silk_touch", "levels": {"min": 1}}]}
        else:
            predicate = {"predicates": {"minecraft:enchantments": [
                {"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}]}}
        return {"condition": "minecraft:match_tool", "predicate": predicate}

    def modify(self, function, **options):
        if self.new_loot:
            return {"modifier": {"type": function, **options}}
        return {"functions": [{"function": function, **options}]}

    def loot(self, block, *entries, **pool):
        write(self.layer, f"{self.folder('loot_table')}/blocks/{block}.json", {
            "type": "minecraft:block",
            "pools": [{"rolls": 1, "entries": list(entries), **pool}],
            "random_sequence": mod(f"blocks/{block}"),
        })

    @staticmethod
    def item(name, *parts):
        entry = {"type": "minecraft:item", "name": name}
        for part in parts:
            entry.update(part)
        return entry

    @staticmethod
    def first_of(*children, **parts):
        return {"type": "minecraft:alternatives", "children": list(children), **parts}


def recipes(f):
    ash, block, bricks = mod("ash_pile"), mod("ash_block"), mod("ash_bricks")
    f.shaped("ash_block", "building_blocks", ash, "building", ["##", "##"], {"#": ash}, block)
    f.shapeless("ash_pile", "misc", block, "misc", [block], ash, 4)
    f.shaped("ash_layer", "decorations", block, "building", ["###"], {"#": block}, mod("ash_layer"), 6)
    f.shaped("ash_bricks", "building_blocks", ash, "building", ["AC", "CA"], {"A": ash, "C": mc("clay_ball")}, bricks, 2)
    f.shaped("ash_brick_stairs", "building_blocks", bricks, "building", ["#  ", "## ", "###"], {"#": bricks}, mod("ash_brick_stairs"), 4)
    f.shaped("ash_brick_slab", "building_blocks", bricks, "building", ["###"], {"#": bricks}, mod("ash_brick_slab"), 6)
    f.shaped("ash_brick_wall", "decorations", bricks, "building", ["###", "###"], {"#": bricks}, mod("ash_brick_wall"), 6)
    f.shaped("chiseled_ash_bricks", "building_blocks", mod("ash_brick_slab"), "building", ["#", "#"],
             {"#": mod("ash_brick_slab")}, mod("chiseled_ash_bricks"))
    f.stonecutting(bricks, mod("ash_brick_stairs"))
    f.stonecutting(bricks, mod("ash_brick_slab"), 2)
    f.stonecutting(bricks, mod("ash_brick_wall"))
    f.stonecutting(bricks, mod("chiseled_ash_bricks"))

    plaster, glass, pane = mod("ashen_plaster"), mod("smoked_glass"), mod("smoked_glass_pane")
    f.shaped("ashen_plaster", "building_blocks", ash, "building", ["ASA", "SWS", "ASA"],
             {"A": ash, "S": mc("sand"), "W": mc("water_bucket")}, plaster, 8)
    for wood in WOODS:
        framed = mod(f"{wood}_framed_ashen_plaster")
        f.shaped(f"{wood}_framed_ashen_plaster", "building_blocks", plaster, "building", ["###", "#L#", "###"],
                 {"#": plaster, "L": f"#minecraft:{wood}_logs"}, framed, 8)
        f.shaped(f"{wood}_braced_ashen_plaster", "building_blocks", framed, "building", ["##", "##"],
                 {"#": framed}, mod(f"{wood}_braced_ashen_plaster"), 4)
    f.shaped("smoked_glass", "building_blocks", ash, "building", ["###", "#A#", "###"], {"#": mc("glass"), "A": ash}, glass, 8)
    f.shaped("smoked_glass_pane", "decorations", glass, "misc", ["###", "###"], {"#": glass}, pane, 16)
    f.shaped("smoked_glass_pane_from_glass_pane", "decorations", mc("glass_pane"), "misc", ["###", "#A#", "###"],
             {"#": mc("glass_pane"), "A": ash}, pane, 8)
    f.smelting("potash", "misc", ash, mod("potash"), 0.1)
    f.shaped("ash_vane", "redstone", mc("copper_ingot"), "redstone", [" C ", "CIC", " I "],
             {"C": mc("copper_ingot"), "I": mc("iron_ingot")}, mod("ash_vane"))
    f.shaped("ashen_cloak", "combat", ash, "equipment", ["WSW", "AWA", "AWA"],
             {"A": ash, "S": mc("string"), "W": "#minecraft:wool"}, mod("ashen_cloak"))
    f.shaped("cloth_mask", "combat", mc("string"), "equipment", ["SWS"], {"S": mc("string"), "W": "#minecraft:wool"}, mod("cloth_mask"))


def loot_tables(f):
    for name in ("ash_block", "ash_bricks", "chiseled_ash_bricks", "ash_brick_stairs", "ash_brick_wall",
                 "ashen_plaster", *FRAMES, "ash_vane"):
        f.loot(name, f.item(mod(name)), **f.when(f.survives_explosion()))
    for name in ("smoked_glass", "smoked_glass_pane"):
        f.loot(name, f.item(mod(name)), **f.when(f.silk_touch()))
    f.loot("ashen_farmland", f.item(mc("dirt")), **f.when(f.survives_explosion()))

    slab = f.item(mod("ash_brick_slab"))
    double = f.item(mod("ash_brick_slab"), f.modify("minecraft:set_count", count=2),
                    f.when(f.state(mod("ash_brick_slab"), type="double")))
    f.loot("ash_brick_slab", f.first_of(double, slab), **f.when(f.survives_explosion()))

    def layers(item, count):
        return [f.item(mod(item), f.modify("minecraft:set_count", count=count(n)),
                       f.when(f.state(mod("ash_layer"), layers=str(n)))) for n in range(1, 9)]

    whole = f.first_of(*layers("ash_layer", lambda n: n), **f.when(f.silk_touch()))
    scooped = f.first_of(*layers("ash_pile", lambda n: (n + 1) // 2))
    f.loot("ash_layer", f.first_of(whole, scooped))

    f.loot("withered_crops", f.first_of(*[
        f.item(mc(item), f.when(f.state(mod("withered_crops"), seed=seed))) for seed, item in SEEDS.items()]))


# ------------------------------------------------------------------------------------ tags

def tag(layer, plural, kind, name, *values):
    namespace, path = name.split(":")
    write(layer, f"data/{namespace}/tags/{kind}{'s' if plural else ''}/{path}.json", {"values": list(values)})


def tags(layer, plural, modern):
    def blocks(name, *values):
        tag(layer, plural, "block", name, *values)

    def items(name, *values):
        tag(layer, plural, "item", name, *values)

    bricks = [mod(n) for n in ("ash_bricks", "chiseled_ash_bricks", *BRICK_SET.values())]
    frames = [mod(n) for n in FRAMES]
    blocks("minecraft:mineable/pickaxe", *bricks, mod("ashen_plaster"), *frames, mod("ash_vane"))
    blocks("minecraft:mineable/axe", *frames)
    blocks("minecraft:needs_stone_tool", mod("ash_vane"))
    blocks("minecraft:impermeable", mod("smoked_glass"))
    blocks("minecraft:mineable/shovel", mod("ash_layer"), mod("ash_block"), mod("ashen_farmland"))
    blocks("minecraft:replaceable", mod("ash_layer"))
    blocks("minecraft:combination_step_sound_blocks", mod("ash_layer"))
    blocks("minecraft:maintains_farmland", mod("withered_crops"))
    for kind, name in BRICK_SET.items():
        plural_kind = kind if kind == "stairs" else kind + "s"
        blocks(f"minecraft:{plural_kind}", mod(name))
        items(f"minecraft:{plural_kind}", mod(name))
    items(mod("ash_masks"), mod("cloth_mask"))
    if not plural:
        items("minecraft:head_armor", mod("cloth_mask"))
        items("minecraft:chest_armor", mod("ashen_cloak"))
        # Lets machines from other mods take it as fertiliser.
        items("c:fertilizers", mod("potash"))
    if modern:
        # From 26.1 on, these tags are all a block needs to act as farmland.
        for name in ("supports_crops", "grows_crops", "supports_vegetation", "supports_big_dripleaf",
                     "support_override_cactus_flower"):
            blocks(f"minecraft:{name}", mod("ashen_farmland"))
    else:
        # Lets flowers and saplings stay, and lets melons and pumpkins grow onto it, as on farmland.
        blocks("minecraft:dirt", mod("ashen_farmland"))
    blocks(mod("ash_resistant_crops"), mc("torchflower_crop"), mc("pitcher_crop"))
    blocks(mod("ash_cannot_settle_on"), mc("ice"), mc("frosted_ice"), mc("barrier"), mc("magma_block"))
    blocks(mod("glows_in_fog"), mc("redstone_torch"), mc("redstone_wall_torch"), mc("jack_o_lantern"),
           "#minecraft:campfires", "#minecraft:candles", "#minecraft:candle_cakes")


def solidity_tags(layer):
    """From 26.3 on, these tags decide what is solid. Stairs, slabs and walls are in them already."""
    tag(layer, False, "block", "minecraft:blocks_motion_no_leaves",
        *(mod(n) for n in ("ash_bricks", "chiseled_ash_bricks", "ash_block", "ashen_farmland", "ashen_plaster", *FRAMES,
                           "smoked_glass", "smoked_glass_pane", "ash_vane")))
    tag(layer, False, "block", "minecraft:washed_away_by_fluids", mod("ash_layer"), mod("withered_crops"))


def main():
    for old in SRC.glob("**/resources/data"):
        shutil.rmtree(old)
    for old in SRC.glob(f"**/resources/assets/{MOD}"):
        for folder in ("models", "blockstates", "items", "equipment"):
            shutil.rmtree(old / folder, ignore_errors=True)
    models()
    for layer, options in {
        "mc/1.20.1": dict(plural=True),
        "mc/1.21.1": dict(),
    }.items():
        f = Format(layer, **options)
        recipes(f)
        loot_tables(f)
        tags(layer, f.plural, modern=False)
    for layer, new_loot in {"mc/26.1-26.2": False, "mc/26.3-26.4": True}.items():
        f = Format(layer, plain_ingredients=True, new_loot=new_loot)
        recipes(f)
        loot_tables(f)
    tags("mc/26", False, modern=True)
    solidity_tags("mc/26.3-26.4")


if __name__ == "__main__":
    main()
