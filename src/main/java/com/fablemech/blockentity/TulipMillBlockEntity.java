package com.fablemech.blockentity;

import com.fablemech.config.FablemechConfig;
import com.fablemech.energy.HumStorage;
import com.fablemech.energy.RadianceEnergy;
import com.fablemech.energy.RadianceStorage;
import com.fablemech.registry.ModBlockEntities;
import com.fablemech.registry.ModItems;
import com.fablemech.world.ChunkBloomData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Tulip Mill — the hero machine of Fablemech: Hum, water and a living Turbine Tulip make Radiance,
 * with no Gray at all.
 * <p>
 * Flow: 2 Hum/s + water within 2 blocks + a fresh Turbine Tulip + Bloom 30+ -> 2 Radiance/s.
 * If the water disappears or Bloom drops below 30, the tulip wilts: the mill stops and the slot holds
 * a Wilted Tulip (revive it with Glowbloom petals, or replace it with a fresh one).
 */
public class TulipMillBlockEntity extends BlockEntity {
    private final HumStorage humStorage;
    private final RadianceStorage radianceStorage;
    private float progress;
    private int particleCooldown;
    /** Last "fresh tulip" state sent to clients, so the rotor renderer knows when to spin. */
    private boolean lastFreshSynced;

    private final ItemStackHandler tulipHandler = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            TulipMillBlockEntity.this.setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(ModItems.TURBINE_TULIP.get());
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }
    };

    public TulipMillBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TULIP_MILL.get(), pos, state);
        int humCapacity = FablemechConfig.TULIP_MILL_HUM_BUFFER.get();
        int radianceCapacity = FablemechConfig.TULIP_MILL_RADIANCE_BUFFER.get();
        this.humStorage = new HumStorage(humCapacity, humCapacity, 0);
        this.radianceStorage = new RadianceStorage(radianceCapacity, 0, 0);
    }

    public HumStorage getHumStorage() {
        return humStorage;
    }

    public RadianceStorage getRadianceStorage() {
        return radianceStorage;
    }

    public ItemStackHandler getTulipHandler() {
        return tulipHandler;
    }

    /** Progress of the current Hum-to-Radiance operation (0..1). */
    public float getProgress() {
        return progress;
    }

    public boolean hasFreshTulip() {
        return tulipHandler.getStackInSlot(0).is(ModItems.TURBINE_TULIP.get());
    }

    public boolean hasWiltedTulip() {
        return tulipHandler.getStackInSlot(0).is(ModItems.WILTED_TULIP.get());
    }

    public static boolean hasWaterNearby(Level level, BlockPos pos, int radius) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    cursor.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    if (level.getFluidState(cursor).is(FluidTags.WATER)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TulipMillBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (be.particleCooldown > 0) {
            be.particleCooldown--;
        }
        // Keep the client block entity in sync only when the rotor's spinning state changes.
        boolean freshForRender = be.hasFreshTulip();
        if (freshForRender != be.lastFreshSynced) {
            be.lastFreshSynced = freshForRender;
            be.setChanged();
            serverLevel.sendBlockUpdated(pos, state, state, 3);
        }
        ItemStack tulip = be.tulipHandler.getStackInSlot(0);
        if (!tulip.isEmpty() && tulip.is(ModItems.TURBINE_TULIP.get())) {
            boolean water = hasWaterNearby(serverLevel, pos, FablemechConfig.TULIP_MILL_WATER_RADIUS.get());
            int bloom = ChunkBloomData.getBloom(serverLevel, pos);
            if (!water || bloom < FablemechConfig.TULIP_MILL_MIN_BLOOM.get()) {
                // No water or too much Gray: the living core wilts and the mill stops.
                be.tulipHandler.setStackInSlot(0, new ItemStack(ModItems.WILTED_TULIP.get()));
                be.progress = 0.0F;
                be.setChanged();
                serverLevel.sendParticles(ParticleTypes.ASH,
                        pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 10, 0.3, 0.3, 0.3, 0.02);
                serverLevel.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.6F, 1.0F);
            } else {
                float factor = ChunkBloomData.machineSpeedFactor(serverLevel, pos);
                float humPerTick = FablemechConfig.TULIP_MILL_HUM_PER_SECOND.get() / 20.0F;
                float radiancePerTick = FablemechConfig.TULIP_MILL_RADIANCE_PER_SECOND.get() / 20.0F;
                // One operation = 1 Hum -> 1 Radiance; both rates are 2/s by default.
                float operationsPerTick = Math.min(humPerTick, radiancePerTick);
                if (be.humStorage.getHumStored() > 0 && be.radianceStorage.getRadianceSpace() > 0) {
                    be.progress += operationsPerTick * factor;
                    while (be.progress >= 1.0F
                            && be.humStorage.getHumStored() > 0
                            && be.radianceStorage.getRadianceSpace() > 0) {
                        be.progress -= 1.0F;
                        be.humStorage.removeHumInternal(1);
                        be.radianceStorage.addRadianceInternal(1);
                        be.setChanged();
                        if (be.particleCooldown <= 0) {
                            be.particleCooldown = 6;
                            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                                    pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 2, 0.25, 0.2, 0.25, 0.01);
                        }
                    }
                    if (be.progress >= 1.0F) {
                        // Waiting for Hum or output space.
                        be.progress = 1.0F;
                    }
                }
            }
        }

        if (be.radianceStorage.getRadianceStored() > 0) {
            int moved = RadianceEnergy.pushToNeighbors(level, pos, be.radianceStorage,
                    FablemechConfig.TULIP_MILL_PUSH_PER_TICK.get());
            if (moved > 0) {
                be.setChanged();
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Hum", humStorage.getHumStored());
        tag.putInt("Radiance", radianceStorage.getRadianceStored());
        tag.putFloat("Progress", progress);
        ItemStack tulip = tulipHandler.getStackInSlot(0);
        if (!tulip.isEmpty()) {
            tag.put("Tulip", tulip.save(registries));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        humStorage.setHumStored(tag.getInt("Hum"));
        radianceStorage.setRadianceStored(tag.getInt("Radiance"));
        progress = tag.getFloat("Progress");
        if (tag.contains("Tulip", Tag.TAG_COMPOUND)) {
            ItemStack.parse(registries, tag.getCompound("Tulip"))
                    .ifPresent(stack -> tulipHandler.setStackInSlot(0, stack));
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
