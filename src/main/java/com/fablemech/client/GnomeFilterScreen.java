package com.fablemech.client;

import com.fablemech.menu.GnomeFilterMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

/**
 * Plain-painted screen for the Gnome Filter (no texture needed): 3x3 filter slots + player inventory.
 */
public class GnomeFilterScreen extends AbstractContainerScreen<GnomeFilterMenu> {
    public GnomeFilterScreen(GnomeFilterMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = 73;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        // brass frame + dark panel
        guiGraphics.fill(x - 3, y - 3, x + imageWidth + 3, y + imageHeight + 3, 0xFFC38F2F);
        guiGraphics.fill(x - 1, y - 1, x + imageWidth + 1, y + imageHeight + 1, 0xFF6B4A15);
        guiGraphics.fill(x, y, x + imageWidth, y + imageHeight, 0xFF152026);
        guiGraphics.fill(x + 4, y + 4, x + imageWidth - 4, y + imageHeight - 4, 0xFF1E2F38);
        // slots
        for (Slot slot : this.menu.slots) {
            int sx = x + slot.x - 1;
            int sy = y + slot.y - 1;
            guiGraphics.fill(sx, sy, sx + 18, sy + 18, 0xFF0E1619);
            guiGraphics.fill(sx + 1, sy + 1, sx + 17, sy + 17, slot.index < 9 ? 0xFF243940 : 0xFF2A3A40);
            guiGraphics.fill(sx + 2, sy + 2, sx + 16, sy + 16, slot.index < 9 ? 0xFF16262B : 0xFF1F2B2F);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(this.font, this.title, 8, 6, 0xFFFFE38A, false);
        guiGraphics.drawString(this.font, this.playerInventoryTitle, 8, this.inventoryLabelY, 0xFFB8C7C9, false);
    }
}
