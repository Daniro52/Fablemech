package com.fablemech.energy;

import com.fablemech.registry.ModCapabilities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Helpers for working with Radiance storages and the Radiance capability.
 */
public final class RadianceEnergy {
    private RadianceEnergy() {
    }

    /**
     * Queries the Radiance storage at a position (optionally from a specific side).
     */
    @Nullable
    public static IRadianceStorage getStorage(Level level, BlockPos pos, @Nullable Direction side) {
        return level.getCapability(ModCapabilities.RADIANCE, pos, side);
    }

    /**
     * Pushes Radiance from a producer/conduit buffer into every adjacent receiver.
     *
     * @return total amount pushed
     */
    public static int pushToNeighbors(Level level, BlockPos pos, RadianceStorage source, int maxPerTarget) {
        int totalMoved = 0;
        for (Direction dir : Direction.values()) {
            int available = source.getRadianceStored();
            if (available <= 0) {
                break;
            }
            IRadianceStorage target = getStorage(level, pos.relative(dir), dir.getOpposite());
            if (target == null || !target.canReceiveRadiance()) {
                continue;
            }
            int offered = Math.min(maxPerTarget, available);
            int accepted = target.receiveRadiance(offered, true);
            if (accepted > 0) {
                int moved = target.receiveRadiance(accepted, false);
                if (moved > 0) {
                    source.removeRadianceInternal(moved);
                    totalMoved += moved;
                }
            }
        }
        return totalMoved;
    }

    /**
     * Shows the stored Radiance in the player's action bar.
     */
    public static void showRadiance(Player player, IRadianceStorage storage) {
        player.displayClientMessage(
                Component.translatable("message.fablemech.radiance", storage.getRadianceStored(), storage.getRadianceCapacity()), true);
    }
}
