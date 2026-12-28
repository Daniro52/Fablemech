package com.fablemech.energy;

/**
 * Energy storage for Radiance — the living magic energy of Fablemech.
 * <p>
 * All amounts are whole Radiance units. Implementations must safely clamp values.
 */
public interface IRadianceStorage {
    /** Current amount of stored Radiance. */
    int getRadianceStored();

    /** Maximum amount of Radiance this storage can hold. */
    int getRadianceCapacity();

    /** Whether this storage accepts Radiance from outside. */
    default boolean canReceiveRadiance() {
        return true;
    }

    /** Whether this storage allows Radiance to be extracted from outside. */
    default boolean canExtractRadiance() {
        return true;
    }

    /**
     * Inserts up to {@code amount} Radiance.
     *
     * @return the amount actually accepted (0 if none)
     */
    int receiveRadiance(int amount, boolean simulate);

    /**
     * Removes up to {@code amount} Radiance.
     *
     * @return the amount actually extracted (0 if none)
     */
    int extractRadiance(int amount, boolean simulate);

    /** Free space left in this storage. */
    default int getRadianceSpace() {
        return Math.max(0, getRadianceCapacity() - getRadianceStored());
    }
}
