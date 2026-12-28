package com.fablemech.client;

import com.fablemech.block.TulipMillBlock;
import com.fablemech.blockentity.TulipMillBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Renders the spinning T-2 "Tulip Pinwheel" rotor of the Tulip Mill: four crisp pink tulip petals
 * around a brass hub with a Radiance bud. The rotor always turns (slower while idle) and speeds up
 * while a fresh Turbine Tulip is in the mill; the working flag is synced via the blockstate.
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
        BlockState state = be.getBlockState();
        boolean working = state.hasProperty(TulipMillBlock.WORKING) && state.getValue(TulipMillBlock.WORKING);
        float speed = working ? 2.6F : 1.1F;
        float spin = ((level.getGameTime() % 36000L) + partialTick) * speed % 360.0F;
        int light = MillRenderHelper.sampleLight(level, be.getBlockPos(), state);

        MillRenderHelper.setupRotorPose(poseStack, state, HUB_Y, HUB_Z, spin);
        MillRenderHelper.renderBox(poseStack, buffer, MillRenderHelper.TULIP_HUB,
                -1.7F, -1.7F, -1.0F, 1.7F, 1.7F, 0.8F, light);
        MillRenderHelper.renderGlowBud(poseStack, buffer, 0.72F, -1.05F);
        // Four large crisp pink tulip petals as sails (no green leaf blades in the rotor).
        for (int i = 0; i < 4; i++) {
            poseStack.pushPose();
            poseStack.mulPose(new org.joml.Quaternionf(
                    new org.joml.AxisAngle4f((float) Math.toRadians(22.5 + i * 90.0), 0.0F, 0.0F, 1.0F)));
            MillRenderHelper.renderCard(poseStack, buffer, MillRenderHelper.TULIP_PETAL,
                    -2.8F, 0.5F, -0.34F, 2.8F, 9.3F, 0.34F, light);
            poseStack.popPose();
        }
        poseStack.popPose();
    }
}
