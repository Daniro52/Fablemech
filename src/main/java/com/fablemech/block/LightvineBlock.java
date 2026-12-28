package com.fablemech.block;

import com.fablemech.blockentity.LightvineBlockEntity;
import com.fablemech.energy.RadianceEnergy;
import com.fablemech.menu.FableMenus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Lightvine anchor — the Radiance wire connector (M12).
 * <p>
 * Placed on top of a sturdy block; links between anchors are made with the Lightvine Spool
 * (up to 4 links per anchor, bundles allowed). Links are rendered as sagging magical vines by
 * {@code LightvineRenderer} and carry Radiance between the anchors.
 */
public class LightvineBlock extends Block implements EntityBlock {
    // Regular fairytale mushroom anchor: wide cap with a cream stem and a glowing dewdrop on top.
    private static final VoxelShape SHAPE = Block.box(2.5, 0.0, 2.5, 13.5, 10.5, 13.5);

    public LightvineBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        return canSurvive(state, context.getLevel(), context.getClickedPos()) ? state : null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction dir, BlockState neighborState,
                                     net.minecraft.world.level.LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (dir == Direction.DOWN && !canSurvive(state, level, pos)) {
            return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, dir, neighborState, level, pos, neighborPos);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LightvineBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return (BlockEntityTicker<T>) (BlockEntityTicker<LightvineBlockEntity>) LightvineBlockEntity::serverTick;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof LightvineBlockEntity be)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (player.isShiftKeyDown()) {
            be.clearAllLinks();
            player.displayClientMessage(Component.translatable("message.fablemech.lightvine.links_cleared"), true);
            return InteractionResult.CONSUME;
        }
        // Empty hand shows only a short status; the info panel opens with the Living Tool (Key).
        RadicalStatus.show(player, be);
        return InteractionResult.CONSUME;
    }

    /** Small helper to show the anchor's Radiance + link count in the action bar. */
    private static final class RadicalStatus {
        static void show(Player player, LightvineBlockEntity be) {
            player.displayClientMessage(Component.translatable("message.fablemech.lightvine.status",
                    be.getRadianceStorage().getRadianceStored(),
                    be.getRadianceStorage().getRadianceCapacity(),
                    be.getLinks().size()), true);
        }
    }
}
