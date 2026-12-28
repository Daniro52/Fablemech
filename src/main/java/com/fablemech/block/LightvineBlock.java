package com.fablemech.block;

import com.fablemech.blockentity.LightvineBlockEntity;
import com.fablemech.energy.RadianceEnergy;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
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
 * Lightvine — the Radiance conduit (see {@link LightvineBlockEntity}).
 * Rendered as a glowing pipe cross, the magic twin of Copper Vein.
 */
public class LightvineBlock extends Block implements EntityBlock {
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(4.5, 4.5, 4.5, 11.5, 11.5, 11.5),
            Block.box(6.5, 0.0, 6.5, 9.5, 4.5, 9.5),
            Block.box(6.5, 11.5, 6.5, 9.5, 16.0, 9.5),
            Block.box(6.5, 6.5, 0.0, 9.5, 9.5, 4.5),
            Block.box(6.5, 6.5, 11.5, 9.5, 9.5, 16.0),
            Block.box(0.0, 6.5, 6.5, 4.5, 9.5, 9.5),
            Block.box(11.5, 6.5, 6.5, 16.0, 9.5, 9.5)
    );

    public LightvineBlock(Properties properties) {
        super(properties);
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
        if (level.getBlockEntity(pos) instanceof LightvineBlockEntity be) {
            if (!level.isClientSide) {
                RadianceEnergy.showRadiance(player, be.getRadianceStorage());
            }
            return level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }
}
