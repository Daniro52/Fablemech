package com.fablemech.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.List;

/**
 * Singing Forest tree generator: places one of the voxel tree templates provided for the forest
 * (mixed cherry blossoms, wisteria, crimson pagoda, violet moon ring, sun bonsai and forest elder)
 * with random rotation and collision checks so trees never grow into each other or into structures.
 */
public class ForestTreeFeature extends Feature<NoneFeatureConfiguration> {
    private static final List<ForestTemplatePlacer.TemplateSpec> TREES = List.of(
            spec("tree_cherry_drvomalo", 3),
            spec("tree_cherry_ii", 3),
            spec("tree_small_sakura", 3),
            spec("tree_custom_cherry", 3),
            spec("tree_wisteria_gate", 2),
            spec("tree_violet_moon_ring", 2),
            spec("tree_crimson_pagoda", 2),
            spec("tree_sun_bonsai", 2),
            spec("tree_forest_elder", 2)
    );
    private static final int TOTAL_WEIGHT = TREES.stream().mapToInt(ForestTemplatePlacer.TemplateSpec::weight).sum();

    public ForestTreeFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    private static ForestTemplatePlacer.TemplateSpec spec(String name, int weight) {
        return new ForestTemplatePlacer.TemplateSpec(
                ForestTemplatePlacer.templateId(name), name, weight, 0);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        int roll = context.random().nextInt(TOTAL_WEIGHT);
        ForestTemplatePlacer.TemplateSpec chosen = TREES.get(0);
        for (ForestTemplatePlacer.TemplateSpec spec : TREES) {
            roll -= spec.weight();
            if (roll < 0) {
                chosen = spec;
                break;
            }
        }
        return ForestTemplatePlacer.place(level, origin, context.random(), chosen);
    }
}
