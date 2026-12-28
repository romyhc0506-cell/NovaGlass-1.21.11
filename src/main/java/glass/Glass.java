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

        // Radius-based clipped corners keep the three-draw path while making cards visibly softer.
        int cap = r;
        if (h <= cap * 2) {
            c.fill(x, y, x + w, y + h, color);
            return;
        }
        c.fill(x + cap, y, x + w - cap, y + cap, color);
        c.fill(x, y + cap, x + w, y + h - cap, color);
        c.fill(x + cap, y + h - cap, x + w - cap, y + h, color);
    }

    /** Restrained glass edge for major panels only. */
    public static void frame(DrawContext c, int x, int y, int w, int h, int color) {
        if (w < 8 || h < 8) return;
        int rgb = color & 0x00FFFFFF;
        c.fill(x + 4, y, x + w - 4, y + 1, 0xAA000000 | rgb);
        c.fill(x + 1, y + 4, x + 2, y + h - 4, 0x44000000 | rgb);
        c.fill(x + w - 2, y + 4, x + w - 1, y + h - 4, 0x44000000 | rgb);
        c.fill(x + 4, y + h - 1, x + w - 4, y + h, 0x33000000 | rgb);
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
