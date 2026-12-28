package com.fablemech.client;

import com.fablemech.block.CopperVeinBlock;
import com.fablemech.block.FireflyLanternBlock;
import com.fablemech.block.HeartFlowerBlock;
import com.fablemech.menu.MachineInfoMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * Universal themed status panel for Fablemech energy machines and conduits (no slots).
 */
public class MachineInfoScreen extends AbstractContainerScreen<MachineInfoMenu> {
    private static final int BAR_X = 54;
    private static final int BAR_W = 152;

    public MachineInfoScreen(MachineInfoMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 220;
        this.imageHeight = 146;
    }

    private Block block() {
        Block b = menu.getBlock();
        return b == null ? Blocks.AIR : b;
    }

    private boolean isResonatorLike() {
        return block() instanceof com.fablemech.block.ResonatorBlock;
    }

    private boolean isHeartFlower() {
        return block() instanceof HeartFlowerBlock;
    }

    private boolean hasHumBar() {
        Block b = block();
        return b instanceof com.fablemech.block.WindmillBlock || b instanceof com.fablemech.block.FlywheelBlock
                || b instanceof CopperVeinBlock || isResonatorLike() || isHeartFlower();
    }

    private boolean hasRadBar() {
        Block b = block();
        return isResonatorLike() || isHeartFlower() || b instanceof com.fablemech.block.GlimmerPodBlock
                || b instanceof FireflyLanternBlock || b instanceof com.fablemech.block.LightvineBlock;
    }

