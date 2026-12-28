package com.fablemech.menu;

import com.fablemech.blockentity.GardenAutomatonBlockEntity;
import com.fablemech.config.FablemechConfig;
import com.fablemech.registry.ModMenus;
import com.fablemech.world.ChunkBloomData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Themed GUI menu for the Garden Automaton: 9-slot harvest buffer, Hum bar and a replant toggle.
 */
public class GardenAutomatonMenu extends FableBaseMenu {
    public static final int MACHINE_SLOTS = GardenAutomatonBlockEntity.INVENTORY_SIZE;
    private final BlockPos pos;
    @Nullable
    private final GardenAutomatonBlockEntity be;
    private final SimpleContainerData data = new SimpleContainerData(6);

    public GardenAutomatonMenu(int id, Inventory inv, BlockPos pos) {
        super(ModMenus.GARDEN_AUTOMATON.get(), id);
        this.pos = pos;
        boolean client = inv.player.level().isClientSide;
        this.be = !client && inv.player.level().getBlockEntity(pos) instanceof GardenAutomatonBlockEntity a ? a : null;
        IItemHandler handler = be != null ? be.getInventory() : new ItemStackHandler(MACHINE_SLOTS);
        if (be != null && inv.player.level() instanceof ServerLevel sl) {
            updateData(sl);
        }
        for (int i = 0; i < MACHINE_SLOTS; i++) {
            int col = i % 3;
            int row = i / 3;
            addSlot(new SlotItemHandler(handler, i, 83 + col * 18, 84 + row * 18));
        }
        addPlayerSlots(inv, 29, 172, 234);
        addDataSlots(data);
    }

    public GardenAutomatonMenu(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
        this(id, inv, buf.readBlockPos());
    }

    private void updateData(ServerLevel level) {
        if (be == null) {
            return;
        }
        data.set(0, be.getHumStorage().getHumStored());
        data.set(1, be.getHumStorage().getHumCapacity());
        data.set(2, be.isReplantEnabled() ? 1 : 0);
        data.set(3, ChunkBloomData.getBloom(level, pos));
        data.set(4, ChunkBloomData.getGray(level, pos));
        data.set(5, FablemechConfig.GARDEN_AUTOMATON_HUM_PER_OPERATION.get());
    }

    public int getData(int index) {
        return data.get(index);
    }

    @Override
    public void broadcastChanges() {
        if (be != null && be.getLevel() instanceof ServerLevel sl) {
            updateData(sl);
        }
        super.broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == 0 && be != null && be.getLevel() instanceof ServerLevel sl) {
            boolean enabled = be.toggleReplant();
            updateData(sl);
            player.playNotifySound(SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.6F, enabled ? 1.25F : 0.85F);
            return true;
        }
        return false;
    }

    @Override
    public boolean stillValid(Player player) {
        return be != null && be.getLevel() != null && be.getLevel().getBlockEntity(pos) == be
                && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < MACHINE_SLOTS) {
            if (!moveItemStackTo(stack, MACHINE_SLOTS, MACHINE_SLOTS + 36, true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, 0, MACHINE_SLOTS, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }
}

