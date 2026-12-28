package com.fablemech.client;

import com.fablemech.book.FableBookDef;
import com.fablemech.registry.ModItems;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * The Book of Wonders — Thaumonomicon-inspired fairytale grimoire:
 * an ornate starwood-and-brass cover, bookmark category tabs with icons on the left edge,
 * a parchment left page with a clickable index and a parchment right page with the selected
 * entry (title, status ribbon, body text, tale motifs and scrollbar).
 */
public class BookOfWondersScreen extends Screen {
    private static final int BOOK_W = 432;
    private static final int BOOK_H = 252;
    private static final int PAGE_TOP = 16;
    private static final int PAGE_H = 220;
    private static final int LEFT_X = 18;
    private static final int LEFT_W = 162;
    private static final int RIGHT_X = 204;
    private static final int RIGHT_W = 210;
    private static final int ROW_H = 17;
    private static final int HEADER_H = 11;
    private static final int LIST_Y = 30;
    private static final int VISIBLE_ROWS = 9;

    private static final String[] TAB_KEYS = {
            "book.fablemech.tab.path", "book.fablemech.tab.motifs", "book.fablemech.tab.codex"
    };

    // Parchment palette
    private static final int PARCH_L = 0xFFF6ECCF;
    private static final int PARCH = 0xFFEADAB8;
    private static final int PARCH_D = 0xFFD9C193;
    private static final int PARCH_EDGE = 0xFF9C7F52;
    private static final int INK = 0xFF241A10;
    private static final int INK_SOFT = 0xFF3E2D1D;
    private static final int INK_MUTED = 0xFF6D5A42;
    private static final int TITLE_INK = 0xFF113B36;
    private static final int TEAL_INK = 0xFF113B36;
    private static final int TEAL = 0xFF2F947A;
    private static final int TEAL_BRIGHT = 0xFF7FF2D0;
    private static final int GOLD_INK = 0xFF6A4212;
    private static final int BRASS = 0xFFC38F2F;
    private static final int BRASS_L = 0xFFFFE38A;
    private static final int BRASS_D = 0xFF6B4A15;
    private static final int COVER_DARK = 0xFF0B1716;
    private static final int COVER = 0xFF16302D;
    private static final int COVER_LIGHT = 0xFF23433E;

    private int left;
    private int top;
    private int lpX, lpY, rpX, rpY;
    private int tab;
    private final int[] selected = {0, 0, 0};
    private final int[] leftScroll = {0, 0, 0};
    private int rightScroll;
    private int rightMaxScroll;
    private int leftMaxScroll;
    private int hoveredTab = -1;
    private final List<int[]> leftRows = new ArrayList<>();
    private List<List<Entry>> tabEntries = List.of();

    public BookOfWondersScreen() {
        super(Component.translatable("book.fablemech.title"));
    }

    private static final class Entry {
        int kind; // 0 step, 1 motif, 2 tale, 3 codex
        String id;
        ItemStack icon = ItemStack.EMPTY;
        String title;
        String bodyKey;
        boolean unlocked;
        boolean done;
        List<ItemStack> chips = List.of();
    }

    @Override
    protected void init() {
        this.left = (this.width - BOOK_W) / 2;
        this.top = (this.height - BOOK_H) / 2;
        this.lpX = left + LEFT_X;
        this.lpY = top + PAGE_TOP;
        this.rpX = left + RIGHT_X;
        this.rpY = top + PAGE_TOP;
        rebuildEntries();
    }

