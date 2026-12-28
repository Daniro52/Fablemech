package com.fablemech.energy;

/**
 * Energy storage for Hum — the mechanical energy of Fablemech.
 * <p>
 * All amounts are whole Hum units. Implementations must safely clamp values.
 */
public interface IHumStorage {
    /** Current amount of stored Hum. */
    int getHumStored();

    /** Maximum amount of Hum this storage can hold. */
    int getHumCapacity();

    /** Whether this storage accepts Hum from outside. */
    default boolean canReceiveHum() {
        return true;
    }

    /** Whether this storage allows Hum to be extracted from outside. */
    default boolean canExtractHum() {
        return true;
    }

    /**
     * Inserts up to {@code amount} Hum.
     *
     * @return the amount actually accepted (0 if none)
     */
    int receiveHum(int amount, boolean simulate);

    /**
     * Removes up to {@code amount} Hum.
     *
     * @return the amount actually extracted (0 if none)
     */
    int extractHum(int amount, boolean simulate);

    /** Free space left in this storage. */
    default int getHumSpace() {
        return Math.max(0, getHumCapacity() - getHumStored());
    }
}
