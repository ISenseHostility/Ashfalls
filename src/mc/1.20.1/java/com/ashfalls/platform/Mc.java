package com.ashfalls.platform;

import com.ashfalls.AshContent;
import com.ashfalls.Ashfalls;
import com.ashfalls.storm.Storm;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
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

/** Game calls that changed between Minecraft versions. This copy is for 1.20.1. */
public final class Mc {
    private static final String STORM_FILE = "ashfalls_storm";
    private static final AttributeModifier ASH_SLOWDOWN = new AttributeModifier(
            UUID.fromString("6d1f0c1e-52a4-4f0e-9d7a-0a5f3c1f7b42"), "Deep ash", -0.15, AttributeModifier.Operation.MULTIPLY_TOTAL);

    private Mc() {
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(Ashfalls.ID, path);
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
        return level.getDataStorage().computeIfAbsent(StormData::load, () -> new StormData(new Storm()), STORM_FILE);
    }

    private static final class StormData extends SavedData {
        private final Storm storm;

        private StormData(Storm storm) {
            this.storm = storm;
        }

        private static StormData load(CompoundTag tag) {
            Map<String, Long> values = new LinkedHashMap<>();
            for (String key : tag.getAllKeys()) {
                values.put(key, tag.getLong(key));
            }
            return new StormData(Storm.load(values));
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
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
        return new ArmorItem(new Cloth(name, 110, 1), ArmorItem.Type.HELMET, itemProperties(name));
    }

    public static Item createAshenCloak(String name) {
        return new ArmorItem(new Cloth(name, 160, 2), ArmorItem.Type.CHESTPLATE, itemProperties(name));
    }

    /** Each piece is its own material, because their looks and strength have nothing in common. */
    private record Cloth(String name, int durability, int defense) implements ArmorMaterial {
        @Override
        public int getDurabilityForType(ArmorItem.Type type) {
            return durability;
        }

        @Override
        public int getDefenseForType(ArmorItem.Type type) {
            return defense;
        }

        @Override
        public int getEnchantmentValue() {
            return 15;
        }

        @Override
        public SoundEvent getEquipSound() {
            return SoundEvents.ARMOR_EQUIP_LEATHER;
        }

        @Override
        public Ingredient getRepairIngredient() {
            return Ingredient.of(ItemTags.WOOL);
        }

        /** Fabric always looks for armor textures in the minecraft namespace here, so the name carries the mod id. */
        @Override
        public String getName() {
            return "ashfalls_" + name;
        }

        @Override
        public float getToughness() {
            return 0;
        }

        @Override
        public float getKnockbackResistance() {
            return 0;
        }
    }

    // --- players

    public static void wearOutMask(ServerPlayer player, ItemStack mask) {
        mask.hurtAndBreak(1, player, wearer -> wearer.broadcastBreakEvent(EquipmentSlot.HEAD));
    }

    public static boolean hasAshLung(Player player) {
        return player.hasEffect(AshContent.ashLung);
    }

    public static void setAshLung(ServerPlayer player, boolean sick) {
        if (sick) {
            player.addEffect(new MobEffectInstance(AshContent.ashLung, MobEffectInstance.INFINITE_DURATION, 0, false, false, true));
        } else {
            player.removeEffect(AshContent.ashLung);
        }
    }

    public static void setAshSlowed(ServerPlayer player, boolean slowed) {
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null || speed.hasModifier(ASH_SLOWDOWN) == slowed) {
            return;
        }
        if (slowed) {
            speed.addTransientModifier(ASH_SLOWDOWN);
        } else {
            speed.removeModifier(ASH_SLOWDOWN.getId());
        }
    }

    /** Who may use the command: operators and worlds with cheats. */
    public static Predicate<CommandSourceStack> gameMasters() {
        return source -> source.hasPermission(2);
    }
}
