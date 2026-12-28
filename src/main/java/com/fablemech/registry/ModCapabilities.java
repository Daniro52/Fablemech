package com.fablemech.registry;

import com.fablemech.Fablemech;
import com.fablemech.energy.IHumStorage;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Custom block capabilities for Fablemech.
 * <p>
 * {@link #HUM} exposes every Hum storage/conduit to the rest of the world via
 * {@code level.getCapability(ModCapabilities.HUM, pos, side)} (see {@code HumEnergy}).
 */
@EventBusSubscriber(modid = Fablemech.MOD_ID)
public final class ModCapabilities {
    public static final BlockCapability<IHumStorage, @Nullable Direction> HUM = BlockCapability.createSided(
            ResourceLocation.fromNamespaceAndPath(Fablemech.MOD_ID, "hum"), IHumStorage.class);

    private ModCapabilities() {
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(HUM, ModBlockEntities.WINDMILL.get(), (be, side) -> be.getHumStorage());
        event.registerBlockEntity(HUM, ModBlockEntities.FLYWHEEL.get(), (be, side) -> be.getHumStorage());
        event.registerBlockEntity(HUM, ModBlockEntities.COPPER_VEIN.get(), (be, side) -> be.getHumStorage());
    }
}
