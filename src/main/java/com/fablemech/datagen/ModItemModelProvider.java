package com.fablemech.datagen;

import com.fablemech.Fablemech;
import com.fablemech.registry.ModBlocks;
import com.fablemech.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * Item model generation for non-block items and plants.
 */
public final class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Fablemech.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        // Metals & ores
        basicItem(ModItems.BRASS_INGOT.get());
        basicItem(ModItems.BRASS_GEAR.get());
        basicItem(ModItems.RAW_ZINC.get());
        basicItem(ModItems.ZINC_INGOT.get());

        // Sapling: flat sprite from the block texture (like vanilla saplings)
        withExistingParent("starwood_sapling", mcLoc("item/generated"))
                .texture("layer0", modLoc("block/starwood_sapling"));

        // Glowbloom
        basicItem(ModItems.GLOWBLOOM_SEEDS.get());
        basicItem(ModItems.GLOWBLOOM_PETALS.get());

        // Radiance flowers & components (M3)
        basicItem(ModItems.AMETHYST_LENS.get());
        basicItem(ModItems.ASH_LILY_SEEDS.get());
        basicItem(ModItems.CHIMEBELL_SEEDS.get());

        // Turbine Tulip items (M4)
        basicItem(ModItems.TURBINE_BULB.get());
        basicItem(ModItems.TURBINE_TULIP.get());
        basicItem(ModItems.WILTED_TULIP.get());

        // Book, motifs, tales & story recipes (M7)
        basicItem(ModItems.BOOK_OF_WONDERS.get());
        basicItem(ModItems.MOTIF_SPROUT.get());
        basicItem(ModItems.MOTIF_HUM.get());
        basicItem(ModItems.MOTIF_GRAY.get());
        basicItem(ModItems.MOTIF_WIND.get());
        basicItem(ModItems.TALE_FIRST_SPROUT.get());
        basicItem(ModItems.TALE_GRAY_HAZE.get());
        basicItem(ModItems.TALE_WIND_TULIP.get());
        basicItem(ModItems.RADIANCE_CRYSTAL.get());
        basicItem(ModItems.PURIFYING_DUST.get());
        basicItem(ModItems.CRYSTAL_TULIP.get());

        // Living Tool & grafts (M8)
        basicItem(ModItems.LIVING_TOOL.get());
        basicItem(ModItems.GRAFT_LIGHT.get());
        basicItem(ModItems.MODULE_HASTE.get());

        // Forgotten Workshop arena & Gray King (M9)
        basicItem(ModItems.MOTIF_CROWN.get());
        basicItem(ModItems.CROWN_SEED.get());

        // Singing Forest decorations (M11): Moon Lily reuses its block sprite as the item icon
        withExistingParent("moon_lily", mcLoc("item/generated"))
                .texture("layer0", modLoc("block/moon_lily"));
        // Starwood door item icon
        withExistingParent("starwood_door", mcLoc("item/generated"))
                .texture("layer0", modLoc("item/starwood_door"));
    }
}
