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
            // Book, motifs, tales & story recipes (M7)
            addBlock(ModBlocks.STORY_SPINNER, "Прялка сказок");
            addItem(ModItems.BOOK_OF_WONDERS, "Книга чудес");
            addItem(ModItems.MOTIF_SPROUT, "Мотив Ростка");
            addItem(ModItems.MOTIF_HUM, "Мотив Гудения");
            addItem(ModItems.MOTIF_GRAY, "Мотив Серости");
            addItem(ModItems.MOTIF_WIND, "Мотив Ветра");
            addItem(ModItems.TALE_FIRST_SPROUT, "Сказка о Первом Ростке");
            addItem(ModItems.TALE_GRAY_HAZE, "Сказка о Сером Тумане");
            addItem(ModItems.TALE_WIND_TULIP, "Сказка о Ветре и Тюльпане");
            addItem(ModItems.RADIANCE_CRYSTAL, "Кристалл Сияния");
            addItem(ModItems.PURIFYING_DUST, "Очищающий порошок");
            addItem(ModItems.CRYSTAL_TULIP, "Хрустальный тюльпан");
            add("message.fablemech.motif_found", "Найден мотив: %s");
            add("message.fablemech.tale_woven", "Сплетена сказка: %s");
            add("message.fablemech.purifying_dust.used", "Серость очищена! Цветение: %s | Серость: %s");
            add("message.fablemech.purifying_dust.no_gray", "Здесь нечего очищать: Серости нет");
            add("message.fablemech.story_spinner_status", "Прялка сказок: Гул %s/%s | Сияние %s/%s | мотивы: %s/3 (%s) | плетение: %s%%");
            add("message.fablemech.story_spinner.busy", "Прялка занята плетением — подожди");
            add("message.fablemech.story_spinner.motifs_returned", "Мотивы возвращены");
            add("message.fablemech.spinner.no_motifs", "мотивов нет");
            add("message.fablemech.spinner.match", "складываются в сказку");
            add("message.fablemech.spinner.no_match", "не складываются в сказку");
            // Living Tool & grafts (M8)
            addItem(ModItems.LIVING_TOOL, "Живой инструмент");
            addItem(ModItems.GRAFT_LIGHT, "Прививка Света");
            addItem(ModItems.MODULE_HASTE, "Модуль Спешки");
            add("message.fablemech.living_tool.mode_key", "Живой инструмент: режим Ключа");
            add("message.fablemech.living_tool.mode_staff", "Живой инструмент: режим Посоха");
            add("message.fablemech.living_tool.mode.key", "Ключ");
            add("message.fablemech.living_tool.mode.staff", "Посох");
            add("message.fablemech.living_tool.status", "Живой инструмент: режим %s | Сияние %s/%s | прививки: %s");
            add("message.fablemech.living_tool.grafts.none", "нет");
            add("message.fablemech.living_tool.full", "Живой инструмент уже заряжен полностью (%s/%s)");
            add("message.fablemech.living_tool.source_empty", "Источник пуст — Сияния нет");
            add("message.fablemech.living_tool.charged", "Заряд Сияния: %s/%s (+%s)");
            add("message.fablemech.living_tool.no_charge", "Мало Сияния для импульса: %s/%s");
            add("message.fablemech.living_tool.machine_status", "%s — %s");
            add("message.fablemech.living_tool.energy_both", "Гул %s/%s | Сияние %s/%s");
            add("message.fablemech.living_tool.energy_hum", "Гул %s/%s");
            add("message.fablemech.living_tool.energy_radiance", "Сияние %s/%s");
            add("message.fablemech.living_tool.dismantled", "Машина разобрана: %s");
            add("message.fablemech.garden_automaton.replant_on", "Садовый автомат: пересадка растений включена");
            add("message.fablemech.garden_automaton.replant_off", "Садовый автомат: пересадка растений выключена");
            add("tooltip.fablemech.living_tool.mode", "Режим: %s");
            add("tooltip.fablemech.living_tool.charge", "Сияние: %s/%s");
            add("tooltip.fablemech.living_tool.hint_toggle", "ПКМ в воздухе — сменить Ключ/Посох; Shift+ПКМ — статус");
            add("tooltip.fablemech.living_tool.hint_key", "Ключ: ПКМ по машине — настроить или осмотреть, Shift+ПКМ — разобрать");
            add("tooltip.fablemech.living_tool.hint_staff", "Посох: ПКМ по Светоцвету или Грибу-накопителю — заряд; ЛКМ — импульс Сияния");
            add("tooltip.fablemech.graft.light", "Прививка Света: импульс шире и сильнее, враги дольше светятся");
            add("tooltip.fablemech.module.haste", "Модуль Спешки: +50% к скорости добычи");
            add("tooltip.fablemech.graft.apply", "Соедини с Живым инструментом на верстаке");
            // Forgotten Workshop arena & Gray King (M9)
            addBlock(ModBlocks.WORKSHOP_CORE, "Сердце мастерской");
            addBlock(ModBlocks.HEART_FLOWER, "Сердечный цветок");
            addItem(ModItems.MOTIF_CROWN, "Мотив Короны");
            addItem(ModItems.CROWN_SEED, "Семя Короны");
            add("entity.fablemech.gray_king", "Серый Король");
            add("entity.fablemech.wilted", "Увядший");
            add("boss.fablemech.gray_king", "Серый Король");
            add("boss.fablemech.gray_king.broken", "Серый Король — броня осыпалась!");
            add("boss.fablemech.gray_king.rage", "Серый Король — ярость");
            add("message.fablemech.workshop_core.asleep", "Сердце мастерской спит. Вложи Кристалл Сияния (ПКМ), чтобы призвать Серого Короля.");
            add("message.fablemech.workshop_core.active", "Сердце мастерской пылает: Серый Король уже пробуждён!");
            add("message.fablemech.workshop_core.no_room", "Над Сердцем мастерской нет места, чтобы пробудить Короля");
            add("message.fablemech.workshop_core.awakened", "Сердце мастерской вспыхивает — Серый Король пробудился!");
            add("message.fablemech.heart_flower.status", "Сердечный цветок: горит — %s | Гул %s/%s | Сияние %s/%s");
            add("message.fablemech.heart_flower.lit", "Сердечный цветок зажжён!");
            add("message.fablemech.heart_flower.already_lit", "Сердечный цветок уже горит");
            add("message.fablemech.heart_flower.fed", "Сердечный цветок напитан Сиянием: %s/%s");
            add("message.fablemech.heart_flower.need_charge", "Нужно Сияние: заряди Посох у Светоцвета или Гриба-накопителя (нужно %s, в цветке %s)");
            add("message.fablemech.gray_king.armored_hint", "Серая броня держит удар! Зажги сердечные цветки на арене.");
            add("message.fablemech.gray_king.armor_broken", "Броня Серого Короля осыпалась! Бей, пока она не вернулась!");
            add("message.fablemech.gray_king.armor_restored", "Серая броня Серого Короля снова сомкнулась!");
            add("message.fablemech.gray_king.phase2", "Серый Король в ярости! Увядшие поднимаются из земли!");
            add("message.fablemech.gray_king.defeated", "Серый Король побеждён! Мотив Короны — твой.");
            add("tooltip.fablemech.crown_seed", "Семя нового цветка из короны Серого Короля. Пока дремлет — задел на будущие главы.");
            // Fairytale building blocks (M11)
            addBlock(ModBlocks.STARWOOD_STAIRS, "Ступени из звёздных досок");
            addBlock(ModBlocks.STARWOOD_SLAB, "Плита из звёздных досок");
            addBlock(ModBlocks.STARWOOD_DOOR, "Дверь из звёздных досок");
            addBlock(ModBlocks.AMETHYST_SHINGLES, "Аметистовая черепица");
            addBlock(ModBlocks.AMETHYST_SHINGLE_STAIRS, "Ступени из аметистовой черепицы");
            addBlock(ModBlocks.AMETHYST_SHINGLE_SLAB, "Плита из аметистовой черепицы");
            addBlock(ModBlocks.TOWER_BRICKS, "Башенные кирпичи");
            addBlock(ModBlocks.TOWER_BRICK_STAIRS, "Ступени из башенных кирпичей");
            addBlock(ModBlocks.TOWER_BRICK_SLAB, "Плита из башенных кирпичей");
            addBlock(ModBlocks.MOON_LILY, "Лунная кувшинка");
            // Advancements (M10)
            add("advancements.fablemech.root.title", "Фейблмек");
            add("advancements.fablemech.root.description", "Открой Книгу чудес и услышь зов Поющего леса.");
            add("advancements.fablemech.sprout.title", "Первое чудо");
            add("advancements.fablemech.sprout.description", "Собери или посади Светоцвет — и получишь Мотив Ростка.");
            add("advancements.fablemech.hum.title", "Первый гул");
            add("advancements.fablemech.hum.description", "Получи Гул ручным приводом, ветряком или медной жилой.");
            add("advancements.fablemech.gray.title", "Цена серости");
            add("advancements.fablemech.gray.description", "Обзаведись Пепельной лилией или Колокольчиком — узнай Серость.");
            add("advancements.fablemech.wind.title", "Мельница-тюльпан");
            add("advancements.fablemech.wind.description", "Заведи Мельницу-тюльпан или сорви свежий Турбинный тюльпан.");
            add("advancements.fablemech.garden.title", "Садовый конвейер");
            add("advancements.fablemech.garden.description", "Построй Садовый автомат — он сам соберёт и пересадит цветы.");
            add("advancements.fablemech.weave_tale.title", "Сказка сплетена");
            add("advancements.fablemech.weave_tale.description", "Сплети первую сказку в Прялке сказок и забери её.");
            add("advancements.fablemech.living_tool.title", "Живой инструмент");
            add("advancements.fablemech.living_tool.description", "Смастери Живой инструмент — ключ и посох в одном.");
            add("advancements.fablemech.workshop.title", "Забытая мастерская");
            add("advancements.fablemech.workshop.description", "Найди серую арену в Поющем лесу и загляни в сундук мастерской.");
            add("advancements.fablemech.gray_king.title", "Серый Король побеждён");
            add("advancements.fablemech.gray_king.description", "Зажги сердечные цветки, сломай серую броню и победи Серого Короля.");
            addBookTranslations(true);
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
            // Book, motifs, tales & story recipes (M7)
            addBlock(ModBlocks.STORY_SPINNER, "Story Spinner");
            addItem(ModItems.BOOK_OF_WONDERS, "Book of Wonders");
            addItem(ModItems.MOTIF_SPROUT, "Motif of the Sprout");
            addItem(ModItems.MOTIF_HUM, "Motif of the Hum");
            addItem(ModItems.MOTIF_GRAY, "Motif of the Gray");
            addItem(ModItems.MOTIF_WIND, "Motif of the Wind");
            addItem(ModItems.TALE_FIRST_SPROUT, "Tale of the First Sprout");
            addItem(ModItems.TALE_GRAY_HAZE, "Tale of the Gray Haze");
            addItem(ModItems.TALE_WIND_TULIP, "Tale of the Wind and the Tulip");
            addItem(ModItems.RADIANCE_CRYSTAL, "Radiance Crystal");
            addItem(ModItems.PURIFYING_DUST, "Purifying Dust");
            addItem(ModItems.CRYSTAL_TULIP, "Crystal Tulip");
            add("message.fablemech.motif_found", "Motif discovered: %s");
            add("message.fablemech.tale_woven", "Tale woven: %s");
            add("message.fablemech.purifying_dust.used", "Gray purified! Bloom: %s | Gray: %s");
            add("message.fablemech.purifying_dust.no_gray", "Nothing to purify here: no Gray");
            add("message.fablemech.story_spinner_status", "Story Spinner: Hum %s/%s | Radiance %s/%s | motifs: %s/3 (%s) | weaving: %s%%");
            add("message.fablemech.story_spinner.busy", "The Story Spinner is busy weaving — wait");
            add("message.fablemech.story_spinner.motifs_returned", "Motifs returned");
            add("message.fablemech.spinner.no_motifs", "no motifs");
            add("message.fablemech.spinner.match", "match a tale");
            add("message.fablemech.spinner.no_match", "match no tale");
            // Living Tool & grafts (M8)
            addItem(ModItems.LIVING_TOOL, "Living Tool");
            addItem(ModItems.GRAFT_LIGHT, "Graft of Light");
            addItem(ModItems.MODULE_HASTE, "Module of Haste");
            add("message.fablemech.living_tool.mode_key", "Living Tool: Key mode");
            add("message.fablemech.living_tool.mode_staff", "Living Tool: Staff mode");
            add("message.fablemech.living_tool.mode.key", "Key");
            add("message.fablemech.living_tool.mode.staff", "Staff");
            add("message.fablemech.living_tool.status", "Living Tool: mode %s | Radiance %s/%s | grafts: %s");
            add("message.fablemech.living_tool.grafts.none", "none");
            add("message.fablemech.living_tool.full", "The Living Tool is already fully charged (%s/%s)");
            add("message.fablemech.living_tool.source_empty", "The source is empty — no Radiance");
            add("message.fablemech.living_tool.charged", "Radiance charge: %s/%s (+%s)");
            add("message.fablemech.living_tool.no_charge", "Not enough Radiance for an impulse: %s/%s");
            add("message.fablemech.living_tool.machine_status", "%s — %s");
            add("message.fablemech.living_tool.energy_both", "Hum %s/%s | Radiance %s/%s");
            add("message.fablemech.living_tool.energy_hum", "Hum %s/%s");
            add("message.fablemech.living_tool.energy_radiance", "Radiance %s/%s");
            add("message.fablemech.living_tool.dismantled", "Machine dismantled: %s");
            add("message.fablemech.garden_automaton.replant_on", "Garden Automaton: replanting enabled");
            add("message.fablemech.garden_automaton.replant_off", "Garden Automaton: replanting disabled");
            add("tooltip.fablemech.living_tool.mode", "Mode: %s");
            add("tooltip.fablemech.living_tool.charge", "Radiance: %s/%s");
            add("tooltip.fablemech.living_tool.hint_toggle", "Right-click in the air — switch Key/Staff; Shift+right-click — status");
            add("tooltip.fablemech.living_tool.hint_key", "Key: right-click a machine to tune or inspect, Shift+right-click to dismantle");
            add("tooltip.fablemech.living_tool.hint_staff", "Staff: right-click a Glowbloom or Glimmer Pod to charge; left-click — Radiance impulse");
            add("tooltip.fablemech.graft.light", "Graft of Light: wider, stronger impulse; enemies glow longer");
            add("tooltip.fablemech.module.haste", "Module of Haste: +50% mining speed");
            add("tooltip.fablemech.graft.apply", "Combine with the Living Tool at a crafting table");
            // Forgotten Workshop arena & Gray King (M9)
            addBlock(ModBlocks.WORKSHOP_CORE, "Workshop Core");
            addBlock(ModBlocks.HEART_FLOWER, "Heart Flower");
            addItem(ModItems.MOTIF_CROWN, "Motif of the Crown");
            addItem(ModItems.CROWN_SEED, "Crown Seed");
            add("entity.fablemech.gray_king", "Gray King");
            add("entity.fablemech.wilted", "Wilted");
            add("boss.fablemech.gray_king", "Gray King");
            add("boss.fablemech.gray_king.broken", "Gray King — armor shattered!");
            add("boss.fablemech.gray_king.rage", "Gray King — enraged");
            add("message.fablemech.workshop_core.asleep", "The Workshop Core sleeps. Insert a Radiance Crystal (right-click) to summon the Gray King.");
            add("message.fablemech.workshop_core.active", "The Workshop Core blazes: the Gray King is already awakened!");
            add("message.fablemech.workshop_core.no_room", "There is no room above the Workshop Core to awaken the King");
            add("message.fablemech.workshop_core.awakened", "The Workshop Core flares — the Gray King has awakened!");
            add("message.fablemech.heart_flower.status", "Heart Flower: lit — %s | Hum %s/%s | Radiance %s/%s");
            add("message.fablemech.heart_flower.lit", "Heart Flower lit!");
            add("message.fablemech.heart_flower.already_lit", "The Heart Flower is already lit");
            add("message.fablemech.heart_flower.fed", "Heart Flower fed with Radiance: %s/%s");
            add("message.fablemech.heart_flower.need_charge", "Radiance needed: charge the Staff at a Glowbloom or Glimmer Pod (need %s, flower has %s)");
            add("message.fablemech.gray_king.armored_hint", "The gray armor holds! Light the Heart Flowers in the arena.");
            add("message.fablemech.gray_king.armor_broken", "The Gray King's armor has shattered! Strike while it is gone!");
            add("message.fablemech.gray_king.armor_restored", "The Gray King's gray armor has closed again!");
            add("message.fablemech.gray_king.phase2", "The Gray King is enraged! Wilted rise from the ground!");
            add("message.fablemech.gray_king.defeated", "The Gray King is defeated! The Motif of the Crown is yours.");
            add("tooltip.fablemech.crown_seed", "A seed of a new flower from the Gray King's crown. Dormant for now — a hook for future chapters.");
            // Fairytale building blocks (M11)
            addBlock(ModBlocks.STARWOOD_STAIRS, "Starwood Stairs");
            addBlock(ModBlocks.STARWOOD_SLAB, "Starwood Slab");
            addBlock(ModBlocks.STARWOOD_DOOR, "Starwood Door");
            addBlock(ModBlocks.AMETHYST_SHINGLES, "Amethyst Shingles");
            addBlock(ModBlocks.AMETHYST_SHINGLE_STAIRS, "Amethyst Shingle Stairs");
            addBlock(ModBlocks.AMETHYST_SHINGLE_SLAB, "Amethyst Shingle Slab");
            addBlock(ModBlocks.TOWER_BRICKS, "Tower Bricks");
            addBlock(ModBlocks.TOWER_BRICK_STAIRS, "Tower Brick Stairs");
            addBlock(ModBlocks.TOWER_BRICK_SLAB, "Tower Brick Slab");
            addBlock(ModBlocks.MOON_LILY, "Moon Lily");
            // Advancements (M10)
            add("advancements.fablemech.root.title", "Fablemech");
            add("advancements.fablemech.root.description", "Open the Book of Wonders and heed the call of the Singing Forest.");
            add("advancements.fablemech.sprout.title", "First Wonder");
            add("advancements.fablemech.sprout.description", "Harvest or plant a Glowbloom to earn the Motif of the Sprout.");
            add("advancements.fablemech.hum.title", "First Hum");
            add("advancements.fablemech.hum.description", "Get Hum from a Hand Crank, a Windmill or a Copper Vein.");
            add("advancements.fablemech.gray.title", "Price of Gray");
            add("advancements.fablemech.gray.description", "Obtain an Ash Lily or a Chimebell and learn of the Gray.");
            add("advancements.fablemech.wind.title", "Tulip Mill");
            add("advancements.fablemech.wind.description", "Start a Tulip Mill or harvest a fresh Turbine Tulip.");
            add("advancements.fablemech.garden.title", "Garden Line");
            add("advancements.fablemech.garden.description", "Build a Garden Automaton to harvest and replant flowers for you.");
            add("advancements.fablemech.weave_tale.title", "Tale Woven");
            add("advancements.fablemech.weave_tale.description", "Weave your first tale at a Story Spinner and take it.");
            add("advancements.fablemech.living_tool.title", "Living Tool");
            add("advancements.fablemech.living_tool.description", "Craft the Living Tool — a wrench and a staff in one.");
            add("advancements.fablemech.workshop.title", "Forgotten Workshop");
            add("advancements.fablemech.workshop.description", "Find the gray arena in the Singing Forest and open the workshop chest.");
            add("advancements.fablemech.gray_king.title", "Gray King Defeated");
            add("advancements.fablemech.gray_king.description", "Light the Heart Flowers, shatter the gray armor and defeat the Gray King.");
            addBookTranslations(false);
            // World
            add("biome.fablemech.singing_forest", "Singing Forest");
            // UI / config
            add("itemGroup.fablemech", "Fablemech");
            add("fablemech.configuration.bloomBaselineNormal", "Baseline Bloom (normal chunks)");
            add("fablemech.configuration.bloomBaselineSingingForest", "Baseline Bloom (Singing Forest)");
        }
    }

    private void addBookTranslations(boolean russian) {
        if (russian) {
            // UI
            add("book.fablemech.title", "Книга чудес");
            add("book.fablemech.tab.path", "Путь садовника");
            add("book.fablemech.tab.motifs", "Мотивы и сказки");
            add("book.fablemech.tab.codex", "Сад и машины");
            add("book.fablemech.close_hint", "Esc — закрыть");
            add("book.fablemech.scroll_hint", "Колесо мыши — лист %s/%s");
            add("book.fablemech.empty", "Пока пусто…");
            add("book.fablemech.motifs.header", "— Мотивы —");
            add("book.fablemech.tales.header", "— Сказки —");
            add("book.fablemech.tales.help", "Сплети два мотива в Прялке сказок (200 Гула + 100 Сияния, 10 с) — и родится сказка.");
            // Steps
            add("book.fablemech.step.welcome.title", "Добро пожаловать в Поющий лес");
            add("book.fablemech.step.welcome.hint", "Отыщи Поющий лес и его светящиеся цветы — Светоцвет подскажет, что чудо рядом. Найди или сплети первую ниточку сказания.");
            add("book.fablemech.step.first_flower.title", "Первое чудо");
            add("book.fablemech.step.first_flower.hint", "Посади Светоцвет на землю у воды (в трёх шагах от него) — и он одарит тебя Сиянием. Днём, под светом, он поёт громче.");
            add("book.fablemech.step.first_hum.title", "Первый гул");
            add("book.fablemech.step.first_hum.hint", "Возьми Ручной привод да покрути — Гул побежит по медным жилам в Маховик. А Ветряк под открытым небом загудит сам.");
            add("book.fablemech.step.price_of_gray.title", "Цена серости");
            add("book.fablemech.step.price_of_gray.hint", "Приглядись к земле: Резонатор родит Серость, и трава сереет. Посади Пепельную лилию — она съест Серость и вернёт краски.");
            add("book.fablemech.step.tulip_mill.title", "Мельница-тюльпан");
            add("book.fablemech.step.tulip_mill.hint", "Вставь Турбинный тюльпан в Мельницу у воды, подведи Гул — и цветок закрутит турбину. Коли воды нет или Цветение пало ниже 30 — завянет тюльпан.");
            add("book.fablemech.step.garden.title", "Садовый конвейер");
            add("book.fablemech.step.garden.hint", "Построй Садовый автомат да подведи к нему Гул — он сам соберёт и пересадит цветы, а Ростовая труба унесёт урожай в сундук.");
            add("book.fablemech.step.weave_tale.title", "Сплети сказку");
            add("book.fablemech.step.weave_tale.hint", "Поставь Прялку сказок, положи в неё два мотива, подведи 200 Гула и 100 Сияния — и через десять секунд родится сказка.");
            add("book.fablemech.step.living_tool.title", "Живой инструмент");
            add("book.fablemech.step.living_tool.hint", "Смастери Живой инструмент из Кристалла Сияния, двух латунных шестерён, Аметистовой линзы и доски Звёздного древа. ПКМ в воздухе переключает Ключ (настраивает и разбирает машины) и Посох (заряжается Сиянием у Светоцвета или Гриба-накопителя и бьёт магическим импульсом).");
            add("book.fablemech.step.gray_king.title", "Серый Король");
            add("book.fablemech.step.gray_king.hint", "Отыщи в Поющем лесу Забытую мастерскую — серую каменную арену среди зелени. Вложи Кристалл Сияния в Сердце мастерской (ПКМ) — и пробудится Серый Король. Пока его серая броня цела, он почти не чувствует стали: зажги все четыре сердечных цветка на арене (ПКМ Очищающим порошком, Посохом с зарядом Сияния или подведи к ним Гул/Сияние) — и броня осыплется. Во второй фазе он призывает Увядших. Победи его — и получишь Мотив Короны.");
            // Motifs
            add("book.fablemech.motif.sprout.title", "Мотив Ростка");
            add("book.fablemech.motif.sprout.text", "В нём звенит первое чудо: цветок, что раскрылся навстречу свету.");
            add("book.fablemech.motif.sprout.hint", "Говорят, его дарует первый собранный Светоцвет…");
            add("book.fablemech.motif.hum.title", "Мотив Гудения");
            add("book.fablemech.motif.hum.text", "Шестерни поют в нём мерную песню труда.");
            add("book.fablemech.motif.hum.hint", "Коснись Ручного привода или заведи ветряк…");
            add("book.fablemech.motif.gray.title", "Мотив Серости");
            add("book.fablemech.motif.gray.text", "Тихая нота уныния — и всё же в ней есть зерно будущего цветения.");
            add("book.fablemech.motif.gray.hint", "Взрасти семена Пепельной лилии, что едят Серость…");
            add("book.fablemech.motif.wind.title", "Мотив Ветра");
            add("book.fablemech.motif.wind.text", "Ветер, что крутит лепестки-лопасти и не знает Серости.");
            add("book.fablemech.motif.wind.hint", "Заведи Мельницу-тюльпан или сорви свежий Турбинный тюльпан…");
            add("book.fablemech.motif.crown.title", "Мотив Короны");
            add("book.fablemech.motif.crown.text", "Корона из серой пыли, в которой всё же теплится искра прежнего сада.");
            add("book.fablemech.motif.crown.hint", "Победи Серого Короля в Забытой мастерской.");
            // Tales
            add("book.fablemech.tale.first_sprout.title", "Сказка о Первом Ростке");
            add("book.fablemech.tale.first_sprout.text", "О том, как росток и гудение сплелись впервые. Открывает рецепты Кристалла Сияния и Прививки Света.");
            add("book.fablemech.tale.first_sprout.hint", "Сплети мотивы Ростка и Гудения в Прялке сказок.");
            add("book.fablemech.tale.gray_haze.title", "Сказка о Сером Тумане");
            add("book.fablemech.tale.gray_haze.text", "О тумане, что крадёт краски, и о лилии, что его переваривает. Открывает рецепт Очищающего порошка.");
            add("book.fablemech.tale.gray_haze.hint", "Сплети мотивы Серости и Ростка в Прялке сказок.");
            add("book.fablemech.tale.wind_tulip.title", "Сказка о Ветре и Тюльпане");
            add("book.fablemech.tale.wind_tulip.text", "О цветке, что крутит турбину, и о ветре, что не знает Серости. Открывает рецепты Хрустального тюльпана и Модуля Спешки.");
            add("book.fablemech.tale.wind_tulip.hint", "Сплети мотивы Ветра и Гудения в Прялке сказок.");
            // Codex
            add("book.fablemech.codex.glowbloom.title", "Светоцвет");
            add("book.fablemech.codex.glowbloom.text", "Растёт на земле при свете 9+ и воде в радиусе 3. Зрелый цветок днём даёт 1 Сияние/с и светится. Собирай: 2–3 лепестка и 1–3 семени. ПКМ — статус.");
            add("book.fablemech.codex.glowbloom.hint", "Собери первый Светоцвет — и страница откроется.");
            add("book.fablemech.codex.hand_crank.title", "Ручной привод и Гул");
            add("book.fablemech.codex.hand_crank.text", "ПКМ по приводу добавляет +20 Гула в соседний Маховик или Медную жилу. Ветряк даёт 2 Гула/с под открытым небом (×2 выше Y=120), Маховик хранит 4000, Медная жила переносит до 32/тик.");
            add("book.fablemech.codex.hand_crank.hint", "Получи первый Гул — и страница откроется.");
            add("book.fablemech.codex.resonator.title", "Резонатор и равновесие");
            add("book.fablemech.codex.resonator.text", "4 Гула → 1 Сияние (до 1/с), но +1 Серость в чанк за каждые 2 Сияния. Серость съедает Цветение: при Bloom < 40 машины медленнее, < 20 — клинят и растения не растут. Пепельная лилия ест Серость (+2 Цветения за укус), Светляковый фонарь даёт +1 Цветение/мин.");
            add("book.fablemech.codex.resonator.hint", "Узнай Серость — и страница откроется.");
            add("book.fablemech.codex.chimebell.title", "Колокольчик-резонатор");
            add("book.fablemech.codex.chimebell.text", "Растёт при свете 9+ и машине/генераторе в радиусе 5. Зрелый тянет 4 Гула из соседнего Маховика/жилы → 1 Сияние за 2 с (0,5/с), без Серости. ПКМ — статус.");
            add("book.fablemech.codex.chimebell.hint", "Узнай Серость — и страница откроется.");
            add("book.fablemech.codex.tulip_mill.title", "Мельница-тюльпан");
            add("book.fablemech.codex.tulip_mill.text", "2 Гула/с + вода в радиусе 2 + свежий Турбинный тюльпан + Цветение 30+ → 2 Сияния/с, без Серости. Без воды или при Bloom < 30 тюльпан вянет. ПКМ с тюльпаном — вставить, Shift+ПКМ — забрать.");
            add("book.fablemech.codex.tulip_mill.hint", "Заведи Мельницу-тюльпан — и страница откроется.");
            add("book.fablemech.codex.root_pipe.title", "Ростовая труба");
            add("book.fablemech.codex.root_pipe.text", "ПКМ с предметом — гномий фильтр (не тратится): труба тянет только его из соседних инвентарей. Без фильтра — проводник. 1 предмет/тик, буфер 8. ПКМ пустой рукой — статус, Shift+ПКМ — снять фильтр.");
            add("book.fablemech.codex.root_pipe.hint", "Получи первый Гул — и страница откроется.");
            add("book.fablemech.codex.garden_automaton.title", "Садовый автомат");
            add("book.fablemech.codex.garden_automaton.text", "Раз в секунду собирает зрелые цветы и культуры в области 11×7×11 за 10 Гула, складывает дроп в 9 слотов и пересаживает. Инвентарь доступен трубам и воронкам.");
            add("book.fablemech.codex.garden_automaton.hint", "Построй Садовый автомат — и страница откроется.");
            add("book.fablemech.codex.story_spinner.title", "Прялка сказок");
            add("book.fablemech.codex.story_spinner.text", "2 мотива + 200 Гула + 100 Сияния → сказка за 10 с. Сказка открывает рецепт и запись в Книге. ПКМ мотивом — вложить, ПКМ пустой рукой — забрать сказку, Shift+ПКМ — вернуть мотивы.");
            add("book.fablemech.codex.story_spinner.hint", "Сплети первую сказку — и страница откроется.");
            add("book.fablemech.codex.living_tool.title", "Живой инструмент");
            add("book.fablemech.codex.living_tool.text", "Гибрид гаечного ключа и посоха. ПКМ в воздухе — сменить режим (Ключ/Посох), Shift+ПКМ в воздухе — статус. Ключ: ПКМ по машине — осмотреть запас Гула/Сияния или переключить пересадку Садового автомата, Shift+ПКМ — разобрать машину в предмет. Посох: ПКМ по Светоцвету или Грибу-накопителю — впитать до 25 Сияния (буфер 100), ЛКМ — удар с магическим импульсом по врагам вокруг цели за 10 Сияния.");
            add("book.fablemech.codex.living_tool.hint", "Смастери Живой инструмент — и страница откроется.");
            add("book.fablemech.codex.graft_light.title", "Прививка Света");
            add("book.fablemech.codex.graft_light.text", "Магическая прививка для Живого инструмента: импульс Посоха становится шире (радиус +2) и сильнее (+2 урона), а враги дольше светятся. Крафт: Кристалл Сияния + 2 лепестка Светоцвета. Вставляется в инструмент на верстаке: положи инструмент и прививку в любые ячейки.");
            add("book.fablemech.codex.graft_light.hint", "Открывается «Сказкой о Первом Ростке».");
            add("book.fablemech.codex.module_haste.title", "Модуль Спешки");
            add("book.fablemech.codex.module_haste.text", "Техно-модуль для Живого инструмента: +50% к скорости добычи блоков. Крафт: Хрустальный тюльпан + 2 латунные шестерни. Вставляется в инструмент на верстаке; в инструменте помещаются и прививка, и модуль.");
            add("book.fablemech.codex.module_haste.hint", "Открывается «Сказкой о Ветре и Тюльпане».");
            add("book.fablemech.codex.workshop.title", "Забытая мастерская");
            add("book.fablemech.codex.workshop.text", "Арена в Поющем лесу: Сердце мастерской в центре и 4 сердечных цветка вокруг. В сундуке мастерской можно найти Книгу чудес, семена и луковицы. ПКМ по Сердцу мастерской с Кристаллом Сияния пробуждает Серого Короля и сбрасывает цветки; после победы Сердце снова спит, и бой можно повторить с новым Кристаллом.");
            add("book.fablemech.codex.workshop.hint", "Найди Забытую мастерскую в Поющем лесу — её выдаёт серая каменная арена среди зелени.");
            add("book.fablemech.codex.heart_flower.title", "Сердечные цветки");
            add("book.fablemech.codex.heart_flower.text", "Зажигаются, когда накопят 20 Гула или 10 Сияния: подведи Медную жилу с Гулом или Светолиану/Светоцвет с Сиянием, либо напитай Посохом (ПКМ в режиме Посоха, до 10 Сияния за клик), либо просто очисти Очищающим порошком (ПКМ). ПКМ пустой рукой — запас. Когда горят все 4 — броня Серого Короля осыпается на 8 секунд.");
            add("book.fablemech.codex.heart_flower.hint", "Найди или получи Сердечный цветок — и страница откроется.");
            add("book.fablemech.codex.gray_king.title", "Серый Король");
            add("book.fablemech.codex.gray_king.text", "Пока серая броня цела, Король получает лишь 15% урона. Зажги все сердечные цветки — броня осыплется на 8 секунд, и он начнёт получать полный урон. Затем броня возвращается, а Король глушит часть цветков (в ярости — два). На половине здоровья впадает в ярость: призывает 3 Увядших и глушит цветки чаще. Награда: Мотив Короны, Семя Короны и сундук с лутом.");
            add("book.fablemech.codex.gray_king.hint", "Победи Серого Короля — и страница откроется.");
            add("book.fablemech.codex.singing_forest.title", "Поющий лес");
            add("book.fablemech.codex.singing_forest.text", "Лес ожил: аметистовые Звёздные древа и розовые сакуры, поляны розовых лепестков, пруды с лунными кувшинками и фонарями на столбах. В чаще прячутся Башня Звёздного шпиля и Хижина травницы с сундуками, а ещё дальше — Забытая мастерская. Из аметистовой черепицы, башенных кирпичей и звёздных досок можно строить свои башенки и домики.");
            add("book.fablemech.codex.singing_forest.hint", "Открой Книгу чудес — и страница откроется.");
        } else {
            // UI
            add("book.fablemech.title", "Book of Wonders");
            add("book.fablemech.tab.path", "Path of the Gardener");
            add("book.fablemech.tab.motifs", "Motifs and Tales");
            add("book.fablemech.tab.codex", "Garden and Machines");
            add("book.fablemech.close_hint", "Esc — close");
            add("book.fablemech.scroll_hint", "Scroll: page %s/%s");
            add("book.fablemech.empty", "Empty for now…");
            add("book.fablemech.motifs.header", "— Motifs —");
            add("book.fablemech.tales.header", "— Tales —");
            add("book.fablemech.tales.help", "Weave two motifs at a Story Spinner (200 Hum + 100 Radiance, 10 s) to bring forth a tale.");
            // Steps
            add("book.fablemech.step.welcome.title", "Welcome to the Singing Forest");
            add("book.fablemech.step.welcome.hint", "Find the Singing Forest and its glowing flowers — Glowbloom will show that wonder is near. Find or weave your first thread of a tale.");
            add("book.fablemech.step.first_flower.title", "The First Wonder");
            add("book.fablemech.step.first_flower.hint", "Plant Glowbloom on soil near water (within three blocks) — it will gift you Radiance. By day, in the light, it sings louder.");
            add("book.fablemech.step.first_hum.title", "The First Hum");
            add("book.fablemech.step.first_hum.hint", "Take a Hand Crank and turn it — Hum will run through Copper Veins into a Flywheel. And a Windmill under open sky will hum on its own.");
            add("book.fablemech.step.price_of_gray.title", "The Price of Gray");
            add("book.fablemech.step.price_of_gray.hint", "Look closely at the ground: a Resonator breeds Gray, and the grass turns gray. Plant an Ash Lily — it eats the Gray and brings the colours back.");
            add("book.fablemech.step.tulip_mill.title", "The Tulip Mill");
            add("book.fablemech.step.tulip_mill.hint", "Put a Turbine Tulip into a Tulip Mill by water and feed it Hum — the flower will spin the turbine. Without water, or if Bloom falls below 30, the tulip wilts.");
            add("book.fablemech.step.garden.title", "The Garden Line");
            add("book.fablemech.step.garden.hint", "Build a Garden Automaton and feed it Hum — it will harvest and replant flowers by itself, and a Root Pipe will carry the harvest into a chest.");
            add("book.fablemech.step.weave_tale.title", "Weave a Tale");
            add("book.fablemech.step.weave_tale.hint", "Place a Story Spinner, put two motifs into it, feed it 200 Hum and 100 Radiance — and in ten seconds a tale will be born.");
            add("book.fablemech.step.living_tool.title", "The Living Tool");
            add("book.fablemech.step.living_tool.hint", "Craft a Living Tool from a Radiance Crystal, two Brass Gears, an Amethyst Lens and a Starwood Plank. Right-click in the air switches between Key (tunes and dismantles machines) and Staff (charges from Glowbloom or Glimmer Pod, strikes with a magic impulse).");
            add("book.fablemech.step.gray_king.title", "The Gray King");
            add("book.fablemech.step.gray_king.hint", "Find the Forgotten Workshop in the Singing Forest — a gray stone arena among the green. Insert a Radiance Crystal into the Workshop Core (right-click) to awaken the Gray King. While his gray armor is whole, steel barely scratches him: light all four Heart Flowers in the arena (right-click with Purifying Dust, with a charged Staff, or feed them Hum/Radiance) — and the armor will shatter. In phase two he summons Wilted. Defeat him to claim the Motif of the Crown.");
            // Motifs
            add("book.fablemech.motif.sprout.title", "Motif of the Sprout");
            add("book.fablemech.motif.sprout.text", "It rings with the first wonder: a flower opening to the light.");
            add("book.fablemech.motif.sprout.hint", "They say the first harvested Glowbloom grants it…");
            add("book.fablemech.motif.hum.title", "Motif of the Hum");
            add("book.fablemech.motif.hum.text", "Gears sing their steady song of labour in it.");
            add("book.fablemech.motif.hum.hint", "Turn a Hand Crank or raise a Windmill…");
            add("book.fablemech.motif.gray.title", "Motif of the Gray");
            add("book.fablemech.motif.gray.text", "A quiet note of dullness — yet a seed of future bloom sleeps inside.");
            add("book.fablemech.motif.gray.hint", "Grow Ash Lily seeds that eat the Gray…");
            add("book.fablemech.motif.wind.title", "Motif of the Wind");
            add("book.fablemech.motif.wind.hint", "Start a Tulip Mill or harvest a fresh Turbine Tulip…");
            add("book.fablemech.motif.wind.text", "The wind that spins petal-blades and knows no Gray.");
            add("book.fablemech.motif.crown.title", "Motif of the Crown");
            add("book.fablemech.motif.crown.text", "A crown of gray dust with a spark of the old garden still smouldering inside.");
            add("book.fablemech.motif.crown.hint", "Defeat the Gray King in the Forgotten Workshop.");
            // Tales
            add("book.fablemech.tale.first_sprout.title", "Tale of the First Sprout");
            add("book.fablemech.tale.first_sprout.text", "Of how a sprout and a hum first wove together. Reveals the Radiance Crystal and Graft of Light recipes.");
            add("book.fablemech.tale.first_sprout.hint", "Weave the Motifs of the Sprout and the Hum at a Story Spinner.");
            add("book.fablemech.tale.gray_haze.title", "Tale of the Gray Haze");
            add("book.fablemech.tale.gray_haze.text", "Of the haze that steals colours, and the lily that digests it. Reveals the Purifying Dust recipe.");
            add("book.fablemech.tale.gray_haze.hint", "Weave the Motifs of the Gray and the Sprout at a Story Spinner.");
            add("book.fablemech.tale.wind_tulip.title", "Tale of the Wind and the Tulip");
            add("book.fablemech.tale.wind_tulip.text", "Of the flower that spins the turbine, and the wind that knows no Gray. Reveals the Crystal Tulip and Module of Haste recipes.");
            add("book.fablemech.tale.wind_tulip.hint", "Weave the Motifs of the Wind and the Hum at a Story Spinner.");
            // Codex
            add("book.fablemech.codex.glowbloom.title", "Glowbloom");
            add("book.fablemech.codex.glowbloom.text", "Grows on soil with light 9+ and water within 3 blocks. A mature flower gives 1 Radiance/s by day and glows. Harvest: 2–3 petals and 1–3 seeds. Right-click — status.");
            add("book.fablemech.codex.glowbloom.hint", "Harvest your first Glowbloom and this page will open.");
            add("book.fablemech.codex.hand_crank.title", "Hand Crank and Hum");
            add("book.fablemech.codex.hand_crank.text", "Right-click the crank to add +20 Hum to an adjacent Flywheel or Copper Vein. A Windmill makes 2 Hum/s under open sky (×2 above Y=120), a Flywheel stores 4000, a Copper Vein moves up to 32/tick.");
            add("book.fablemech.codex.hand_crank.hint", "Obtain your first Hum and this page will open.");
            add("book.fablemech.codex.resonator.title", "Resonator and Balance");
            add("book.fablemech.codex.resonator.text", "4 Hum → 1 Radiance (up to 1/s), but +1 Gray in the chunk per 2 Radiance. Gray eats Bloom: below 40 machines slow down, below 20 they jam and plants stop growing. Ash Lily eats Gray (+2 Bloom per bite), Firefly Lantern restores +1 Bloom/min.");
            add("book.fablemech.codex.resonator.hint", "Discover the Gray and this page will open.");
            add("book.fablemech.codex.chimebell.title", "Chimebell");
            add("book.fablemech.codex.chimebell.text", "Grows with light 9+ and a machine/generator within 5 blocks. A mature Chimebell pulls 4 Hum from an adjacent Flywheel/Vein → 1 Radiance per 2 s (0.5/s), with no Gray. Right-click — status.");
            add("book.fablemech.codex.chimebell.hint", "Discover the Gray and this page will open.");
            add("book.fablemech.codex.tulip_mill.title", "Tulip Mill");
            add("book.fablemech.codex.tulip_mill.text", "2 Hum/s + water within 2 blocks + a fresh Turbine Tulip + Bloom 30+ → 2 Radiance/s, with no Gray. Without water or below Bloom 30 the tulip wilts. Right-click with a tulip to insert, Shift+right-click to take it out.");
            add("book.fablemech.codex.tulip_mill.hint", "Start a Tulip Mill and this page will open.");
            add("book.fablemech.codex.root_pipe.title", "Root Pipe");
            add("book.fablemech.codex.root_pipe.text", "Right-click with an item to set a ghost filter (not consumed): the pipe pulls only that item from adjacent inventories. Without a filter it is a passive relay. 1 item/tick, buffer 8. Right-click empty-handed — status, Shift+right-click — clear filter.");
            add("book.fablemech.codex.root_pipe.hint", "Obtain your first Hum and this page will open.");
            add("book.fablemech.codex.garden_automaton.title", "Garden Automaton");
            add("book.fablemech.codex.garden_automaton.text", "Once per second it harvests mature flowers and crops in an 11×7×11 area for 10 Hum each, stores the drops in 9 slots and replants them. Its inventory is available to pipes and hoppers.");
            add("book.fablemech.codex.garden_automaton.hint", "Build a Garden Automaton and this page will open.");
            add("book.fablemech.codex.story_spinner.title", "Story Spinner");
            add("book.fablemech.codex.story_spinner.text", "2 motifs + 200 Hum + 100 Radiance → a tale in 10 s. A tale reveals a recipe and a Book entry. Right-click with a motif to insert it, right-click empty-handed to take the tale, Shift+right-click to return the motifs.");
            add("book.fablemech.codex.story_spinner.hint", "Weave your first tale and this page will open.");
            add("book.fablemech.codex.living_tool.title", "Living Tool");
            add("book.fablemech.codex.living_tool.text", "A hybrid of a wrench and a staff. Right-click in the air to switch mode (Key/Staff), Shift+right-click in the air for status. Key: right-click a machine to inspect its Hum/Radiance or toggle the Garden Automaton's replanting; Shift+right-click to dismantle a machine into an item. Staff: right-click a Glowbloom or Glimmer Pod to drain up to 25 Radiance (buffer 100); left-click to strike with a magic impulse that hits enemies around the target for 10 Radiance.");
            add("book.fablemech.codex.living_tool.hint", "Craft a Living Tool and this page will open.");
            add("book.fablemech.codex.graft_light.title", "Graft of Light");
            add("book.fablemech.codex.graft_light.text", "A magic graft for the Living Tool: the staff impulse becomes wider (radius +2) and stronger (+2 damage), and enemies glow longer. Craft: Radiance Crystal + 2 Glowbloom petals. Install it into the tool at a crafting table: put the tool and the graft in any cells.");
            add("book.fablemech.codex.graft_light.hint", "Revealed by the Tale of the First Sprout.");
            add("book.fablemech.codex.module_haste.title", "Module of Haste");
            add("book.fablemech.codex.module_haste.text", "A tech module for the Living Tool: +50% mining speed. Craft: Crystal Tulip + 2 Brass Gears. Install it into the tool at a crafting table; the tool can hold both a graft and a module.");
            add("book.fablemech.codex.module_haste.hint", "Revealed by the Tale of the Wind and the Tulip.");
            add("book.fablemech.codex.workshop.title", "Forgotten Workshop");
            add("book.fablemech.codex.workshop.text", "An arena in the Singing Forest: the Workshop Core in the centre and 4 Heart Flowers around it. The workshop chest holds the Book of Wonders, seeds and bulbs. Right-click the Workshop Core with a Radiance Crystal to awaken the Gray King and reset the flowers; after victory the Core sleeps again and the fight can be repeated with a new Crystal.");
            add("book.fablemech.codex.workshop.hint", "Find the Forgotten Workshop in the Singing Forest — look for a gray stone arena among the green.");
            add("book.fablemech.codex.heart_flower.title", "Heart Flowers");
            add("book.fablemech.codex.heart_flower.text", "They light up once they hold 20 Hum or 10 Radiance: run a Copper Vein with Hum or a Lightvine/Glowbloom with Radiance to them, feed them with the Staff (right-click in Staff mode, up to 10 Radiance per click), or simply cleanse them with Purifying Dust (right-click). Right-click empty-handed — charge. When all 4 burn, the Gray King's armor shatters for 8 seconds.");
            add("book.fablemech.codex.heart_flower.hint", "Find or obtain a Heart Flower and this page will open.");
            add("book.fablemech.codex.gray_king.title", "Gray King");
            add("book.fablemech.codex.gray_king.text", "While his gray armor is whole, the King takes only 15% damage. Light all Heart Flowers — the armor shatters for 8 seconds and he takes full damage. Then the armor closes again and the King silences some flowers (two when enraged). At half health he enters a rage: he summons 3 Wilted and silences flowers more often. Rewards: Motif of the Crown, Crown Seed and a loot chest.");
            add("book.fablemech.codex.gray_king.hint", "Defeat the Gray King and this page will open.");
            add("book.fablemech.codex.singing_forest.title", "Singing Forest");
            add("book.fablemech.codex.singing_forest.text", "The forest is alive: amethyst Starwood trees and pink blossom cherries, petal meadows, ponds with Moon Lilies and lantern posts. The Starwood Spire and the Herbalist's Hut with their loot chests hide among the trees, with the Forgotten Workshop further afield. Amethyst Shingles, Tower Bricks and Starwood planks and stairs let you build your own towers and cottages.");
            add("book.fablemech.codex.singing_forest.hint", "Open the Book of Wonders and this page will open.");
        }
    }
}
