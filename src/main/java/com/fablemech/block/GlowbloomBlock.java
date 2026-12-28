package com.fablemech.block;

import com.fablemech.blockentity.GlowbloomBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Glowbloom — the first magical flower of the Singing Forest.
 * <p>
 * Grows when light level is 9+ and water is within a 3-block radius. When mature (age 3) it produces
 * 1 Radiance per second during the day and pushes it into adjacent Glimmer Pods, Lightvines or
 * Firefly Lanterns (see {@link GlowbloomBlockEntity}).
 */
public class GlowbloomBlock extends FableFlowerBlock {
    public static final MapCodec<GlowbloomBlock> CODEC = simpleCodec(GlowbloomBlock::new);
    public static final int WATER_RADIUS = 3;

    public GlowbloomBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    public boolean canGrow(LevelReader level, BlockPos pos) {
        return hasGrowthConditions(level, pos);
    }

    /**
     * Growth and production conditions: light level >= 9 and water within {@link #WATER_RADIUS} blocks.
     */
    public static boolean hasGrowthConditions(LevelReader level, BlockPos pos) {
        return level.getMaxLocalRawBrightness(pos) >= 9 && hasWaterNearby(level, pos);
    }

    public static boolean hasWaterNearby(BlockGetter level, BlockPos pos) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -WATER_RADIUS; dx <= WATER_RADIUS; dx++) {
            for (int dz = -WATER_RADIUS; dz <= WATER_RADIUS; dz++) {
                for (int dy = -1; dy <= 1; dy++) {
                    cursor.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    if (level.getFluidState(cursor).is(FluidTags.WATER)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GlowbloomBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return (BlockEntityTicker<T>) (BlockEntityTicker<GlowbloomBlockEntity>) GlowbloomBlockEntity::serverTick;
    }
}
