package com.fablemech.blockentity;

import com.fablemech.block.AshLilyBlock;
import com.fablemech.config.FablemechConfig;
import com.fablemech.energy.RadianceEnergy;
import com.fablemech.energy.RadianceStorage;
import com.fablemech.registry.ModBlockEntities;
import com.fablemech.world.ChunkBloomData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Ash Lily: cleans the Gray.
 * <p>
 * A mature Ash Lily eats 1 Gray every 4 seconds while the chunk has any Gray (and raises Bloom by 2
 * per bite), producing a little Radiance while cleaning (0.1/s) and pushing it into adjacent receivers.
 */
public class AshLilyBlockEntity extends BlockEntity {
    private final RadianceStorage radianceStorage;
    private int opCounter;
    private int radianceAccumulator;

    public AshLilyBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ASH_LILY.get(), pos, state);
        this.radianceStorage = new RadianceStorage(FablemechConfig.ASH_LILY_BUFFER_CAPACITY.get(), 0, 0);
    }

    public RadianceStorage getRadianceStorage() {
        return radianceStorage;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AshLilyBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        int ticksPerOp = FablemechConfig.ASH_LILY_TICKS_PER_OPERATION.get();
        be.opCounter++;
        if (be.opCounter >= ticksPerOp) {
            be.opCounter = 0;
            boolean mature = state.getValue(AshLilyBlock.AGE) >= AshLilyBlock.MAX_AGE;
            if (mature && ChunkBloomData.getGray(serverLevel, pos) > 0) {
                int removed = ChunkBloomData.removeGray(serverLevel, pos, 1);
                if (removed > 0) {
                    ChunkBloomData.addBloom(serverLevel, pos, FablemechConfig.ASH_LILY_BLOOM_PER_OPERATION.get());
                    be.radianceAccumulator += FablemechConfig.ASH_LILY_RADIANCE_ACCUMULATION_PER_OPERATION.get();
                    int threshold = FablemechConfig.ASH_LILY_RADIANCE_THRESHOLD.get();
                    while (be.radianceAccumulator >= threshold) {
                        be.radianceAccumulator -= threshold;
                        be.radianceStorage.addRadianceInternal(1);
                    }
                    be.setChanged();
                }
            }
        }
        if (be.radianceStorage.getRadianceStored() > 0) {
            int moved = RadianceEnergy.pushToNeighbors(level, pos, be.radianceStorage,
                    FablemechConfig.ASH_LILY_PUSH_PER_TICK.get());
            if (moved > 0) {
                be.setChanged();
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Radiance", radianceStorage.getRadianceStored());
        tag.putInt("OpCounter", opCounter);
        tag.putInt("RadianceAccumulator", radianceAccumulator);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        radianceStorage.setRadianceStored(tag.getInt("Radiance"));
        opCounter = tag.getInt("OpCounter");
        radianceAccumulator = tag.getInt("RadianceAccumulator");
    }
}
