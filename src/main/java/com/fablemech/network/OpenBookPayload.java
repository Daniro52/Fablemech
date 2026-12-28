package com.fablemech.network;

import com.fablemech.Fablemech;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Server -> client snapshot of the player's Book of Wonders progress, sent when the book is opened.
 */
public record OpenBookPayload(Set<String> motifs, Set<String> tales, Set<String> flags,
                              List<String> completedSteps) implements CustomPacketPayload {
    public static final Type<OpenBookPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Fablemech.MOD_ID, "open_book"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenBookPayload> STREAM_CODEC = StreamCodec.of(
            (buf, payload) -> {
                buf.writeCollection(payload.motifs(), (b, s) -> b.writeUtf(s));
                buf.writeCollection(payload.tales(), (b, s) -> b.writeUtf(s));
                buf.writeCollection(payload.flags(), (b, s) -> b.writeUtf(s));
                buf.writeCollection(payload.completedSteps(), (b, s) -> b.writeUtf(s));
            },
            buf -> {
                List<String> motifList = buf.readCollection(ArrayList::new, b -> b.readUtf());
                List<String> taleList = buf.readCollection(ArrayList::new, b -> b.readUtf());
                List<String> flagList = buf.readCollection(ArrayList::new, b -> b.readUtf());
                List<String> stepList = buf.readCollection(ArrayList::new, b -> b.readUtf());
                return new OpenBookPayload(
                        new LinkedHashSet<>(motifList),
                        new LinkedHashSet<>(taleList),
                        new LinkedHashSet<>(flagList),
                        stepList);
            }
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
