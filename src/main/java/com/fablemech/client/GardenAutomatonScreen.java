package com.fablemech.client;

import com.fablemech.menu.GardenAutomatonMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * Themed Garden Automaton screen: harvest buffer grid, Hum bar and a clickable replant toggle.
 */
public class GardenAutomatonScreen extends ThemedContainerScreen<GardenAutomatonMenu> {
    private static final int BAR_X = 56;
    private static final int BAR_W = 148;
    private static final int BUTTON_Y = 54;
    private static final int BUTTON_H = 16;

    public GardenAutomatonScreen(GardenAutomatonMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, 220, 260);
        this.playerInvX = 29;
        this.playerInvY = 161;
    }

    @Override
    protected void renderContent(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int x = leftPos;
        int y = topPos;
        int humCap = Math.max(1, menu.getData(1));
        GuiTheme.bar(g, x + BAR_X, y + 36, BAR_W, 12, menu.getData(0) / (float) humCap, GuiTheme.HUM, GuiTheme.HUM_HI);
        boolean hovered = isHovering(BAR_X, BUTTON_Y, BAR_W, BUTTON_H, mouseX, mouseY);
        boolean enabled = menu.getData(2) == 1;
        GuiTheme.button(g, x + BAR_X, y + BUTTON_Y, BAR_W, BUTTON_H, "", font, hovered, true);
        // small toggle lamp
        g.fill(x + BAR_X + 8, y + BUTTON_Y + 5, x + BAR_X + 14, y + BUTTON_Y + 11, GuiTheme.BRASS_DARK);
        g.fill(x + BAR_X + 9, y + BUTTON_Y + 6, x + BAR_X + 13, y + BUTTON_Y + 10,
                enabled ? GuiTheme.TEAL : 0xFF4A555A);
    }

    @Override
    protected void renderTexts(GuiGraphics g, int mouseX, int mouseY) {
        int x = 0;
        int y = 0;
        g.drawString(font, GuiTheme.tr("gui.fablemech.hum_value", menu.getData(0), menu.getData(1)),
                x + BAR_X + 4, y + 38, 0xFFFFFFFF, true);
        String replant = GuiTheme.tr(menu.getData(2) == 1 ? "gui.fablemech.replant.on" : "gui.fablemech.replant.off");
        g.drawString(font, GuiTheme.tr("gui.fablemech.replant_button", replant),
                x + BAR_X + 44, y + BUTTON_Y + 4, GuiTheme.GOLD, false);
        g.drawCenteredString(font, GuiTheme.tr("gui.fablemech.automaton.buffer"), x + 110, y + 72, GuiTheme.MUTED);
        g.drawString(font, GuiTheme.tr("gui.fablemech.automaton.line1", menu.getData(3), menu.getData(4)),
                x + 16, y + 141, 0xFFEFE3C2, false);
        g.drawString(font, GuiTheme.tr("gui.fablemech.automaton.line2", menu.getData(5)),
                x + 16, y + 151, 0xFFB7C7C9, false);
    }

    @Override
    protected boolean handleThemedClick(double mouseX, double mouseY, int button) {
        if (button == 0 && isHovering(BAR_X, BUTTON_Y, BAR_W, BUTTON_H, mouseX, mouseY)) {
            if (minecraft != null && minecraft.gameMode != null) {
                minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0);
            }
            return true;
        }
        return false;
    }
}
