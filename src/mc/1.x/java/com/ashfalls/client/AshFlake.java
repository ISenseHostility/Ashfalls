package com.ashfalls.client;

import com.ashfalls.platform.Mc;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;

/** A flake of ash carried by the wind. */
class AshFlake extends TextureSheetParticle {
    private static final int SPRITES = 4;
    private static final int FADE_TICKS = 8;

    private final double windX;
    private final double windZ;
    private final float spin;
    private final float sway;

    AshFlake(ClientLevel level, double x, double y, double z, double windX, double windZ) {
        super(level, x, y, z);
        this.windX = windX;
        this.windZ = windZ;
        TextureAtlas atlas = (TextureAtlas) Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_PARTICLES);
        setSprite(atlas.getSprite(Mc.id("ash_flake_" + random.nextInt(SPRITES))));
        hasPhysics = false;
        lifetime = 50 + random.nextInt(40);
        quadSize = 0.05F + random.nextFloat() * 0.08F;
        float shade = 0.3F + random.nextFloat() * 0.5F;
        setColor(shade, shade * 0.97F, shade * 0.94F);
        roll = oRoll = random.nextFloat() * Mth.TWO_PI;
        spin = (random.nextFloat() - 0.5F) * 0.15F;
        sway = random.nextFloat() * Mth.TWO_PI;
        alpha = 0;
        yd = -0.03 - random.nextDouble() * 0.04;
    }

    @Override
    public void tick() {
        xo = this.x;
        yo = this.y;
        zo = this.z;
        oRoll = roll;
        if (age++ >= lifetime || this.y < level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(this.x), Mth.floor(this.z))) {
            remove();
            return;
        }
        alpha = Math.min(1, Math.min(age, lifetime - age) / (float) FADE_TICKS);
        roll += spin;
        double drift = Mth.sin(age * 0.12F + sway) * 0.012;
        move(windX + drift, yd, windZ - drift);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
