package com.fablemech.registry;

import com.fablemech.Fablemech;
import com.fablemech.block.AshLilyBlock;
import com.fablemech.block.ChimebellBlock;
import com.fablemech.block.CopperVeinBlock;
import com.fablemech.block.FireflyLanternBlock;
import com.fablemech.block.FlywheelBlock;
import com.fablemech.block.GardenAutomatonBlock;
import com.fablemech.block.GlimmerPodBlock;
import com.fablemech.block.GlowbloomBlock;
import com.fablemech.block.HandCrankBlock;
import com.fablemech.block.HeartFlowerBlock;
import com.fablemech.block.LightvineBlock;
import com.fablemech.block.ResonatorBlock;
import com.fablemech.block.RootPipeBlock;
import com.fablemech.block.StorySpinnerBlock;
import com.fablemech.block.TulipMillBlock;
import com.fablemech.block.TurbineTulipBlock;
import com.fablemech.block.WindmillBlock;
import com.fablemech.block.WorkshopCoreBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Block registry for Fablemech.
 */
public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(Registries.BLOCK, Fablemech.MOD_ID);

    // ---------------------------------------------------------------------
    // Metals & ores
    // ---------------------------------------------------------------------

    /** Brass block — storage block for brass ingots. */
    public static final DeferredHolder<Block, Block> BRASS_BLOCK = BLOCKS.register("brass_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .requiresCorrectToolForDrops()
                    .strength(4.0F, 6.0F)
                    .sound(SoundType.METAL)));

    /** Zinc ore — real-world brass is copper + zinc. Drops raw zinc, gives a little XP. */
    public static final DeferredHolder<Block, Block> ZINC_ORE = BLOCKS.register("zinc_ore",
            () -> new DropExperienceBlock(UniformInt.of(0, 2), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .requiresCorrectToolForDrops()
                    .strength(3.0F, 3.0F)
                    .sound(SoundType.STONE)));

    /** Deepslate zinc ore — the deepslate variant of zinc ore. */
    public static final DeferredHolder<Block, Block> DEEPSLATE_ZINC_ORE = BLOCKS.register("deepslate_zinc_ore",
            () -> new DropExperienceBlock(UniformInt.of(0, 2), BlockBehaviour.Properties.of()
                    .mapColor(MapColor.DEEPSLATE)
                    .requiresCorrectToolForDrops()
                    .strength(4.5F, 3.0F)
                    .sound(SoundType.DEEPSLATE)));

    /** Block of zinc — storage block for zinc ingots. */
    public static final DeferredHolder<Block, Block> ZINC_BLOCK = BLOCKS.register("zinc_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F)
                    .sound(SoundType.METAL)));

    /** Block of raw zinc — storage block for raw zinc. */
    public static final DeferredHolder<Block, Block> RAW_ZINC_BLOCK = BLOCKS.register("raw_zinc_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F)
                    .sound(SoundType.METAL)));

    // ---------------------------------------------------------------------
    // Starwood — the giant silver tree of the Singing Forest
    // ---------------------------------------------------------------------

    /** Starwood log — silver bark with softly glowing teal sap cracks. */
    public static final DeferredHolder<Block, Block> STARWOOD_LOG = BLOCKS.register("starwood_log",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.0F)
                    .sound(SoundType.WOOD)
                    .ignitedByLava()));

    /** Starwood wood — six-sided bark block, crafted from four logs. */
    public static final DeferredHolder<Block, Block> STARWOOD_WOOD = BLOCKS.register("starwood_wood",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.0F)
                    .sound(SoundType.WOOD)
                    .ignitedByLava()));

    /** Starwood planks — building material and crafting base. */
    public static final DeferredHolder<Block, Block> STARWOOD_PLANKS = BLOCKS.register("starwood_planks",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.0F, 3.0F)
                    .sound(SoundType.WOOD)
                    .ignitedByLava()));

    /** Starwood stairs — amber wooden building block. */
    public static final DeferredHolder<Block, Block> STARWOOD_STAIRS = BLOCKS.register("starwood_stairs",
            () -> new StairBlock(STARWOOD_PLANKS.get().defaultBlockState(),
                    BlockBehaviour.Properties.ofFullCopy(STARWOOD_PLANKS.get())));

    /** Starwood slab — amber wooden building block. */
    public static final DeferredHolder<Block, Block> STARWOOD_SLAB = BLOCKS.register("starwood_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(STARWOOD_PLANKS.get())));

    /** Starwood door — amber wooden door with an arched window for fairytale cottages. */
    public static final DeferredHolder<Block, Block> STARWOOD_DOOR = BLOCKS.register("starwood_door",
            () -> new DoorBlock(BlockSetType.OAK, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_DOOR)));

    /** Starwood leaves — deep teal canopy dotted with glowing motes. Drops Starwood saplings. */
    public static final DeferredHolder<Block, Block> STARWOOD_LEAVES = BLOCKS.register("starwood_leaves",
            () -> new LeavesBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .strength(0.2F)
                    .randomTicks()
                    .sound(SoundType.GRASS)
                    .noOcclusion()
                    .isValidSpawn((state, level, pos, entityType) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos) -> false)
                    .ignitedByLava()
                    .pushReaction(PushReaction.DESTROY)
                    .isRedstoneConductor((state, level, pos) -> false)));

    /** Starwood sapling — grows into a normal Starwood tree (or a giant one when planted 2x2). */
    /** Amber poplar leaves - golden canopy of the Sun Bonsai in the Singing Forest. */
    public static final DeferredHolder<Block, Block> AMBER_LEAVES = BLOCKS.register("amber_leaves",
            () -> new LeavesBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .strength(0.2F)
                    .randomTicks()
                    .sound(SoundType.GRASS)
                    .noOcclusion()
                    .isValidSpawn((state, level, pos, entityType) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos) -> false)
                    .ignitedByLava()
                    .pushReaction(PushReaction.DESTROY)
                    .isRedstoneConductor((state, level, pos) -> false)));

    /** Ember poplar leaves - warm orange canopy of the Sun Bonsai in the Singing Forest. */
    public static final DeferredHolder<Block, Block> EMBER_LEAVES = BLOCKS.register("ember_leaves",
            () -> new LeavesBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .strength(0.2F)
                    .randomTicks()
                    .sound(SoundType.GRASS)
                    .noOcclusion()
                    .isValidSpawn((state, level, pos, entityType) -> false)
                    .isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos) -> false)
                    .ignitedByLava()
                    .pushReaction(PushReaction.DESTROY)
                    .isRedstoneConductor((state, level, pos) -> false)));

    public static final DeferredHolder<Block, Block> STARWOOD_SAPLING = BLOCKS.register("starwood_sapling",
            () -> new SaplingBlock(ModTreeGrowers.STARWOOD, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .noCollission()
                    .randomTicks()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .pushReaction(PushReaction.DESTROY)));

    // ---------------------------------------------------------------------
    // Glowbloom — the first magical flower
    // ---------------------------------------------------------------------

    /** Glowbloom — crop-like flower with four growth stages; a mature flower glows softly. */
    public static final DeferredHolder<Block, Block> GLOWBLOOM = BLOCKS.register("glowbloom",
            () -> new GlowbloomBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .noCollission()
                    .randomTicks()
                    .instabreak()
                    .sound(SoundType.CROP)
                    .pushReaction(PushReaction.DESTROY)
                    .lightLevel(state -> state.getValue(GlowbloomBlock.AGE) >= GlowbloomBlock.MAX_AGE ? 10 : 0)));

    // ---------------------------------------------------------------------
    // Radiance machines & flowers (M3)
    // ---------------------------------------------------------------------

    /** Resonator — fast and dirty Hum -> Radiance converter; produces Gray. */
    public static final DeferredHolder<Block, Block> RESONATOR = BLOCKS.register("resonator",
            () -> new ResonatorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F, 6.0F)
                    .sound(SoundType.METAL)));

    /** Glimmer Pod — glowing mushroom that stores 2000 Radiance. */
    public static final DeferredHolder<Block, Block> GLIMMER_POD = BLOCKS.register("glimmer_pod",
            () -> new GlimmerPodBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(1.5F, 3.0F)
                    .sound(SoundType.WOOD)
                    .lightLevel(state -> 7)));

    /** Lightvine — the Radiance conduit. */
    public static final DeferredHolder<Block, Block> LIGHTVINE = BLOCKS.register("lightvine",
            () -> new LightvineBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_CYAN)
                    .strength(0.6F)
                    .sound(SoundType.GRASS)
                    .noOcclusion()
                    .isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos) -> false)
                    .pushReaction(PushReaction.DESTROY)
                    .lightLevel(state -> 4)));

    /** Firefly Lantern — consumes 0.5 Radiance/s to glow and restore Bloom. */
    public static final DeferredHolder<Block, Block> FIREFLY_LANTERN = BLOCKS.register("firefly_lantern",
            () -> new FireflyLanternBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(0.8F)
                    .sound(SoundType.METAL)
                    .lightLevel(state -> state.getValue(FireflyLanternBlock.LIT) ? 15 : 0)));

    /** Chimebell — clean, slow Hum -> Radiance converter (living resonator). */
    public static final DeferredHolder<Block, Block> CHIMEBELL = BLOCKS.register("chimebell",
            () -> new ChimebellBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .noCollission()
                    .randomTicks()
                    .instabreak()
                    .sound(SoundType.CROP)
                    .pushReaction(PushReaction.DESTROY)
                    .lightLevel(state -> state.getValue(ChimebellBlock.AGE) >= ChimebellBlock.MAX_AGE ? 8 : 0)));

    /** Ash Lily — eats Gray and restores Bloom. */
    public static final DeferredHolder<Block, Block> ASH_LILY = BLOCKS.register("ash_lily",
            () -> new AshLilyBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .noCollission()
                    .randomTicks()
                    .instabreak()
                    .sound(SoundType.CROP)
                    .pushReaction(PushReaction.DESTROY)
                    .lightLevel(state -> state.getValue(AshLilyBlock.AGE) >= AshLilyBlock.MAX_AGE ? 4 : 0)));

    // ---------------------------------------------------------------------
    // Tulip Mill & Turbine Tulip (M4)
    // ---------------------------------------------------------------------

    /** Turbine Tulip — a living flower grown from a bulb; its bloom is the living core of the Tulip Mill. */
    public static final DeferredHolder<Block, Block> TURBINE_TULIP = BLOCKS.register("turbine_tulip",
            () -> new TurbineTulipBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .noCollission()
                    .randomTicks()
                    .instabreak()
                    .sound(SoundType.CROP)
                    .pushReaction(PushReaction.DESTROY)
                    .lightLevel(state -> state.getValue(TurbineTulipBlock.AGE) >= TurbineTulipBlock.MAX_AGE ? 6 : 0)));

    /** Tulip Mill — the hero machine: Hum + water + Turbine Tulip -> 2 Radiance/s, clean. */
    public static final DeferredHolder<Block, Block> TULIP_MILL = BLOCKS.register("tulip_mill",
            () -> new TulipMillBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.0F, 6.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()));

    // ---------------------------------------------------------------------
    // Logistics (M5)
    // ---------------------------------------------------------------------

    /** Root Pipe — living wooden item pipe with a ghost filter (see RootPipeBlockEntity). */
    public static final DeferredHolder<Block, Block> ROOT_PIPE = BLOCKS.register("root_pipe",
            () -> new RootPipeBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(0.6F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos) -> false)
                    .pushReaction(PushReaction.DESTROY)));

    // ---------------------------------------------------------------------
    // Garden Automaton (M6)
    // ---------------------------------------------------------------------

    /** Garden Automaton — harvests and replants flowers/crops in an 11x7x11 area for Hum. */
    public static final DeferredHolder<Block, Block> GARDEN_AUTOMATON = BLOCKS.register("garden_automaton",
            () -> new GardenAutomatonBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(3.0F, 6.0F)
                    .sound(SoundType.WOOD)));

    // ---------------------------------------------------------------------
    // Story Spinner (M7)
    // ---------------------------------------------------------------------

    /** Story Spinner — weaves 2 motifs + 200 Hum + 100 Radiance into a tale in 10 seconds. */
    public static final DeferredHolder<Block, Block> STORY_SPINNER = BLOCKS.register("story_spinner",
            () -> new StorySpinnerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(3.0F, 6.0F)
                    .sound(SoundType.WOOD)));

    // ---------------------------------------------------------------------
    // Forgotten Workshop arena & Gray King (M9)
    // ---------------------------------------------------------------------

    /** Workshop Core — insert a Radiance Crystal to awaken the Gray King. */
    public static final DeferredHolder<Block, Block> WORKSHOP_CORE = BLOCKS.register("workshop_core",
            () -> new WorkshopCoreBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .requiresCorrectToolForDrops()
                    .strength(4.0F, 8.0F)
                    .sound(SoundType.AMETHYST)
                    .lightLevel(state -> state.getValue(WorkshopCoreBlock.ACTIVE) ? 12 : 4)));

    /** Heart Flower — arena flower that lights up when fed Hum/Radiance or cleansed with Purifying Dust. */
    public static final DeferredHolder<Block, Block> HEART_FLOWER = BLOCKS.register("heart_flower",
            () -> new HeartFlowerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .noCollission()
                    .noOcclusion()
                    .isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos) -> false)
                    .strength(0.8F)
                    .sound(SoundType.CROP)
                    .pushReaction(PushReaction.DESTROY)
                    .lightLevel(state -> state.getValue(HeartFlowerBlock.LIT) ? 13 : 2)));

    // ---------------------------------------------------------------------
    // Fairytale building blocks (M11): violet shingle roofs & blue-grey tower bricks
    // ---------------------------------------------------------------------

    /** Amethyst Shingles — violet-magenta roof tiles for fairytale towers and cottages. */
    public static final DeferredHolder<Block, Block> AMETHYST_SHINGLES = BLOCKS.register("amethyst_shingles",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(2.0F, 3.0F)
                    .sound(SoundType.AMETHYST)));

    public static final DeferredHolder<Block, Block> AMETHYST_SHINGLE_STAIRS = BLOCKS.register("amethyst_shingle_stairs",
            () -> new StairBlock(AMETHYST_SHINGLES.get().defaultBlockState(),
                    BlockBehaviour.Properties.ofFullCopy(AMETHYST_SHINGLES.get())));

    public static final DeferredHolder<Block, Block> AMETHYST_SHINGLE_SLAB = BLOCKS.register("amethyst_shingle_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(AMETHYST_SHINGLES.get())));

    /** Tower Bricks — blue-grey stone bricks of the Singing Forest towers. */
    public static final DeferredHolder<Block, Block> TOWER_BRICKS = BLOCKS.register("tower_bricks",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.STONE)
                    .requiresCorrectToolForDrops()
                    .strength(2.5F, 6.0F)
                    .sound(SoundType.STONE)));

    public static final DeferredHolder<Block, Block> TOWER_BRICK_STAIRS = BLOCKS.register("tower_brick_stairs",
            () -> new StairBlock(TOWER_BRICKS.get().defaultBlockState(),
                    BlockBehaviour.Properties.ofFullCopy(TOWER_BRICKS.get())));

    public static final DeferredHolder<Block, Block> TOWER_BRICK_SLAB = BLOCKS.register("tower_brick_slab",
            () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(TOWER_BRICKS.get())));

    // ---------------------------------------------------------------------
    // Hum machines (M2)
    // ---------------------------------------------------------------------

    /** Hand Crank — right-click to push 20 Hum into an adjacent Flywheel or Copper Vein. */
    public static final DeferredHolder<Block, Block> HAND_CRANK = BLOCKS.register("hand_crank",
            () -> new HandCrankBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .strength(2.0F, 3.0F)
                    .sound(SoundType.WOOD)));

    /** Windmill — passive Hum generator: 2 Hum/s with open sky, doubled above y=120. */
    public static final DeferredHolder<Block, Block> WINDMILL = BLOCKS.register("windmill",
            () -> new WindmillBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WOOD)
                    .instrument(NoteBlockInstrument.BASS)
                    .strength(2.0F, 3.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()));

    /** Flywheel — a 4000-Hum buffer. */
    public static final DeferredHolder<Block, Block> FLYWHEEL = BLOCKS.register("flywheel",
            () -> new FlywheelBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F, 6.0F)
                    .sound(SoundType.METAL)));

    /** Copper Vein — the first Hum conduit. */
    public static final DeferredHolder<Block, Block> COPPER_VEIN = BLOCKS.register("copper_vein",
            () -> new CopperVeinBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_ORANGE)
                    .strength(0.8F)
                    .sound(SoundType.COPPER)
                    .noOcclusion()
                    .isSuffocating((state, level, pos) -> false)
                    .isViewBlocking((state, level, pos) -> false)
                    .pushReaction(PushReaction.DESTROY)));

    private ModBlocks() {
    }
}
