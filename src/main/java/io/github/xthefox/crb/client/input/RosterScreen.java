package io.github.xthefox.crb.client.input;

import io.github.xthefox.crb.ability.Ability;
import io.github.xthefox.crb.core.CRBRegistries;
import io.github.xthefox.crb.net.RosterPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Locale;

/** Inspect the server's available characters before making a first and only choice. */
public final class RosterScreen extends Screen {
    private static final int ROWS = 5;
    private final List<RosterPayload.Card> cards;
    private int selected;
    private int x, y, w;

    private RosterScreen(List<RosterPayload.Card> cards) {
        super(Component.literal("Choose a character"));
        this.cards = cards;
        for (int i = 0; i < cards.size(); i++) if (cards.get(i).available()) { selected = i; break; }
    }

    public static void open(RosterPayload payload) {
        if (!payload.cards().isEmpty()) Minecraft.getInstance().setScreen(new RosterScreen(payload.cards()));
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override protected void init() {
        w = Math.min(392, width - 10);
        x = (width - w) / 2;
        y = (height - 180) / 2;
        int first = selected / ROWS * ROWS;
        int left = w * 43 / 100;
        for (int i = first; i < Math.min(first + ROWS, cards.size()); i++) {
            int index = i;
            var c = cards.get(i);
            Button b = Button.builder(Component.literal(font.plainSubstrByWidth(c.name(), left - 20)),
                    ignored -> select(index)).bounds(x + 8, y + 33 + (i - first) * 22, left - 10, 20).build();
            b.setFGColor(i == selected ? 0x8bf6ff : c.available() ? 0xffffff : 0xaaaaaa);
            addRenderableWidget(b);
        }
        var prev = addRenderableWidget(Button.builder(Component.literal("<"), b -> select(first - ROWS))
                .bounds(x + 8, y + 150, 25, 20).build());
        prev.active = first > 0;
        var next = addRenderableWidget(Button.builder(Component.literal(">"), b -> select(first + ROWS))
                .bounds(x + left - 27, y + 150, 25, 20).build());
        next.active = first + ROWS < cards.size();
        var c = cards.get(selected);
        var choose = addRenderableWidget(Button.builder(Component.literal(c.available() ? "Choose character" : "Unavailable"),
                b -> {
                    if (minecraft.player != null && c.available()) minecraft.player.connection.sendCommand("jjk start " + c.id());
                    onClose();
                }).bounds(x + left + 12, y + 150, w - left - 20, 20).build());
        choose.active = c.available();
        addRenderableWidget(Button.builder(Component.literal("×"), b -> onClose())
                .bounds(x + w - 26, y + 6, 18, 18).build());
    }

    private void select(int index) {
        selected = index;
        rebuildWidgets();
    }

    @Override public void render(GuiGraphics g, int mx, int my, float delta) {
        int left = w * 43 / 100;
        int split = x + left + 6, col = split + 8;
        g.fillGradient(x, y, x + w, y + 180, 0xfa131329, 0xfc080a14);
        g.fill(x, y, x + w, y + 2, 0xff7cdaef);
        g.fill(split, y + 32, split + 1, y + 171, 0xff38425a);
        g.drawString(font, "CURSED REALITY", x + 10, y + 11, 0xff99ebff);
        g.drawString(font, " /  ROSTER", x + 10 + font.width("CURSED REALITY"), y + 11, 0xffb997fa);
        g.drawCenteredString(font, (selected / ROWS + 1) + " / " + ((cards.size() + ROWS - 1) / ROWS),
                x + left / 2 + 3, y + 156, 0xffb3bbd5);
        var c = cards.get(selected);
        var tech = CRBRegistries.technique(c.technique());
        int available = x + w - col - 8;
        String title = c.technique().getPath().replace('_', ' ').toUpperCase(Locale.ROOT);
        g.drawString(font, font.plainSubstrByWidth(title, available), col, y + 35, 0xff8fe8ff);
        g.drawString(font, c.energy() + " CE   /   " + tech.pages() + (tech.pages() == 1 ? " page" : " pages"), col, y + 49, 0xffb9b5db);
        int i = 0;
        for (Ability a : tech.abilities()) {
            if (a.icon() != null) g.blit(a.icon(), col + (i % 6) * 22, y + 64 + (i / 6) * 20, 0, 0, 16, 16, 16, 16);
            i++;
        }
        if (tech.domain().isPresent()) {
            var a = tech.domain().get();
            g.drawString(font, "DOMAIN", col, y + 107, 0xffc792ff);
            g.drawString(font, font.plainSubstrByWidth(Component.translatable(a.nameKey()).getString(), available),
                    col, y + 119, 0xfff6f6ff);
        }
        g.drawString(font, c.available() ? "One choice per player" : "View only", col, y + 136, 0xffb3bbd5);
        super.render(g, mx, my, delta);
    }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float delta) {}
}
