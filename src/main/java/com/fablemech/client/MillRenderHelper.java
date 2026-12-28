package com.fablemech.client;

import com.fablemech.Fablemech;
import com.fablemech.block.FacedMachineBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.AxisAngle4f;
import org.joml.Quaternionf;

/**
 * Shared geometry helpers for the animated Windmill and Tulip Mill rotors.
 * <p>
 * The quadrant boxes are authored in pixels relative to the rotor hub (x right, y up, z south);
 * the pose is translated to the hub on the block's front face, rotated to the block's FACING and
 * then spun around its Z axis. Rendering uses alpha-cutout entity render types so petal and leaf
 * silhouettes stay crisp.
 */
final class MillRenderHelper {
    static final ResourceLocation WINDMILL_BEAM = tex("windmill_beam");
    static final ResourceLocation WINDMILL_SAIL = tex("windmill_sail");
    static final ResourceLocation WINDMILL_HUB = tex("windmill_hub");
    static final ResourceLocation WINDMILL_BRASS = tex("windmill_brass");
    static final ResourceLocation TULIP_HUB = tex("tulip_mill_hub");
    static final ResourceLocation TULIP_PETAL = tex("tulip_mill_petal");
    static final ResourceLocation GLOW_BUD = tex("lightvine");

    private MillRenderHelper() {
    }

    private static ResourceLocation tex(String name) {
        return ResourceLocation.fromNamespaceAndPath(Fablemech.MOD_ID, "textures/block/" + name + ".png");
    }

    /**
     * Moves and rotates the pose to the rotor hub on the front (north model face) of a machine block.
     * After this call one unit equals one model pixel (1/16 block) relative to the hub.
     */
    static void setupRotorPose(PoseStack pose, BlockState state, float hubY, float hubZ, float spinDegrees) {
        Direction facing = state.hasProperty(FacedMachineBlock.FACING)
                ? state.getValue(FacedMachineBlock.FACING)
                : Direction.NORTH;
        int yRotation = switch (facing) {
            case EAST -> 90;
            case SOUTH -> 180;
            case WEST -> 270;
            default -> 0;
        };
        pose.pushPose();
        pose.translate(0.5, 0.0, 0.5);
        pose.mulPose(new Quaternionf(new AxisAngle4f((float) Math.toRadians(-yRotation), 0.0F, 1.0F, 0.0F)));
        pose.translate(0.0, hubY / 16.0, (hubZ - 8.0) / 16.0);
        pose.mulPose(new Quaternionf(new AxisAngle4f((float) Math.toRadians(spinDegrees), 0.0F, 0.0F, 1.0F)));
        pose.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
    }

    static void renderBox(PoseStack poseStack, MultiBufferSource buffer, ResourceLocation texture,
                          float x0, float y0, float z0, float x1, float y1, float z1, int light) {
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));
        PoseStack.Pose pose = poseStack.last();
        // south (+Z)
        face(vc, pose, x0, y1, z1, x1, y1, z1, x1, y0, z1, x0, y0, z1, 0, 0, 1, light);
        // north (-Z)
        face(vc, pose, x1, y1, z0, x0, y1, z0, x0, y0, z0, x1, y0, z0, 0, 0, -1, light);
        // east (+X)
        face(vc, pose, x1, y1, z1, x1, y1, z0, x1, y0, z0, x1, y0, z1, 1, 0, 0, light);
        // west (-X)
        face(vc, pose, x0, y1, z0, x0, y1, z1, x0, y0, z1, x0, y0, z0, -1, 0, 0, light);
        // up (+Y)
        face(vc, pose, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, 0, 1, 0, light);
        // down (-Y)
        face(vc, pose, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, 0, -1, 0, light);
    }

    /**
     * Two-sided flat card (north + south faces only). Used for alpha petals and sail cloth so the
     * thin box edges never show squeezed texture lines around the silhouette.
     */
    static void renderCard(PoseStack poseStack, MultiBufferSource buffer, ResourceLocation texture,
                           float x0, float y0, float z0, float x1, float y1, float z1, int light) {
        VertexConsumer vc = buffer.getBuffer(RenderType.entityCutoutNoCull(texture));
        PoseStack.Pose pose = poseStack.last();
        face(vc, pose, x1, y1, z0, x0, y1, z0, x0, y0, z0, x1, y0, z0, 0, 0, -1, light);
        face(vc, pose, x0, y1, z1, x1, y1, z1, x1, y0, z1, x0, y0, z1, 0, 0, 1, light);
    }

    private static void face(VertexConsumer vc, PoseStack.Pose pose,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz,
                             float nx, float ny, float nz, int light) {
        vertex(vc, pose, ax, ay, az, 0.0F, 0.0F, nx, ny, nz, light);
        vertex(vc, pose, bx, by, bz, 1.0F, 0.0F, nx, ny, nz, light);
        vertex(vc, pose, cx, cy, cz, 1.0F, 1.0F, nx, ny, nz, light);
        vertex(vc, pose, dx, dy, dz, 0.0F, 1.0F, nx, ny, nz, light);
    }

    private static void vertex(VertexConsumer vc, PoseStack.Pose pose, float x, float y, float z,
                               float u, float v, float nx, float ny, float nz, int light) {
        vc.addVertex(pose, x, y, z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
    }

    static void renderGlowBud(PoseStack poseStack, MultiBufferSource buffer, float halfSize, float zFront) {
        renderBox(poseStack, buffer, GLOW_BUD, -halfSize, -halfSize, zFront - 0.5F,
                halfSize, halfSize, zFront + 0.1F, LightTexture.FULL_BRIGHT);
    }

    /**
     * Light at the machine's own block position can be 0 because machines are opaque full blocks
     * (sky light does not enter their cell), which made the whole rotor render black. Sample the
     * cell itself plus the air cells around/above/in front of the rotor and take the brightest values.
     */
    static int sampleLight(Level level, BlockPos pos, BlockState state) {
        Direction facing = state.hasProperty(FacedMachineBlock.FACING)
                ? state.getValue(FacedMachineBlock.FACING)
                : Direction.NORTH;
        BlockPos front = pos.relative(facing);
        BlockPos[] samples = {pos, pos.above(), front, front.above(), pos.below()};
        int blockLight = 0;
        int skyLight = 0;
        for (BlockPos sample : samples) {
            blockLight = Math.max(blockLight, level.getBrightness(LightLayer.BLOCK, sample));
            skyLight = Math.max(skyLight, level.getBrightness(LightLayer.SKY, sample));
        }
        return LightTexture.pack(blockLight, skyLight);
    }
}
