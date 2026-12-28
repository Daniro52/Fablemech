package com.fablemech.datagen;

import com.fablemech.Fablemech;
import com.fablemech.registry.ModBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

/**
 * Block tag generation (mining tool requirements, wood/flower tags, etc.).
 */
public final class ModBlockTagsProvider extends BlockTagsProvider {
    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, Fablemech.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // Metals & ores need a pickaxe (stone tier or better)
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.BRASS_BLOCK.get())
                .add(ModBlocks.ZINC_ORE.get())
                .add(ModBlocks.DEEPSLATE_ZINC_ORE.get())
                .add(ModBlocks.ZINC_BLOCK.get())
                .add(ModBlocks.RAW_ZINC_BLOCK.get());

        tag(BlockTags.NEEDS_STONE_TOOL)
                .add(ModBlocks.BRASS_BLOCK.get())
                .add(ModBlocks.ZINC_ORE.get())
                .add(ModBlocks.DEEPSLATE_ZINC_ORE.get())
                .add(ModBlocks.ZINC_BLOCK.get())
                .add(ModBlocks.RAW_ZINC_BLOCK.get());

        // Starwood behaves like a normal overworld wood family
        tag(BlockTags.MINEABLE_WITH_AXE)
                .add(ModBlocks.STARWOOD_LOG.get())
                .add(ModBlocks.STARWOOD_WOOD.get())
                .add(ModBlocks.STARWOOD_PLANKS.get());
        tag(BlockTags.MINEABLE_WITH_HOE)
                .add(ModBlocks.STARWOOD_LEAVES.get())
                .add(ModBlocks.AMBER_LEAVES.get())
                .add(ModBlocks.EMBER_LEAVES.get());

        tag(BlockTags.LOGS_THAT_BURN)
                .add(ModBlocks.STARWOOD_LOG.get())
                .add(ModBlocks.STARWOOD_WOOD.get());
        tag(BlockTags.LOGS)
                .add(ModBlocks.STARWOOD_LOG.get())
                .add(ModBlocks.STARWOOD_WOOD.get());
        tag(BlockTags.PLANKS)
                .add(ModBlocks.STARWOOD_PLANKS.get());
        tag(BlockTags.LEAVES)
                .add(ModBlocks.STARWOOD_LEAVES.get())
                .add(ModBlocks.AMBER_LEAVES.get())
                .add(ModBlocks.EMBER_LEAVES.get());
        tag(BlockTags.SAPLINGS)
                .add(ModBlocks.STARWOOD_SAPLING.get());

        // Magical flowers (bees like them, flower pots / mods can detect them)
        tag(BlockTags.SMALL_FLOWERS)
                .add(ModBlocks.GLOWBLOOM.get())
                .add(ModBlocks.CHIMEBELL.get())
                .add(ModBlocks.ASH_LILY.get())
                .add(ModBlocks.TURBINE_TULIP.get())
                .add(ModBlocks.HEART_FLOWER.get());
        tag(BlockTags.FLOWERS)
                .add(ModBlocks.GLOWBLOOM.get())
                .add(ModBlocks.CHIMEBELL.get())
                .add(ModBlocks.ASH_LILY.get())
                .add(ModBlocks.TURBINE_TULIP.get())
                .add(ModBlocks.HEART_FLOWER.get());

        // Hum machines (M2): wooden machines are mined with an axe, metal ones with a pickaxe
        tag(BlockTags.MINEABLE_WITH_AXE)
                .add(ModBlocks.HAND_CRANK.get())
                .add(ModBlocks.WINDMILL.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.FLYWHEEL.get())
                .add(ModBlocks.COPPER_VEIN.get());

        // Radiance machines & flowers (M3)
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.RESONATOR.get())
                .add(ModBlocks.FIREFLY_LANTERN.get())
                .add(ModBlocks.TULIP_MILL.get())
                .add(ModBlocks.GARDEN_AUTOMATON.get())
                .add(ModBlocks.STORY_SPINNER.get())
                .add(ModBlocks.WORKSHOP_CORE.get());
        tag(BlockTags.NEEDS_STONE_TOOL)
                .add(ModBlocks.WORKSHOP_CORE.get());
        tag(BlockTags.MINEABLE_WITH_AXE)
                .add(ModBlocks.GLIMMER_POD.get())
                .add(ModBlocks.ROOT_PIPE.get())
                .add(ModBlocks.STARWOOD_STAIRS.get())
                .add(ModBlocks.STARWOOD_SLAB.get())
                .add(ModBlocks.STARWOOD_DOOR.get());
        tag(BlockTags.MINEABLE_WITH_HOE)
                .add(ModBlocks.LIGHTVINE.get());

        // Fairytale building blocks (M11)
        tag(BlockTags.MINEABLE_WITH_PICKAXE)
                .add(ModBlocks.AMETHYST_SHINGLES.get())
                .add(ModBlocks.AMETHYST_SHINGLE_STAIRS.get())
                .add(ModBlocks.AMETHYST_SHINGLE_SLAB.get())
                .add(ModBlocks.TOWER_BRICKS.get())
                .add(ModBlocks.TOWER_BRICK_STAIRS.get())
                .add(ModBlocks.TOWER_BRICK_SLAB.get());
        tag(BlockTags.NEEDS_STONE_TOOL)
                .add(ModBlocks.TOWER_BRICKS.get())
                .add(ModBlocks.TOWER_BRICK_STAIRS.get())
                .add(ModBlocks.TOWER_BRICK_SLAB.get());
        tag(BlockTags.STAIRS)
                .add(ModBlocks.AMETHYST_SHINGLE_STAIRS.get())
                .add(ModBlocks.TOWER_BRICK_STAIRS.get())
                .add(ModBlocks.STARWOOD_STAIRS.get());
        tag(BlockTags.SLABS)
                .add(ModBlocks.AMETHYST_SHINGLE_SLAB.get())
                .add(ModBlocks.TOWER_BRICK_SLAB.get())
                .add(ModBlocks.STARWOOD_SLAB.get());
        tag(BlockTags.WOODEN_STAIRS)
                .add(ModBlocks.STARWOOD_STAIRS.get());
        tag(BlockTags.WOODEN_SLABS)
                .add(ModBlocks.STARWOOD_SLAB.get());
        tag(BlockTags.DOORS)
                .add(ModBlocks.STARWOOD_DOOR.get());
        tag(BlockTags.WOODEN_DOORS)
                .add(ModBlocks.STARWOOD_DOOR.get());
    }
}
