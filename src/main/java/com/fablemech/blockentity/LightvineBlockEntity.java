package com.fablemech.blockentity;

import com.fablemech.config.FablemechConfig;
import com.fablemech.energy.IRadianceStorage;
import com.fablemech.energy.RadianceEnergy;
import com.fablemech.energy.RadianceStorage;
import com.fablemech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Lightvine anchor: stores a Radiance buffer and up to {@code lightvineLinksPerAnchor} wire links
 * to other Lightvine anchors. Radiance flows over the links (bundles multiply throughput) and is
 * also pushed into adjacent non-Lightvine receivers (Glimmer Pods, Firefly Lanterns, machines).
 */
public class LightvineBlockEntity extends BlockEntity {
    private final RadianceStorage radianceStorage;
    private final List<BlockPos> links = new ArrayList<>();

    public LightvineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LIGHTVINE.get(), pos, state);
        int capacity = FablemechConfig.LIGHTVINE_CAPACITY.get();
        this.radianceStorage = new RadianceStorage(capacity, capacity, capacity);
    }

    public RadianceStorage getRadianceStorage() {
        return radianceStorage;
    }

    public List<BlockPos> getLinks() {
        return links;
    }

    public boolean hasLink(BlockPos target) {
        return links.contains(target);
    }

    public int linkCountTo(BlockPos target) {
        int count = 0;
        for (BlockPos p : links) {
            if (p.equals(target)) {
                count++;
            }
        }
        return count;
    }

    public boolean linksFull() {
        return links.size() >= FablemechConfig.LIGHTVINE_LINKS_PER_ANCHOR.get();
    }

    /** Adds one link (duplicates allowed — that is how parallel bundles are made). */
    public boolean addLink(BlockPos target) {
        if (linksFull() || target.equals(worldPosition)) {
            return false;
        }
        links.add(target.immutable());
        sync();
        return true;
    }

    public boolean removeLink(BlockPos target) {
        if (links.remove(target)) {
            sync();
            return true;
        }
        return false;
    }

    public void clearAllLinks() {
        if (links.isEmpty()) {
            return;
        }
        List<BlockPos> copy = new ArrayList<>(links);
        links.clear();
        sync();
        if (level != null) {
            for (BlockPos target : copy) {
                if (level.getBlockEntity(target) instanceof LightvineBlockEntity other) {
                    other.removeLink(worldPosition);
                }
            }
        }
    }

    private void sync() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, LightvineBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        // 1) Validate links (remove dangling ones if a partner anchor was broken).
        boolean changed = false;
        Iterator<BlockPos> it = be.links.iterator();
        while (it.hasNext()) {
            BlockPos target = it.next();
            if (!(serverLevel.getBlockEntity(target) instanceof LightvineBlockEntity other)
                    || !other.hasLink(pos)) {
                it.remove();
                changed = true;
            }
        }
        if (changed) {
            be.setChanged();
            serverLevel.sendBlockUpdated(pos, state, state, 3);
        }

        if (be.radianceStorage.getRadianceStored() <= 0) {
            return;
        }
        int rate = FablemechConfig.LIGHTVINE_TRANSFER_RATE.get();

        // 2) Balance Radiance along wire links (each link transfers up to the transfer rate, so
        //    parallel bundles between the same two anchors multiply throughput).
        for (BlockPos target : be.links) {
            int stored = be.radianceStorage.getRadianceStored();
            if (stored <= 0) {
                break;
            }
            if (serverLevel.getBlockEntity(target) instanceof LightvineBlockEntity other) {
                int diff = stored - other.radianceStorage.getRadianceStored();
                if (diff > 1) {
                    int toSend = Math.min(rate, diff / 2);
                    int moved = other.radianceStorage.receiveRadiance(toSend, false);
                    if (moved > 0) {
                        be.radianceStorage.removeRadianceInternal(moved);
                        be.setChanged();
                        other.setChanged();
                    }
                }
            }
        }

        // 3) Deliver to adjacent non-Lightvine receivers (Glimmer Pod, Firefly Lantern, machines).
        for (Direction dir : Direction.values()) {
            int stored = be.radianceStorage.getRadianceStored();
            if (stored <= 0) {
                break;
            }
            BlockPos neighborPos = pos.relative(dir);
            BlockEntity neighborBe = level.getBlockEntity(neighborPos);
            if (neighborBe instanceof LightvineBlockEntity) {
                continue; // Lightvine-to-Lightvine transfer only happens over wire links
            }
            IRadianceStorage neighbor = RadianceEnergy.getStorage(level, neighborPos, dir.getOpposite());
            if (neighbor == null || neighbor == be.radianceStorage) {
                continue;
            }
            if (neighbor.canReceiveRadiance()) {
                int toSend = Math.min(rate, stored);
                int accepted = neighbor.receiveRadiance(toSend, true);
                if (accepted > 0) {
                    int moved = neighbor.receiveRadiance(accepted, false);
                    if (moved > 0) {
                        be.radianceStorage.removeRadianceInternal(moved);
                        be.setChanged();
                    }
                }
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Radiance", radianceStorage.getRadianceStored());
        long[] linkArray = new long[links.size()];
        for (int i = 0; i < links.size(); i++) {
            linkArray[i] = links.get(i).asLong();
        }
        tag.putLongArray("Links", linkArray);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        radianceStorage.setRadianceStored(tag.getInt("Radiance"));
        links.clear();
        for (long l : tag.getLongArray("Links")) {
            links.add(BlockPos.of(l));
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
