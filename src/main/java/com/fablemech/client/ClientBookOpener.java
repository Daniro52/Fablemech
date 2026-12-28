package com.fablemech.client;

import com.fablemech.network.OpenBookPayload;
import net.minecraft.client.Minecraft;

/**
 * Client-only entry point that opens the Book of Wonders screen.
 */
public final class ClientBookOpener {
    private ClientBookOpener() {
    }

    public static void open(OpenBookPayload payload) {
        ClientBookData.update(payload);
        Minecraft.getInstance().setScreen(new BookOfWondersScreen());
    }
}
