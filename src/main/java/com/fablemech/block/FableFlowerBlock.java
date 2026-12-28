package com.fablemech.block;

import com.fablemech.world.ChunkBloomData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Common base for Fablemech's crop-like magical flowers: Glowbloom, Chimebell and Ash Lily.
 * <p>
 * Four growth stages (age 0-3), random-tick growth controlled by {@link #canGrow} and the chunk's Bloom,
 * bone meal support, and an action-bar Bloom/Gray readout on right-click with an empty hand.
 * Subclasses add their block entity and production logic.
 */
public abstract class FableFlowerBlock extends BushBlock implements BonemealableBlock, EntityBlock {
    public static final int MAX_AGE = 3;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    protected static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 13.0, 14.0);

    protected FableFlowerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return state.getValue(AGE) < MAX_AGE;
    }

    /**
     * Plant-specific growth conditions (light, water, nearby machine, etc.).
     */
    public abstract boolean canGrow(LevelReader level, BlockPos pos);

    /**
     * The item that plants this flower (used by the Garden Automaton to replant after harvest).
     */
    public abstract ItemLike getSeedItem();

    /**
     * Random-tick chance divisor: higher = slower, 0 = cannot grow at all. Bloom-aware by default.
     */
    protected int growthDivisor(ServerLevel level, BlockPos pos) {
        return ChunkBloomData.plantGrowthDivisor(level, pos);
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.isAreaLoaded(pos, 3)) {
            return;
        }
        int age = state.getValue(AGE);
        if (age >= MAX_AGE || !canGrow(level, pos)) {
            return;
        }
        int divisor = growthDivisor(level, pos);
        if (divisor <= 0 || random.nextInt(divisor) != 0) {
            return;
        }
        level.setBlock(pos, state.setValue(AGE, age + 1), 3);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return state.getValue(AGE) < MAX_AGE;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return state.getValue(AGE) < MAX_AGE && canGrow(level, pos);
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        int age = state.getValue(AGE);
        if (age < MAX_AGE && canGrow(level, pos)) {
            level.setBlock(pos, state.setValue(AGE, age + 1), 3);
        }
    }

    /**
     * Right-click with an empty hand: report the chunk's Bloom and Gray in the action bar.
     */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level instanceof ServerLevel serverLevel) {
            player.displayClientMessage(Component.translatable("message.fablemech.bloom",
                    ChunkBloomData.getBloom(serverLevel, pos), ChunkBloomData.getGray(serverLevel, pos)), true);
        }
        return level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }
}
