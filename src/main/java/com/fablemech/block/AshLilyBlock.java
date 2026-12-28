package com.fablemech.block;

import com.fablemech.blockentity.AshLilyBlockEntity;
import com.fablemech.registry.ModItems;
import com.fablemech.world.ChunkBloomData;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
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
 * Ash Lily — the cleaner of the Gray.
 * <p>
 * Grows in light level 9+ (faster while there is Gray in the chunk, and even in withered chunks).
 * A mature Ash Lily eats 1 Gray every 4 seconds, restoring Bloom (+2 per bite) and producing a little
 * Radiance (0.1/s while cleaning, see {@link AshLilyBlockEntity}).
 */
public class AshLilyBlock extends FableFlowerBlock {
    public static final MapCodec<AshLilyBlock> CODEC = simpleCodec(AshLilyBlock::new);

    public AshLilyBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    public boolean canGrow(LevelReader level, BlockPos pos) {
        return level.getMaxLocalRawBrightness(pos) >= 9;
    }

    @Override
    public ItemLike getSeedItem() {
        return ModItems.ASH_LILY_SEEDS.get();
    }

    @Override
    protected int growthDivisor(ServerLevel level, BlockPos pos) {
        // Ash Lily thrives where the Gray is: it grows faster while there is something to clean.
        if (ChunkBloomData.getGray(level, pos) > 0) {
            return 3;
        }
        return super.growthDivisor(level, pos);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AshLilyBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return (BlockEntityTicker<T>) (BlockEntityTicker<AshLilyBlockEntity>) AshLilyBlockEntity::serverTick;
    }
}
