package com.fablemech.datagen;

import com.fablemech.Fablemech;
import com.fablemech.registry.ModBlocks;
import com.fablemech.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.concurrent.CompletableFuture;

/**
 * Recipe generation.
 * <p>
 * Design rule: if an alloy exists in the real world, its recipe uses the real component metals
 * in a ratio close to the real one. Brass is copper + zinc (roughly 2:1), so 2 copper ingots +
 * 1 zinc ingot give 3 brass ingots — no magic ingredients in mundane metallurgy.
 */
public final class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        // -----------------------------------------------------------------
        // Brass & zinc
        // -----------------------------------------------------------------

        // Brass: 2 copper ingots + 1 zinc ingot -> 3 brass ingots (real brass is about 2:1 copper/zinc)
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BRASS_INGOT.get(), 3)
                .requires(Items.COPPER_INGOT, 2)
                .requires(ModItems.ZINC_INGOT.get())
                .unlockedBy("has_zinc_ingot", has(ModItems.ZINC_INGOT.get()))
                .save(output);

        // Brass block: 3x3 brass ingots
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.BRASS_BLOCK.get())
                .pattern("BBB")
                .pattern("BBB")
                .pattern("BBB")
                .define('B', ModItems.BRASS_INGOT.get())
                .unlockedBy("has_brass_ingot", has(ModItems.BRASS_INGOT.get()))
                .save(output);

        // 9 brass ingots back from a brass block
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BRASS_INGOT.get(), 9)
                .requires(ModBlocks.BRASS_BLOCK.get())
                .unlockedBy("has_brass_block", has(ModBlocks.BRASS_BLOCK.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(Fablemech.MOD_ID, "brass_ingot_from_brass_block"));

        // Brass gear: 4 brass ingots around an empty hub (a gear with a hole, no magic ingredients)
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BRASS_GEAR.get())
                .pattern(" B ")
                .pattern("B B")
                .pattern(" B ")
                .define('B', ModItems.BRASS_INGOT.get())
                .unlockedBy("has_brass_ingot", has(ModItems.BRASS_INGOT.get()))
                .save(output);

        // Block of zinc: 3x3 zinc ingots, and back
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.ZINC_BLOCK.get())
                .pattern("ZZZ")
                .pattern("ZZZ")
                .pattern("ZZZ")
                .define('Z', ModItems.ZINC_INGOT.get())
                .unlockedBy("has_zinc_ingot", has(ModItems.ZINC_INGOT.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ZINC_INGOT.get(), 9)
                .requires(ModBlocks.ZINC_BLOCK.get())
                .unlockedBy("has_zinc_block", has(ModBlocks.ZINC_BLOCK.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(Fablemech.MOD_ID, "zinc_ingot_from_zinc_block"));

        // Block of raw zinc: 3x3 raw zinc, and back
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RAW_ZINC_BLOCK.get())
                .pattern("RRR")
                .pattern("RRR")
                .pattern("RRR")
                .define('R', ModItems.RAW_ZINC.get())
                .unlockedBy("has_raw_zinc", has(ModItems.RAW_ZINC.get()))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.RAW_ZINC.get(), 9)
                .requires(ModBlocks.RAW_ZINC_BLOCK.get())
                .unlockedBy("has_raw_zinc_block", has(ModBlocks.RAW_ZINC_BLOCK.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(Fablemech.MOD_ID, "raw_zinc_from_raw_zinc_block"));

        // Smelting and blasting raw zinc into zinc ingots
        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.RAW_ZINC.get()), RecipeCategory.MISC,
                        ModItems.ZINC_INGOT.get(), 0.7F, 200)
                .unlockedBy("has_raw_zinc", has(ModItems.RAW_ZINC.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(Fablemech.MOD_ID, "zinc_ingot_from_smelting_raw_zinc"));

        SimpleCookingRecipeBuilder.blasting(Ingredient.of(ModItems.RAW_ZINC.get()), RecipeCategory.MISC,
                        ModItems.ZINC_INGOT.get(), 0.7F, 100)
                .unlockedBy("has_raw_zinc", has(ModItems.RAW_ZINC.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(Fablemech.MOD_ID, "zinc_ingot_from_blasting_raw_zinc"));

        // -----------------------------------------------------------------
        // Starwood wood family
        // -----------------------------------------------------------------

        // Starwood planks from a starwood log
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.STARWOOD_PLANKS.get(), 4)
                .requires(ModBlocks.STARWOOD_LOG.get())
                .unlockedBy("has_starwood_log", has(ModBlocks.STARWOOD_LOG.get()))
                .save(output);

        // Starwood wood: 2x2 logs -> 3 wood
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.STARWOOD_WOOD.get(), 3)
                .pattern("LL")
                .pattern("LL")
                .define('L', ModBlocks.STARWOOD_LOG.get())
                .unlockedBy("has_starwood_log", has(ModBlocks.STARWOOD_LOG.get()))
                .save(output);

        // Starwood planks from starwood wood
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.STARWOOD_PLANKS.get(), 4)
                .requires(ModBlocks.STARWOOD_WOOD.get())
                .unlockedBy("has_starwood_wood", has(ModBlocks.STARWOOD_WOOD.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(Fablemech.MOD_ID, "starwood_planks_from_starwood_wood"));

        // -----------------------------------------------------------------
        // Hum machines (M2)
        // -----------------------------------------------------------------

        // Hand Crank: brass gear + brass handle (ingot) on a Starwood plank base
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.HAND_CRANK_ITEM.get())
                .pattern("BG")
                .pattern("PP")
                .define('B', ModItems.BRASS_INGOT.get())
                .define('G', ModItems.BRASS_GEAR.get())
                .define('P', ModBlocks.STARWOOD_PLANKS.get())
                .unlockedBy("has_brass_gear", has(ModItems.BRASS_GEAR.get()))
                .save(output);

        // Windmill: four Starwood sail planks around a brass gear
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.WINDMILL_ITEM.get())
                .pattern("P P")
                .pattern(" G ")
                .pattern("P P")
                .define('P', ModBlocks.STARWOOD_PLANKS.get())
                .define('G', ModItems.BRASS_GEAR.get())
                .unlockedBy("has_brass_gear", has(ModItems.BRASS_GEAR.get()))
                .save(output);

        // Flywheel: four brass weights around a brass gear
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.FLYWHEEL_ITEM.get())
                .pattern("B B")
                .pattern(" G ")
                .pattern("B B")
                .define('B', ModItems.BRASS_INGOT.get())
                .define('G', ModItems.BRASS_GEAR.get())
                .unlockedBy("has_brass_gear", has(ModItems.BRASS_GEAR.get()))
                .save(output);

        // Copper Vein: one copper ingot is drawn into three cable segments
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.COPPER_VEIN_ITEM.get(), 3)
                .requires(Items.COPPER_INGOT)
                .unlockedBy("has_copper_ingot", has(Items.COPPER_INGOT))
                .save(output);

        // -----------------------------------------------------------------
        // Radiance machines & flowers (M3)
        // -----------------------------------------------------------------

        // Amethyst Lens: an amethyst shard grown with two Glowbloom petals
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.AMETHYST_LENS.get())
                .requires(Items.AMETHYST_SHARD)
                .requires(ModItems.GLOWBLOOM_PETALS.get(), 2)
                .unlockedBy("has_glowbloom_petals", has(ModItems.GLOWBLOOM_PETALS.get()))
                .save(output);

        // Resonator: brass casing + copper coils + brass gears around an Amethyst Lens
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.RESONATOR_ITEM.get())
                .pattern("BCB")
                .pattern("GLG")
                .pattern("BCB")
                .define('B', ModItems.BRASS_INGOT.get())
                .define('C', Items.COPPER_INGOT)
                .define('G', ModItems.BRASS_GEAR.get())
                .define('L', ModItems.AMETHYST_LENS.get())
                .unlockedBy("has_amethyst_lens", has(ModItems.AMETHYST_LENS.get()))
                .save(output);

        // Glimmer Pod: Starwood planks, a brass ring and Glowbloom petals
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.GLIMMER_POD_ITEM.get())
                .requires(ModBlocks.STARWOOD_PLANKS.get(), 2)
                .requires(ModItems.GLOWBLOOM_PETALS.get())
                .requires(ModItems.BRASS_INGOT.get())
                .unlockedBy("has_glowbloom_petals", has(ModItems.GLOWBLOOM_PETALS.get()))
                .save(output);

        // Lightvine: living Starwood leaves woven with Glowbloom petals
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.LIGHTVINE_ITEM.get(), 3)
                .requires(ModBlocks.STARWOOD_LEAVES.get())
                .requires(ModItems.GLOWBLOOM_PETALS.get())
                .unlockedBy("has_glowbloom_petals", has(ModItems.GLOWBLOOM_PETALS.get()))
                .save(output);

        // Firefly Lantern: a glass jar with a brass lid, filled with Glowbloom petals
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.FIREFLY_LANTERN_ITEM.get())
                .requires(Items.GLASS)
                .requires(ModItems.BRASS_INGOT.get())
                .requires(ModItems.GLOWBLOOM_PETALS.get(), 2)
                .unlockedBy("has_glowbloom_petals", has(ModItems.GLOWBLOOM_PETALS.get()))
                .save(output);

        // Ash Lily seeds: Glowbloom seeds crossed with charcoal (temporary recipe until the Gray Glade)
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ASH_LILY_SEEDS.get(), 2)
                .requires(ModItems.GLOWBLOOM_SEEDS.get())
                .requires(Items.CHARCOAL)
                .unlockedBy("has_glowbloom_seeds", has(ModItems.GLOWBLOOM_SEEDS.get()))
                .save(output);

        // Chimebell seeds: Glowbloom seeds grafted onto a brass gear (temporary recipe until the Forgotten Workshop)
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.CHIMEBELL_SEEDS.get(), 2)
                .requires(ModItems.GLOWBLOOM_SEEDS.get())
                .requires(ModItems.BRASS_GEAR.get())
                .unlockedBy("has_brass_gear", has(ModItems.BRASS_GEAR.get()))
                .save(output);

        // -----------------------------------------------------------------
        // Tulip Mill & Turbine Tulip (M4)
        // -----------------------------------------------------------------

        // Turbine bulbs: Glowbloom seeds with a brass ingot (temporary recipe until the Forgotten Workshop)
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.TURBINE_BULB.get(), 2)
                .requires(ModItems.GLOWBLOOM_SEEDS.get())
                .requires(ModItems.BRASS_INGOT.get())
                .unlockedBy("has_brass_ingot", has(ModItems.BRASS_INGOT.get()))
                .save(output);

        // Tulip Mill: a brass-and-wood housing with two gears, copper coils and a Starwood frame
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.TULIP_MILL_ITEM.get())
                .pattern("BGB")
                .pattern("PCP")
                .pattern("BGB")
                .define('B', ModItems.BRASS_INGOT.get())
                .define('G', ModItems.BRASS_GEAR.get())
                .define('P', ModBlocks.STARWOOD_PLANKS.get())
                .define('C', Items.COPPER_INGOT)
                .unlockedBy("has_brass_gear", has(ModItems.BRASS_GEAR.get()))
                .save(output);

        // Reviving a Wilted Tulip with Glowbloom petals (temporary recipe until the Story Spinner, M7)
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.TURBINE_TULIP.get())
                .requires(ModItems.WILTED_TULIP.get())
                .requires(ModItems.GLOWBLOOM_PETALS.get())
                .unlockedBy("has_wilted_tulip", has(ModItems.WILTED_TULIP.get()))
                .save(output, ResourceLocation.fromNamespaceAndPath(Fablemech.MOD_ID, "turbine_tulip_from_wilted_tulip"));

        // -----------------------------------------------------------------
        // Logistics (M5)
        // -----------------------------------------------------------------

        // Root Pipes: Starwood planks wrapped around a copper core -> 3 pipes
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ROOT_PIPE_ITEM.get(), 3)
                .requires(ModBlocks.STARWOOD_PLANKS.get())
                .requires(Items.COPPER_INGOT)
                .unlockedBy("has_copper_ingot", has(Items.COPPER_INGOT))
                .save(output);

        // Gnome Filter: brass gear and ingots around an amethyst shard
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.GNOME_FILTER.get())
                .pattern(" G ")
                .pattern("BAB")
                .pattern(" G ")
                .define('G', ModItems.BRASS_GEAR.get())
                .define('B', ModItems.BRASS_INGOT.get())
                .define('A', Items.AMETHYST_SHARD)
                .unlockedBy("has_brass_gear", has(ModItems.BRASS_GEAR.get()))
                .save(output);

        // Lightvine Spool: brass frame, gear and glowbloom petals wound around a spool
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.LIGHTVINE_SPOOL.get())
                .pattern(" B ")
                .pattern("BGB")
                .pattern(" P ")
                .define('B', ModItems.BRASS_INGOT.get())
                .define('G', ModItems.BRASS_GEAR.get())
                .define('P', ModItems.GLOWBLOOM_PETALS.get())
                .unlockedBy("has_glowbloom_petals", has(ModItems.GLOWBLOOM_PETALS.get()))
                .save(output);

        // -----------------------------------------------------------------
        // Garden Automaton (M6)
        // -----------------------------------------------------------------

        // Garden Automaton: a brass-and-wood garden helper built around a hopper
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.GARDEN_AUTOMATON_ITEM.get())
                .pattern("PGP")
                .pattern("BHB")
                .pattern("PCP")
                .define('P', ModBlocks.STARWOOD_PLANKS.get())
                .define('G', ModItems.BRASS_GEAR.get())
                .define('B', ModItems.BRASS_INGOT.get())
                .define('H', Items.HOPPER)
                .define('C', Items.COPPER_INGOT)
                .unlockedBy("has_brass_gear", has(ModItems.BRASS_GEAR.get()))
                .save(output);

        // -----------------------------------------------------------------
        // Book of Wonders, motifs, tales & story recipes (M7)
        // -----------------------------------------------------------------

        // Book of Wonders: a plain book bound with a Glowbloom petal and an amethyst
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BOOK_OF_WONDERS.get())
                .requires(Items.BOOK)
                .requires(ModItems.GLOWBLOOM_PETALS.get())
                .requires(Items.AMETHYST_SHARD)
                .unlockedBy("has_glowbloom_petals", has(ModItems.GLOWBLOOM_PETALS.get()))
                .save(output);

        // Story Spinner: Starwood frame, brass gear and an Amethyst Lens
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.STORY_SPINNER_ITEM.get())
                .pattern("P P")
                .pattern("GLG")
                .pattern("P P")
                .define('P', ModBlocks.STARWOOD_PLANKS.get())
                .define('G', ModItems.BRASS_GEAR.get())
                .define('L', ModItems.AMETHYST_LENS.get())
                .unlockedBy("has_amethyst_lens", has(ModItems.AMETHYST_LENS.get()))
                .save(output);

        // [Tale of the First Sprout] Radiance Crystal: crystallised Radiance from petals and amethyst
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.RADIANCE_CRYSTAL.get())
                .requires(ModItems.GLOWBLOOM_PETALS.get(), 2)
                .requires(Items.AMETHYST_SHARD)
                .unlockedBy("has_glowbloom_petals", has(ModItems.GLOWBLOOM_PETALS.get()))
                .save(output);

        // [Tale of the Gray Haze] Purifying Dust: Ash Lily seeds and Glowbloom petals
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.PURIFYING_DUST.get(), 2)
                .requires(ModItems.ASH_LILY_SEEDS.get())
                .requires(ModItems.GLOWBLOOM_PETALS.get(), 2)
                .unlockedBy("has_ash_lily_seeds", has(ModItems.ASH_LILY_SEEDS.get()))
                .save(output);

        // [Tale of the Wind and the Tulip] Crystal Tulip: a living tulip fused with a Radiance Crystal
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.CRYSTAL_TULIP.get())
                .requires(ModItems.TURBINE_TULIP.get())
                .requires(ModItems.RADIANCE_CRYSTAL.get())
                .unlockedBy("has_radiance_crystal", has(ModItems.RADIANCE_CRYSTAL.get()))
                .save(output);

        // -----------------------------------------------------------------
        // Living Tool & grafts (M8)
        // -----------------------------------------------------------------

        // Living Tool: a Radiance Crystal core in a Starwood-and-brass frame with an Amethyst Lens
        // (the graft/module application recipes are special recipes, see recipe/*.json)
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, ModItems.LIVING_TOOL.get())
                .pattern(" R ")
                .pattern("GLG")
                .pattern(" P ")
                .define('R', ModItems.RADIANCE_CRYSTAL.get())
                .define('G', ModItems.BRASS_GEAR.get())
                .define('L', ModItems.AMETHYST_LENS.get())
                .define('P', ModBlocks.STARWOOD_PLANKS.get())
                .unlockedBy("has_radiance_crystal", has(ModItems.RADIANCE_CRYSTAL.get()))
                .save(output);

        // [Tale of the First Sprout] Graft of Light: a Radiance Crystal wrapped in Glowbloom petals
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.GRAFT_LIGHT.get())
                .requires(ModItems.RADIANCE_CRYSTAL.get())
                .requires(ModItems.GLOWBLOOM_PETALS.get(), 2)
                .unlockedBy("has_radiance_crystal", has(ModItems.RADIANCE_CRYSTAL.get()))
                .save(output);

        // [Tale of the Wind and the Tulip] Module of Haste: a Crystal Tulip set in two brass gears
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.MODULE_HASTE.get())
                .requires(ModItems.CRYSTAL_TULIP.get())
                .requires(ModItems.BRASS_GEAR.get(), 2)
                .unlockedBy("has_crystal_tulip", has(ModItems.CRYSTAL_TULIP.get()))
                .save(output);

        // -----------------------------------------------------------------
        // Fairytale building blocks (M11)
        // -----------------------------------------------------------------

        // Starwood stairs & slab
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.STARWOOD_STAIRS.get(), 4)
                .pattern("P  ")
                .pattern("PP ")
                .pattern("PPP")
                .define('P', ModBlocks.STARWOOD_PLANKS.get())
                .unlockedBy("has_starwood_planks", has(ModBlocks.STARWOOD_PLANKS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.STARWOOD_SLAB.get(), 6)
                .pattern("PPP")
                .define('P', ModBlocks.STARWOOD_PLANKS.get())
                .unlockedBy("has_starwood_planks", has(ModBlocks.STARWOOD_PLANKS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.STARWOOD_DOOR.get(), 3)
                .pattern("PP")
                .pattern("PP")
                .pattern("PP")
                .define('P', ModBlocks.STARWOOD_PLANKS.get())
                .unlockedBy("has_starwood_planks", has(ModBlocks.STARWOOD_PLANKS.get()))
                .save(output);

        // Amethyst shingles: 2x2 amethyst shards -> 4 roof tiles, plus stairs & slab
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.AMETHYST_SHINGLES.get(), 4)
                .pattern("AA")
                .pattern("AA")
                .define('A', Items.AMETHYST_SHARD)
                .unlockedBy("has_amethyst_shard", has(Items.AMETHYST_SHARD))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.AMETHYST_SHINGLE_STAIRS.get(), 4)
                .pattern("S  ")
                .pattern("SS ")
                .pattern("SSS")
                .define('S', ModBlocks.AMETHYST_SHINGLES.get())
                .unlockedBy("has_amethyst_shingles", has(ModBlocks.AMETHYST_SHINGLES.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.AMETHYST_SHINGLE_SLAB.get(), 6)
                .pattern("SSS")
                .define('S', ModBlocks.AMETHYST_SHINGLES.get())
                .unlockedBy("has_amethyst_shingles", has(ModBlocks.AMETHYST_SHINGLES.get()))
                .save(output);

        // Tower bricks: 4 stone bricks + 1 lapis lazuli -> 4 blue-grey tower bricks, plus stairs & slab
        ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.TOWER_BRICKS.get(), 4)
                .requires(Items.STONE_BRICKS, 4)
                .requires(Items.LAPIS_LAZULI)
                .unlockedBy("has_stone_bricks", has(Items.STONE_BRICKS))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.TOWER_BRICK_STAIRS.get(), 4)
                .pattern("B  ")
                .pattern("BB ")
                .pattern("BBB")
                .define('B', ModBlocks.TOWER_BRICKS.get())
                .unlockedBy("has_tower_bricks", has(ModBlocks.TOWER_BRICKS.get()))
                .save(output);
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.TOWER_BRICK_SLAB.get(), 6)
                .pattern("BBB")
                .define('B', ModBlocks.TOWER_BRICKS.get())
                .unlockedBy("has_tower_bricks", has(ModBlocks.TOWER_BRICKS.get()))
                .save(output);
    }
}
