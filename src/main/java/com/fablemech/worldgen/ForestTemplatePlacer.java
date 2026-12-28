package com.fablemech.worldgen;

import com.fablemech.Fablemech;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Places sanitized NBT structure templates as forest features, with rotation, exact occupied-cell
 * collision checks against existing trees/buildings/ponds, and structure-start bounding-box avoidance.
 */
final class ForestTemplatePlacer {
    private static final Map<String, Occupancy> OCCUPANCY_CACHE = new HashMap<>();

    record TemplateSpec(ResourceLocation template, String occupancyKey, int weight, int groundLayer) {
    }

    private record Occupancy(int[] x, int[] y, int[] z) {
    }

    private ForestTemplatePlacer() {
    }

    static ResourceLocation templateId(String path) {
        return ResourceLocation.fromNamespaceAndPath(Fablemech.MOD_ID, path);
    }

    static boolean place(WorldGenLevel level, BlockPos origin, RandomSource random, TemplateSpec spec) {
        synchronized (ForestBuildLock.LOCK) {
            return placeLocked(level, origin, random, spec);
        }
    }

    private static boolean placeLocked(WorldGenLevel level, BlockPos origin, RandomSource random, TemplateSpec spec) {
        ServerLevel serverLevel = level.getLevel();
        Optional<StructureTemplate> opt = serverLevel.getStructureManager().get(spec.template());
        if (opt.isEmpty()) {
            return false;
        }
        StructureTemplate template = opt.get();
        Occupancy occupancy = loadOccupancy(spec.occupancyKey());
        if (occupancy == null || occupancy.x.length == 0) {
            return false;
        }
        int sizeX = template.getSize().getX();
        int sizeY = template.getSize().getY();
        int sizeZ = template.getSize().getZ();
        Rotation rotation = Rotation.values()[random.nextInt(4)];
        boolean swapped = rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90;
        int rotX = swapped ? sizeZ : sizeX;
        int rotZ = swapped ? sizeX : sizeZ;
        if (rotX > 48 || rotZ > 48) {
            // Features can only write within the centre chunk +-1 chunk (48x48).
            return false;
        }

        ChunkPos centerChunk = level instanceof WorldGenRegion region ? region.getCenter() : new ChunkPos(origin);
        int minAllowedX = centerChunk.getMinBlockX() - 16;
        int maxAllowedX = centerChunk.getMinBlockX() + 32 - rotX;
        int minAllowedZ = centerChunk.getMinBlockZ() - 16;
        int maxAllowedZ = centerChunk.getMinBlockZ() + 32 - rotZ;
        if (minAllowedX > maxAllowedX || minAllowedZ > maxAllowedZ) {
            return false;
        }
        int minX = Mth.clamp(origin.getX() - rotX / 2, minAllowedX, maxAllowedX);
        int minZ = Mth.clamp(origin.getZ() - rotZ / 2, minAllowedZ, maxAllowedZ);
        int baseY = origin.getY() - 1 - spec.groundLayer();

        int relMinX;
        int relMinZ;
        switch (rotation) {
            case CLOCKWISE_90 -> {
                relMinX = -(sizeZ - 1);
                relMinZ = 0;
            }
            case CLOCKWISE_180 -> {
                relMinX = -(sizeX - 1);
                relMinZ = -(sizeZ - 1);
            }
            case COUNTERCLOCKWISE_90 -> {
                relMinX = 0;
                relMinZ = -(sizeX - 1);
            }
            default -> {
                relMinX = 0;
                relMinZ = 0;
            }
        }
        BlockPos placementOffset = new BlockPos(minX - relMinX, baseY, minZ - relMinZ);

        // Ground under the footprint centre must be natural soil.
        int centerX = minX + rotX / 2;
        int centerZ = minZ + rotZ / 2;
        BlockPos groundPos = new BlockPos(centerX, baseY + spec.groundLayer(), centerZ);
        if (!isSoilGround(level.getBlockState(groundPos))) {
            return false;
        }
        BoundingBox body = new BoundingBox(minX, baseY, minZ, minX + rotX - 1, baseY + sizeY - 1, minZ + rotZ - 1);
        BoundingBox keepOut = new BoundingBox(minX - 2, baseY, minZ - 2, minX + rotX + 1, baseY + sizeY + 1, minZ + rotZ + 1);
        if (intersectsStructure(level, keepOut)) {
            return false;
        }

        // Exact occupied-cell collision check: every non-air template block must target natural terrain/air.
        for (int i = 0; i < occupancy.x.length; i++) {
            int ox = occupancy.x[i];
            int oy = occupancy.y[i];
            int oz = occupancy.z[i];
            int rx;
            int rz;
            switch (rotation) {
                case CLOCKWISE_90 -> {
                    rx = -oz;
                    rz = ox;
                }
                case CLOCKWISE_180 -> {
                    rx = -ox;
                    rz = -oz;
                }
                case COUNTERCLOCKWISE_90 -> {
                    rx = oz;
                    rz = -ox;
                }
                default -> {
                    rx = ox;
                    rz = oz;
                }
            }
            BlockPos target = new BlockPos(placementOffset.getX() + rx, placementOffset.getY() + oy,
                    placementOffset.getZ() + rz);
            if (level.isOutsideBuildHeight(target)) {
                return false;
            }
            if (!isReplaceableByBuild(level.getBlockState(target))) {
                return false;
            }
        }

        StructurePlaceSettings settings = new StructurePlaceSettings()
                .setRotation(rotation)
                .setMirror(Mirror.NONE)
                .setRotationPivot(BlockPos.ZERO)
                .setIgnoreEntities(true);
        template.placeInWorld(level, placementOffset, placementOffset, settings, random, 2);
        return true;
    }

