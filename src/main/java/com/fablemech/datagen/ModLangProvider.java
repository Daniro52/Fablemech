package com.fablemech.datagen;

import com.fablemech.Fablemech;
import com.fablemech.registry.ModBlocks;
import com.fablemech.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

/**
 * Translations: en_us and ru_ru.
 */
public final class ModLangProvider extends LanguageProvider {
    private final boolean russian;

    public ModLangProvider(PackOutput output, String locale, boolean russian) {
        super(output, Fablemech.MOD_ID, locale);
        this.russian = russian;
    }

    @Override
    protected void addTranslations() {
        if (russian) {
            // Metals & ores
            addBlock(ModBlocks.BRASS_BLOCK, "Латунный блок");
            addItem(ModItems.BRASS_INGOT, "Латунный слиток");
            addItem(ModItems.BRASS_GEAR, "Латунная шестерня");
            addBlock(ModBlocks.ZINC_ORE, "Цинковая руда");
            addBlock(ModBlocks.DEEPSLATE_ZINC_ORE, "Глубинносланцевая цинковая руда");
            addItem(ModItems.RAW_ZINC, "Сырой цинк");
            addItem(ModItems.ZINC_INGOT, "Цинковый слиток");
            addBlock(ModBlocks.ZINC_BLOCK, "Цинковый блок");
            addBlock(ModBlocks.RAW_ZINC_BLOCK, "Блок сырого цинка");
            // Starwood
            addBlock(ModBlocks.STARWOOD_LOG, "Звёздное бревно");
            addBlock(ModBlocks.STARWOOD_WOOD, "Звёздная древесина");
            addBlock(ModBlocks.STARWOOD_PLANKS, "Звёздные доски");
            addBlock(ModBlocks.STARWOOD_LEAVES, "Звёздная листва");
            addBlock(ModBlocks.STARWOOD_SAPLING, "Саженец звёздного древа");
            // Glowbloom
            addBlock(ModBlocks.GLOWBLOOM, "Светоцвет");
            addItem(ModItems.GLOWBLOOM_SEEDS, "Семена Светоцвета");
            addItem(ModItems.GLOWBLOOM_PETALS, "Лепестки Светоцвета");
            // Hum machines (M2)
            addBlock(ModBlocks.HAND_CRANK, "Ручной привод");
            addBlock(ModBlocks.WINDMILL, "Ветряк");
            addBlock(ModBlocks.FLYWHEEL, "Маховик");
            addBlock(ModBlocks.COPPER_VEIN, "Медная жила");
            add("message.fablemech.hum", "Гул: %s / %s");
            // World
            add("biome.fablemech.singing_forest", "Поющий лес");
            // UI / config
            add("itemGroup.fablemech", "Фейблмек");
            add("fablemech.configuration.bloomBaselineNormal", "Базовое Цветение (обычные чанки)");
            add("fablemech.configuration.bloomBaselineSingingForest", "Базовое Цветение (Поющий лес)");
        } else {
            // Metals & ores
            addBlock(ModBlocks.BRASS_BLOCK, "Brass Block");
            addItem(ModItems.BRASS_INGOT, "Brass Ingot");
            addItem(ModItems.BRASS_GEAR, "Brass Gear");
            addBlock(ModBlocks.ZINC_ORE, "Zinc Ore");
            addBlock(ModBlocks.DEEPSLATE_ZINC_ORE, "Deepslate Zinc Ore");
            addItem(ModItems.RAW_ZINC, "Raw Zinc");
            addItem(ModItems.ZINC_INGOT, "Zinc Ingot");
            addBlock(ModBlocks.ZINC_BLOCK, "Block of Zinc");
            addBlock(ModBlocks.RAW_ZINC_BLOCK, "Block of Raw Zinc");
            // Starwood
            addBlock(ModBlocks.STARWOOD_LOG, "Starwood Log");
            addBlock(ModBlocks.STARWOOD_WOOD, "Starwood Wood");
            addBlock(ModBlocks.STARWOOD_PLANKS, "Starwood Planks");
            addBlock(ModBlocks.STARWOOD_LEAVES, "Starwood Leaves");
            addBlock(ModBlocks.STARWOOD_SAPLING, "Starwood Sapling");
            // Glowbloom
            addBlock(ModBlocks.GLOWBLOOM, "Glowbloom");
            addItem(ModItems.GLOWBLOOM_SEEDS, "Glowbloom Seeds");
            addItem(ModItems.GLOWBLOOM_PETALS, "Glowbloom Petals");
            // Hum machines (M2)
            addBlock(ModBlocks.HAND_CRANK, "Hand Crank");
            addBlock(ModBlocks.WINDMILL, "Windmill");
            addBlock(ModBlocks.FLYWHEEL, "Flywheel");
            addBlock(ModBlocks.COPPER_VEIN, "Copper Vein");
            add("message.fablemech.hum", "Hum: %s / %s");
            // World
            add("biome.fablemech.singing_forest", "Singing Forest");
            // UI / config
            add("itemGroup.fablemech", "Fablemech");
            add("fablemech.configuration.bloomBaselineNormal", "Baseline Bloom (normal chunks)");
            add("fablemech.configuration.bloomBaselineSingingForest", "Baseline Bloom (Singing Forest)");
        }
    }
}
