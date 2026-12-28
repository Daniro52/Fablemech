package com.fablemech.blockentity;

import com.fablemech.config.FablemechConfig;
import com.fablemech.energy.HumStorage;
import com.fablemech.energy.RadianceEnergy;
import com.fablemech.energy.RadianceStorage;
import com.fablemech.registry.ModBlockEntities;
import com.fablemech.world.ChunkBloomData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Resonator: fast and dirty Hum -> Radiance conversion.
 * <p>
 * Consumes 4 Hum to produce 1 Radiance (up to 1 Radiance/s) and adds 1 Gray to the chunk for every
 * 2 Radiance. Works faster at high Bloom, slower at low Bloom, and occasionally jams in withered chunks.
 * The resulting Radiance is pushed out to adjacent Glimmer Pods, Lightvines and Firefly Lanterns.
 */
public class ResonatorBlockEntity extends BlockEntity {
    private final HumStorage humStorage;
    private final RadianceStorage radianceStorage;
    private float progress;
    private int grayCounter;
    private int smokeCooldown;

    public ResonatorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RESONATOR.get(), pos, state);
        int humCapacity = FablemechConfig.RESONATOR_HUM_BUFFER.get();
        int radianceCapacity = FablemechConfig.RESONATOR_RADIANCE_BUFFER.get();
        // Input Hum buffer: accepts Hum from the outside, never gives it back.
        this.humStorage = new HumStorage(humCapacity, humCapacity, 0);
        // Output Radiance buffer: produced internally, pushed out by this block.
        this.radianceStorage = new RadianceStorage(radianceCapacity, 0, 0);
    }

    public HumStorage getHumStorage() {
        return humStorage;
    }

    public RadianceStorage getRadianceStorage() {
        return radianceStorage;
    }

    /** Ticks accumulated towards the next conversion operation. */
    public float getProgress() {
        return progress;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ResonatorBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        int humPerOp = FablemechConfig.RESONATOR_HUM_PER_OPERATION.get();
        int radiancePerOp = FablemechConfig.RESONATOR_RADIANCE_PER_OPERATION.get();
        int ticksPerOp = FablemechConfig.RESONATOR_TICKS_PER_OPERATION.get();

        if (be.smokeCooldown > 0) {
            be.smokeCooldown--;
        }
        int bloom = ChunkBloomData.getBloom(serverLevel, pos);
        boolean withered = bloom < FablemechConfig.BLOOM_WITHERED_THRESHOLD.get();
        boolean jammed = withered && serverLevel.random.nextFloat() < 0.15F;

        if (!jammed
                && be.humStorage.getHumStored() >= humPerOp
                && be.radianceStorage.getRadianceSpace() >= radiancePerOp) {
            be.progress += ChunkBloomData.machineSpeedFactor(serverLevel, pos);
            boolean changed = false;
            while (be.progress >= ticksPerOp
                    && be.humStorage.getHumStored() >= humPerOp
                    && be.radianceStorage.getRadianceSpace() >= radiancePerOp) {
                be.progress -= ticksPerOp;
                be.humStorage.removeHumInternal(humPerOp);
                be.radianceStorage.addRadianceInternal(radiancePerOp);
                be.grayCounter += radiancePerOp;
                int operationsPerGray = FablemechConfig.RESONATOR_OPERATIONS_PER_GRAY.get();
                while (be.grayCounter >= operationsPerGray) {
                    be.grayCounter -= operationsPerGray;
                    ChunkBloomData.addGray(serverLevel, pos, 1);
                }
                changed = true;
            }
            if (changed) {
                be.setChanged();
                if (be.smokeCooldown <= 0) {
                    be.smokeCooldown = 10;
                    serverLevel.sendParticles(ParticleTypes.ASH,
                            pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 3, 0.25, 0.25, 0.25, 0.01);
                }
            }
        }

        if (be.radianceStorage.getRadianceStored() > 0) {
            int moved = RadianceEnergy.pushToNeighbors(level, pos, be.radianceStorage,
                    FablemechConfig.RESONATOR_PUSH_PER_TICK.get());
            if (moved > 0) {
                be.setChanged();
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Hum", humStorage.getHumStored());
        tag.putInt("Radiance", radianceStorage.getRadianceStored());
        tag.putFloat("Progress", progress);
        tag.putInt("GrayCounter", grayCounter);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        humStorage.setHumStored(tag.getInt("Hum"));
        radianceStorage.setRadianceStored(tag.getInt("Radiance"));
        progress = tag.getFloat("Progress");
        grayCounter = tag.getInt("GrayCounter");
    }
}
