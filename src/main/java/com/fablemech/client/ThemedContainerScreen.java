package com.fablemech.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * Base class for themed Fablemech container screens: brass/teal panel, slot frames, title and
 * player-inventory label; subclasses paint bars in renderContent and texts in renderTexts.
 */
public abstract class ThemedContainerScreen<M extends AbstractContainerMenu> extends AbstractContainerScreen<M> {
    protected int playerInvX = -1;
    protected int playerInvY = -1;

    protected ThemedContainerScreen(M menu, Inventory playerInventory, Component title, int width, int height) {
        super(menu, playerInventory, title);
        this.imageWidth = width;
        this.imageHeight = height;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        GuiTheme.panel(guiGraphics, leftPos, topPos, imageWidth, imageHeight);
        GuiTheme.drawSlotFrames(guiGraphics, menu.slots, leftPos, topPos);
        renderContent(guiGraphics, mouseX, mouseY, partialTick);
    }

    protected abstract void renderContent(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick);

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(this.font, this.title, 12, 7, GuiTheme.GOLD, true);
        if (playerInvX >= 0) {
            guiGraphics.drawString(this.font, Component.translatable("gui.fablemech.player_inventory"),
                    playerInvX, playerInvY, GuiTheme.MUTED, false);
        }
        renderTexts(guiGraphics, mouseX, mouseY);
    }

    protected abstract void renderTexts(GuiGraphics guiGraphics, int mouseX, int mouseY);

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (handleThemedClick(mouseX, mouseY, button)) {
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    protected boolean handleThemedClick(double mouseX, double mouseY, int button) {
        return false;
    }
}
