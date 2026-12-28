package com.ashfalls.platform;

import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;

/** Makes Potash work like bone meal, also in dispensers. This copy is for 26.4.1. */
public final class PotashMc {
    private PotashMc() {
    }

    public static Item create(Item.Properties properties) {
        return new BoneMealItem(properties.dispensed(DispenseBehaviorIds.BONE_MEAL));
    }
}
