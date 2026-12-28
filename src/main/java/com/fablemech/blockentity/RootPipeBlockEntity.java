package com.fablemech.blockentity;

import com.fablemech.config.FablemechConfig;
import com.fablemech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Root Pipe — the first item logistics block of Fablemech.
 * <p>
 * Behaviour (simple, predictable, no GUI needed):
 * <ul>
 *     <li><b>With a filter</b> (set by right-clicking the pipe with an item, the item is not consumed):
 *     acts as a filtered extractor — pulls matching items from adjacent inventories (chests, machines)
 *     into its small buffer.</li>
 *     <li><b>Without a filter</b>: passive relay only — does not pull from inventories, but forwards
 *     items that other pipes or machines push into it.</li>
 *     <li>Every tick a pipe moves one item: first it tries to <b>deliver</b> into an adjacent non-pipe
 *     inventory (accepting handler), and if that is not possible, it <b>forwards</b> the item to a
 *     neighbouring pipe (never back to the pipe/inventory it just came from).</li>
 * </ul>
 */
public class RootPipeBlockEntity extends BlockEntity {
    private ItemStack filter = ItemStack.EMPTY;
    private ItemStack buffer = ItemStack.EMPTY;
    /** Direction to the neighbour the current buffered item came from (avoid bouncing back). */
    @Nullable
    private Direction lastFromDir;

    public RootPipeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ROOT_PIPE.get(), pos, state);
    }

    public ItemStack getFilter() {
        return filter;
    }

    public void setFilter(ItemStack stack) {
        this.filter = stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1);
        setChanged();
    }

    public ItemStack getBuffer() {
        return buffer;
    }

    /**
     * Whether this pipe has room for one more item of the given type.
     */
    public boolean canAccept(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        int limit = FablemechConfig.ROOT_PIPE_BUFFER_SIZE.get();
        if (buffer.isEmpty()) {
            return true;
        }
        return ItemStack.isSameItemSameComponents(buffer, stack) && buffer.getCount() < limit;
    }

    /**
     * Receives one item from a neighbouring pipe.
     *
     * @param fromDir direction from this pipe back to the sending pipe
     */
    public boolean receiveFromPipe(ItemStack stack, Direction fromDir) {
        if (stack.isEmpty() || !canAccept(stack)) {
            return false;
        }
        if (buffer.isEmpty()) {
            buffer = stack.copyWithCount(1);
        } else {
            buffer.grow(1);
        }
        lastFromDir = fromDir;
        setChanged();
        return true;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, RootPipeBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        // 1) Filtered extraction from adjacent inventories.
        if (!be.filter.isEmpty()) {
            int limit = FablemechConfig.ROOT_PIPE_BUFFER_SIZE.get();
            boolean hasRoom = be.buffer.isEmpty()
                    || (ItemStack.isSameItemSameComponents(be.buffer, be.filter) && be.buffer.getCount() < limit);
            if (hasRoom) {
                for (Direction dir : Direction.values()) {
                    BlockPos neighborPos = pos.relative(dir);
                    if (serverLevel.getBlockEntity(neighborPos) instanceof RootPipeBlockEntity) {
                        continue;
                    }
                    IItemHandler handler = serverLevel.getCapability(Capabilities.ItemHandler.BLOCK, neighborPos, dir.getOpposite());
                    if (handler != null && be.tryPullFrom(handler, dir, limit)) {
                        break;
                    }
                }
            }
        }

        // 2) Move one buffered item: deliver to a real inventory first, otherwise forward to another pipe.
        if (!be.buffer.isEmpty()) {
            if (!be.tryDeliver(serverLevel, pos)) {
                be.tryForward(serverLevel, pos);
            }
        }
    }

    private boolean tryPullFrom(IItemHandler handler, Direction dir, int limit) {
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack inSlot = handler.getStackInSlot(slot);
            if (inSlot.isEmpty() || !inSlot.is(filter.getItem())) {
                continue;
            }
            if (!buffer.isEmpty() && !ItemStack.isSameItemSameComponents(buffer, inSlot)) {
                return false;
            }
            int room = limit - (buffer.isEmpty() ? 0 : buffer.getCount());
            if (room <= 0) {
                return false;
            }
            ItemStack simulated = handler.extractItem(slot, 1, true);
            if (simulated.isEmpty()) {
                continue;
            }
            ItemStack extracted = handler.extractItem(slot, 1, false);
            if (extracted.isEmpty()) {
                continue;
            }
            if (buffer.isEmpty()) {
                buffer = extracted.copy();
            } else {
                buffer.grow(extracted.getCount());
            }
            lastFromDir = dir;
            setChanged();
            return true;
        }
        return false;
    }

    private boolean tryDeliver(Level level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            if (dir == lastFromDir) {
                continue; // never put the item back where it just came from
            }
            BlockPos neighborPos = pos.relative(dir);
            if (level.getBlockEntity(neighborPos) instanceof RootPipeBlockEntity) {
                continue; // pipes are handled in tryForward
            }
            IItemHandler handler = level.getCapability(Capabilities.ItemHandler.BLOCK, neighborPos, dir.getOpposite());
            if (handler != null && insertOne(handler)) {
                return true;
            }
        }
        return false;
    }

    private boolean insertOne(IItemHandler handler) {
        ItemStack one = buffer.copyWithCount(1);
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            if (!handler.isItemValid(slot, one)) {
                continue;
            }
            ItemStack rest = handler.insertItem(slot, one.copy(), true);
            if (!rest.isEmpty()) {
                continue;
            }
            rest = handler.insertItem(slot, one.copy(), false);
            if (rest.isEmpty()) {
                buffer.shrink(1);
                if (buffer.isEmpty()) {
                    buffer = ItemStack.EMPTY;
                }
                setChanged();
                return true;
            }
        }
        return false;
    }

    private boolean tryForward(Level level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            if (dir == lastFromDir) {
                continue; // do not bounce back to the sending pipe
            }
            BlockPos neighborPos = pos.relative(dir);
            if (level.getBlockEntity(neighborPos) instanceof RootPipeBlockEntity other) {
                if (other.receiveFromPipe(buffer, dir.getOpposite())) {
                    buffer.shrink(1);
                    if (buffer.isEmpty()) {
                        buffer = ItemStack.EMPTY;
                    }
                    setChanged();
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!filter.isEmpty()) {
            tag.put("Filter", filter.save(registries));
        }
        if (!buffer.isEmpty()) {
            tag.put("Buffer", buffer.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        filter = ItemStack.EMPTY;
        buffer = ItemStack.EMPTY;
        if (tag.contains("Filter", Tag.TAG_COMPOUND)) {
            ItemStack.parse(registries, tag.getCompound("Filter")).ifPresent(s -> filter = s.copyWithCount(1));
        }
        if (tag.contains("Buffer", Tag.TAG_COMPOUND)) {
            ItemStack.parse(registries, tag.getCompound("Buffer")).ifPresent(s -> buffer = s);
        }
    }
}
