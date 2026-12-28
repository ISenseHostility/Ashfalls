package com.ashfalls.client;

import com.ashfalls.platform.Mc;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Draws the halos from {@link LanternGlow}. */
public final class GlowRenderer {
    private GlowRenderer() {
    }

    public static void draw(LightTexture light, double cameraX, double cameraY, double cameraZ, float partial) {
        if (!LanternGlow.isVisible()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        TextureAtlas atlas = (TextureAtlas) minecraft.getTextureManager().getTexture(TextureAtlas.LOCATION_PARTICLES);
        TextureAtlasSprite sprite = atlas.getSprite(Mc.id(LanternGlow.SPRITE));
        Quaternionf rotation = minecraft.gameRenderer.getMainCamera().rotation();
        light.turnOnLightLayer();
        RenderSystem.enableDepthTest();
        // Fancy transparency sorts by depth. Otherwise halos must not hide what is behind them.
        RenderSystem.depthMask(Minecraft.useShaderTransparency());
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::getParticleShader);
        RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_PARTICLES);
        Vector3f corner = new Vector3f();
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
        LanternGlow.draw(cameraX, cameraY, cameraZ, partial, (x, y, z, size, stage, red, green, blue, alpha) -> {
            for (int i = 0; i < 4; i++) {
                boolean right = i < 2;
                boolean top = i == 1 || i == 2;
                corner.set(right ? size : -size, top ? size : -size, 0).rotate(rotation);
                float u = Mth.lerp(LanternGlow.u(stage, right), sprite.getU0(), sprite.getU1());
                float v = Mth.lerp(LanternGlow.v(stage, top), sprite.getV0(), sprite.getV1());
                buffer.addVertex(x + corner.x, y + corner.y, z + corner.z)
                        .setUv(u, v).setColor(red, green, blue, alpha).setLight(LanternGlow.FULL_BRIGHT);
            }
        });
        MeshData mesh = buffer.build();
        if (mesh != null) {
            BufferUploader.drawWithShader(mesh);
        }
        RenderSystem.disableBlend();
        light.turnOffLightLayer();
    }
}
