package com.fablemech.client;

import com.fablemech.blockentity.TulipMillBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.Level;

/**
 * Renders the spinning T-2 "Tulip Pinwheel" rotor of the Tulip Mill: four glowing tulip petals
 * alternating with four green leaf blades around a brass hub with a Radiance bud. Spins while the
 * mill holds a fresh Turbine Tulip and stands still when empty or wilted.
 */
public class TulipMillRenderer implements BlockEntityRenderer<TulipMillBlockEntity> {
    private static final float HUB_Y = 12.2F;
    private static final float HUB_Z = 4.7F;

    public TulipMillRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(TulipMillBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource buffer,
                       int packedLight, int packedOverlay) {
        Level level = be.getLevel();
        if (level == null) {
            return;
        }
        float speed = be.hasFreshTulip() ? 2.2F : 0.0F;
        float spin = ((level.getGameTime() % 36000L) + partialTick) * speed % 360.0F;

        MillRenderHelper.setupRotorPose(poseStack, be.getBlockState(), HUB_Y, HUB_Z, spin);
        MillRenderHelper.renderBox(poseStack, buffer, MillRenderHelper.TULIP_HUB,
                -1.7F, -1.7F, -1.0F, 1.7F, 1.7F, 0.8F, packedLight);
        MillRenderHelper.renderGlowBud(poseStack, buffer, 0.72F, -1.05F);
        // Four large tulip petals as sails.
        for (int i = 0; i < 4; i++) {
            poseStack.pushPose();
            poseStack.mulPose(new org.joml.Quaternionf(
                    new org.joml.AxisAngle4f((float) Math.toRadians(22.5 + i * 90.0), 0.0F, 0.0F, 1.0F)));
            MillRenderHelper.renderBox(poseStack, buffer, MillRenderHelper.TULIP_PETAL,
                    -1.95F, 0.5F, -0.34F, 1.95F, 8.5F, 0.34F, packedLight);
            poseStack.popPose();
        }
        // Four green leaf blades between the petals.
        for (int i = 0; i < 4; i++) {
            poseStack.pushPose();
            poseStack.mulPose(new org.joml.Quaternionf(
                    new org.joml.AxisAngle4f((float) Math.toRadians(67.5 + i * 90.0), 0.0F, 0.0F, 1.0F)));
            MillRenderHelper.renderBox(poseStack, buffer, MillRenderHelper.TULIP_LEAF,
                    -1.2F, 0.6F, -0.29F, 1.2F, 6.6F, 0.29F, packedLight);
            poseStack.popPose();
        }
        poseStack.popPose();
    }
}
