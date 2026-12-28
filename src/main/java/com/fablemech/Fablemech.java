package com.fablemech;

import com.fablemech.config.FablemechConfig;
import com.fablemech.registry.ModBlockEntities;
import com.fablemech.registry.ModBlocks;
import com.fablemech.registry.ModCreativeTabs;
import com.fablemech.registry.ModEntities;
import com.fablemech.registry.ModFeatures;
import com.fablemech.registry.ModItems;
import com.fablemech.registry.ModMenus;
import com.fablemech.registry.ModRecipes;
import com.fablemech.worldgen.SingingForestRegion;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;
import terrablender.api.Regions;

/**
 * Fablemech — a fairytale techno-magic mod.
 * <p>
 * M2: the first Hum network — Hand Crank, Windmill, Flywheel and Copper Vein.
 */
@Mod(Fablemech.MOD_ID)
public final class Fablemech {
    public static final String MOD_ID = "fablemech";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Fablemech(IEventBus modEventBus, ModContainer modContainer) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        ModRecipes.RECIPE_SERIALIZERS.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        ModFeatures.FEATURES.register(modEventBus);
        ModMenus.MENUS.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.COMMON, FablemechConfig.SPEC, "fablemech-common.toml");

        modEventBus.addListener(this::commonSetup);

        LOGGER.info("Fablemech: winding up the gears and waking the petals...");
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        // Register the TerraBlender region after all mod constructors have run (TerraBlender config lives there).
        event.enqueueWork(() -> Regions.register(new SingingForestRegion()));
    }
}
