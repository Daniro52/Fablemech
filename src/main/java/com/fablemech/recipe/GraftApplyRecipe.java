package com.fablemech.recipe;

import com.fablemech.item.LivingToolItem;
import com.fablemech.registry.ModItems;
import com.fablemech.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * Special shapeless crafting recipe: Living Tool + graft item (anywhere in the grid) → the same
 * Living Tool with that graft installed. Keeps the tool's charge, mode, durability and other grafts.
 */
public class GraftApplyRecipe extends CustomRecipe {
    private final String graftId;

    public GraftApplyRecipe(CraftingBookCategory category, String graftId) {
        super(category);
        this.graftId = graftId;
    }

    private Item graftItem() {
        return LivingToolItem.GRAFT_LIGHT.equals(graftId)
                ? ModItems.GRAFT_LIGHT.get()
                : ModItems.MODULE_HASTE.get();
    }

    private ItemStack findTool(CraftingInput input) {
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty() && stack.getItem() instanceof LivingToolItem) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        ItemStack tool = ItemStack.EMPTY;
        int grafts = 0;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.getItem() instanceof LivingToolItem) {
                if (!tool.isEmpty()) {
                    return false;
                }
                tool = stack;
            } else if (stack.is(graftItem())) {
                grafts++;
            } else {
                return false;
            }
        }
        return !tool.isEmpty() && grafts == 1 && !LivingToolItem.hasGraft(tool, graftId);
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack tool = findTool(input);
        if (tool.isEmpty() || LivingToolItem.hasGraft(tool, graftId)) {
            return ItemStack.EMPTY;
        }
        ItemStack result = tool.copy();
        result.setCount(1);
        LivingToolItem.installGraft(result, graftId);
        return result;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        ItemStack stack = new ItemStack(ModItems.LIVING_TOOL.get());
        LivingToolItem.installGraft(stack, graftId);
        return stack;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return LivingToolItem.GRAFT_LIGHT.equals(graftId)
                ? ModRecipes.LIVING_TOOL_GRAFT_LIGHT.get()
                : ModRecipes.LIVING_TOOL_MODULE_HASTE.get();
    }
}
