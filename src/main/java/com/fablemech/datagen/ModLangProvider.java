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
            addBlock(ModBlocks.BRASS_BLOCK, "Латунный блок");
            addItem(ModItems.BRASS_INGOT, "Латунный слиток");
            addItem(ModItems.BRASS_GEAR, "Латунная шестерня");
            add("itemGroup.fablemech", "Фейблмек");
            add("fablemech.configuration.bloomBaselineNormal", "Базовое Цветение (обычные чанки)");
            add("fablemech.configuration.bloomBaselineSingingForest", "Базовое Цветение (Поющий лес)");
        } else {
            addBlock(ModBlocks.BRASS_BLOCK, "Brass Block");
            addItem(ModItems.BRASS_INGOT, "Brass Ingot");
            addItem(ModItems.BRASS_GEAR, "Brass Gear");
            add("itemGroup.fablemech", "Fablemech");
            add("fablemech.configuration.bloomBaselineNormal", "Baseline Bloom (normal chunks)");
            add("fablemech.configuration.bloomBaselineSingingForest", "Baseline Bloom (Singing Forest)");
        }
    }
}
