package glass;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.entity.mob.Monster;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import java.time.LocalDate;
import java.util.*;

public final class News {
    private static final List<String[]> lines = new ArrayList<>();
    private static final List<net.minecraft.client.network.AbstractClientPlayerEntity> near = new ArrayList<>();
    private static boolean greet;
    private static int ticks;
    private static long cleaned;
    private static double top;

    static void init() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, mc) -> { greet = true; top = 0; Actions.target = null; Fifteen.reset(); Fx.reset(); Hud.reset(); });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, mc) -> {
            near.clear();
            lines.clear();
            Actions.target = null;
            Fifteen.reset();
            Tags.clearCaches();
            Plus.clearRenderCaches();
        });
    }

    /** Release references to NovaGlass caches while idle; never force a JVM-wide garbage collection. */
    private static void clean(MinecraftClient mc) {
        long now = System.currentTimeMillis();
        if (Config.on("AutoClean") && now - cleaned > 120_000
                && (mc.currentScreen != null || !mc.isWindowFocused())) {
            cleaned = now;
            near.clear();
            lines.clear();
            Tags.clearCaches();
            Plus.clearRenderCaches();
        }
    }

    private static void add(String id, String text) { if (Config.on(id)) lines.add(new String[]{id, text}); }

    static void tick(MinecraftClient mc) {
        var p = mc.player;
        if (greet) {
            greet = false;
            if (Config.on("Welcome")) {
                String text = "Welcome to ENIC, " + p.getName().getString();
                mc.inGameHud.setTitle(Text.literal("Welcome to ENIC"));
                mc.inGameHud.setSubtitle(Text.literal(p.getName().getString()));
                p.sendMessage(Text.literal(text), false);
            }
        }
        double dx = p.getX() - p.lastX, dz = p.getZ() - p.lastZ, speed = Math.sqrt(dx * dx + dz * dz) * 20;
        if (speed < 100) top = Math.max(top, speed);
        if (++ticks % 10 != 0) return;
        clean(mc);
        near.clear();
        if (Config.on("Nearby")) {
            for (var o : mc.world.getPlayers())
                if (o != p && !o.isSpectator() && !o.isInvisible() && p.distanceTo(o) <= 100) near.add(o);
            near.sort(Comparator.comparingDouble(p::distanceTo));
        }
        lines.clear();
        var inv = p.getInventory();
        var pos = p.getBlockPos();
        LocalDate date = LocalDate.now();
        add("Date", "Дата " + date);
        add("Weekday", new String[]{"Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье"}[date.getDayOfWeek().getValue() - 1]);
        add("Angles", String.format("Угол %.0f / %.0f", net.minecraft.util.math.MathHelper.wrapDegrees(p.getYaw()), p.getPitch()));
        add("Compass", "Компас " + new String[]{"Ю", "ЮЗ", "З", "СЗ", "С", "СВ", "В", "ЮВ"}[Math.floorMod(Math.round(p.getYaw() / 45), 8)]);
        if (mc.interactionManager != null) add("GameMode", "Режим " + mc.interactionManager.getCurrentGameMode().getId());
        if (p.networkHandler != null) add("Online", "Онлайн " + p.networkHandler.getPlayerList().size());
        int all = 0, bad = 0;
        if (Config.on("Entities") || Config.on("Hostiles")) for (var e : mc.world.getEntities())
            if (e != p && e.squaredDistanceTo(p) < 1024) { all++; if (e instanceof Monster) bad++; }
        add("Entities", "Существ " + all);
        add("Hostiles", "Врагов " + bad);
        int h = 0;
        while (Config.on("Height") && h < 64 && mc.world.getBlockState(pos.down(h + 1)).isAir()) h++;
        add("Height", "До земли " + h);
        if (Config.on("Gold")) add("Gold", "Золото " + inv.count(Items.GOLD_INGOT));
        if (Config.on("Blocks")) add("Blocks", "Блоков " + inv.getMainStacks().stream().filter(s -> s.getItem() instanceof BlockItem).mapToInt(ItemStack::getCount).sum());
        if (Config.on("FoodCount")) add("FoodCount", "Еды " + inv.getMainStacks().stream().filter(s -> s.contains(net.minecraft.component.DataComponentTypes.FOOD)).mapToInt(ItemStack::getCount).sum());
        add("XpPercent", "Опыт " + (int) (p.experienceProgress * 100) + "%");
        add("Health", String.format("HP %.1f + %.1f", p.getHealth(), p.getAbsorptionAmount()));
        if (p.fallDistance > 2) add("Fall", String.format("Падение %.0f", p.fallDistance));
        add("Weather", mc.world.isThundering() ? "Гроза" : mc.world.isRaining() ? "Дождь" : "Ясно");
        add("Moon", "Луна " + (mc.world.getTimeOfDay() / 24000 % 8 + 1) + " / 8");
        if (mc.crosshairTarget instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            add("LookBlock", mc.world.getBlockState(hit.getBlockPos()).getBlock().getName().getString());
            add("LookDist", String.format("До блока %.1f", Math.sqrt(p.squaredDistanceTo(hit.getPos()))));
        }
        if (!p.getOffHandStack().isEmpty()) add("Offhand", p.getOffHandStack().getName().getString() + " x" + p.getOffHandStack().getCount());
        if (p.getItemCooldownManager().isCoolingDown(new ItemStack(Items.ENDER_PEARL))) add("PearlCd", "Перка перезаряжается");
        add("Vertical", String.format("Вверх %.1f", (p.getY() - p.lastY) * 20));
        add("TopSpeed", String.format("Рекорд %.1f", top));
        long t = mc.world.getTimeOfDay() % 24000;
        long left = ((t < 13000 ? 13000 - t : 24000 - t) / 20);
        add("SunTimer", (t < 13000 ? "До ночи " : "До утра ") + left / 60 + ":" + (left % 60 < 10 ? "0" : "") + left % 60);
    }

    static void draw(DrawContext c, MinecraftClient mc, int w, int h) {
        int i = 0;
        for (String[] l : lines) {
            Hud.plate(c, mc, l[0], l[1], w / 2 - 190 + (i / 10) * 110, 200 - 150 + (i % 10) * 15);
            i++;
        }
        if (Config.on("Nearby") && !near.isEmpty()) {
            int n = Math.min(6, near.size());
            int[] at = Config.POS.getOrDefault("Nearby", new int[]{w - 134, h - 60 - n * 14});
            int x = Config.clampX(at[0], 128, w), y = Config.clampX(at[1], 6 + n * 14, h);
            Hud.SIZE.put("Nearby", new int[]{x, y, 128, 6 + n * 14});
            Glass.panel(c, x, y, 128, 6 + n * 14);
            for (int k = 0; k < n; k++) {
                var o = near.get(k);
                String dist = (int) mc.player.distanceTo(o) + "м";
                PlayerSkinDrawer.draw(c, o.getSkin(), x + 5, y + 4 + k * 14, 10);
                c.drawText(mc.textRenderer, mc.textRenderer.trimToWidth(o.getName().getString(), 80), x + 19, y + 5 + k * 14, -1, true);
                c.drawText(mc.textRenderer, dist, x + 123 - mc.textRenderer.getWidth(dist), y + 5 + k * 14, Config.accent(), true);
            }
        }
    }
}
