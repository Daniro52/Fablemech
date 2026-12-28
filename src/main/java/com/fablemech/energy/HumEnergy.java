package com.fablemech.energy;

import com.fablemech.registry.ModCapabilities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * Helpers for working with Hum storages and the Hum capability.
 */
public final class HumEnergy {
    private HumEnergy() {
    }

    /**
     * Queries the Hum storage at a position (optionally from a specific side).
     */
    @Nullable
    public static IHumStorage getStorage(Level level, BlockPos pos, @Nullable Direction side) {
        return level.getCapability(ModCapabilities.HUM, pos, side);
    }

    /**
     * Shows the stored Hum in the player's action bar (temporary UI until machines get real screens).
     */
    public static void showHum(Player player, IHumStorage storage) {
        player.displayClientMessage(
                Component.translatable("message.fablemech.hum", storage.getHumStored(), storage.getHumCapacity()), true);
    }
}
