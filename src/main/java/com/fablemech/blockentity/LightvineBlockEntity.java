package com.fablemech.blockentity;

import com.fablemech.config.FablemechConfig;
import com.fablemech.energy.IRadianceStorage;
import com.fablemech.energy.RadianceEnergy;
import com.fablemech.energy.RadianceStorage;
import com.fablemech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lightvine: the Radiance conduit — the magic twin of Copper Vein.
 * <p>
 * A small internal buffer that pushes Radiance into adjacent receivers (Glimmer Pods, Firefly Lanterns,
 * future machines) up to the transfer rate and balances Radiance with adjacent Lightvines.
 * Producers (Glowbloom, Chimebell, Ash Lily, Resonator) push Radiance into Lightvines themselves.
 */
public class LightvineBlockEntity extends BlockEntity {
    private final RadianceStorage radianceStorage;

    public LightvineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LIGHTVINE.get(), pos, state);
        int capacity = FablemechConfig.LIGHTVINE_CAPACITY.get();
        this.radianceStorage = new RadianceStorage(capacity, capacity, capacity);
    }

    public RadianceStorage getRadianceStorage() {
        return radianceStorage;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, LightvineBlockEntity be) {
        if (be.radianceStorage.getRadianceStored() <= 0) {
            return;
        }
        int rate = FablemechConfig.LIGHTVINE_TRANSFER_RATE.get();

        for (Direction dir : Direction.values()) {
            int stored = be.radianceStorage.getRadianceStored();
            if (stored <= 0) {
                break;
            }
            BlockPos neighborPos = pos.relative(dir);
            BlockEntity neighborBe = level.getBlockEntity(neighborPos);
            IRadianceStorage neighbor = RadianceEnergy.getStorage(level, neighborPos, dir.getOpposite());
            if (neighbor == null || neighbor == be.radianceStorage) {
                continue;
            }

            if (neighborBe instanceof LightvineBlockEntity other) {
                // Conduit-to-conduit balancing: move Radiance from the fuller vine to the emptier one.
                int diff = stored - other.radianceStorage.getRadianceStored();
                if (diff > 1) {
                    int toSend = Math.min(rate, diff / 2);
                    int moved = other.radianceStorage.receiveRadiance(toSend, false);
                    if (moved > 0) {
                        be.radianceStorage.removeRadianceInternal(moved);
                        be.setChanged();
                        other.setChanged();
                    }
                }
            } else if (neighbor.canReceiveRadiance()) {
                // Deliver Radiance to a receiver (Glimmer Pod, Firefly Lantern, future machine).
                int toSend = Math.min(rate, stored);
                int accepted = neighbor.receiveRadiance(toSend, true);
                if (accepted > 0) {
                    int moved = neighbor.receiveRadiance(accepted, false);
                    if (moved > 0) {
                        be.radianceStorage.removeRadianceInternal(moved);
                        be.setChanged();
                    }
                }
            }
        }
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
