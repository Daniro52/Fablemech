package com.fablemech.block;

import com.fablemech.blockentity.ChimebellBlockEntity;
import com.fablemech.blockentity.FlywheelBlockEntity;
import com.fablemech.blockentity.GardenAutomatonBlockEntity;
import com.fablemech.blockentity.ResonatorBlockEntity;
import com.fablemech.blockentity.WindmillBlockEntity;
import com.fablemech.config.FablemechConfig;
import com.fablemech.energy.HumEnergy;
import com.fablemech.registry.ModItems;
import com.fablemech.world.ChunkBloomData;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
 * Chimebell — the living Hum-to-Radiance converter.
 * <p>
 * Only grows when light level is 9+ and there is a working machine/generator (Windmill, Resonator or
 * Flywheel) within {@code chimebellMachineRadius} blocks (5 by default). When mature and awake it sips
 * 4 Hum from an adjacent extractable storage (Flywheel or Copper Vein) and produces 1 Radiance without
 * any Gray — slowly and cleanly, unlike the Resonator.
 */
public class ChimebellBlock extends FableFlowerBlock {
    public static final MapCodec<ChimebellBlock> CODEC = simpleCodec(ChimebellBlock::new);

    public ChimebellBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return CODEC;
    }

    @Override
    public boolean canGrow(LevelReader level, BlockPos pos) {
        return level.getMaxLocalRawBrightness(pos) >= 9 && hasNearbyMachine(level, pos);
    }

    @Override
    public ItemLike getSeedItem() {
        return ModItems.CHIMEBELL_SEEDS.get();
    }

    /**
     * Whether a working machine/generator of Fablemech is within the configured radius.
     */
    public static boolean hasNearbyMachine(BlockGetter level, BlockPos pos) {
        int radius = FablemechConfig.CHIMEBELL_MACHINE_RADIUS.get();
        for (BlockPos cursor : BlockPos.betweenClosed(
                pos.offset(-radius, -radius, -radius), pos.offset(radius, radius, radius))) {
            BlockEntity be = level.getBlockEntity(cursor);
            if (be instanceof WindmillBlockEntity || be instanceof ResonatorBlockEntity
                    || be instanceof FlywheelBlockEntity || be instanceof GardenAutomatonBlockEntity) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ChimebellBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return (BlockEntityTicker<T>) (BlockEntityTicker<ChimebellBlockEntity>) ChimebellBlockEntity::serverTick;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level instanceof ServerLevel serverLevel) {
            int age = state.getValue(AGE);
            int radiance = 0;
            int capacity = FablemechConfig.CHIMEBELL_BUFFER_CAPACITY.get();
            if (serverLevel.getBlockEntity(pos) instanceof ChimebellBlockEntity be) {
                radiance = be.getRadianceStorage().getRadianceStored();
                capacity = be.getRadianceStorage().getRadianceCapacity();
            }
            boolean humSource = false;
            for (Direction dir : Direction.values()) {
                var storage = HumEnergy.getStorage(serverLevel, pos.relative(dir), dir.getOpposite());
                if (storage != null && storage.canExtractHum() && storage.extractHum(1, true) > 0) {
                    humSource = true;
                    break;
                }
            }
            player.displayClientMessage(Component.translatable("message.fablemech.chimebell_status",
                    age, MAX_AGE, radiance, capacity,
                    yesNo(hasNearbyMachine(serverLevel, pos)), yesNo(humSource),
                    ChunkBloomData.getBloom(serverLevel, pos), ChunkBloomData.getGray(serverLevel, pos)), true);
        }
        return level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
    }

    private static Component yesNo(boolean value) {
        return Component.translatable(value ? "message.fablemech.yes" : "message.fablemech.no");
    }
}
