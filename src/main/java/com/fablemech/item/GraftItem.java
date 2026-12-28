package com.fablemech.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * A graft (magic bulb) or module (tech part) that can be installed into the Living Tool by
 * crafting the tool together with this item. See {@link GraftApplyRecipe}.
 */
public class GraftItem extends Item {
    private final String tooltipKey;

    public GraftItem(Properties properties, String tooltipKey) {
        super(properties);
        this.tooltipKey = tooltipKey;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable(tooltipKey).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.fablemech.graft.apply").withStyle(ChatFormatting.DARK_GRAY));
    }
}
