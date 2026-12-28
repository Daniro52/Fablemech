package com.fablemech.block;

import com.fablemech.blockentity.TulipMillBlockEntity;
import com.fablemech.config.FablemechConfig;
import com.fablemech.progress.FableProgressData;
import com.fablemech.registry.ModItems;
import com.fablemech.world.ChunkBloomData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Tulip Mill — the first hero machine (see {@link TulipMillBlockEntity}).
 * <p>
 * Right-click with a Turbine Tulip to insert it into the living slot; right-click with an empty hand
 * for the status line; sneak + right-click with an empty hand to take the tulip back out.
 * A hopper or a Root Pipe (M5) can insert/extract through the item handler capability.
 */
public class TulipMillBlock extends Block implements EntityBlock {
    public TulipMillBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TulipMillBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return (BlockEntityTicker<T>) (BlockEntityTicker<TulipMillBlockEntity>) TulipMillBlockEntity::serverTick;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.is(ModItems.TURBINE_TULIP.get()) && level.getBlockEntity(pos) instanceof TulipMillBlockEntity be) {
            ItemStack single = new ItemStack(ModItems.TURBINE_TULIP.get());
            if (!be.getTulipHandler().insertItem(0, single, true).isEmpty()) {
                if (!level.isClientSide) {
                    be.getTulipHandler().insertItem(0, single, false);
                    if (!player.isCreative()) {
                        stack.shrink(1);
                    }
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof TulipMillBlockEntity be)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResult.CONSUME;
        }
        if (player.isShiftKeyDown()) {
            // Sneak + right-click with an empty hand: take the tulip (fresh or wilted) back out.
            ItemStack extracted = be.getTulipHandler().extractItem(0, 1, false);
            if (!extracted.isEmpty()) {
                player.getInventory().placeItemBackInInventory(extracted);
            }
            return InteractionResult.CONSUME;
        }
        Component flower = Component.translatable(be.hasFreshTulip()
                ? "message.fablemech.tulip.fresh"
                : be.hasWiltedTulip() ? "message.fablemech.tulip.wilted" : "message.fablemech.tulip.empty");
        boolean water = TulipMillBlockEntity.hasWaterNearby(serverLevel, pos, FablemechConfig.TULIP_MILL_WATER_RADIUS.get());
        int bloom = ChunkBloomData.getBloom(serverLevel, pos);
        int gray = ChunkBloomData.getGray(serverLevel, pos);
        player.displayClientMessage(Component.translatable("message.fablemech.tulip_mill_status",
                be.getRadianceStorage().getRadianceStored(), be.getRadianceStorage().getRadianceCapacity(),
                be.getHumStorage().getHumStored(), be.getHumStorage().getHumCapacity(),
                yesNo(water), bloom, FablemechConfig.TULIP_MILL_MIN_BLOOM.get(), flower, gray), true);
        return InteractionResult.CONSUME;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer instanceof ServerPlayer serverPlayer) {
            FableProgressData.grantMotif(serverPlayer, "wind");
        }
    }

    private static Component yesNo(boolean value) {
        return Component.translatable(value ? "message.fablemech.yes" : "message.fablemech.no");
    }
}
