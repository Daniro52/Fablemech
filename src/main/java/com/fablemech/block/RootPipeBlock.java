package com.fablemech.block;

import com.fablemech.blockentity.RootPipeBlockEntity;
import com.fablemech.item.GnomeFilterItem;
import com.fablemech.menu.FableMenus;
import com.fablemech.registry.ModBlocks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Root Pipe — living wooden item pipe (see {@link RootPipeBlockEntity} for the transport rules).
 * <p>
 * IC2-style connection model: a wooden/sap hub plus slim root arms only towards adjacent pipes
 * and blocks with an item handler. Pipe ends are configured with the Living Tool (Key mode):
 * clicking a pipe face toggles that end between EXTRACT (вытягивание) and INSERT (отдача).
 * A configured Gnome Filter is applied to an EXTRACT end with a right-click.
 */
public class RootPipeBlock extends Block implements EntityBlock {
    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;
    public static final BooleanProperty UP = BlockStateProperties.UP;
    public static final BooleanProperty DOWN = BlockStateProperties.DOWN;
    private static final BooleanProperty[] BY_DIR = {DOWN, UP, NORTH, SOUTH, WEST, EAST};
    private static final VoxelShape[] SHAPES = new VoxelShape[64];

    static {
        VoxelShape hub = Block.box(5.5, 5.5, 5.5, 10.5, 10.5, 10.5);
        VoxelShape[] arms = {
                Block.box(6.5, 0.0, 6.5, 9.5, 5.5, 9.5),
                Block.box(6.5, 10.5, 6.5, 9.5, 16.0, 9.5),
                Block.box(6.5, 6.5, 0.0, 9.5, 9.5, 5.5),
                Block.box(6.5, 6.5, 10.5, 9.5, 9.5, 16.0),
                Block.box(0.0, 6.5, 6.5, 5.5, 9.5, 9.5),
                Block.box(10.5, 6.5, 6.5, 16.0, 9.5, 9.5),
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

    public RootPipeBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false)
                .setValue(WEST, false).setValue(UP, false).setValue(DOWN, false));
    }

    public static BooleanProperty propertyFor(Direction dir) {
        return BY_DIR[dir.get3DDataValue()];
    }

    public static boolean hasInventory(Level level, BlockPos neighborPos, Direction side) {
        if (level.getBlockState(neighborPos).isAir()) {
            return false;
        }
        return level.getCapability(Capabilities.ItemHandler.BLOCK, neighborPos, side) != null;
    }

    private static boolean canConnectTo(Level level, BlockPos neighborPos, Direction side) {
        if (level.getBlockState(neighborPos).is(ModBlocks.ROOT_PIPE.get())) {
            return true;
        }
        return hasInventory(level, neighborPos, side);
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
            state = state.setValue(propertyFor(dir), canConnectTo(level, pos.relative(dir), dir.getOpposite()));
        }
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction dir, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        boolean connect = neighborState.is(this);
        if (!connect && level instanceof Level serverLike) {
            connect = hasInventory(serverLike, neighborPos, dir.getOpposite());
        }
        return state.setValue(propertyFor(dir), connect);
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
        return SHAPES[mask(state)];
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof RootPipeBlockEntity be) || !(stack.getItem() instanceof GnomeFilterItem)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        Direction face = hitResult.getDirection();
        if (!level.isClientSide) {
            if (!be.isExtract(face)) {
                player.displayClientMessage(Component.translatable("message.fablemech.root_pipe.filter_only_extract"), true);
            } else {
                List<ItemStack> items = GnomeFilterItem.getItems(stack, level.registryAccess());
                if (items.isEmpty()) {
                    player.displayClientMessage(Component.translatable("message.fablemech.root_pipe.filter_empty_item"), true);
                } else {
                    be.setFilter(face, items);
                    player.displayClientMessage(Component.translatable("message.fablemech.root_pipe.filter_set", items.size()), true);
                }
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof RootPipeBlockEntity be)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        Direction face = hitResult.getDirection();
        if (player.isShiftKeyDown()) {
            be.clearFilter(face);
            player.displayClientMessage(Component.translatable("message.fablemech.root_pipe.filter_cleared"), true);
            return InteractionResult.CONSUME;
        }
        // Empty hand shows only a short status; the control panel opens with the Living Tool (Key).
        Component modeText = Component.translatable(be.isExtract(face)
                ? "message.fablemech.root_pipe.end_extract" : "message.fablemech.root_pipe.end_insert");
        int filterSize = be.isExtract(face) ? be.getFilter(face).size() : 0;
        Component filterText = filterSize == 0
                ? Component.translatable("message.fablemech.filter.none")
                : Component.translatable("message.fablemech.root_pipe.filter_count", filterSize);
        Component bufferText = be.getBuffer().isEmpty()
                ? Component.translatable("message.fablemech.buffer.empty")
                : Component.translatable("message.fablemech.buffer.count", be.getBuffer().getCount(), be.getBuffer().getHoverName());
        player.displayClientMessage(Component.translatable("message.fablemech.root_pipe.end_status", modeText, filterText, bufferText), true);
        return InteractionResult.CONSUME;
    }
}
