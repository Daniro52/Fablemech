package com.fablemech.worldgen;

/**
 * Shared worldgen lock: voxel trees, koi gardens and ponds check their surroundings and place
 * blocks non-atomically, so concurrent feature generation must not interleave and overlap them.
 */
final class ForestBuildLock {
    static final Object LOCK = new Object();

    private ForestBuildLock() {
    }
}
