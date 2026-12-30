package me.anarchy;

import me.anarchy.AnarchyClient.Module;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Right Shift menu: sidebar categories on the left, on/off switches on the right. */
public class Menu extends Screen {
    private static final String[] TABS = {"Combat", "Movement", "Visuals", "Finders"};
    private static final Module[][] MODULES = {
            {Module.KILLAURA},
            {Module.FLY, Module.NOFALL, Module.SPRINT},
            {Module.FULLBRIGHT, Module.FREECAM},
            {Module.CHUNKFINDER, Module.PLAYERFINDER}
    };
    private static final int W = 300, H = 176, SIDE = 84, ROW = 24;
    private static int tab; // remembered while the game is open
    private int mx, my;
    private Module open; // module whose settings are shown

    public Menu() { super(Text.literal("Anarchy Client")); }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        mx = mouseX;
        my = mouseY;
        int left = (width - W) / 2, top = (height - H) / 2;

        ctx.fill(left, top, left + W, top + H, 0xF0120B1C);          // panel
        ctx.fill(left, top, left + SIDE, top + H, 0xFF1C1030);       // sidebar
        ctx.fill(left, top, left + W, top + 2, 0xFFAA00FF);          // accent
        ctx.drawTextWithShadow(textRenderer, "ANARCHY", left + 10, top + 12, 0xFFCC66FF);

        for (int i = 0; i < TABS.length; i++) {
            int y = top + 32 + i * ROW;
            if (i == tab) ctx.fill(left, y, left + SIDE, y + 20, 0xFF3A1F5C);
            if (i == tab) ctx.fill(left, y, left + 3, y + 20, 0xFFAA00FF);
            ctx.drawTextWithShadow(textRenderer, TABS[i], left + 12, y + 6,
                    i == tab ? 0xFFFFFFFF : 0xFFAA99BB);
        }

        int x = left + SIDE + 10, right = left + W - 10;
        int y = top + 12;
        if (open != null) {
            row(ctx, x, y, right, "< " + open.label + " settings");
            for (Setting set : Settings.of(open)) {
                y += ROW;
                row(ctx, x, y, right, set.name);
                if (set.toggle) toggle(ctx, right, y, set.on());
                else stepper(ctx, right, y, set.text());
            }
            return;
        }
        for (Module m : MODULES[tab]) {
            ctx.fill(x, y, right, y + 20, 0xFF231538);
            ctx.drawTextWithShadow(textRenderer, m.label, x + 8, y + 6, 0xFFFFFFFF);
            ctx.drawTextWithShadow(textRenderer, "...", right - 46, y + 6, 0xFFAA99BB);
            toggle(ctx, right, y, m.on);
            y += ROW;
        }
        if (tab == 2) { // swing speed lives under Visuals
            row(ctx, x, y, right, "Swing speed %");
            stepper(ctx, right, y, String.valueOf(Swing.percent));
        }
        ctx.drawTextWithShadow(textRenderer, "Right-click: settings", left + SIDE + 10,
                top + H - 14, 0xFF776688);
    }

    private void row(DrawContext ctx, int x, int y, int right, String label) {
        ctx.fill(x, y, right, y + 20, 0xFF231538);
        ctx.drawTextWithShadow(textRenderer, label, x + 8, y + 6, 0xFFFFFFFF);
    }

    private void toggle(DrawContext ctx, int right, int y, boolean on) {
        int sx = right - 32;
        ctx.fill(sx, y + 5, sx + 24, y + 15, on ? 0xFFAA00FF : 0xFF55475F);
        int knob = on ? sx + 15 : sx + 1;
        ctx.fill(knob, y + 6, knob + 8, y + 14, 0xFFFFFFFF);
    }

    private void stepper(DrawContext ctx, int right, int y, String value) {
        ctx.drawTextWithShadow(textRenderer, "-", right - 54, y + 6, 0xFFCC66FF);
        ctx.drawCenteredTextWithShadow(textRenderer, value, right - 30, y + 6, 0xFFFFFFFF);
        ctx.drawTextWithShadow(textRenderer, "+", right - 10, y + 6, 0xFFCC66FF);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0 && click.button() != 1) return false;
        int left = (width - W) / 2, top = (height - H) / 2;

        for (int i = 0; i < TABS.length; i++) {
            if (over(left, top + 32 + i * ROW, SIDE)) {
                tab = i;
                open = null;
                return true;
            }
        }
        int x = left + SIDE + 10, right = left + W - 10;
        int y = top + 12;
        if (open != null) {
            if (over(x, y, right - x)) open = null;
            else for (Setting set : Settings.of(open)) {
                y += ROW;
                if (set.toggle && over(x, y, right - x)) set.change(set.on() ? -1 : 1);
                if (!set.toggle && over(right - 60, y, 18)) set.change(-1);
                if (!set.toggle && over(right - 18, y, 18)) set.change(1);
            }
            return true;
        }
        for (Module m : MODULES[tab]) {
            if (over(x, y, right - x)) {
                if (click.button() == 1) {
                    open = m;
                    return true;
                }
                m.on = !m.on;
                if (!m.on) AnarchyClient.disable(m, client);
                return true;
            }
            y += ROW;
        }
        if (tab == 2) {
            if (over(right - 60, y, 18)) Swing.percent = Math.max(0, Swing.percent - 10);
            if (over(right - 18, y, 18)) Swing.percent = Math.min(100, Swing.percent + 10);
        }
        return true;
    }

    private boolean over(int x, int y, int w) {
        return mx >= x && mx < x + w && my >= y && my < y + 20;
    }

    @Override
    public boolean shouldPause() { return false; }
}
