package glass;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.EntityHitResult;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public final class Hud {
    private static final DateTimeFormatter HM = DateTimeFormatter.ofPattern("HH:mm");
    private static final Deque<Long> clicks = new ArrayDeque<>();
    private static boolean wasAttack;
    private static float slotX = -1;
    private static long lastFrameNanos, frameWindowStartNanos;
    private static float frameTimeMs, smoothedFrameTimeMs, peakFrameTimeMs;
    private static long basicHudCacheAt;
    private static net.minecraft.entity.player.PlayerEntity cachedHudPlayer;
    private static String cachedCoordinates = "XYZ 0 0 0", cachedDirection = "Facing north";
    private static String cachedSpeed = "0.0 b/s", cachedFrameTime = "Frame -- ms";
    private static int cachedPing = -1;
    private static long potionCacheAt;
    private static net.minecraft.entity.player.PlayerEntity potionCachePlayer;
    private static List<String[]> potionCache = List.of();
    static final Map<String, int[]> SIZE = new HashMap<>();
    static final EquipmentSlot[] ARMOR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public static float frameTimeMs() { return frameTimeMs; }
    public static float smoothedFrameTimeMs() { return smoothedFrameTimeMs; }
    public static float peakFrameTimeMs() { return peakFrameTimeMs; }

    private static void updateBasicHudCache(MinecraftClient mc, long now) {
        if (cachedHudPlayer == mc.player && now - basicHudCacheAt < 100) return;
        cachedHudPlayer = mc.player;
        basicHudCacheAt = now;
        cachedCoordinates = String.format(Locale.ROOT, "XYZ %d %d %d", mc.player.getBlockX(), mc.player.getBlockY(), mc.player.getBlockZ());
        cachedDirection = "Facing " + mc.player.getHorizontalFacing().asString();
        double dx = mc.player.getX() - mc.player.lastX, dz = mc.player.getZ() - mc.player.lastZ;
        cachedSpeed = String.format(Locale.ROOT, "%.1f b/s", Math.sqrt(dx * dx + dz * dz) * 20);
        cachedFrameTime = smoothedFrameTimeMs > 0
                ? String.format(Locale.ROOT, "Frame %.1f ms", smoothedFrameTimeMs) : "Frame -- ms";
        var handler = mc.getNetworkHandler();
        var entry = handler == null ? null : handler.getPlayerListEntry(mc.player.getUuid());
        cachedPing = entry == null ? -1 : entry.getLatency();
    }

    private static void sampleFrameTime() {
        long now = System.nanoTime();
        if (frameWindowStartNanos == 0 || now - frameWindowStartNanos >= 1_000_000_000L) {
            frameWindowStartNanos = now;
            peakFrameTimeMs = frameTimeMs;
        }
        if (lastFrameNanos != 0) {
            float delta = (now - lastFrameNanos) / 1_000_000f;
            if (delta >= 0 && delta < 1000) {
                frameTimeMs = delta;
                smoothedFrameTimeMs = smoothedFrameTimeMs <= 0 ? delta : smoothedFrameTimeMs * 0.82f + delta * 0.18f;
                peakFrameTimeMs = Math.max(peakFrameTimeMs, delta);
            }
        }
        lastFrameNanos = now;
    }

    private static List<String[]> potionRows(MinecraftClient mc, long now) {
        if (potionCachePlayer != mc.player || now - potionCacheAt >= 250) {
            potionCachePlayer = mc.player;
            potionCacheAt = now;
            List<String[]> rows = new ArrayList<>();
            for (StatusEffectInstance effect : mc.player.getStatusEffects()) {
                int sec = effect.getDuration() / 20;
                rows.add(new String[]{
                        effect.getEffectType().value().getName().getString() + " " + (effect.getAmplifier() + 1),
                        effect.isInfinite() ? "∞" : String.format(Locale.ROOT, "%d:%02d", sec / 60, sec % 60)
                });
            }
            potionCache = rows;
        }
        return potionCache;
    }

    public static void render(DrawContext c) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (Config.off || mc.player == null || mc.world == null || mc.options.hudHidden || mc.getDebugHud().shouldShowDebugHud()) return;
        sampleFrameTime();
        int w = c.getScaledWindowWidth(), h = c.getScaledWindowHeight();

        SIZE.clear();
        long now = System.currentTimeMillis();
        updateBasicHudCache(mc, now);
        boolean attack = mc.options.attackKey.isPressed();
        if (attack && !wasAttack) clicks.add(now);
        wasAttack = attack;
        while (!clicks.isEmpty() && now - clicks.peek() > 1000) clicks.poll();

        int y = 4;
        if (Config.on("Watermark")) bar(c, mc, w);
        if (!Config.on("Watermark") && Config.on("FPS")) y = plate(c, mc, "FPS", "FPS " + mc.getCurrentFps(), 4, y);
        if (Config.on("FrameTime")) y = plate(c, mc, "FrameTime", cachedFrameTime, 4, y);
        if (!Config.on("Watermark") && Config.on("Ping") && cachedPing >= 0)
            y = plate(c, mc, "Ping", "Ping " + cachedPing + " ms", 4, y);
        if (Config.on("Coordinates")) y = plate(c, mc, "Coordinates", cachedCoordinates, 4, y);
        if (Config.on("Direction")) y = plate(c, mc, "Direction", cachedDirection, 4, y);
        if (Config.on("Speed")) y = plate(c, mc, "Speed", cachedSpeed, 4, y);
        if (!Config.on("Watermark") && Config.on("Clock")) y = plate(c, mc, "Clock", LocalTime.now().format(HM), 4, y);
        if (Config.on("CPS")) plate(c, mc, "CPS", "CPS " + clicks.size(), 4, y);

        Fx.overlay(c, mc, w, h);
        More.draw(c, mc, w, h);
        News.draw(c, mc, w, h);
        Fifteen.draw(c, mc, w, h);
        info(c, mc, h);
        CombatFeed.draw(c, mc, w, h);
        drawToast(c, mc, w, h);
        VisualEffects.renderTotem(c);
        if (Config.on("Keystrokes")) {
            var o = mc.options;
            int bx = 4, by = h - 90;
            key(c, mc, "W", bx + 22, by, 20, o.forwardKey.isPressed());
            key(c, mc, "A", bx, by + 22, 20, o.leftKey.isPressed());
            key(c, mc, "S", bx + 22, by + 22, 20, o.backKey.isPressed());
            key(c, mc, "D", bx + 44, by + 22, 20, o.rightKey.isPressed());
            key(c, mc, "LMB", bx, by + 44, 31, o.attackKey.isPressed());
            key(c, mc, "RMB", bx + 33, by + 44, 31, o.useKey.isPressed());
            key(c, mc, "SPACE", bx, by + 66, 64, o.jumpKey.isPressed());
        }
        if (Config.on("ArmorHUD")) {
            int ay = h / 2 - 40;
            for (int i = 3; i >= 0; i--) {
                ItemStack s = mc.player.getEquippedStack(ARMOR[3 - i]);
                if (s.isEmpty()) continue;
                Glass.panel(c, w - 24, ay, 20, 20);
                c.drawItem(s, w - 22, ay + 2);
                c.drawStackOverlay(mc.textRenderer, s, w - 22, ay + 2);
                if (Config.on("Durability") && s.isDamageable()) {
                    int left = 100 * (s.getMaxDamage() - s.getDamage()) / s.getMaxDamage();
                    String t = left + "%";
                    c.drawText(mc.textRenderer, t, w - 28 - mc.textRenderer.getWidth(t), ay + 6, left < 15 ? 0xFFFF5050 : -1, true);
                }
                ay += 22;
            }
        }
        if (Config.on("PotionHUD")) {
            List<String[]> rows = potionRows(mc, now);
            if (!rows.isEmpty()) list(c, mc, "Potions", "Зелья", rows, 6, h / 2 - 70);
        }
        List<String[]> binds = new ArrayList<>();
        for (int i = 0; i < 5; i++)
            if (Config.keys[i] > 0) binds.add(new String[]{Config.cmds[i],
                    net.minecraft.client.util.InputUtil.Type.KEYSYM.createFromCode(Config.keys[i]).getLocalizedText().getString()});
        if (!binds.isEmpty()) list(c, mc, "Binds", "Бинды", binds, w - 130, h / 2 - 70);
        if (Config.on("TargetHUD") && mc.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity t && !(t instanceof net.minecraft.entity.player.PlayerEntity) && !t.isInvisible()) {
            int tx = w / 2 + 12, ty = h / 2 + 12;
            float hp = Math.max(0, Math.min(1, t.getHealth() / t.getMaxHealth()));
            Glass.panel(c, tx, ty, 120, 34);
            c.drawText(mc.textRenderer, mc.textRenderer.trimToWidth(t.getName().getString(), 108), tx + 6, ty + 6, -1, true);
            c.drawText(mc.textRenderer, String.format("HP %.1f", t.getHealth()), tx + 6, ty + 17, -1, false);
            c.fill(tx + 6, ty + 28, tx + 114, ty + 30, 0x60000000);
            c.fill(tx + 6, ty + 28, tx + 6 + (int) (108 * hp), ty + 30, Config.accent());
        }
        if (Config.on("TargetHUD")) Extras.card(c, mc, w / 2 - 65, 28);
        if (Config.on("GlassHotbar") && !mc.player.isSpectator()) hotbar(c, mc, w, h);
        if (Config.on("Crosshair") && mc.options.getPerspective().isFirstPerson()) {
            int cx = w / 2, cy = h / 2, col = Config.accent();
            float cd = mc.player.getAttackCooldownProgress(0);
            if (cd < 1) { c.fill(cx - 6, cy + 10, cx + 7, cy + 12, 0x80000000); c.fill(cx - 6, cy + 10, cx - 6 + (int) (13 * cd), cy + 12, col); }
            int len = Plus.num("Crosshair", "len"), gap = Plus.num("Crosshair", "gap"), th = Plus.num("Crosshair", "thick");
            c.fill(cx - gap - len, cy, cx - gap, cy + th, col);
            c.fill(cx + gap + th, cy, cx + gap + th + len, cy + th, col);
            c.fill(cx, cy - gap - len, cx + th, cy - gap, col);
            c.fill(cx, cy + gap + th, cx + th, cy + gap + th + len, col);
        }
    }

    private static void hotbar(DrawContext c, MinecraftClient mc, int w, int h) {
        int[] pos = Config.POS.getOrDefault("Hotbar", new int[]{w / 2 - 94, h - 25});
        int x = Config.clampX(pos[0], 188, w), y = Config.clampX(pos[1], 25, h);
        SIZE.put("Hotbar", new int[]{x, y, 188, 25});
                Glass.panel(c, x, y, 188, 25, 225);
        int sel = mc.player.getInventory().getSelectedSlot();
        float target = x + 4 + sel * 20;
        slotX = slotX < 0 ? target : slotX + (target - slotX) * .35f;
        c.fill((int) slotX - 1, y + 3, (int) slotX + 21, y + 23, 0x50FFFFFF);
        c.fill((int) slotX + 2, y + 21, (int) slotX + 18, y + 23, Config.accent());
        for (int i = 0; i < 9; i++) {
            ItemStack s = mc.player.getInventory().getMainStacks().get(i);
            int ix = x + 6 + i * 20;
            c.drawItem(s, ix, y + 5);
            c.drawStackOverlay(mc.textRenderer, s, ix, y + 5);
        }
        ItemStack off = mc.player.getOffHandStack();
        if (!off.isEmpty()) {
            Glass.panel(c, x - 27, y, 24, 25, 225);
            c.drawItem(off, x - 23, y + 5);
            c.drawStackOverlay(mc.textRenderer, off, x - 23, y + 5);
        }
    }

    private static long started = System.currentTimeMillis();
    private static String death;

    static void reset() {
        death = null;
        clicks.clear();
        slotX = -1;
        potionCachePlayer = null;
        potionCache = List.of();
        potionCacheAt = 0;
        lastFrameNanos = 0;
        frameWindowStartNanos = 0;
        frameTimeMs = peakFrameTimeMs = 0;
        SIZE.clear();
    }

    private static void info(DrawContext c, MinecraftClient mc, int h) {
        var p = mc.player;
        if (p.getHealth() <= 0) death = p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ();
        int y = h / 2 - 10;
        if (Config.on("Memory")) {
            Runtime r = Runtime.getRuntime();
            y = plate(c, mc, "Memory", Config.t("ОЗУ ", "RAM ") + (r.totalMemory() - r.freeMemory()) / 1048576 + " / " + r.maxMemory() / 1048576 + " MB", 4, y);
        }
        if (Config.on("Session")) {
            long s = (System.currentTimeMillis() - started) / 1000;
            y = plate(c, mc, "Session", Config.t("В игре ", "Session ") + String.format("%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60), 4, y);
        }
        if (Config.on("Nether")) {
            boolean nether = mc.world.getRegistryKey() == net.minecraft.world.World.NETHER;
            double k = nether ? 8 : .125;
            y = plate(c, mc, "Nether", (nether ? Config.t("Обычный ", "Overworld ") : Config.t("Незер ", "Nether "))
                    + (int) Math.floor(p.getX() * k) + " " + (int) Math.floor(p.getZ() * k), 4, y);
        }
        if (Config.on("Totems")) {
            int n = p.getOffHandStack().isOf(net.minecraft.item.Items.TOTEM_OF_UNDYING) ? 1 : 0;
            for (ItemStack s : p.getInventory().getMainStacks()) if (s.isOf(net.minecraft.item.Items.TOTEM_OF_UNDYING)) n += s.getCount();
            y = plate(c, mc, "Totems", Config.t("Тотемы ", "Totems ") + n, 4, y);
        }
        if (Config.on("Death") && death != null) plate(c, mc, "Death", Config.t("Смерть ", "Death ") + death, 4, y);
    }

    private static String toast = "";
    private static long toastAt;

    public static void toast(String text) { toast = text; toastAt = System.currentTimeMillis(); }

    private static void drawToast(DrawContext c, MinecraftClient mc, int w, int h) {
        long age = System.currentTimeMillis() - toastAt;
        if (age > 1800) return;
        int tw = mc.textRenderer.getWidth(toast) + 20;
        float out = Math.max(Math.max(0, 1 - age / 200f), Math.max(0, (age - 1600) / 200f));
        int x = w - tw - 6 + (int) (out * (tw + 6));
        Glass.panel(c, x, h - 52, tw, 20);
        c.fill(x + 6, h - 47, x + 8, h - 37, Config.accent());
        c.drawText(mc.textRenderer, toast, x + 13, h - 46, -1, false);
    }

    private static void bar(DrawContext c, MinecraftClient mc, int w) {
        var e = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        String[] parts = {"NOVA", Config.on("HideNick") ? "Игрок" : mc.player.getName().getString(), mc.getCurrentFps() + " FPS",
                (cachedPing < 0 ? 0 : cachedPing) + " ms", LocalTime.now().format(HM)};
        int total = 8;
        for (String s : parts) total += mc.textRenderer.getWidth(s) + 12;
        int width = total;
        int[] p = Config.POS.getOrDefault("Bar", new int[]{(w - width) / 2, 4});
        int px = Config.clampX(p[0], total, w);
        SIZE.put("Bar", new int[]{px, p[1], total, 18});
        Glass.panel(c, px, p[1], total, 18);
        int x = px + 10;
        for (int i = 0; i < parts.length; i++) {
            c.drawText(mc.textRenderer, parts[i], x, p[1] + 5, i == 0 ? Config.accent() : -1, false);
            x += mc.textRenderer.getWidth(parts[i]) + 12;
        }
    }

    private static void list(DrawContext c, MinecraftClient mc, String id, String title, List<String[]> rows, int dx, int dy) {
        int[] saved = Config.POS.getOrDefault(id, new int[]{dx, dy});
        int[] p = {Config.clampX(saved[0], 124, c.getScaledWindowWidth()), Config.clampX(saved[1], 20 + rows.size() * 12, c.getScaledWindowHeight())};
        SIZE.put(id, new int[]{p[0], p[1], 124, 20 + rows.size() * 12});
        Glass.panel(c, p[0], p[1], 124, 20 + rows.size() * 12);
        c.drawText(mc.textRenderer, title, p[0] + 8, p[1] + 6, Config.accent(), false);
        int y = p[1] + 19;
        for (String[] r : rows) {
            int rw = mc.textRenderer.getWidth(r[1]);
            c.drawText(mc.textRenderer, mc.textRenderer.trimToWidth(r[0], 100 - rw), p[0] + 8, y, -1, false);
            c.drawText(mc.textRenderer, r[1], p[0] + 116 - rw, y, 0xFF9999AA, false);
            y += 12;
        }
    }

    static int plate(DrawContext c, MinecraftClient mc, String id, String s, int x, int y) {
        int[] p = Config.POS.getOrDefault(id, new int[]{x, y});
        float k = Config.SCALE.getOrDefault(id, 1f);
        if (!Float.isFinite(k)) k = 1f;
        k = Math.max(.5f, Math.min(2f, k));
        int bw = Math.max(1, Math.round((mc.textRenderer.getWidth(s) + 10) * k));
        int bh = Math.max(1, Math.round(13 * k));
        int px = Config.clampX(p[0], bw, c.getScaledWindowWidth()), py = Config.clampX(p[1], bh, c.getScaledWindowHeight());
        SIZE.put(id, new int[]{px, py, bw, bh});
        c.getMatrices().pushMatrix();
        c.getMatrices().translate(px, py);
        c.getMatrices().scale(k, k);
        line(c, mc, s, 0, 0);
        c.getMatrices().popMatrix();
        return y + 15;
    }

    private static int line(DrawContext c, MinecraftClient mc, String s, int x, int y) {
        Glass.panel(c, x, y, mc.textRenderer.getWidth(s) + 10, 13);
        c.drawText(mc.textRenderer, s, x + 5, y + 3, -1, true);
        return y + 15;
    }

    private static void key(DrawContext c, MinecraftClient mc, String s, int x, int y, int w, boolean down) {
        Glass.panel(c, x, y, w, 20, down ? 220 : Config.alpha);
        c.drawText(mc.textRenderer, s, x + (w - mc.textRenderer.getWidth(s)) / 2, y + 6, down ? Config.accent() : -1, true);
    }
}
