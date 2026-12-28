package com.fablemech.datagen;

import com.fablemech.Fablemech;
import com.fablemech.block.GlowbloomBlock;
import com.fablemech.registry.ModBlocks;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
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
        // ---- Metals & ores ----
        simpleBlockWithItem(ModBlocks.BRASS_BLOCK.get(), cubeAll(ModBlocks.BRASS_BLOCK.get()));
        simpleBlockWithItem(ModBlocks.ZINC_ORE.get(), cubeAll(ModBlocks.ZINC_ORE.get()));
        simpleBlockWithItem(ModBlocks.DEEPSLATE_ZINC_ORE.get(), cubeAll(ModBlocks.DEEPSLATE_ZINC_ORE.get()));
        simpleBlockWithItem(ModBlocks.ZINC_BLOCK.get(), cubeAll(ModBlocks.ZINC_BLOCK.get()));
        simpleBlockWithItem(ModBlocks.RAW_ZINC_BLOCK.get(), cubeAll(ModBlocks.RAW_ZINC_BLOCK.get()));

        // ---- Starwood ----
        // Log: side texture + _top texture, horizontal variant, inventory model as the vertical block model
        RotatedPillarBlock log = (RotatedPillarBlock) ModBlocks.STARWOOD_LOG.get();
        logBlock(log);
        simpleBlockItem(log, models().getExistingFile(modLoc("block/starwood_log")));

        // Wood: bark on all six sides (same texture as the log side)
        RotatedPillarBlock wood = (RotatedPillarBlock) ModBlocks.STARWOOD_WOOD.get();
        axisBlock(wood, blockTexture(ModBlocks.STARWOOD_LOG.get()), blockTexture(ModBlocks.STARWOOD_LOG.get()));
        simpleBlockItem(wood, models().getExistingFile(modLoc("block/starwood_wood")));

        // Planks
        simpleBlockWithItem(ModBlocks.STARWOOD_PLANKS.get(), cubeAll(ModBlocks.STARWOOD_PLANKS.get()));

        // Leaves: alpha-cutout render type so the holes and glowing motes show properly
        ModelFile leavesModel = models().cubeAll("starwood_leaves", blockTexture(ModBlocks.STARWOOD_LEAVES.get()))
                .renderType("minecraft:cutout_mipped");
        simpleBlockWithItem(ModBlocks.STARWOOD_LEAVES.get(), leavesModel);

        // Sapling: cross model (item model is generated in ModItemModelProvider)
        ModelFile saplingModel = models().cross("starwood_sapling", blockTexture(ModBlocks.STARWOOD_SAPLING.get()))
                .renderType("minecraft:cutout");
        simpleBlock(ModBlocks.STARWOOD_SAPLING.get(), saplingModel);

        // ---- Glowbloom: four growth stages, each a cross model ----
        ModelFile[] stages = new ModelFile[GlowbloomBlock.MAX_AGE + 1];
        for (int age = 0; age <= GlowbloomBlock.MAX_AGE; age++) {
            stages[age] = models().cross("glowbloom_stage" + age, modLoc("block/glowbloom_stage" + age))
                    .renderType("minecraft:cutout");
        }
        getVariantBuilder(ModBlocks.GLOWBLOOM.get()).forAllStates(state ->
                ConfiguredModel.builder().modelFile(stages[state.getValue(GlowbloomBlock.AGE)]).build());

        // ---- Hum machines (M2) ----
        ModelFile handCrankModel = models().cubeBottomTop("hand_crank",
                modLoc("block/hand_crank_side"), modLoc("block/starwood_planks"), modLoc("block/hand_crank_top"));
        simpleBlockWithItem(ModBlocks.HAND_CRANK.get(), handCrankModel);

        ModelFile windmillModel = models().cubeBottomTop("windmill",
                modLoc("block/windmill_side"), modLoc("block/starwood_planks"), modLoc("block/windmill_top"));
        simpleBlockWithItem(ModBlocks.WINDMILL.get(), windmillModel);

        ModelFile flywheelModel = models().cubeColumn("flywheel",
                modLoc("block/flywheel_side"), modLoc("block/flywheel_top"));
        simpleBlockWithItem(ModBlocks.FLYWHEEL.get(), flywheelModel);

        // Copper vein uses a hand-written pipe-cross model (src/main/resources/assets/fablemech/models/block/copper_vein.json)
        simpleBlockWithItem(ModBlocks.COPPER_VEIN.get(), models().getExistingFile(modLoc("block/copper_vein")));
    }
}
