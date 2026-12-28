package com.fablemech.blockentity;

import com.fablemech.block.HeartFlowerBlock;
import com.fablemech.config.FablemechConfig;
import com.fablemech.energy.HumStorage;
import com.fablemech.energy.RadianceStorage;
import com.fablemech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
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
 * Heart Flower (M9): an arena flower that can be fed Hum or Radiance (through pipes/flower
 * neighbours or the Living Tool) and lights up once its charge threshold is reached. A lit
 * Heart Flower weakens the Gray King's armor when all arena flowers burn together.
 */
public class HeartFlowerBlockEntity extends BlockEntity {
    private final HumStorage humStorage;
    private final RadianceStorage radianceStorage;

    public HeartFlowerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HEART_FLOWER.get(), pos, state);
        int capacity = FablemechConfig.HEART_FLOWER_CAPACITY.get();
        // Accept energy from conduits/flowers, never give it back.
        this.humStorage = new HumStorage(capacity, capacity, 0) {
            @Override
            public int receiveHum(int amount, boolean simulate) {
                int accepted = super.receiveHum(amount, simulate);
                if (accepted > 0 && !simulate) {
                    HeartFlowerBlockEntity.this.setChanged();
                }
                return accepted;
            }
        };
        this.radianceStorage = new RadianceStorage(capacity, capacity, 0) {
            @Override
            public int receiveRadiance(int amount, boolean simulate) {
                int accepted = super.receiveRadiance(amount, simulate);
                if (accepted > 0 && !simulate) {
                    HeartFlowerBlockEntity.this.setChanged();
                }
                return accepted;
            }
        };
    }

    public HumStorage getHumStorage() {
        return humStorage;
    }

    public RadianceStorage getRadianceStorage() {
        return radianceStorage;
    }

    public void clearEnergy() {
        humStorage.setHumStored(0);
        radianceStorage.setRadianceStored(0);
        setChanged();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, HeartFlowerBlockEntity be) {
        if (level instanceof ServerLevel serverLevel && !state.getValue(HeartFlowerBlock.LIT)) {
            be.tryLight(serverLevel, pos, state);
        }
    }

    /**
     * Consumes stored Hum or Radiance and lights the flower if there is enough of either.
     *
     * @return true if the flower lit up right now
     */
    public boolean tryLight(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.getValue(HeartFlowerBlock.LIT)) {
            return false;
        }
        int humCost = FablemechConfig.HEART_FLOWER_HUM_COST.get();
        int radianceCost = FablemechConfig.HEART_FLOWER_RADIANCE_COST.get();
        boolean enoughHum = humStorage.getHumStored() >= humCost;
        boolean enoughRadiance = radianceStorage.getRadianceStored() >= radianceCost;
        if (!enoughHum && !enoughRadiance) {
            return false;
        }
        clearEnergy();
        HeartFlowerBlock.setLit(level, pos, true);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 14, 0.3, 0.3, 0.3, 0.02);
        level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.7F, 1.3F);
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Hum", humStorage.getHumStored());
        tag.putInt("Radiance", radianceStorage.getRadianceStored());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        humStorage.setHumStored(tag.getInt("Hum"));
        radianceStorage.setRadianceStored(tag.getInt("Radiance"));
    }
}
