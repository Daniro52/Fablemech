package com.fablemech.progress;

import com.fablemech.Fablemech;
import com.fablemech.registry.ModBlocks;
import com.fablemech.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Watches players for "first discoveries" and grants motifs / flags for the Book of Wonders.
 * <p>
 * Inventory is checked once per second (simplest reliable check for items obtained in any way);
 * placing machines is checked immediately via {@link BlockEvent.EntityPlaceEvent} so that placing
 * an item right after crafting is never missed.
 */
@EventBusSubscriber(modid = Fablemech.MOD_ID)
public final class FableProgressEvents {
    private FableProgressEvents() {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.tickCount % 20 != 0) {
            return;
        }
        checkInventory(player);
    }

    private static void checkInventory(ServerPlayer player) {
        boolean sprout = false;
        boolean hum = false;
        boolean gray = false;
        boolean wind = false;
        boolean garden = false;
        boolean livingTool = false;
        boolean workshop = false;
        boolean book = false;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            Item item = stack.getItem();
            if (item == ModItems.GLOWBLOOM_SEEDS.get() || item == ModItems.GLOWBLOOM_PETALS.get()) {
                sprout = true;
            }
            if (item == ModItems.HAND_CRANK_ITEM.get() || item == ModItems.WINDMILL_ITEM.get()
                    || item == ModItems.FLYWHEEL_ITEM.get() || item == ModItems.COPPER_VEIN_ITEM.get()) {
                hum = true;
            }
            if (item == ModItems.ASH_LILY_SEEDS.get()) {
                gray = true;
            }
            if (item == ModItems.TULIP_MILL_ITEM.get() || item == ModItems.TURBINE_TULIP.get()) {
                wind = true;
            }
            if (item == ModItems.GARDEN_AUTOMATON_ITEM.get()) {
                garden = true;
            }
            if (item == ModItems.LIVING_TOOL.get()) {
                livingTool = true;
            }
            if (item == ModItems.WORKSHOP_CORE_ITEM.get() || item == ModItems.HEART_FLOWER_ITEM.get()) {
                workshop = true;
            }
            if (item == ModItems.BOOK_OF_WONDERS.get()) {
                book = true;
            }
        }
        if (sprout) {
            FableProgressData.grantMotif(player, "sprout");
        }
        if (hum) {
            FableProgressData.grantMotif(player, "hum");
        }
        if (gray) {
            FableProgressData.grantMotif(player, "gray");
        }
        if (wind) {
            FableProgressData.grantMotif(player, "wind");
        }
        if (garden) {
            FableProgressData.grantFlag(player, "garden");
        }
        if (livingTool) {
            FableProgressData.grantFlag(player, "living_tool");
        }
        if (workshop) {
            FableProgressData.grantFlag(player, "workshop");
        }
        if (book) {
            FableProgressData.grantFlag(player, "book");
        }
    }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        var block = event.getPlacedBlock().getBlock();
        if (block == ModBlocks.GLOWBLOOM.get()) {
            FableProgressData.grantMotif(player, "sprout");
        } else if (block == ModBlocks.HAND_CRANK.get() || block == ModBlocks.WINDMILL.get()
                || block == ModBlocks.FLYWHEEL.get() || block == ModBlocks.COPPER_VEIN.get()) {
            FableProgressData.grantMotif(player, "hum");
        } else if (block == ModBlocks.ASH_LILY.get() || block == ModBlocks.CHIMEBELL.get()) {
            FableProgressData.grantMotif(player, "gray");
        } else if (block == ModBlocks.TULIP_MILL.get() || block == ModBlocks.TURBINE_TULIP.get()) {
            FableProgressData.grantMotif(player, "wind");
        } else if (block == ModBlocks.GARDEN_AUTOMATON.get()) {
            FableProgressData.grantFlag(player, "garden");
        }
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            // Re-check inventory on login (in case the player is already carrying proof items).
            checkInventory(player);
            // Also sync advancements with progress saved by older versions of the mod.
            FableProgressData data = FableProgressData.get(player.serverLevel());
            FableAdvancements.sync(player, data.getProgress(player.getUUID()));
        }
    }
}
