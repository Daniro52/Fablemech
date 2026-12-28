package com.fablemech.menu;

import com.fablemech.item.GnomeFilterItem;
import com.fablemech.registry.ModMenus;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 9-slot configuration menu for the Gnome Filter item (3x3 filter slots + player inventory).
 * Contents are stored in the filter item stack itself, so they travel with the item.
 */
public class GnomeFilterMenu extends AbstractContainerMenu {
    private final Container container;
    private final ItemStack filterStack;
    @Nullable
    private final HolderLookup.Provider registries;
    private final boolean serverSide;

    /** Server-side constructor (used when opening the menu). */
    public GnomeFilterMenu(int id, Inventory playerInventory, ItemStack filterStack) {
        super(ModMenus.GNOME_FILTER.get(), id);
        this.filterStack = filterStack;
        this.container = new SimpleContainer(GnomeFilterItem.SLOTS);
        this.serverSide = playerInventory.player instanceof net.minecraft.server.level.ServerPlayer;
        this.registries = playerInventory.player.level() != null
                ? playerInventory.player.level().registryAccess() : null;
        if (registries != null) {
            List<ItemStack> items = GnomeFilterItem.getItems(filterStack, registries);
            for (int i = 0; i < Math.min(GnomeFilterItem.SLOTS, items.size()); i++) {
                container.setItem(i, items.get(i));
            }
        }
        int cols = 3;
        for (int i = 0; i < GnomeFilterItem.SLOTS; i++) {
            addSlot(new Slot(container, i, 8 + (i % cols) * 18, 18 + (i / cols) * 18) {
                @Override
                public int getMaxStackSize() {
                    return 1;
                }
            });
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    /** Client-side constructor from network extra data. */
    public GnomeFilterMenu(int id, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        this(id, playerInventory, ItemStack.OPTIONAL_STREAM_CODEC.decode(buf));
    }

    private void saveToStack() {
        if (serverSide && registries != null) {
            List<ItemStack> items = new java.util.ArrayList<>();
            for (int i = 0; i < container.getContainerSize(); i++) {
                items.add(container.getItem(i));
            }
            GnomeFilterItem.setItems(filterStack, items, registries);
        }
    }

    @Override
    public void slotsChanged(Container container) {
        super.slotsChanged(container);
        if (container == this.container) {
            saveToStack();
        }
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        saveToStack();
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        super.clicked(slotId, button, clickType, player);
        saveToStack();
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= slots.size()) {
            return ItemStack.EMPTY;
        }
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        int filterEnd = GnomeFilterItem.SLOTS;
        int playerEnd = slots.size();
        if (index < filterEnd) {
            if (!moveItemStackTo(stack, filterEnd, playerEnd, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!moveItemStackTo(stack, 0, filterEnd, false)) {
                return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        saveToStack();
        return copy;
    }
}
