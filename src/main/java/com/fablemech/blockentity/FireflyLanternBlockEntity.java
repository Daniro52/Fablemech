package com.fablemech.blockentity;

import com.fablemech.block.FireflyLanternBlock;
import com.fablemech.config.FablemechConfig;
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
 * Firefly Lantern: consumes 0.5 Radiance/s (1 Radiance every 2 seconds) to stay lit (light level 15)
 * and slowly restores Bloom (+1 per minute while lit).
 */
public class FireflyLanternBlockEntity extends BlockEntity {
    private final RadianceStorage radianceStorage;
    private int consumeProgress;
    private int bloomProgress;

    public FireflyLanternBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FIREFLY_LANTERN.get(), pos, state);
        int capacity = FablemechConfig.FIREFLY_LANTERN_CAPACITY.get();
        // Accepts Radiance from producers and Lightvines, never gives it back.
        this.radianceStorage = new RadianceStorage(capacity, capacity, 0);
    }

    public RadianceStorage getRadianceStorage() {
        return radianceStorage;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, FireflyLanternBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        boolean lit = state.getValue(FireflyLanternBlock.LIT);
        boolean shouldBeLit = lit;
        int ticksPerRadiance = FablemechConfig.FIREFLY_LANTERN_TICKS_PER_RADIANCE.get();

        if (lit) {
            be.consumeProgress++;
            if (be.consumeProgress >= ticksPerRadiance) {
                be.consumeProgress = 0;
                if (be.radianceStorage.removeRadianceInternal(1) > 0) {
                    be.setChanged();
                    be.bloomProgress += ticksPerRadiance;
                    int ticksPerBloom = FablemechConfig.FIREFLY_LANTERN_TICKS_PER_BLOOM.get();
                    while (be.bloomProgress >= ticksPerBloom) {
                        be.bloomProgress -= ticksPerBloom;
                        ChunkBloomData.addBloom(serverLevel, pos, 1);
                    }
                    // If that was the last Radiance, go dark until more arrives.
                    shouldBeLit = be.radianceStorage.getRadianceStored() > 0;
                } else {
                    shouldBeLit = false;
                    be.bloomProgress = 0;
                }
            }
        } else if (be.radianceStorage.getRadianceStored() > 0) {
            shouldBeLit = true;
            be.consumeProgress = 0;
        }

        if (shouldBeLit != lit) {
            level.setBlock(pos, state.setValue(FireflyLanternBlock.LIT, shouldBeLit), 3);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Radiance", radianceStorage.getRadianceStored());
        tag.putInt("ConsumeProgress", consumeProgress);
        tag.putInt("BloomProgress", bloomProgress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        radianceStorage.setRadianceStored(tag.getInt("Radiance"));
        consumeProgress = tag.getInt("ConsumeProgress");
        bloomProgress = tag.getInt("BloomProgress");
    }
}
