package com.ashfalls.platform;

import com.ashfalls.AshContent;
import com.ashfalls.Ashfalls;
import com.ashfalls.storm.Storm;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.saveddata.SavedData;

/** Game calls that changed between Minecraft versions. This copy is for 1.21.1. */
public final class Mc {
    private static final String STORM_FILE = "ashfalls_storm";
    /** The data fixer is never asked to change anything, but the game needs one to be named. */
    private static final SavedData.Factory<StormData> STORM_DATA = new SavedData.Factory<>(
            () -> new StormData(new Storm()), StormData::load, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);
    private static final int MASK_DURABILITY = 110;
    private static final int CLOAK_DURABILITY = 160;

    private Mc() {
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Ashfalls.ID, path);
    }

    // --- world

    public static String dimensionId(Level level) {
        return level.dimension().location().toString();
    }

    public static String biomeId(Holder<Biome> biome) {
        return biome.unwrapKey().map(key -> key.location().toString()).orElse("");
    }

    public static boolean isInBiomeTag(Holder<Biome> biome, String tag) {
        ResourceLocation id = ResourceLocation.tryParse(tag);
        return id != null && biome.is(TagKey.create(Registries.BIOME, id));
    }

    public static long dayTime(ServerLevel level) {
        return level.getDayTime();
    }

    public static boolean weatherAdvances(ServerLevel level) {
        return level.getGameRules().getBoolean(GameRules.RULE_WEATHER_CYCLE);
    }

    public static void stopRain(ServerLevel level, int ticks) {
        level.setWeatherParameters(ticks, 0, false, false);
    }

    public static Storm loadStorm(ServerLevel level) {
        return stormData(level).storm;
    }

    public static void saveStorm(ServerLevel level) {
        stormData(level).setDirty();
    }

    private static StormData stormData(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(STORM_DATA, STORM_FILE);
    }

    private static final class StormData extends SavedData {
        private final Storm storm;

        private StormData(Storm storm) {
            this.storm = storm;
        }

        private static StormData load(CompoundTag tag, HolderLookup.Provider registries) {
            Map<String, Long> values = new LinkedHashMap<>();
            for (String key : tag.getAllKeys()) {
                values.put(key, tag.getLong(key));
            }
            return new StormData(Storm.load(values));
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            storm.save().forEach(tag::putLong);
            return tag;
        }
    }

    // --- content

    public static BlockBehaviour.Properties blockProperties(String name) {
        return BlockBehaviour.Properties.of();
    }

    public static BlockBehaviour.Properties noCollision(BlockBehaviour.Properties properties) {
        return properties.noCollission();
    }

    public static Item.Properties itemProperties(String name) {
        return new Item.Properties();
    }

    public static Item.Properties blockItemProperties(String name) {
        return new Item.Properties();
    }

    public static Item createClothMask(String name) {
        return cloth(name, ArmorItem.Type.HELMET, 1, MASK_DURABILITY);
    }

    public static Item createAshenCloak(String name) {
        return cloth(name, ArmorItem.Type.CHESTPLATE, 2, CLOAK_DURABILITY);
    }

    private static Item cloth(String name, ArmorItem.Type type, int defense, int durability) {
        ArmorMaterial cloth = new ArmorMaterial(Map.of(type, defense), 15, SoundEvents.ARMOR_EQUIP_LEATHER,
                () -> Ingredient.of(ItemTags.WOOL), List.of(new ArmorMaterial.Layer(id(name))), 0, 0);
        return new ArmorItem(Holder.direct(cloth), type, itemProperties(name).durability(durability));
    }

    // --- players

    public static void wearOutMask(ServerPlayer player, ItemStack mask) {
        mask.hurtAndBreak(1, player, EquipmentSlot.HEAD);
    }

    private static Holder<MobEffect> ashLung() {
        return BuiltInRegistries.MOB_EFFECT.wrapAsHolder(AshContent.ashLung);
    }

    public static boolean hasAshLung(Player player) {
        return player.hasEffect(ashLung());
    }

    public static void setAshLung(ServerPlayer player, boolean sick) {
        if (sick) {
            player.addEffect(new MobEffectInstance(ashLung(), MobEffectInstance.INFINITE_DURATION, 0, false, false, true));
        } else {
            player.removeEffect(ashLung());
        }
    }

    public static void setAshSlowed(ServerPlayer player, boolean slowed) {
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        ResourceLocation id = id("deep_ash");
        if (speed == null || speed.hasModifier(id) == slowed) {
            return;
        }
        if (slowed) {
            speed.addTransientModifier(new AttributeModifier(id, -0.15, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        } else {
            speed.removeModifier(id);
        }
    }

    /** Who may use the command: operators and worlds with cheats. */
    public static Predicate<CommandSourceStack> gameMasters() {
        return source -> source.hasPermission(2);
    }
}
