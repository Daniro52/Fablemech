package com.fablemech.blockentity;

import com.fablemech.block.FableFlowerBlock;
import com.fablemech.config.FablemechConfig;
import com.fablemech.energy.HumStorage;
import com.fablemech.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;

/**
 * Garden Automaton — the first garden automation machine.
 * <p>
 * Every {@code gardenAutomatonScanIntervalTicks} (1 second by default) it scans an area of
 * 5×3×5 half-extents around itself (11×7×11 blocks) for mature Fablemech flowers and vanilla crops.
 * For each mature plant it harvests the drops (without breaking tools), keeps the produce inside its
 * 9-slot inventory and replants the same plant with one seed/bulb (from the drops or from its own
 * inventory). Each processed plant costs 10 Hum.
 * <p>
 * The inventory and the Hum input are exposed as capabilities, so Root Pipes/hoppers can supply seeds
 * and pull the harvest out automatically.
 */
public class GardenAutomatonBlockEntity extends BlockEntity {
    public static final int INVENTORY_SIZE = 9;

    private final HumStorage humStorage;
    private final ItemStackHandler inventory = new ItemStackHandler(INVENTORY_SIZE) {
        @Override
        protected void onContentsChanged(int slot) {
            GardenAutomatonBlockEntity.this.setChanged();
        }
    };
    private int scanCooldown;
    /** Toggled with the Living Tool in key mode: when off, the automaton harvests but does not replant. */
    private boolean replantEnabled = true;

    public GardenAutomatonBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GARDEN_AUTOMATON.get(), pos, state);
        int capacity = FablemechConfig.GARDEN_AUTOMATON_HUM_BUFFER.get();
        // Accepts Hum from generators/conduits, never gives it back.
        this.humStorage = new HumStorage(capacity, capacity, 0);
    }

    public HumStorage getHumStorage() {
        return humStorage;
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public boolean isReplantEnabled() {
        return replantEnabled;
    }

    public boolean toggleReplant() {
        replantEnabled = !replantEnabled;
        setChanged();
        return replantEnabled;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GardenAutomatonBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (be.scanCooldown > 0) {
            be.scanCooldown--;
            return;
        }
        int cost = FablemechConfig.GARDEN_AUTOMATON_HUM_PER_OPERATION.get();
        if (be.humStorage.getHumStored() < cost) {
            return;
        }
        be.scanCooldown = FablemechConfig.GARDEN_AUTOMATON_SCAN_INTERVAL_TICKS.get();

        int radiusXZ = FablemechConfig.GARDEN_AUTOMATON_RADIUS_XZ.get();
        int radiusY = FablemechConfig.GARDEN_AUTOMATON_RADIUS_Y.get();

        List<BlockPos> maturePlants = new ArrayList<>();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -radiusXZ; dx <= radiusXZ; dx++) {
            for (int dy = -radiusY; dy <= radiusY; dy++) {
                for (int dz = -radiusXZ; dz <= radiusXZ; dz++) {
                    cursor.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    BlockState plantState = serverLevel.getBlockState(cursor);
                    if (isMature(plantState)) {
                        maturePlants.add(cursor.immutable());
                    }
                }
            }
        }

        boolean changed = false;
        for (BlockPos plantPos : maturePlants) {
            if (be.humStorage.getHumStored() < cost) {
                break;
            }
            BlockState plantState = serverLevel.getBlockState(plantPos);
            if (!isMature(plantState)) {
                continue;
            }
            if (be.harvestAndReplant(serverLevel, plantPos, plantState)) {
                be.humStorage.removeHumInternal(cost);
                changed = true;
            }
        }
        if (changed) {
            be.setChanged();
        }
    }

    private static boolean isMature(BlockState state) {
        Block block = state.getBlock();
        if (block instanceof FableFlowerBlock) {
            return state.getValue(FableFlowerBlock.AGE) >= FableFlowerBlock.MAX_AGE;
        }
        if (block instanceof CropBlock crop) {
            return crop.isMaxAge(state);
        }
        return false;
    }

    private boolean harvestAndReplant(ServerLevel level, BlockPos plantPos, BlockState plantState) {
        Block block = plantState.getBlock();
        ItemLike seedItem;
        BlockState replantState;
        if (block instanceof FableFlowerBlock flower) {
            seedItem = flower.getSeedItem();
            replantState = block.defaultBlockState();
        } else if (block instanceof CropBlock crop) {
            seedItem = seedForVanillaCrop(crop);
            replantState = crop.defaultBlockState();
        } else {
            return false;
        }

        List<ItemStack> drops = Block.getDrops(plantState, level, plantPos, null);

        // Take one seed/bulb for replanting: prefer the fresh drops, otherwise the internal inventory.
        ItemStack seed = ItemStack.EMPTY;
        if (replantEnabled && seedItem != null) {
            for (ItemStack drop : drops) {
                if (!drop.isEmpty() && drop.is(seedItem.asItem())) {
                    seed = drop.split(1);
                    break;
                }
            }
            if (seed.isEmpty()) {
                seed = extractSeedFromInventory(seedItem);
            }
        }

        // Store everything else in the internal inventory; overflow pops out into the world.
        for (ItemStack drop : drops) {
            ItemStack remainder = insertIntoInventory(drop);
            if (!remainder.isEmpty()) {
                Block.popResource(level, plantPos, remainder);
            }
        }

        if (!seed.isEmpty()) {
            level.setBlock(plantPos, replantState, 3);
        } else {
            level.setBlock(plantPos, Blocks.AIR.defaultBlockState(), 3);
        }
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                plantPos.getX() + 0.5, plantPos.getY() + 0.4, plantPos.getZ() + 0.5, 5, 0.25, 0.25, 0.25, 0.02);
        return true;
    }

    private ItemStack extractSeedFromInventory(ItemLike seedItem) {
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty() && stack.is(seedItem.asItem())) {
                return inventory.extractItem(slot, 1, false);
            }
        }
        return ItemStack.EMPTY;
    }

    private ItemStack insertIntoInventory(ItemStack stack) {
        ItemStack remainder = stack;
        for (int slot = 0; slot < inventory.getSlots() && !remainder.isEmpty(); slot++) {
            remainder = inventory.insertItem(slot, remainder, false);
        }
        return remainder;
    }

    private static ItemLike seedForVanillaCrop(CropBlock crop) {
        if (crop == Blocks.WHEAT) {
            return net.minecraft.world.item.Items.WHEAT_SEEDS;
        }
        if (crop == Blocks.BEETROOTS) {
            return net.minecraft.world.item.Items.BEETROOT_SEEDS;
        }
        if (crop == Blocks.CARROTS) {
            return net.minecraft.world.item.Items.CARROT;
        }
        if (crop == Blocks.POTATOES) {
            return net.minecraft.world.item.Items.POTATO;
        }
        return null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Hum", humStorage.getHumStored());
        tag.putInt("ScanCooldown", scanCooldown);
        tag.putBoolean("ReplantEnabled", replantEnabled);
        tag.put("Inventory", inventory.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        humStorage.setHumStored(tag.getInt("Hum"));
        scanCooldown = tag.getInt("ScanCooldown");
        replantEnabled = !tag.contains("ReplantEnabled") || tag.getBoolean("ReplantEnabled");
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
    }
}
