package com.fablemech.blockentity;

import com.fablemech.config.FablemechConfig;
import com.fablemech.energy.HumEnergy;
import com.fablemech.energy.HumStorage;
import com.fablemech.energy.IHumStorage;
import com.fablemech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Windmill: generates Hum when it has open sky above it.
 * <p>
 * 2 Hum per second at normal height, doubled above y=120 (both configurable).
 * Generated Hum is accumulated in an internal buffer and pushed to adjacent storages/conduits every tick.
 */
public class WindmillBlockEntity extends BlockEntity {
    private final HumStorage humStorage;
    private int tickCounter;

    public WindmillBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WINDMILL.get(), pos, state);
        this.humStorage = new HumStorage(FablemechConfig.WINDMILL_BUFFER_CAPACITY.get(), 0, 0);
    }

    public HumStorage getHumStorage() {
        return humStorage;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WindmillBlockEntity be) {
        // Generate once per second so the rate is exactly "Hum per second" regardless of tick rate.
        be.tickCounter++;
        if (be.tickCounter >= 20) {
            be.tickCounter = 0;
            if (level.canSeeSky(pos.above())) {
                int perSecond = FablemechConfig.WINDMILL_HUM_PER_SECOND.get();
                if (pos.getY() > FablemechConfig.WINDMILL_HIGH_ALTITUDE_Y.get()) {
                    perSecond *= FablemechConfig.WINDMILL_HIGH_ALTITUDE_MULTIPLIER.get();
                }
                if (be.humStorage.addHumInternal(perSecond) > 0) {
                    be.setChanged();
                }
            }
        }

        // Push stored Hum into adjacent receivers (flywheels, copper veins, future machines).
        if (be.humStorage.getHumStored() <= 0) {
            return;
        }
        int perTick = FablemechConfig.WINDMILL_PUSH_PER_TICK.get();
        for (Direction dir : Direction.values()) {
            if (be.humStorage.getHumStored() <= 0) {
                break;
            }
            IHumStorage target = HumEnergy.getStorage(level, pos.relative(dir), dir.getOpposite());
            if (target == null || !target.canReceiveHum()) {
                continue;
            }
            int offered = Math.min(perTick, be.humStorage.getHumStored());
            int accepted = target.receiveHum(offered, true);
            if (accepted > 0) {
                int moved = target.receiveHum(accepted, false);
                if (moved > 0) {
                    be.humStorage.removeHumInternal(moved);
                    be.setChanged();
                }
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Hum", humStorage.getHumStored());
        tag.putInt("TickCounter", tickCounter);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        humStorage.setHumStored(tag.getInt("Hum"));
        tickCounter = tag.getInt("TickCounter");
    }
}
