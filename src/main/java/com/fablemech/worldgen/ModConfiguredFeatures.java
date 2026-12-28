package com.fablemech.worldgen;

import com.fablemech.Fablemech;
import com.fablemech.block.GlowbloomBlock;
import com.fablemech.registry.ModBlocks;
import com.fablemech.registry.ModFeatures;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.FeatureUtils;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PinkPetalsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.ThreeLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.DarkOakFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.DarkOakTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import java.util.List;
import java.util.OptionalInt;

/**
 * Configured worldgen features for Fablemech (generated as datapack JSON).
 */
public final class ModConfiguredFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> ZINC_ORE = key("zinc_ore");
    public static final ResourceKey<ConfiguredFeature<?, ?>> STARWOOD_TREE = key("starwood_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> STARWOOD_GIANT_TREE = key("starwood_giant_tree");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GLOWBLOOM_PATCH = key("glowbloom_patch");
    public static final ResourceKey<ConfiguredFeature<?, ?>> STARWOOD_POND = key("starwood_pond");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SINGING_MEADOW = key("singing_meadow");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SINGING_FOREST_TREES = key("singing_forest_trees");
    public static final ResourceKey<ConfiguredFeature<?, ?>> KOI_GARDENS = key("koi_gardens");

    private ModConfiguredFeatures() {
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> key(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE,
                ResourceLocation.fromNamespaceAndPath(Fablemech.MOD_ID, name));
    }

    public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        // Zinc ore: replaces stone with zinc ore and deepslate with deepslate zinc ore.
        FeatureUtils.register(context, ZINC_ORE, Feature.ORE, new OreConfiguration(
                List.of(
                        OreConfiguration.target(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES),
                                ModBlocks.ZINC_ORE.get().defaultBlockState()),
                        OreConfiguration.target(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES),
                                ModBlocks.DEEPSLATE_ZINC_ORE.get().defaultBlockState())
                ), 9));

        // Normal Starwood tree (single sapling): 6-8 blocks tall straight trunk with a blob crown.
        FeatureUtils.register(context, STARWOOD_TREE, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(ModBlocks.STARWOOD_LOG.get()),
                new StraightTrunkPlacer(6, 2, 1),
                BlockStateProvider.simple(ModBlocks.STARWOOD_LEAVES.get()),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3),
                new TwoLayersFeatureSize(1, 0, 1)
        ).ignoreVines().build());

        // Giant Starwood tree (2x2 trunk; natural Singing Forest and 2x2 saplings): 9-14 blocks tall.
        FeatureUtils.register(context, STARWOOD_GIANT_TREE, Feature.TREE, new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(ModBlocks.STARWOOD_LOG.get()),
                new DarkOakTrunkPlacer(9, 3, 2),
                BlockStateProvider.simple(ModBlocks.STARWOOD_LEAVES.get()),
                new DarkOakFoliagePlacer(ConstantInt.of(0), ConstantInt.of(0)),
                new ThreeLayersFeatureSize(1, 1, 0, 1, 2, OptionalInt.empty())
        ).ignoreVines().build());

        // Wild Glowbloom patches: random patch of fully grown (age 3) flowers.
        FeatureUtils.register(context, GLOWBLOOM_PATCH, Feature.FLOWER, new RandomPatchConfiguration(
                64, 6, 2,
                PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(
                        BlockStateProvider.simple(ModBlocks.GLOWBLOOM.get().defaultBlockState()
                                .setValue(GlowbloomBlock.AGE, GlowbloomBlock.MAX_AGE))
                ))
        ));

        // Fairytale pond for the Singing Forest (custom feature: water, mossy rim, Moon Lilies, lantern post).
        FeatureUtils.register(context, STARWOOD_POND, ModFeatures.STARWOOD_POND.get(), NoneFeatureConfiguration.INSTANCE);

        // Flower meadow: pink petals + blue/pink/white flowers (matches the pastel cherry-blossom references).
        SimpleWeightedRandomList.Builder<BlockState> meadowFlowers = SimpleWeightedRandomList.builder();
        meadowFlowers.add(Blocks.PINK_PETALS.defaultBlockState().setValue(PinkPetalsBlock.AMOUNT, 4), 7);
        meadowFlowers.add(Blocks.PINK_PETALS.defaultBlockState().setValue(PinkPetalsBlock.AMOUNT, 2), 4);
        meadowFlowers.add(Blocks.ALLIUM.defaultBlockState(), 4);
        meadowFlowers.add(Blocks.BLUE_ORCHID.defaultBlockState(), 4);
        meadowFlowers.add(Blocks.LILY_OF_THE_VALLEY.defaultBlockState(), 4);
        meadowFlowers.add(Blocks.AZURE_BLUET.defaultBlockState(), 3);
        meadowFlowers.add(Blocks.OXEYE_DAISY.defaultBlockState(), 3);
        meadowFlowers.add(ModBlocks.GLOWBLOOM.get().defaultBlockState().setValue(GlowbloomBlock.AGE, GlowbloomBlock.MAX_AGE), 2);
        FeatureUtils.register(context, SINGING_MEADOW, Feature.FLOWER, new RandomPatchConfiguration(
                48, 6, 2,
                PlacementUtils.onlyWhenEmpty(Feature.SIMPLE_BLOCK, new SimpleBlockConfiguration(
                        new WeightedStateProvider(meadowFlowers.build())))
        ));

        // Singing Forest trees: voxel templates (BAM-style cherry trees, wisteria, pagoda, bonsai, elder).
        FeatureUtils.register(context, SINGING_FOREST_TREES, ModFeatures.FOREST_TREES.get(), NoneFeatureConfiguration.INSTANCE);
        // Rare koi garden decoration (pond + cherry tree + lanterns + fences).
        FeatureUtils.register(context, KOI_GARDENS, ModFeatures.KOI_GARDEN.get(), NoneFeatureConfiguration.INSTANCE);
    }
}