    private void rebuildEntries() {
        FableBookDef def = FableBookDef.get();
        List<List<Entry>> all = new ArrayList<>();
        // Tab 0: Path of the Gardener (steps)
        List<Entry> steps = new ArrayList<>();
        for (FableBookDef.Step step : def.steps()) {
            Entry e = new Entry();
            e.kind = 0;
            e.id = step.id();
            e.icon = stepIcon(step.id());
            e.title = Component.translatable(step.titleKey()).getString();
            e.bodyKey = step.hintKey();
            e.unlocked = true;
            e.done = ClientBookData.completedSteps.contains(step.id());
            steps.add(e);
        }
        all.add(steps);
        // Tab 1: Motifs and Tales
        List<Entry> mt = new ArrayList<>();
        for (FableBookDef.MotifDef m : def.motifs()) {
            boolean unlocked = ClientBookData.motifs.contains(m.id());
            Entry e = new Entry();
            e.kind = 1;
            e.id = m.id();
            e.icon = unlocked ? def.stackFor(m.item()) : ItemStack.EMPTY;
            e.title = unlocked ? Component.translatable(m.titleKey()).getString()
                    : Component.translatable("book.fablemech.ui.unknown").getString();
            e.bodyKey = unlocked ? m.textKey() : m.hintKey();
            e.unlocked = unlocked;
            e.done = unlocked;
            mt.add(e);
        }
        for (FableBookDef.TaleDef t : def.tales()) {
            boolean unlocked = ClientBookData.tales.contains(t.id());
            Entry e = new Entry();
            e.kind = 2;
            e.id = t.id();
            e.icon = unlocked ? def.stackFor(t.item()) : ItemStack.EMPTY;
            e.title = unlocked ? Component.translatable(t.titleKey()).getString()
                    : Component.translatable("book.fablemech.ui.unknown").getString();
            e.bodyKey = unlocked ? t.textKey() : t.hintKey();
            e.unlocked = unlocked;
            e.done = unlocked;
            if (unlocked) {
                List<ItemStack> chips = new ArrayList<>();
                for (String motifId : t.motifs()) {
                    FableBookDef.MotifDef m = def.findMotif(motifId);
                    if (m != null) {
                        ItemStack st = def.stackFor(m.item());
                        if (!st.isEmpty()) {
                            chips.add(st);
                        }
                    }
                }
                e.chips = chips;
            }
            mt.add(e);
        }
        all.add(mt);
        // Tab 2: Codex
        List<Entry> codex = new ArrayList<>();
        for (FableBookDef.CodexEntry c : def.codex()) {
            boolean unlocked = def.codexUnlocked(c, ClientBookData.motifs, ClientBookData.tales, ClientBookData.flags);
            Entry e = new Entry();
            e.kind = 3;
            e.id = c.id();
            e.icon = unlocked ? codexIcon(c.id()) : ItemStack.EMPTY;
            e.title = unlocked ? Component.translatable(c.titleKey()).getString()
                    : Component.translatable("book.fablemech.ui.unknown").getString();
            e.bodyKey = unlocked ? c.textKey() : c.hintKey();
            e.unlocked = unlocked;
            e.done = unlocked;
            codex.add(e);
        }
        all.add(codex);
        this.tabEntries = all;
    }

    // ------------------------------------------------------------------
    // Icons
    // ------------------------------------------------------------------

    private static ItemStack stepIcon(String id) {
        return switch (id) {
            case "welcome" -> new ItemStack(ModItems.BOOK_OF_WONDERS.get());
            case "first_flower" -> new ItemStack(ModItems.GLOWBLOOM_PETALS.get());
            case "first_hum" -> new ItemStack(ModItems.HAND_CRANK_ITEM.get());
            case "price_of_gray" -> new ItemStack(ModItems.ASH_LILY_SEEDS.get());
            case "tulip_mill" -> new ItemStack(ModItems.TULIP_MILL_ITEM.get());
            case "garden" -> new ItemStack(ModItems.GARDEN_AUTOMATON_ITEM.get());
            case "weave_tale" -> new ItemStack(ModItems.STORY_SPINNER_ITEM.get());
            case "living_tool" -> new ItemStack(ModItems.LIVING_TOOL.get());
            case "gray_king" -> new ItemStack(ModItems.CROWN_SEED.get());
            default -> new ItemStack(ModItems.BOOK_OF_WONDERS.get());
        };
    }

    private static ItemStack codexIcon(String id) {
        return switch (id) {
            case "glowbloom" -> new ItemStack(ModItems.GLOWBLOOM_PETALS.get());
            case "hand_crank" -> new ItemStack(ModItems.HAND_CRANK_ITEM.get());
            case "resonator" -> new ItemStack(ModItems.RESONATOR_ITEM.get());
            case "chimebell" -> new ItemStack(ModItems.CHIMEBELL_SEEDS.get());
            case "tulip_mill" -> new ItemStack(ModItems.TULIP_MILL_ITEM.get());
            case "root_pipe" -> new ItemStack(ModItems.ROOT_PIPE_ITEM.get());
            case "garden_automaton" -> new ItemStack(ModItems.GARDEN_AUTOMATON_ITEM.get());
            case "story_spinner" -> new ItemStack(ModItems.STORY_SPINNER_ITEM.get());
            case "living_tool" -> new ItemStack(ModItems.LIVING_TOOL.get());
            case "graft_light" -> new ItemStack(ModItems.GRAFT_LIGHT.get());
            case "module_haste" -> new ItemStack(ModItems.MODULE_HASTE.get());
            case "workshop" -> new ItemStack(ModItems.WORKSHOP_CORE_ITEM.get());
            case "heart_flower" -> new ItemStack(ModItems.HEART_FLOWER_ITEM.get());
            case "gray_king" -> new ItemStack(ModItems.MOTIF_CROWN.get());
            case "singing_forest" -> new ItemStack(ModItems.LIGHTVINE_ITEM.get());
            default -> new ItemStack(ModItems.BOOK_OF_WONDERS.get());
        };
    }

    private static ItemStack tabIcon(int i) {
        return switch (i) {
            case 0 -> new ItemStack(ModItems.GLOWBLOOM_PETALS.get());
            case 1 -> new ItemStack(ModItems.MOTIF_SPROUT.get());
            default -> new ItemStack(ModItems.BOOK_OF_WONDERS.get());
        };
    }

