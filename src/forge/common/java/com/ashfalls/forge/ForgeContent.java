package com.ashfalls.forge;

import com.ashfalls.AshContent;
import com.ashfalls.platform.Mc;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraftforge.registries.RegisterEvent;

/** Adds the mod's content when Forge opens each registry. */
final class ForgeContent {
    private ForgeContent() {
    }

    static void register(RegisterEvent event) {
        fill(event, Registries.BLOCK, AshContent::registerBlocks);
        fill(event, Registries.ITEM, AshContent::registerItems);
        fill(event, Registries.MOB_EFFECT, AshContent::registerEffects);
        fill(event, Registries.CREATIVE_MODE_TAB, AshContent::registerTabs);
    }

    private static <T> void fill(RegisterEvent event, ResourceKey<Registry<T>> registry, Consumer<BiConsumer<String, T>> content) {
        event.register(registry, helper -> content.accept((name, entry) -> helper.register(Mc.id(name), entry)));
    }
}
