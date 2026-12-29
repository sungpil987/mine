package io.github.sungpil987.minerpg.client;

import net.minecraft.client.gui.GuiGraphics;

/** Shared draw primitives; no image or font dependencies. */
public final class RpgPalette {
    public static final int BACK = 0xEE171411, PANEL = 0xFF29221B, GOLD = 0xFFC5A36A,
        TEXT = 0xFFF0E6D2, MUTED = 0xFFB7A795, XP = 0xFF95B66C, MANA = 0xFF678FD3;
    private RpgPalette() {}
    public static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x+w, y+h, GOLD);
        g.fill(x+1, y+1, x+w-1, y+h-1, BACK);
    }
    public static void bar(GuiGraphics g, int x, int y, int w, int h, int value, int max) {
        bar(g, x, y, w, h, value, max, XP);
    }
    public static void bar(GuiGraphics g, int x, int y, int w, int h, int value, int max, int color) {
        g.fill(x, y, x+w, y+h, PANEL);
        int filled = max <= 0 ? w : (int)Math.round(w * Math.max(0, Math.min(1, value/(double)max)));
        if (filled > 0) g.fill(x, y, x+filled, y+h, color);
    }
}
