package com.fablemech.block;

import com.fablemech.blockentity.WorkshopCoreBlockEntity;
import com.fablemech.menu.FableMenus;
import com.fablemech.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Workshop Core (M9) вЂ” the heart of the Forgotten Workshop arena.
 * <p>
 * Right-click with a Radiance Crystal to awaken the Gray King and reset the arena's Heart Flowers.
 * While the King lives, the core stays active; when he is defeated it calms down and can be fed
 * another Radiance Crystal to fight him again.
 */
public class WorkshopCoreBlock extends FacedMachineBlock implements EntityBlock {
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public WorkshopCoreBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(ACTIVE, false));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WorkshopCoreBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return (BlockEntityTicker<T>) (BlockEntityTicker<WorkshopCoreBlockEntity>) WorkshopCoreBlockEntity::serverTick;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!stack.is(ModItems.RADIANCE_CRYSTAL.get())) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.getBlockEntity(pos) instanceof WorkshopCoreBlockEntity be) {
            if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
                if (be.isActive()) {
                    player.displayClientMessage(Component.translatable("message.fablemech.workshop_core.active"), true);
                } else if (be.activate(level, pos, serverPlayer)) {
                    if (!player.isCreative()) {
                        stack.shrink(1);
                    }
                } else {
                    player.displayClientMessage(Component.translatable("message.fablemech.workshop_core.no_room"), true);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof WorkshopCoreBlockEntity be) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable(be.isActive()
                        ? "message.fablemech.workshop_core.active"
                        : "message.fablemech.workshop_core.asleep"), false);
            }
            return level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ACTIVE);
    }
}
