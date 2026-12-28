package com.fablemech.blockentity;

import com.fablemech.config.FablemechConfig;
import com.fablemech.energy.RadianceStorage;
import com.fablemech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Glimmer Pod: a 2000-Radiance buffer (the magic counterpart of the Flywheel).
 */
public class GlimmerPodBlockEntity extends BlockEntity {
    private final RadianceStorage radianceStorage;

    public GlimmerPodBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GLIMMER_POD.get(), pos, state);
        int capacity = FablemechConfig.GLIMMER_POD_CAPACITY.get();
        int maxTransfer = FablemechConfig.GLIMMER_POD_MAX_TRANSFER.get();
        this.radianceStorage = new RadianceStorage(capacity, maxTransfer, maxTransfer);
    }

    public RadianceStorage getRadianceStorage() {
        return radianceStorage;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Radiance", radianceStorage.getRadianceStored());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        radianceStorage.setRadianceStored(tag.getInt("Radiance"));
    }
}
