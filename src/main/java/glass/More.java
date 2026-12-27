package glass;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.world.LightType;
import java.util.*;

/** HUD lines are rebuilt 4 times a second, not every frame. */
public final class More {
    private static final List<String[]> lines = new ArrayList<>();
    private static double walked;
    private static int jumps, ticks;
    private static boolean ground = true;
    private static boolean footstepWingsActive;
    private static long watch = System.currentTimeMillis();

    static boolean footstepWingsActive() { return footstepWingsActive; }

    static void tick(MinecraftClient mc) {
        var p = mc.player;
        ticks++;
        double dx = p.getX() - p.lastX, dz = p.getZ() - p.lastZ, step = Math.sqrt(dx * dx + dz * dz);
        if (step < 5) walked += step;
        if (ground && !p.isOnGround() && p.getVelocity().y > 0) jumps++;
        ground = p.isOnGround();
        double x = p.getX(), y = p.getY(), z = p.getZ();
        var r = p.getRandom();
        footstepWingsActive = Config.on("Footsteps")
                && "Крылья".equals(Plus.val("Footsteps", "style"))
                && ground && step > .05;
        if (Config.on("Sakura") && ticks % (mc.getCurrentFps() < 40 ? 7 : 3) == 0) ParticleBudget.add(mc.world, ParticleTypes.CHERRY_LEAVES, x + r.nextInt(17) - 8, y + 5, z + r.nextInt(17) - 8, 0, 0, 0);
        if (Config.on("Fireflies") && mc.world.getTimeOfDay() % 24000 > 13000 && ticks % (mc.getCurrentFps() < 40 ? 8 : 4) == 0)
            ParticleBudget.add(mc.world, ParticleTypes.END_ROD, x + r.nextInt(17) - 8, y + r.nextInt(4), z + r.nextInt(17) - 8, 0, .005, 0);
        if (Config.on("Footsteps") && ground && step > .05 && ticks % (mc.getCurrentFps() < 40 ? 8 : 4) == 0) {
            switch (Plus.val("Footsteps", "style")) {
                case "Кольца" -> {
                    for (int i = 0; i < 12; i++) {
                        double a = i * Math.PI * 2.0 / 12.0;
                        ParticleBudget.add(mc.world, ParticleTypes.END_ROD,
                                x + Math.cos(a) * .38, y + .035, z + Math.sin(a) * .38,
                                0, 0, 0);
                    }
                }
                case "Следы" -> {
                    double length = Math.sqrt(dx * dx + dz * dz);
                    if (length > .001) {
                        double bx = -dx / length * .22;
                        double bz = -dz / length * .22;
                        ParticleBudget.add(mc.world, ParticleTypes.CLOUD, x + bx, y + .035, z + bz, 0, 0, 0);
                        ParticleBudget.add(mc.world, ParticleTypes.CLOUD, x + bx * 2, y + .035, z + bz * 2, 0, 0, 0);
                    }
                }
                case "Крылья" -> { /* Drawn as 3D model by NovaWingsFeatureRenderer. */ }
                default -> ParticleBudget.add(mc.world, ParticleTypes.WHITE_ASH, x, y + .1, z, 0, 0, 0);
            }
        }
        if (Config.on("ElytraTrail") && p.isGliding() && ticks % (mc.getCurrentFps() < 40 ? 2 : 1) == 0) ParticleBudget.add(mc.world, ParticleTypes.END_ROD, x, y, z, 0, 0, 0);
        if (ticks % 5 != 0) return;
        lines.clear();
        var pos = p.getBlockPos();
        var inv = p.getInventory();
        ItemStack hand = p.getMainHandStack();
        add("Biome", "Биом " + mc.world.getBiome(pos).getKey().map(k -> k.getValue().getPath()).orElse("?"));
        add("Light", "Свет " + mc.world.getLightLevel(LightType.BLOCK, pos));
        add("Chunk", "Чанк " + (pos.getX() >> 4) + " " + (pos.getZ() >> 4));
        add("DayCount", "День " + mc.world.getTimeOfDay() / 24000);
        long t = (mc.world.getTimeOfDay() + 6000) % 24000;
        add("WorldTime", String.format("Время %02d:%02d", t / 1000, t % 1000 * 60 / 1000));
        add("ArmorPoints", "Защита " + p.getArmor());
        add("Food", "Еда " + p.getHungerManager().getFoodLevel() + " / " + Math.round(p.getHungerManager().getSaturationLevel()));
        add("Level", "Уровень " + p.experienceLevel);
        if (Config.on("Arrows")) add("Arrows", "Стрелы " + inv.count(Items.ARROW));
        if (Config.on("Gapples")) add("Gapples", "Гэпплы " + inv.count(Items.GOLDEN_APPLE));
        if (Config.on("Pearls")) add("Pearls", "Перки " + inv.count(Items.ENDER_PEARL));
        if (Config.on("FreeSlots")) add("FreeSlots", "Слоты " + inv.getMainStacks().stream().filter(ItemStack::isEmpty).count());
        if (hand.isDamageable()) add("HeldDur", "Прочность " + (hand.getMaxDamage() - hand.getDamage()));
        add("Server", mc.getCurrentServerEntry() == null ? "Одиночная игра" : mc.getCurrentServerEntry().address);
        if (p.getAir() < p.getMaxAir()) add("Air", "Воздух " + Math.max(0, p.getAir() / 20) + " с");
        long sec = (System.currentTimeMillis() - watch) / 1000;
        add("Stopwatch", String.format("Секундомер %d:%02d", sec / 60, sec % 60));
        add("Distance", "Пройдено " + (int) walked + " м");
        add("Jumps", "Прыжки " + jumps);
        if (!hand.isEmpty()) add("InHand", "В руке " + inv.count(hand.getItem()));
    }

