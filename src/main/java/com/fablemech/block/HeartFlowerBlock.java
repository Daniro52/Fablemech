package com.fablemech.block;

import com.fablemech.blockentity.HeartFlowerBlockEntity;
import com.fablemech.item.PurifyingDustItem;
import com.fablemech.menu.FableMenus;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Heart Flower (M9) — the arena flower of the Forgotten Workshop.
 * <p>
 * Feeding it 20 Hum or 10 Radiance (through Copper Veins / Glowblooms / Lightvines, or with a
 * charged Living Tool in staff mode) lights it up. Right-clicking with Purifying Dust also cleanses
 * and lights it instantly. While the Gray King is in his armored phase, all required Heart Flowers
 * burning together break his gray armor.
 */
public class HeartFlowerBlock extends Block implements EntityBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final VoxelShape SHAPE = Block.box(2.0, 0.0, 2.0, 14.0, 14.0, 14.0);

    public HeartFlowerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(LIT, false));
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HeartFlowerBlockEntity(pos, state);
    }

    @Nullable
    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return (BlockEntityTicker<T>) (BlockEntityTicker<HeartFlowerBlockEntity>) HeartFlowerBlockEntity::serverTick;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stack.getItem() instanceof PurifyingDustItem) {
            if (!level.isClientSide) {
                if (state.getValue(LIT)) {
                    player.displayClientMessage(Component.translatable("message.fablemech.heart_flower.already_lit"), true);
                } else {
                    setLit(level, pos, true);
                    if (level instanceof ServerLevel serverLevel) {
                        serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                                pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 16, 0.35, 0.35, 0.35, 0.02);
                    }
                    level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.8F, 1.4F);
                    if (!player.isCreative()) {
                        stack.shrink(1);
                    }
                    player.displayClientMessage(Component.translatable("message.fablemech.heart_flower.lit"), true);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.getBlockEntity(pos) instanceof HeartFlowerBlockEntity be) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.fablemech.heart_flower.status",
                        Component.translatable(state.getValue(LIT) ? "message.fablemech.yes" : "message.fablemech.no"),
                        be.getHumStorage().getHumStored(), be.getHumStorage().getHumCapacity(),
                        be.getRadianceStorage().getRadianceStored(), be.getRadianceStorage().getRadianceCapacity()), true);
            }
            return level.isClientSide ? InteractionResult.SUCCESS : InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    /**
     * Sets the lit state of a Heart Flower block. Returns false if the block at pos is not a Heart Flower.
     */
    public static boolean setLit(Level level, BlockPos pos, boolean lit) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof HeartFlowerBlock)) {
            return false;
        }
        if (state.getValue(LIT) != lit) {
            level.setBlock(pos, state.setValue(LIT, lit), 3);
        }
        return true;
    }

    /**
     * The Gray King's gloom: extinguishes the flower, wipes its stored charge and plays ash particles.
     */
    public static void silence(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof HeartFlowerBlock) || !state.getValue(LIT)) {
            return;
        }
        level.setBlock(pos, state.setValue(LIT, false), 3);
        if (level.getBlockEntity(pos) instanceof HeartFlowerBlockEntity be) {
            be.clearEnergy();
        }
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.ASH,
                    pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 10, 0.25, 0.3, 0.25, 0.02);
        }
        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 1.2F);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }
}
