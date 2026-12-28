package com.ashfalls.platform;

import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;

/** Makes Potash work like bone meal, also in dispensers. This copy is for 1.21.1 to 26.3. */
public final class PotashMc {
    private PotashMc() {
    }

    public static Item create(Item.Properties properties) {
        Item potash = new BoneMealItem(properties);
        DispenserBlock.registerBehavior(potash,
                (source, stack) -> DispenserBlock.DISPENSER_REGISTRY.get(Items.BONE_MEAL).dispense(source, stack));
        return potash;
    }
}
