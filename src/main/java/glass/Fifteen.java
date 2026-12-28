package glass;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.event.client.player.ClientPlayerBlockBreakEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.TridentEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.text.Text;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.*;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public final class Fifteen {
    private static int ticks, level = -1, deaths;
    private static boolean dead;
    private static LivingEntity hit;
    private static float hitHp, damage;
    private static long damageAt, timerEnd;
    private static String alarm = "", note = "";
    private static int[] deathPos;
    private static final List<Entity> PROJECTILE_CACHE = new ArrayList<>();
    private static ClientWorld projectileWorld;
    private static long nextProjectileScan;
    private static long holidayCountdownUpdated;
    private static String holidayCountdown = "";

    private static void say(String s) {
        var p = MinecraftClient.getInstance().player;
        if (p != null) p.sendMessage(Text.literal("[Nova] " + s), false);
    }

    static void init() {
        ClientPlayerBlockBreakEvents.AFTER.register((world, player, pos, state) -> {
            if (Config.on("BreakSparks"))
                for (int i = 0; i < 12; i++)
                    ParticleBudget.add(world, ParticleTypes.CRIT, pos.getX() + Math.random(), pos.getY() + Math.random(), pos.getZ() + Math.random(), 0, .1, 0);
        });
        ClientCommandRegistrationCallback.EVENT.register((d, access) -> d.register(literal("nova")
                .executes(c -> { Plus.toggle(); return 1; })
                .then(literal("perf").executes(c -> Plus.setPerformance(!Config.performanceMode))
                        .then(literal("on").executes(c -> Plus.setPerformance(true)))
                        .then(literal("off").executes(c -> Plus.setPerformance(false))))
                .then(literal("status").executes(c -> Plus.status()))
                .then(literal("help").executes(c -> { say("/nova (toggle), /nova perf [on|off], /nova status, /nova note <text>, /nova timer <1-86400>, /nova alarm HH:mm, /nova calc <expr>, /nova snake, /nova random, /kfg <1-3>, /kfg save <1-3>"); return 1; }))
                .then(literal("note").then(argument("text", StringArgumentType.greedyString()).executes(c -> { note = StringArgumentType.getString(c, "text"); return 1; })))
                .then(literal("timer").then(argument("sec", StringArgumentType.word()).executes(c -> {
                    try {
                        int seconds = Integer.parseInt(StringArgumentType.getString(c, "sec"));
                        if (seconds < 1 || seconds > 86400) say("Таймер: укажи от 1 до 86400 секунд");
                        else { timerEnd = System.currentTimeMillis() + seconds * 1000L; say("Таймер запущен: " + seconds + " с"); }
                    } catch (NumberFormatException e) { say("Пример: /nova timer 90 (от 1 до 86400)"); }
                    return 1;
                })))
                .then(literal("alarm").then(argument("time", StringArgumentType.greedyString()).executes(c -> {
                    String time = StringArgumentType.getString(c, "time").trim();
                    if (!time.matches("([01]?\\d|2[0-3]):[0-5]\\d")) { say("Пример: /nova alarm 18:30"); return 1; }
                    alarm = time.length() == 4 ? "0" + time : time;
                    say("Будильник: " + alarm);
                    return 1;
                })))
                .then(literal("calc").then(argument("expr", StringArgumentType.greedyString()).executes(c -> { say(calc(StringArgumentType.getString(c, "expr"))); return 1; })))
                .then(literal("snake").executes(c -> {
                    var mc = MinecraftClient.getInstance();
                    mc.send(() -> mc.setScreen(new Snake()));
                    return 1;
                }))
                .then(literal("random").executes(c -> { Config.color = (int) (Math.random() * 5); Config.save(); say("Новая тема"); return 1; }))));
    }

    private static String calc(String s) {
        var m = java.util.regex.Pattern.compile("\\s*(-?[\\d.]+)\\s*([-+*/])\\s*(-?[\\d.]+)\\s*").matcher(s);
        try {
            if (!m.matches()) return "Пример: /nova calc 64*27";
            double a = Double.parseDouble(m.group(1)), b = Double.parseDouble(m.group(3));
            if (m.group(2).equals("/") && b == 0) return "На ноль делить нельзя";
            double r = switch (m.group(2)) { case "+" -> a + b; case "-" -> a - b; case "*" -> a * b; default -> a / b; };
            return s + " = " + r;
        } catch (NumberFormatException e) { return "Не понял числа"; }
    }

    static void reset() {
        hit = null;
        deathPos = null;
        level = -1;
        dead = false;
        damageAt = 0;
        PROJECTILE_CACHE.clear();
        ParticleBudget.reset();
        projectileWorld = null;
        nextProjectileScan = 0;
        CombatFeed.reset();
    }

    static void attack(LivingEntity e) { hit = e; hitHp = e.getHealth(); }

    private static void dot(MinecraftClient mc, ParticleEffect e, double x, double y, double z) {
        ParticleBudget.add(mc.world, e, true, false, x, y, z, 0, 0, 0);
    }

    static void tick(MinecraftClient mc, ParticleEffect color) {
        var p = mc.player;
        var r = p.getRandom();
        double x = p.getX(), y = p.getY(), z = p.getZ();
        ticks++;
        if (Config.on("GiftSparkles") && ticks % 12 == 0) {
            double a = ticks * .19;
            dot(mc, ParticleTypes.END_ROD, x + Math.cos(a) * .8, y + 1.0 + Math.sin(a * .7) * .25,
                    z + Math.sin(a) * .8);
        }
        if (Config.on("HolidaySnow") && ticks % 8 == 0)
            dot(mc, ParticleTypes.SNOWFLAKE, x + r.nextDouble() * 2.8 - 1.4,
                    y + 1.8 + r.nextDouble() * .8, z + r.nextDouble() * 2.8 - 1.4);
        boolean arrows = Config.on("ArrowTrail");
        boolean pearls = Config.on("PearlTrail");
        boolean tridents = Config.on("TridentTrail");
        if (arrows || pearls || tridents) {
            long now = System.currentTimeMillis();
            if (projectileWorld != mc.world || now >= nextProjectileScan) {
                projectileWorld = mc.world;
                nextProjectileScan = now + 100;
                PROJECTILE_CACHE.clear();
                for (Entity entity : mc.world.getEntities()) {
                    if (arrows && entity instanceof ArrowEntity
                            || pearls && entity instanceof EnderPearlEntity
                            || tridents && entity instanceof TridentEntity) {
                        PROJECTILE_CACHE.add(entity);
                    }
                }
            }
            for (Entity entity : PROJECTILE_CACHE) {
                if (entity.isRemoved() || entity.getVelocity().lengthSquared() <= .05) continue;
                if (entity instanceof ArrowEntity && arrows
                        || entity instanceof EnderPearlEntity && pearls
                        || entity instanceof TridentEntity && tridents) {
                    dot(mc, color, entity.getX(), entity.getY(), entity.getZ());
                }
            }
        } else if (!PROJECTILE_CACHE.isEmpty()) {
            PROJECTILE_CACHE.clear();
            projectileWorld = null;
            nextProjectileScan = 0;
        }
        if (Config.on("EatFx") && p.isUsingItem() && p.getActiveItem().contains(DataComponentTypes.FOOD) && ticks % 5 == 0)
            dot(mc, ParticleTypes.HEART, x, y + p.getHeight() + .2, z);
        if (Config.on("LevelFx") && level >= 0 && p.experienceLevel > level)
            for (int i = 0; i < 40; i++)
                ParticleBudget.add(mc.world, ParticleTypes.TOTEM_OF_UNDYING, x, y + 1, z, r.nextGaussian() * .3, r.nextGaussian() * .3, r.nextGaussian() * .3);
        level = p.experienceLevel;
        if (hit != null && hit.getHealth() < hitHp) {
            damage = hitHp - hit.getHealth();
            damageAt = System.currentTimeMillis();
            boolean killed = hit.getHealth() <= 0.0f;
            CombatFeed.recordHit(hit.getName().getString(), damage, killed);
            hitHp = hit.getHealth();
            if (killed) hit = null;
        }
        double rx = x + r.nextInt(17) - 8, rz = z + r.nextInt(17) - 8;
        boolean night = mc.world.getTimeOfDay() % 24000 > 13000;
        if (Config.on("ShootingStars") && night && ticks % 40 == 0)
            for (int i = 0; i < 14; i++) dot(mc, ParticleTypes.END_ROD, rx + i * .5, y + 22 - i * .2, rz);
        if (Config.on("CaveDust") && !mc.world.isSkyVisible(p.getBlockPos()) && ticks % 3 == 0) dot(mc, ParticleTypes.WHITE_ASH, rx, y + r.nextInt(4), rz);
        if (Config.on("Bubbles") && p.isSubmergedInWater() && ticks % 3 == 0) dot(mc, ParticleTypes.BUBBLE_POP, x + r.nextGaussian(), y + 1, z + r.nextGaussian());
        if (Config.on("Leaves") && ticks % 4 == 0) dot(mc, new net.minecraft.particle.BlockStateParticleEffect(ParticleTypes.FALLING_DUST,
                net.minecraft.block.Blocks.ORANGE_CONCRETE_POWDER.getDefaultState()), rx, y + 5, rz);
        if (!mc.options.getPerspective().isFirstPerson() && ticks % 3 == 0) cosmetics(mc, color, x, y, z);
        if (p.getHealth() <= 0 && !dead) {
            deathPos = new int[]{p.getBlockX(), p.getBlockY(), p.getBlockZ()};
            if (Config.on("DeathPhrase")) say(new String[]{"Это был тактический респавн.", "Гравитация победила.", "Вещи скучают по тебе.", "Бывает и хуже. Наверное."}[deaths++ % 4]);
        }
        dead = p.getHealth() <= 0;
        if (timerEnd > 0 && System.currentTimeMillis() > timerEnd) { timerEnd = 0; say("Таймер закончился!"); }
        if (!alarm.isEmpty() && LocalTime.now().toString().startsWith(alarm)) { say("Будильник: " + alarm); alarm = ""; }
    }

    private static void cosmetics(MinecraftClient mc, ParticleEffect e, double x, double y, double z) {
        double yaw = Math.toRadians(mc.player.bodyYaw), fx = -Math.sin(yaw), fz = Math.cos(yaw), sx = -fz, sz = fx;
        if (Config.on("GalaxyTrail")) {
            for (int i = 0; i < 2; i++) {
                double back = .35 + i * .24;
                double phase = ticks * .22 + i * 1.7;
                double sway = Math.sin(phase) * .16;
                dot(mc, ParticleTypes.PORTAL, x - fx * back + sx * sway,
                        y + .78 + Math.cos(phase) * .12, z - fz * back + sz * sway);
            }
            if (ticks % 6 == 0) dot(mc, ParticleTypes.END_ROD, x - fx * .55, y + .92, z - fz * .55);
        }
        if (Config.on("CrystalTrail")) {
            for (int i = 0; i < 2; i++) {
                double back = .30 + i * .27;
                double sway = Math.sin(ticks * .18 + i * Math.PI) * .12;
                dot(mc, ParticleTypes.SNOWFLAKE, x - fx * back + sx * sway,
                        y + .72 + i * .12, z - fz * back + sz * sway);
            }
            if (ticks % 5 == 0) dot(mc, ParticleTypes.END_ROD, x - fx * .42, y + .86, z - fz * .42);
        }
        // Wings are rendered by NovaWingsFeatureRenderer as one 3D model.
        // Do not generate the legacy wing particle cloud here.
        if (Config.on("Tail"))
            for (int i = 0; i < 6; i++) {
                double wave = Math.sin(ticks * .2 + i * .6) * i * .04, back = .25 + i * .14;
                dot(mc, e, x - fx * back + sx * wave, y + .8 - i * .06, z - fz * back + sz * wave);
            }
        if (Config.on("Ears"))
            for (int side = -1; side <= 1; side += 2)
                for (int i = 0; i < 3; i++)
                    dot(mc, e, x + sx * side * .22, y + mc.player.getHeight() + .15 + i * .1, z + sz * side * .22);
        if (Config.on("Companion")) {
            double a = ticks * .08;
            dot(mc, ParticleTypes.END_ROD, x + Math.cos(a) * 1.3, y + 2 + Math.sin(a * 3) * .2, z + Math.sin(a) * 1.3);
        }
    }

    static void draw(DrawContext c, MinecraftClient mc, int w, int h) {
        if (Config.on("CineFilter")) {
            c.fillGradient(0, 0, w, h / 3, 0x50301800, 0);
            c.fillGradient(0, h - h / 3, w, h, 0, 0x50001830);
        }
        long age = System.currentTimeMillis() - damageAt;
        if (Config.on("DamageNumbers") && age < 900)
            c.drawText(mc.textRenderer, String.format("-%.1f", damage), w / 2 + 14, h / 2 - 8 - (int) (age / 60), 0xFFFF5050, true);
        if (Config.on("DeathArrow") && deathPos != null) {
            double dx = deathPos[0] - mc.player.getX(), dz = deathPos[2] - mc.player.getZ();
            float turn = net.minecraft.util.math.MathHelper.wrapDegrees((float) Math.toDegrees(Math.atan2(-dx, dz)) - mc.player.getYaw());
            String arrow = new String[]{"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"}[Math.floorMod(Math.round(turn / 45), 8)];
            c.drawCenteredTextWithShadow(mc.textRenderer, arrow + " смерть " + (int) Math.hypot(dx, dz) + " м", w / 2, 40, Config.accent());
        }
        if (Config.on("NewYearCountdown")) {
            long now = System.currentTimeMillis();
            if (now - holidayCountdownUpdated >= 1000 || holidayCountdown.isEmpty()) {
                holidayCountdownUpdated = now;
                holidayCountdown = HolidayCountdown.format(LocalDateTime.now());
            }
            String label = Config.t("До Нового года: ", "New Year in: ") + holidayCountdown;
            int width = mc.textRenderer.getWidth(label) + 18;
            int left = (w - width) / 2;
            c.fill(left, h - 34, left + width, h - 14, 0xB0101820);
            c.drawCenteredTextWithShadow(mc.textRenderer, label, w / 2, h - 29, 0xFFFFD56A);
        }
        if (!note.isEmpty()) c.drawText(mc.textRenderer, "✎ " + note, 4, h - 104, -1, true);
        if (timerEnd > 0) c.drawCenteredTextWithShadow(mc.textRenderer, "Таймер " + (timerEnd - System.currentTimeMillis()) / 1000 + " с", w / 2, 52, -1);
    }

    private static void treeTier(DrawContext c, int cx, int top, int height, int maxHalf, int color) {
        for (int row = 0; row < height; row += 2) {
            int half = Math.max(3, 3 + (maxHalf - 3) * row / height);
            c.fill(cx - half - 1, top + row, cx + half + 2, top + row + 2, 0xFF103B2B);
            c.fill(cx - half, top + row, cx + half + 1, top + row + 2, color);
            c.fill(cx - half + 2, top + row, cx - half + 4, top + row + 1, 0xFF55A66C);
        }
    }

    static void tree(DrawContext c, int w, int h) {
        if (!Config.on("Tree")) return;
        int scale = Math.max(1, Math.min(2, Math.min(w / 720, h / 500)));
        int cx = w - 66 * scale, top = h - 151 * scale;
        long blink = System.currentTimeMillis() / 520L;

        // Soft backdrop and a layered silhouette replace the old striped triangle.
        c.fillGradient(cx - 48 * scale, top - 8 * scale, cx + 48 * scale,
                top + 132 * scale, 0x1829A86A, 0x00000000);
        treeTier(c, cx, top, 36 * scale, 16 * scale, 0xFF176B3B);
        treeTier(c, cx, top + 27 * scale, 39 * scale, 23 * scale, 0xFF1B7D43);
        treeTier(c, cx, top + 57 * scale, 42 * scale, 30 * scale, 0xFF176B39);

        // Trunk and a small golden pixel star.
        c.fill(cx - 5 * scale, top + 96 * scale, cx + 6 * scale, top + 119 * scale, 0xFF76502E);
        c.fill(cx - 2 * scale, top - 8 * scale, cx + 3 * scale, top + 3 * scale, 0xFFFFD76A);
        c.fill(cx - 7 * scale, top - 3 * scale, cx + 8 * scale, top + 1 * scale, 0xFFFFD76A);
        c.fill(cx - 4 * scale, top - 6 * scale, cx + 5 * scale, top + 4 * scale, 0xFFFFF0A8);

        // Individually blinking bulbs.
        int[] bulbX = {-13, 0, 13, -19, -6, 8, 21, -22, -9, 5, 18};
        int[] bulbY = {18, 25, 20, 45, 53, 47, 42, 75, 84, 78, 70};
        int[] colors = {0xFFFF5555, 0xFFFFD45B, 0xFF62D7FF, 0xFFDF83FF, 0xFF8CFF9B};
        for (int i = 0; i < bulbX.length; i++) {
            int bx = cx + bulbX[i] * scale, by = top + bulbY[i] * scale;
            boolean lit = (blink + i * 2L) % 5 != 0;
            c.fill(bx - scale, by - scale, bx + 2 * scale, by + 2 * scale, 0x55303030);
            c.fill(bx, by, bx + scale, by + scale, lit ? colors[i % colors.length] : 0xFF56615A);
        }

        // Presents at the foot of the tree.
        c.fill(cx - 30 * scale, top + 112 * scale, cx - 11 * scale, top + 125 * scale, 0xFFB63F50);
        c.fill(cx - 23 * scale, top + 112 * scale, cx - 20 * scale, top + 125 * scale, 0xFFFFD56A);
        c.fill(cx + 10 * scale, top + 108 * scale, cx + 31 * scale, top + 125 * scale, 0xFF356EB8);
        c.fill(cx + 19 * scale, top + 108 * scale, cx + 22 * scale, top + 125 * scale, 0xFFFFD56A);
        c.fill(cx - 25 * scale, top + 109 * scale, cx - 15 * scale, top + 112 * scale, 0xFFFFD56A);
        c.fill(cx + 15 * scale, top + 105 * scale, cx + 26 * scale, top + 108 * scale, 0xFFFFD56A);
    }

    static final class Snake extends Screen {
        private final LinkedList<int[]> body = new LinkedList<>(List.of(new int[]{5, 7}));
        private int dx = 1, dy, fx = 12, fy = 7, wait, lastX = 1, lastY;
        Snake() { super(Text.literal("Snake")); }
        @Override public void tick() {
            if (++wait % 3 != 0) return;
            int x = body.getFirst()[0] + dx, y = body.getFirst()[1] + dy;
            lastX = dx;
            lastY = dy;
            if (x < 0 || y < 0 || x >= 20 || y >= 15 || body.stream().anyMatch(b -> b[0] == x && b[1] == y)) {
                body.clear();
                body.add(new int[]{5, 7});
                dx = 1;
                dy = 0;
                return;
            }
            body.addFirst(new int[]{x, y});
            if (x == fx && y == fy) { fx = (int) (Math.random() * 20); fy = (int) (Math.random() * 15); }
            else body.removeLast();
        }
        @Override public boolean keyPressed(net.minecraft.client.input.KeyInput input) {
            int key = input.key();
            int nx = key == 262 ? 1 : key == 263 ? -1 : 0, ny = key == 264 ? 1 : key == 265 ? -1 : 0;
            if (nx == 0 && ny == 0) return super.keyPressed(input);
            if (nx != -lastX || ny != -lastY) { dx = nx; dy = ny; }
            return true;
        }
        @Override public void render(DrawContext c, int mx, int my, float d) {
            super.render(c, mx, my, d);
            int ox = width / 2 - 100, oy = height / 2 - 75;
            Glass.panel(c, ox - 4, oy - 4, 208, 158, 230);
            c.fill(ox + fx * 10, oy + fy * 10, ox + fx * 10 + 9, oy + fy * 10 + 9, 0xFFFF5050);
            for (int[] b : body) c.fill(ox + b[0] * 10, oy + b[1] * 10, ox + b[0] * 10 + 9, oy + b[1] * 10 + 9, Config.accent());
            c.drawCenteredTextWithShadow(textRenderer, "Стрелки, счёт: " + (body.size() - 1), width / 2, oy - 16, -1);
        }
    }
}
