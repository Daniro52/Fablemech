package com.fablemech.registry;

import com.fablemech.Fablemech;
import com.fablemech.worldgen.ForestTreeFeature;
import com.fablemech.worldgen.KoiGardenFeature;
import com.fablemech.worldgen.StarwoodPondFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Custom worldgen feature types of Fablemech (ponds, voxel forest trees, koi gardens).
 */
public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, Fablemech.MOD_ID);

    public static final DeferredHolder<Feature<?>, StarwoodPondFeature> STARWOOD_POND =
            FEATURES.register("starwood_pond", () -> new StarwoodPondFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, ForestTreeFeature> FOREST_TREES =
            FEATURES.register("forest_trees", () -> new ForestTreeFeature(NoneFeatureConfiguration.CODEC));

    public static final DeferredHolder<Feature<?>, KoiGardenFeature> KOI_GARDEN =
            FEATURES.register("koi_garden", () -> new KoiGardenFeature(NoneFeatureConfiguration.CODEC));

    private ModFeatures() {
    }
}
