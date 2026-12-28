package glass;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import net.minecraft.world.LightType;
import java.lang.management.ManagementFactory;

/** Extra effects, FPS graph and the custom F3 panel. */
public final class Fx {
    private static final int[] fps = new int[60];
    private static int ticks, deaths;
    private static boolean wasGround = true, dead;
    private static long sampleMs, sampleTime;
    private static double tps = 20, cpu;
    private static String deathPos = "";

    private static void dot(MinecraftClient mc, ParticleEffect e, double x, double y, double z) {
        ParticleBudget.add(mc.world, e, false, false, x, y, z, 0, 0, 0);
    }

    static void reset() { deaths = 0; dead = false; deathPos = ""; sampleMs = 0; tps = 20; wasGround = true; }

    static void tick(MinecraftClient mc, ParticleEffect e) {
        var p = mc.player;
        double x = p.getX(), y = p.getY(), z = p.getZ();
        boolean third = !mc.options.getPerspective().isFirstPerson();
        ticks++;
        if (ticks % 2 == 0) { System.arraycopy(fps, 1, fps, 0, 59); fps[59] = mc.getCurrentFps(); }
        long now = System.currentTimeMillis();
        if (now - sampleMs >= 10000) {
            long t = mc.world.getTime();
            if (sampleMs > 0 && now - sampleMs < 15000) tps = Math.max(0, Math.min(20, (t - sampleTime) * 1000.0 / (now - sampleMs)));
            sampleMs = now;
            sampleTime = t;
        }
        if (ticks % 20 == 0 && (Config.on("FpsGraph") || Config.on("MyF3")) && ManagementFactory.getOperatingSystemMXBean() instanceof com.sun.management.OperatingSystemMXBean os)
            cpu = Math.max(0, os.getProcessCpuLoad() * 100);
        if (Config.on("SwordTrail") && p.handSwinging && ticks % (mc.getCurrentFps() < 40 ? 2 : 1) == 0) {
            double yaw = Math.toRadians(p.getYaw() + 60 - 120 * p.getHandSwingProgress(1));
            double k = Plus.num("SwordTrail", "radius") / 100.0;
            int n = Plus.num("SwordTrail", "count");
            for (int i = 0; i < n; i++) {
                double r = (1.2 + i * .9 / n) * k;
                dot(mc, e, x - Math.sin(yaw) * r, y + 1.1, z + Math.cos(yaw) * r);
            }
        }
        if (Config.on("ChinaHat") && third && ticks % (mc.getCurrentFps() < 40 ? 6 : 3) == 0)
            for (int ring = 1; ring <= 3; ring++)
                for (int i = 0; i < ring * 7; i++) {
                    double a = i * Math.PI * 2 / (ring * 7);
                    dot(mc, e, x + Math.cos(a) * ring * .2, y + p.getHeight() + .35 - ring * .09, z + Math.sin(a) * ring * .2);
                }
        if (Config.on("Aura") && (third || Plus.val("Aura", "first").equals("да")) && ticks % (mc.getCurrentFps() < 40 ? 2 : 1) == 0) {
            int n = Plus.num("Aura", "count");
            double r = Plus.num("Aura", "radius") / 100.0;
            for (int i = 0; i < n; i++) {
                double a = ticks * .1 * Plus.num("Aura", "speed") + i * Math.PI * 2 / n;
                dot(mc, e, x + Math.cos(a) * r, y + 1 + Math.sin(a * 2) * .4, z + Math.sin(a) * r);
            }
        }
        if (Config.on("LandWave") && !wasGround && p.isOnGround()) {
            int points = mc.getCurrentFps() < 35 ? 20 : 36;
            for (int i = 0; i < points; i++) {
                double a = i * Math.PI * 2 / points;
                dot(mc, e, x + Math.cos(a) * 1.4, y + .05, z + Math.sin(a) * 1.4);
            }
        }
        wasGround = p.isOnGround();
        if (Config.on("LowHpSmoke") && p.getHealth() < 7 && third && ticks % 4 == 0) dot(mc, ParticleTypes.SMOKE, x, y + 1, z);
        if (p.getHealth() <= 0 && !dead) {
            deaths++;
            deathPos = p.getBlockX() + " " + p.getBlockY() + " " + p.getBlockZ();
        }
        dead = p.getHealth() <= 0;
        if (Config.on("BreakRemind") && ticks % 72000 == 0) p.sendMessage(Text.literal("Час в игре, сделай перерыв"), false);
    }

    static void overlay(DrawContext c, MinecraftClient mc, int w, int h) {
        if (Config.on("Vignette")) {
            c.fillGradient(0, 0, w, h / 3, 0x90000000, 0);
            c.fillGradient(0, h - h / 3, w, h, 0, 0x90000000);
        }
        if (Config.on("Cinema")) {
            c.fill(0, 0, w, h / 12, 0xFF000000);
            c.fill(0, h - h / 12, w, h, 0xFF000000);
        }
        if (Config.on("DeathPoint") && deaths > 0)
            c.drawText(mc.textRenderer, "Смерть " + deaths + ": " + deathPos, w / 2 - 60, 56, Config.accent(), true);
        if (Config.on("FpsGraph")) {
            int x = w - 132, y = h - 74;
            Glass.panel(c, x, y, 128, 48);
            int max = 1;
            for (int v : fps) max = Math.max(max, v);
            for (int i = 0; i < 60; i++) c.fill(x + 4 + i * 2, y + 44 - fps[i] * 26 / max, x + 5 + i * 2, y + 44, Config.accent());
            c.drawText(mc.textRenderer, String.format("FPS %d  CPU %.0f%%  TPS %.1f", mc.getCurrentFps(), cpu, tps), x + 4, y + 5, -1, true);
        }
    }

    public static void debug(DrawContext c, MinecraftClient mc) {
        var p = mc.player;
        var pos = p.getBlockPos();
        Runtime r = Runtime.getRuntime();
        String[] rows = {
                "FPS " + mc.getCurrentFps(), String.format("TPS ≈ %.1f", tps), String.format("CPU %.0f%%", cpu),
                "Память " + (r.totalMemory() - r.freeMemory()) / 1048576 + " / " + r.maxMemory() / 1048576 + " МБ",
                "XYZ " + pos.getX() + " " + pos.getY() + " " + pos.getZ(),
                "Чанк " + (pos.getX() >> 4) + " " + (pos.getZ() >> 4),
                "Сторона " + p.getHorizontalFacing().asString(),
                "Биом " + mc.world.getBiome(pos).getKey().map(k -> k.getValue().getPath()).orElse("?"),
                "Свет " + mc.world.getLightLevel(LightType.BLOCK, pos),
                "День " + mc.world.getTimeOfDay() / 24000};
        Glass.panel(c, 4, 4, 160, 26 + rows.length * 11);
        c.drawText(mc.textRenderer, "NOVA F3", 12, 11, Config.accent(), false);
        for (int i = 0; i < rows.length; i++) c.drawText(mc.textRenderer, rows[i], 12, 25 + i * 11, -1, true);
    }
}
