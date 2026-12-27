package glass;

import net.minecraft.client.gui.DrawContext;

/**
 * Low-overhead GUI panels for Minecraft 1.21.11.
 * Each rounded panel is recorded as three GUI fill commands instead of
 * eleven scanline commands, reducing HUD render-command overhead.
 */
public final class Glass {
    private Glass() {}

    public static void round(DrawContext c, int x, int y, int w, int h, int radius, int color) {
        if (w <= 0 || h <= 0) return;

        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        if (r == 0) {
            c.fill(x, y, x + w, y + h, color);
            return;
        }

        // Two-pixel inset caps retain a subtle rounded look with very few draws.
        int cap = Math.min(r, 2);
        if (h <= cap * 2) {
            c.fill(x, y, x + w, y + h, color);
            return;
        }
        c.fill(x + cap, y, x + w - cap, y + cap, color);
        c.fill(x, y + cap, x + w, y + h - cap, color);
        c.fill(x + cap, y + h - cap, x + w - cap, y + h, color);
    }

    public static void panel(DrawContext c, int x, int y, int w, int h) {
        panel(c, x, y, w, h, Config.alpha + 100);
    }

    public static void panel(DrawContext c, int x, int y, int w, int h, int alpha) {
        if (w <= 0 || h <= 0) return;
        if (Config.on("Shadow")) {
            c.fill(x - 1, y + 1, x + w + 1, y + h + 1, 0x30000000);
        }
        round(c, x, y, w, h, 5, (Math.min(alpha, 245) << 24) | Config.bg());
    }
}
