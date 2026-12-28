package com.fablemech.client;

import com.fablemech.entity.WiltedEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/**
 * Placeholder renderer for Wilted husks (vanilla humanoid layer/texture until the art pass).
 */
public class WiltedRenderer extends MobRenderer<WiltedEntity, HumanoidModel<WiltedEntity>> {
    private static final ResourceLocation TEXTURE = ResourceLocation.withDefaultNamespace("textures/entity/zombie/zombie.png");

    public WiltedRenderer(EntityRendererProvider.Context context) {
        super(context, new HumanoidModel<>(context.bakeLayer(ModelLayers.ZOMBIE)), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(WiltedEntity entity) {
        return TEXTURE;
    }
}
