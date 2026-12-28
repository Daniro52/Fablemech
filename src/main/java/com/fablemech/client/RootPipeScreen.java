package com.fablemech.client;

import com.fablemech.menu.RootPipeMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Themed Root Pipe control panel: 6 clickable end cards (EXTRACT / INSERT), filter counts and buffer.
 */
public class RootPipeScreen extends AbstractContainerScreen<RootPipeMenu> {
    private static final int CARD_W = 76;
    private static final int CARD_H = 42;
    private static final int CARD_X0 = 12;
    private static final int CARD_Y0 = 32;
    private static final int CARD_DX = 80;
    private static final int CARD_DY = 48;
    private static final String[] DIR_KEYS = {
            "gui.fablemech.dir.down", "gui.fablemech.dir.up", "gui.fablemech.dir.north",
            "gui.fablemech.dir.south", "gui.fablemech.dir.west", "gui.fablemech.dir.east"
    };

    public RootPipeScreen(RootPipeMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 260;
        this.imageHeight = 190;
    }

    private boolean cardHovered(int i, double mouseX, double mouseY) {
        int cx = leftPos + CARD_X0 + (i % 3) * CARD_DX;
        int cy = topPos + CARD_Y0 + (i / 3) * CARD_DY;
        return mouseX >= cx && mouseX < cx + CARD_W && mouseY >= cy && mouseY < cy + CARD_H;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        GuiTheme.panel(g, leftPos, topPos, imageWidth, imageHeight);
        // 6 end cards
        for (int i = 0; i < 6; i++) {
            int cx = leftPos + CARD_X0 + (i % 3) * CARD_DX;
            int cy = topPos + CARD_Y0 + (i / 3) * CARD_DY;
            int mode = menu.getData(3 + i);
            boolean hover = cardHovered(i, mouseX, mouseY) && mode != 2;
            int border = mode == 1 ? GuiTheme.TEAL_DARK : mode == 0 ? GuiTheme.BRASS : 0xFF3C4A50;
            if (hover) {
                border = GuiTheme.TEAL;
            }
            int fill = mode == 1 ? 0xFF1B3A36 : mode == 0 ? 0xFF2A2618 : 0xFF1A2428;
            if (hover) {
                fill = mode == 1 ? 0xFF235048 : 0xFF3A3420;
            }
            g.fill(cx, cy, cx + CARD_W, cy + CARD_H, border);
            g.fill(cx + 1, cy + 1, cx + CARD_W - 1, cy + CARD_H - 1, fill);
            g.fill(cx + 1, cy + 1, cx + CARD_W - 1, cy + 2, 0x33FFFFFF);
            // mode lamp
            int lamp = mode == 1 ? GuiTheme.TEAL : mode == 0 ? GuiTheme.GOLD : 0xFF516068;
            g.fill(cx + CARD_W - 12, cy + 5, cx + CARD_W - 6, cy + 11, GuiTheme.BRASS_DARK);
            g.fill(cx + CARD_W - 11, cy + 6, cx + CARD_W - 7, cy + 10, lamp);
        }
        // buffer row
        int by = topPos + 132;
        g.fill(leftPos + 12, by, leftPos + 248, by + 18, GuiTheme.PANEL_DARK);
        g.fill(leftPos + 12, by, leftPos + 248, by + 1, GuiTheme.LINE);
        g.fill(leftPos + 12, by + 17, leftPos + 248, by + 18, GuiTheme.LINE);
        if (menu.getData(1) >= 0) {
            g.renderItem(new ItemStack(BuiltInRegistries.ITEM.byId(menu.getData(1))), leftPos + 16, by + 1);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        // renderLabels is already translated by (leftPos, topPos): coordinates are panel-relative.
        int x = 0;
        int y = 0;
        g.drawString(font, title, 12, 7, GuiTheme.GOLD, true);
        for (int i = 0; i < 6; i++) {
            int cx = x + CARD_X0 + (i % 3) * CARD_DX + 5;
            int cy = y + CARD_Y0 + (i / 3) * CARD_DY + 3;
            int mode = menu.getData(3 + i);
            g.drawString(font, GuiTheme.tr(DIR_KEYS[i]), cx, cy, GuiTheme.GOLD, false);
            String modeKey = mode == 1 ? "message.fablemech.root_pipe.end_extract"
                    : mode == 0 ? "message.fablemech.root_pipe.end_insert" : "gui.fablemech.root_pipe.no_inventory";
            int modeColor = mode == 1 ? GuiTheme.TEAL : mode == 0 ? GuiTheme.GOLD : GuiTheme.MUTED;
            g.drawString(font, GuiTheme.tr(modeKey), cx, cy + 11, modeColor, false);
            int filterCount = menu.getData(9 + i);
            String filterText = filterCount > 0
                    ? GuiTheme.tr("gui.fablemech.root_pipe.filter_n", filterCount)
                    : "—";
            g.drawString(font, GuiTheme.tr("gui.fablemech.root_pipe.filter_label", filterText),
                    cx, cy + 22, 0xFFB7C7C9, false);
        }
        int by = y + 132;
        if (menu.getData(1) >= 0) {
            ItemStack bufferStack = new ItemStack(BuiltInRegistries.ITEM.byId(menu.getData(1)));
            g.drawString(font, GuiTheme.tr("gui.fablemech.root_pipe.buffer_value",
                            menu.getData(0), bufferStack.getHoverName().getString()),
                    x + 38, by + 5, 0xFFEFE3C2, false);
        } else {
            g.drawString(font, GuiTheme.tr("gui.fablemech.root_pipe.buffer_empty"), x + 16, by + 5, GuiTheme.MUTED, false);
        }
        g.drawString(font, GuiTheme.tr("gui.fablemech.root_pipe.hint1"), x + 14, y + 155, 0xFF9FB3B5, false);
        g.drawString(font, GuiTheme.tr("gui.fablemech.root_pipe.hint2"), x + 14, y + 166, 0xFF9FB3B5, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (int i = 0; i < 6; i++) {
                if (cardHovered(i, mouseX, mouseY)) {
                    if (menu.getData(3 + i) != 2 && minecraft != null && minecraft.gameMode != null) {
                        minecraft.gameMode.handleInventoryButtonClick(menu.containerId, i);
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
