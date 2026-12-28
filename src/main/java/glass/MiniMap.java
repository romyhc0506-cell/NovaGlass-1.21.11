package glass;

import net.minecraft.block.MapColor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;

/**
 * Cached top-down minimap. Chunk/heightmap reads happen on the client tick,
 * never in the HUD render loop. The render loop only paints the cached pixels.
 */
public final class MiniMap {
    private static final int GRID = 25;
    private static final int PIXEL = 3;
    private static final int STEP = 4;
    private static final int MAP_SIZE = GRID * PIXEL;
    private static int[] colors = new int[GRID * GRID];
    private static int[] sampleColors = new int[GRID * GRID];
    private static final int UNKNOWN = 0xFF202631;
    private static net.minecraft.client.world.ClientWorld cachedWorld;
    private static int centerX, centerZ;
    private static float cachedYaw;
    private static int lastUpdateTick = -1000;
    private static boolean ready, sampling;
    private static int sampleRow, sampleCenterX, sampleCenterZ, samplePlayerY;
    private static float sampleYaw;
    private static net.minecraft.client.world.ClientWorld sampleWorld;

    private MiniMap() { }

    public static void tick(MinecraftClient mc) {
        if (!Config.on("MiniMap") || mc.player == null || mc.world == null) {
            if (mc.world == null || mc.player == null) reset();
            return;
        }
        if (sampling) {
            if (sampleWorld != mc.world) { reset(); return; }
            sampleRows(mc, 5);
            return;
        }
        var player = mc.player;
        int px = player.getBlockX(), pz = player.getBlockZ();
        float yaw = player.getYaw();
        boolean moved = !ready || cachedWorld != mc.world
                || Math.abs(px - centerX) >= 2 || Math.abs(pz - centerZ) >= 2;
        float turn = Math.abs((yaw - cachedYaw + 540.0f) % 360.0f - 180.0f);
        boolean rotated = !ready || turn >= 10.0f;
        long worldTick = mc.world.getTime();
        if (worldTick - lastUpdateTick < 5) return;
        if (!moved && !rotated && worldTick - lastUpdateTick < 10) return;

        lastUpdateTick = (int) worldTick;
        sampleWorld = mc.world;
        sampleCenterX = px;
        sampleCenterZ = pz;
        samplePlayerY = player.getBlockY();
        sampleYaw = yaw;
        sampleRow = 0;
        sampling = true;
        if (!ready) java.util.Arrays.fill(sampleColors, UNKNOWN);
        sampleRows(mc, 5);
    }

    /** Process only five rows (125 columns) per tick to avoid a single-tick scan spike. */
    private static void sampleRows(MinecraftClient mc, int rowBudget) {
        var world = sampleWorld;
        double angle = Math.toRadians(sampleYaw);
        double cos = Math.cos(angle), sin = Math.sin(angle);
        BlockPos.Mutable pos = new BlockPos.Mutable();
        int endRow = Math.min(GRID, sampleRow + rowBudget);
        for (int row = sampleRow; row < endRow; row++) {
            double localZ = (row - GRID / 2.0) * STEP;
            for (int col = 0; col < GRID; col++) {
                double localX = (col - GRID / 2.0) * STEP;
                int wx = sampleCenterX + (int) Math.round(localX * cos + localZ * sin);
                int wz = sampleCenterZ + (int) Math.round(localX * sin - localZ * cos);
                int index = row * GRID + col;
                if (!world.isChunkLoaded(wx >> 4, wz >> 4)) {
                    sampleColors[index] = UNKNOWN;
                    continue;
                }
                int top = world.getTopY(Heightmap.Type.WORLD_SURFACE, wx, wz);
                if (top <= world.getBottomY()) {
                    sampleColors[index] = UNKNOWN;
                    continue;
                }
                pos.set(wx, top - 1, wz);
                var state = world.getBlockState(pos);
                MapColor mapColor = state.getMapColor(world, pos);
                int rgb = mapColor == MapColor.CLEAR ? 0x303844 : mapColor.color;
                int delta = top - samplePlayerY;
                float shade = delta > 10 ? 1.13f : delta < -10 ? .78f : delta > 3 ? 1.06f : delta < -3 ? .90f : 1.0f;
                sampleColors[index] = shade(rgb, shade);
            }
        }
        sampleRow = endRow;
        if (sampleRow >= GRID) {
            int[] previous = colors;
            colors = sampleColors;
            sampleColors = previous;
            cachedWorld = sampleWorld;
            centerX = sampleCenterX;
            centerZ = sampleCenterZ;
            cachedYaw = sampleYaw;
            sampling = false;
            ready = true;
        }
    }

