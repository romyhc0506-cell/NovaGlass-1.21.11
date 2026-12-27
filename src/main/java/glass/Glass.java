package glass;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class Glass {
    /** Drawn in real screen pixels (not GUI pixels), so corners stay smooth at any GUI scale. */
    @SuppressWarnings("deprecation")
    public static void round(DrawContext c, int gx, int gy, int gw, int gh, int radius, int color) {
        float k = (float) MinecraftClient.getInstance().getWindow().getScaleFactor();
        int x = Math.round(gx * k), y = Math.round(gy * k), w = Math.round(gw * k), h = Math.round(gh * k);
        int r = Math.min(Math.round(radius * k), Math.min(w, h) / 2);
        c.getMatrices().pushMatrix();
        c.getMatrices().scale(1 / k, 1 / k);
                // rows with the same inset are merged into one rectangle
            for (int i = 0; i < r; ) {
                int in = inset(r, i), end = i + 1;
                while (end < r && inset(r, end) == in) end++;
                c.fill(x + in, y + i, x + w - in, y + end, color);
                c.fill(x + in, y + h - end, x + w - in, y + h - i, color);
                for (; i < end; i++) {
                    double d = r - i - .5, edge = r - Math.sqrt(r * r - d * d);
                    int soft = ((int) ((color >>> 24) * (in - edge)) << 24) | (color & 0xFFFFFF);
                    if (in > 0 && (soft >>> 24) > 3) {
                        int top = y + i, bottom = y + h - i - 1;
                        c.fill(x + in - 1, top, x + in, top + 1, soft);
                        c.fill(x + w - in, top, x + w - in + 1, top + 1, soft);
                        c.fill(x + in - 1, bottom, x + in, bottom + 1, soft);
                        c.fill(x + w - in, bottom, x + w - in + 1, bottom + 1, soft);
                    }
                }
            }
            c.fill(x, y + r, x + w, y + h - r, color);
        c.getMatrices().popMatrix();
    }

    private static int inset(int r, int row) {
        double d = r - row - .5;
        return (int) Math.ceil(r - Math.sqrt(r * r - d * d));
    }

    public static void panel(DrawContext c, int x, int y, int w, int h) { panel(c, x, y, w, h, Config.alpha + 100); }

    public static void panel(DrawContext c, int x, int y, int w, int h, int a) {
        if (Config.on("Shadow")) round(c, x - 1, y + 1, w + 2, h + 2, 7, 0x38000000);
        round(c, x, y, w, h, 5, (Math.min(a, 245) << 24) | Config.bg());
    }
}
