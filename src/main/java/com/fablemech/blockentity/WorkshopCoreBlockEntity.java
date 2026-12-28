package com.fablemech.blockentity;

import com.fablemech.block.HeartFlowerBlock;
import com.fablemech.block.WorkshopCoreBlock;
import com.fablemech.config.FablemechConfig;
import com.fablemech.entity.GrayKingEntity;
import com.fablemech.progress.FableProgressData;
import com.fablemech.registry.ModBlockEntities;
import com.fablemech.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Block entity of the Workshop Core. Spawns the Gray King when activated with a Radiance Crystal,
 * resets the arena's Heart Flowers, and keeps track of the boss so the core calms down when the
 * fight ends.
 */
public class WorkshopCoreBlockEntity extends BlockEntity {
    private boolean active;
    @Nullable
    private UUID bossId;
    private int checkCooldown;
    private int particleCooldown;

    public WorkshopCoreBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WORKSHOP_CORE.get(), pos, state);
    }

    public boolean isActive() {
        return active;
    }

    /**
     * Awakens the Gray King above the core and resets all Heart Flowers in the arena.
     *
     * @return true if the boss spawned and the core became active
     */
    public boolean activate(Level level, BlockPos pos, ServerPlayer player) {
        if (active || !(level instanceof ServerLevel serverLevel)) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof WorkshopCoreBlock)) {
            return false;
        }
        BlockPos spawnPos = pos.above(1);
        // The King is 2.6 blocks tall: make sure there is room for him above the core.
        if (!level.isEmptyBlock(spawnPos) || !level.isEmptyBlock(spawnPos.above(1)) || !level.isEmptyBlock(spawnPos.above(2))) {
            return false;
        }

        GrayKingEntity king = new GrayKingEntity(ModEntities.GRAY_KING.get(), serverLevel);
        king.setArena(pos);
        king.moveTo(spawnPos.getX() + 0.5, spawnPos.getY(), spawnPos.getZ() + 0.5,
                player.getYRot() + 180.0F, 0.0F);
        if (!serverLevel.addFreshEntity(king)) {
            return false;
        }

        active = true;
        bossId = king.getUUID();
        setChanged();
        level.setBlock(pos, state.setValue(WorkshopCoreBlock.ACTIVE, true), 3);
        resetHeartFlowers(serverLevel, pos);

        level.playSound(null, pos, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 1.0F, 0.7F);
        serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                pos.getX() + 0.5, pos.getY() + 1.2, pos.getZ() + 0.5, 24, 0.5, 0.6, 0.5, 0.04);
        FableProgressData.grantFlag(player, "workshop");
        announce(serverLevel, pos, Component.translatable("message.fablemech.workshop_core.awakened"));
        return true;
    }

    /**
     * Called by the Gray King when defeated (or when the core notices the King is gone).
     */
    public void onBossDefeated(ServerLevel level) {
        boolean wasActive = active;
        active = false;
        bossId = null;
        setChanged();
        BlockState state = level.getBlockState(worldPosition);
        if (state.getBlock() instanceof WorkshopCoreBlock && state.getValue(WorkshopCoreBlock.ACTIVE)) {
            level.setBlock(worldPosition, state.setValue(WorkshopCoreBlock.ACTIVE, false), 3);
        }
        if (wasActive) {
            level.sendParticles(ParticleTypes.END_ROD,
                    worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5,
                    12, 0.3, 0.4, 0.3, 0.02);
        }
    }

    private static void resetHeartFlowers(ServerLevel level, BlockPos center) {
        int radius = FablemechConfig.GRAY_KING_ARENA_RADIUS.get();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                for (int dy = -3; dy <= 4; dy++) {
                    cursor.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
                    BlockState state = level.getBlockState(cursor);
                    if (state.getBlock() instanceof HeartFlowerBlock) {
                        if (state.getValue(HeartFlowerBlock.LIT)) {
                            level.setBlock(cursor, state.setValue(HeartFlowerBlock.LIT, false), 3);
                        }
                        if (level.getBlockEntity(cursor) instanceof HeartFlowerBlockEntity be) {
                            be.clearEnergy();
                        }
                    }
                }
            }
        }
    }

    private static void announce(ServerLevel level, BlockPos pos, Component message) {
        double radiusSq = 64.0 * 64.0;
        for (ServerPlayer player : level.getPlayers(p ->
                p.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) < radiusSq)) {
            player.displayClientMessage(message, false);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WorkshopCoreBlockEntity be) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!be.active) {
            if (state.getValue(WorkshopCoreBlock.ACTIVE)) {
                level.setBlock(pos, state.setValue(WorkshopCoreBlock.ACTIVE, false), 3);
            }
            return;
        }
        // Keep the block state in sync when the core was loaded as active.
        if (!state.getValue(WorkshopCoreBlock.ACTIVE)) {
            level.setBlock(pos, state.setValue(WorkshopCoreBlock.ACTIVE, true), 3);
        }
        if (be.particleCooldown > 0) {
            be.particleCooldown--;
        } else {
            be.particleCooldown = 15;
            serverLevel.sendParticles(ParticleTypes.END_ROD,
                    pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 1, 0.2, 0.2, 0.2, 0.01);
        }
        if (++be.checkCooldown < 10) {
            return;
        }
        be.checkCooldown = 0;
        Entity boss = be.bossId == null ? null : serverLevel.getEntity(be.bossId);
        if (boss == null || !boss.isAlive()) {
            be.onBossDefeated(serverLevel);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("Active", active);
        if (bossId != null) {
            tag.putUUID("Boss", bossId);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        active = tag.getBoolean("Active");
        bossId = tag.hasUUID("Boss") ? tag.getUUID("Boss") : null;
    }
}
