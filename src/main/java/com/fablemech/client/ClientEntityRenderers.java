package com.fablemech.client;

import com.fablemech.Fablemech;
import com.fablemech.registry.ModBlockEntities;
import com.fablemech.registry.ModEntities;
import com.fablemech.registry.ModMenus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/**
 * Client-side renderers and screens registration.
 */
@EventBusSubscriber(modid = Fablemech.MOD_ID, value = Dist.CLIENT)
public final class ClientEntityRenderers {
    private ClientEntityRenderers() {
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.GRAY_KING.get(), GrayKingRenderer::new);
        event.registerEntityRenderer(ModEntities.WILTED.get(), WiltedRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.LIGHTVINE.get(), LightvineRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.WINDMILL.get(), WindmillRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.TULIP_MILL.get(), TulipMillRenderer::new);
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.GNOME_FILTER.get(), GnomeFilterScreen::new);
        event.register(ModMenus.TULIP_MILL.get(), TulipMillScreen::new);
        event.register(ModMenus.GARDEN_AUTOMATON.get(), GardenAutomatonScreen::new);
        event.register(ModMenus.STORY_SPINNER.get(), StorySpinnerScreen::new);
        event.register(ModMenus.MACHINE_INFO.get(), MachineInfoScreen::new);
        event.register(ModMenus.ROOT_PIPE.get(), RootPipeScreen::new);
    }
}
