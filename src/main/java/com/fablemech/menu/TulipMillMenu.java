package com.fablemech.menu;

import com.fablemech.blockentity.TulipMillBlockEntity;
import com.fablemech.config.FablemechConfig;
import com.fablemech.registry.ModMenus;
import com.fablemech.world.ChunkBloomData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Themed GUI menu for the Tulip Mill: one tulip slot, Hum/Radiance bars, progress, water/Bloom status.
 */
public class TulipMillMenu extends FableBaseMenu {
    private final BlockPos pos;
    @Nullable
    private final TulipMillBlockEntity be;
    private final SimpleContainerData data = new SimpleContainerData(10);

    /** Server-side constructor. */
    public TulipMillMenu(int id, Inventory inv, BlockPos pos) {
        super(ModMenus.TULIP_MILL.get(), id);
        this.pos = pos;
        boolean client = inv.player.level().isClientSide;
        this.be = !client && inv.player.level().getBlockEntity(pos) instanceof TulipMillBlockEntity mill ? mill : null;
        IItemHandler handler = be != null ? be.getTulipHandler() : new ItemStackHandler(1);
        if (be != null && inv.player.level() instanceof ServerLevel sl) {
            updateData(sl);
        }
        addSlot(new SlotItemHandler(handler, 0, 22, 44));
        addPlayerSlots(inv, 29, 134, 196);
        addDataSlots(data);
    }

    /** Client-side constructor from network data. */
    public TulipMillMenu(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
        this(id, inv, buf.readBlockPos());
    }

    private void updateData(ServerLevel level) {
        if (be == null) {
            return;
        }
        data.set(0, be.getHumStorage().getHumStored());
        data.set(1, be.getHumStorage().getHumCapacity());
        data.set(2, be.getRadianceStorage().getRadianceStored());
        data.set(3, be.getRadianceStorage().getRadianceCapacity());
        data.set(4, Math.round(Math.max(0.0F, Math.min(1.0F, be.getProgress())) * 100.0F));
        data.set(5, be.hasFreshTulip() ? 1 : be.hasWiltedTulip() ? 2 : 0);
        data.set(6, TulipMillBlockEntity.hasWaterNearby(level, pos, FablemechConfig.TULIP_MILL_WATER_RADIUS.get()) ? 1 : 0);
        data.set(7, ChunkBloomData.getBloom(level, pos));
        data.set(8, FablemechConfig.TULIP_MILL_MIN_BLOOM.get());
        data.set(9, ChunkBloomData.getGray(level, pos));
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
        if (index < 1) {
            if (!moveItemStackTo(stack, 1, 37, true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, 0, 1, false)) {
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

