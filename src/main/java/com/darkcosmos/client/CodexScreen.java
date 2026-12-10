package com.darkcosmos.client;

import com.darkcosmos.network.DCNetwork;
import com.darkcosmos.network.ReadOnPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * The Weathered Codex. Dormant readers see only the warning page and a choice.
 * Awakened readers see pages that unlock with Insight; locked pages refuse to settle.
 */
public class CodexScreen extends Screen {
    private static final int W = 260, H = 190, TEXT_W = 224;
    private static final int INK = 0xCFC8B4;     // bone_2
    private static final int TITLE = 0x7FD1C4;   // glyph
    private static final int FADED = 0x6B7075;   // stone_4

    /** Page lang key and the Insight step needed to read it. */
    private record Page(String key, int insight) {}

    private static final List<Page> PAGES = List.of(
            new Page("awakened", 0),
            new Page("sanity", 0),
            new Page("comfort", 0),
            new Page("ward", 0),
            new Page("forgetting", 0),
            new Page("whisper", 1),
            new Page("rites", 1),
            new Page("sight", 2),
            new Page("descent", 3),
            new Page("expanse", 4),
            new Page("vessel", 5));

    private final boolean dormant;
    private int page = 0;
    private Button prev, next;

    public CodexScreen() {
        super(Component.translatable("item.darkcosmos.weathered_codex"));
        this.dormant = !ClientMind.awakened();
    }

    private int left() { return (width - W) / 2; }
    private int top() { return Math.max(4, (height - H - 28) / 2); }

    @Override
    protected void init() {
        int x = left(), y = top();
        if (dormant) {
            addRenderableWidget(Button.builder(Component.translatable("codex.darkcosmos.read_on"), b -> {
                DCNetwork.CHANNEL.sendToServer(new ReadOnPacket());
                onClose();
            }).bounds(width / 2 - 100, y + H + 4, 98, 20).build());
            addRenderableWidget(Button.builder(Component.translatable("codex.darkcosmos.close_book"), b -> onClose())
                    .bounds(width / 2 + 2, y + H + 4, 98, 20).build());
        } else {
            prev = addRenderableWidget(Button.builder(Component.literal("<"), b -> turn(-1)).bounds(x + 8, y + H - 28, 20, 20).build());
            next = addRenderableWidget(Button.builder(Component.literal(">"), b -> turn(1)).bounds(x + W - 28, y + H - 28, 20, 20).build());
            addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                    .bounds(width / 2 - 50, y + H + 4, 100, 20).build());
            updateButtons();
        }
    }

    private void turn(int d) {
        page = Math.max(0, Math.min(PAGES.size() - 1, page + d));
        updateButtons();
    }

    private void updateButtons() {
        if (prev != null) prev.visible = page > 0;
        if (next != null) next.visible = page < PAGES.size() - 1;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int x = left(), y = top();
        g.fill(x - 2, y - 2, x + W + 2, y + H + 2, 0xFF0D0B12);
        g.fill(x, y, x + W, y + H, 0xFF241B2E);
        g.fill(x + 4, y + 4, x + W - 4, y + H - 4, 0xFF1A1622);
        int tx = x + 18, ty = y + 14;

        if (dormant) {
            g.drawString(font, Component.translatable("codex.darkcosmos.warning.title"), tx, ty, TITLE, false);
            g.drawWordWrap(font, Component.translatable("codex.darkcosmos.warning.body"), tx, ty + 14, TEXT_W, INK);
        } else {
            Page p = PAGES.get(page);
            boolean unlocked = ClientMind.insight() >= p.insight();
            String pageNum = (page + 1) + "/" + PAGES.size();
            g.drawString(font, pageNum, x + W - 18 - font.width(pageNum), ty, FADED, false);
            if (unlocked) {
                g.drawString(font, Component.translatable("codex.darkcosmos.page." + p.key() + ".title"), tx, ty, TITLE, false);
                g.drawWordWrap(font, Component.translatable("codex.darkcosmos.page." + p.key()), tx, ty + 16, TEXT_W, INK);
            } else {
                g.drawWordWrap(font, Component.translatable("codex.darkcosmos.locked"), tx, ty + 16, TEXT_W, FADED);
            }
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
