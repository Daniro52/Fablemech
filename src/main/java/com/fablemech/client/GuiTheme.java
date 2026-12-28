package com.fablemech.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;

/**
 * Shared fairytale GUI theme for all Fablemech interfaces: brass frame, dark teal panels,
 * starwood accent lines, gold/teal energy bars and glowing slot frames. No texture files needed.
 */
public final class GuiTheme {
    public static final int BRASS = 0xFFC38F2F;
    public static final int BRASS_DARK = 0xFF6B4A15;
    public static final int BRASS_LIGHT = 0xFFFFE38A;
    public static final int PANEL = 0xFF152026;
    public static final int PANEL_LIGHT = 0xFF1E2F38;
    public static final int PANEL_DARK = 0xFF0E1619;
    public static final int LINE = 0xFF2F4A52;
    public static final int GOLD = 0xFFFFE38A;
    public static final int TEAL = 0xFF7FF2D0;
    public static final int TEAL_DARK = 0xFF2F947A;
    public static final int TEXT = 0xFFE6EFEA;
    public static final int MUTED = 0xFF9FB3B5;
    public static final int HUM = 0xFFE2B23F;
    public static final int HUM_HI = 0xFFFFE38A;
    public static final int RAD = 0xFF2F947A;
    public static final int RAD_HI = 0xFF7FF2D0;
    public static final int ROSE = 0xFFF2A0C8;
    public static final int BG_DIM = 0xAA000000;

    private GuiTheme() {
    }

    public static String tr(String key, Object... args) {
        return Component.translatable(key, args).getString();
    }

    /**
     * Main fairytale panel: brass frame, dark wood line, deep teal interior, corner rivets and
     * a small teal ornament under the title bar.
     */
    public static void panel(GuiGraphics g, int x, int y, int w, int h) {
        // brass frame
        g.fill(x - 3, y - 3, x + w + 3, y + h + 3, BRASS);
        g.fill(x - 2, y - 2, x + w + 2, y + h + 2, BRASS_LIGHT);
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, BRASS_DARK);
        // main body
        g.fill(x, y, x + w, y + h, PANEL);
        // subtle inner top/bottom accent lines
        g.fill(x + 2, y + 2, x + w - 2, y + 3, PANEL_LIGHT);
        g.fill(x + 2, y + h - 3, x + w - 2, y + h - 2, PANEL_DARK);
        g.fill(x + 2, y + h - 2, x + w - 2, y + h - 1, LINE);
        // title divider line
        g.fill(x + 8, y + 20, x + w - 8, y + 21, LINE);
        // corner rivets
        rivet(g, x + 2, y + 2);
        rivet(g, x + w - 6, y + 2);
        rivet(g, x + 2, y + h - 6);
        rivet(g, x + w - 6, y + h - 6);
        // small diamond ornaments on the divider
        diamond(g, x + w / 2, y + 20, TEAL_DARK);
        diamond(g, x + w / 2, y + 20, TEAL);
    }

    private static void rivet(GuiGraphics g, int x, int y) {
        g.fill(x, y, x + 4, y + 4, BRASS_DARK);
        g.fill(x + 1, y + 1, x + 3, y + 3, BRASS_LIGHT);
    }

    public static void diamond(GuiGraphics g, int cx, int cy, int color) {
        g.fill(cx - 1, cy - 1, cx + 2, cy + 2, color);
        g.fill(cx, cy - 2, cx + 1, cy + 3, color);
        g.fill(cx - 2, cy, cx + 3, cy + 1, color);
    }

    /** Draws a slot inset frame at top-left (x,y) covering 18x18 px. */
    public static void slotFrame(GuiGraphics g, int x, int y) {
        g.fill(x, y, x + 18, y + 18, BRASS_DARK);
        g.fill(x + 1, y + 1, x + 17, y + 17, PANEL_DARK);
        g.fill(x + 2, y + 2, x + 16, y + 16, PANEL_LIGHT);
    }

    public static void drawSlotFrames(GuiGraphics g, Iterable<Slot> slots, int leftPos, int topPos) {
        for (Slot slot : slots) {
            slotFrame(g, leftPos + slot.x - 1, topPos + slot.y - 1);
        }
    }

    /** Horizontal energy / progress bar with inner frame and glossy highlight. */
    public static void bar(GuiGraphics g, int x, int y, int w, int h, float fraction, int fill, int highlight) {
        float f = Math.max(0.0F, Math.min(1.0F, fraction));
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, BRASS_DARK);
        g.fill(x, y, x + w, y + h, PANEL_DARK);
        int fillW = Math.round((w - 2) * f);
        if (fillW > 0) {
            g.fill(x + 1, y + 1, x + 1 + fillW, y + h - 1, fill);
            g.fill(x + 1, y + 1, x + 1 + fillW, y + 2, highlight);
        }
        // subtle segment ticks
        for (int i = 1; i < 4; i++) {
            int tx = x + (w * i) / 4;
            g.fill(tx, y + 1, tx + 1, y + h - 1, 0x33000000);
        }
    }

    public static void barWithLabel(GuiGraphics g, Font font, int x, int y, int w, int h, float fraction,
                                    int fill, int highlight, String label) {
        bar(g, x, y, w, h, fraction, fill, highlight);
        g.drawString(font, label, x + 4, y + (h - 8) / 2, 0xFFFFFFFF, true);
    }

    /** Small brass button; returns true if hovered. */
    public static boolean button(GuiGraphics g, int x, int y, int w, int h, String label, Font font,
                                 boolean hovered, boolean active) {
        int fill = active ? (hovered ? 0xFF355A55 : 0xFF284743) : 0xFF2A2F33;
        int line = active ? (hovered ? TEAL : TEAL_DARK) : 0xFF4A555A;
        g.fill(x, y, x + w, y + h, BRASS_DARK);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, line);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, fill);
        g.fill(x + 2, y + 2, x + w - 2, y + 3, active ? 0xFF4B8D82 : 0xFF3B454A);
        g.drawCenteredString(font, label, x + w / 2, y + (h - 8) / 2, active ? GOLD : MUTED);
        return hovered;
    }

    /** Read-only progress bar drawn with the same frame, without fill interaction. */
    public static void separator(GuiGraphics g, int x, int y, int w) {
        g.fill(x, y, x + w, y + 1, LINE);
    }
}
