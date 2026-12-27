package com.fablemech.registry;

import com.fablemech.Fablemech;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Item registry for Fablemech.
 */
public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, Fablemech.MOD_ID);

    /** Brass ingot — real-world alloy: copper + zinc (2:1), smelted in a crafting table as 3 ingots. */
    public static final DeferredHolder<Item, Item> BRASS_INGOT = ITEMS.register("brass_ingot",
            () -> new Item(new Item.Properties()));

    /** Brass gear — the first mechanical component, shaped from brass ingots. */
    public static final DeferredHolder<Item, Item> BRASS_GEAR = ITEMS.register("brass_gear",
            () -> new Item(new Item.Properties()));

    /** Raw zinc — drops from zinc ore, smelts into a zinc ingot. */
    public static final DeferredHolder<Item, Item> RAW_ZINC = ITEMS.register("raw_zinc",
            () -> new Item(new Item.Properties()));

    /** Zinc ingot — smelted from raw zinc; alloyed with copper to make brass. */
    public static final DeferredHolder<Item, Item> ZINC_INGOT = ITEMS.register("zinc_ingot",
            () -> new Item(new Item.Properties()));

    // Block items
    public static final DeferredHolder<Item, Item> BRASS_BLOCK_ITEM = ITEMS.register("brass_block",
            () -> new BlockItem(ModBlocks.BRASS_BLOCK.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> ZINC_ORE_ITEM = ITEMS.register("zinc_ore",
            () -> new BlockItem(ModBlocks.ZINC_ORE.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> DEEPSLATE_ZINC_ORE_ITEM = ITEMS.register("deepslate_zinc_ore",
            () -> new BlockItem(ModBlocks.DEEPSLATE_ZINC_ORE.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> ZINC_BLOCK_ITEM = ITEMS.register("zinc_block",
            () -> new BlockItem(ModBlocks.ZINC_BLOCK.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> RAW_ZINC_BLOCK_ITEM = ITEMS.register("raw_zinc_block",
            () -> new BlockItem(ModBlocks.RAW_ZINC_BLOCK.get(), new Item.Properties()));

    private ModItems() {
    }
}
