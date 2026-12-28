package com.fablemech.blockentity;

import com.fablemech.book.FableBookDef;
import com.fablemech.config.FablemechConfig;
import com.fablemech.energy.HumStorage;
import com.fablemech.energy.RadianceStorage;
import com.fablemech.registry.ModBlockEntities;
import com.fablemech.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Story Spinner — where motifs are woven into tales.
 * <p>
 * Slots 0-2 hold motifs, slot 3 holds the woven tale. When the motif set matches a known tale and the
 * spinner has 200 Hum + 100 Radiance, it spends them and weaves for 10 seconds, then puts the tale item
 * into the output slot. Motifs are not consumed and can be taken back with sneak + right-click.
 * Taking the tale out records it in the player's Book of Wonders progress.
 */
public class StorySpinnerBlockEntity extends BlockEntity {
    public static final int MOTIF_SLOTS = 3;
    public static final int OUTPUT_SLOT = 3;
    public static final int INVENTORY_SIZE = 4;

    private final HumStorage humStorage;
    private final RadianceStorage radianceStorage;
    private final ItemStackHandler inventory = new ItemStackHandler(INVENTORY_SIZE) {
        @Override
        protected void onContentsChanged(int slot) {
            StorySpinnerBlockEntity.this.setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot == OUTPUT_SLOT) {
                return false;
            }
            return stack.is(ModTags.Items.MOTIFS);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot != OUTPUT_SLOT) {
                return ItemStack.EMPTY; // motifs are returned only via sneak + right-click
            }
            return super.extractItem(slot, amount, simulate);
        }
    };

    private int weaveProgress;
    @Nullable
    private String weavingTaleId;

    public StorySpinnerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STORY_SPINNER.get(), pos, state);
        int humCapacity = FablemechConfig.STORY_SPINNER_HUM_BUFFER.get();
        int radianceCapacity = FablemechConfig.STORY_SPINNER_RADIANCE_BUFFER.get();
        this.humStorage = new HumStorage(humCapacity, humCapacity, 0);
        this.radianceStorage = new RadianceStorage(radianceCapacity, radianceCapacity, 0);
    }

    public HumStorage getHumStorage() {
        return humStorage;
    }

    public RadianceStorage getRadianceStorage() {
        return radianceStorage;
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    /**
     * GUI-facing handler: unlike the automation capability, it lets the player take motifs back out
     * of slots 0-2 (only while not weaving) and blocks the output slot from manual insertion.
     */
    public IItemHandlerModifiable getGuiHandler() {
        return new IItemHandlerModifiable() {
            @Override
            public void setStackInSlot(int slot, ItemStack stack) {
                inventory.setStackInSlot(slot, stack);
            }

            @Override
            public int getSlots() {
                return INVENTORY_SIZE;
            }

            @Override
            public ItemStack getStackInSlot(int slot) {
                return inventory.getStackInSlot(slot);
            }

            @Override
            public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                if (slot == OUTPUT_SLOT || !isItemValid(slot, stack) || isWeaving()) {
                    return stack;
                }
                ItemStack existing = inventory.getStackInSlot(slot);
                if (!existing.isEmpty()) {
                    return stack;
                }
                if (!simulate) {
                    inventory.setStackInSlot(slot, stack.copyWithCount(1));
                }
                return stack.getCount() > 1 ? stack.copyWithCount(stack.getCount() - 1) : ItemStack.EMPTY;
            }

            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                if (isWeaving()) {
                    return ItemStack.EMPTY;
                }
                ItemStack existing = inventory.getStackInSlot(slot);
                if (existing.isEmpty() || amount <= 0) {
                    return ItemStack.EMPTY;
                }
                int count = Math.min(amount, existing.getCount());
                ItemStack out = existing.copyWithCount(count);
                if (!simulate) {
                    ItemStack remainder = existing.copyWithCount(existing.getCount() - count);
                    inventory.setStackInSlot(slot, remainder.isEmpty() ? ItemStack.EMPTY : remainder);
                }
                return out;
            }

            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return slot != OUTPUT_SLOT && stack.is(ModTags.Items.MOTIFS);
            }
        };
    }

    @Nullable
    public static String taleIdFor(ItemStack stack) {
        for (FableBookDef.TaleDef tale : FableBookDef.get().tales()) {
            ItemStack sample = FableBookDef.get().stackFor(tale.item());
            if (!sample.isEmpty() && ItemStack.isSameItemSameComponents(stack, sample)) {
                return tale.id();
            }
        }
        return null;
    }

    public boolean isWeaving() {
        return weavingTaleId != null;
    }

    public int getWeaveProgress() {
        return weaveProgress;
    }

    public boolean insertMotif(ItemStack stack) {
        if (!stack.is(ModTags.Items.MOTIFS)) {
            return false;
        }
        for (int slot = 0; slot < MOTIF_SLOTS; slot++) {
            if (inventory.getStackInSlot(slot).isEmpty()) {
                inventory.setStackInSlot(slot, stack.copyWithCount(1));
                return true;
            }
        }
        return false;
    }

    /**
     * Returns the motifs from slots 0-2 and clears them. Returns an empty list while weaving.
     */
    public List<ItemStack> extractMotifs() {
        if (isWeaving()) {
            return List.of();
        }
        List<ItemStack> result = new ArrayList<>();
        for (int slot = 0; slot < MOTIF_SLOTS; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                result.add(stack.copy());
                inventory.setStackInSlot(slot, ItemStack.EMPTY);
            }
        }
        return result;
    }

    /**
     * Takes the woven tale out of the output slot (if not weaving).
     */
    public ItemStack takeTale() {
        if (isWeaving()) {
            return ItemStack.EMPTY;
        }
        ItemStack out = inventory.getStackInSlot(OUTPUT_SLOT);
        if (out.isEmpty()) {
            return ItemStack.EMPTY;
        }
        inventory.setStackInSlot(OUTPUT_SLOT, ItemStack.EMPTY);
        return out;
    }

    /**
     * Number of motif slots currently occupied (0-3).
     */
    public int countMotifs() {
        int count = 0;
        for (int slot = 0; slot < MOTIF_SLOTS; slot++) {
            if (!inventory.getStackInSlot(slot).isEmpty()) {
                count++;
            }
        }
        return count;
    }

    /**
     * Whether the inserted motifs currently form a known tale.
     */
    public boolean hasMatchingTale() {
        return findMatchingTale() != null;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, StorySpinnerBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        // 1) Continue weaving.
        if (be.weavingTaleId != null) {
            be.weaveProgress++;
            if (be.weaveProgress % 10 == 0) {
                serverLevel.sendParticles(ParticleTypes.END_ROD,
                        pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 2, 0.3, 0.2, 0.3, 0.01);
            }
            if (be.weaveProgress >= FablemechConfig.STORY_SPINNER_WEAVE_TICKS.get()) {
                FableBookDef.TaleDef tale = FableBookDef.get().findTale(be.weavingTaleId);
                if (tale != null && be.inventory.getStackInSlot(OUTPUT_SLOT).isEmpty()) {
                    ItemStack out = FableBookDef.get().stackFor(tale.item());
                    if (!out.isEmpty()) {
                        be.inventory.setStackInSlot(OUTPUT_SLOT, out);
                    }
                }
                be.weavingTaleId = null;
                be.weaveProgress = 0;
                be.setChanged();
                serverLevel.playSound(null, pos, SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 0.6F, 1.4F);
            }
            return;
        }
        // 2) Try to start a new tale if the output is empty and the motif set matches a tale.
        if (!be.inventory.getStackInSlot(OUTPUT_SLOT).isEmpty()) {
            return;
        }
        FableBookDef.TaleDef tale = be.findMatchingTale();
        if (tale == null) {
            return;
        }
        int humCost = FablemechConfig.STORY_SPINNER_HUM_COST.get();
        int radianceCost = FablemechConfig.STORY_SPINNER_RADIANCE_COST.get();
        if (be.humStorage.getHumStored() < humCost || be.radianceStorage.getRadianceStored() < radianceCost) {
            return;
        }
        be.humStorage.removeHumInternal(humCost);
        be.radianceStorage.removeRadianceInternal(radianceCost);
        be.weavingTaleId = tale.id();
        be.weaveProgress = 0;
        be.setChanged();
        serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.7F, 1.4F);
    }

    @Nullable
    private FableBookDef.TaleDef findMatchingTale() {
        Set<String> present = new HashSet<>();
        for (int slot = 0; slot < MOTIF_SLOTS; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            String motifId = motifIdFor(stack);
            if (motifId != null) {
                present.add(motifId);
            }
        }
        if (present.isEmpty()) {
            return null;
        }
        for (FableBookDef.TaleDef tale : FableBookDef.get().tales()) {
            if (new HashSet<>(tale.motifs()).equals(present)) {
                return tale;
            }
        }
        return null;
    }

    @Nullable
    private static String motifIdFor(ItemStack stack) {
        for (FableBookDef.MotifDef def : FableBookDef.get().motifs()) {
            ItemStack sample = FableBookDef.get().stackFor(def.item());
            if (!sample.isEmpty() && ItemStack.isSameItemSameComponents(stack, sample)) {
                return def.id();
            }
        }
        return null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Hum", humStorage.getHumStored());
        tag.putInt("Radiance", radianceStorage.getRadianceStored());
        tag.putInt("WeaveProgress", weaveProgress);
        if (weavingTaleId != null) {
            tag.putString("WeavingTale", weavingTaleId);
        }
        tag.put("Inventory", inventory.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        humStorage.setHumStored(tag.getInt("Hum"));
        radianceStorage.setRadianceStored(tag.getInt("Radiance"));
        weaveProgress = tag.getInt("WeaveProgress");
        weavingTaleId = tag.contains("WeavingTale", Tag.TAG_STRING) ? tag.getString("WeavingTale") : null;
        if (tag.contains("Inventory")) {
            inventory.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
    }
}
