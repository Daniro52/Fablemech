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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

/**
 * Recipe generation.
 * <p>
 * Brass is the mod's first fusion material: copper (tech) + amethyst (wonder).
 */
public final class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        // Brass ingot: copper ingot + amethyst shard (shapeless)
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BRASS_INGOT.get())
                .requires(Items.COPPER_INGOT)
                .requires(Items.AMETHYST_SHARD)
                .unlockedBy("has_amethyst", has(Items.AMETHYST_SHARD))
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

        // Brass gear: 4 brass ingots in a cross + amethyst shard in the centre
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BRASS_GEAR.get())
                .pattern(" B ")
                .pattern("BAB")
                .pattern(" B ")
                .define('B', ModItems.BRASS_INGOT.get())
                .define('A', Items.AMETHYST_SHARD)
                .unlockedBy("has_brass_ingot", has(ModItems.BRASS_INGOT.get()))
                .save(output);
    }
}
