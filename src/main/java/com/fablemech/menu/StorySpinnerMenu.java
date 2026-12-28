package com.fablemech.menu;

import com.fablemech.blockentity.StorySpinnerBlockEntity;
import com.fablemech.config.FablemechConfig;
import com.fablemech.progress.FableProgressData;
import com.fablemech.registry.ModMenus;
import com.fablemech.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
 * Themed GUI menu for the Story Spinner: 3 motif slots, a tale output slot, weave progress and
 * Hum/Radiance bars. Taking the woven tale records it in the player's Book of Wonders.
 */
public class StorySpinnerMenu extends FableBaseMenu {
    public static final int MACHINE_SLOTS = StorySpinnerBlockEntity.INVENTORY_SIZE;
    private final BlockPos pos;
    @Nullable
    private final StorySpinnerBlockEntity be;
    private final SimpleContainerData data = new SimpleContainerData(10);

    public StorySpinnerMenu(int id, Inventory inv, BlockPos pos) {
        super(ModMenus.STORY_SPINNER.get(), id);
        this.pos = pos;
        boolean client = inv.player.level().isClientSide;
        this.be = !client && inv.player.level().getBlockEntity(pos) instanceof StorySpinnerBlockEntity s ? s : null;
        IItemHandler handler;
        if (be != null) {
            handler = be.getGuiHandler();
        } else {
            handler = new ItemStackHandler(MACHINE_SLOTS) {
                @Override
                public boolean isItemValid(int slot, ItemStack stack) {
                    return slot != StorySpinnerBlockEntity.OUTPUT_SLOT && stack.is(ModTags.Items.MOTIFS);
                }

                @Override
                public int getSlotLimit(int slot) {
                    return 1;
                }
            };
        }
        if (be != null && inv.player.level() instanceof ServerLevel sl) {
            updateData(sl);
        }
        for (int i = 0; i < StorySpinnerBlockEntity.MOTIF_SLOTS; i++) {
            addSlot(new SlotItemHandler(handler, i, 48 + i * 24, 54));
        }
        addSlot(new SlotItemHandler(handler, StorySpinnerBlockEntity.OUTPUT_SLOT, 166, 54) {
            @Override
            public void onTake(Player player, ItemStack stack) {
                if (player instanceof ServerPlayer serverPlayer) {
                    String taleId = StorySpinnerBlockEntity.taleIdFor(stack);
                    if (taleId != null) {
                        FableProgressData.recordTale(serverPlayer, taleId);
                    }
                }
                super.onTake(player, stack);
            }
        });
        addPlayerSlots(inv, 39, 168, 230);
        addDataSlots(data);
    }

    public StorySpinnerMenu(int id, Inventory inv, RegistryFriendlyByteBuf buf) {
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
        int total = Math.max(1, FablemechConfig.STORY_SPINNER_WEAVE_TICKS.get());
        data.set(4, be.isWeaving() ? Math.min(100, be.getWeaveProgress() * 100 / total) : 0);
        int state;
        if (!be.getInventory().getStackInSlot(StorySpinnerBlockEntity.OUTPUT_SLOT).isEmpty() && !be.isWeaving()) {
            state = 4;
        } else if (be.isWeaving()) {
            state = 3;
        } else if (be.countMotifs() == 0) {
            state = 0;
        } else if (!be.hasMatchingTale()) {
            state = 1;
        } else {
            state = 2;
        }
        data.set(5, state);
        data.set(6, be.countMotifs());
        data.set(7, FablemechConfig.STORY_SPINNER_HUM_COST.get());
        data.set(8, FablemechConfig.STORY_SPINNER_RADIANCE_COST.get());
        data.set(9, 0);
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
        if (index < MACHINE_SLOTS) {
            if (!moveItemStackTo(stack, MACHINE_SLOTS, MACHINE_SLOTS + 36, true)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, 0, StorySpinnerBlockEntity.MOTIF_SLOTS, false)) {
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

