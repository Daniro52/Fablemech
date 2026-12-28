package com.fablemech.progress;

import com.fablemech.Fablemech;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * Grants gameplay advancements (toasts & hints) when Book of Wonders progress is recorded.
 * Advancement JSONs live in {@code data/fablemech/advancement/*.json} with an "impossible" criterion.
 */
public final class FableAdvancements {
    private FableAdvancements() {
    }

    public static void award(ServerPlayer player, String id) {
        AdvancementHolder holder = player.server.getAdvancements()
                .get(ResourceLocation.fromNamespaceAndPath(Fablemech.MOD_ID, id));
        if (holder != null) {
            player.getAdvancements().award(holder, "impossible");
        }
    }

    public static void onMotif(ServerPlayer player, String motifId) {
        switch (motifId) {
            case "sprout" -> award(player, "sprout");
            case "hum" -> award(player, "hum");
            case "gray" -> award(player, "gray");
            case "wind" -> award(player, "wind");
            case "crown" -> award(player, "gray_king");
            default -> {
            }
        }
    }

    public static void onFlag(ServerPlayer player, String flag) {
        switch (flag) {
            case "book" -> award(player, "root");
            case "garden" -> award(player, "garden");
            case "living_tool" -> award(player, "living_tool");
            case "workshop" -> award(player, "workshop");
            case "gray_king" -> award(player, "gray_king");
            default -> {
            }
        }
    }

    public static void onTale(ServerPlayer player, String taleId) {
        award(player, "weave_tale");
    }

    /**
     * Brings a returning player's advancements in line with progress saved before advancements existed.
     */
    public static void sync(ServerPlayer player, FableProgressData.PlayerProgress progress) {
        for (String motif : progress.motifs) {
            onMotif(player, motif);
        }
        for (String flag : progress.flags) {
            onFlag(player, flag);
        }
        if (!progress.tales.isEmpty()) {
            onTale(player, progress.tales.iterator().next());
        }
    }
}
