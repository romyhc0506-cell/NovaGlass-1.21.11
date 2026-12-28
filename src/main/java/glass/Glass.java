package glass;

import net.minecraft.client.gui.DrawContext;

/**
 * Low-overhead GUI primitives for NovaGlass.
 *
 * The stepped rounded rectangle uses five horizontal bands instead of a
 * per-pixel scanline loop. This keeps the glass style rounded while limiting
 * draw calls for the many small cards in the module grid.
 */
public final class Glass {
    private static final int PANEL_RADIUS = 9;
    private static final int CARD_RADIUS = 7;

    private Glass() {}

    public static void round(DrawContext c, int x, int y, int w, int h, int radius, int color) {
        if (w <= 0 || h <= 0) return;

        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        if (r == 0) {
            c.fill(x, y, x + w, y + h, color);
            return;
        }

        // Five bands approximate a smooth corner without a costly scanline loop.
        int outer = r;
        int inner = Math.max(0, (int) Math.round(r * 0.58));
        int small = Math.max(0, (int) Math.round(r * 0.22));
        int band = Math.max(1, (r + 2) / 3);
        int middleTop = Math.min(h, band * 2);
        int middleBottom = Math.max(middleTop, h - band * 2);

        c.fill(x + outer, y, x + w - outer, y + band, color);
        if (middleTop > band)
            c.fill(x + inner, y + band, x + w - inner, y + middleTop, color);
        if (middleBottom > middleTop)
            c.fill(x, y + middleTop, x + w, y + middleBottom, color);
        if (h - band > middleBottom)
            c.fill(x + inner, y + middleBottom, x + w - inner, y + h - band, color);
        c.fill(x + outer, y + h - band, x + w - outer, y + h, color);

        // A tiny corner fill softens the stepped transition for small radii.
        if (small > 0 && band > 1) {
            c.fill(x + small, y + band, x + inner, y + band * 2, color);
            c.fill(x + w - inner, y + band, x + w - small, y + band * 2, color);
            c.fill(x + small, y + h - band * 2, x + inner, y + h - band, color);
            c.fill(x + w - inner, y + h - band * 2, x + w - small, y + h - band, color);
        }
    }

    /** Restrained glass edge for major panels only. */
    public static void frame(DrawContext c, int x, int y, int w, int h, int color) {
        if (w < 8 || h < 8) return;
        int rgb = color & 0x00FFFFFF;
        // Low-alpha outer highlight plus a crisp inner edge gives a soft glass rim.
        c.fill(x + 5, y, x + w - 5, y + 1, 0x26000000 | rgb);
        c.fill(x + 4, y + 1, x + w - 4, y + 2, 0x70000000 | rgb);
        c.fill(x + 1, y + 5, x + 2, y + h - 5, 0x38000000 | rgb);
        c.fill(x + w - 2, y + 5, x + w - 1, y + h - 5, 0x38000000 | rgb);
        c.fill(x + 4, y + h - 2, x + w - 4, y + h - 1, 0x28000000 | rgb);
    }

    public static void panel(DrawContext c, int x, int y, int w, int h) {
        panel(c, x, y, w, h, Config.alpha + 100);
    }

    public static void panel(DrawContext c, int x, int y, int w, int h, int alpha) {
        if (w <= 0 || h <= 0) return;
        if (Config.on("Shadow")) {
            c.fill(x - 2, y + 2, x + w + 2, y + h + 2, 0x24000000);
            c.fill(x - 1, y + 1, x + w + 1, y + h + 1, 0x30000000);
        }
        round(c, x, y, w, h, PANEL_RADIUS, (Math.min(alpha, 245) << 24) | Config.bg());
    }

    public static void card(DrawContext c, int x, int y, int w, int h, int color) {
        round(c, x, y, w, h, CARD_RADIUS, color);
    }
}
