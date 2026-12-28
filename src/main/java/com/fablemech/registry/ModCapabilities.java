package com.fablemech.registry;

import com.fablemech.Fablemech;
import com.fablemech.energy.IHumStorage;
import com.fablemech.energy.IRadianceStorage;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Custom block capabilities for Fablemech.
 * <p>
 * {@link #HUM} exposes Hum storages/conduits, {@link #RADIANCE} exposes Radiance storages/conduits.
 * Query them via {@code HumEnergy.getStorage(...)} / {@code RadianceEnergy.getStorage(...)}.
 */
@EventBusSubscriber(modid = Fablemech.MOD_ID)
public final class ModCapabilities {
    public static final BlockCapability<IHumStorage, @Nullable Direction> HUM = BlockCapability.createSided(
            ResourceLocation.fromNamespaceAndPath(Fablemech.MOD_ID, "hum"), IHumStorage.class);

    public static final BlockCapability<IRadianceStorage, @Nullable Direction> RADIANCE = BlockCapability.createSided(
            ResourceLocation.fromNamespaceAndPath(Fablemech.MOD_ID, "radiance"), IRadianceStorage.class);

    private ModCapabilities() {
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        // Hum
        event.registerBlockEntity(HUM, ModBlockEntities.WINDMILL.get(), (be, side) -> be.getHumStorage());
        event.registerBlockEntity(HUM, ModBlockEntities.FLYWHEEL.get(), (be, side) -> be.getHumStorage());
        event.registerBlockEntity(HUM, ModBlockEntities.COPPER_VEIN.get(), (be, side) -> be.getHumStorage());
        event.registerBlockEntity(HUM, ModBlockEntities.RESONATOR.get(), (be, side) -> be.getHumStorage());
        event.registerBlockEntity(HUM, ModBlockEntities.TULIP_MILL.get(), (be, side) -> be.getHumStorage());
        event.registerBlockEntity(HUM, ModBlockEntities.GARDEN_AUTOMATON.get(), (be, side) -> be.getHumStorage());
        event.registerBlockEntity(HUM, ModBlockEntities.STORY_SPINNER.get(), (be, side) -> be.getHumStorage());
        event.registerBlockEntity(HUM, ModBlockEntities.HEART_FLOWER.get(), (be, side) -> be.getHumStorage());

        // Item handlers: Tulip Mill's living slot, Garden Automaton's 9-slot harvest buffer, Story Spinner's 4 slots
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.TULIP_MILL.get(), (be, side) -> be.getTulipHandler());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.GARDEN_AUTOMATON.get(), (be, side) -> be.getInventory());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ModBlockEntities.STORY_SPINNER.get(), (be, side) -> be.getInventory());

        // Radiance: storages, conduits and consumers (producers push Radiance themselves and do not expose it)
        event.registerBlockEntity(RADIANCE, ModBlockEntities.GLIMMER_POD.get(), (be, side) -> be.getRadianceStorage());
        event.registerBlockEntity(RADIANCE, ModBlockEntities.LIGHTVINE.get(), (be, side) -> be.getRadianceStorage());
        event.registerBlockEntity(RADIANCE, ModBlockEntities.FIREFLY_LANTERN.get(), (be, side) -> be.getRadianceStorage());
        event.registerBlockEntity(RADIANCE, ModBlockEntities.STORY_SPINNER.get(), (be, side) -> be.getRadianceStorage());
        event.registerBlockEntity(RADIANCE, ModBlockEntities.HEART_FLOWER.get(), (be, side) -> be.getRadianceStorage());
    }
}
