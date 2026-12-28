package com.fablemech.menu;

import com.fablemech.blockentity.GardenAutomatonBlockEntity;
import com.fablemech.blockentity.RootPipeBlockEntity;
import com.fablemech.blockentity.StorySpinnerBlockEntity;
import com.fablemech.blockentity.TulipMillBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.level.block.Block;

/**
 * Server-side helpers that open Fablemech menus with extra data (block position / info kind).
 */
public final class FableMenus {
    private FableMenus() {
    }

    public static void openTulipMill(ServerPlayer player, BlockPos pos) {
        if (!(player.level().getBlockEntity(pos) instanceof TulipMillBlockEntity)) {
            return;
        }
        player.openMenu(new SimpleMenuProvider(
                (id, inv, p) -> new TulipMillMenu(id, inv, pos),
                Component.translatable("block.fablemech.tulip_mill")),
                buf -> buf.writeBlockPos(pos));
    }

    public static void openGardenAutomaton(ServerPlayer player, BlockPos pos) {
        if (!(player.level().getBlockEntity(pos) instanceof GardenAutomatonBlockEntity)) {
            return;
        }
        player.openMenu(new SimpleMenuProvider(
                (id, inv, p) -> new GardenAutomatonMenu(id, inv, pos),
                Component.translatable("block.fablemech.garden_automaton")),
                buf -> buf.writeBlockPos(pos));
    }

    public static void openStorySpinner(ServerPlayer player, BlockPos pos) {
        if (!(player.level().getBlockEntity(pos) instanceof StorySpinnerBlockEntity)) {
            return;
        }
        player.openMenu(new SimpleMenuProvider(
                (id, inv, p) -> new StorySpinnerMenu(id, inv, pos),
                Component.translatable("block.fablemech.story_spinner")),
                buf -> buf.writeBlockPos(pos));
    }

    public static void openRootPipe(ServerPlayer player, BlockPos pos) {
        if (!(player.level().getBlockEntity(pos) instanceof RootPipeBlockEntity)) {
            return;
        }
        player.openMenu(new SimpleMenuProvider(
                (id, inv, p) -> new RootPipeMenu(id, inv, pos),
                Component.translatable("block.fablemech.root_pipe")),
                buf -> buf.writeBlockPos(pos));
    }

    /** Opens the read-only themed status panel for an energy / info block. */
    public static void openInfo(ServerPlayer player, BlockPos pos) {
        Block block = player.level().getBlockState(pos).getBlock();
        int blockId = BuiltInRegistries.BLOCK.getId(block);
        player.openMenu(new SimpleMenuProvider(
                (id, inv, p) -> new MachineInfoMenu(id, inv, pos),
                block.getName()),
                buf -> {
                    buf.writeBlockPos(pos);
                    buf.writeVarInt(blockId);
                });
    }
}
