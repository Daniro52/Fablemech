package com.fablemech.world;

import com.fablemech.Fablemech;
import com.fablemech.config.FablemechConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.HashSet;
import java.util.Set;

/**
 * Once per second: natural Bloom recovery and visible Bloom effects (ashen motes in withered chunks,
 * floating fireflies in thriving ones) for chunks around players.
 */
@EventBusSubscriber(modid = Fablemech.MOD_ID)
public final class ChunkBloomEvents {
    private static final int CHUNK_RADIUS = 3;

    private ChunkBloomEvents() {
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        for (ServerLevel level : event.getServer().getAllLevels()) {
            if (level.getGameTime() % 20 != 0) {
                continue;
            }
            ChunkBloomData data = ChunkBloomData.get(level);
            Set<ChunkPos> seen = new HashSet<>();
            for (ServerPlayer player : level.players()) {
                ChunkPos center = player.chunkPosition();
                for (int dx = -CHUNK_RADIUS; dx <= CHUNK_RADIUS; dx++) {
                    for (int dz = -CHUNK_RADIUS; dz <= CHUNK_RADIUS; dz++) {
                        ChunkPos chunkPos = new ChunkPos(center.x + dx, center.z + dz);
                        if (!seen.add(chunkPos)) {
                            continue;
                        }
                        ChunkBloomData.ChunkStats stats = data.getOrCreate(level, chunkPos);
                        data.tickNaturalRegen(stats);
                        emitParticles(level, chunkPos, stats);
                    }
                }
            }
        }
    }

    private static void emitParticles(ServerLevel level, ChunkPos chunkPos, ChunkBloomData.ChunkStats stats) {
        boolean low = stats.bloom < FablemechConfig.BLOOM_WITHERED_THRESHOLD.get();
        boolean high = stats.bloom >= FablemechConfig.BLOOM_HIGH_THRESHOLD.get();
        if (!low && !high) {
            return;
        }
        int x = chunkPos.getMinBlockX() + level.random.nextInt(16);
        int z = chunkPos.getMinBlockZ() + level.random.nextInt(16);
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
        if (low) {
            // Withered chunk: slow ashen dust hanging over the ground.
            level.sendParticles(ParticleTypes.ASH, x + 0.5, y + 0.3, z + 0.5, 6, 3.0, 0.2, 3.0, 0.01);
        } else {
            // Thriving chunk: drifting glowing motes, like fireflies.
            level.sendParticles(ParticleTypes.END_ROD, x + 0.5, y + 0.6, z + 0.5, 3, 3.5, 0.5, 3.5, 0.01);
        }
    }
}
