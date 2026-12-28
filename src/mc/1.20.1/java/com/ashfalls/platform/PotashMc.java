package com.ashfalls.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;

/** Makes Potash work like bone meal, also in dispensers. This copy is for 1.20.1. */
public final class PotashMc {
    private PotashMc() {
    }

    public static Item create(Item.Properties properties) {
        Item potash = new BoneMealItem(properties);
        DispenserBlock.registerBehavior(potash, new OptionalDispenseItemBehavior() {
            @Override
            protected ItemStack execute(BlockSource source, ItemStack stack) {
                ServerLevel level = source.getLevel();
                BlockPos pos = source.getPos().relative(source.getBlockState().getValue(DispenserBlock.FACING));
                setSuccess(BoneMealItem.growCrop(stack, level, pos) || BoneMealItem.growWaterPlant(stack, level, pos, null));
                if (isSuccess()) {
                    level.levelEvent(1505, pos, 0);
                }
                return stack;
            }
        });
        return potash;
    }
}
