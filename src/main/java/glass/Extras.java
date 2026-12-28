package glass;

import net.minecraft.client.gui.Click;
import net.minecraft.client.input.KeyInput;
import glass.mixin.ScreenPos;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.RaycastContext;

public final class Extras {
    private static final boolean[] down = new boolean[5];
    private static final String[] cachedRawCommands = new String[5];
    private static final String[] cachedCommands = new String[5];

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            for (int i = 0; i < 5; i++) {
                boolean now = !Config.off && Config.keys[i] > 0 && InputUtil.isKeyPressed(mc.getWindow(), Config.keys[i]);
                String raw = Config.cmds[i] == null ? "" : Config.cmds[i];
                if (!raw.equals(cachedRawCommands[i])) {
                    cachedRawCommands[i] = raw;
                    cachedCommands[i] = raw.startsWith("/") ? raw.substring(1).trim() : raw.trim();
                }
                String cmd = cachedCommands[i] == null ? "" : cachedCommands[i];
                if (now && !down[i] && mc.currentScreen == null && mc.player != null
                        && mc.player.networkHandler != null && !cmd.isEmpty())
                    mc.player.networkHandler.sendChatCommand(cmd);
                down[i] = now;
            }
            if (mc.world != null) setDay(mc);
        });
        ScreenEvents.AFTER_INIT.register((mc, screen, w, h) -> {
            if (screen instanceof InventoryScreen) ScreenEvents.afterRender(screen).register((s, c, mx, my, d) -> {
                if (!Config.on("InvText")) return;
                ScreenPos p = (ScreenPos) s;
                String t = mc.textRenderer.trimToWidth(Config.invText, 72);
                c.drawText(mc.textRenderer, Text.literal(t).styled(st -> st.withBold(true)), p.glassX() + 98, p.glassY() + 64, Config.accent(), true);
            });
        });
    }

    static void setDay(MinecraftClient mc) {
        if (!Config.on("AlwaysDay") || mc.world == null) return;
        long now = mc.world.getTimeOfDay();
        long forced = now - Math.floorMod(now, 24000L) + new long[]{6000, 12500, 18000}[Config.time];
        if (forced != now) mc.world.setTime(mc.world.getTime(), forced, false);
    }

    private static AbstractClientPlayerEntity cachedCardTarget;
    private static net.minecraft.client.world.ClientWorld cachedCardWorld;
    private static long cachedCardCheckAt;

    /** Card for the nearest player in the crosshair. The world scan and raycast run at most 10 times/second. */
    public static void card(DrawContext c, MinecraftClient mc, int x, int y) {
        if (mc.player == null || mc.world == null) return;
        long now = System.nanoTime();
        if (cachedCardWorld != mc.world || now - cachedCardCheckAt >= 100_000_000L) {
            cachedCardWorld = mc.world;
            cachedCardCheckAt = now;
            cachedCardTarget = null;
            var eye = mc.player.getCameraPosVec(1);
            var look = mc.player.getRotationVec(1);
            AbstractClientPlayerEntity best = null;
            double bestScore = -Double.MAX_VALUE;
            for (AbstractClientPlayerEntity candidate : mc.world.getPlayers()) {
                if (candidate == mc.player || candidate.isInvisible()) continue;
                var mid = candidate.getBoundingBox().getCenter();
                double dist = eye.distanceTo(mid);
                if (dist < 0.001 || dist > 128) continue;
                double score = mid.subtract(eye).normalize().dotProduct(look);
                if (score < Math.cos(Math.atan(1.0 / dist)) || score <= bestScore) continue;
                best = candidate;
                bestScore = score;
            }
            if (best != null) {
                var mid = best.getBoundingBox().getCenter();
                if (mc.world.raycast(new RaycastContext(eye, mid, RaycastContext.ShapeType.VISUAL,
                        RaycastContext.FluidHandling.NONE, mc.player)).getType() == HitResult.Type.MISS)
                    cachedCardTarget = best;
            }
        }

        AbstractClientPlayerEntity p = cachedCardTarget;
        if (p == null || p.isInvisible() || p.isRemoved() || p.getHealth() <= 0) return;
        double dist = mc.player.getCameraPosVec(1).distanceTo(p.getBoundingBox().getCenter());
        Glass.panel(c, x, y, 130, 52);
        PlayerSkinDrawer.draw(c, p.getSkin(), x + 5, y + 5, 22);
        c.drawText(mc.textRenderer, mc.textRenderer.trimToWidth(p.getName().getString(), 96), x + 31, y + 6, -1, true);
        c.drawText(mc.textRenderer, String.format(java.util.Locale.ROOT, "%.0f m  HP %.0f", dist, p.getHealth()), x + 31, y + 17, Config.accent(), false);
        for (int i = 0; i < 4; i++) {
            ItemStack stack = p.getEquippedStack(Hud.ARMOR[i]);
            c.drawItem(stack, x + 6 + i * 20, y + 31);
        }
    }

    public static class Move extends Screen {
        private String held;
        public Move() { super(Text.literal("Move")); }
        @Override public void renderBackground(DrawContext c, int mx, int my, float d) { }
        @Override public void render(DrawContext c, int mx, int my, float d) {
            c.fill(width / 2, 0, width / 2 + 1, height, 0x50FFFFFF);
            c.fill(0, height / 2, width, height / 2 + 1, 0x50FFFFFF);
            Hud.SIZE.forEach((k, v) -> c.drawStrokedRectangle(v[0] - 1, v[1] - 1, v[2] + 2, v[3] + 2, k.equals(held) ? Config.accent() : 0x80FFFFFF));
            c.drawCenteredTextWithShadow(textRenderer, Config.t("Тащи плашки мышкой. Esc - сохранить", "Drag the panels. Esc - save"), width / 2, height / 2 - 30, -1);
        }
        private int gx, gy;
        @Override public boolean mouseClicked(Click click, boolean doubled) {
            double mx = click.x(), my = click.y();
            held = null;
            Hud.SIZE.forEach((k, v) -> {
                if (mx >= v[0] && mx < v[0] + v[2] && my >= v[1] && my < v[1] + v[3]) { held = k; gx = (int) mx - v[0]; gy = (int) my - v[1]; }
            });
            return true;
        }
        @Override public boolean mouseDragged(Click click, double dx, double dy) {
            double mx = click.x(), my = click.y();
            if (held != null) {
                int x = (int) mx - gx, y = (int) my - gy;
                if (Math.abs(x) < 8) x = 4;
                if (Math.abs(y) < 8) y = 4;
                Config.POS.put(held, new int[]{x, y});
            }
            return true;
        }
        @Override public void removed() { Config.save(); }
    }

    public static class Binds extends Screen {
        private int waiting = -1;
        public Binds() { super(Text.literal("Binds")); }
        @Override protected void init() {
            for (int i = 0; i < 5; i++) {
                int n = i, y = 30 + i * 24;
                TextFieldWidget f = new TextFieldWidget(textRenderer, width / 2 - 130, y, 160, 20, Text.literal("cmd"));
                f.setMaxLength(100);
                f.setText(Config.cmds[i]);
                f.setChangedListener(s -> Config.cmds[n] = s);
                addDrawableChild(f);
                addDrawableChild(ButtonWidget.builder(keyName(i), b -> { waiting = n; b.setMessage(Text.literal(Config.t("жми...", "press..."))); })
                        .dimensions(width / 2 + 36, y, 94, 20).build());
            }
            TextFieldWidget inv = new TextFieldWidget(textRenderer, width / 2 - 130, 170, 260, 20, Text.literal("text"));
            inv.setText(Config.invText);
            inv.setChangedListener(s -> Config.invText = s);
            addDrawableChild(inv);
            TextFieldWidget hx = new TextFieldWidget(textRenderer, width / 2 - 130, 210, 80, 20, Text.literal("hex"));
            hx.setMaxLength(6);
            hx.setText(Config.hex);
            hx.setChangedListener(v -> { Config.setHex(v); if (v.length() == 6) Config.color = 5; });
            addDrawableChild(hx);
        }
        private Text keyName(int i) {
            return Config.keys[i] > 0 ? InputUtil.Type.KEYSYM.createFromCode(Config.keys[i]).getLocalizedText() : Text.literal(Config.t("клавиша", "key"));
        }
        @Override public boolean keyPressed(KeyInput input) {
            if (waiting < 0) return super.keyPressed(input);
            int key = input.key();
            Config.keys[waiting] = key == 256 ? 0 : key;
            waiting = -1;
            clearAndInit();
            return true;
        }
        @Override public void render(DrawContext c, int mx, int my, float d) {
            super.render(c, mx, my, d);
            c.drawCenteredTextWithShadow(textRenderer, Config.t("Команды (например /spawn)", "Commands (like /spawn)"), width / 2, 16, -1);
            c.drawCenteredTextWithShadow(textRenderer, Config.t("Текст в инвентаре:", "Inventory text:"), width / 2, 158, -1);
            c.drawText(textRenderer, "← цвет HEX", width / 2 - 44, 216, -1, true);
            if (duplicate()) c.drawCenteredTextWithShadow(textRenderer, Config.t("Одна клавиша назначена дважды!", "Same key used twice!"), width / 2, 196, 0xFFFF5050);
        }
        private boolean duplicate() {
            for (int i = 0; i < 5; i++)
                for (int j = i + 1; j < 5; j++) if (Config.keys[i] > 0 && Config.keys[i] == Config.keys[j]) return true;
            return false;
        }
        @Override public void removed() { Config.save(); }
    }
}
