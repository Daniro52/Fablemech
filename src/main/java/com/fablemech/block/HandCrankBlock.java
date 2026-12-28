package com.fablemech.block;

import com.fablemech.config.FablemechConfig;
import com.fablemech.energy.HumEnergy;
import com.fablemech.energy.IHumStorage;
import com.fablemech.progress.FableProgressData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Hand Crank: the first source of Hum.
 * <p>
 * Right-click to push {@code handCrankHumPerUse} Hum (20 by default) into an adjacent Hum storage:
 * a Flywheel or a Copper Vein (which then carries the Hum further). Tries the clicked side first,
 * then the other sides of the block.
 * <p>
 * The Hand Crank itself stores no Hum вЂ” the action bar reports how much Hum went into the receiver.
 */
public class HandCrankBlock extends FacedMachineBlock {
    public HandCrankBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        IHumStorage target = findTarget(level, pos, hitResult.getDirection());
        if (target == null) {
            player.displayClientMessage(Component.translatable("message.fablemech.hand_crank.no_target"), true);
            return InteractionResult.PASS;
        }
        int amount = FablemechConfig.HAND_CRANK_HUM_PER_USE.get();
        int accepted = target.receiveHum(amount, false);
        if (accepted <= 0) {
            player.displayClientMessage(Component.translatable("message.fablemech.hand_crank.full",
                    target.getHumStored(), target.getHumCapacity()), true);
            return InteractionResult.PASS;
        }
        player.displayClientMessage(Component.translatable("message.fablemech.hand_crank.transferred",
                accepted, target.getHumStored(), target.getHumCapacity()), true);
        if (player instanceof ServerPlayer serverPlayer) {
            FableProgressData.grantMotif(serverPlayer, "hum");
        }
        level.playSound(null, pos, SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.6F, 1.1F);
        player.swing(InteractionHand.MAIN_HAND, true);
        return InteractionResult.CONSUME;
    }

    @Nullable
    private static IHumStorage findTarget(Level level, BlockPos pos, Direction preferred) {
        IHumStorage first = findOnSide(level, pos, preferred);
        if (first != null) {
            return first;
        }
        for (Direction dir : Direction.values()) {
            if (dir == preferred) {
                continue;
            }
            IHumStorage storage = findOnSide(level, pos, dir);
            if (storage != null) {
                return storage;
            }
        }
        return null;
    }

    @Nullable
    private static IHumStorage findOnSide(Level level, BlockPos pos, Direction dir) {
        IHumStorage storage = HumEnergy.getStorage(level, pos.relative(dir), dir.getOpposite());
        if (storage == null || !storage.canReceiveHum()) {
            return null;
        }
        return storage;
    }
}
