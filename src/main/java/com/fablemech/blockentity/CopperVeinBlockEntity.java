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
 * Copper Vein: the first Hum conduit.
 * <p>
 * A small internal buffer that:
 * <ul>
 *     <li>pushes Hum into adjacent receivers (flywheels, future machines) up to the transfer rate;</li>
 *     <li>balances Hum with adjacent copper veins (energy diffuses towards the emptier conduit).</li>
 * </ul>
 * Generators push Hum into conduits by themselves; conduits never pull from storages, which keeps the
 * flow one-directional and free of energy loops.
 */
public class CopperVeinBlockEntity extends BlockEntity {
    private final HumStorage humStorage;

    public CopperVeinBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COPPER_VEIN.get(), pos, state);
        int capacity = FablemechConfig.COPPER_VEIN_CAPACITY.get();
        this.humStorage = new HumStorage(capacity, capacity, capacity);
    }

    public HumStorage getHumStorage() {
        return humStorage;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CopperVeinBlockEntity be) {
        if (be.humStorage.getHumStored() <= 0) {
            return;
        }
        int rate = FablemechConfig.COPPER_VEIN_TRANSFER_RATE.get();

        for (Direction dir : Direction.values()) {
            int stored = be.humStorage.getHumStored();
            if (stored <= 0) {
                break;
            }
            BlockPos neighborPos = pos.relative(dir);
            BlockEntity neighborBe = level.getBlockEntity(neighborPos);
            IHumStorage neighbor = HumEnergy.getStorage(level, neighborPos, dir.getOpposite());
            if (neighbor == null || neighbor == be.humStorage) {
                continue;
            }

            if (neighborBe instanceof CopperVeinBlockEntity other) {
                // Conduit-to-conduit balancing: move Hum from the fuller conduit to the emptier one.
                int diff = stored - other.humStorage.getHumStored();
                if (diff > 1) {
                    int toSend = Math.min(rate, diff / 2);
                    int moved = other.humStorage.receiveHum(toSend, false);
                    if (moved > 0) {
                        be.humStorage.removeHumInternal(moved);
                        be.setChanged();
                        other.setChanged();
                    }
                }
            } else if (neighbor.canReceiveHum()) {
                // Deliver Hum to a receiver (flywheel, machine).
                int toSend = Math.min(rate, stored);
                int accepted = neighbor.receiveHum(toSend, true);
                if (accepted > 0) {
                    int moved = neighbor.receiveHum(accepted, false);
                    if (moved > 0) {
                        be.humStorage.removeHumInternal(moved);
                        be.setChanged();
                    }
                }
            }
        }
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
