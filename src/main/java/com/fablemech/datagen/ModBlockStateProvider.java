package com.fablemech.datagen;

import com.fablemech.Fablemech;
import com.fablemech.registry.ModBlocks;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * Blockstate and block model generation.
 */
public final class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, Fablemech.MOD_ID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        // cube_all blockstate + block model + matching block item model
        simpleBlockWithItem(ModBlocks.BRASS_BLOCK.get(), cubeAll(ModBlocks.BRASS_BLOCK.get()));
    }
}
