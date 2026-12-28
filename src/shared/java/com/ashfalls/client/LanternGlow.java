package com.ashfalls.client;

import com.ashfalls.AshConfig;
import com.ashfalls.AshContent;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The glow that lanterns and torches cast into ash fog. This class finds the lights around the player and
 * decides how each halo looks. Drawing them is up to each Minecraft version.
 */
public final class LanternGlow {
    public static final String SPRITE = "light_glow";
    /** Light value that keeps the halo bright at night, as the game packs it. */
    public static final int FULL_BRIGHT = 0xF000F0;

    /** The fog starts to glow when ash hides everything past the first distance, and glows fully at the second. */
    private static final float FAINT_VIEW = 180;
    private static final float FULL_VIEW = 45;
    /** Lights further away than this are not looked for. */
    private static final int REACH = 96;
    private static final int CHUNKS_PER_TICK = 2;
    private static final int MAX_LIGHTS = 512;
    private static final float FADE = 0.08F;
    private static final float SIGHT_FADE = 0.15F;
    /** How many ticks pass between checks whether something stands between a light and the camera. */
    private static final int SIGHT_TICKS = 4;
    /**
     * Halos are drawn this much closer to the camera and smaller to match. They look the same, but are not
     * cut off by the ground or the wall a light stands on.
     */
    private static final float CLOSER = 0.45F;
    /**
     * The game draws nothing fainter than a tenth, which would cut a faint halo down to a disc with a hard edge.
     * So the image holds the halo in stages, each {@code STEP} times as strong as the one before.
     */
    private static final int COLUMNS = 4;
    private static final int ROWS = 4;
    private static final float STEP = 0.75F;

    private static final int WARM = 0xFFA24A;
    private static final int SOUL = 0x5CCDDC;
    private static final int COPPER = 0x7BD98A;
    private static final int REDSTONE = 0xF2402A;

    private static final Map<BlockPos, Light> LIGHTS = new HashMap<>();
    private static ClientLevel level;
    private static Vec3 camera = Vec3.ZERO;
    private static int next;

    private LanternGlow() {
    }

    static void leave() {
        LIGHTS.clear();
        level = null;
    }

    static void tick(ClientLevel current, LocalPlayer player) {
        if (current != level) {
            leave();
            level = current;
        }
        float view = StormView.fogEnd(FAINT_VIEW, 1);
        if (strength(view) == 0) {
            LIGHTS.clear();
            return;
        }
        int reach = SectionPos.blockToSectionCoord(Math.min(REACH, (int) view)) + 1;
        next++;
        // Nearby chunks take turns more often, so a lantern lights up soon after it is placed.
        search(player, 1, next);
        for (int i = 0; i < CHUNKS_PER_TICK; i++) {
            search(player, reach, next * CHUNKS_PER_TICK + i);
        }
        for (Iterator<Map.Entry<BlockPos, Light>> all = LIGHTS.entrySet().iterator(); all.hasNext(); ) {
            Map.Entry<BlockPos, Light> entry = all.next();
            Light light = entry.getValue();
            light.before = light.now;
            light.sightBefore = light.sight;
            if (Math.floorMod(next + entry.getKey().hashCode(), SIGHT_TICKS) == 0) {
                light.inSight = isInSight(player, entry.getKey(), light, view);
            }
            light.sight = share(light.sight + (light.inSight ? SIGHT_FADE : -SIGHT_FADE));
            if (level.getBlockState(entry.getKey()) == light.state) {
                light.now = Math.min(1, light.now + FADE);
            } else {
                light.now -= FADE * 2;
                if (light.now <= 0) {
                    all.remove();
                }
            }
        }
    }

    private static boolean isInSight(LocalPlayer player, BlockPos pos, Light light, float view) {
        Vec3 at = new Vec3(light.x, light.y, light.z);
        if (camera.distanceToSqr(at) > view * view) {
            return false;
        }
        BlockHitResult hit = level.clip(new ClipContext(camera, at, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player));
        if (hit.getType() == HitResult.Type.MISS) {
            return true;
        }
        if (!hit.getBlockPos().equals(pos)) {
            return false;
        }
        if (light.solid) {
            // The light of the sky never gets into a solid block, so the side that faces the camera counts.
            float open = open(pos.relative(hit.getDirection()));
            if (open == 0) {
                return false;
            }
            light.open = open;
        }
        return true;
    }

    /** How open the sky is, 0 to 1. There is no ash to light up indoors, so the glow fades with the light of the sky. */
    private static float open(BlockPos pos) {
        return share((level.getBrightness(LightLayer.SKY, pos) - 3) / 8F);
    }

    /** Looks for lights in one of the chunks around the player. */
    private static void search(LocalPlayer player, int radius, int turn) {
        int width = radius * 2 + 1;
        int number = Math.floorMod(turn, width * width);
        int chunkX = SectionPos.blockToSectionCoord(player.getBlockX()) + number % width - radius;
        int chunkZ = SectionPos.blockToSectionCoord(player.getBlockZ()) + number / width - radius;
        LevelChunk chunk = level.getChunkSource().getChunk(chunkX, chunkZ, false);
        if (chunk == null) {
            return;
        }
        LevelChunkSection[] sections = chunk.getSections();
        for (int i = 0; i < sections.length; i++) {
            LevelChunkSection section = sections[i];
            int bottom = SectionPos.sectionToBlockCoord(level.getSectionYFromSectionIndex(i));
            if (Math.abs(bottom + 8 - player.getBlockY()) > REACH || section.hasOnlyAir() || !section.maybeHas(LanternGlow::glows)) {
                continue;
            }
            for (int index = 0; index < 4096; index++) {
                BlockState state = section.getBlockState(index & 15, index >> 8, index >> 4 & 15);
                if (glows(state)) {
                    found(new BlockPos(SectionPos.sectionToBlockCoord(chunkX) + (index & 15), bottom + (index >> 8),
                            SectionPos.sectionToBlockCoord(chunkZ) + (index >> 4 & 15)), state);
                }
            }
        }
    }

