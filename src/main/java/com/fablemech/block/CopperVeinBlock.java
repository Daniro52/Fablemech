package com.fablemech.block;

import com.fablemech.blockentity.CopperVeinBlockEntity;
import com.fablemech.energy.HumEnergy;
import com.fablemech.menu.FableMenus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Copper Vein: the first Hum conduit (see {@link CopperVeinBlockEntity}).
 * <p>
 * IC2-style connection model: a small brass hub plus a slim cable arm for every adjacent block
 * that can accept Hum (another Copper Vein or a Hum storage/machine). An isolated vein is just
 * the hub, never a cross. Each side is a boolean blockstate property (64 combinations) rendered
 * by a multipart blockstate.
 */
public class CopperVeinBlock extends Block implements EntityBlock {
    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;
    public static final BooleanProperty UP = BlockStateProperties.UP;
    public static final BooleanProperty DOWN = BlockStateProperties.DOWN;
    /** Indexed by Direction.get3DDataValue() (down, up, north, south, west, east). */
    private static final BooleanProperty[] BY_DIR = {DOWN, UP, NORTH, SOUTH, WEST, EAST};
    private static final VoxelShape[] SHAPES = new VoxelShape[64];

    static {
        VoxelShape hub = Block.box(5.5, 5.5, 5.5, 10.5, 10.5, 10.5);
        VoxelShape[] arms = {
                Block.box(6.5, 0.0, 6.5, 9.5, 5.5, 9.5),    // down
                Block.box(6.5, 10.5, 6.5, 9.5, 16.0, 9.5),  // up
                Block.box(6.5, 6.5, 0.0, 9.5, 9.5, 5.5),    // north
                Block.box(6.5, 6.5, 10.5, 9.5, 9.5, 16.0),  // south
                Block.box(0.0, 6.5, 6.5, 5.5, 9.5, 9.5),    // west
                Block.box(10.5, 6.5, 6.5, 16.0, 9.5, 9.5),  // east
        };
        for (int mask = 0; mask < 64; mask++) {
            VoxelShape shape = hub;
            for (int i = 0; i < 6; i++) {
                if ((mask & (1 << i)) != 0) {
                    shape = Shapes.or(shape, arms[i]);
                }
            }
            SHAPES[mask] = shape;
        }
    }

    public CopperVeinBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false)
                .setValue(WEST, false).setValue(UP, false).setValue(DOWN, false));
    }

    public static BooleanProperty propertyFor(Direction dir) {
        return BY_DIR[dir.get3DDataValue()];
    }

    public static boolean canConnectTo(Level level, BlockPos neighborPos, Direction side) {
        BlockState neighborState = level.getBlockState(neighborPos);
        if (neighborState.isAir()) {
            return false;
        }
        if (neighborState.is(com.fablemech.registry.ModBlocks.COPPER_VEIN.get())) {
            return true;
        }
        return HumEnergy.getStorage(level, neighborPos, side) != null;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock,
                                   BlockPos neighborPos, boolean movedByPiston) {
        Direction dir = Direction.fromDelta(neighborPos.getX() - pos.getX(), neighborPos.getY() - pos.getY(),
                neighborPos.getZ() - pos.getZ());
        if (dir != null) {
            boolean connect = canConnectTo(level, neighborPos, dir.getOpposite());
            if (state.getValue(propertyFor(dir)) != connect) {
                level.setBlock(pos, state.setValue(propertyFor(dir), connect), 3);
            }
        }
    }

    private static int mask(BlockState state) {
        int mask = 0;
        for (int i = 0; i < 6; i++) {
            if (state.getValue(BY_DIR[i])) {
                mask |= 1 << i;
            }
        }
        return mask;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = defaultBlockState();
        for (Direction dir : Direction.values()) {
            boolean connect = canConnectTo(level, pos.relative(dir), dir.getOpposite());
            state = state.setValue(propertyFor(dir), connect);
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction dir, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        boolean connect = neighborState.is(this);
        if (!connect && level instanceof Level serverLike) {
            connect = HumEnergy.getStorage(serverLike, neighborPos, dir.getOpposite()) != null;
        }
        return state.setValue(propertyFor(dir), connect);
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
        return SHAPES[mask(state)];
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof CopperVeinBlockEntity) {
            if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
                FableMenus.openInfo(serverPlayer, pos);
            }
            return level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }
}
