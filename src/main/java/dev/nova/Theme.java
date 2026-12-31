package dev.nova;

import net.minecraft.client.gui.GuiGraphics;

public final class Theme {
    public static final int[] ACCENTS = {0xFF8B7CFF, 0xFF38BDF8, 0xFF34D399, 0xFFF472B6, 0xFFFB923C};
    public static final int PANEL = 0xC0101018, WHITE = 0xFFFFFFFF, GREY = 0xFF9A9AAC;
    public static int accentIndex = 0;
    public static int sizeIndex = 1;
    public static final float[] SIZES = {0.8f, 1f, 1.2f};

    public static int accent() { return ACCENTS[accentIndex]; }

    /** A rectangle with softened corners. */
    public static void box(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 2, y, x + w - 2, y + 1, color);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, color);
        g.fill(x, y + 2, x + w, y + h - 2, color);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
    }
}
