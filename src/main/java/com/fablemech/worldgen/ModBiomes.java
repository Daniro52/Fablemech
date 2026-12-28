package com.fablemech.worldgen;

import com.fablemech.Fablemech;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BiomeDefaultFeatures;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.AmbientParticleSettings;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.BiomeSpecialEffects;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

/**
 * Biomes for Fablemech.
 */
public final class ModBiomes {
    /** Singing Forest — a rare fairytale forest of giant Starwood trees and glowing Glowbloom flowers. */
    public static final ResourceKey<Biome> SINGING_FOREST = ResourceKey.create(Registries.BIOME,
            ResourceLocation.fromNamespaceAndPath(Fablemech.MOD_ID, "singing_forest"));

    private ModBiomes() {
    }

    public static void bootstrap(BootstrapContext<Biome> context) {
        HolderGetter<PlacedFeature> placedFeatures = context.lookup(Registries.PLACED_FEATURE);
        HolderGetter<ConfiguredWorldCarver<?>> carvers = context.lookup(Registries.CONFIGURED_CARVER);

        // Same overworld skeleton as vanilla forests (carvers, lakes, ores, springs, etc.)
        BiomeGenerationSettings.Builder generation = new BiomeGenerationSettings.Builder(placedFeatures, carvers);
        BiomeDefaultFeatures.addDefaultCarversAndLakes(generation);
        BiomeDefaultFeatures.addDefaultCrystalFormations(generation);
        BiomeDefaultFeatures.addDefaultMonsterRoom(generation);
        BiomeDefaultFeatures.addDefaultUndergroundVariety(generation);
        BiomeDefaultFeatures.addDefaultSprings(generation);
        BiomeDefaultFeatures.addSurfaceFreezing(generation);
        BiomeDefaultFeatures.addDefaultOres(generation);
        BiomeDefaultFeatures.addDefaultSoftDisks(generation);

        // Vegetation: giant and normal Starwoods, Glowbloom patches, grass, a few vanilla flowers and mushrooms.
        // Order matters: features shared with vanilla biomes must keep the same relative order,
        // otherwise Minecraft's feature sorter reports a "Feature order cycle" when generating chunks.
        generation.addFeature(GenerationStep.Decoration.LAKES, ModPlacedFeatures.SINGING_PONDS);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatures.STARWOOD_GIANT_TREES);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatures.STARWOOD_TREES);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatures.PINK_BLOSSOM_TREES);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatures.GLOWBLOOM_PATCHES);
        generation.addFeature(GenerationStep.Decoration.VEGETAL_DECORATION, ModPlacedFeatures.SINGING_MEADOWS);
        BiomeDefaultFeatures.addDefaultFlowers(generation);
        BiomeDefaultFeatures.addForestGrass(generation);
        BiomeDefaultFeatures.addDefaultMushrooms(generation);

        // Fauna: ordinary farm animals, wolves, rabbits, plus common overworld monsters.
        MobSpawnSettings.Builder spawns = new MobSpawnSettings.Builder();
        BiomeDefaultFeatures.farmAnimals(spawns);
        spawns.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.WOLF, 5, 2, 4));
        spawns.addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(EntityType.RABBIT, 4, 2, 3));
        BiomeDefaultFeatures.commonSpawns(spawns);

        // Fairytale twilight colours: lavender fog and periwinkle sky, emerald-turquoise grass and foliage, glow motes.
        BiomeSpecialEffects effects = new BiomeSpecialEffects.Builder()
                .fogColor(0xC9C6F0)
                .skyColor(0x8E9CE6)
                .waterColor(0x41B8C6)
                .waterFogColor(0x2C7F90)
                .foliageColorOverride(0x4FC3A1)
                .grassColorOverride(0x5BC8A6)
                .ambientParticle(new AmbientParticleSettings(ParticleTypes.END_ROD, 0.0016F))
                .build();

        context.register(SINGING_FOREST, new Biome.BiomeBuilder()
                .hasPrecipitation(true)
                .temperature(0.7F)
                .downfall(0.8F)
                .specialEffects(effects)
                .mobSpawnSettings(spawns.build())
                .generationSettings(generation.build())
                .build());
    }
}
