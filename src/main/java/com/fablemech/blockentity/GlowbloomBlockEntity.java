package com.fablemech.blockentity;

import com.fablemech.block.GlowbloomBlock;
import com.fablemech.config.FablemechConfig;
import com.fablemech.energy.RadianceEnergy;
import com.fablemech.energy.RadianceStorage;
import com.fablemech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Glowbloom: a mature flower produces 1 Radiance per second during the day when its growth conditions
 * are met (light 9+, water within 3 blocks), and pushes it into adjacent Radiance receivers.
 */
public class GlowbloomBlockEntity extends BlockEntity {
    private final RadianceStorage radianceStorage;
    private int produceCounter;

    public GlowbloomBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GLOWBLOOM.get(), pos, state);
        this.radianceStorage = new RadianceStorage(FablemechConfig.GLOWBLOOM_BUFFER_CAPACITY.get(), 0, 0);
    }

    public RadianceStorage getRadianceStorage() {
        return radianceStorage;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GlowbloomBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        be.produceCounter++;
        if (be.produceCounter >= 20) {
            be.produceCounter = 0;
            boolean mature = state.getValue(GlowbloomBlock.AGE) >= GlowbloomBlock.MAX_AGE;
            long dayTime = serverLevel.getDayTime() % 24000L;
            boolean day = dayTime < 12542L;
            if (mature && day && GlowbloomBlock.hasGrowthConditions(serverLevel, pos)) {
                if (be.radianceStorage.addRadianceInternal(FablemechConfig.GLOWBLOOM_RADIANCE_PER_SECOND.get()) > 0) {
                    be.setChanged();
                }
            }
        }
        if (be.radianceStorage.getRadianceStored() > 0) {
            int moved = RadianceEnergy.pushToNeighbors(level, pos, be.radianceStorage,
                    FablemechConfig.GLOWBLOOM_PUSH_PER_TICK.get());
            if (moved > 0) {
                be.setChanged();
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Radiance", radianceStorage.getRadianceStored());
        tag.putInt("ProduceCounter", produceCounter);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        radianceStorage.setRadianceStored(tag.getInt("Radiance"));
        produceCounter = tag.getInt("ProduceCounter");
    }
}
