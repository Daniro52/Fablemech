package com.fablemech.energy;

/**
 * Plain integer Radiance storage with configurable receive/extract limits.
 */
public class RadianceStorage implements IRadianceStorage {
    private final int capacity;
    private final int maxReceive;
    private final int maxExtract;
    private int stored;

    public RadianceStorage(int capacity, int maxReceive, int maxExtract) {
        this.capacity = Math.max(0, capacity);
        this.maxReceive = Math.max(0, maxReceive);
        this.maxExtract = Math.max(0, maxExtract);
        this.stored = 0;
    }

    @Override
    public int getRadianceStored() {
        return stored;
    }

    @Override
    public int getRadianceCapacity() {
        return capacity;
    }

    @Override
    public boolean canReceiveRadiance() {
        return maxReceive > 0;
    }

    @Override
    public boolean canExtractRadiance() {
        return maxExtract > 0;
    }

    @Override
    public int receiveRadiance(int amount, boolean simulate) {
        if (amount <= 0 || maxReceive <= 0) {
            return 0;
        }
        int accepted = Math.min(Math.min(amount, maxReceive), capacity - stored);
        if (accepted <= 0) {
            return 0;
        }
        if (!simulate) {
            stored += accepted;
        }
        return accepted;
    }

    @Override
    public int extractRadiance(int amount, boolean simulate) {
        if (amount <= 0 || maxExtract <= 0) {
            return 0;
        }
        int extracted = Math.min(Math.min(amount, maxExtract), stored);
        if (extracted <= 0) {
            return 0;
        }
        if (!simulate) {
            stored -= extracted;
        }
        return extracted;
    }

    /**
     * Adds Radiance produced internally by this block, ignoring the external receive limit.
     * Used by producers: Glowbloom, Chimebell, Ash Lily, Resonator.
     */
    public int addRadianceInternal(int amount) {
        if (amount <= 0) {
            return 0;
        }
        int added = Math.min(amount, capacity - stored);
        if (added <= 0) {
            return 0;
        }
        stored += added;
        return added;
    }

    /**
     * Removes Radiance pushed out or consumed by this block itself, ignoring the external extract limit.
     */
    public int removeRadianceInternal(int amount) {
        if (amount <= 0) {
            return 0;
        }
        int removed = Math.min(amount, stored);
        if (removed <= 0) {
            return 0;
        }
        stored -= removed;
        return removed;
    }

    public void setRadianceStored(int amount) {
        this.stored = Math.max(0, Math.min(capacity, amount));
    }
}
