package com.fablemech.datagen;

import com.fablemech.Fablemech;
import com.fablemech.block.AshLilyBlock;
import com.fablemech.block.ChimebellBlock;
import com.fablemech.block.FableFlowerBlock;
import com.fablemech.block.FireflyLanternBlock;
import com.fablemech.block.GlowbloomBlock;
import com.fablemech.block.HeartFlowerBlock;
import com.fablemech.block.TurbineTulipBlock;
import com.fablemech.registry.ModBlocks;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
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
        ModelFile amberLeavesModel = models().cubeAll("amber_leaves", blockTexture(ModBlocks.AMBER_LEAVES.get()))
                .renderType("minecraft:cutout_mipped");
        simpleBlockWithItem(ModBlocks.AMBER_LEAVES.get(), amberLeavesModel);
        ModelFile emberLeavesModel = models().cubeAll("ember_leaves", blockTexture(ModBlocks.EMBER_LEAVES.get()))
                .renderType("minecraft:cutout_mipped");
        simpleBlockWithItem(ModBlocks.EMBER_LEAVES.get(), emberLeavesModel);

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
        // Style A block models and facing blockstates are hand-written in src/main/resources
        // (each machine has a unique front panel; Windmill/Tulip Mill use a BER-animated rotor).
        simpleBlockItem(ModBlocks.HAND_CRANK.get(), models().getExistingFile(modLoc("block/hand_crank")));
        simpleBlockItem(ModBlocks.WINDMILL.get(), models().getExistingFile(modLoc("block/windmill_inventory")));
        simpleBlockItem(ModBlocks.FLYWHEEL.get(), models().getExistingFile(modLoc("block/flywheel")));

        // Copper vein: 6-side multipart blockstate + hub/arm models are hand-written (M12)
        simpleBlockItem(ModBlocks.COPPER_VEIN.get(), models().getExistingFile(modLoc("block/copper_vein_inventory")));

        // ---- Radiance machines & flowers (M3) ----
        simpleBlockItem(ModBlocks.RESONATOR.get(), models().getExistingFile(modLoc("block/resonator")));
        simpleBlockItem(ModBlocks.GLIMMER_POD.get(), models().getExistingFile(modLoc("block/glimmer_pod")));

        // Lightvine anchor uses a hand-written small anchor model (M12); links are drawn by LightvineRenderer
        simpleBlockWithItem(ModBlocks.LIGHTVINE.get(), models().getExistingFile(modLoc("block/lightvine")));

        ModelFile lanternLit = models().cubeBottomTop("firefly_lantern_lit",
                modLoc("block/firefly_lantern_side_lit"), modLoc("block/starwood_planks"), modLoc("block/firefly_lantern_top_lit"));
        ModelFile lanternUnlit = models().cubeBottomTop("firefly_lantern_unlit",
                modLoc("block/firefly_lantern_side_unlit"), modLoc("block/starwood_planks"), modLoc("block/firefly_lantern_top_unlit"));
        getVariantBuilder(ModBlocks.FIREFLY_LANTERN.get()).forAllStates(state ->
                ConfiguredModel.builder().modelFile(state.getValue(FireflyLanternBlock.LIT) ? lanternLit : lanternUnlit).build());
        simpleBlockItem(ModBlocks.FIREFLY_LANTERN.get(), lanternUnlit);

        ModelFile[] ashLilyStages = new ModelFile[FableFlowerBlock.MAX_AGE + 1];
        ModelFile[] chimebellStages = new ModelFile[FableFlowerBlock.MAX_AGE + 1];
        for (int age = 0; age <= FableFlowerBlock.MAX_AGE; age++) {
            ashLilyStages[age] = models().cross("ash_lily_stage" + age, modLoc("block/ash_lily_stage" + age))
                    .renderType("minecraft:cutout");
            chimebellStages[age] = models().cross("chimebell_stage" + age, modLoc("block/chimebell_stage" + age))
                    .renderType("minecraft:cutout");
        }
        getVariantBuilder(ModBlocks.ASH_LILY.get()).forAllStates(state ->
                ConfiguredModel.builder().modelFile(ashLilyStages[state.getValue(AshLilyBlock.AGE)]).build());
        getVariantBuilder(ModBlocks.CHIMEBELL.get()).forAllStates(state ->
                ConfiguredModel.builder().modelFile(chimebellStages[state.getValue(ChimebellBlock.AGE)]).build());

        // ---- Tulip Mill & Turbine Tulip (M4) ----
        simpleBlockItem(ModBlocks.TULIP_MILL.get(), models().getExistingFile(modLoc("block/tulip_mill_inventory")));

        ModelFile[] turbineTulipStages = new ModelFile[FableFlowerBlock.MAX_AGE + 1];
        for (int age = 0; age <= FableFlowerBlock.MAX_AGE; age++) {
            turbineTulipStages[age] = models().cross("turbine_tulip_stage" + age,
                    modLoc("block/turbine_tulip_stage" + age)).renderType("minecraft:cutout");
        }
        getVariantBuilder(ModBlocks.TURBINE_TULIP.get()).forAllStates(state ->
                ConfiguredModel.builder().modelFile(turbineTulipStages[state.getValue(TurbineTulipBlock.AGE)]).build());

        // ---- Logistics (M5) ----
        // Root Pipe: 6-side multipart blockstate + hub/arm models are hand-written (M12)
        simpleBlockItem(ModBlocks.ROOT_PIPE.get(), models().getExistingFile(modLoc("block/root_pipe_inventory")));

        // ---- Garden Automaton (M6) ----
        simpleBlockItem(ModBlocks.GARDEN_AUTOMATON.get(), models().getExistingFile(modLoc("block/garden_automaton")));

        // ---- Story Spinner (M7) ----
        simpleBlockItem(ModBlocks.STORY_SPINNER.get(), models().getExistingFile(modLoc("block/story_spinner")));

        // ---- Forgotten Workshop arena & Gray King (M9) ----
        // Workshop Core: hand-written inactive/active models + facing blockstate.
        simpleBlockItem(ModBlocks.WORKSHOP_CORE.get(), models().getExistingFile(modLoc("block/workshop_core")));

        ModelFile heartDormant = models().cross("heart_flower_dormant",
                modLoc("block/heart_flower_dormant")).renderType("minecraft:cutout");
        ModelFile heartLit = models().cross("heart_flower_lit",
                modLoc("block/heart_flower_lit")).renderType("minecraft:cutout");
        getVariantBuilder(ModBlocks.HEART_FLOWER.get()).forAllStates(state ->
                ConfiguredModel.builder().modelFile(state.getValue(HeartFlowerBlock.LIT) ? heartLit : heartDormant).build());
        simpleBlockItem(ModBlocks.HEART_FLOWER.get(), heartDormant);

        // ---- Fairytale building blocks (M11) ----
        simpleBlockWithItem(ModBlocks.AMETHYST_SHINGLES.get(), cubeAll(ModBlocks.AMETHYST_SHINGLES.get()));
        stairsBlock((StairBlock) ModBlocks.AMETHYST_SHINGLE_STAIRS.get(), blockTexture(ModBlocks.AMETHYST_SHINGLES.get()));
        slabBlock((SlabBlock) ModBlocks.AMETHYST_SHINGLE_SLAB.get(), blockTexture(ModBlocks.AMETHYST_SHINGLES.get()),
                blockTexture(ModBlocks.AMETHYST_SHINGLES.get()));
        simpleBlockItem(ModBlocks.AMETHYST_SHINGLE_STAIRS.get(),
                models().getExistingFile(modLoc("block/amethyst_shingle_stairs")));
        simpleBlockItem(ModBlocks.AMETHYST_SHINGLE_SLAB.get(),
                models().getExistingFile(modLoc("block/amethyst_shingle_slab")));

        simpleBlockWithItem(ModBlocks.TOWER_BRICKS.get(), cubeAll(ModBlocks.TOWER_BRICKS.get()));
        stairsBlock((StairBlock) ModBlocks.TOWER_BRICK_STAIRS.get(), blockTexture(ModBlocks.TOWER_BRICKS.get()));
        slabBlock((SlabBlock) ModBlocks.TOWER_BRICK_SLAB.get(), blockTexture(ModBlocks.TOWER_BRICKS.get()),
                blockTexture(ModBlocks.TOWER_BRICKS.get()));
        simpleBlockItem(ModBlocks.TOWER_BRICK_STAIRS.get(),
                models().getExistingFile(modLoc("block/tower_brick_stairs")));
        simpleBlockItem(ModBlocks.TOWER_BRICK_SLAB.get(),
                models().getExistingFile(modLoc("block/tower_brick_slab")));

        stairsBlock((StairBlock) ModBlocks.STARWOOD_STAIRS.get(), blockTexture(ModBlocks.STARWOOD_PLANKS.get()));
        slabBlock((SlabBlock) ModBlocks.STARWOOD_SLAB.get(), blockTexture(ModBlocks.STARWOOD_PLANKS.get()),
                blockTexture(ModBlocks.STARWOOD_PLANKS.get()));
        simpleBlockItem(ModBlocks.STARWOOD_STAIRS.get(), models().getExistingFile(modLoc("block/starwood_stairs")));
        simpleBlockItem(ModBlocks.STARWOOD_SLAB.get(), models().getExistingFile(modLoc("block/starwood_slab")));
        doorBlockWithRenderType((DoorBlock) ModBlocks.STARWOOD_DOOR.get(),
                modLoc("block/starwood_door_bottom"), modLoc("block/starwood_door_top"), "minecraft:cutout");
    }
}
