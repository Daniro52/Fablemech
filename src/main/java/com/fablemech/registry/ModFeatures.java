package com.fablemech.registry;

import com.fablemech.Fablemech;
import com.fablemech.worldgen.StarwoodPondFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Custom worldgen feature types of Fablemech (M11).
 */
public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, Fablemech.MOD_ID);

    public static final DeferredHolder<Feature<?>, StarwoodPondFeature> STARWOOD_POND =
            FEATURES.register("starwood_pond", () -> new StarwoodPondFeature(NoneFeatureConfiguration.CODEC));

    private ModFeatures() {
    }
}
