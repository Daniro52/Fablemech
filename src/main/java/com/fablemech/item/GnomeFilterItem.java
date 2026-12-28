package com.fablemech.item;

import com.fablemech.menu.GnomeFilterMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Gnome Filter — a separate reusable multi-item filter for Root Pipe EXTRACT ends.
 * Right-click in the air to open its 9-slot configuration screen; the configured filter can then
 * be right-clicked onto any number of extract-mode pipe ends (the item is not consumed).
 */
public class GnomeFilterItem extends Item {
    public static final int SLOTS = 9;
    public static final String TAG_ITEMS = "FilterItems";

    public GnomeFilterItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand == InteractionHand.OFF_HAND && player.getMainHandItem().is(this)) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            serverPlayer.playNotifySound(SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.6F, 1.2F);
            serverPlayer.openMenu(new SimpleMenuProvider(
                    (id, inv, p) -> new GnomeFilterMenu(id, inv, stack),
                    Component.translatable("container.fablemech.gnome_filter")),
                    buf -> ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, stack));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    public static List<ItemStack> getItems(ItemStack filter, @Nullable HolderLookup.Provider registries) {
        List<ItemStack> out = new ArrayList<>();
        if (filter.isEmpty() || registries == null) {
            return out;
        }
        CustomData data = filter.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return out;
        }
        ListTag list = data.copyTag().getList(TAG_ITEMS, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            ItemStack.parse(registries, list.getCompound(i))
                    .filter(s -> !s.isEmpty())
                    .ifPresent(s -> out.add(s.copyWithCount(1)));
        }
        return out;
    }

    public static void setItems(ItemStack filter, List<ItemStack> items, @Nullable HolderLookup.Provider registries) {
        if (filter.isEmpty() || registries == null) {
            return;
        }
        ListTag list = new ListTag();
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                list.add(stack.copyWithCount(1).save(registries));
            }
        }
        CustomData.update(DataComponents.CUSTOM_DATA, filter, tag -> {
            if (list.isEmpty()) {
                tag.remove(TAG_ITEMS);
            } else {
                tag.put(TAG_ITEMS, list);
            }
        });
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        List<ItemStack> items = getItems(stack, context.registries());
        tooltip.add(Component.translatable("tooltip.fablemech.gnome_filter.count", items.size(), SLOTS)
                .withStyle(ChatFormatting.GOLD));
        if (!items.isEmpty()) {
            StringBuilder names = new StringBuilder();
            for (int i = 0; i < Math.min(6, items.size()); i++) {
                if (i > 0) {
                    names.append(", ");
                }
                names.append(items.get(i).getHoverName().getString());
            }
            if (items.size() > 6) {
                names.append("…");
            }
            tooltip.add(Component.literal(names.toString()).withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable("tooltip.fablemech.gnome_filter.hint_configure").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.fablemech.gnome_filter.hint_apply").withStyle(ChatFormatting.GRAY));
    }
}
