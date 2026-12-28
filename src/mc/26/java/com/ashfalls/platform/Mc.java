package com.ashfalls.platform;

import com.ashfalls.AshContent;
import com.ashfalls.Ashfalls;
import com.ashfalls.storm.Storm;
import com.mojang.serialization.Codec;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** Game calls that changed between Minecraft versions. This copy is for 26.1 and later. */
public final class Mc {
    /** The data fixer is never asked to change anything, but the game needs one to be named. */
    private static final SavedDataType<StormData> STORM_DATA = new SavedDataType<>(
            id("storm"), () -> new StormData(new Storm()), StormData.CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);
    private static final int MASK_DURABILITY = 110;
    private static final int CLOAK_DURABILITY = 160;

    private Mc() {
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Ashfalls.ID, path);
    }

    // --- world

    public static String dimensionId(Level level) {
        return level.dimension().identifier().toString();
    }

    public static String biomeId(Holder<Biome> biome) {
        return biome.unwrapKey().map(key -> key.identifier().toString()).orElse("");
    }

    public static boolean isInBiomeTag(Holder<Biome> biome, String tag) {
        Identifier id = Identifier.tryParse(tag);
        return id != null && biome.is(TagKey.create(Registries.BIOME, id));
    }

    public static long dayTime(ServerLevel level) {
        return level.getDefaultClockTime();
    }

    public static boolean weatherAdvances(ServerLevel level) {
        return level.getGameRules().get(GameRules.ADVANCE_WEATHER);
    }

    public static void stopRain(ServerLevel level, int ticks) {
        level.getServer().setWeatherParameters(ticks, 0, false, false);
    }

    public static Storm loadStorm(ServerLevel level) {
        return stormData(level).storm;
    }

    public static void saveStorm(ServerLevel level) {
        stormData(level).setDirty();
    }

    private static StormData stormData(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(STORM_DATA);
    }

    private static final class StormData extends SavedData {
        private static final Codec<StormData> CODEC = Codec.unboundedMap(Codec.STRING, Codec.LONG)
                .xmap(StormData::load, data -> data.storm.save());

        private final Storm storm;

        private StormData(Storm storm) {
            this.storm = storm;
        }

        private static StormData load(Map<String, Long> values) {
            return new StormData(Storm.load(values));
        }
    }

    // --- content

    public static BlockBehaviour.Properties blockProperties(String name) {
        return BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, id(name)));
    }

    public static BlockBehaviour.Properties noCollision(BlockBehaviour.Properties properties) {
        return properties.noCollision();
    }

    public static Item.Properties itemProperties(String name) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(name)));
    }

    public static Item.Properties blockItemProperties(String name) {
        return itemProperties(name).useBlockDescriptionPrefix();
    }

    public static Item createClothMask(String name) {
        return cloth(name, ArmorType.HELMET, 1, MASK_DURABILITY);
    }

    public static Item createAshenCloak(String name) {
        return cloth(name, ArmorType.CHESTPLATE, 2, CLOAK_DURABILITY);
    }

    private static Item cloth(String name, ArmorType type, int defense, int durability) {
        ArmorMaterial cloth = new ArmorMaterial(durability, Map.of(type, defense), 15, SoundEvents.ARMOR_EQUIP_LEATHER,
                0, 0, ItemTags.WOOL, ResourceKey.create(EquipmentAssets.ROOT_ID, id(name)));
        return new Item(itemProperties(name).humanoidArmor(cloth, type).durability(durability));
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
        Identifier id = id("deep_ash");
        if (speed == null || speed.hasModifier(id) == slowed) {
            return;
        }
        if (slowed) {
            speed.addTransientModifier(new AttributeModifier(id, -0.15, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        } else {
            speed.removeModifier(id);
        }
    }

    /** Who may use the command. From 26.4 on the game only accepts its own permission checks here, not a lambda. */
    public static Predicate<CommandSourceStack> gameMasters() {
        return Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER));
    }
}
