package com.fablemech.blockentity;

import com.fablemech.config.FablemechConfig;
import com.fablemech.energy.HumStorage;
import com.fablemech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Flywheel: a 4000-Hum buffer that stabilizes the early Hum network.
 */
public class FlywheelBlockEntity extends BlockEntity {
    private final HumStorage humStorage;

    public FlywheelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FLYWHEEL.get(), pos, state);
        int capacity = FablemechConfig.FLYWHEEL_CAPACITY.get();
        int maxTransfer = FablemechConfig.FLYWHEEL_MAX_TRANSFER.get();
        this.humStorage = new HumStorage(capacity, maxTransfer, maxTransfer);
    }

    public HumStorage getHumStorage() {
        return humStorage;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Hum", humStorage.getHumStored());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        humStorage.setHumStored(tag.getInt("Hum"));
    }
}
