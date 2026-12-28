package com.fablemech.datagen;

import com.fablemech.block.FableFlowerBlock;
import com.fablemech.block.GlowbloomBlock;
import com.fablemech.registry.ModBlocks;
import com.fablemech.registry.ModItems;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * Loot table generation (block drops).
 */
public final class ModLootTableProvider extends LootTableProvider {
    public ModLootTableProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, Set.of(), List.of(
                new SubProviderEntry(BlockDrops::new, LootContextParamSets.BLOCK)
        ), lookup);
    }

    private static final class BlockDrops extends BlockLootSubProvider {
        private BlockDrops(HolderLookup.Provider registries) {
            super(Set.of(), FeatureFlags.DEFAULT_FLAGS, registries);
        }

        @Override
        protected void generate() {
            // Metals & ores
            dropSelf(ModBlocks.BRASS_BLOCK.get());
            dropSelf(ModBlocks.ZINC_BLOCK.get());
            dropSelf(ModBlocks.RAW_ZINC_BLOCK.get());

            // Ore blocks drop raw zinc (with fortune), or themselves with Silk Touch.
            add(ModBlocks.ZINC_ORE.get(), createOreDrop(ModBlocks.ZINC_ORE.get(), ModItems.RAW_ZINC.get()));
            add(ModBlocks.DEEPSLATE_ZINC_ORE.get(), createOreDrop(ModBlocks.DEEPSLATE_ZINC_ORE.get(), ModItems.RAW_ZINC.get()));

            // Starwood
            dropSelf(ModBlocks.STARWOOD_LOG.get());
            dropSelf(ModBlocks.STARWOOD_WOOD.get());
            dropSelf(ModBlocks.STARWOOD_PLANKS.get());
            dropSelf(ModBlocks.STARWOOD_SAPLING.get());
            add(ModBlocks.STARWOOD_LEAVES.get(), block ->
                    createLeavesDrops(block, ModBlocks.STARWOOD_SAPLING.get(), NORMAL_LEAVES_SAPLING_CHANCES));
            dropSelf(ModBlocks.AMBER_LEAVES.get());
            dropSelf(ModBlocks.EMBER_LEAVES.get());

            // Hum machines (M2)
            dropSelf(ModBlocks.HAND_CRANK.get());
            dropSelf(ModBlocks.WINDMILL.get());
            dropSelf(ModBlocks.FLYWHEEL.get());
            dropSelf(ModBlocks.COPPER_VEIN.get());

            // Radiance machines & flowers (M3)
            dropSelf(ModBlocks.RESONATOR.get());
            dropSelf(ModBlocks.GLIMMER_POD.get());
            dropSelf(ModBlocks.LIGHTVINE.get());
            dropSelf(ModBlocks.FIREFLY_LANTERN.get());
            add(ModBlocks.ASH_LILY.get(), seedDrop(ModBlocks.ASH_LILY.get(), ModItems.ASH_LILY_SEEDS.get()));
            add(ModBlocks.CHIMEBELL.get(), seedDrop(ModBlocks.CHIMEBELL.get(), ModItems.CHIMEBELL_SEEDS.get()));

            // Tulip Mill & Turbine Tulip (M4)
            dropSelf(ModBlocks.TULIP_MILL.get());
            // Turbine Tulip: always drops its bulb back; a mature flower also drops the living Turbine Tulip.
            add(ModBlocks.TURBINE_TULIP.get(), LootTable.lootTable()
                    .withPool(LootPool.lootPool()
                            .setRolls(ConstantValue.exactly(1.0F))
                            .add(this.applyExplosionDecay(ModBlocks.TURBINE_TULIP.get(),
                                    LootItem.lootTableItem(ModItems.TURBINE_BULB.get()))))
                    .withPool(LootPool.lootPool()
                            .setRolls(ConstantValue.exactly(1.0F))
                            .when(fableFlowerGrownCondition(ModBlocks.TURBINE_TULIP.get()))
                            .add(this.applyExplosionDecay(ModBlocks.TURBINE_TULIP.get(),
                                    LootItem.lootTableItem(ModItems.TURBINE_TULIP.get())))));

            // Logistics (M5)
            dropSelf(ModBlocks.ROOT_PIPE.get());

            // Garden Automaton (M6)
            dropSelf(ModBlocks.GARDEN_AUTOMATON.get());

            // Story Spinner (M7)
            dropSelf(ModBlocks.STORY_SPINNER.get());

            // Forgotten Workshop arena & Gray King (M9)
            dropSelf(ModBlocks.WORKSHOP_CORE.get());
            dropSelf(ModBlocks.HEART_FLOWER.get());

            // Fairytale building blocks (M11)
            dropSelf(ModBlocks.AMETHYST_SHINGLES.get());
            dropSelf(ModBlocks.AMETHYST_SHINGLE_STAIRS.get());
            add(ModBlocks.AMETHYST_SHINGLE_SLAB.get(), createSlabItemTable(ModBlocks.AMETHYST_SHINGLE_SLAB.get()));
            dropSelf(ModBlocks.TOWER_BRICKS.get());
            dropSelf(ModBlocks.TOWER_BRICK_STAIRS.get());
            add(ModBlocks.TOWER_BRICK_SLAB.get(), createSlabItemTable(ModBlocks.TOWER_BRICK_SLAB.get()));
            dropSelf(ModBlocks.STARWOOD_STAIRS.get());
            add(ModBlocks.STARWOOD_SLAB.get(), createSlabItemTable(ModBlocks.STARWOOD_SLAB.get()));
            add(ModBlocks.STARWOOD_DOOR.get(), createDoorTable(ModBlocks.STARWOOD_DOOR.get()));

            // Glowbloom: immature drops a seed; mature drops petals (2-3) and seeds (1-3 with fortune).
            LootItemCondition.Builder grownForCrop = grownCondition();
            LootItemCondition.Builder grownForExtra = grownCondition();
            add(ModBlocks.GLOWBLOOM.get(),
                    createCropDrops(ModBlocks.GLOWBLOOM.get(), ModItems.GLOWBLOOM_PETALS.get(), ModItems.GLOWBLOOM_SEEDS.get(), grownForCrop)
                            .withPool(LootPool.lootPool()
                                    .when(grownForExtra)
                                    .add(LootItem.lootTableItem(ModItems.GLOWBLOOM_PETALS.get())
                                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))));
        }

        /**
         * Simple seed drop: 1-2 seeds, no matter the growth stage.
         */
        private LootTable.Builder seedDrop(Block block, Item seed) {
            return LootTable.lootTable().withPool(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1.0F))
                    .add(this.applyExplosionDecay(block, LootItem.lootTableItem(seed)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 2.0F))))));
        }

        private static LootItemCondition.Builder fableFlowerGrownCondition(Block block) {
            return LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                    .setProperties(StatePropertiesPredicate.Builder.properties()
                            .hasProperty(FableFlowerBlock.AGE, FableFlowerBlock.MAX_AGE));
        }

        private static LootItemCondition.Builder grownCondition() {
            return LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.GLOWBLOOM.get())
                    .setProperties(StatePropertiesPredicate.Builder.properties()
                            .hasProperty(GlowbloomBlock.AGE, GlowbloomBlock.MAX_AGE));
        }

        @Override
        protected Iterable<Block> getKnownBlocks() {
            return ModBlocks.BLOCKS.getEntries().stream()
                    .map(holder -> (Block) holder.value())
                    .toList();
        }
    }
}
