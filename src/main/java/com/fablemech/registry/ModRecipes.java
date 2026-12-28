package com.fablemech.registry;

import com.fablemech.Fablemech;
import com.fablemech.item.LivingToolItem;
import com.fablemech.recipe.GraftApplyRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Custom recipe serializers of Fablemech (M8): installing grafts/modules into the Living Tool.
 */
public final class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, Fablemech.MOD_ID);

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<GraftApplyRecipe>> LIVING_TOOL_GRAFT_LIGHT =
            RECIPE_SERIALIZERS.register("living_tool_graft_light",
                    () -> new SimpleCraftingRecipeSerializer<>(category ->
                            new GraftApplyRecipe(category, LivingToolItem.GRAFT_LIGHT)));

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<GraftApplyRecipe>> LIVING_TOOL_MODULE_HASTE =
            RECIPE_SERIALIZERS.register("living_tool_module_haste",
                    () -> new SimpleCraftingRecipeSerializer<>(category ->
                            new GraftApplyRecipe(category, LivingToolItem.MODULE_HASTE)));

    private ModRecipes() {
    }
}
