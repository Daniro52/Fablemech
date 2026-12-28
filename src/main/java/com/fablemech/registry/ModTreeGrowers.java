package com.fablemech.registry;

import com.fablemech.worldgen.ModConfiguredFeatures;
import net.minecraft.world.level.block.grower.TreeGrower;

import java.util.Optional;

/**
 * Tree growers for Fablemech saplings.
 */
public final class ModTreeGrowers {
    /**
     * Starwood: a single sapling grows a normal Starwood tree, four saplings in a 2x2 square grow a giant one.
     */
    public static final TreeGrower STARWOOD = new TreeGrower(
            "starwood",
            Optional.of(ModConfiguredFeatures.STARWOOD_GIANT_TREE),
            Optional.of(ModConfiguredFeatures.STARWOOD_TREE),
            Optional.empty());

    private ModTreeGrowers() {
    }
}