    private static Occupancy loadOccupancy(String key) {
        if (OCCUPANCY_CACHE.containsKey(key)) {
            return OCCUPANCY_CACHE.get(key);
        }
        Occupancy occ = null;
        String path = "/data/fablemech/forest_occupancy/" + key + ".json";
        try (InputStream in = ForestTemplatePlacer.class.getResourceAsStream(path)) {
            if (in != null) {
                JsonObject obj = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                JsonArray blocks = obj.getAsJsonArray("blocks");
                int n = blocks.size();
                int[] xs = new int[n];
                int[] ys = new int[n];
                int[] zs = new int[n];
                for (int i = 0; i < n; i++) {
                    JsonArray p = blocks.get(i).getAsJsonArray();
                    xs[i] = p.get(0).getAsInt();
                    ys[i] = p.get(1).getAsInt();
                    zs[i] = p.get(2).getAsInt();
                }
                occ = new Occupancy(xs, ys, zs);
            }
        } catch (Exception e) {
            Fablemech.LOGGER.error("Failed to load forest occupancy list {}", path, e);
        }
        OCCUPANCY_CACHE.put(key, occ);
        return occ;
    }

    /**
     * True if the target block may be overwritten by a forest build (air, natural terrain, plants).
     * Existing tree blocks, structures, garden/pavilion blocks and fluids are preserved.
     */
    static boolean isReplaceableByBuild(BlockState state) {
        if (state.isAir()) {
            return true;
        }
        if (!state.getFluidState().isEmpty()) {
            return false;
        }
        if (state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS) || state.is(BlockTags.PLANKS)) {
            return false;
        }
        if (state.is(BlockTags.DIRT) || state.is(BlockTags.SAND) || state.is(BlockTags.SNOW)
                || state.is(BlockTags.FLOWERS)) {
            return true;
        }
        if (state.is(BlockTags.BASE_STONE_OVERWORLD) || state.is(Blocks.ANDESITE) || state.is(Blocks.DIORITE)
                || state.is(Blocks.GRANITE) || state.is(Blocks.TUFF) || state.is(Blocks.CLAY)
                || state.is(Blocks.GRAVEL) || state.is(Blocks.SAND)) {
            return true;
        }
        if (state.is(Blocks.SHORT_GRASS) || state.is(Blocks.TALL_GRASS) || state.is(Blocks.FERN)
                || state.is(Blocks.LARGE_FERN) || state.is(Blocks.PINK_PETALS) || state.is(Blocks.MOSS_CARPET)
                || state.is(Blocks.DIRT_PATH) || state.is(Blocks.MUD) || state.is(Blocks.MOSS_BLOCK)
                || state.is(Blocks.PODZOL) || state.is(Blocks.ROOTED_DIRT) || state.is(Blocks.MYCELIUM)
                || state.is(Blocks.COARSE_DIRT)) {
            return true;
        }
        return state.canBeReplaced();
    }

    /** Existing natural terrain or water is safe for a pond; anything built by players/trees/structures is not. */
    static boolean isPondSafe(BlockState state) {
        if (isReplaceableByBuild(state)) {
            return true;
        }
        return state.is(Blocks.WATER);
    }

    static boolean isSoilGround(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.PODZOL)
                || state.is(Blocks.MOSS_BLOCK) || state.is(Blocks.ROOTED_DIRT) || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.MYCELIUM) || state.is(Blocks.MUD);
    }

    /**
     * Checks structure starts in nearby proto-chunks so forest builds never grow into a structure.
     * A structure start lives only in its start chunk, while its bounding box can span many chunks
     * (the Elderroot Sanctuary is 97x125 blocks), so we look up to 6 chunks around the build box.
     */
    static boolean intersectsStructure(WorldGenLevel level, BoundingBox box) {
        if (!(level instanceof WorldGenRegion region)) {
            return false;
        }
        ServerLevel serverLevel = region.getLevel();
        List<Structure> structures = new ArrayList<>();
        serverLevel.registryAccess().registryOrThrow(Registries.STRUCTURE).forEach(structures::add);
        int minCX = (box.minX() >> 4) - 6;
        int maxCX = (box.maxX() >> 4) + 6;
        int minCZ = (box.minZ() >> 4) - 6;
        int maxCZ = (box.maxZ() >> 4) + 6;
        for (int cx = minCX; cx <= maxCX; cx++) {
            for (int cz = minCZ; cz <= maxCZ; cz++) {
                if (!region.hasChunk(cx, cz)) {
                    continue;
                }
                ChunkAccess chunk = region.getChunk(cx, cz, ChunkStatus.EMPTY, false);
                if (chunk == null) {
                    continue;
                }
                for (Structure structure : structures) {
                    StructureStart start = chunk.getStartForStructure(structure);
                    if (start != null && start.isValid() && start.getBoundingBox().intersects(box)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
