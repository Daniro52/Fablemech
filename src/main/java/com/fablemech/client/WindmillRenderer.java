package com.fablemech.client;

import com.fablemech.blockentity.WindmillBlockEntity;
import com.fablemech.config.FablemechConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.Level;

/**
 * Renders the spinning B-1 "Classic Sails" rotor of the Windmill: four starwood spars with
 * cream-and-brass star sails around a glowing brass hub. Faster under open sky and at high altitude.
 */
public class WindmillRenderer implements BlockEntityRenderer<WindmillBlockEntity> {
    private static final float HUB_Y = 12.8F;
    private static final float HUB_Z = 4.7F;

    public WindmillRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(WindmillBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        Level level = be.getLevel();
        if (level == null) {
            return;
        }
        float speed;
        if (level.canSeeSky(be.getBlockPos().above())) {
            speed = be.getBlockPos().getY() > FablemechConfig.WINDMILL_HIGH_ALTITUDE_Y.get() ? 2.6F : 1.3F;
        } else {
            speed = 0.25F;
        }
        float spin = ((level.getGameTime() % 36000L) + partialTick) * speed % 360.0F;
        int light = MillRenderHelper.sampleLight(level, be.getBlockPos(), be.getBlockState());

        MillRenderHelper.setupRotorPose(poseStack, be.getBlockState(), HUB_Y, HUB_Z, spin);
        // Brass hub and its glowing Radiance bud.
        MillRenderHelper.renderBox(poseStack, buffer, MillRenderHelper.WINDMILL_HUB,
                -1.6F, -1.6F, -1.0F, 1.6F, 1.6F, 0.8F, light);
        MillRenderHelper.renderGlowBud(poseStack, buffer, 0.62F, -1.05F);
        // Four classic sails, offset 22.5 degrees so the rotor sits in an X.
        for (int i = 0; i < 4; i++) {
            poseStack.pushPose();
            poseStack.mulPose(new org.joml.Quaternionf(
                    new org.joml.AxisAngle4f((float) Math.toRadians(22.5 + i * 90.0), 0.0F, 0.0F, 1.0F)));
            // Starwood spar and brass tip.
            MillRenderHelper.renderBox(poseStack, buffer, MillRenderHelper.WINDMILL_BEAM,
                    -0.55F, 0.7F, -0.42F, 0.55F, 9.3F, 0.42F, light);
            MillRenderHelper.renderBox(poseStack, buffer, MillRenderHelper.WINDMILL_BRASS,
                    -0.72F, 9.1F, -0.55F, 0.72F, 9.9F, 0.55F, light);
            // Cream sail cloth with the teal star motif.
            MillRenderHelper.renderCard(poseStack, buffer, MillRenderHelper.WINDMILL_SAIL,
                    0.55F, 1.9F, -0.28F, 4.35F, 8.7F, 0.28F, light);
            poseStack.popPose();
        }
        poseStack.popPose();
    }
}
