package com.fablemech.world;

import com.fablemech.Fablemech;
import com.fablemech.config.FablemechConfig;
import com.fablemech.worldgen.ModBiomes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;

/**
 * Per-chunk Bloom and Gray values, saved in the level's data storage.
 * <p>
 * Bloom (0-100) is the "aliveness" of a chunk; Gray (0-100) is the dullness.
 * Every unit of Gray that appears also eats one unit of Bloom. Gray is cleaned by Ash Lilies,
 * Bloom is restored by Ash Lilies, Firefly Lanterns and slowly recovers by itself when Gray is gone.
 */
public final class ChunkBloomData extends SavedData {
    public static final String DATA_NAME = Fablemech.MOD_ID + "_chunk_bloom";
    public static final int MAX_BLOOM = 100;
    public static final int MAX_GRAY = 100;

    public static final class ChunkStats {
        public int bloom;
        public int gray;
        public int baseline;
        /** Transient counter (ticks of natural recovery accumulated), not saved. */
        public int regenTicks;

        public ChunkStats(int bloom, int gray, int baseline) {
            this.bloom = bloom;
            this.gray = gray;
            this.baseline = baseline;
        }
    }

    private final Map<ChunkPos, ChunkStats> chunks = new HashMap<>();

    private ChunkBloomData() {
    }

    public static SavedData.Factory<ChunkBloomData> factory() {
        return new SavedData.Factory<>(ChunkBloomData::new, ChunkBloomData::load, null);
    }

    public static ChunkBloomData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(factory(), DATA_NAME);
    }

    public static ChunkStats stats(ServerLevel level, BlockPos pos) {
        return get(level).getOrCreate(level, new ChunkPos(pos));
    }

    public static int getBloom(ServerLevel level, BlockPos pos) {
        return stats(level, pos).bloom;
    }

    public static int getGray(ServerLevel level, BlockPos pos) {
        return stats(level, pos).gray;
    }

    public ChunkStats getOrCreate(ServerLevel level, ChunkPos chunkPos) {
        return chunks.computeIfAbsent(chunkPos, cp -> {
            BlockPos sample = new BlockPos(cp.getMinBlockX() + 8, 64, cp.getMinBlockZ() + 8);
            boolean forest = level.getBiome(sample).is(ModBiomes.SINGING_FOREST);
            int baseline = forest
                    ? FablemechConfig.BLOOM_BASELINE_SINGING_FOREST.get()
                    : FablemechConfig.BLOOM_BASELINE_NORMAL.get();
            return new ChunkStats(baseline, 0, baseline);
        });
    }

    /**
     * Adds Gray to the chunk. Every added unit of Gray also lowers Bloom by one ("Gray eats Bloom").
     */
    public static void addGray(ServerLevel level, BlockPos pos, int amount) {
        if (amount <= 0) {
            return;
        }
        ChunkBloomData data = get(level);
        ChunkStats stats = data.getOrCreate(level, new ChunkPos(pos));
        int newGray = Math.min(MAX_GRAY, stats.gray + amount);
        int added = newGray - stats.gray;
        if (added <= 0) {
            return;
        }
        stats.gray = newGray;
        stats.bloom = Math.max(0, stats.bloom - added);
        stats.regenTicks = 0;
        data.setDirty();
    }

    /**
     * Restores Bloom in the chunk, up to 100.
     */
    public static void addBloom(ServerLevel level, BlockPos pos, int amount) {
        if (amount <= 0) {
            return;
        }
        ChunkBloomData data = get(level);
        ChunkStats stats = data.getOrCreate(level, new ChunkPos(pos));
        int newBloom = Math.min(MAX_BLOOM, stats.bloom + amount);
        if (newBloom == stats.bloom) {
            return;
        }
        stats.bloom = newBloom;
        data.setDirty();
    }

    /**
     * Removes Gray from the chunk (Ash Lily).
     *
     * @return how much Gray was actually removed
     */
    public static int removeGray(ServerLevel level, BlockPos pos, int amount) {
        if (amount <= 0) {
            return 0;
        }
        ChunkBloomData data = get(level);
        ChunkStats stats = data.getOrCreate(level, new ChunkPos(pos));
        int removed = Math.min(stats.gray, amount);
        if (removed <= 0) {
            return 0;
        }
        stats.gray -= removed;
        data.setDirty();
        return removed;
    }

    /**
     * Machine speed multiplier from Bloom: +15% at high Bloom, -20% at low Bloom, -50% when withered.
     */
    public static float machineSpeedFactor(ServerLevel level, BlockPos pos) {
        int bloom = getBloom(level, pos);
        if (bloom >= FablemechConfig.BLOOM_HIGH_THRESHOLD.get()) {
            return 1.15F;
        }
        if (bloom >= FablemechConfig.BLOOM_LOW_THRESHOLD.get()) {
            return 1.0F;
        }
        if (bloom >= FablemechConfig.BLOOM_WITHERED_THRESHOLD.get()) {
            return 0.8F;
        }
        return 0.5F;
    }

    /**
     * Random-tick growth divisor for plants: 2 at high Bloom, 3 normal, 5 at low Bloom; 0 = cannot grow (withered).
     */
    public static int plantGrowthDivisor(ServerLevel level, BlockPos pos) {
        int bloom = getBloom(level, pos);
        if (bloom >= FablemechConfig.BLOOM_HIGH_THRESHOLD.get()) {
            return 2;
        }
        if (bloom >= FablemechConfig.BLOOM_LOW_THRESHOLD.get()) {
            return 3;
        }
        if (bloom >= FablemechConfig.BLOOM_WITHERED_THRESHOLD.get()) {
            return 5;
        }
        return 0;
    }

    /**
     * Slow natural Bloom recovery when a chunk has no Gray and is below its baseline.
     * Called once per second for chunks near players.
     *
     * @return 1 if Bloom was restored by one point, otherwise 0
     */
    public int tickNaturalRegen(ChunkStats stats) {
        if (stats.gray > 0) {
            stats.regenTicks = 0;
            return 0;
        }
        if (stats.bloom >= stats.baseline) {
            stats.regenTicks = 0;
            return 0;
        }
        stats.regenTicks += 20;
        if (stats.regenTicks >= FablemechConfig.BLOOM_NATURAL_REGEN_TICKS.get()) {
            stats.regenTicks = 0;
            stats.bloom = Math.min(stats.baseline, stats.bloom + 1);
            setDirty();
            return 1;
        }
        return 0;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Map.Entry<ChunkPos, ChunkStats> entry : chunks.entrySet()) {
            CompoundTag chunkTag = new CompoundTag();
            chunkTag.putInt("X", entry.getKey().x);
            chunkTag.putInt("Z", entry.getKey().z);
            chunkTag.putInt("Bloom", entry.getValue().bloom);
            chunkTag.putInt("Gray", entry.getValue().gray);
            chunkTag.putInt("Baseline", entry.getValue().baseline);
            list.add(chunkTag);
        }
        tag.put("Chunks", list);
        return tag;
    }

    private static ChunkBloomData load(CompoundTag tag, HolderLookup.Provider registries) {
        ChunkBloomData data = new ChunkBloomData();
        ListTag list = tag.getList("Chunks", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag chunkTag = list.getCompound(i);
            ChunkPos pos = new ChunkPos(chunkTag.getInt("X"), chunkTag.getInt("Z"));
            data.chunks.put(pos, new ChunkStats(
                    chunkTag.getInt("Bloom"),
                    chunkTag.getInt("Gray"),
                    chunkTag.getInt("Baseline")));
        }
        return data;
    }
}
