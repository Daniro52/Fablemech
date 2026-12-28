package com.fablemech.item;

import com.fablemech.block.LightvineBlock;
import com.fablemech.blockentity.LightvineBlockEntity;
import com.fablemech.config.FablemechConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Lightvine Spool — connects two Lightvine anchors with a sagging magical vine (IE-style wire).
 * Right-click the first anchor, then the second one. Up to 4 links per anchor; linking the same
 * pair again adds a parallel strand (bundle). Right-click in the air clears the selection.
 */
public class LightvineSpoolItem extends Item {
    private static final String TAG_FIRST = "FirstAnchor";

    public LightvineSpoolItem(Properties properties) {
        super(properties);
    }

    private static BlockPos getFirst(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null || !data.copyTag().contains(TAG_FIRST)) {
            return null;
        }
        return BlockPos.of(data.copyTag().getLong(TAG_FIRST));
    }

    private static void setFirst(ItemStack stack, BlockPos pos) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putLong(TAG_FIRST, pos.asLong()));
    }

    private static void clearFirst(ItemStack stack) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(TAG_FIRST));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand == InteractionHand.OFF_HAND && player.getMainHandItem().is(this)) {
            return InteractionResultHolder.pass(stack);
        }
        if (!level.isClientSide) {
            if (getFirst(stack) != null) {
                clearFirst(stack);
                player.displayClientMessage(Component.translatable("message.fablemech.lightvine_spool.selection_cleared"), true);
            } else {
                player.displayClientMessage(Component.translatable("message.fablemech.lightvine_spool.select_first"), true);
            }
            player.playNotifySound(SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.6F, 1.1F);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        if (context.getHand() != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (!(level.getBlockState(pos).getBlock() instanceof LightvineBlock)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof LightvineBlockEntity anchor)) {
            return InteractionResult.PASS;
        }

        if (player.isShiftKeyDown()) {
            clearFirst(stack);
            player.displayClientMessage(Component.translatable("message.fablemech.lightvine_spool.selection_cleared"), true);
            return InteractionResult.CONSUME;
        }

        BlockPos first = getFirst(stack);
        if (first == null) {
            setFirst(stack, pos);
            player.displayClientMessage(Component.translatable("message.fablemech.lightvine_spool.selected", pos.getX(), pos.getY(), pos.getZ()), true);
            player.playNotifySound(SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.5F, 1.2F);
            return InteractionResult.CONSUME;
        }
        if (first.equals(pos)) {
            clearFirst(stack);
            player.displayClientMessage(Component.translatable("message.fablemech.lightvine_spool.selection_cleared"), true);
            return InteractionResult.CONSUME;
        }
        if (!(level.getBlockState(first).getBlock() instanceof LightvineBlock)
                || !(level.getBlockEntity(first) instanceof LightvineBlockEntity firstAnchor)) {
            setFirst(stack, pos);
            player.displayClientMessage(Component.translatable("message.fablemech.lightvine_spool.selected", pos.getX(), pos.getY(), pos.getZ()), true);
            return InteractionResult.CONSUME;
        }

        double dist = Math.sqrt(first.distSqr(pos));
        int maxLength = FablemechConfig.LIGHTVINE_MAX_LINK_LENGTH.get();
        if (dist > maxLength) {
            player.displayClientMessage(Component.translatable("message.fablemech.lightvine_spool.too_far",
                    String.format("%.1f", dist), maxLength), true);
            return InteractionResult.CONSUME;
        }
        if (firstAnchor.linksFull()) {
            player.displayClientMessage(Component.translatable("message.fablemech.lightvine_spool.anchor_full",
                    first.getX(), first.getY(), first.getZ(), FablemechConfig.LIGHTVINE_LINKS_PER_ANCHOR.get()), true);
            clearFirst(stack);
            return InteractionResult.CONSUME;
        }
        if (anchor.linksFull()) {
            player.displayClientMessage(Component.translatable("message.fablemech.lightvine_spool.this_full",
                    FablemechConfig.LIGHTVINE_LINKS_PER_ANCHOR.get()), true);
            return InteractionResult.CONSUME;
        }
        if (!firstAnchor.addLink(pos) || !anchor.addLink(first)) {
            firstAnchor.removeLink(pos);
            anchor.removeLink(first);
            player.displayClientMessage(Component.translatable("message.fablemech.lightvine_spool.failed"), true);
            return InteractionResult.CONSUME;
        }
        clearFirst(stack);
        player.displayClientMessage(Component.translatable("message.fablemech.lightvine_spool.linked"), true);
        player.playNotifySound(SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8F, 1.4F);
        if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            serverLevel.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,
                    pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 8, 0.2, 0.2, 0.2, 0.01);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        BlockPos first = getFirst(stack);
        if (first != null) {
            tooltip.add(Component.translatable("tooltip.fablemech.lightvine_spool.selected",
                    first.getX(), first.getY(), first.getZ()).withStyle(ChatFormatting.AQUA));
        }
        tooltip.add(Component.translatable("tooltip.fablemech.lightvine_spool.hint_use").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.fablemech.lightvine_spool.hint_limits",
                FablemechConfig.LIGHTVINE_LINKS_PER_ANCHOR.get(), FablemechConfig.LIGHTVINE_MAX_LINK_LENGTH.get())
                .withStyle(ChatFormatting.GRAY));
    }
}
