package com.fablemech.block;

import com.fablemech.blockentity.StorySpinnerBlockEntity;
import com.fablemech.book.FableBookDef;
import com.fablemech.config.FablemechConfig;
import com.fablemech.progress.FableProgressData;
import com.fablemech.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Story Spinner — weaves motifs into tales (see {@link StorySpinnerBlockEntity}).
 * <p>
 * Right-click with a motif to insert it; right-click with an empty hand to take the finished tale
 * (this records the tale in your Book of Wonders) or to see the status; sneak + right-click with an
 * empty hand to return the inserted motifs.
 */
public class StorySpinnerBlock extends Block implements EntityBlock {
    public StorySpinnerBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new StorySpinnerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return (BlockEntityTicker<T>) (BlockEntityTicker<StorySpinnerBlockEntity>) StorySpinnerBlockEntity::serverTick;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.is(ModTags.Items.MOTIFS) && level.getBlockEntity(pos) instanceof StorySpinnerBlockEntity be) {
            if (be.insertMotif(stack)) {
                if (!level.isClientSide && !player.isCreative()) {
                    stack.shrink(1);
                }
                return ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof StorySpinnerBlockEntity be)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(level instanceof ServerLevel)) {
            return InteractionResult.CONSUME;
        }
        if (player.isShiftKeyDown()) {
            if (be.isWeaving()) {
                player.displayClientMessage(Component.translatable("message.fablemech.story_spinner.busy"), true);
                return InteractionResult.CONSUME;
            }
            List<ItemStack> motifs = be.extractMotifs();
            for (ItemStack motif : motifs) {
                player.getInventory().placeItemBackInInventory(motif);
            }
            if (!motifs.isEmpty()) {
                player.displayClientMessage(Component.translatable("message.fablemech.story_spinner.motifs_returned"), true);
            }
            return InteractionResult.CONSUME;
        }
        // Not sneaking: if a finished tale is waiting, take it and record the discovery.
        if (!be.isWeaving() && !be.getInventory().getStackInSlot(StorySpinnerBlockEntity.OUTPUT_SLOT).isEmpty()) {
            String taleId = taleIdFor(be.getInventory().getStackInSlot(StorySpinnerBlockEntity.OUTPUT_SLOT));
            ItemStack taken = be.takeTale();
            if (!taken.isEmpty()) {
                if (taleId != null && player instanceof ServerPlayer serverPlayer) {
                    FableProgressData.recordTale(serverPlayer, taleId);
                }
                player.getInventory().placeItemBackInInventory(taken);
            }
            return InteractionResult.CONSUME;
        }
        int total = Math.max(1, FablemechConfig.STORY_SPINNER_WEAVE_TICKS.get());
        int percent = be.isWeaving() ? Math.min(100, be.getWeaveProgress() * 100 / total) : 0;
        int motifCount = be.countMotifs();
        Component matchText = Component.translatable(motifCount == 0
                ? "message.fablemech.spinner.no_motifs"
                : be.hasMatchingTale() ? "message.fablemech.spinner.match" : "message.fablemech.spinner.no_match");
        player.displayClientMessage(Component.translatable("message.fablemech.story_spinner_status",
                be.getHumStorage().getHumStored(), be.getHumStorage().getHumCapacity(),
                be.getRadianceStorage().getRadianceStored(), be.getRadianceStorage().getRadianceCapacity(),
                motifCount, matchText, percent), true);
        return InteractionResult.CONSUME;
    }

    @Nullable
    private static String taleIdFor(ItemStack stack) {
        for (FableBookDef.TaleDef tale : FableBookDef.get().tales()) {
            ItemStack sample = FableBookDef.get().stackFor(tale.item());
            if (!sample.isEmpty() && ItemStack.isSameItemSameComponents(stack, sample)) {
                return tale.id();
            }
        }
        return null;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && !player.isCreative()
                && level.getBlockEntity(pos) instanceof StorySpinnerBlockEntity be) {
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
