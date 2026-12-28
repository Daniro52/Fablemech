package com.fablemech.block;

import com.fablemech.blockentity.RootPipeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Root Pipe — living wooden item pipe (see {@link RootPipeBlockEntity} for the transport rules).
 * <p>
 * Right-click with an item to set a ghost filter (the pipe starts pulling matching items from
 * adjacent inventories); empty-hand right-click shows the status; sneak + empty-hand clears the filter.
 */
public class RootPipeBlock extends Block implements EntityBlock {
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(4.0, 4.0, 4.0, 12.0, 12.0, 12.0),
            Block.box(6.0, 0.0, 6.0, 10.0, 4.0, 10.0),
            Block.box(6.0, 12.0, 6.0, 10.0, 16.0, 10.0),
            Block.box(6.0, 6.0, 0.0, 10.0, 10.0, 4.0),
            Block.box(6.0, 6.0, 12.0, 10.0, 10.0, 16.0),
            Block.box(0.0, 6.0, 6.0, 4.0, 10.0, 10.0),
            Block.box(12.0, 6.0, 6.0, 16.0, 10.0, 10.0)
    );

    public RootPipeBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RootPipeBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return (BlockEntityTicker<T>) (BlockEntityTicker<RootPipeBlockEntity>) RootPipeBlockEntity::serverTick;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.isEmpty() && level.getBlockEntity(pos) instanceof RootPipeBlockEntity be) {
            if (!level.isClientSide) {
                be.setFilter(stack);
                player.displayClientMessage(Component.translatable("message.fablemech.root_pipe.filter_set",
                        stack.getHoverName()), true);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof RootPipeBlockEntity be)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (player.isShiftKeyDown()) {
            be.setFilter(ItemStack.EMPTY);
            player.displayClientMessage(Component.translatable("message.fablemech.root_pipe.filter_cleared"), true);
            return InteractionResult.CONSUME;
        }
        Component filterText = be.getFilter().isEmpty()
                ? Component.translatable("message.fablemech.filter.none")
                : be.getFilter().getHoverName();
        Component bufferText = be.getBuffer().isEmpty()
                ? Component.translatable("message.fablemech.buffer.empty")
                : Component.translatable("message.fablemech.buffer.count", be.getBuffer().getCount(), be.getBuffer().getHoverName());
        player.displayClientMessage(Component.translatable("message.fablemech.root_pipe_status", filterText, bufferText), true);
        return InteractionResult.CONSUME;
    }
}
