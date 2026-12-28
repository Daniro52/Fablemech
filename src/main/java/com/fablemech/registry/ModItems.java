package com.fablemech.registry;

import com.fablemech.Fablemech;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Item registry for Fablemech.
 */
public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, Fablemech.MOD_ID);

    // ---------------------------------------------------------------------
    // Metals & ores
    // ---------------------------------------------------------------------

    /** Brass ingot — real-world alloy: copper + zinc (2:1), crafted as 3 ingots. */
    public static final DeferredHolder<Item, Item> BRASS_INGOT = ITEMS.register("brass_ingot",
            () -> new Item(new Item.Properties()));

    /** Brass gear — the first mechanical component, shaped from brass ingots. */
    public static final DeferredHolder<Item, Item> BRASS_GEAR = ITEMS.register("brass_gear",
            () -> new Item(new Item.Properties()));

    /** Raw zinc — drops from zinc ore, smelts into a zinc ingot. */
    public static final DeferredHolder<Item, Item> RAW_ZINC = ITEMS.register("raw_zinc",
            () -> new Item(new Item.Properties()));

    /** Zinc ingot — smelted from raw zinc; alloyed with copper to make brass. */
    public static final DeferredHolder<Item, Item> ZINC_INGOT = ITEMS.register("zinc_ingot",
            () -> new Item(new Item.Properties()));

    // ---------------------------------------------------------------------
    // Starwood
    // ---------------------------------------------------------------------

    /** Starwood sapling item — places the sapling block. */
    public static final DeferredHolder<Item, Item> STARWOOD_SAPLING_ITEM = ITEMS.register("starwood_sapling",
            () -> new BlockItem(ModBlocks.STARWOOD_SAPLING.get(), new Item.Properties()));

    // ---------------------------------------------------------------------
    // Glowbloom
    // ---------------------------------------------------------------------

    /** Glowbloom seeds — place the flower on dirt/grass/farmland. */
    public static final DeferredHolder<Item, Item> GLOWBLOOM_SEEDS = ITEMS.register("glowbloom_seeds",
            () -> new ItemNameBlockItem(ModBlocks.GLOWBLOOM.get(), new Item.Properties()));

    /** Glowbloom petals — harvested from a mature flower; used in magical recipes. */
    public static final DeferredHolder<Item, Item> GLOWBLOOM_PETALS = ITEMS.register("glowbloom_petals",
            () -> new Item(new Item.Properties()));

    /** Amethyst lens — Glowbloom petals grown around an amethyst shard; the heart of the Resonator. */
    public static final DeferredHolder<Item, Item> AMETHYST_LENS = ITEMS.register("amethyst_lens",
            () -> new Item(new Item.Properties()));

    /** Ash Lily seeds — place an Ash Lily, the cleaner of the Gray. */
    public static final DeferredHolder<Item, Item> ASH_LILY_SEEDS = ITEMS.register("ash_lily_seeds",
            () -> new ItemNameBlockItem(ModBlocks.ASH_LILY.get(), new Item.Properties()));

    /** Chimebell seeds — place a Chimebell, the living Hum-to-Radiance converter. */
    public static final DeferredHolder<Item, Item> CHIMEBELL_SEEDS = ITEMS.register("chimebell_seeds",
            () -> new ItemNameBlockItem(ModBlocks.CHIMEBELL.get(), new Item.Properties()));

    // Tulip Mill & Turbine Tulip (M4)
    /** Turbine bulb — plant it to grow a Turbine Tulip. */
    public static final DeferredHolder<Item, Item> TURBINE_BULB = ITEMS.register("turbine_bulb",
            () -> new ItemNameBlockItem(ModBlocks.TURBINE_TULIP.get(), new Item.Properties()));

    /** Turbine Tulip — the fresh living core harvested from a mature Turbine Tulip plant. */
    public static final DeferredHolder<Item, Item> TURBINE_TULIP = ITEMS.register("turbine_tulip",
            () -> new Item(new Item.Properties()));

    /** Wilted Tulip — a living core that stood without water or in a too-gray chunk; revive it with petals. */
    public static final DeferredHolder<Item, Item> WILTED_TULIP = ITEMS.register("wilted_tulip",
            () -> new Item(new Item.Properties()));

    // ---------------------------------------------------------------------
    // Block items
    // ---------------------------------------------------------------------

    public static final DeferredHolder<Item, Item> BRASS_BLOCK_ITEM = ITEMS.register("brass_block",
            () -> new BlockItem(ModBlocks.BRASS_BLOCK.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> ZINC_ORE_ITEM = ITEMS.register("zinc_ore",
            () -> new BlockItem(ModBlocks.ZINC_ORE.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> DEEPSLATE_ZINC_ORE_ITEM = ITEMS.register("deepslate_zinc_ore",
            () -> new BlockItem(ModBlocks.DEEPSLATE_ZINC_ORE.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> ZINC_BLOCK_ITEM = ITEMS.register("zinc_block",
            () -> new BlockItem(ModBlocks.ZINC_BLOCK.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> RAW_ZINC_BLOCK_ITEM = ITEMS.register("raw_zinc_block",
            () -> new BlockItem(ModBlocks.RAW_ZINC_BLOCK.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> STARWOOD_LOG_ITEM = ITEMS.register("starwood_log",
            () -> new BlockItem(ModBlocks.STARWOOD_LOG.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> STARWOOD_WOOD_ITEM = ITEMS.register("starwood_wood",
            () -> new BlockItem(ModBlocks.STARWOOD_WOOD.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> STARWOOD_PLANKS_ITEM = ITEMS.register("starwood_planks",
            () -> new BlockItem(ModBlocks.STARWOOD_PLANKS.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> STARWOOD_LEAVES_ITEM = ITEMS.register("starwood_leaves",
            () -> new BlockItem(ModBlocks.STARWOOD_LEAVES.get(), new Item.Properties()));

    // Hum machines (M2)
    public static final DeferredHolder<Item, Item> HAND_CRANK_ITEM = ITEMS.register("hand_crank",
            () -> new BlockItem(ModBlocks.HAND_CRANK.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> WINDMILL_ITEM = ITEMS.register("windmill",
            () -> new BlockItem(ModBlocks.WINDMILL.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> FLYWHEEL_ITEM = ITEMS.register("flywheel",
            () -> new BlockItem(ModBlocks.FLYWHEEL.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> COPPER_VEIN_ITEM = ITEMS.register("copper_vein",
            () -> new BlockItem(ModBlocks.COPPER_VEIN.get(), new Item.Properties()));

    // Radiance machines & flowers (M3)
    public static final DeferredHolder<Item, Item> RESONATOR_ITEM = ITEMS.register("resonator",
            () -> new BlockItem(ModBlocks.RESONATOR.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> GLIMMER_POD_ITEM = ITEMS.register("glimmer_pod",
            () -> new BlockItem(ModBlocks.GLIMMER_POD.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> LIGHTVINE_ITEM = ITEMS.register("lightvine",
            () -> new BlockItem(ModBlocks.LIGHTVINE.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> FIREFLY_LANTERN_ITEM = ITEMS.register("firefly_lantern",
            () -> new BlockItem(ModBlocks.FIREFLY_LANTERN.get(), new Item.Properties()));

    // Tulip Mill (M4)
    public static final DeferredHolder<Item, Item> TULIP_MILL_ITEM = ITEMS.register("tulip_mill",
            () -> new BlockItem(ModBlocks.TULIP_MILL.get(), new Item.Properties()));

    // Logistics (M5)
    public static final DeferredHolder<Item, Item> ROOT_PIPE_ITEM = ITEMS.register("root_pipe",
            () -> new BlockItem(ModBlocks.ROOT_PIPE.get(), new Item.Properties()));

    // Garden Automaton (M6)
    public static final DeferredHolder<Item, Item> GARDEN_AUTOMATON_ITEM = ITEMS.register("garden_automaton",
            () -> new BlockItem(ModBlocks.GARDEN_AUTOMATON.get(), new Item.Properties()));

    private ModItems() {
    }
}
