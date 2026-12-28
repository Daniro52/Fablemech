package com.fablemech.client;

import com.fablemech.menu.TulipMillMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Themed Tulip Mill screen: tulip slot, Hum/Radiance bars, progress and water/Bloom status.
 */
public class TulipMillScreen extends ThemedContainerScreen<TulipMillMenu> {
    private static final int BAR_X = 60;
    private static final int BAR_W = 144;

    public TulipMillScreen(TulipMillMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, 220, 224);
        this.playerInvX = 29;
        this.playerInvY = 123;
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int x = leftPos + BAR_X;
        int y = topPos;
        int humCap = Math.max(1, menu.getData(1));
        int radCap = Math.max(1, menu.getData(3));
        GuiTheme.bar(g, x, y + 44, BAR_W, 12, menu.getData(0) / (float) humCap, GuiTheme.HUM, GuiTheme.HUM_HI);
        GuiTheme.bar(g, x, y + 66, BAR_W, 12, menu.getData(2) / (float) radCap, GuiTheme.RAD, GuiTheme.RAD_HI);
        GuiTheme.bar(g, x, y + 88, BAR_W, 8, menu.getData(4) / 100.0F, 0xFFC38F2F, GuiTheme.GOLD);
    }

    @Override
    protected void renderTexts(GuiGraphics g, int mouseX, int mouseY) {
        int x = 0;
        int y = 0;
        g.drawString(font, GuiTheme.tr("gui.fablemech.tulip"), 14, 33, GuiTheme.MUTED, false);
        g.drawString(font, GuiTheme.tr("gui.fablemech.hum_value", menu.getData(0), menu.getData(1)),
                x + BAR_X + 4, y + 46, 0xFFFFFFFF, true);
        g.drawString(font, GuiTheme.tr("gui.fablemech.radiance_value", menu.getData(2), menu.getData(3)),
                x + BAR_X + 4, y + 68, 0xFFFFFFFF, true);
        g.drawString(font, GuiTheme.tr("gui.fablemech.progress_value", menu.getData(4)),
                x + BAR_X + 4, y + 88, 0xFFFFFFFF, true);
        String yesNo = GuiTheme.tr(menu.getData(6) == 1 ? "message.fablemech.yes" : "message.fablemech.no");
        g.drawString(font, GuiTheme.tr("gui.fablemech.tulip.line1", yesNo, menu.getData(7), menu.getData(8)),
                x + 16, y + 103, 0xFFEFE3C2, false);
        String flower = GuiTheme.tr(menu.getData(5) == 1 ? "message.fablemech.tulip.fresh"
                : menu.getData(5) == 2 ? "message.fablemech.tulip.wilted" : "message.fablemech.tulip.empty");
        g.drawString(font, GuiTheme.tr("gui.fablemech.tulip.line2", flower, menu.getData(9)),
                x + 16, y + 114, 0xFFB7C7C9, false);
    }
}
