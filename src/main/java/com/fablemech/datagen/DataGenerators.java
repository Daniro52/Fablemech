package com.fablemech.datagen;

import com.fablemech.Fablemech;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;

/**
 * Central data generation entry point.
 * <p>
 * Run with {@code ./gradlew runData}; output goes to {@code src/generated/resources}.
 */
@EventBusSubscriber(modid = Fablemech.MOD_ID)
public final class DataGenerators {
    private DataGenerators() {
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper existing = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookup = event.getLookupProvider();

        // Client assets: blockstates, models, translations
        generator.addProvider(event.includeClient(), new ModBlockStateProvider(output, existing));
        generator.addProvider(event.includeClient(), new ModItemModelProvider(output, existing));
        generator.addProvider(event.includeClient(), new ModLangProvider(output, "en_us", false));
        generator.addProvider(event.includeClient(), new ModLangProvider(output, "ru_ru", true));

        // Server data: recipes, loot tables, tags
        generator.addProvider(event.includeServer(), new ModRecipeProvider(output, lookup));
        generator.addProvider(event.includeServer(), new ModLootTableProvider(output, lookup));
        generator.addProvider(event.includeServer(), new ModBlockTagsProvider(output, lookup, existing));
    }
}
