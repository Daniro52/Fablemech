package com.fablemech.worldgen;

import com.fablemech.Fablemech;
import com.fablemech.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.heightproviders.TrapezoidHeight;
import net.minecraft.world.level.levelgen.placement.BiomeFilter;
import net.minecraft.world.level.levelgen.placement.BlockPredicateFilter;
import net.minecraft.world.level.levelgen.placement.CountPlacement;
import net.minecraft.world.level.levelgen.placement.HeightRangePlacement;
import net.minecraft.world.level.levelgen.placement.InSquarePlacement;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.RarityFilter;
import net.minecraft.world.level.levelgen.placement.SurfaceWaterDepthFilter;

/**
 * Placed worldgen features for Fablemech (generated as datapack JSON).
 */
public final class ModPlacedFeatures {
    public static final ResourceKey<PlacedFeature> ZINC_ORE = key("zinc_ore");
    public static final ResourceKey<PlacedFeature> STARWOOD_GIANT_TREES = key("starwood_giant_trees");
    public static final ResourceKey<PlacedFeature> STARWOOD_TREES = key("starwood_trees");
    public static final ResourceKey<PlacedFeature> GLOWBLOOM_PATCHES = key("glowbloom_patches");
    public static final ResourceKey<PlacedFeature> SINGING_PONDS = key("singing_ponds");
    public static final ResourceKey<PlacedFeature> SINGING_MEADOWS = key("singing_meadows");
    public static final ResourceKey<PlacedFeature> PINK_BLOSSOM_TREES = key("pink_blossom_trees");

    private ModPlacedFeatures() {
    }

    private static ResourceKey<PlacedFeature> key(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE,
                ResourceLocation.fromNamespaceAndPath(Fablemech.MOD_ID, name));
    }

    public static void bootstrap(BootstrapContext<PlacedFeature> context) {
        HolderGetter<ConfiguredFeature<?, ?>> configured = context.lookup(Registries.CONFIGURED_FEATURE);
        Holder<ConfiguredFeature<?, ?>> zincOre = configured.getOrThrow(ModConfiguredFeatures.ZINC_ORE);
        Holder<ConfiguredFeature<?, ?>> starwood = configured.getOrThrow(ModConfiguredFeatures.STARWOOD_TREE);
        Holder<ConfiguredFeature<?, ?>> starwoodGiant = configured.getOrThrow(ModConfiguredFeatures.STARWOOD_GIANT_TREE);
        Holder<ConfiguredFeature<?, ?>> glowbloom = configured.getOrThrow(ModConfiguredFeatures.GLOWBLOOM_PATCH);
        Holder<ConfiguredFeature<?, ?>> pond = configured.getOrThrow(ModConfiguredFeatures.STARWOOD_POND);
        Holder<ConfiguredFeature<?, ?>> meadow = configured.getOrThrow(ModConfiguredFeatures.SINGING_MEADOW);
        Holder<ConfiguredFeature<?, ?>> pinkBlossom = configured.getOrThrow(ModConfiguredFeatures.PINK_BLOSSOM_TREE);

        // Zinc ore: 10 veins per chunk, trapezoid between y=-32 and y=80 (same as the previous JSON).
        PlacementUtils.register(context, ZINC_ORE, zincOre,
                CountPlacement.of(10),
                InSquarePlacement.spread(),
                HeightRangePlacement.of(TrapezoidHeight.of(VerticalAnchor.absolute(-32), VerticalAnchor.absolute(80))),
                BiomeFilter.biome());

        // Giant Starwood trees: 3 per chunk, only on dry ground.
        PlacementUtils.register(context, STARWOOD_GIANT_TREES, starwoodGiant,
                treePlacement(CountPlacement.of(3)).toArray(PlacementModifier[]::new));

        // Normal Starwood trees: 2 per chunk, only on dry ground.
        PlacementUtils.register(context, STARWOOD_TREES, starwood,
                treePlacement(CountPlacement.of(2)).toArray(PlacementModifier[]::new));

        // Pink blossom (cherry) trees: 2 per chunk, only on dry ground.
        PlacementUtils.register(context, PINK_BLOSSOM_TREES, pinkBlossom,
                CountPlacement.of(2),
                InSquarePlacement.spread(),
                SurfaceWaterDepthFilter.forMaxDepth(0),
                PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                BlockPredicateFilter.forPredicate(BlockPredicate.wouldSurvive(
                        Blocks.CHERRY_SAPLING.defaultBlockState(), BlockPos.ZERO)),
                BiomeFilter.biome());

        // Glowbloom patches: one patch attempt per chunk, so the Singing Forest feels full of glowing flowers.
        PlacementUtils.register(context, GLOWBLOOM_PATCHES, glowbloom,
                RarityFilter.onAverageOnceEvery(1),
                InSquarePlacement.spread(),
                PlacementUtils.HEIGHTMAP,
                BiomeFilter.biome());

        // Pastel flower meadows with pink petals, alliums, orchids and lilies of the valley.
        PlacementUtils.register(context, SINGING_MEADOWS, meadow,
                RarityFilter.onAverageOnceEvery(2),
                InSquarePlacement.spread(),
                PlacementUtils.HEIGHTMAP,
                BiomeFilter.biome());

        // Fairytale ponds: roughly one pond per 14 chunks, with Moon Lilies and lantern posts.
        PlacementUtils.register(context, SINGING_PONDS, pond,
                RarityFilter.onAverageOnceEvery(14),
                InSquarePlacement.spread(),
                PlacementUtils.HEIGHTMAP,
                BiomeFilter.biome());
    }

    private static java.util.List<PlacementModifier> treePlacement(PlacementModifier count) {
        return java.util.List.of(
                count,
                InSquarePlacement.spread(),
                SurfaceWaterDepthFilter.forMaxDepth(0),
                PlacementUtils.HEIGHTMAP_OCEAN_FLOOR,
                BlockPredicateFilter.forPredicate(BlockPredicate.wouldSurvive(
                        ModBlocks.STARWOOD_SAPLING.get().defaultBlockState(), BlockPos.ZERO)),
                BiomeFilter.biome());
    }
}
