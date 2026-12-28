package com.fablemech.registry;

import com.fablemech.Fablemech;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Creative mode tab for Fablemech.
 */
public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Fablemech.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> FABLEMECH_TAB =
            CREATIVE_MODE_TABS.register("fablemech", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.fablemech"))
                    .icon(() -> new ItemStack(ModItems.BRASS_GEAR.get()))
                    .displayItems((parameters, output) -> {
                        // Metals & ores
                        output.accept(ModBlocks.BRASS_BLOCK.get().asItem());
                        output.accept(ModItems.BRASS_INGOT.get());
                        output.accept(ModItems.BRASS_GEAR.get());
                        output.accept(ModBlocks.ZINC_ORE.get().asItem());
                        output.accept(ModBlocks.DEEPSLATE_ZINC_ORE.get().asItem());
                        output.accept(ModItems.RAW_ZINC.get());
                        output.accept(ModItems.ZINC_INGOT.get());
                        output.accept(ModBlocks.ZINC_BLOCK.get().asItem());
                        output.accept(ModBlocks.RAW_ZINC_BLOCK.get().asItem());
                        // Starwood
                        output.accept(ModBlocks.STARWOOD_LOG.get().asItem());
                        output.accept(ModBlocks.STARWOOD_WOOD.get().asItem());
                        output.accept(ModBlocks.STARWOOD_PLANKS.get().asItem());
                        output.accept(ModBlocks.STARWOOD_LEAVES.get().asItem());
                output.accept(ModBlocks.AMBER_LEAVES.get().asItem());
                output.accept(ModBlocks.EMBER_LEAVES.get().asItem());
                        output.accept(ModBlocks.STARWOOD_SAPLING.get().asItem());
                        // Glowbloom
                        output.accept(ModItems.GLOWBLOOM_SEEDS.get());
                        output.accept(ModItems.GLOWBLOOM_PETALS.get());
                        // Hum machines (M2)
                        output.accept(ModItems.HAND_CRANK_ITEM.get());
                        output.accept(ModItems.WINDMILL_ITEM.get());
                        output.accept(ModItems.FLYWHEEL_ITEM.get());
                        output.accept(ModItems.COPPER_VEIN_ITEM.get());
                        // Radiance machines & flowers (M3)
                        output.accept(ModItems.AMETHYST_LENS.get());
                        output.accept(ModItems.RESONATOR_ITEM.get());
                        output.accept(ModItems.GLIMMER_POD_ITEM.get());
                        output.accept(ModItems.LIGHTVINE_ITEM.get());
                        output.accept(ModItems.FIREFLY_LANTERN_ITEM.get());
                        output.accept(ModItems.CHIMEBELL_SEEDS.get());
                        output.accept(ModItems.ASH_LILY_SEEDS.get());
                        // Tulip Mill & Turbine Tulip (M4)
                        output.accept(ModItems.TULIP_MILL_ITEM.get());
                        output.accept(ModItems.TURBINE_BULB.get());
                        output.accept(ModItems.TURBINE_TULIP.get());
                        output.accept(ModItems.WILTED_TULIP.get());
                        // Logistics (M5)
                        output.accept(ModItems.ROOT_PIPE_ITEM.get());
                        output.accept(ModItems.LIGHTVINE_SPOOL.get());
                        output.accept(ModItems.GNOME_FILTER.get());
                        // Garden Automaton (M6)
                        output.accept(ModItems.GARDEN_AUTOMATON_ITEM.get());
                        // Book, motifs, tales & story recipes (M7)
                        output.accept(ModItems.BOOK_OF_WONDERS.get());
                        output.accept(ModItems.MOTIF_SPROUT.get());
                        output.accept(ModItems.MOTIF_HUM.get());
                        output.accept(ModItems.MOTIF_GRAY.get());
                        output.accept(ModItems.MOTIF_WIND.get());
                        output.accept(ModItems.TALE_FIRST_SPROUT.get());
                        output.accept(ModItems.TALE_GRAY_HAZE.get());
                        output.accept(ModItems.TALE_WIND_TULIP.get());
                        output.accept(ModItems.STORY_SPINNER_ITEM.get());
                        output.accept(ModItems.RADIANCE_CRYSTAL.get());
                        output.accept(ModItems.PURIFYING_DUST.get());
                        output.accept(ModItems.CRYSTAL_TULIP.get());
                        // Living Tool & grafts (M8)
                        output.accept(ModItems.LIVING_TOOL.get());
                        output.accept(ModItems.GRAFT_LIGHT.get());
                        output.accept(ModItems.MODULE_HASTE.get());
                        // Forgotten Workshop arena & Gray King (M9)
                        output.accept(ModItems.WORKSHOP_CORE_ITEM.get());
                        output.accept(ModItems.HEART_FLOWER_ITEM.get());
                        output.accept(ModItems.MOTIF_CROWN.get());
                        output.accept(ModItems.CROWN_SEED.get());
                        // Fairytale building blocks (M11)
                        output.accept(ModItems.STARWOOD_STAIRS_ITEM.get());
                        output.accept(ModItems.STARWOOD_SLAB_ITEM.get());
                        output.accept(ModItems.STARWOOD_DOOR_ITEM.get());
                        output.accept(ModItems.AMETHYST_SHINGLES_ITEM.get());
                        output.accept(ModItems.AMETHYST_SHINGLE_STAIRS_ITEM.get());
                        output.accept(ModItems.AMETHYST_SHINGLE_SLAB_ITEM.get());
                        output.accept(ModItems.TOWER_BRICKS_ITEM.get());
                        output.accept(ModItems.TOWER_BRICK_STAIRS_ITEM.get());
                        output.accept(ModItems.TOWER_BRICK_SLAB_ITEM.get());
                    })
                    .build());

    private ModCreativeTabs() {
    }
}
