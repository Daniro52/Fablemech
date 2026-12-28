package com.fablemech.network;

import com.fablemech.Fablemech;
import com.fablemech.book.FableBookDef;
import com.fablemech.client.ClientBookOpener;
import com.fablemech.progress.FableProgressData;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.LinkedHashSet;
import java.util.List;

/**
 * Network payloads of Fablemech.
 */
@EventBusSubscriber(modid = Fablemech.MOD_ID)
public final class FablemechNetwork {
    private FablemechNetwork() {
    }

    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(OpenBookPayload.TYPE, OpenBookPayload.STREAM_CODEC, FablemechNetwork::handleOpenBook);
    }

    private static void handleOpenBook(OpenBookPayload payload, IPayloadContext context) {
        if (FMLEnvironment.dist.isClient()) {
            ClientBookOpener.open(payload);
        }
    }

    /**
     * Sends the player's current progress and opens the Book of Wonders screen on their client.
     */
    public static void sendBook(ServerPlayer player) {
        FableProgressData.PlayerProgress progress = FableProgressData.get(player.serverLevel()).getProgress(player.getUUID());
        List<String> completed = FableBookDef.get().completedSteps(progress.motifs, progress.tales, progress.flags);
        PacketDistributor.sendToPlayer(player, new OpenBookPayload(
                new LinkedHashSet<>(progress.motifs),
                new LinkedHashSet<>(progress.tales),
                new LinkedHashSet<>(progress.flags),
                completed));
    }
}
