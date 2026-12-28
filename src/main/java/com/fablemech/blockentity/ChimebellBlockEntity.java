package com.fablemech.blockentity;

import com.fablemech.block.ChimebellBlock;
import com.fablemech.config.FablemechConfig;
import com.fablemech.energy.HumEnergy;
import com.fablemech.energy.IHumStorage;
import com.fablemech.energy.RadianceEnergy;
import com.fablemech.energy.RadianceStorage;
import com.fablemech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Chimebell: the clean, slow Hum -> Radiance converter.
 * <p>
 * When mature and awake (a machine/generator within 5 blocks), every 40 ticks it sips 4 Hum from an
 * adjacent extractable storage (Flywheel or Copper Vein) and produces 1 Radiance (0.5 Radiance/s,
 * 2 Hum -> 1 Radiance) with no Gray at all.
 */
public class ChimebellBlockEntity extends BlockEntity {
    private final RadianceStorage radianceStorage;
    private int progress;

    public ChimebellBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CHIMEBELL.get(), pos, state);
        this.radianceStorage = new RadianceStorage(FablemechConfig.CHIMEBELL_BUFFER_CAPACITY.get(), 0, 0);
    }

    public RadianceStorage getRadianceStorage() {
        return radianceStorage;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ChimebellBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        int ticksPerOp = FablemechConfig.CHIMEBELL_TICKS_PER_OPERATION.get();
        if (be.progress < ticksPerOp) {
            be.progress++;
        }
        if (be.progress >= ticksPerOp) {
            boolean mature = state.getValue(ChimebellBlock.AGE) >= ChimebellBlock.MAX_AGE;
            int humPerOp = FablemechConfig.CHIMEBELL_HUM_PER_OPERATION.get();
            int radiancePerOp = FablemechConfig.CHIMEBELL_RADIANCE_PER_OPERATION.get();
            if (mature
                    && be.radianceStorage.getRadianceSpace() >= radiancePerOp
                    && ChimebellBlock.hasNearbyMachine(serverLevel, pos)
                    && tryPullHum(serverLevel, pos, humPerOp)) {
                be.radianceStorage.addRadianceInternal(radiancePerOp);
                be.progress = 0;
                be.setChanged();
                serverLevel.sendParticles(ParticleTypes.END_ROD,
                        pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 2, 0.2, 0.25, 0.2, 0.01);
                serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.25F, 1.6F);
            }
        }
        if (be.radianceStorage.getRadianceStored() > 0) {
            int moved = RadianceEnergy.pushToNeighbors(level, pos, be.radianceStorage,
                    FablemechConfig.CHIMEBELL_PUSH_PER_TICK.get());
            if (moved > 0) {
                be.setChanged();
            }
        }
    }

    /**
     * Tries to pull {@code amount} Hum from an adjacent extractable storage (e.g. a Flywheel or Copper Vein).
     */
    private static boolean tryPullHum(ServerLevel level, BlockPos pos, int amount) {
        for (Direction dir : Direction.values()) {
            BlockPos neighborPos = pos.relative(dir);
            IHumStorage storage = HumEnergy.getStorage(level, neighborPos, dir.getOpposite());
            if (storage == null || !storage.canExtractHum()) {
                continue;
            }
            if (storage.extractHum(amount, true) < amount) {
                continue;
            }
            int extracted = storage.extractHum(amount, false);
            if (extracted >= amount) {
                BlockEntity neighborBe = level.getBlockEntity(neighborPos);
                if (neighborBe != null) {
                    neighborBe.setChanged();
                }
                return true;
            }
        }
        return false;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Radiance", radianceStorage.getRadianceStored());
        tag.putInt("Progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        radianceStorage.setRadianceStored(tag.getInt("Radiance"));
        progress = tag.getInt("Progress");
    }
}
