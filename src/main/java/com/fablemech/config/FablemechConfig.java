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

    // ---------------------------------------------------------------------
    // Bloom / Gray thresholds (M3)
    // ---------------------------------------------------------------------

    public static final ModConfigSpec.IntValue BLOOM_HIGH_THRESHOLD = BUILDER
            .comment("Bloom at or above this value: thriving chunk (+15% machine speed, faster plants, firefly motes).")
            .defineInRange("bloomHighThreshold", 70, 0, 100);

    public static final ModConfigSpec.IntValue BLOOM_LOW_THRESHOLD = BUILDER
            .comment("Bloom below this value: machines -20%, plants grow slower.")
            .defineInRange("bloomLowThreshold", 40, 0, 100);

    public static final ModConfigSpec.IntValue BLOOM_WITHERED_THRESHOLD = BUILDER
            .comment("Bloom below this value: machines -50% and jam, plants cannot grow, ashen motes appear.")
            .defineInRange("bloomWitheredThreshold", 20, 0, 100);

    public static final ModConfigSpec.IntValue BLOOM_NATURAL_REGEN_TICKS = BUILDER
            .comment("Ticks of recovery per +1 Bloom when a chunk has no Gray (accumulated at 20 per second: 100 = +1 Bloom every 5 seconds).")
            .defineInRange("bloomNaturalRegenTicks", 100, 20, 24000);

    // ---------------------------------------------------------------------
    // Radiance machines & plants (M3)
    // ---------------------------------------------------------------------

    public static final ModConfigSpec.IntValue RESONATOR_HUM_BUFFER = BUILDER
            .comment("Input Hum buffer of the Resonator.")
            .defineInRange("resonatorHumBuffer", 200, 1, 100000);

    public static final ModConfigSpec.IntValue RESONATOR_RADIANCE_BUFFER = BUILDER
            .comment("Output Radiance buffer of the Resonator.")
            .defineInRange("resonatorRadianceBuffer", 200, 1, 100000);

    public static final ModConfigSpec.IntValue RESONATOR_HUM_PER_OPERATION = BUILDER
            .comment("Hum consumed per Resonator operation (4 Hum -> 1 Radiance by default, 25% efficiency).")
            .defineInRange("resonatorHumPerOperation", 4, 1, 10000);

    public static final ModConfigSpec.IntValue RESONATOR_RADIANCE_PER_OPERATION = BUILDER
            .comment("Radiance produced per Resonator operation.")
            .defineInRange("resonatorRadiancePerOperation", 1, 1, 10000);

    public static final ModConfigSpec.IntValue RESONATOR_TICKS_PER_OPERATION = BUILDER
            .comment("Ticks per Resonator operation at normal Bloom (20 ticks = up to 1 Radiance/s, consuming up to 4 Hum/s).")
            .defineInRange("resonatorTicksPerOperation", 20, 1, 12000);

    public static final ModConfigSpec.IntValue RESONATOR_OPERATIONS_PER_GRAY = BUILDER
            .comment("Resonator operations per +1 Gray in the chunk (2 operations = 1 Gray per 2 Radiance).")
            .defineInRange("resonatorOperationsPerGray", 2, 1, 1000);

    public static final ModConfigSpec.IntValue RESONATOR_PUSH_PER_TICK = BUILDER
            .comment("Maximum Radiance the Resonator pushes into each adjacent receiver per tick.")
            .defineInRange("resonatorPushPerTick", 20, 1, 100000);

    public static final ModConfigSpec.IntValue GLOWBLOOM_RADIANCE_PER_SECOND = BUILDER
            .comment("Radiance produced per second by a mature Glowbloom during the day.")
            .defineInRange("glowbloomRadiancePerSecond", 1, 1, 10000);

    public static final ModConfigSpec.IntValue GLOWBLOOM_BUFFER_CAPACITY = BUILDER
            .comment("Internal Radiance buffer of a Glowbloom.")
            .defineInRange("glowbloomBufferCapacity", 64, 1, 100000);

    public static final ModConfigSpec.IntValue GLOWBLOOM_PUSH_PER_TICK = BUILDER
            .comment("Maximum Radiance a Glowbloom pushes into each adjacent receiver per tick.")
            .defineInRange("glowbloomPushPerTick", 10, 1, 100000);

    public static final ModConfigSpec.IntValue CHIMEBELL_HUM_PER_OPERATION = BUILDER
            .comment("Hum consumed per Chimebell operation (4 Hum -> 1 Radiance = 2:1, clean).")
            .defineInRange("chimebellHumPerOperation", 4, 1, 10000);

    public static final ModConfigSpec.IntValue CHIMEBELL_RADIANCE_PER_OPERATION = BUILDER
            .comment("Radiance produced per Chimebell operation.")
            .defineInRange("chimebellRadiancePerOperation", 1, 1, 10000);

    public static final ModConfigSpec.IntValue CHIMEBELL_TICKS_PER_OPERATION = BUILDER
            .comment("Ticks per Chimebell operation (40 ticks = 0.5 Radiance/s).")
            .defineInRange("chimebellTicksPerOperation", 40, 1, 12000);

    public static final ModConfigSpec.IntValue CHIMEBELL_BUFFER_CAPACITY = BUILDER
            .comment("Internal Radiance buffer of a Chimebell.")
            .defineInRange("chimebellBufferCapacity", 64, 1, 100000);

    public static final ModConfigSpec.IntValue CHIMEBELL_PUSH_PER_TICK = BUILDER
            .comment("Maximum Radiance a Chimebell pushes into each adjacent receiver per tick.")
            .defineInRange("chimebellPushPerTick", 10, 1, 100000);

    public static final ModConfigSpec.IntValue CHIMEBELL_MACHINE_RADIUS = BUILDER
            .comment("Radius in which a Chimebell needs a machine/generator (Windmill, Resonator, Flywheel) to wake up.")
            .defineInRange("chimebellMachineRadius", 5, 1, 16);

    public static final ModConfigSpec.IntValue GLIMMER_POD_CAPACITY = BUILDER
            .comment("Radiance capacity of the Glimmer Pod buffer.")
            .defineInRange("glimmerPodCapacity", 2000, 1, 10000000);

    public static final ModConfigSpec.IntValue GLIMMER_POD_MAX_TRANSFER = BUILDER
            .comment("Maximum Radiance the Glimmer Pod can receive or give per operation.")
            .defineInRange("glimmerPodMaxTransfer", 1000, 1, 10000000);

    public static final ModConfigSpec.IntValue LIGHTVINE_CAPACITY = BUILDER
            .comment("Internal Radiance buffer of a Lightvine conduit.")
            .defineInRange("lightvineCapacity", 128, 1, 100000);

    public static final ModConfigSpec.IntValue LIGHTVINE_TRANSFER_RATE = BUILDER
            .comment("Maximum Radiance a Lightvine moves per neighbor per tick (per wire link).")
            .defineInRange("lightvineTransferRate", 32, 1, 100000);

    public static final ModConfigSpec.IntValue LIGHTVINE_LINKS_PER_ANCHOR = BUILDER
            .comment("Maximum number of wire links (sagging Lightvines) per Lightvine anchor (M12).")
            .defineInRange("lightvineLinksPerAnchor", 4, 1, 8);

    public static final ModConfigSpec.IntValue LIGHTVINE_MAX_LINK_LENGTH = BUILDER
            .comment("Maximum distance in blocks between two Lightvine anchors connected by one link (M12).")
            .defineInRange("lightvineMaxLinkLength", 16, 1, 32);

    public static final ModConfigSpec.IntValue FIREFLY_LANTERN_CAPACITY = BUILDER
            .comment("Internal Radiance buffer of a Firefly Lantern.")
            .defineInRange("fireflyLanternCapacity", 100, 1, 100000);

    public static final ModConfigSpec.IntValue FIREFLY_LANTERN_TICKS_PER_RADIANCE = BUILDER
            .comment("Ticks per 1 Radiance consumed by a lit Firefly Lantern (40 ticks = 0.5 Radiance/s).")
            .defineInRange("fireflyLanternTicksPerRadiance", 40, 1, 12000);

    public static final ModConfigSpec.IntValue FIREFLY_LANTERN_TICKS_PER_BLOOM = BUILDER
            .comment("Ticks a Firefly Lantern must be lit to restore +1 Bloom (1200 ticks = 1 minute).")
            .defineInRange("fireflyLanternTicksPerBloom", 1200, 20, 240000);

    public static final ModConfigSpec.IntValue ASH_LILY_TICKS_PER_OPERATION = BUILDER
            .comment("Ticks per Ash Lily cleaning operation (80 ticks = 1 Gray per 4 seconds).")
            .defineInRange("ashLilyTicksPerOperation", 80, 1, 24000);

    public static final ModConfigSpec.IntValue ASH_LILY_BLOOM_PER_OPERATION = BUILDER
            .comment("Bloom restored per Ash Lily cleaning operation.")
            .defineInRange("ashLilyBloomPerOperation", 2, 1, 100);

    public static final ModConfigSpec.IntValue ASH_LILY_RADIANCE_ACCUMULATION_PER_OPERATION = BUILDER
            .comment("Radiance accumulation per Ash Lily cleaning operation (4 per op with threshold 10 gives 0.1 Radiance/s).")
            .defineInRange("ashLilyRadianceAccumulationPerOperation", 4, 1, 1000);

    public static final ModConfigSpec.IntValue ASH_LILY_RADIANCE_THRESHOLD = BUILDER
            .comment("Accumulated Radiance needed for +1 Radiance from an Ash Lily.")
            .defineInRange("ashLilyRadianceThreshold", 10, 1, 10000);

    public static final ModConfigSpec.IntValue ASH_LILY_BUFFER_CAPACITY = BUILDER
            .comment("Internal Radiance buffer of an Ash Lily.")
            .defineInRange("ashLilyBufferCapacity", 32, 1, 100000);

    public static final ModConfigSpec.IntValue ASH_LILY_PUSH_PER_TICK = BUILDER
            .comment("Maximum Radiance an Ash Lily pushes into each adjacent receiver per tick.")
            .defineInRange("ashLilyPushPerTick", 10, 1, 100000);

    // ---------------------------------------------------------------------
    // Tulip Mill (M4)
    // ---------------------------------------------------------------------

    public static final ModConfigSpec.IntValue TULIP_MILL_HUM_BUFFER = BUILDER
            .comment("Input Hum buffer of the Tulip Mill.")
            .defineInRange("tulipMillHumBuffer", 200, 1, 100000);

    public static final ModConfigSpec.IntValue TULIP_MILL_RADIANCE_BUFFER = BUILDER
            .comment("Output Radiance buffer of the Tulip Mill.")
            .defineInRange("tulipMillRadianceBuffer", 200, 1, 100000);

    public static final ModConfigSpec.IntValue TULIP_MILL_HUM_PER_SECOND = BUILDER
            .comment("Hum consumed per second by an active Tulip Mill.")
            .defineInRange("tulipMillHumPerSecond", 2, 1, 10000);

    public static final ModConfigSpec.IntValue TULIP_MILL_RADIANCE_PER_SECOND = BUILDER
            .comment("Radiance produced per second by an active Tulip Mill (clean, no Gray).")
            .defineInRange("tulipMillRadiancePerSecond", 2, 1, 10000);

    public static final ModConfigSpec.IntValue TULIP_MILL_WATER_RADIUS = BUILDER
            .comment("Radius in which the Tulip Mill needs water. Without water the tulip wilts.")
            .defineInRange("tulipMillWaterRadius", 2, 1, 8);

    public static final ModConfigSpec.IntValue TULIP_MILL_MIN_BLOOM = BUILDER
            .comment("Minimum chunk Bloom for the Tulip Mill. Below this value the tulip wilts.")
            .defineInRange("tulipMillMinBloom", 30, 0, 100);

    public static final ModConfigSpec.IntValue TULIP_MILL_PUSH_PER_TICK = BUILDER
            .comment("Maximum Radiance the Tulip Mill pushes into each adjacent receiver per tick.")
            .defineInRange("tulipMillPushPerTick", 20, 1, 100000);

    // ---------------------------------------------------------------------
    // Root Pipe (M5)
    // ---------------------------------------------------------------------

    public static final ModConfigSpec.IntValue ROOT_PIPE_BUFFER_SIZE = BUILDER
            .comment("How many items a Root Pipe can hold in its internal buffer.")
            .defineInRange("rootPipeBufferSize", 8, 1, 64);

    // ---------------------------------------------------------------------
    // Lightvine wire links & spool (M12)
    // ---------------------------------------------------------------------

    // ---------------------------------------------------------------------
    // Garden Automaton (M6)
    // ---------------------------------------------------------------------

    public static final ModConfigSpec.IntValue GARDEN_AUTOMATON_HUM_BUFFER = BUILDER
            .comment("Input Hum buffer of the Garden Automaton.")
            .defineInRange("gardenAutomatonHumBuffer", 200, 1, 100000);

    public static final ModConfigSpec.IntValue GARDEN_AUTOMATON_HUM_PER_OPERATION = BUILDER
            .comment("Hum spent per harvested/replanted plant.")
            .defineInRange("gardenAutomatonHumPerOperation", 10, 1, 10000);

    public static final ModConfigSpec.IntValue GARDEN_AUTOMATON_RADIUS_XZ = BUILDER
            .comment("Horizontal half-radius (blocks) of the Garden Automaton's working area (5 -> 11x11).")
            .defineInRange("gardenAutomatonRadiusXZ", 5, 1, 16);

    public static final ModConfigSpec.IntValue GARDEN_AUTOMATON_RADIUS_Y = BUILDER
            .comment("Vertical half-radius (blocks) of the Garden Automaton's working area (3 -> 7 high).")
            .defineInRange("gardenAutomatonRadiusY", 3, 1, 16);

    public static final ModConfigSpec.IntValue GARDEN_AUTOMATON_SCAN_INTERVAL_TICKS = BUILDER
            .comment("Ticks between scans of the garden (20 ticks = once per second).")
            .defineInRange("gardenAutomatonScanIntervalTicks", 20, 1, 1200);

    // ---------------------------------------------------------------------
    // Story Spinner (M7)
    // ---------------------------------------------------------------------

    public static final ModConfigSpec.IntValue STORY_SPINNER_HUM_BUFFER = BUILDER
            .comment("Input Hum buffer of the Story Spinner.")
            .defineInRange("storySpinnerHumBuffer", 200, 1, 100000);

    public static final ModConfigSpec.IntValue STORY_SPINNER_RADIANCE_BUFFER = BUILDER
            .comment("Input Radiance buffer of the Story Spinner.")
            .defineInRange("storySpinnerRadianceBuffer", 200, 1, 100000);

    public static final ModConfigSpec.IntValue STORY_SPINNER_HUM_COST = BUILDER
            .comment("Hum spent per woven tale.")
            .defineInRange("storySpinnerHumCost", 200, 1, 100000);

    public static final ModConfigSpec.IntValue STORY_SPINNER_RADIANCE_COST = BUILDER
            .comment("Radiance spent per woven tale.")
            .defineInRange("storySpinnerRadianceCost", 100, 1, 100000);

    public static final ModConfigSpec.IntValue STORY_SPINNER_WEAVE_TICKS = BUILDER
            .comment("Ticks needed to weave one tale (200 ticks = 10 seconds).")
            .defineInRange("storySpinnerWeaveTicks", 200, 1, 12000);

    // ---------------------------------------------------------------------
    // Living Tool & grafts (M8)
    // ---------------------------------------------------------------------

    public static final ModConfigSpec.IntValue LIVING_TOOL_RADIANCE_CAPACITY = BUILDER
            .comment("Internal Radiance buffer of the Living Tool (staff mode charge).")
            .defineInRange("livingToolRadianceCapacity", 100, 1, 100000);

    public static final ModConfigSpec.IntValue LIVING_TOOL_CHARGE_PER_USE = BUILDER
            .comment("Maximum Radiance drained from a Glowbloom or Glimmer Pod per staff right-click.")
            .defineInRange("livingToolChargePerUse", 25, 1, 100000);

    public static final ModConfigSpec.IntValue LIVING_TOOL_IMPULSE_COST = BUILDER
            .comment("Radiance spent per magic impulse of the staff mode.")
            .defineInRange("livingToolImpulseCost", 10, 0, 100000);

    public static final ModConfigSpec.DoubleValue LIVING_TOOL_IMPULSE_DAMAGE = BUILDER
            .comment("Magic damage dealt to each other enemy around the struck target by the staff impulse.")
            .defineInRange("livingToolImpulseDamage", 2.0, 0.0, 1000.0);

    public static final ModConfigSpec.DoubleValue LIVING_TOOL_IMPULSE_RADIUS = BUILDER
            .comment("Radius (blocks) of the staff impulse around the struck target.")
            .defineInRange("livingToolImpulseRadius", 3.0, 0.0, 16.0);

    public static final ModConfigSpec.IntValue LIVING_TOOL_IMPULSE_GLOWING_SECONDS = BUILDER
            .comment("Duration (seconds) of Glowing applied by the base staff impulse (0 = off).")
            .defineInRange("livingToolImpulseGlowingSeconds", 4, 0, 120);

    public static final ModConfigSpec.DoubleValue LIVING_TOOL_GRAFT_LIGHT_RADIUS_BONUS = BUILDER
            .comment("Extra impulse radius granted by the Light graft.")
            .defineInRange("livingToolGraftLightRadiusBonus", 2.0, 0.0, 16.0);

    public static final ModConfigSpec.DoubleValue LIVING_TOOL_GRAFT_LIGHT_DAMAGE_BONUS = BUILDER
            .comment("Extra impulse damage granted by the Light graft.")
            .defineInRange("livingToolGraftLightDamageBonus", 2.0, 0.0, 1000.0);

    public static final ModConfigSpec.IntValue LIVING_TOOL_GRAFT_LIGHT_GLOWING_SECONDS = BUILDER
            .comment("Duration (seconds) of Glowing applied by the staff impulse with the Light graft.")
            .defineInRange("livingToolGraftLightGlowingSeconds", 8, 0, 120);

    public static final ModConfigSpec.DoubleValue LIVING_TOOL_HASTE_SPEED_MULTIPLIER = BUILDER
            .comment("Mining speed multiplier granted by the Haste module.")
            .defineInRange("livingToolHasteSpeedMultiplier", 1.5, 1.0, 10.0);

    // ---------------------------------------------------------------------
    // Forgotten Workshop arena & Gray King (M9)
    // ---------------------------------------------------------------------

    public static final ModConfigSpec.IntValue GRAY_KING_MAX_HEALTH = BUILDER
            .comment("Maximum health of the Gray King.")
            .defineInRange("grayKingMaxHealth", 200, 20, 10000);

    public static final ModConfigSpec.DoubleValue GRAY_KING_ATTACK_DAMAGE = BUILDER
            .comment("Melee attack damage of the Gray King.")
            .defineInRange("grayKingAttackDamage", 8.0, 0.0, 1000.0);

    public static final ModConfigSpec.DoubleValue GRAY_KING_MOVEMENT_SPEED = BUILDER
            .comment("Movement speed of the Gray King.")
            .defineInRange("grayKingMovementSpeed", 0.27, 0.05, 1.0);

    public static final ModConfigSpec.DoubleValue GRAY_KING_ARMOR_DAMAGE_MULTIPLIER = BUILDER
            .comment("Damage multiplier while the Gray King's gray armor is intact (0.15 = takes 15% damage).")
            .defineInRange("grayKingArmorDamageMultiplier", 0.15, 0.0, 1.0);

    public static final ModConfigSpec.IntValue GRAY_KING_ARMOR_BREAK_TICKS = BUILDER
            .comment("Ticks the Gray King's armor stays broken after all Heart Flowers are lit (160 = 8 seconds).")
            .defineInRange("grayKingArmorBreakTicks", 160, 20, 6000);

    public static final ModConfigSpec.IntValue GRAY_KING_SILENCE_INTERVAL_TICKS = BUILDER
            .comment("Phase 1: ticks between the Gray King's gloom pulses that silence lit Heart Flowers.")
            .defineInRange("grayKingSilenceIntervalTicks", 160, 10, 12000);

    public static final ModConfigSpec.IntValue GRAY_KING_PHASE2_SILENCE_INTERVAL_TICKS = BUILDER
            .comment("Phase 2: ticks between the Gray King's gloom pulses that silence lit Heart Flowers.")
            .defineInRange("grayKingPhase2SilenceIntervalTicks", 100, 10, 12000);

    public static final ModConfigSpec.IntValue GRAY_KING_SILENCE_COUNT = BUILDER
            .comment("Phase 1: how many lit Heart Flowers the King silences per gloom pulse / armor restore.")
            .defineInRange("grayKingSilenceCount", 1, 0, 16);

    public static final ModConfigSpec.IntValue GRAY_KING_PHASE2_SILENCE_COUNT = BUILDER
            .comment("Phase 2: how many lit Heart Flowers the King silences per gloom pulse / armor restore.")
            .defineInRange("grayKingPhase2SilenceCount", 2, 0, 16);

    public static final ModConfigSpec.DoubleValue GRAY_KING_PHASE2_THRESHOLD = BUILDER
            .comment("Health fraction at which the Gray King enters phase 2 and summons Wilted husks.")
            .defineInRange("grayKingPhase2Threshold", 0.5, 0.05, 0.95);

    public static final ModConfigSpec.IntValue GRAY_KING_PHASE2_WILTED_COUNT = BUILDER
            .comment("How many Wilted husks the Gray King summons when entering phase 2.")
            .defineInRange("grayKingPhase2WiltedCount", 3, 0, 8);

    public static final ModConfigSpec.IntValue GRAY_KING_HEART_FLOWERS_REQUIRED = BUILDER
            .comment("How many Heart Flowers must burn together to break the Gray King's armor (capped by the arena's flower count).")
            .defineInRange("grayKingHeartFlowersRequired", 4, 1, 16);

    public static final ModConfigSpec.IntValue GRAY_KING_ARENA_RADIUS = BUILDER
            .comment("Horizontal radius (blocks) around the Workshop Core scanned for Heart Flowers and Wilted husks.")
            .defineInRange("grayKingArenaRadius", 12, 4, 32);

    public static final ModConfigSpec.IntValue WILTED_MAX_HEALTH = BUILDER
            .comment("Maximum health of a Wilted husk.")
            .defineInRange("wiltedMaxHealth", 20, 1, 1000);

    public static final ModConfigSpec.DoubleValue WILTED_ATTACK_DAMAGE = BUILDER
            .comment("Melee attack damage of a Wilted husk.")
            .defineInRange("wiltedAttackDamage", 4.0, 0.0, 1000.0);

    public static final ModConfigSpec.DoubleValue WILTED_MOVEMENT_SPEED = BUILDER
            .comment("Movement speed of a Wilted husk.")
            .defineInRange("wiltedMovementSpeed", 0.24, 0.05, 1.0);

    public static final ModConfigSpec.IntValue HEART_FLOWER_CAPACITY = BUILDER
            .comment("Internal Hum/Radiance buffer of a Heart Flower.")
            .defineInRange("heartFlowerCapacity", 100, 1, 100000);

    public static final ModConfigSpec.IntValue HEART_FLOWER_HUM_COST = BUILDER
            .comment("Hum needed to light a Heart Flower.")
            .defineInRange("heartFlowerHumCost", 20, 1, 100000);

    public static final ModConfigSpec.IntValue HEART_FLOWER_RADIANCE_COST = BUILDER
            .comment("Radiance needed to light a Heart Flower (also the staff transfer per full feeding).")
            .defineInRange("heartFlowerRadianceCost", 10, 1, 100000);

    // ---------------------------------------------------------------------
    // Story items balance (M10)
    // ---------------------------------------------------------------------

    public static final ModConfigSpec.IntValue PURIFYING_DUST_GRAY_REMOVED = BUILDER
            .comment("How much Gray Purifying Dust removes from the chunk on right-click.")
            .defineInRange("purifyingDustGrayRemoved", 5, 1, 100);

    public static final ModConfigSpec.IntValue PURIFYING_DUST_BLOOM_RESTORED = BUILDER
            .comment("How much Bloom Purifying Dust restores when it cleans Gray.")
            .defineInRange("purifyingDustBloomRestored", 3, 0, 100);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private FablemechConfig() {
    }
}
