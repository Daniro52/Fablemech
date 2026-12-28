package com.fablemech.block;

import com.fablemech.blockentity.GlimmerPodBlockEntity;
import com.fablemech.energy.RadianceEnergy;
import com.fablemech.menu.FableMenus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Glimmer Pod — a glowing mushroom that stores up to 2000 Radiance.
 * Right-click to see the stored Radiance in the action bar.
 */
public class GlimmerPodBlock extends Block implements EntityBlock {
    public GlimmerPodBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GlimmerPodBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof GlimmerPodBlockEntity) {
            if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
                FableMenus.openInfo(serverPlayer, pos);
            }
            return level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }
}
