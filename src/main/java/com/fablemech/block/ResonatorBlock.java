package com.fablemech.block;

import com.fablemech.blockentity.ResonatorBlockEntity;
import com.fablemech.menu.FableMenus;
import com.fablemech.world.ChunkBloomData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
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
 * Resonator вЂ” the fast and dirty Hum-to-Radiance converter (see {@link ResonatorBlockEntity}).
 * Right-click reports Hum, Radiance and the chunk's Bloom/Gray in the action bar.
 */
public class ResonatorBlock extends FacedMachineBlock implements EntityBlock {
    public ResonatorBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ResonatorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return (BlockEntityTicker<T>) (BlockEntityTicker<ResonatorBlockEntity>) ResonatorBlockEntity::serverTick;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof ResonatorBlockEntity be) {
            if (level instanceof ServerLevel serverLevel) {
                player.displayClientMessage(Component.translatable("message.fablemech.resonator_status",
                        be.getHumStorage().getHumStored(), be.getHumStorage().getHumCapacity(),
                        be.getRadianceStorage().getRadianceStored(), be.getRadianceStorage().getRadianceCapacity(),
                        ChunkBloomData.getBloom(serverLevel, pos), ChunkBloomData.getGray(serverLevel, pos)), true);
            }
            return level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }
}
