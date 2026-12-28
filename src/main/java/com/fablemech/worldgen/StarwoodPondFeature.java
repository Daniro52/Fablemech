package com.fablemech.worldgen;

import com.fablemech.block.GlowbloomBlock;
import com.fablemech.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.PinkPetalsBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A fairytale pond for the Singing Forest: an irregular water basin flush with the ground,
 * a mossy flowered rim, vanilla lily pads, and a lantern post or two.
 */
public class StarwoodPondFeature extends Feature<NoneFeatureConfiguration> {
    public StarwoodPondFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        synchronized (ForestBuildLock.LOCK) {
            return placeLocked(context);
        }
    }

    private boolean placeLocked(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        if (!level.getBlockState(origin).isAir() || !level.getBlockState(origin.below()).is(BlockTags.DIRT)) {
            return false;
        }
        int cx = origin.getX();
        int cz = origin.getZ();
        int waterY = origin.getY() - 1;
        int rx = 4 + random.nextInt(4);
        int rz = 4 + random.nextInt(4);
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        // Never carve a pond into trees, gardens, houses or any other structure.
        if (ForestTemplatePlacer.intersectsStructure(level, new net.minecraft.world.level.levelgen.structure.BoundingBox(
                cx - rx - 3, waterY - 4, cz - rz - 3, cx + rx + 3, waterY + 6, cz + rz + 3))) {
            return false;
        }
        for (int dx = -rx - 2; dx <= rx + 2; dx++) {
            for (int dz = -rz - 2; dz <= rz + 2; dz++) {
                for (int dy = -4; dy <= 6; dy++) {
                    BlockState existing = level.getBlockState(cursor.set(cx + dx, waterY + dy, cz + dz));
                    if (!ForestTemplatePlacer.isPondSafe(existing)) {
                        return false;
                    }
                }
            }
        }
        int waterCells = 0;

        // 1) Water basin + rim
        for (int dx = -rx; dx <= rx; dx++) {
            for (int dz = -rz; dz <= rz; dz++) {
                double nd = Math.sqrt((dx / (double) rx) * (dx / (double) rx) + (dz / (double) rz) * (dz / (double) rz));
                nd += 0.07 * Math.sin(dx * 1.3 + dz * 0.7 + cx * 0.11);
                if (nd <= 1.0) {
                    int depth = 1 + (int) Math.round((1.0 - nd) * 3.2);
                    depth = Math.max(1, Math.min(4, depth));
                    for (int k = 0; k < depth; k++) {
                        level.setBlock(cursor.set(cx + dx, waterY - k, cz + dz), Blocks.WATER.defaultBlockState(), 2);
                    }
                    BlockState bed = switch (random.nextInt(5)) {
                        case 0 -> Blocks.CLAY.defaultBlockState();
                        case 1 -> Blocks.GRAVEL.defaultBlockState();
                        case 2, 3 -> Blocks.SAND.defaultBlockState();
                        default -> Blocks.MOSS_BLOCK.defaultBlockState();
                    };
                    level.setBlock(cursor.set(cx + dx, waterY - depth, cz + dz), bed, 2);
                    waterCells++;
                } else if (nd <= 1.34) {
                    cursor.set(cx + dx, waterY, cz + dz);
                    BlockState rim = level.getBlockState(cursor);
                    if (rim.is(BlockTags.DIRT)) {
                        int roll = random.nextInt(100);
                        if (roll < 55) {
                            level.setBlock(cursor, Blocks.MOSS_BLOCK.defaultBlockState(), 2);
                        } else if (roll < 64) {
                            level.setBlock(cursor, Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), 2);
                        } else if (roll < 70) {
                            level.setBlock(cursor, Blocks.STONE_BRICKS.defaultBlockState(), 2);
                        }
                        BlockPos plantPos = cursor.above();
                        if (level.getBlockState(plantPos).isAir()) {
                            decorateRim(level, random, plantPos, nd > 1.12);
                        }
                    } else if (rim.is(Blocks.MOSS_BLOCK) && random.nextInt(8) == 0) {
                        BlockPos plantPos = cursor.above();
                        if (level.getBlockState(plantPos).isAir()) {
                            level.setBlock(plantPos, Blocks.MOSS_CARPET.defaultBlockState(), 2);
                        }
                    }
                }
            }
        }
        if (waterCells < 8) {
            return false;
        }

        // 2) Vanilla lily pads on the water
        int lilies = 4 + random.nextInt(4);
        for (int attempt = 0; attempt < lilies * 4 && lilies > 0; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double radius = Math.sqrt(random.nextDouble()) * 0.78;
            int lx = cx + (int) Math.round(Math.cos(angle) * radius * rx);
            int lz = cz + (int) Math.round(Math.sin(angle) * radius * rz);
            cursor.set(lx, waterY + 1, lz);
            if (level.getBlockState(cursor).isAir() && level.getBlockState(cursor.below()).is(Blocks.WATER)) {
                level.setBlock(cursor, Blocks.LILY_PAD.defaultBlockState(), 2);
                lilies--;
            }
        }

        // 3) One or two lantern posts on the rim
        int posts = 1 + random.nextInt(2);
        for (int attempt = 0; attempt < 20 && posts > 0; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double dist = 1.10 + random.nextDouble() * 0.18;
            int px = cx + (int) Math.round(Math.cos(angle) * dist * rx);
            int pz = cz + (int) Math.round(Math.sin(angle) * dist * rz);
            BlockPos base = new BlockPos(px, waterY, pz);
            BlockState baseState = level.getBlockState(base);
            boolean solidRim = baseState.is(BlockTags.DIRT) || baseState.is(Blocks.MOSS_BLOCK)
                    || baseState.is(Blocks.STONE_BRICKS) || baseState.is(Blocks.MOSSY_STONE_BRICKS);
            if (!solidRim) {
                continue;
            }
            if (!level.getBlockState(base.above()).isAir() || !level.getBlockState(base.above(2)).isAir()
                    || !level.getBlockState(base.above(3)).isAir()) {
                continue;
            }
            level.setBlock(base, Blocks.MOSS_BLOCK.defaultBlockState(), 2);
            level.setBlock(base.above(), ModBlocks.STARWOOD_LOG.get().defaultBlockState(), 2);
            level.setBlock(base.above(2), ModBlocks.STARWOOD_PLANKS.get().defaultBlockState(), 2);
            level.setBlock(base.above(3), Blocks.LANTERN.defaultBlockState(), 2);
            posts--;
        }

        // 4) A little flowering azalea or bamboo accent on the rim
        if (random.nextInt(100) < 70) {
            tryPlaceRimPlant(level, random, cx, cz, waterY, rx, rz, Blocks.FLOWERING_AZALEA.defaultBlockState());
        }
        if (random.nextInt(100) < 45) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            int bx = cx + (int) Math.round(Math.cos(angle) * 1.14 * rx);
            int bz = cz + (int) Math.round(Math.sin(angle) * 1.14 * rz);
            BlockPos base = new BlockPos(bx, waterY, bz);
            if (base.distManhattan(new BlockPos(cx, waterY, cz)) > 0 && level.getBlockState(base).is(BlockTags.DIRT)) {
                level.setBlock(base, Blocks.MOSS_BLOCK.defaultBlockState(), 2);
                int height = 2 + random.nextInt(3);
                for (int i = 1; i <= height; i++) {
                    BlockPos p = base.above(i);
                    if (level.getBlockState(p).isAir()) {
                        level.setBlock(p, Blocks.BAMBOO.defaultBlockState(), 2);
                    }
                }
            }
        }
        return true;
    }

    private static void decorateRim(WorldGenLevel level, RandomSource random, BlockPos pos, boolean outer) {
        int roll = random.nextInt(100);
        BlockState plant = null;
        if (roll < 30) {
            int amount = outer ? 2 + random.nextInt(3) : 1 + random.nextInt(3);
            plant = Blocks.PINK_PETALS.defaultBlockState().setValue(PinkPetalsBlock.AMOUNT, amount);
        } else if (roll < 42) {
            plant = Blocks.ALLIUM.defaultBlockState();
        } else if (roll < 52) {
            plant = Blocks.BLUE_ORCHID.defaultBlockState();
        } else if (roll < 62) {
            plant = Blocks.LILY_OF_THE_VALLEY.defaultBlockState();
        } else if (roll < 70) {
            plant = Blocks.AZURE_BLUET.defaultBlockState();
        } else if (roll < 80) {
            plant = Blocks.FERN.defaultBlockState();
        } else if (roll < 85 && outer) {
            plant = Blocks.FLOWERING_AZALEA.defaultBlockState();
        } else if (roll < 89 && outer) {
            plant = ModBlocks.GLOWBLOOM.get().defaultBlockState().setValue(GlowbloomBlock.AGE, GlowbloomBlock.MAX_AGE);
        }
        if (plant != null && plant.canSurvive(level, pos)) {
            level.setBlock(pos, plant, 2);
        }
    }

    private static void tryPlaceRimPlant(WorldGenLevel level, RandomSource random, int cx, int cz, int waterY,
                                         int rx, int rz, BlockState plant) {
        for (int attempt = 0; attempt < 10; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            int ax = cx + (int) Math.round(Math.cos(angle) * 1.2 * rx);
            int az = cz + (int) Math.round(Math.sin(angle) * 1.2 * rz);
            BlockPos base = new BlockPos(ax, waterY, az);
            if (level.getBlockState(base).is(BlockTags.DIRT) && level.getBlockState(base.above()).isAir()) {
                level.setBlock(base, Blocks.MOSS_BLOCK.defaultBlockState(), 2);
                BlockPos pos = base.above();
                if (plant.canSurvive(level, pos)) {
                    level.setBlock(pos, plant, 2);
                    return;
                }
            }
        }
    }
}