    private boolean hasProgress() {
        return isResonatorLike();
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        GuiTheme.panel(g, leftPos, topPos, imageWidth, imageHeight);
        // block icon in a small brass-framed inset
        int ix = leftPos + 13;
        int iy = topPos + 35;
        g.fill(ix - 2, iy - 2, ix + 18, iy + 18, GuiTheme.BRASS_DARK);
        g.fill(ix - 1, iy - 1, ix + 17, iy + 17, GuiTheme.PANEL_DARK);
        g.renderItem(new ItemStack(block()), ix, iy);

        int x = leftPos + BAR_X;
        int y = topPos;
        boolean twoBars = hasHumBar() && hasRadBar();
        int firstBarY = 34;
        if (hasHumBar()) {
            int stored = menu.getData(0);
            int cap = isHeartFlower() ? Math.max(1, menu.getData(1)) : Math.max(1, menu.getData(1));
            float frac = Math.min(1.0F, stored / (float) cap);
            GuiTheme.bar(g, x, y + firstBarY, BAR_W, 11, frac,
                    isHeartFlower() ? GuiTheme.HUM : GuiTheme.HUM, GuiTheme.HUM_HI);
        }
        if (hasRadBar()) {
            int yRad = hasHumBar() ? firstBarY + 22 : firstBarY;
            int stored = menu.getData(2);
            int cap = Math.max(1, menu.getData(3));
            float frac = Math.min(1.0F, stored / (float) cap);
            GuiTheme.bar(g, x, y + yRad, BAR_W, 11, frac, GuiTheme.RAD, GuiTheme.RAD_HI);
        }
        if (hasProgress()) {
            GuiTheme.bar(g, x, y + 78, BAR_W, 7, menu.getData(4) / 100.0F, 0xFFC38F2F, GuiTheme.GOLD);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        // renderLabels is already translated by (leftPos, topPos): coordinates are panel-relative.
        int x = 0;
        int y = 0;
        g.drawString(font, title, 12, 7, GuiTheme.GOLD, true);
        boolean twoBars = hasHumBar() && hasRadBar();
        if (hasHumBar()) {
            String text = isHeartFlower()
                    ? GuiTheme.tr("gui.fablemech.hum_value", menu.getData(0), menu.getData(1))
                    : GuiTheme.tr("gui.fablemech.hum_value", menu.getData(0), menu.getData(1));
            g.drawString(font, text, x + BAR_X + 4, y + 36, 0xFFFFFFFF, true);
        }
        if (hasRadBar()) {
            int yRad = hasHumBar() ? 34 + 22 : 34;
            g.drawString(font, GuiTheme.tr("gui.fablemech.radiance_value", menu.getData(2), menu.getData(3)),
                    x + BAR_X + 4, y + yRad + 2, 0xFFFFFFFF, true);
        }
        if (hasProgress()) {
            g.drawString(font, GuiTheme.tr("gui.fablemech.progress_value", menu.getData(4)),
                    x + BAR_X + 4, y + 78, 0xFFFFFFFF, true);
        }
        int lineY = hasProgress() ? 92 : (hasHumBar() && hasRadBar() ? 76 : (hasHumBar() || hasRadBar() ? 56 : 38));
        Block b = block();
        if (b instanceof com.fablemech.block.WindmillBlock) {
            String sky = menu.getData(5) == 1 ? "да" : "нет";
            g.drawString(font, GuiTheme.tr("gui.fablemech.windmill.sky", sky), x + 18, y + lineY, 0xFFEFE3C2, false);
            g.drawString(font, GuiTheme.tr("gui.fablemech.windmill.rate", menu.getData(7)), x + 18, y + lineY + 11, 0xFFB7C7C9, false);
        } else if (b instanceof com.fablemech.block.FlywheelBlock) {
            g.drawString(font, GuiTheme.tr("gui.fablemech.flywheel.max", menu.getData(7)), x + 18, y + lineY, 0xFFEFE3C2, false);
        } else if (b instanceof CopperVeinBlock) {
            g.drawString(font, GuiTheme.tr("gui.fablemech.vein.connections", menu.getData(7)), x + 18, y + lineY, 0xFFEFE3C2, false);
            g.drawString(font, GuiTheme.tr("gui.fablemech.vein.rate", menu.getData(8)), x + 18, y + lineY + 11, 0xFFB7C7C9, false);
        } else if (isResonatorLike()) {
            g.drawString(font, GuiTheme.tr("gui.fablemech.resonator.status", menu.getData(7), menu.getData(8)),
                    x + 18, y + lineY, 0xFFEFE3C2, false);
            if (menu.getData(9) == 1) {
                g.drawString(font, GuiTheme.tr("gui.fablemech.resonator.withered"), x + 18, y + lineY + 11, 0xFFE9A0A0, false);
            } else {
                g.drawString(font, GuiTheme.tr("gui.fablemech.resonator.recipe"), x + 18, y + lineY + 11, 0xFFB7C7C9, false);
            }
        } else if (b instanceof com.fablemech.block.GlimmerPodBlock) {
            g.drawString(font, GuiTheme.tr("gui.fablemech.glimmer.capacity", menu.getData(3)), x + 18, y + lineY, 0xFFEFE3C2, false);
        } else if (b instanceof FireflyLanternBlock) {
            String lit = menu.getData(5) == 1 ? "да" : "нет";
            g.drawString(font, GuiTheme.tr("gui.fablemech.lantern.lit", lit), x + 18, y + lineY, 0xFFEFE3C2, false);
            g.drawString(font, GuiTheme.tr("gui.fablemech.lantern.hint"), x + 18, y + lineY + 11, 0xFFB7C7C9, false);
        } else if (isHeartFlower()) {
            String lit = menu.getData(5) == 1 ? "да" : "нет";
            g.drawString(font, GuiTheme.tr("gui.fablemech.heart.status", lit), x + 18, y + lineY, 0xFFEFE3C2, false);
            g.drawString(font, GuiTheme.tr("gui.fablemech.heart.hint", menu.getData(7), menu.getData(8)),
                    x + 18, y + lineY + 11, 0xFFB7C7C9, false);
        } else if (b instanceof com.fablemech.block.LightvineBlock) {
            g.drawString(font, GuiTheme.tr("gui.fablemech.lightvine.links", menu.getData(7), menu.getData(8)),
                    x + 18, y + lineY, 0xFFEFE3C2, false);
            g.drawString(font, GuiTheme.tr("gui.fablemech.lightvine.hint1"), x + 18, y + lineY + 11, 0xFFB7C7C9, false);
            g.drawString(font, GuiTheme.tr("gui.fablemech.lightvine.hint2"), x + 18, y + lineY + 22, 0xFFB7C7C9, false);
        } else if (b instanceof com.fablemech.block.WorkshopCoreBlock) {
            g.drawString(font, GuiTheme.tr("gui.fablemech.workshop.status",
                    menu.getData(5) == 1 ? GuiTheme.tr("gui.fablemech.workshop.active") : GuiTheme.tr("gui.fablemech.workshop.inactive")),
                    x + 18, y + lineY, menu.getData(5) == 1 ? GuiTheme.GOLD : 0xFFEFE3C2, false);
            g.drawString(font, GuiTheme.tr("gui.fablemech.workshop.hint"), x + 18, y + lineY + 11, 0xFFB7C7C9, false);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
    }
}
