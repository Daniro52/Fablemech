package com.fablemech.client;

import com.fablemech.network.OpenBookPayload;

import java.util.List;
import java.util.Set;

/**
 * Client-side cache of the player's Book of Wonders progress (updated by {@link OpenBookPayload}).
 */
public final class ClientBookData {
    public static Set<String> motifs = Set.of();
    public static Set<String> tales = Set.of();
    public static Set<String> flags = Set.of();
    public static List<String> completedSteps = List.of();

    private ClientBookData() {
    }

    public static void update(OpenBookPayload payload) {
        motifs = payload.motifs();
        tales = payload.tales();
        flags = payload.flags();
        completedSteps = payload.completedSteps();
    }
}
