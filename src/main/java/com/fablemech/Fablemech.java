package com.fablemech;

import com.fablemech.config.FablemechConfig;
import com.fablemech.registry.ModBlocks;
import com.fablemech.registry.ModCreativeTabs;
import com.fablemech.registry.ModItems;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import org.slf4j.Logger;

/**
 * Fablemech — a fairytale techno-magic mod.
 * <p>
 * M0 skeleton: mod entry point, registries, config and data generation.
 */
@Mod(Fablemech.MOD_ID)
public final class Fablemech {
    public static final String MOD_ID = "fablemech";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Fablemech(IEventBus modEventBus, ModContainer modContainer) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);

        modContainer.registerConfig(ModConfig.Type.COMMON, FablemechConfig.SPEC, "fablemech-common.toml");

        LOGGER.info("Fablemech: winding up the gears and waking the petals...");
    }
}
