package com.fablemech.worldgen;

import com.mojang.serialization.Codec;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Rare Singing Forest decoration: a small cherry-lined koi garden with a pond, lanterns, fences and
 * a cherry tree (placed from a voxel template). Avoids trees, structures, ponds and other gardens.
 */
public class KoiGardenFeature extends Feature<NoneFeatureConfiguration> {
    private static final ForestTemplatePlacer.TemplateSpec KOI_GARDEN = new ForestTemplatePlacer.TemplateSpec(
            ForestTemplatePlacer.templateId("koi_garden"), "koi_garden", 1, 3);

    public KoiGardenFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        return ForestTemplatePlacer.placeFlat(context.level(), context.origin(), context.random(), KOI_GARDEN);
    }
}