    private static boolean glows(BlockState state) {
        return state.getLightEmission() > 0 && (state.getBlock() instanceof LanternBlock || state.getBlock() instanceof TorchBlock
                || state.is(AshContent.GLOWS_IN_FOG));
    }

    private static void found(BlockPos pos, BlockState state) {
        float open = open(pos);
        Light light = LIGHTS.get(pos);
        if (light == null) {
            if (LIGHTS.size() >= MAX_LIGHTS || open == 0 && !Block.isShapeFullBlock(state.getShape(level, pos))) {
                return;
            }
            light = new Light();
            LIGHTS.put(pos, light);
        }
        if (light.state != state) {
            light.set(level, pos, state);
        }
        if (!light.solid) {
            light.open = open;
        }
    }

    /** How strongly fog of this thickness glows, 0 to 1. */
    private static float strength(float view) {
        return share((FAINT_VIEW - view) / (FAINT_VIEW - FULL_VIEW)) * AshConfig.GLOW.get().floatValue();
    }

    private static float share(float value) {
        return Math.max(0, Math.min(1, value));
    }

    /** Whether there is anything to draw this frame. */
    public static boolean isVisible() {
        return !LIGHTS.isEmpty() && StormView.inAir();
    }

    /** Hands every visible halo to {@code canvas}, given where the camera is. */
    public static void draw(double cameraX, double cameraY, double cameraZ, float partial, Canvas canvas) {
        if (!isVisible()) {
            return;
        }
        camera = new Vec3(cameraX, cameraY, cameraZ);
        float view = StormView.fogEnd(FAINT_VIEW, partial);
        float strength = strength(view);
        float time = level.getGameTime() % 24000 + partial;
        for (Light light : LIGHTS.values()) {
            float x = (float) (light.x - cameraX);
            float y = (float) (light.y - cameraY);
            float z = (float) (light.z - cameraZ);
            float distance = Mth.sqrt(x * x + y * y + z * z);
            float far = distance / view;
            // Right in front of the eyes, a halo would only wash out the screen.
            float near = share((distance - 0.75F) / 3);
            float flicker = 0.93F + 0.04F * Mth.sin(time * 0.31F + light.phase) + 0.03F * Mth.sin(time * 0.83F + light.phase * 2);
            float alpha = strength * light.power * light.open * near * share(1 - far * far) * flicker
                    * Mth.lerp(partial, light.before, light.now) * Mth.lerp(partial, light.sightBefore, light.sight);
            int stage = 0;
            while (alpha <= STEP && stage < COLUMNS * ROWS) {
                alpha /= STEP;
                stage++;
            }
            if (stage == COLUMNS * ROWS) {
                continue;
            }
            canvas.halo(x * CLOSER, y * CLOSER, z * CLOSER, light.size * (0.7F + 0.3F * strength) * CLOSER,
                    stage, light.red, light.green, light.blue, alpha);
        }
    }

    /** Left or right edge of a stage on the image, 0 to 1. */
    public static float u(int stage, boolean right) {
        return (stage % COLUMNS + (right ? 1 : 0)) / (float) COLUMNS;
    }

    /** Upper or lower edge of a stage on the image, 0 to 1. */
    public static float v(int stage, boolean top) {
        return (stage / COLUMNS + (top ? 0 : 1)) / (float) ROWS;
    }

    /**
     * Draws a square that faces the camera. The position is relative to the camera, {@code size} is half its width.
     * {@code stage} says which part of the image goes on it.
     */
    @FunctionalInterface
    public interface Canvas {
        void halo(float x, float y, float z, float size, int stage, float red, float green, float blue, float alpha);
    }

    private static final class Light {
        private BlockState state;
        private double x;
        private double y;
        private double z;
        private float size;
        private float power;
        private float red;
        private float green;
        private float blue;
        private float phase;
        private boolean solid;
        private float open;
        /** Fades in when the light is found and out when it is gone. */
        private float before;
        private float now;
        private boolean inSight;
        private float sightBefore;
        private float sight;

        void set(ClientLevel level, BlockPos pos, BlockState state) {
            this.state = state;
            VoxelShape shape = state.getShape(level, pos);
            AABB box = shape.isEmpty() ? new AABB(0, 0, 0, 1, 1, 1) : shape.bounds();
            x = pos.getX() + (box.minX + box.maxX) / 2;
            z = pos.getZ() + (box.minZ + box.maxZ) / 2;
            // Flames sit on top of a torch, but in the middle of a lantern.
            boolean enclosed = state.getBlock() instanceof LanternBlock || box.maxY == 1;
            y = pos.getY() + (enclosed ? (box.minY + box.maxY) / 2 : box.maxY);
            solid = Block.isShapeFullBlock(shape);
            float brightness = state.getLightEmission() / 15F;
            size = 1.2F + 2.4F * brightness;
            power = 0.4F + 0.6F * brightness;
            phase = Math.floorMod(pos.hashCode(), 628) / 100F;
            int color = color(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath());
            red = (color >> 16) / 255F;
            green = (color >> 8 & 255) / 255F;
            blue = (color & 255) / 255F;
        }

        /** Goes by name, so that lights from other mods get a fitting colour too. */
        private static int color(String name) {
            return name.contains("soul") ? SOUL : name.contains("copper") ? COPPER : name.contains("redstone") ? REDSTONE : WARM;
        }
    }
}
