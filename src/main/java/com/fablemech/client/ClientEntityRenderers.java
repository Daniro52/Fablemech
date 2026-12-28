package com.fablemech.client;

import com.fablemech.Fablemech;
import com.fablemech.registry.ModEntities;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client-side entity renderer registration (M9).
 */
@EventBusSubscriber(modid = Fablemech.MOD_ID, value = Dist.CLIENT)
public final class ClientEntityRenderers {
    private ClientEntityRenderers() {
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.GRAY_KING.get(), GrayKingRenderer::new);
        event.registerEntityRenderer(ModEntities.WILTED.get(), WiltedRenderer::new);
    }
}
