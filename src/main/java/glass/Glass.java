package glass;

import net.minecraft.client.gui.DrawContext;
import java.util.HashMap;
import java.util.Map;

/**
 * Lightweight GUI panels.
 *
 * Minecraft 1.21.11 records every DrawContext.fill call as a GUI render command.
 * Drawing rounded corners in physical pixels created hundreds of commands for
 * the HUD every frame. These cached GUI-space scanlines keep the same rounded
 * style with only 2 * radius + 1 fills per panel.
 */
public final class Glass {
    private static final Map<Integer, int[]> INSETS = new HashMap<>();

    private Glass() {}

    public static void round(DrawContext c, int x, int y, int w, int h, int radius, int color) {
        if (w <= 0 || h <= 0) return;

        int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
        if (r == 0) {
            c.fill(x, y, x + w, y + h, color);
            return;
        }

        int[] insets = INSETS.computeIfAbsent(r, Glass::buildInsets);
        for (int i = 0; i < r; i++) {
            int inset = insets[i];
            int left = x + inset;
            int right = x + w - inset;

            // Top and bottom scanlines are symmetric and use one draw each.
            c.fill(left, y + i, right, y + i + 1, color);
            c.fill(left, y + h - i - 1, right, y + h - i, color);
        }

        // The middle of the rounded rectangle is a single solid fill.
        c.fill(x, y + r, x + w, y + h - r, color);
    }

    private static int[] buildInsets(int radius) {
        int[] insets = new int[radius];
        for (int row = 0; row < radius; row++) {
            double d = radius - row - .5;
            insets[row] = (int) Math.ceil(radius - Math.sqrt(radius * radius - d * d));
        }
        return insets;
    }

    public static void panel(DrawContext c, int x, int y, int w, int h) {
        panel(c, x, y, w, h, Config.alpha + 100);
    }

    public static void panel(DrawContext c, int x, int y, int w, int h, int alpha) {
        // Keep the drop shadow, but draw it with one command rather than a second
        // rounded rectangle. The panel covers the inner part of this offset fill.
        if (Config.on("Shadow")) {
            c.fill(x - 1, y + 1, x + w + 1, y + h + 1, 0x30000000);
        }
        round(c, x, y, w, h, 5, (Math.min(alpha, 245) << 24) | Config.bg());
    }
}
