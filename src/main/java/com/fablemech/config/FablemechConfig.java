package com.fablemech.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Common config for Fablemech.
 * <p>
 * All balance numbers live here so they can be tuned without rebuilding the mod.
 * M0 only registers the config; the values are used starting from M3 (Bloom/Gray system).
 */
public final class FablemechConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue BLOOM_BASELINE_NORMAL = BUILDER
            .comment("Baseline Bloom level of an ordinary chunk (0-100).")
            .defineInRange("bloomBaselineNormal", 50, 0, 100);

    public static final ModConfigSpec.IntValue BLOOM_BASELINE_SINGING_FOREST = BUILDER
            .comment("Baseline Bloom level of chunks in the Singing Forest biome (0-100).")
            .defineInRange("bloomBaselineSingingForest", 75, 0, 100);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private FablemechConfig() {
    }
}
