package io.github.xthefox.crb.client.input;

import io.github.xthefox.crb.data.CRBAttachments;
import io.github.xthefox.crb.data.SorcererData;
import io.github.xthefox.crb.progression.Progression;
import io.github.xthefox.crb.progression.Progression.Stat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Stats Manual, BP/scripts/statsbook.js. The server rechecks the current amount and cap. */
public final class StatsScreen extends Screen {
    private Stat selected = Stat.ENDURANCE;
    private int x, y, w, limit, amount, current;
    private Button apply;

    private StatsScreen() { super(text("title")); }

    public static void open() { Minecraft.getInstance().setScreen(new StatsScreen()); }

    private static Component text(String key, Object... args) {
        return Component.translatable("stats.crb." + key, args);
    }

    @Override public boolean isPauseScreen() { return false; }

    private SorcererData data() { return minecraft.player.getData(CRBAttachments.SORCERER); }

    @Override protected void init() {
        w = Math.min(width - 12, 358);
        x = (width - w) / 2;
        y = (height - 200) / 2;
        for (Stat stat : Stat.values()) {
            var button = addRenderableWidget(Button.builder(stat.label(), b -> {
                selected = stat;
                rebuildWidgets();
            }).bounds(x + 12, y + 69 + stat.ordinal() * 22, 100, 20).build());
            button.setFGColor(stat == selected ? 0x86fff1 : 0xe5ecff);
        }
        current = selected.value(data());
        limit = selected.available(data());
        amount = 0;
        var slider = addRenderableWidget(new AbstractSliderButton(x + 12, y + 168, w - 114, 20, text("amount", 0), 0) {
            @Override protected void updateMessage() {
                setMessage(text("amount", (int) Math.round(value * limit)));
            }
            @Override protected void applyValue() {
                amount = (int) Math.round(value * limit);
                apply.active = amount > 0;
            }
        });
        slider.active = limit > 0;
        apply = addRenderableWidget(Button.builder(text("confirm"), b -> {
            if (amount <= 0 || amount > selected.available(data())) return;
            minecraft.player.connection.sendCommand("jjk invest " + selected.key() + " " + amount);
            b.active = false;
        }).bounds(x + w - 96, y + 168, 84, 20).build());
        apply.active = false;
        addRenderableWidget(Button.builder(Component.literal("×"), b -> onClose())
                .bounds(x + w - 27, y + 8, 17, 17).build());
    }

    @Override public void tick() {
        if (minecraft.player == null || !minecraft.player.isAlive() || !data().started()) onClose();
        else if (selected.available(data()) != limit || selected.value(data()) != current) rebuildWidgets();
    }

    @Override public void render(GuiGraphics g, int mx, int my, float delta) {
        var d = data();
        int xp = Progression.required(d.level());
        g.fill(x, y, x + w, y + 200, 0xf0101322);
        g.fill(x, y, x + w, y + 2, 0xff76efda);
        g.drawString(font, title, x + 12, y + 12, 0xff9df5e9);
        g.drawString(font, text("summary", d.level(), d.exp(), xp), x + 12, y + 31, 0xffe8effc);
        var rank = d.grade().label();
        g.drawString(font, rank, x + w - font.width(rank) - 12, y + 31, 0xffffdc91);
        g.fill(x + 12, y + 44, x + w - 12, y + 47, 0xff33354b);
        int fill = (int) Math.min(w - 24, (long) (w - 24) * d.exp() / xp);
        g.fill(x + 12, y + 44, x + 12 + fill, y + 47, 0xff76efda);
        g.drawString(font, text("points", d.investPoints()), x + 12, y + 54, 0xffcfbeff);
        for (Stat stat : Stat.values()) {
            int sy = y + 69 + stat.ordinal() * 22;
            int level = stat.value(d);
            int cap = stat.cap(d);
            int add = stat == selected ? amount : 0;
            String value = "" + level + (add > 0 ? "  →  " + (level + add) : "");
            if (cap != Integer.MAX_VALUE) value += " / " + cap;
            g.drawString(font, value, x + 124, sy + 6, stat == selected ? 0xff86fff1 : 0xffe5ecff);
            int right = x + w - 12;
            if (cap == Integer.MAX_VALUE) {
                String ce = d.energyCap() + " CE";
                g.drawString(font, ce, right - font.width(ce), sy + 6, 0xffcfbeff);
            } else if (level >= cap) {
                var full = text("cap");
                g.drawString(font, full, right - font.width(full) - 1, sy + 6, 0xffffdc91);
            } else {
                int start = right - 68;
                g.fill(start, sy + 8, right, sy + 12, 0xff36394f);
                g.fill(start, sy + 8, start + (level + add) * 68 / cap, sy + 12, 0xff76efda);
                g.fill(start, sy + 8, start + level * 68 / cap, sy + 12, 0xffab8bfc);
            }
        }
        super.render(g, mx, my, delta);
    }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float delta) {}
}