    // ------------------------------------------------------------------
    // Render
    // ------------------------------------------------------------------

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0x99000000);
        // soft vignette corners
        g.fill(0, 0, width, 24, 0x33000000);
        g.fill(0, height - 24, width, height, 0x33000000);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        Font font = this.font;

        drawCover(g, font);
        drawTabs(g, font, mouseX, mouseY);
        drawPage(g, lpX, lpY, LEFT_W, PAGE_H, true);
        drawPage(g, rpX, rpY, RIGHT_W, PAGE_H, false);

        renderLeftPage(g, font, mouseX, mouseY);
        Entry sel = selectedEntry();
        if (sel != null) {
            renderRightPage(g, font, sel, mouseX, mouseY);
        } else {
            g.drawCenteredString(font, Component.translatable("book.fablemech.empty"), rpX + RIGHT_W / 2, rpY + 100, INK_MUTED);
        }

        // footer on the cover (inside the bottom leather band, clear of the corner plates)
        String close = Component.translatable("book.fablemech.ui.close").getString();
        g.drawString(font, close, left + 38, top + 247, 0xFFCFC6A8, false);
        String scrollHint = Component.translatable("book.fablemech.ui.scroll").getString();
        g.drawString(font, scrollHint, left + BOOK_W - 38 - font.width(scrollHint), top + 247, 0xFF9FB3B5, false);

        if (hoveredTab >= 0) {
            g.renderTooltip(font, Component.translatable(TAB_KEYS[hoveredTab]), mouseX, mouseY);
        }
    }

    private void drawCover(GuiGraphics g, Font font) {
        int x0 = left - 10;
        int y0 = top - 10;
        int x1 = left + BOOK_W + 10;
        int y1 = top + BOOK_H + 10;
        // shadow
        rect(g, x0 + 7, y0 + 9, x1 + 7, y1 + 9, 0x55000000);
        // leather cover with clipped corners
        rect(g, x0 + 4, y0, x1 - 4, y1, COVER_DARK);
        rect(g, x0, y0 + 4, x1, y1 - 4, COVER_DARK);
        rect(g, x0 + 5, y0 + 2, x1 - 5, y1 - 2, COVER);
        rect(g, x0 + 2, y0 + 5, x1 - 2, y1 - 5, COVER);
        // subtle leather highlight band
        rect(g, x0 + 8, y0 + 4, x1 - 8, y0 + 6, COVER_LIGHT);
        // brass outer frame
        rect(g, x0 + 4, y0, x1 - 4, y0 + 2, BRASS);
        rect(g, x0 + 4, y1 - 2, x1 - 4, y1, BRASS);
        rect(g, x0, y0 + 4, x0 + 2, y1 - 4, BRASS);
        rect(g, x1 - 2, y0 + 4, x1, y1 - 4, BRASS);
        rect(g, x0 + 5, y0 + 2, x1 - 5, y0 + 3, BRASS_L);
        rect(g, x0 + 3, y0 + 5, x0 + 4, y1 - 5, BRASS_L);
        // inner dark border
        rect(g, left + 8, top + 8, left + BOOK_W - 8, top + BOOK_H - 8, 0xFF0E1E1C);

        // corner metal plates
        drawCornerPlate(g, x0 + 1, y0 + 1, 1, 1);
        drawCornerPlate(g, x1 - 1, y0 + 1, -1, 1);
        drawCornerPlate(g, x0 + 1, y1 - 1, 1, -1);
        drawCornerPlate(g, x1 - 1, y1 - 1, -1, -1);

        // spine between the pages
        int sx0 = left + LEFT_X + LEFT_W + 2; // 182
        int sx1 = left + RIGHT_X - 2;         // 202
        rect(g, sx0 - 1, top + 8, sx1 + 1, top + BOOK_H - 8, 0xFF0B1715);
        rect(g, sx0, top + 8, sx1, top + BOOK_H - 8, 0xFF1B3632);
        rect(g, sx0 + 1, top + 8, sx0 + 4, top + BOOK_H - 8, 0xFF244A44);
        // raised spine bands
        for (int by : new int[]{top + 36, top + 118, top + 200}) {
            rect(g, sx0 - 1, by, sx1 + 1, by + 6, BRASS_D);
            rect(g, sx0, by + 1, sx1, by + 4, BRASS);
            rect(g, sx0 + 1, by + 1, sx1 - 1, by + 2, BRASS_L);
            rect(g, sx0 + 1, by + 2, sx0 + 3, by + 4, BRASS_L);
        }
        // glowing teal gem in the middle of the spine
        int gx = (sx0 + sx1) / 2;
        int gy = top + 160;
        long time = minecraft != null && minecraft.level != null ? minecraft.level.getGameTime() : 0;
        int pulse = (int) (30 + 18 * Math.sin(time * 0.12));
        rect(g, gx - 9, gy - 9, gx + 10, gy + 10, (pulse << 24) | 0x7FF2D0);
        rect(g, gx - 6, gy - 6, gx + 7, gy + 7, BRASS_D);
        diamond(g, gx, gy, TEAL);
        diamond(g, gx, gy, 0xFFBFFFF0);
        rect(g, gx - 1, gy - 3, gx + 2, gy - 1, 0xFFFFFFFF);

        // page stack edges (right and bottom)
        for (int i = 0; i < 4; i++) {
            int c = (i % 2 == 0) ? PARCH_D : 0xFFC7AE80;
            rect(g, left + RIGHT_X + RIGHT_W + 1 + i, top + PAGE_TOP + 3, left + RIGHT_X + RIGHT_W + 2 + i, top + PAGE_TOP + PAGE_H - 1, c);
            rect(g, left + LEFT_X + 3, top + PAGE_TOP + PAGE_H + 1 + i, left + RIGHT_X + RIGHT_W - 1, top + PAGE_TOP + PAGE_H + 2 + i, c);
        }

        // title embossed on the top cover strip
        String title = Component.translatable("book.fablemech.title").getString();
        int tx = left + BOOK_W / 2;
        int ty = top - 4;
        g.drawCenteredString(font, title, tx, ty, 0xFFFFE38A);
        diamond(g, tx - font.width(title) / 2 - 10, ty + 4, BRASS);
        diamond(g, tx + font.width(title) / 2 + 10, ty + 4, BRASS);
        rect(g, tx - 46, ty + 12, tx + 46, ty + 13, BRASS_D);
    }

    private void drawCornerPlate(GuiGraphics g, int x, int y, int sx, int sy) {
        int w = 26;
        int h = 9;
        rect(g, x, y, x + sx * w, y + sy * h, BRASS_D);
        rect(g, x, y, x + sx * h, y + sy * w, BRASS_D);
        rect(g, x + sx, y + sy, x + sx * (w - 2), y + sy * (h - 2), BRASS);
        rect(g, x + sx, y + sy, x + sx * (h - 2), y + sy * (w - 2), BRASS);
        rect(g, x + sx * 2, y + sy * 2, x + sx * (w - 5), y + sy * 3, BRASS_L);
        rect(g, x + sx * 2, y + sy * 2, x + sx * 3, y + sy * (w - 5), BRASS_L);
        diamond(g, x + sx * 6, y + sy * 6, BRASS_L);
        rect(g, x + sx * 11, y + sy * 3, x + sx * 13, y + sy * 5, COVER_DARK);
        rect(g, x + sx * 3, y + sy * 11, x + sx * 5, y + sy * 13, COVER_DARK);
    }

    private void drawTabs(GuiGraphics g, Font font, int mouseX, int mouseY) {
        hoveredTab = -1;
        for (int i = 0; i < 3; i++) {
            int ty = top + 34 + i * 44;
            int tx = left - (i == tab ? 36 : 30);
            int rightEdge = left - 2;
            boolean hover = mouseX >= left - 38 && mouseX <= rightEdge + 2 && mouseY >= ty && mouseY <= ty + 36;
            if (hover) {
                hoveredTab = i;
            }
            boolean active = i == tab;
            int fill = active ? 0xFF2F5C55 : hover ? 0xFF264542 : 0xFF172B29;
            int border = active ? BRASS : BRASS_D;
            rect(g, tx, ty, rightEdge, ty + 36, border);
            if (active) {
                rect(g, tx + 1, ty + 1, rightEdge - 1, ty + 35, fill);
                rect(g, tx + 1, ty + 1, tx + 4, ty + 35, TEAL);
                rect(g, rightEdge - 4, ty + 5, rightEdge - 2, ty + 31, TEAL);
                rect(g, tx + 4, ty + 1, rightEdge - 1, ty + 2, 0xFF4B8D82);
            } else {
                rect(g, tx + 1, ty + 1, rightEdge - 1, ty + 35, fill);
                rect(g, tx + 1, ty + 1, tx + 3, ty + 35, active ? TEAL : 0xFF2B4C46);
                rect(g, tx + 1, ty + 1, rightEdge - 1, ty + 2, 0xFF2F5952);
            }
            ItemStack icon = tabIcon(i);
            int cx = (tx + rightEdge) / 2;
            g.renderItem(icon, cx - 8, ty + 10);
        }
    }

    private void drawPage(GuiGraphics g, int x, int y, int w, int h, boolean leftPage) {
        rect(g, x + 2, y + 3, x + w + 3, y + h + 3, 0x44000000);
        rect(g, x - 1, y - 1, x + w + 1, y + h + 1, PARCH_EDGE);
        rect(g, x, y, x + w, y + h, PARCH_D);
        rect(g, x + 1, y + 1, x + w - 1, y + h - 1, PARCH);
        rect(g, x + 1, y + 1, x + w - 1, y + 2, PARCH_L);
        rect(g, x + 1, y + h - 3, x + w - 1, y + h - 1, 0xFFCBAF7D);
        // gutter shadow near the spine
        if (leftPage) {
            rect(g, x + w - 9, y + 1, x + w - 1, y + h - 1, 0x12A88B5E);
            rect(g, x + w - 5, y + 1, x + w - 1, y + h - 1, 0x18A88B5E);
        } else {
            rect(g, x + 1, y + 1, x + 9, y + h - 1, 0x12A88B5E);
            rect(g, x + 1, y + 1, x + 5, y + h - 1, 0x18A88B5E);
        }
        // faint parchment speckles
        int[][] specks = {{14, 30}, {w - 22, 52}, {26, h - 44}, {w - 34, h - 26}, {46, 96}, {w - 62, 150}, {80, h - 78}, {w - 18, 108}};
        for (int[] s : specks) {
            rect(g, x + s[0], y + s[1], x + s[0] + 1, y + s[1] + 1, 0x22A88B5E);
        }
        // corner ornaments
        drawFlourish(g, x + 5, y + 5, 1, 1);
        drawFlourish(g, x + w - 5, y + 5, -1, 1);
        drawFlourish(g, x + 5, y + h - 5, 1, -1);
        drawFlourish(g, x + w - 5, y + h - 5, -1, -1);
    }

    private void drawFlourish(GuiGraphics g, int cx, int cy, int sx, int sy) {
        int c = 0xFFB08A4F;
        rect(g, cx, cy, cx + sx * 9, cy + sy, c);
        rect(g, cx, cy, cx + sx, cy + sy * 9, c);
        rect(g, cx + sx * 2, cy + sy * 2, cx + sx * 5, cy + sy * 3, c);
        rect(g, cx + sx * 2, cy + sy * 2, cx + sx * 3, cy + sy * 5, c);
        rect(g, cx + sx * 9, cy + sy * 2, cx + sx * 10, cy + sy * 3, TEAL);
    }

    private void renderLeftPage(GuiGraphics g, Font font, int mouseX, int mouseY) {
        leftRows.clear();
        List<Entry> entries = tabEntries.get(tab);
        // header: active section title with ornament divider (dark ink, no blurry shadow on parchment)
        String title = Component.translatable(TAB_KEYS[tab]).getString();
        drawCentered(font, g, title, lpX + LEFT_W / 2, lpY + 7, TITLE_INK, false);
        int divY = lpY + 20;
        rect(g, lpX + 16, divY, lpX + LEFT_W / 2 - 7, divY + 1, 0xFFC39A4F);
        rect(g, lpX + LEFT_W / 2 + 7, divY, lpX + LEFT_W - 16, divY + 1, 0xFFC39A4F);
        diamond(g, lpX + LEFT_W / 2, divY, TEAL);
        rect(g, lpX + 20, divY + 2, lpX + 26, divY + 3, 0xFFC39A4F);
        rect(g, lpX + LEFT_W - 26, divY + 2, lpX + LEFT_W - 20, divY + 3, 0xFFC39A4F);

        int listTop = lpY + LIST_Y;
        int listBottom = lpY + PAGE_H - 24;
        int bx = lpX + 6;
        int bw = LEFT_W - 12;
        if (tab == 1) {
            // Motifs header + rows, then Tales header + rows
            int y = listTop;
            String motifsH = "— " + Component.translatable("book.fablemech.ui.motifs").getString() + " —";
            drawCentered(font, g, motifsH, lpX + LEFT_W / 2, y + 1, GOLD_INK, false);
            y += HEADER_H;
            for (int i = 0; i < 5 && i < entries.size(); i++) {
                drawLeftRow(g, font, entries.get(i), bx, y, bw, i, mouseX, mouseY);
                y += ROW_H;
            }
            y += 3;
            String talesH = "— " + Component.translatable("book.fablemech.ui.tales").getString() + " —";
            drawCentered(font, g, talesH, lpX + LEFT_W / 2, y + 1, GOLD_INK, false);
            y += HEADER_H;
            for (int i = 5; i < 8 && i < entries.size(); i++) {
                drawLeftRow(g, font, entries.get(i), bx, y, bw, i, mouseX, mouseY);
                y += ROW_H;
            }
            int motifsOpen = 0;
            for (int i = 0; i < 5 && i < entries.size(); i++) {
                if (entries.get(i).unlocked) motifsOpen++;
            }
            int talesOpen = 0;
            for (int i = 5; i < 8 && i < entries.size(); i++) {
                if (entries.get(i).unlocked) talesOpen++;
            }
            String stat = Component.translatable("book.fablemech.ui.tab1_stat", motifsOpen, talesOpen).getString();
            drawCentered(font, g, stat, lpX + LEFT_W / 2, lpY + PAGE_H - 16, INK_SOFT, false);
            leftMaxScroll = 0;
        } else {
            int totalRows = entries.size();
            int maxScroll = Math.max(0, totalRows - VISIBLE_ROWS);
            leftMaxScroll = maxScroll;
            leftScroll[tab] = Math.max(0, Math.min(maxScroll, leftScroll[tab]));
            int start = leftScroll[tab];
            for (int row = 0; row < VISIBLE_ROWS; row++) {
                int idx = start + row;
                if (idx >= totalRows) {
                    break;
                }
                int y = listTop + row * ROW_H;
                drawLeftRow(g, font, entries.get(idx), bx, y, bw, idx, mouseX, mouseY);
            }
            if (maxScroll > 0) {
                int trackX = lpX + LEFT_W - 7;
                int trackY = listTop;
                int trackH = VISIBLE_ROWS * ROW_H;
                rect(g, trackX, trackY, trackX + 2, trackY + trackH, 0x33A88B5E);
                int thumbH = Math.max(14, trackH * VISIBLE_ROWS / totalRows);
                int thumbY = trackY + (trackH - thumbH) * leftScroll[tab] / maxScroll;
                rect(g, trackX, thumbY, trackX + 2, thumbY + thumbH, TEAL);
            }
            if (tab == 0) {
                int done = 0;
                for (Entry e : entries) {
                    if (e.done) done++;
                }
                String prog = Component.translatable("book.fablemech.ui.progress", done, entries.size()).getString();
                drawCentered(font, g, prog, lpX + LEFT_W / 2, lpY + PAGE_H - 34, INK_SOFT, false);
                int barX = lpX + 16;
                int barY = lpY + PAGE_H - 20;
                int barW = LEFT_W - 32;
                rect(g, barX - 1, barY - 1, barX + barW + 1, barY + 7, PARCH_EDGE);
                rect(g, barX, barY, barX + barW, barY + 6, 0xFFCDB384);
                int fillW = Math.round(barW * (entries.isEmpty() ? 0 : done / (float) entries.size()));
                if (fillW > 0) {
                    rect(g, barX, barY, barX + fillW, barY + 5, TEAL);
                    rect(g, barX, barY, barX + fillW, barY + 1, TEAL_BRIGHT);
                }
                for (int i = 1; i < 4; i++) {
                    int tx = barX + barW * i / 4;
                    rect(g, tx, barY, tx + 1, barY + 6, 0x44A88B5E);
                }
            } else {
                int open = 0;
                for (Entry e : entries) {
                    if (e.unlocked) open++;
                }
                String stat = Component.translatable("book.fablemech.ui.tab2_stat", open, entries.size()).getString();
                drawCentered(font, g, stat, lpX + LEFT_W / 2, lpY + PAGE_H - 16, INK_SOFT, false);
            }
        }
    }

    private void drawLeftRow(GuiGraphics g, Font font, Entry e, int x, int y, int w, int idx, int mouseX, int mouseY) {
        boolean selectedRow = selected[tab] == idx;
        boolean hovered = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + ROW_H - 1 && mouseY >= lpY + LIST_Y && mouseY < lpY + PAGE_H - 24;
        if (selectedRow) {
            rect(g, x, y, x + w, y + ROW_H - 1, 0x443B8C80);
            rect(g, x, y, x + 2, y + ROW_H - 1, TEAL);
        } else if (hovered) {
            rect(g, x, y, x + w, y + ROW_H - 1, 0x22C38F2F);
        }
        int iconX = x + 4;
        int iconY = y;
        if (e.kind == 1 || e.kind == 2) {
            if (e.unlocked && !e.icon.isEmpty()) {
                g.renderItem(e.icon, iconX, iconY);
            } else {
                drawLock(g, iconX + 6, iconY + 5, INK_MUTED);
            }
        } else if (e.kind == 0) {
            if (e.done) {
                drawStar(g, iconX + 6, iconY + 8, TEAL);
            } else {
                drawDiamondRing(g, iconX + 6, iconY + 8, 0xFFA88245);
            }
        } else {
            if (e.unlocked) {
                drawStar(g, iconX + 6, iconY + 8, TEAL);
            } else {
                drawLock(g, iconX + 6, iconY + 6, INK_MUTED);
            }
        }
        // 16px item icon ends at x+20; keep a clear 4px gap before the title
        String title = fit(font, e.title, w - 29);
        int color = e.unlocked ? (e.kind == 0 && !e.done ? INK_SOFT : INK) : INK_MUTED;
        g.drawString(font, title, x + 25, y + 4, color, false);
        leftRows.add(new int[]{x, y, x + w, y + ROW_H, idx});
    }

    @Nullable
    private Entry selectedEntry() {
        List<Entry> entries = tabEntries.get(tab);
        if (entries.isEmpty()) {
            return null;
        }
        selected[tab] = Math.max(0, Math.min(entries.size() - 1, selected[tab]));
        return entries.get(selected[tab]);
    }

    private void renderRightPage(GuiGraphics g, Font font, Entry e, int mouseX, int mouseY) {
        int x = rpX;
        int y = rpY;
        int w = RIGHT_W;
        int h = PAGE_H;

        // icon in an inset frame
        int ix = x + 10;
        int iy = y + 10;
        rect(g, ix - 2, iy - 2, ix + 20, iy + 20, 0xFFB1925F);
        rect(g, ix - 1, iy - 1, ix + 19, iy + 19, 0xFFF0E2C2);
        rect(g, ix, iy, ix + 18, iy + 18, 0xFFE2CFA6);
        if (e.unlocked && !e.icon.isEmpty()) {
            g.renderItem(e.icon, ix + 1, iy + 1);
        } else {
            drawLock(g, ix + 6, iy + 5, 0xFF8A765A);
        }

        // title (up to 2 lines)
        Component titleComp = Component.literal(e.title);
        List<FormattedCharSequence> titleLines = font.split(titleComp, w - 48);
        int ty = y + (titleLines.size() <= 1 ? 15 : 10);
        int titleColor = e.unlocked ? TEAL_INK : INK_MUTED;
        for (int i = 0; i < Math.min(2, titleLines.size()); i++) {
            g.drawString(font, titleLines.get(i), x + 38, ty + i * 10, titleColor, false);
        }
        if (titleLines.size() > 2) {
            // append an ellipsis indicator on the second line end
            rect(g, x + w - 18, ty + 12, x + w - 14, ty + 15, titleColor);
        }

        // ornamental divider
        int dy = y + 36;
        rect(g, x + 12, dy, x + w / 2 - 6, dy + 1, 0xFFC39A4F);
        rect(g, x + w / 2 + 6, dy, x + w - 12, dy + 1, 0xFFC39A4F);
        diamond(g, x + w / 2, dy, TEAL);
        rect(g, x + 16, dy + 2, x + 22, dy + 3, 0xFFC39A4F);
        rect(g, x + w - 22, dy + 2, x + w - 16, dy + 3, 0xFFC39A4F);

        // status ribbon
        String ribbon;
        int ribFill;
        int ribLine;
        if (e.kind == 0) {
            ribbon = Component.translatable(e.done ? "book.fablemech.ui.done" : "book.fablemech.ui.todo").getString();
            ribFill = e.done ? 0xFF2F7D74 : 0xFF8A6A36;
            ribLine = e.done ? TEAL_BRIGHT : BRASS_L;
        } else {
            ribbon = Component.translatable(e.unlocked ? "book.fablemech.ui.unlocked" : "book.fablemech.ui.locked").getString();
            ribFill = e.unlocked ? 0xFF2F7D74 : 0xFF8B775C;
            ribLine = e.unlocked ? TEAL_BRIGHT : 0xFFCDB68E;
        }
        int ribbonW = font.width(ribbon) + 22;
        int rx = x + (w - ribbonW) / 2;
        int ry = y + 43;
        rect(g, rx, ry, rx + ribbonW, ry + 12, ribLine);
        rect(g, rx + 1, ry + 1, rx + ribbonW - 1, ry + 11, ribFill);
        diamond(g, rx - 5, ry + 6, ribLine);
        diamond(g, rx + ribbonW + 5, ry + 6, ribLine);
        g.drawString(font, ribbon, rx + 11, ry + 2, 0xFFFFF6E0, false);

        // tale motif chips
        int bodyTop = y + 62;
        if (e.kind == 2 && e.unlocked && !e.chips.isEmpty()) {
            String chipLabel = Component.translatable("book.fablemech.ui.tale_motifs").getString();
            g.drawString(font, chipLabel, x + 14, y + 60, INK_SOFT, false);
            int cx = x + 16;
            int cy = y + 71;
            for (ItemStack chip : e.chips) {
                rect(g, cx - 1, cy - 1, cx + 17, cy + 17, 0xFFB1925F);
                rect(g, cx, cy, cx + 16, cy + 16, 0xFFE8D6B2);
                g.renderItem(chip, cx, cy);
                cx += 22;
            }
            bodyTop = y + 92;
        }

        // body text with scrolling
        Component body = Component.translatable(e.bodyKey);
        List<FormattedCharSequence> lines = font.split(body, w - 30);
        int bodyBottom = y + h - 20;
        int maxLines = Math.max(1, (bodyBottom - bodyTop) / 10 + 1);
        rightMaxScroll = Math.max(0, lines.size() - maxLines);
        rightScroll = Math.max(0, Math.min(rightMaxScroll, rightScroll));
        int bodyColor = e.unlocked ? INK : INK_MUTED;
        for (int i = 0; i < maxLines; i++) {
            int li = rightScroll + i;
            if (li >= lines.size()) {
                break;
            }
            g.drawString(font, lines.get(li), x + 14, bodyTop + i * 10, bodyColor, false);
        }
        if (rightMaxScroll > 0) {
            int trackX = x + w - 6;
            int trackY = bodyTop;
            int trackH = bodyBottom - bodyTop;
            rect(g, trackX, trackY, trackX + 2, trackY + trackH, 0x33A88B5E);
            int thumbH = Math.max(12, trackH * maxLines / Math.max(1, lines.size()));
            int thumbY = trackY + (trackH - thumbH) * rightScroll / rightMaxScroll;
            rect(g, trackX, thumbY, trackX + 2, thumbY + thumbH, TEAL);
        }

        // footer: entry number + scroll hint
        List<Entry> entries = tabEntries.get(tab);
        int total = entries.size();
        int idx = Math.max(0, Math.min(total - 1, selected[tab])) + 1;
        String entryLabel = Component.translatable("book.fablemech.ui.entry", idx, total).getString();
        g.drawString(font, entryLabel, x + 12, y + h - 14, INK_MUTED, false);
        if (rightMaxScroll > 0) {
            String more = Component.translatable("book.fablemech.ui.more").getString();
            g.drawString(font, more, x + w - 12 - font.width(more), y + h - 14, TEAL_INK, false);
        }
    }

    // ------------------------------------------------------------------
    // Small ornaments
    // ------------------------------------------------------------------

    private static void rect(GuiGraphics g, int x0, int y0, int x1, int y1, int color) {
        int ax = Math.min(x0, x1);
        int ay = Math.min(y0, y1);
        int bx = Math.max(x0, x1);
        int by = Math.max(y0, y1);
        if (bx > ax && by > ay) {
            g.fill(ax, ay, bx, by, color);
        }
    }

    private static void diamond(GuiGraphics g, int cx, int cy, int color) {
        rect(g, cx - 1, cy - 1, cx + 1, cy + 1, color);
        rect(g, cx, cy - 2, cx + 1, cy + 2, color);
        rect(g, cx - 2, cy, cx + 2, cy + 1, color);
    }

    private static void drawStar(GuiGraphics g, int cx, int cy, int color) {
        rect(g, cx, cy - 3, cx + 1, cy + 4, color);
        rect(g, cx - 3, cy, cx + 4, cy + 1, color);
        rect(g, cx - 1, cy - 1, cx + 2, cy + 2, color);
        rect(g, cx - 1, cy - 1, cx + 1, cy, TEAL_BRIGHT);
    }

    private static void drawDiamondRing(GuiGraphics g, int cx, int cy, int color) {
        rect(g, cx, cy - 3, cx + 1, cy + 4, color);
        rect(g, cx - 3, cy, cx + 4, cy + 1, color);
        rect(g, cx - 1, cy - 2, cx + 2, cy + 3, color);
        rect(g, cx - 2, cy - 1, cx + 3, cy + 2, color);
        rect(g, cx - 1, cy - 1, cx + 2, cy + 1, PARCH);
        rect(g, cx, cy - 1, cx + 1, cy + 2, PARCH);
    }

    private static void drawLock(GuiGraphics g, int cx, int cy, int color) {
        rect(g, cx - 2, cy - 1, cx + 1, cy + 4, color);
        rect(g, cx - 3, cy + 1, cx + 4, cy + 2, color);
        rect(g, cx - 1, cy - 4, cx + 2, cy - 3, color);
        rect(g, cx - 2, cy - 3, cx - 1, cy, color);
        rect(g, cx + 2, cy - 3, cx + 3, cy, color);
    }

    private static void drawCentered(Font font, GuiGraphics g, String text, int cx, int y, int color, boolean shadow) {
        g.drawString(font, text, cx - font.width(text) / 2, y, color, shadow);
    }

    private static String fit(Font font, String text, int maxWidth) {
        if (font.width(text) <= maxWidth) {
            return text;
        }
        return font.plainSubstrByWidth(text, maxWidth - font.width("…")) + "…";
    }

    // ------------------------------------------------------------------
    // Input
    // ------------------------------------------------------------------

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            // tabs (protruding left edge + hit slop)
            for (int i = 0; i < 3; i++) {
                int ty = top + 34 + i * 44;
                if (mouseX >= left - 38 && mouseX <= left + 4 && mouseY >= ty && mouseY <= ty + 36) {
                    if (tab != i) {
                        tab = i;
                        rightScroll = 0;
                    }
                    return true;
                }
            }
            // left list rows
            for (int[] r : leftRows) {
                if (mouseX >= r[0] && mouseX < r[2] && mouseY >= r[1] && mouseY < r[3]) {
                    selected[tab] = r[4];
                    rightScroll = 0;
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY == 0) {
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }
        int dir = (int) Math.signum(scrollY);
        boolean overLeft = mouseX >= lpX && mouseX <= lpX + LEFT_W && mouseY >= lpY && mouseY <= lpY + PAGE_H;
        if (overLeft && leftMaxScroll > 0 && tab != 1) {
            leftScroll[tab] = Math.max(0, Math.min(leftMaxScroll, leftScroll[tab] - dir));
            return true;
        }
        if (rightMaxScroll > 0) {
            rightScroll = Math.max(0, Math.min(rightMaxScroll, rightScroll - dir * 2));
            return true;
        }
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
