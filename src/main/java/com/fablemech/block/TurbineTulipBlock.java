package com.fablemech.block;

import com.fablemech.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Turbine Tulip — a living flower-part grown from a bulb.
 * <p>
 * Grows like other Fablemech flowers: light level 9+ and water within 3 blocks (Bloom speeds growth up,
 * and a withered chunk stops it). A mature plant (age 3) drops one Turbine Tulip — the living core for
 * the Tulip Mill — plus one bulb to replant.
 */
public class TurbineTulipBlock extends FableFlowerBlock {
    public static final MapCodec<TurbineTulipBlock> CODEC = simpleCodec(TurbineTulipBlock::new);
    public static final int WATER_RADIUS = 3;

    public TurbineTulipBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    public boolean canGrow(LevelReader level, BlockPos pos) {
        return level.getMaxLocalRawBrightness(pos) >= 9 && hasWaterNearby(level, pos, WATER_RADIUS);
    }

    @Override
    public ItemLike getSeedItem() {
        return ModItems.TURBINE_BULB.get();
    }

    public static boolean hasWaterNearby(BlockGetter level, BlockPos pos, int radius) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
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

    // The plant itself needs no block entity; it is just grown and harvested.
    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return null;
    }
}
