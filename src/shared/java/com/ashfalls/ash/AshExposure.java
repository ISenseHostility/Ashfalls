package com.ashfalls.ash;

import com.ashfalls.AshConfig;
import com.ashfalls.AshContent;
import com.ashfalls.block.AshLayerBlock;
import com.ashfalls.platform.Mc;
import com.ashfalls.storm.AshPlaces;
import com.ashfalls.storm.Storm;
import com.ashfalls.storm.StormLevel;
import com.ashfalls.storm.StormTier;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;

/** What ash does to players: Ash Lung, mask wear, slow going in deep ash and hiding under a cloak. */
public final class AshExposure {
    private static final int SLOWING_LAYERS = 3;
    /** The mask loses one point of durability this often while it filters ash. */
    private static final int MASK_WEAR_TICKS = 200;
    /** Vanilla sprinting costs about 0.028 exhaustion per tick. This adds half of that again. */
    private static final float SPRINT_EXHAUSTION = 0.014F;
    /** Share of natural healing that is left with Ash Lung. */
    public static final float HEALING = 0.5F;

    private static final Map<ServerPlayer, Integer> BREATHED = new WeakHashMap<>();

    private AshExposure() {
    }

    public static void tick(ServerLevel level, Storm storm, ServerPlayer player, boolean inAsh) {
        Mc.setAshSlowed(player, AshConfig.SLOWDOWN.get() && isWadingThroughAsh(level, player));
        tickLungs(level, storm, player, inAsh);
        if (player.isSprinting() && Mc.hasAshLung(player)) {
            player.causeFoodExhaustion(SPRINT_EXHAUSTION);
        }
    }

    private static void tickLungs(ServerLevel level, Storm storm, ServerPlayer player, boolean inAsh) {
        int limit = AshConfig.ASH_LUNG_SECONDS.get() * 20;
        boolean sick = Mc.hasAshLung(player);
        int breathed = BREATHED.getOrDefault(player, 0);
        if (sick && breathed == 0) {
            // The player logged back in while sick.
            breathed = limit;
        } else if (!sick && breathed >= limit) {
            // Milk cured it.
            breathed = 0;
        }

        boolean exposed = inAsh && isExposed(level, storm, player);
        if (exposed) {
            ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
            if (head.is(AshContent.ASH_MASKS)) {
                if (player.tickCount % MASK_WEAR_TICKS == 0) {
                    Mc.wearOutMask(player, head);
                }
                exposed = false;
            }
        }
        breathed = exposed ? Math.min(limit, breathed + 1) : Math.max(0, breathed - 2);

        if (breathed >= limit && !sick) {
            Mc.setAshLung(player, true);
        } else if (breathed == 0 && sick) {
            Mc.setAshLung(player, false);
        }
        if (breathed == 0) {
            BREATHED.remove(player);
        } else {
            BREATHED.put(player, breathed);
        }
    }

    private static boolean isExposed(ServerLevel level, Storm storm, ServerPlayer player) {
        return AshConfig.ASH_LUNG.get()
                && storm.isActive()
                && storm.tier() != StormTier.LIGHT
                && player.isAlive() && !player.isCreative() && !player.isSpectator()
                && AshPlaces.isOpen(level, BlockPos.containing(player.getEyePosition()));
    }

    /** Whether an Ashen Cloak hides this wearer right now. Sky light tells a porch or a tree from a cave. */
    public static boolean isCloaked(LivingEntity wearer) {
        return wearer.level() instanceof ServerLevel level
                && wearer.getItemBySlot(EquipmentSlot.CHEST).is(AshContent.ashenCloak)
                && StormLevel.get(level).isActive()
                && AshPlaces.allows(level, wearer.blockPosition())
                && level.getBrightness(LightLayer.SKY, wearer.blockPosition()) > 0;
    }

    private static boolean isWadingThroughAsh(ServerLevel level, ServerPlayer player) {
        if (player.getAbilities().flying || player.isSpectator() || player.isPassenger()) {
            return false;
        }
        BlockPos feet = player.blockPosition();
        BlockState at = level.getBlockState(feet);
        if (at.is(AshContent.ashLayer)) {
            return at.getValue(AshLayerBlock.LAYERS) >= SLOWING_LAYERS;
        }
        return at.isAir() && AshFall.isNaturalAsh(level.getBlockState(feet.below()));
    }
}
