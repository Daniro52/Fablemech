package com.fablemech.item;

import com.fablemech.world.ChunkBloomData;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Purifying Dust (unlocked by the Tale of the Gray Haze): right-click to eat up to 5 Gray in the
 * current chunk and restore 3 Bloom. Consumed on use.
 */
public class PurifyingDustItem extends Item {
    public static final int GRAY_REMOVED = 5;
    public static final int BLOOM_RESTORED = 3;

    public PurifyingDustItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResultHolder.consume(stack);
        }
        int removed = ChunkBloomData.removeGray(serverLevel, player.blockPosition(), GRAY_REMOVED);
        if (removed <= 0) {
            player.displayClientMessage(Component.translatable("message.fablemech.purifying_dust.no_gray"), true);
            return InteractionResultHolder.consume(stack);
        }
        ChunkBloomData.addBloom(serverLevel, player.blockPosition(), BLOOM_RESTORED);
        serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                player.getX(), player.getY() + 0.6, player.getZ(), 18, 1.6, 0.7, 1.6, 0.02);
        player.displayClientMessage(Component.translatable("message.fablemech.purifying_dust.used",
                ChunkBloomData.getBloom(serverLevel, player.blockPosition()),
                ChunkBloomData.getGray(serverLevel, player.blockPosition())), true);
        if (!player.isCreative()) {
            stack.shrink(1);
        }
        return InteractionResultHolder.consume(stack);
    }
}
