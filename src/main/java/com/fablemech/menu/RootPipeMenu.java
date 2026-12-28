package com.fablemech.menu;

import com.fablemech.block.RootPipeBlock;
import com.fablemech.blockentity.RootPipeBlockEntity;
import com.fablemech.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import org.jetbrains.annotations.Nullable;

/**
 * Themed control panel for a Root Pipe: shows the buffer and all 6 ends; clicking an end card
 * toggles it between EXTRACT (Р’Р«РўРЇР“РР’РђРќРР•) and INSERT (РћРўР”РђР§Рђ), just like the Living Tool.
 */
public class RootPipeMenu extends FableBaseMenu {
    private final BlockPos pos;
    @Nullable
    private final RootPipeBlockEntity be;
    private final SimpleContainerData data = new SimpleContainerData(15);

    public RootPipeMenu(int id, Inventory inv, BlockPos pos) {
        super(ModMenus.ROOT_PIPE.get(), id);
        this.pos = pos;
        boolean client = inv.player.level().isClientSide;
        this.be = !client && inv.player.level().getBlockEntity(pos) instanceof RootPipeBlockEntity p ? p : null;
        if (be != null && inv.player.level() instanceof ServerLevel sl) {
            updateData(sl);
        }
        addDataSlots(data);
    }

    public RootPipeMenu(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
        this(id, inv, buf.readBlockPos());
    }

    private void updateData(ServerLevel level) {
        if (be == null) {
            return;
        }
        ItemStack buffer = be.getBuffer();
        data.set(0, buffer.getCount());
        data.set(1, buffer.isEmpty() ? -1 : BuiltInRegistries.ITEM.getId(buffer.getItem()));
        data.set(2, buffer.getCount());
        for (int i = 0; i < 6; i++) {
            Direction dir = Direction.from3DDataValue(i);
            BlockPos neighborPos = pos.relative(dir);
            boolean neighborIsPipe = level.getBlockState(neighborPos).getBlock() instanceof RootPipeBlock;
            boolean hasInventory = !neighborIsPipe
                    && level.getCapability(Capabilities.ItemHandler.BLOCK, neighborPos, dir.getOpposite()) != null;
            int mode;
            if (!hasInventory) {
                mode = 2;
            } else {
                mode = be.isExtract(dir) ? 1 : 0;
            }
            data.set(3 + i, mode);
            data.set(9 + i, be.isExtract(dir) ? be.getFilter(dir).size() : 0);
        }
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
        if (id < 0 || id >= 6 || be == null || !(be.getLevel() instanceof ServerLevel sl)) {
            return false;
        }
        Direction dir = Direction.from3DDataValue(id);
        BlockPos neighborPos = pos.relative(dir);
        if (sl.getBlockState(neighborPos).getBlock() instanceof RootPipeBlock) {
            return false;
        }
        if (sl.getCapability(Capabilities.ItemHandler.BLOCK, neighborPos, dir.getOpposite()) == null) {
            return false;
        }
        boolean extract = be.toggleExtract(dir);
        updateData(sl);
        player.playNotifySound(SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, 0.6F, extract ? 1.3F : 0.85F);
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return be != null && be.getLevel() != null && be.getLevel().getBlockEntity(pos) == be
                && player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}