    private static int shade(int rgb, float factor) {
        int r = Math.min(255, (int) (((rgb >> 16) & 255) * factor));
        int g = Math.min(255, (int) (((rgb >> 8) & 255) * factor));
        int b = Math.min(255, (int) ((rgb & 255) * factor));
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    public static void render(DrawContext ctx, MinecraftClient mc, int screenWidth) {
        if (!ready || mc.player == null || mc.world == null || cachedWorld != mc.world) return;
        int x = screenWidth - MAP_SIZE - 14;
        int y = 8;
        int frameW = MAP_SIZE + 12;
        int frameH = MAP_SIZE + 31;

        ctx.fill(x - 2, y - 2, x + frameW + 2, y + frameH + 2, 0xB0080D16);
        ctx.fill(x - 1, y - 1, x + frameW + 1, y + frameH + 1, 0xFF50647C);
        ctx.fill(x, y, x + frameW, y + frameH, 0xE5101722);
        ctx.drawText(mc.textRenderer, "NOVA MAP", x + 5, y + 3, 0xFFE7F3FF, false);
        ctx.drawText(mc.textRenderer, "N", x + MAP_SIZE / 2 + 4, y + 3, 0xFF8FD8FF, false);

        int mapX = x + 6, mapY = y + 15;
        ctx.fill(mapX - 1, mapY - 1, mapX + MAP_SIZE + 1, mapY + MAP_SIZE + 1, 0xFF05080D);
        // Merge adjacent equal pixels into horizontal runs to keep draw calls low.
        for (int row = 0; row < GRID; row++) {
            int col = 0;
            while (col < GRID) {
                int color = colors[row * GRID + col];
                int end = col + 1;
                while (end < GRID && colors[row * GRID + end] == color) end++;
                ctx.fill(mapX + col * PIXEL, mapY + row * PIXEL,
                        mapX + end * PIXEL, mapY + (row + 1) * PIXEL, color);
                col = end;
            }
        }

        // Other players are rendered from the already-synchronized client player list.
        double angle = Math.toRadians(cachedYaw);
        double cos = Math.cos(angle), sin = Math.sin(angle);
        for (PlayerEntity other : mc.world.getPlayers()) {
            if (other == mc.player || other.isSpectator() || !other.isAlive()) continue;
            double dx = other.getX() - centerX, dz = other.getZ() - centerZ;
            int sx = (int) Math.round((dx * cos + dz * sin) / STEP * PIXEL);
            int sy = (int) Math.round((dx * sin - dz * cos) / STEP * PIXEL);
            if (Math.abs(sx) > MAP_SIZE / 2 - 3 || Math.abs(sy) > MAP_SIZE / 2 - 3) continue;
            int mx = mapX + MAP_SIZE / 2 + sx, my = mapY + MAP_SIZE / 2 + sy;
            ctx.fill(mx - 2, my - 2, mx + 3, my + 3, 0xFF18202B);
            ctx.fill(mx - 1, my - 1, mx + 2, my + 2, 0xFFFF6B79);
        }

        int cx = mapX + MAP_SIZE / 2, cy = mapY + MAP_SIZE / 2;
        ctx.fill(cx - 4, cy - 4, cx + 5, cy + 5, 0xFF0A111B);
        ctx.fill(cx - 2, cy - 2, cx + 3, cy + 3, 0xFF66E6FF);
        ctx.fill(cx - 1, cy - 5, cx + 2, cy - 2, 0xFFFFFFFF);

        String coords = centerX + "  " + centerZ;
        ctx.drawText(mc.textRenderer, coords, x + 5, mapY + MAP_SIZE + 5, 0xFFD8E6F2, false);
    }

    public static void reset() {
        ready = false;
        sampling = false;
        sampleRow = 0;
        sampleWorld = null;
        cachedWorld = null;
        lastUpdateTick = -1000;
    }
}
