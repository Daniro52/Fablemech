package com.fablemech.energy;

/**
 * Plain integer Hum storage with configurable receive/extract limits.
 */
public class HumStorage implements IHumStorage {
    private final int capacity;
    private final int maxReceive;
    private final int maxExtract;
    private int stored;

    public HumStorage(int capacity, int maxReceive, int maxExtract) {
        this.capacity = Math.max(0, capacity);
        this.maxReceive = Math.max(0, maxReceive);
        this.maxExtract = Math.max(0, maxExtract);
        this.stored = 0;
    }

    @Override
    public int getHumStored() {
        return stored;
    }

    @Override
    public int getHumCapacity() {
        return capacity;
    }

    @Override
    public boolean canReceiveHum() {
        return maxReceive > 0;
    }

    @Override
    public boolean canExtractHum() {
        return maxExtract > 0;
    }

    @Override
    public int receiveHum(int amount, boolean simulate) {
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
    public int extractHum(int amount, boolean simulate) {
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
     * Adds Hum produced internally by this block, ignoring the external receive limit.
     * Used by generators (e.g. the Windmill).
     */
    public int addHumInternal(int amount) {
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
     * Removes Hum pushed out by this block itself, ignoring the external extract limit.
     * Used by generators (e.g. the Windmill) and conduits (Copper Vein).
     */
    public int removeHumInternal(int amount) {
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

    public void setHumStored(int amount) {
        this.stored = Math.max(0, Math.min(capacity, amount));
    }
}
