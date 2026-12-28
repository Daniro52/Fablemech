package com.fablemech.block;

import com.fablemech.blockentity.CopperVeinBlockEntity;
import com.fablemech.energy.HumEnergy;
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
 * Copper Vein: the first Hum conduit (see {@link CopperVeinBlockEntity}).
 * <p>
 * Rendered as a small pipe cross (core + six short arms) so adjacent veins connect visually
 * even before proper per-side connection models are added in the art pass.
 */
public class CopperVeinBlock extends Block implements EntityBlock {
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(4.0, 4.0, 4.0, 12.0, 12.0, 12.0),
            Block.box(6.0, 0.0, 6.0, 10.0, 4.0, 10.0),
            Block.box(6.0, 12.0, 6.0, 10.0, 16.0, 10.0),
            Block.box(6.0, 6.0, 0.0, 10.0, 10.0, 4.0),
            Block.box(6.0, 6.0, 12.0, 10.0, 10.0, 16.0),
            Block.box(0.0, 6.0, 6.0, 4.0, 10.0, 10.0),
            Block.box(12.0, 6.0, 6.0, 16.0, 10.0, 10.0)
    );

    public CopperVeinBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CopperVeinBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return (BlockEntityTicker<T>) (BlockEntityTicker<CopperVeinBlockEntity>) CopperVeinBlockEntity::serverTick;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof CopperVeinBlockEntity be) {
            if (!level.isClientSide) {
                HumEnergy.showHum(player, be.getHumStorage());
            }
            return level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }
}
