package com.fablemech.client;

import com.fablemech.menu.StorySpinnerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Themed Story Spinner screen: 3 motif slots, tale output slot, weave progress and energy bars.
 */
public class StorySpinnerScreen extends ThemedContainerScreen<StorySpinnerMenu> {
    public StorySpinnerScreen(StorySpinnerMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, 240, 256);
        this.playerInvX = 39;
        this.playerInvY = 157;
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int x = leftPos;
        int y = topPos;
        int humCap = Math.max(1, menu.getData(1));
        int radCap = Math.max(1, menu.getData(3));
        GuiTheme.bar(g, x + 40, y + 82, 160, 8, menu.getData(4) / 100.0F, 0xFFC38F2F, GuiTheme.GOLD);
        GuiTheme.bar(g, x + 40, y + 100, 160, 11, menu.getData(0) / (float) humCap, GuiTheme.HUM, GuiTheme.HUM_HI);
        GuiTheme.bar(g, x + 40, y + 119, 160, 11, menu.getData(2) / (float) radCap, GuiTheme.RAD, GuiTheme.RAD_HI);
    }

    @Override
    protected void renderTexts(GuiGraphics g, int mouseX, int mouseY) {
        int x = 0;
        int y = 0;
        g.drawString(font, GuiTheme.tr("gui.fablemech.spinner.motifs"), 48, 40, GuiTheme.MUTED, false);
        g.drawString(font, GuiTheme.tr("gui.fablemech.spinner.output"), 154, 40, GuiTheme.MUTED, false);
        g.drawString(font, GuiTheme.tr("gui.fablemech.progress_value", menu.getData(4)),
                x + 44, y + 82, 0xFFFFFFFF, true);
        g.drawString(font, GuiTheme.tr("gui.fablemech.hum_value", menu.getData(0), menu.getData(1)),
                x + 44, y + 102, 0xFFFFFFFF, true);
        g.drawString(font, GuiTheme.tr("gui.fablemech.radiance_value", menu.getData(2), menu.getData(3)),
                x + 44, y + 121, 0xFFFFFFFF, true);
        int state = menu.getData(5);
        String line;
        String line2;
        int color;
        switch (state) {
            case 1 -> { line = GuiTheme.tr("message.fablemech.spinner.no_match"); color = 0xFFE9A0A0; line2 = GuiTheme.tr("gui.fablemech.spinner.hint"); }
            case 2 -> { line = GuiTheme.tr("gui.fablemech.spinner.state_ready"); color = GuiTheme.GOLD;
                line2 = GuiTheme.tr("gui.fablemech.spinner.need_line", menu.getData(7), menu.getData(8)); }
            case 3 -> { line = GuiTheme.tr("gui.fablemech.spinner.weaving"); color = GuiTheme.TEAL; line2 = GuiTheme.tr("gui.fablemech.spinner.hint_wait"); }
            case 4 -> { line = GuiTheme.tr("gui.fablemech.spinner.ready"); color = GuiTheme.TEAL; line2 = GuiTheme.tr("gui.fablemech.spinner.hint_take"); }
            default -> { line = GuiTheme.tr("gui.fablemech.spinner.state_empty"); color = 0xFFB7C7C9; line2 = GuiTheme.tr("gui.fablemech.spinner.hint"); }
        }
        g.drawString(font, line, x + 16, y + 136, color, false);
        g.drawString(font, line2, x + 16, y + 146, GuiTheme.MUTED, false);
    }
}
