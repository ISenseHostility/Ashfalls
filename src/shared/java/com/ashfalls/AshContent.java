package com.ashfalls;

import com.ashfalls.block.AshBlock;
import com.ashfalls.block.AshLayerBlock;
import com.ashfalls.block.AshVaneBlock;
import com.ashfalls.block.AshenFarmlandBlock;
import com.ashfalls.block.SmokedGlassBlock;
import com.ashfalls.block.WitheredCropsBlock;
import com.ashfalls.platform.BlockMc;
import com.ashfalls.platform.Mc;
import com.ashfalls.platform.PotashMc;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;

/**
 * Every block, item and effect in the mod. The loader calls the register methods when each
 * registry is open and passes in how to add an entry to it.
 */
public final class AshContent {
    /** Datapack tag: crops in it keep growing in storms and are never damaged. */
    public static final TagKey<Block> ASH_RESISTANT_CROPS = TagKey.create(Registries.BLOCK, Mc.id("ash_resistant_crops"));
    /** Datapack tag: ash never collects on these blocks. */
    public static final TagKey<Block> ASH_CANNOT_SETTLE_ON = TagKey.create(Registries.BLOCK, Mc.id("ash_cannot_settle_on"));
    /** Datapack tag: blocks that glow in ash fog while they give light. Lanterns and torches always do. */
    public static final TagKey<Block> GLOWS_IN_FOG = TagKey.create(Registries.BLOCK, Mc.id("glows_in_fog"));
    /** Datapack tag: headgear that keeps Ash Lung away. */
    public static final TagKey<Item> ASH_MASKS = TagKey.create(Registries.ITEM, Mc.id("ash_masks"));

    public static Block ashLayer;
    public static Block ashBlock;
    public static Block ashenFarmland;
    public static Block witheredCrops;
    public static Block ashBricks;
    public static Block ashBrickStairs;
    public static Block ashBrickSlab;
    public static Block ashBrickWall;
    public static Block chiseledAshBricks;
    public static Block ashenPlaster;
    public static Block smokedGlass;
    public static Block smokedGlassPane;
    public static Block ashVane;
    /** Plaster walls with wooden beams, by registry name. */
    public static final Map<String, Block> TIMBER_FRAMES = new LinkedHashMap<>();

    public static Item ashPile;
    public static Item potash;
    public static Item clothMask;
    public static Item ashenCloak;

    public static MobEffect ashLung;

    static {
        for (String wood : List.of("oak", "spruce", "dark_oak")) {
            TIMBER_FRAMES.put(wood + "_framed_ashen_plaster", null);
            TIMBER_FRAMES.put(wood + "_braced_ashen_plaster", null);
        }
    }

    private AshContent() {
    }

    public static void registerBlocks(BiConsumer<String, Block> registry) {
        ashLayer = new AshLayerBlock(BlockMc.softSound(BlockMc.breaksWhenPushed(Mc.blockProperties("ash_layer")))
                .mapColor(MapColor.COLOR_GRAY).strength(0.1F).requiresCorrectToolForDrops().replaceable().forceSolidOff());
        ashBlock = new AshBlock(BlockMc.softSound(Mc.blockProperties("ash_block"))
                .mapColor(MapColor.COLOR_GRAY).strength(0.4F));
        ashenFarmland = new AshenFarmlandBlock(BlockMc.soilSound(Mc.blockProperties("ashen_farmland"))
                .mapColor(MapColor.TERRACOTTA_GRAY).strength(0.6F).randomTicks()
                .isSuffocating((state, level, pos) -> true));
        witheredCrops = new WitheredCropsBlock(BlockMc.cropSound(BlockMc.breaksWhenPushed(Mc.noCollision(Mc.blockProperties("withered_crops"))))
                .mapColor(MapColor.COLOR_BROWN).instabreak());
        ashBricks = new Block(bricks("ash_bricks"));
        ashBrickStairs = new StairBlock(ashBricks.defaultBlockState(), bricks("ash_brick_stairs")) {
        };
        ashBrickSlab = new SlabBlock(bricks("ash_brick_slab"));
        ashBrickWall = new WallBlock(bricks("ash_brick_wall").forceSolidOn());
        chiseledAshBricks = new Block(bricks("chiseled_ash_bricks"));
        ashenPlaster = new Block(plaster("ashen_plaster"));
        TIMBER_FRAMES.replaceAll((name, none) -> new Block(plaster(name)));
        smokedGlass = new SmokedGlassBlock(glass("smoked_glass").isValidSpawn((state, level, pos, mob) -> false)
                .isRedstoneConductor(AshContent::never).isSuffocating(AshContent::never));
        smokedGlassPane = new IronBarsBlock(glass("smoked_glass_pane")) {
        };
        ashVane = new AshVaneBlock(BlockMc.copperSound(Mc.blockProperties("ash_vane"))
                .mapColor(MapColor.COLOR_ORANGE).requiresCorrectToolForDrops().strength(3.0F, 6.0F)
                .noOcclusion().forceSolidOn().randomTicks());

        registry.accept("ash_layer", ashLayer);
        registry.accept("ash_block", ashBlock);
        registry.accept("ashen_farmland", ashenFarmland);
        registry.accept("withered_crops", witheredCrops);
        registry.accept("ash_bricks", ashBricks);
        registry.accept("ash_brick_stairs", ashBrickStairs);
        registry.accept("ash_brick_slab", ashBrickSlab);
        registry.accept("ash_brick_wall", ashBrickWall);
        registry.accept("chiseled_ash_bricks", chiseledAshBricks);
        registry.accept("ashen_plaster", ashenPlaster);
        TIMBER_FRAMES.forEach(registry);
        registry.accept("smoked_glass", smokedGlass);
        registry.accept("smoked_glass_pane", smokedGlassPane);
        registry.accept("ash_vane", ashVane);
    }