    private static void add(String id, String text) { if (Config.on(id)) lines.add(new String[]{id, text}); }

    static void draw(DrawContext c, MinecraftClient mc, int w, int h) {
        if (Config.on("WarmFilter")) c.fill(0, 0, w, h, 0x18FF8020);
        if (Config.on("HurtFlash") && mc.player.hurtTime > 0) {
            int red = (Math.min(10, mc.player.hurtTime) * Plus.num("HurtFlash", "power") << 24) | 0xFF2030;
            c.fillGradient(0, 0, w, h / 4, red, 0x00FF2030);
            c.fillGradient(0, h - h / 4, w, h, 0x00FF2030, red);
        }
        int y = 28, i = 0;
        for (String[] l : lines) {
            Hud.plate(c, mc, l[0], l[1], 100 + (i / 12) * 110, y + (i % 12) * 15);
            i++;
        }
        if (Config.on("LowHpWarn") && mc.player.getHealth() < 7)
            c.drawCenteredTextWithShadow(mc.textRenderer, "Мало здоровья!", w / 2, h / 2 + 38, 0xFFFF5050);
        if (Config.on("ArmorWarn"))
            for (var slot : Hud.ARMOR) {
                ItemStack s = mc.player.getEquippedStack(slot);
                if (s.isDamageable() && s.getMaxDamage() - s.getDamage() < s.getMaxDamage() / 10) {
                    c.drawCenteredTextWithShadow(mc.textRenderer, "Броня почти сломана!", w / 2, h / 2 + 50, 0xFFFF5050);
                    break;
                }
            }
        // Read the live stack during rendering so rapid offhand swaps never show a stale item.
        if (Config.on("Offhand")) {
            // Read the live stack on every HUD frame; no ten-tick cache or duplicate News entry.
            ItemStack offhand = mc.player.getOffHandStack();
            String empty = Config.t("Пусто", "Empty");
            String itemName = offhand.isEmpty() ? empty : offhand.getName().getString();
            String label = OffhandLabel.format(Config.t("Левая рука: ", "Offhand: "),
                    empty, itemName, offhand.isEmpty() ? 0 : offhand.getCount());
            label = mc.textRenderer.trimToWidth(label, Math.max(32, w - 20));
            Hud.plate(c, mc, "Offhand", label, 4, h - 42);
        }
        if (Config.on("ArrayList")) {
            int ly = 4;
            for (var e : Config.MODS.entrySet()) {
                if (!e.getValue() || ly > h - 80) continue;
                String n = e.getKey().equals("AutoTotem") ? "TOT" : e.getKey().equals("AutoPearl") ? "PER" : e.getKey();
                c.drawTextWithShadow(mc.textRenderer, n, w - mc.textRenderer.getWidth(n) - 4, ly, Config.accent());
                ly += 10;
            }
        }
    }
}
