package com.fablemech.blockentity;

import com.fablemech.config.FablemechConfig;
import com.fablemech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Root Pipe — the first item logistics block of Fablemech.
 * <p>
 * New mechanic (M12):
 * <ul>
 *     <li>No filter needed: every pipe works with all blocks and all items.</li>
 *     <li>Each pipe end (one of the 6 faces) is either <b>INSERT</b> (отдача, default) or
 *     <b>EXTRACT</b> (вытягивание — pulls items out of the adjacent inventory). The mode is toggled
 *     with the Living Tool in Key mode clicking that pipe face.</li>
 *     <li>An optional multi-item filter can be installed only on an EXTRACT end (with a configured
 *     Gnome Filter item). Without a filter the end pulls everything.</li>
 *     <li>At most one item per tick is pulled into the small buffer; buffered items are delivered to
 *     an adjacent INSERT-mode inventory, otherwise forwarded to a neighbouring pipe (never back to
 *     where the item just came from).</li>
 * </ul>
 */
public class RootPipeBlockEntity extends BlockEntity {
    private final List<List<ItemStack>> filters = new ArrayList<>(6);
    private int extractMask;
    private ItemStack buffer = ItemStack.EMPTY;
    /** Direction to the neighbour the current buffered item came from (avoid bouncing back). */
    @Nullable
    private Direction lastFromDir;

    public RootPipeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ROOT_PIPE.get(), pos, state);
        for (int i = 0; i < 6; i++) {
            filters.add(new ArrayList<>());
        }
    }

    // ------------------------------------------------------------------
    // End modes
    // ------------------------------------------------------------------

    public boolean isExtract(Direction dir) {
        return (extractMask & (1 << dir.get3DDataValue())) != 0;
    }

    public void setExtract(Direction dir, boolean extract) {
        int bit = 1 << dir.get3DDataValue();
        if (extract) {
            extractMask |= bit;
        } else {
            extractMask &= ~bit;
        }
        setChanged();
    }

    public boolean toggleExtract(Direction dir) {
        boolean next = !isExtract(dir);
        setExtract(dir, next);
        return next;
    }

    public List<ItemStack> getFilter(Direction dir) {
        return filters.get(dir.get3DDataValue());
    }

    public void setFilter(Direction dir, List<ItemStack> items) {
        List<ItemStack> target = filters.get(dir.get3DDataValue());
        target.clear();
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                target.add(stack.copyWithCount(1));
            }
        }
        setChanged();
    }

    public void clearFilter(Direction dir) {
        filters.get(dir.get3DDataValue()).clear();
        setChanged();
    }

    public ItemStack getBuffer() {
        return buffer;
    }

    // ------------------------------------------------------------------
    // Buffer helpers
    // ------------------------------------------------------------------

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

    // ------------------------------------------------------------------
    // Tick
    // ------------------------------------------------------------------

    public static void serverTick(Level level, BlockPos pos, BlockState state, RootPipeBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        int limit = FablemechConfig.ROOT_PIPE_BUFFER_SIZE.get();

        // 1) Pull one item from the first EXTRACT end that has something allowed.
        if (be.buffer.isEmpty() || be.buffer.getCount() < limit) {
            for (Direction dir : Direction.values()) {
                if (!be.isExtract(dir)) {
                    continue;
                }
                if (!be.buffer.isEmpty() && be.buffer.getCount() >= limit) {
                    break;
                }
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

        // 2) Move one buffered item: deliver to an INSERT end, otherwise forward to another pipe.
        if (!be.buffer.isEmpty()) {
            if (!be.tryDeliver(serverLevel, pos)) {
                be.tryForward(serverLevel, pos);
            }
        }
    }

    private static boolean matchesFilter(List<ItemStack> filter, ItemStack candidate) {
        for (ItemStack f : filter) {
            if (!f.isEmpty() && ItemStack.isSameItem(f, candidate)) {
                return true;
            }
        }
        return false;
    }

    private boolean tryPullFrom(IItemHandler handler, Direction dir, int limit) {
        List<ItemStack> filter = getFilter(dir);
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack inSlot = handler.getStackInSlot(slot);
            if (inSlot.isEmpty()) {
                continue;
            }
            if (!filter.isEmpty() && !matchesFilter(filter, inSlot)) {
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
            if (dir == lastFromDir || isExtract(dir)) {
                continue; // never insert back into a source/extract end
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
                    lastFromDir = null;
                }
                setChanged();
                return true;
            }
        }
        return false;
    }

    private boolean tryForward(Level level, BlockPos pos) {
        for (Direction dir : Direction.values()) {
            if (dir == lastFromDir || isExtract(dir)) {
                continue;
            }
            BlockPos neighborPos = pos.relative(dir);
            if (level.getBlockEntity(neighborPos) instanceof RootPipeBlockEntity other) {
                if (other.receiveFromPipe(buffer, dir.getOpposite())) {
                    buffer.shrink(1);
                    if (buffer.isEmpty()) {
                        buffer = ItemStack.EMPTY;
                        lastFromDir = null;
                    }
                    setChanged();
                    return true;
                }
            }
        }
        return false;
    }

    // ------------------------------------------------------------------
    // NBT
    // ------------------------------------------------------------------

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("ExtractMask", extractMask);
        if (!buffer.isEmpty()) {
            tag.put("Buffer", buffer.save(registries));
        }
        for (int i = 0; i < 6; i++) {
            List<ItemStack> list = filters.get(i);
            if (list.isEmpty()) {
                continue;
            }
            ListTag filterTag = new ListTag();
            for (ItemStack stack : list) {
                if (!stack.isEmpty()) {
                    filterTag.add(stack.save(registries));
                }
            }
            if (!filterTag.isEmpty()) {
                tag.put("Filter_" + Direction.from3DDataValue(i).getName(), filterTag);
            }
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        extractMask = tag.getInt("ExtractMask");
        buffer = ItemStack.EMPTY;
        lastFromDir = null;
        if (tag.contains("Buffer", Tag.TAG_COMPOUND)) {
            ItemStack.parse(registries, tag.getCompound("Buffer")).ifPresent(s -> buffer = s);
        }
        for (int i = 0; i < 6; i++) {
            List<ItemStack> list = filters.get(i);
            list.clear();
            String key = "Filter_" + Direction.from3DDataValue(i).getName();
            if (tag.contains(key, Tag.TAG_LIST)) {
                ListTag filterTag = tag.getList(key, Tag.TAG_COMPOUND);
                for (int k = 0; k < filterTag.size(); k++) {
                    ItemStack.parse(registries, filterTag.getCompound(k))
                            .filter(s -> !s.isEmpty())
                            .ifPresent(s -> list.add(s.copyWithCount(1)));
                }
            }
        }
    }
}