    private static BlockBehaviour.Properties bricks(String name) {
        return Mc.blockProperties(name).mapColor(MapColor.COLOR_GRAY).requiresCorrectToolForDrops().strength(2.0F, 6.0F);
    }

    private static BlockBehaviour.Properties plaster(String name) {
        return BlockMc.plasterSound(Mc.blockProperties(name)).mapColor(MapColor.TERRACOTTA_WHITE).strength(0.75F);
    }

    private static BlockBehaviour.Properties glass(String name) {
        return BlockMc.glass(Mc.blockProperties(name)).mapColor(MapColor.COLOR_GRAY).strength(0.3F)
                .instrument(NoteBlockInstrument.HAT).noOcclusion();
    }

    private static boolean never(BlockState state, BlockGetter level, BlockPos pos) {
        return false;
    }

    public static void registerItems(BiConsumer<String, Item> registry) {
        ashPile = new Item(Mc.itemProperties("ash_pile"));
        potash = PotashMc.create(Mc.itemProperties("potash"));
        clothMask = Mc.createClothMask("cloth_mask");
        ashenCloak = Mc.createAshenCloak("ashen_cloak");
        registry.accept("ash_pile", ashPile);
        registry.accept("potash", potash);
        registry.accept("cloth_mask", clothMask);
        registry.accept("ashen_cloak", ashenCloak);
        blockItem(registry, "ash_layer", ashLayer);
        blockItem(registry, "ash_block", ashBlock);
        blockItem(registry, "ash_bricks", ashBricks);
        blockItem(registry, "ash_brick_stairs", ashBrickStairs);
        blockItem(registry, "ash_brick_slab", ashBrickSlab);
        blockItem(registry, "ash_brick_wall", ashBrickWall);
        blockItem(registry, "chiseled_ash_bricks", chiseledAshBricks);
        blockItem(registry, "ashen_plaster", ashenPlaster);
        TIMBER_FRAMES.forEach((name, block) -> blockItem(registry, name, block));
        blockItem(registry, "smoked_glass", smokedGlass);
        blockItem(registry, "smoked_glass_pane", smokedGlassPane);
        blockItem(registry, "ash_vane", ashVane);
    }

    private static void blockItem(BiConsumer<String, Item> registry, String name, Block block) {
        registry.accept(name, new BlockItem(block, Mc.blockItemProperties(name)));
    }

    public static void registerEffects(BiConsumer<String, MobEffect> registry) {
        ashLung = new MobEffect(MobEffectCategory.HARMFUL, 0x5B5450) {
        };
        registry.accept("ash_lung", ashLung);
    }

    public static void registerTabs(BiConsumer<String, CreativeModeTab> registry) {
        registry.accept("ashfalls", Ashfalls.platform().creativeTab()
                .title(Component.translatable("itemGroup.ashfalls"))
                .icon(() -> new ItemStack(ashPile))
                .displayItems((parameters, output) -> {
                    output.accept(ashPile);
                    output.accept(potash);
                    output.accept(ashLayer);
                    output.accept(ashBlock);
                    output.accept(ashBricks);
                    output.accept(ashBrickStairs);
                    output.accept(ashBrickSlab);
                    output.accept(ashBrickWall);
                    output.accept(chiseledAshBricks);
                    output.accept(ashenPlaster);
                    TIMBER_FRAMES.values().forEach(output::accept);
                    output.accept(smokedGlass);
                    output.accept(smokedGlassPane);
                    output.accept(ashVane);
                    output.accept(clothMask);
                    output.accept(ashenCloak);
                })
                .build());
    }
}
