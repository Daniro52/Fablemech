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

    /** Brass ingot — the first fusion material: copper (tech) + amethyst (wonder). */
    public static final DeferredHolder<Item, Item> BRASS_INGOT = ITEMS.register("brass_ingot",
            () -> new Item(new Item.Properties()));

    /** Brass gear — the first mechanical component. */
    public static final DeferredHolder<Item, Item> BRASS_GEAR = ITEMS.register("brass_gear",
            () -> new Item(new Item.Properties()));

    /** Block item for the brass block. */
    public static final DeferredHolder<Item, Item> BRASS_BLOCK_ITEM = ITEMS.register("brass_block",
            () -> new BlockItem(ModBlocks.BRASS_BLOCK.get(), new Item.Properties()));

    private ModItems() {
    }
}
