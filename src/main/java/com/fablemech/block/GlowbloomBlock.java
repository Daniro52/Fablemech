package com.fablemech.block;

import com.fablemech.blockentity.GlowbloomBlockEntity;
import com.fablemech.config.FablemechConfig;
import com.fablemech.registry.ModItems;
import com.fablemech.world.ChunkBloomData;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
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

    @Override
    public ItemLike getSeedItem() {
        return ModItems.GLOWBLOOM_SEEDS.get();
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

    /**
     * Right-click with an empty hand: detailed status to explain why the flower is or isn't producing.
     */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level instanceof ServerLevel serverLevel) {
            int age = state.getValue(AGE);
            int light = serverLevel.getMaxLocalRawBrightness(pos);
            boolean water = hasWaterNearby(serverLevel, pos);
            boolean day = serverLevel.getDayTime() % 24000L < 12542L;
            int radiance = 0;
            int capacity = FablemechConfig.GLOWBLOOM_BUFFER_CAPACITY.get();
            if (serverLevel.getBlockEntity(pos) instanceof GlowbloomBlockEntity be) {
                radiance = be.getRadianceStorage().getRadianceStored();
                capacity = be.getRadianceStorage().getRadianceCapacity();
            }
            player.displayClientMessage(Component.translatable("message.fablemech.glowbloom_status",
                    age, MAX_AGE, radiance, capacity, light,
                    yesNo(water), yesNo(day),
                    ChunkBloomData.getBloom(serverLevel, pos), ChunkBloomData.getGray(serverLevel, pos)), true);
        }
        return level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
    }

    private static Component yesNo(boolean value) {
        return Component.translatable(value ? "message.fablemech.yes" : "message.fablemech.no");
    }
}
