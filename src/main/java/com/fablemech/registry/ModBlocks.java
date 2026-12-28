package com.fablemech.registry;

import com.fablemech.Fablemech;
import com.fablemech.block.CopperVeinBlock;
import com.fablemech.block.FlywheelBlock;
import com.fablemech.block.GlowbloomBlock;
import com.fablemech.block.HandCrankBlock;
import com.fablemech.block.WindmillBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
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

    /** Glowbloom — crop-like flower with four growth stages. */
    public static final DeferredHolder<Block, Block> GLOWBLOOM = BLOCKS.register("glowbloom",
            () -> new GlowbloomBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .noCollission()
                    .randomTicks()
                    .instabreak()
                    .sound(SoundType.CROP)
                    .pushReaction(PushReaction.DESTROY)));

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
                    .sound(SoundType.WOOD)));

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
