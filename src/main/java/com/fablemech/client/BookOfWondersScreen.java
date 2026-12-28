package com.fablemech.client;

import com.fablemech.book.FableBookDef;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

/**
 * The Book of Wonders UI: three tabs (Path of the Gardener / Motifs and Tales / Garden and Machines),
 * rendered with plain shapes and text, with mouse-wheel scrolling. No textures needed.
 */
public class BookOfWondersScreen extends Screen {
    private static final int PANEL_W = 380;
    private static final int PANEL_H = 232;
    private static final int LINE_H = 10;
    private static final String[] TAB_KEYS = {
            "book.fablemech.tab.path", "book.fablemech.tab.motifs", "book.fablemech.tab.codex"
    };

    private int left;
    private int top;
    private int tab;
    private int scroll;
    private int maxScroll;

    public BookOfWondersScreen() {
        super(Component.translatable("book.fablemech.title"));
    }

    @Override
    protected void init() {
        this.left = (this.width - PANEL_W) / 2;
        this.top = (this.height - PANEL_H) / 2;
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fill(0, 0, this.width, this.height, 0x99000000);
        // brass frame + dark panel
        guiGraphics.fill(left - 3, top - 3, left + PANEL_W + 3, top + PANEL_H + 3, 0xFFC38F2F);
        guiGraphics.fill(left - 1, top - 1, left + PANEL_W + 1, top + PANEL_H + 1, 0xFF6B4A15);
        guiGraphics.fill(left, top, left + PANEL_W, top + PANEL_H, 0xFF152026);
        guiGraphics.fill(left + 6, top + 36, left + PANEL_W - 6, top + PANEL_H - 20, 0xFF1E2F38);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        Font font = this.font;

        // Title
        guiGraphics.drawCenteredString(font, Component.translatable("book.fablemech.title").getString(),
                left + PANEL_W / 2, top + 7, 0xFFFFE38A);

        // Tabs
        int tabW = (PANEL_W - 12) / 3;
        for (int i = 0; i < 3; i++) {
            int tx = left + 6 + i * tabW;
            int ty = top + 19;
            boolean active = i == tab;
            guiGraphics.fill(tx, ty, tx + tabW - 2, ty + 14, active ? 0xFF3F6B63 : 0xFF24343C);
            if (active) {
                guiGraphics.fill(tx, ty + 14, tx + tabW - 2, ty + 16, 0xFF7FF2D0);
            }
            guiGraphics.drawCenteredString(font, Component.translatable(TAB_KEYS[i]).getString(),
                    tx + (tabW - 2) / 2, ty + 3, active ? 0xFFFFF3B8 : 0xFFB8C7C9);
        }

        // Content
        List<FormattedCharSequence> lines = buildLines();
        int contentTop = top + 40;
        int contentBottom = top + PANEL_H - 20;
        int visible = Math.max(1, (contentBottom - contentTop) / LINE_H);
        maxScroll = Math.max(0, lines.size() - visible);
        if (scroll > maxScroll) {
            scroll = maxScroll;
        }
        int y = contentTop;
        for (int i = 0; i < visible && scroll + i < lines.size(); i++) {
            guiGraphics.drawString(font, lines.get(scroll + i), left + 10, y, 0xFFE6EFEA);
            y += LINE_H;
        }

        // Footer
        guiGraphics.drawString(font, Component.translatable("book.fablemech.close_hint").getString(),
                left + 8, top + PANEL_H - 13, 0xFF9FB3B5);
        if (maxScroll > 0) {
            String hint = Component.translatable("book.fablemech.scroll_hint", scroll + 1, maxScroll + 1).getString();
            guiGraphics.drawString(font, hint, left + PANEL_W - 8 - font.width(hint), top + PANEL_H - 13, 0xFF9FB3B5);
        }
    }

    private List<FormattedCharSequence> buildLines() {
        List<FormattedCharSequence> lines = new ArrayList<>();
        switch (tab) {
            case 0 -> buildPath(lines);
            case 1 -> buildMotifsAndTales(lines);
            default -> buildCodex(lines);
        }
        return lines;
    }

    private void addWrapped(List<FormattedCharSequence> out, Component text) {
        out.addAll(font.split(text, PANEL_W - 28));
    }

    private void blank(List<FormattedCharSequence> out) {
        out.add(FormattedCharSequence.EMPTY);
    }

    // ---- Tab 0: Path of the Gardener (quest book) ----
    private void buildPath(List<FormattedCharSequence> out) {
        List<FableBookDef.Step> steps = FableBookDef.get().steps();
        if (steps.isEmpty()) {
            addWrapped(out, Component.translatable("book.fablemech.empty"));
            return;
        }
        int shownHints = 0;
        for (FableBookDef.Step step : steps) {
            boolean done = ClientBookData.completedSteps.contains(step.id());
            addWrapped(out, Component.literal(done ? "[x] " : "[ ] ")
                    .append(Component.translatable(step.titleKey())));
            if (!done && shownHints < 3) {
                addWrapped(out, Component.literal("    ").append(Component.translatable(step.hintKey())));
                shownHints++;
            }
            blank(out);
        }
    }

    // ---- Tab 1: Motifs and Tales ----
    private void buildMotifsAndTales(List<FormattedCharSequence> out) {
        FableBookDef def = FableBookDef.get();
        addWrapped(out, Component.translatable("book.fablemech.motifs.header"));
        for (FableBookDef.MotifDef motif : def.motifs()) {
            if (ClientBookData.motifs.contains(motif.id())) {
                addWrapped(out, Component.literal("[x] ").append(Component.translatable(motif.titleKey())));
                addWrapped(out, Component.literal("    ").append(Component.translatable(motif.textKey())));
            } else {
                addWrapped(out, Component.literal("[ ] ??? — ").append(Component.translatable(motif.hintKey())));
            }
        }
        blank(out);
        addWrapped(out, Component.translatable("book.fablemech.tales.header"));
        for (FableBookDef.TaleDef tale : def.tales()) {
            if (ClientBookData.tales.contains(tale.id())) {
                addWrapped(out, Component.literal("[x] ").append(Component.translatable(tale.titleKey())));
                addWrapped(out, Component.literal("    ").append(Component.translatable(tale.textKey())));
            } else {
                addWrapped(out, Component.literal("[ ] ??? — ").append(Component.translatable(tale.hintKey())));
            }
        }
        blank(out);
        addWrapped(out, Component.translatable("book.fablemech.tales.help"));
    }

    // ---- Tab 2: Garden and Machines (codex) ----
    private void buildCodex(List<FormattedCharSequence> out) {
        FableBookDef def = FableBookDef.get();
        for (FableBookDef.CodexEntry entry : def.codex()) {
            if (def.codexUnlocked(entry, ClientBookData.motifs, ClientBookData.tales, ClientBookData.flags)) {
                addWrapped(out, Component.literal("• ").append(Component.translatable(entry.titleKey())));
                addWrapped(out, Component.literal("    ").append(Component.translatable(entry.textKey())));
            } else {
                addWrapped(out, Component.literal("• ??? — ").append(Component.translatable(entry.hintKey())));
            }
            blank(out);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int tabW = (PANEL_W - 12) / 3;
            int ty = top + 19;
            if (mouseY >= ty && mouseY <= ty + 16) {
                for (int i = 0; i < 3; i++) {
                    int tx = left + 6 + i * tabW;
                    if (mouseX >= tx && mouseX < tx + tabW - 2) {
                        tab = i;
                        scroll = 0;
                        return true;
                    }
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY != 0) {
            scroll = Math.max(0, Math.min(maxScroll, scroll - (int) Math.signum(scrollY) * 2));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
