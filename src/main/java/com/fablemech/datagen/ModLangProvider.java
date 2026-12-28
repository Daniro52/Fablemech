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
            add("message.fablemech.hand_crank.transferred", "Ручной привод: +%s Гула → в приёмнике %s / %s");
            add("message.fablemech.hand_crank.full", "Ручной привод: приёмник полон (%s / %s)");
            add("message.fablemech.hand_crank.no_target", "Ручной привод: рядом нет приёмника Гула");
            // Radiance machines & flowers (M3)
            addItem(ModItems.AMETHYST_LENS, "Аметистовая линза");
            addBlock(ModBlocks.RESONATOR, "Резонатор");
            addBlock(ModBlocks.GLIMMER_POD, "Гриб-накопитель");
            addBlock(ModBlocks.LIGHTVINE, "Светолиана");
            addBlock(ModBlocks.FIREFLY_LANTERN, "Светляковый фонарь");
            addBlock(ModBlocks.CHIMEBELL, "Колокольчик-резонатор");
            addItem(ModItems.CHIMEBELL_SEEDS, "Семена Колокольчика-резонатора");
            addBlock(ModBlocks.ASH_LILY, "Пепельная лилия");
            addItem(ModItems.ASH_LILY_SEEDS, "Семена Пепельной лилии");
            add("message.fablemech.radiance", "Сияние: %s / %s");
            add("message.fablemech.bloom", "Цветение: %s | Серость: %s");
            add("message.fablemech.resonator_status", "Гул: %s/%s | Сияние: %s/%s | Цветение: %s | Серость: %s");
            add("message.fablemech.yes", "да");
            add("message.fablemech.no", "нет");
            add("message.fablemech.glowbloom_status", "Светоцвет %s/%s | Сияние: %s/%s | свет: %s (нужно 9+) | вода рядом: %s | день: %s | Цветение: %s | Серость: %s");
            add("message.fablemech.chimebell_status", "Колокольчик %s/%s | Сияние: %s/%s | машина рядом: %s | источник Гула рядом: %s | Цветение: %s | Серость: %s");
            add("message.fablemech.lantern_status", "Фонарь: Сияние %s/%s | горит: %s");
            // Tulip Mill & Turbine Tulip (M4)
            addBlock(ModBlocks.TULIP_MILL, "Мельница-тюльпан");
            addBlock(ModBlocks.TURBINE_TULIP, "Турбинный тюльпан");
            addItem(ModItems.TURBINE_BULB, "Луковица турбинного тюльпана");
            addItem(ModItems.TURBINE_TULIP, "Турбинный тюльпан");
            addItem(ModItems.WILTED_TULIP, "Увядший тюльпан");
            add("message.fablemech.tulip.fresh", "свежий");
            add("message.fablemech.tulip.wilted", "увядший");
            add("message.fablemech.tulip.empty", "пусто");
            add("message.fablemech.tulip_mill_status", "Мельница-тюльпан: Сияние %s/%s | Гул %s/%s | вода: %s | Цветение: %s (нужно %s+) | тюльпан: %s | Серость: %s");
            // Logistics (M5)
            addBlock(ModBlocks.ROOT_PIPE, "Ростовая труба");
            add("message.fablemech.root_pipe_status", "Ростовая труба: фильтр: %s | буфер: %s");
            add("message.fablemech.root_pipe.filter_set", "Фильтр трубы: %s");
            add("message.fablemech.root_pipe.filter_cleared", "Фильтр трубы снят");
            add("message.fablemech.filter.none", "нет");
            add("message.fablemech.buffer.empty", "пусто");
            add("message.fablemech.buffer.count", "%s × %s");
            // Garden Automaton (M6)
            addBlock(ModBlocks.GARDEN_AUTOMATON, "Садовый автомат");
            add("message.fablemech.garden_automaton_status", "Садовый автомат: Гул %s/%s | Цветение: %s | Серость: %s");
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
            add("message.fablemech.hand_crank.transferred", "Hand Crank: +%s Hum → receiver %s / %s");
            add("message.fablemech.hand_crank.full", "Hand Crank: receiver is full (%s / %s)");
            add("message.fablemech.hand_crank.no_target", "Hand Crank: no Hum receiver nearby");
            // Radiance machines & flowers (M3)
            addItem(ModItems.AMETHYST_LENS, "Amethyst Lens");
            addBlock(ModBlocks.RESONATOR, "Resonator");
            addBlock(ModBlocks.GLIMMER_POD, "Glimmer Pod");
            addBlock(ModBlocks.LIGHTVINE, "Lightvine");
            addBlock(ModBlocks.FIREFLY_LANTERN, "Firefly Lantern");
            addBlock(ModBlocks.CHIMEBELL, "Chimebell");
            addItem(ModItems.CHIMEBELL_SEEDS, "Chimebell Seeds");
            addBlock(ModBlocks.ASH_LILY, "Ash Lily");
            addItem(ModItems.ASH_LILY_SEEDS, "Ash Lily Seeds");
            add("message.fablemech.radiance", "Radiance: %s / %s");
            add("message.fablemech.bloom", "Bloom: %s | Gray: %s");
            add("message.fablemech.resonator_status", "Hum: %s/%s | Radiance: %s/%s | Bloom: %s | Gray: %s");
            add("message.fablemech.yes", "yes");
            add("message.fablemech.no", "no");
            add("message.fablemech.glowbloom_status", "Glowbloom %s/%s | Radiance: %s/%s | light: %s (needs 9+) | water nearby: %s | day: %s | Bloom: %s | Gray: %s");
            add("message.fablemech.chimebell_status", "Chimebell %s/%s | Radiance: %s/%s | machine nearby: %s | Hum source nearby: %s | Bloom: %s | Gray: %s");
            add("message.fablemech.lantern_status", "Lantern: Radiance %s/%s | lit: %s");
            // Tulip Mill & Turbine Tulip (M4)
            addBlock(ModBlocks.TULIP_MILL, "Tulip Mill");
            addBlock(ModBlocks.TURBINE_TULIP, "Turbine Tulip");
            addItem(ModItems.TURBINE_BULB, "Turbine Bulb");
            addItem(ModItems.TURBINE_TULIP, "Turbine Tulip");
            addItem(ModItems.WILTED_TULIP, "Wilted Tulip");
            add("message.fablemech.tulip.fresh", "fresh");
            add("message.fablemech.tulip.wilted", "wilted");
            add("message.fablemech.tulip.empty", "empty");
            add("message.fablemech.tulip_mill_status", "Tulip Mill: Radiance %s/%s | Hum %s/%s | water: %s | Bloom: %s (needs %s+) | tulip: %s | Gray: %s");
            // Logistics (M5)
            addBlock(ModBlocks.ROOT_PIPE, "Root Pipe");
            add("message.fablemech.root_pipe_status", "Root Pipe: filter: %s | buffer: %s");
            add("message.fablemech.root_pipe.filter_set", "Pipe filter: %s");
            add("message.fablemech.root_pipe.filter_cleared", "Pipe filter cleared");
            add("message.fablemech.filter.none", "none");
            add("message.fablemech.buffer.empty", "empty");
            add("message.fablemech.buffer.count", "%s × %s");
            // Garden Automaton (M6)
            addBlock(ModBlocks.GARDEN_AUTOMATON, "Garden Automaton");
            add("message.fablemech.garden_automaton_status", "Garden Automaton: Hum %s/%s | Bloom: %s | Gray: %s");
            // World
            add("biome.fablemech.singing_forest", "Singing Forest");
            // UI / config
            add("itemGroup.fablemech", "Fablemech");
            add("fablemech.configuration.bloomBaselineNormal", "Baseline Bloom (normal chunks)");
            add("fablemech.configuration.bloomBaselineSingingForest", "Baseline Bloom (Singing Forest)");
        }
    }
}
