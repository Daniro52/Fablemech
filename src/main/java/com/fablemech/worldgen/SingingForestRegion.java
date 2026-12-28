package com.fablemech.worldgen;

import com.fablemech.Fablemech;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Climate;
import terrablender.api.Region;
import terrablender.api.RegionType;
import terrablender.api.VanillaParameterOverlayBuilder;

import java.util.function.Consumer;

import static terrablender.api.ParameterUtils.*;

/**
 * TerraBlender region that places the Singing Forest in the overworld among vanilla biomes.
 * <p>
 * Weight 1 versus the vanilla overworld region's default weight 10 makes the region rare
 * (roughly 1/11 of region selection), and the climate span narrows it further.
 */
public final class SingingForestRegion extends Region {
    public SingingForestRegion() {
        super(ResourceLocation.fromNamespaceAndPath(Fablemech.MOD_ID, "overworld"),
                RegionType.OVERWORLD,
                1);
    }

    @Override
    public void addBiomes(Registry<Biome> registry,
                          Consumer<Pair<Climate.ParameterPoint, ResourceKey<Biome>>> mapper) {
        // Overlay builder: inside our region, climate points that do not match Singing Forest fall back
        // to vanilla biomes instead of snapping the whole region to the nearest custom entry.
        VanillaParameterOverlayBuilder overlay = new VanillaParameterOverlayBuilder();

        new ParameterPointListBuilder()
                .temperature(Temperature.span(Temperature.COOL, Temperature.NEUTRAL))
                .humidity(Humidity.span(Humidity.WET, Humidity.HUMID))
                .continentalness(Continentalness.INLAND)
                .erosion(Erosion.span(Erosion.EROSION_1, Erosion.EROSION_4))
                .depth(Depth.SURFACE)
                .weirdness(Weirdness.FULL_RANGE)
                .build()
                .forEach(point -> overlay.add(point, ModBiomes.SINGING_FOREST));

        overlay.build().forEach(mapper);
    }
}
