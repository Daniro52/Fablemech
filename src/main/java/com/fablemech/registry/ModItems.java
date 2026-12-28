package com.fablemech.registry;

import com.fablemech.Fablemech;
import com.fablemech.item.BookOfWondersItem;
import com.fablemech.item.GnomeFilterItem;
import com.fablemech.item.GraftItem;
import com.fablemech.item.LightvineSpoolItem;
import com.fablemech.item.LivingToolItem;
import com.fablemech.item.LoreItem;
import com.fablemech.item.PurifyingDustItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DoubleHighBlockItem;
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

    public static final DeferredHolder<Item, Item> AMBER_LEAVES_ITEM = ITEMS.register("amber_leaves",
            () -> new BlockItem(ModBlocks.AMBER_LEAVES.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> EMBER_LEAVES_ITEM = ITEMS.register("ember_leaves",
            () -> new BlockItem(ModBlocks.EMBER_LEAVES.get(), new Item.Properties()));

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

    /** Lightvine Spool — connects two Lightvine anchors with a sagging magical vine (M12). */
    public static final DeferredHolder<Item, Item> LIGHTVINE_SPOOL = ITEMS.register("lightvine_spool",
            () -> new LightvineSpoolItem(new Item.Properties().stacksTo(1)));

    /** Gnome Filter — reusable multi-item filter for Root Pipe EXTRACT ends (M12). */
    public static final DeferredHolder<Item, Item> GNOME_FILTER = ITEMS.register("gnome_filter",
            () -> new GnomeFilterItem(new Item.Properties().stacksTo(1)));

    // Garden Automaton (M6)
    public static final DeferredHolder<Item, Item> GARDEN_AUTOMATON_ITEM = ITEMS.register("garden_automaton",
            () -> new BlockItem(ModBlocks.GARDEN_AUTOMATON.get(), new Item.Properties()));

    // ---------------------------------------------------------------------
    // Book of Wonders, motifs, tales & story recipes (M7)
    // ---------------------------------------------------------------------

    /** Book of Wonders — quest book, motif journal and codex in one. */
    public static final DeferredHolder<Item, Item> BOOK_OF_WONDERS = ITEMS.register("book_of_wonders",
            () -> new BookOfWondersItem(new Item.Properties().stacksTo(1)));

    /** Motif of the Sprout — first Glowbloom harvested / planted. */
    public static final DeferredHolder<Item, Item> MOTIF_SPROUT = ITEMS.register("motif_sprout",
            () -> new Item(new Item.Properties().stacksTo(1)));

    /** Motif of the Hum — first Hum obtained (Hand Crank or generator). */
    public static final DeferredHolder<Item, Item> MOTIF_HUM = ITEMS.register("motif_hum",
            () -> new Item(new Item.Properties().stacksTo(1)));

    /** Motif of the Gray — first Ash Lily / Chimebell obtained. */
    public static final DeferredHolder<Item, Item> MOTIF_GRAY = ITEMS.register("motif_gray",
            () -> new Item(new Item.Properties().stacksTo(1)));

    /** Motif of the Wind — first Tulip Mill built or fresh Turbine Tulip harvested. */
    public static final DeferredHolder<Item, Item> MOTIF_WIND = ITEMS.register("motif_wind",
            () -> new Item(new Item.Properties().stacksTo(1)));

    /** Tale of the First Sprout [sprout + hum] — reveals the Radiance Crystal recipe. */
    public static final DeferredHolder<Item, Item> TALE_FIRST_SPROUT = ITEMS.register("tale_first_sprout",
            () -> new Item(new Item.Properties().stacksTo(1)));

    /** Tale of the Gray Haze [gray + sprout] — reveals the Purifying Dust recipe. */
    public static final DeferredHolder<Item, Item> TALE_GRAY_HAZE = ITEMS.register("tale_gray_haze",
            () -> new Item(new Item.Properties().stacksTo(1)));

    /** Tale of the Wind and the Tulip [wind + hum] — reveals the Crystal Tulip recipe. */
    public static final DeferredHolder<Item, Item> TALE_WIND_TULIP = ITEMS.register("tale_wind_tulip",
            () -> new Item(new Item.Properties().stacksTo(1)));

    /** Radiance Crystal — crystallised Radiance (Glowbloom petals + amethyst). */
    public static final DeferredHolder<Item, Item> RADIANCE_CRYSTAL = ITEMS.register("radiance_crystal",
            () -> new Item(new Item.Properties()));

    /** Purifying Dust — right-click to clean up to 5 Gray and restore 3 Bloom in the current chunk. */
    public static final DeferredHolder<Item, Item> PURIFYING_DUST = ITEMS.register("purifying_dust",
            () -> new PurifyingDustItem(new Item.Properties()));

    /** Crystal Tulip — a crystal-and-living-tulip charm (crafting component for future upgrades). */
    public static final DeferredHolder<Item, Item> CRYSTAL_TULIP = ITEMS.register("crystal_tulip",
            () -> new Item(new Item.Properties()));

    // Story Spinner block item
    public static final DeferredHolder<Item, Item> STORY_SPINNER_ITEM = ITEMS.register("story_spinner",
            () -> new BlockItem(ModBlocks.STORY_SPINNER.get(), new Item.Properties()));

    // ---------------------------------------------------------------------
    // Living Tool & grafts (M8)
    // ---------------------------------------------------------------------

    /** Living Tool — wrench/staff hybrid: modes toggled with right-click in the air, grafts via crafting. */
    public static final DeferredHolder<Item, Item> LIVING_TOOL = ITEMS.register("living_tool",
            () -> new LivingToolItem(new Item.Properties()));

    /** Graft of Light — magic graft for the Living Tool (wider, stronger, longer-glowing staff impulse). */
    public static final DeferredHolder<Item, Item> GRAFT_LIGHT = ITEMS.register("graft_light",
            () -> new GraftItem(new Item.Properties(), "tooltip.fablemech.graft.light"));

    /** Module of Haste — tech module for the Living Tool (+50% mining speed). */
    public static final DeferredHolder<Item, Item> MODULE_HASTE = ITEMS.register("module_haste",
            () -> new GraftItem(new Item.Properties(), "tooltip.fablemech.module.haste"));

    // ---------------------------------------------------------------------
    // Forgotten Workshop arena & Gray King (M9)
    // ---------------------------------------------------------------------

    /** Workshop Core block item — awakens the Gray King when fed a Radiance Crystal. */
    public static final DeferredHolder<Item, Item> WORKSHOP_CORE_ITEM = ITEMS.register("workshop_core",
            () -> new BlockItem(ModBlocks.WORKSHOP_CORE.get(), new Item.Properties()));

    /** Heart Flower block item. */
    public static final DeferredHolder<Item, Item> HEART_FLOWER_ITEM = ITEMS.register("heart_flower",
            () -> new BlockItem(ModBlocks.HEART_FLOWER.get(), new Item.Properties()));

    /** Motif of the Crown — dropped by the Gray King. */
    public static final DeferredHolder<Item, Item> MOTIF_CROWN = ITEMS.register("motif_crown",
            () -> new Item(new Item.Properties().stacksTo(1)));

    /** Crown Seed — a dormant seed from the Gray King's crown, a hook for future chapters. */
    public static final DeferredHolder<Item, Item> CROWN_SEED = ITEMS.register("crown_seed",
            () -> new LoreItem(new Item.Properties(), "tooltip.fablemech.crown_seed"));

    // ---------------------------------------------------------------------
    // Fairytale building blocks (M11)
    // ---------------------------------------------------------------------

    public static final DeferredHolder<Item, Item> STARWOOD_STAIRS_ITEM = ITEMS.register("starwood_stairs",
            () -> new BlockItem(ModBlocks.STARWOOD_STAIRS.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> STARWOOD_SLAB_ITEM = ITEMS.register("starwood_slab",
            () -> new BlockItem(ModBlocks.STARWOOD_SLAB.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> STARWOOD_DOOR_ITEM = ITEMS.register("starwood_door",
            () -> new DoubleHighBlockItem(ModBlocks.STARWOOD_DOOR.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> AMETHYST_SHINGLES_ITEM = ITEMS.register("amethyst_shingles",
            () -> new BlockItem(ModBlocks.AMETHYST_SHINGLES.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> AMETHYST_SHINGLE_STAIRS_ITEM = ITEMS.register("amethyst_shingle_stairs",
            () -> new BlockItem(ModBlocks.AMETHYST_SHINGLE_STAIRS.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> AMETHYST_SHINGLE_SLAB_ITEM = ITEMS.register("amethyst_shingle_slab",
            () -> new BlockItem(ModBlocks.AMETHYST_SHINGLE_SLAB.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> TOWER_BRICKS_ITEM = ITEMS.register("tower_bricks",
            () -> new BlockItem(ModBlocks.TOWER_BRICKS.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> TOWER_BRICK_STAIRS_ITEM = ITEMS.register("tower_brick_stairs",
            () -> new BlockItem(ModBlocks.TOWER_BRICK_STAIRS.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> TOWER_BRICK_SLAB_ITEM = ITEMS.register("tower_brick_slab",
            () -> new BlockItem(ModBlocks.TOWER_BRICK_SLAB.get(), new Item.Properties()));

    private ModItems() {
    }
}
