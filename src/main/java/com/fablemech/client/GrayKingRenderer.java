package com.fablemech.client;

import com.fablemech.entity.GrayKingEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Placeholder renderer for the Gray King: a scaled-up humanoid using the vanilla zombie layer and
 * texture until the art pass. The boss bar and ash particles give him his own presence.
 */
public class GrayKingRenderer extends MobRenderer<GrayKingEntity, HumanoidModel<GrayKingEntity>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/zombie/zombie.png");

    public GrayKingRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.ZOMBIE)), 0.7F);
    }

    @Override
    protected void scale(GrayKingEntity entity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(1.35F, 1.35F, 1.35F);
    }

    @Override
    public ResourceLocation getTextureLocation(GrayKingEntity entity) {
        return TEXTURE;
    }
}
