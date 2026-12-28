package com.fablemech.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Common config for Fablemech.
 * <p>
 * All balance numbers live here so they can be tuned without rebuilding the mod.
 */
public final class FablemechConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    // ---------------------------------------------------------------------
    // Bloom / Gray placeholders (used from M3)
    // ---------------------------------------------------------------------

    public static final ModConfigSpec.IntValue BLOOM_BASELINE_NORMAL = BUILDER
            .comment("Baseline Bloom level of an ordinary chunk (0-100).")
            .defineInRange("bloomBaselineNormal", 50, 0, 100);

    public static final ModConfigSpec.IntValue BLOOM_BASELINE_SINGING_FOREST = BUILDER
            .comment("Baseline Bloom level of chunks in the Singing Forest biome (0-100).")
            .defineInRange("bloomBaselineSingingForest", 75, 0, 100);

    // ---------------------------------------------------------------------
    // Hum (M2)
    // ---------------------------------------------------------------------

    public static final ModConfigSpec.IntValue HAND_CRANK_HUM_PER_USE = BUILDER
            .comment("Hum added to an adjacent storage per use of the Hand Crank.")
            .defineInRange("handCrankHumPerUse", 20, 1, 10000);

    public static final ModConfigSpec.IntValue WINDMILL_HUM_PER_SECOND = BUILDER
            .comment("Hum generated per second by a Windmill with open sky above it.")
            .defineInRange("windmillHumPerSecond", 2, 1, 10000);

    public static final ModConfigSpec.IntValue WINDMILL_HIGH_ALTITUDE_Y = BUILDER
            .comment("Y level above which the Windmill's high-altitude multiplier applies.")
            .defineInRange("windmillHighAltitudeY", 120, -64, 512);

    public static final ModConfigSpec.IntValue WINDMILL_HIGH_ALTITUDE_MULTIPLIER = BUILDER
            .comment("Multiplier for Windmill generation above windmillHighAltitudeY.")
            .defineInRange("windmillHighAltitudeMultiplier", 2, 1, 100);

    public static final ModConfigSpec.IntValue WINDMILL_BUFFER_CAPACITY = BUILDER
            .comment("Internal Hum buffer of the Windmill.")
            .defineInRange("windmillBufferCapacity", 200, 1, 100000);

    public static final ModConfigSpec.IntValue WINDMILL_PUSH_PER_TICK = BUILDER
            .comment("Maximum Hum the Windmill pushes into each adjacent receiver per tick.")
            .defineInRange("windmillPushPerTick", 20, 1, 100000);

    public static final ModConfigSpec.IntValue FLYWHEEL_CAPACITY = BUILDER
            .comment("Hum capacity of the Flywheel buffer.")
            .defineInRange("flywheelCapacity", 4000, 1, 10000000);

    public static final ModConfigSpec.IntValue FLYWHEEL_MAX_TRANSFER = BUILDER
            .comment("Maximum Hum the Flywheel can receive or give per operation.")
            .defineInRange("flywheelMaxTransfer", 1000, 1, 10000000);

    public static final ModConfigSpec.IntValue COPPER_VEIN_CAPACITY = BUILDER
            .comment("Internal Hum buffer of a Copper Vein conduit.")
            .defineInRange("copperVeinCapacity", 128, 1, 100000);

    public static final ModConfigSpec.IntValue COPPER_VEIN_TRANSFER_RATE = BUILDER
            .comment("Maximum Hum a Copper Vein moves per neighbor per tick.")
            .defineInRange("copperVeinTransferRate", 32, 1, 100000);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private FablemechConfig() {
    }
}
