package com.fablemech.block;

import com.fablemech.blockentity.GardenAutomatonBlockEntity;
import com.fablemech.progress.FableProgressData;
import com.fablemech.world.ChunkBloomData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Garden Automaton — harvests and replants mature flowers/crops around itself for Hum
 * (see {@link GardenAutomatonBlockEntity}). Right-click with an empty hand shows its status.
 */
public class GardenAutomatonBlock extends Block implements EntityBlock {
    public GardenAutomatonBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GardenAutomatonBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return (BlockEntityTicker<T>) (BlockEntityTicker<GardenAutomatonBlockEntity>) GardenAutomatonBlockEntity::serverTick;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof GardenAutomatonBlockEntity be) {
            if (level instanceof ServerLevel serverLevel) {
                player.displayClientMessage(Component.translatable("message.fablemech.garden_automaton_status",
                        be.getHumStorage().getHumStored(), be.getHumStorage().getHumCapacity(),
                        ChunkBloomData.getBloom(serverLevel, pos), ChunkBloomData.getGray(serverLevel, pos)), true);
            }
            return level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide && placer instanceof ServerPlayer serverPlayer) {
            FableProgressData.grantFlag(serverPlayer, "garden");
        }
    }

    /**
     * When broken by a player in survival, drop the stored harvest/seeds back into the world.
     */
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && !player.isCreative()
                && level.getBlockEntity(pos) instanceof GardenAutomatonBlockEntity be) {
            for (int slot = 0; slot < be.getInventory().getSlots(); slot++) {
                ItemStack stack = be.getInventory().getStackInSlot(slot);
                if (!stack.isEmpty()) {
                    Block.popResource(level, pos, stack.copy());
                    be.getInventory().setStackInSlot(slot, ItemStack.EMPTY);
                }
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}
