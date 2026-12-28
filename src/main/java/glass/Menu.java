package glass;

import static glass.MenuCatalog.*;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.*;

public class Menu extends Screen {
    private static final Map<net.minecraft.item.Item, net.minecraft.item.ItemStack> STACKS = new HashMap<>();

    public Menu() { super(Text.literal("Nova Glass")); }

    @Override public void renderBackground(DrawContext c, int mx, int my, float d) {
        // Cheap theme wash: no shader pipeline, blur capture or per-pixel work.
        int accent = Config.accent();
        int glow = (accent & 0x00FFFFFF) | (Config.on("MenuBlur") ? 0x36000000 : 0x22000000);
        c.fillGradient(0, 0, width, height, 0xD8000000 | Config.bg(), 0xF6000000 | Config.bg());
        c.fillGradient(0, 0, width, Math.max(1, height / 2), glow, 0x00000000);
        c.fill(0, 0, width, 1, (accent & 0x00FFFFFF) | 0x66000000);
        Fun.snow(c, width, height);
        Fifteen.tree(c, width, height);
    }

    private int left() { return MenuLayout.left(width); }
    private int top() { return MenuLayout.top(height); }

    private String[] extra() {
        if (tab == TABS.length - 3) return new String[]{"Клинок: " + Config.PICK_NAMES[Config.swordColor], "Небо: " + Config.PICK_NAMES[Config.sky],
                "Искры: " + Config.PICK_NAMES[Config.dust], "Время: " + new String[]{"день", "закат", "ночь"}[Config.time]};
        if (tab == TABS.length - 2) return new String[]{"Удар: " + Fun.SWINGS[Config.swing], "Меч: " + Config.SWORD_NAMES[Config.sword],
                "Предмет: " + new String[]{"обычный", "мелкий", "крупный"}[Config.size],
                "Щит: " + (Config.on("LowShield") ? "низкий" : "обычный"), "Огонь: " + (Config.on("LowFire") ? "низкий" : "обычный"),
                "Положение обычных предметов"};
        if (tab == TABS.length - 1) {
            String[] out = new String[10];
            for (int n = 1; n <= 3; n++) {
                out[n * 2 - 2] = "Сохранить в слот " + n;
                out[n * 2 - 1] = java.nio.file.Files.exists(Config.slot(n)) ? "Загрузить слот " + n : "Слот " + n + " пустой";
                out[5 + n] = SmartConfigs.bindingLabel(n, client);
            }
            out[9] = "Smart Configs: " + (SmartConfigs.enabled() ? "ВКЛ" : "ВЫКЛ");
            return out;
        }
        return tab != 2 ? new String[0] : new String[]{Config.t("Переместить", "Move"), Config.t("Бинды", "Binds"), Config.t("Лёгкая графика", "Light graphics"), Config.t("Тема: ", "Theme: ") + Config.t(new String[]{"фиолет", "лёд", "роза", "мята", "янтарь", "моно"}[Config.color], new String[]{"violet", "ice", "rose", "mint", "amber", "mono"}[Config.color]),
                Config.t("Прозрачнее", "Clearer"), Config.t("Плотнее", "Denser"), new String[]{"Пацанский", "Русский", "English"}[Config.lang], Config.t("Оптимизация: " + (Config.performanceMode ? "ВКЛ" : "ВЫКЛ"), "Optimization: " + (Config.performanceMode ? "ON" : "OFF")), Config.t("Удар: " + Fun.SWINGS[Config.swing], "Swing: " + Fun.SWINGS[Config.swing]), textRenderer.trimToWidth(Config.t("Звук: ", "Sound: ") + switch (Config.sound) { case "Выкл" -> Config.t("Выкл", "Off"); case "Колокол" -> Config.t("Колокол", "Bell"); case "Наковальня" -> Config.t("Наковальня", "Anvil"); case "Опыт" -> Config.t("Опыт", "XP"); default -> Config.sound; }, 126), Config.t("Папка звуков", "Sound folder"), Config.t("Сброс позиций", "Reset positions")};
    }

    @Override public void render(DrawContext c, int mx, int my, float d) {
        super.render(c, mx, my, d);
        anim += (1 - anim) * Math.min(1, d * .5f);
        c.getMatrices().pushMatrix();
        float fit = Math.min(1f, Math.max(.55f, (height - 24f) / PANEL_HEIGHT));
        float zoom = (.85f + .15f * anim) * fit;
        c.getMatrices().translate(width / 2f, height / 2f);
        c.getMatrices().scale(zoom, zoom);
        c.getMatrices().translate(-width / 2f, -height / 2f);
        sel += (tab - sel) * Math.min(1, d * .5f);
        cards += (1 - cards) * Math.min(1, d * .35f);
        int x = left(), y = top();
        Glass.round(c, x, y, 380, PANEL_HEIGHT, 10, 0xF2000000 | Config.bg());
        int titleAccent = Config.accent();
        Glass.frame(c, x, y, 380, PANEL_HEIGHT, titleAccent);
        c.drawTexture(RenderPipelines.GUI_TEXTURED, net.minecraft.util.Identifier.of("glassvisuals", "icon.png"), x + 10, y + 9, 0, 0, 16, 16, 16, 16);
        int gx = x + 30;
        long titleTime = System.currentTimeMillis();
        for (int i = 0; i < 10; i++) { // sample time and accent once per rendered frame
            String ch = "Nova Glass".substring(i, i + 1);
            float f = (float) Math.max(0, Math.sin(titleTime / 300.0 - i * .6));
            int a = titleAccent, r = a >> 16 & 255, g = a >> 8 & 255, bl = a & 255;
            int col = 0xFF000000 | (int) (r + (255 - r) * f) << 16 | (int) (g + (255 - g) * f) << 8 | (int) (bl + (255 - bl) * f);
            c.drawText(textRenderer, ch, gx, y + 13, col, true);
            gx += textRenderer.getWidth(ch);
        }
        c.drawText(textRenderer, "17.5.1", x + 334, y + 13, 0xFF8F90A5, false);
        Glass.round(c, x + 8, y + 30 + Math.round(sel * 11), 82, 11, 6, 0xFF23232F);
        c.fill(x + 8, y + 32 + Math.round(sel * 11), x + 10, y + 39 + Math.round(sel * 11),
                (titleAccent & 0x00FFFFFF) | 0xDD000000);
        for (int t = 0; t < TABS.length; t++) {
            c.drawText(textRenderer, TAB_NAMES[Config.lang][t], x + 18, y + 32 + t * 21, t == tab ? -1 : 0xFF777788, false);
        }
        String[] mods = mods();
        int maxScroll = MenuLayout.maxScroll(mods.length);
        contentScroll = MenuLayout.clampScroll(contentScroll, maxScroll);
        c.drawText(textRenderer, query.isEmpty() ? Config.t("Поиск: печатай", "Type to search") : query + "_", x + 12, y + 263, query.isEmpty() ? 0xFF555566 : -1, false);
        c.drawText(textRenderer, Config.t("ПКМ: настройки", "RMB: settings"), x + 12, y + 276, 0xFF555566, false);
        for (int i = 0; i < mods.length; i++) {
            int bx = x + MenuLayout.itemX(i) + Math.round((1 - cards) * (20 + i * 2)), by = y + MenuLayout.itemY(i, contentScroll);
            if (!MenuLayout.intersectsViewport(by - y)) continue;
            boolean selected = Config.configured(mods[i]);
            boolean on = Config.on(mods[i]);
            boolean hover = mx >= bx && mx < bx + 132 && my >= by && my < by + 23;
            Glass.round(c, bx, by, 132, 23, 6, hover ? 0xFF22222E : on ? 0xFF1B1B25 : 0xFF15151C);
            if (on) c.fill(bx, by + 3, bx + 2, by + 20, (titleAccent & 0x00FFFFFF) | 0xCC000000);
            else if (hover) c.fill(bx, by + 3, bx + 2, by + 20, 0x667F8499);
            net.minecraft.item.Item icon = ICONS.getOrDefault(mods[i], net.minecraft.item.Items.PAPER);
            c.drawItem(STACKS.computeIfAbsent(icon, net.minecraft.item.ItemStack::new), bx + 4, by + 3);
            String[] labels = NAMES.getOrDefault(mods[i], new String[]{mods[i], mods[i], mods[i]});
            String label = labels[Math.max(0, Math.min(Config.lang, labels.length - 1))];
            c.drawText(textRenderer, textRenderer.trimToWidth(label, 78), bx + 23, by + 8, on ? -1 : selected ? 0xFFFFC060 : 0xFF666677, false);
            float k = knobs.getOrDefault(mods[i], on ? 1f : 0f);
            k += ((on ? 1 : 0) - k) * Math.min(1, d * .6f);
            knobs.put(mods[i], k);
            Glass.round(c, bx + 104, by + 6, 22, 11, 6, on ? Config.accent() : selected ? 0xFF70552B : 0xFF2C2C38);
            Glass.round(c, bx + 106 + (int) (k * 11), by + 8, 7, 7, 4, on ? -1 : 0xFF777788);
        }
        if (query.isEmpty() && tab == TABS.length - 4)
            for (int row = 0; row < 2; row++) {
                int ry = y + 14 + row * 108;
                c.drawText(textRenderer, ROWS[row], x + 102, ry, Config.accent(), false);
                for (int v = 0; v < SKINS[row].length; v++) {
                    int bx = x + 100 + v * 53;
                    boolean chosen = (row == 0 ? Config.totem : Config.blade) == v;
                    Glass.round(c, bx, ry + 12, 50, 86, 8, chosen ? Config.accent() : 0xFF23232F);
                    Glass.round(c, bx + 2, ry + 14, 46, 82, 7, 0xFF15151C);
                    int textureSize = row == 0 && v == 4 ? 64 : 48;
                    c.drawTexture(RenderPipelines.GUI_TEXTURED, PICS[row][v], bx + 3, ry + 22, 0, 0, 44, 44, textureSize, textureSize);
                    c.drawCenteredTextWithShadow(textRenderer, SKINS[row][v], bx + 25, ry + 80, chosen ? -1 : 0xFF888899);
                }
            }
        // every card is captioned: hovering shows what the function does
        for (int i = 0; i < mods.length; i++) {
            int bx = x + MenuLayout.itemX(i), by = y + MenuLayout.itemY(i, contentScroll);
            if (!MenuLayout.intersectsViewport(by - y)) continue;
            if (mx >= bx && mx < bx + 132 && my >= by && my < by + 23)
                c.drawCenteredTextWithShadow(textRenderer, Plus.info(mods[i]), x + 190, y + 286, -1);
        }
        String[] ex = query.isEmpty() ? extra() : new String[0];
        for (int i = 0; i < ex.length; i++) {
            int bx = x + 100 + (i % 2) * 138, by = y + (tab >= TABS.length - 3 ? 14 : 76) + (i / 2) * 27;
            Glass.round(c, bx, by, 132, 23, 6, 0xFF23232F);
            c.drawCenteredTextWithShadow(textRenderer, ex[i], bx + 66, by + 8, -1);
        }
        if (maxScroll > 0) {
            int trackX = x + 372, trackY = y + MenuLayout.GRID_TOP, trackH = MenuLayout.GRID_HEIGHT;
            int thumbH = Math.max(24, trackH * trackH / (trackH + maxScroll));
            int thumbY = trackY + (trackH - thumbH) * contentScroll / maxScroll;
            Glass.round(c, trackX, trackY, 3, trackH, 2, 0xFF292936);
            Glass.round(c, trackX, thumbY, 3, thumbH, 2, Config.accent());
        }
        if (width >= 500 && client.player != null && client.world != null) player(c, x + 386, y, mx, my);
        c.getMatrices().popMatrix();
    }

    /** Full-height model of the player with armor and held item; it turns towards the mouse. */
    private void player(DrawContext c, int x, int y, int mx, int my) {
        Glass.round(c, x, y, 110, PANEL_HEIGHT, 10, 0xF2000000 | Config.bg());
        Glass.frame(c, x, y, 110, PANEL_HEIGHT, Config.accent());
        c.drawCenteredTextWithShadow(textRenderer, textRenderer.trimToWidth(client.player.getName().getString(), 100), x + 55, y + 12, Config.accent());
        net.minecraft.client.gui.screen.ingame.InventoryScreen.drawEntity(c, x + 5, y + 43, x + 105, y + 245, 72, 0.0625f, mx, my, client.player);
        String server = client.getCurrentServerEntry() == null ? "Одиночная игра" : client.getCurrentServerEntry().address;
        c.drawCenteredTextWithShadow(textRenderer, textRenderer.trimToWidth(server, 100), x + 55, y + 270, 0xFF9999AA);
        var entry = client.getNetworkHandler() == null ? null : client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
        c.drawCenteredTextWithShadow(textRenderer, "Пинг " + (entry == null ? 0 : entry.getLatency()) + " ms", x + 55, y + 282, -1);
    }

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int b = click.button();
        int x = left(), y = top();
        for (int t = 0; t < TABS.length; t++)
            if (mx >= x + 8 && mx < x + 90 && my >= y + 30 + t * 21 && my < y + 48 + t * 21) { tab = t; cards = 0; contentScroll = 0; return true; }
        if (query.isEmpty() && tab == TABS.length - 4)
            for (int row = 0; row < 2; row++)
                for (int v = 0; v < SKINS[row].length; v++) {
                    int bx = x + 100 + v * 53, by = y + 26 + row * 108;
                    if (mx < bx || mx >= bx + 50 || my < by || my >= by + 86) continue;
                    if (row == 0) Config.totem = v; else Config.blade = v;
                    Hud.toast(ROWS[row] + ": " + SKINS[row][v]);
                    return true;
                }
        String[] mods = mods();
        for (int i = 0; i < mods.length; i++) {
            int bx = x + MenuLayout.itemX(i), by = y + MenuLayout.itemY(i, contentScroll);
            if (!MenuLayout.intersectsViewport(by - y)) continue;
            if (mx < bx || mx >= bx + 132 || my < by || my >= by + 23) continue;
            String m = mods[i];
            String[] labels = NAMES.getOrDefault(m, new String[]{m, m, m});
            String name = labels[Math.max(0, Math.min(Config.lang, labels.length - 1))];
            if (b == 1) {
                client.setScreen(new Plus.Settings(this, m, name));
            } else {
                Config.MODS.put(m, !Config.configured(m));
                String state = Config.configured(m) ? Config.t("вкл", "on") : Config.t("выкл", "off");
                if (Config.off && Config.configured(m))
                    state += Config.t(" (NovaGlass выключен)", " (NovaGlass disabled)");
                Hud.toast(name + ": " + state);
            }
            client.getSoundManager().play(net.minecraft.client.sound.PositionedSoundInstance.ui(net.minecraft.sound.SoundEvents.UI_BUTTON_CLICK, 1.3f));
            return true;
        }
        if (!query.isEmpty()) return super.mouseClicked(click, doubled);
        for (int i = 0; i < extra().length; i++) {
            int bx = x + 100 + (i % 2) * 138, by = y + (tab >= TABS.length - 3 ? 14 : 76) + (i / 2) * 27;
            if (mx < bx || mx >= bx + 132 || my < by || my >= by + 23) continue;
            if (tab == TABS.length - 3) {
                if (i == 0) Config.swordColor = (Config.swordColor + 1) % 7;
                if (i == 1) Config.sky = (Config.sky + 1) % 7;
                if (i == 2) Config.dust = (Config.dust + 1) % 7;
                if (i == 3) Config.time = (Config.time + 1) % 3;
                return true;
            }
            if (tab == TABS.length - 2) {
                if (i == 0) Config.swing = (Config.swing + 1) % Fun.SWINGS.length;
                if (i == 1) Config.sword = (Config.sword + 1) % Config.SWORD.length;
                if (i == 2) Config.size = (Config.size + 1) % 3;
                if (i == 3) Config.MODS.put("LowShield", !Config.MODS.get("LowShield"));
                if (i == 4) Config.MODS.put("LowFire", !Config.MODS.get("LowFire"));
                if (i == 5) client.setScreen(new HeldItemEditorScreen(this));
                return true;
            }
            if (tab == TABS.length - 1) {
                if (i < 6) {
                    int slot = i / 2 + 1;
                    if (i % 2 == 0) { Config.save(Config.slot(slot)); Hud.toast("Сохранено в слот " + slot); }
                    else if (java.nio.file.Files.exists(Config.slot(slot))) { Config.load(Config.slot(slot)); Hud.toast("Загружен слот " + slot); }
                    else Hud.toast("Слот " + slot + " пустой, сначала сохрани");
                } else if (i >= 6 && i <= 8) {
                    SmartConfigs.bindCurrentServer(i - 5, client);
                } else if (i == 9) {
                    SmartConfigs.toggle();
                }
                return true;
            }
            if (i == 0) client.setScreen(new Extras.Move());
            if (i == 1) client.setScreen(new Extras.Binds());
            if (i == 2) client.setScreen(new GraphicsScreen(this));
            if (i == 3) Config.color = (Config.color + 1) % Config.COLORS.length;
            if (i == 4) Config.alpha = Math.max(30, Config.alpha - 20);
            if (i == 5) Config.alpha = Math.min(145, Config.alpha + 20);
            if (i == 6) Config.lang = (Config.lang + 1) % 3;
            if (i == 7) Preset.boost(client);
            if (i == 8) Config.swing = (Config.swing + 1) % Fun.SWINGS.length;
            if (i == 9) Fun.nextSound();
            if (i == 10) net.minecraft.util.Util.getOperatingSystem().open(Fun.SOUNDS);
            if (i == 11) Config.POS.clear();
            Config.save();
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int x = left(), y = top();
        if (mouseX < x + 96 || mouseX > x + 376 || mouseY < y + MenuLayout.GRID_TOP || mouseY > y + MenuLayout.GRID_BOTTOM)
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        String[] visible = mods();
        int maxScroll = MenuLayout.maxScroll(visible.length);
        if (maxScroll == 0) return true;
        contentScroll = Math.max(0, Math.min(maxScroll, contentScroll - (int) Math.signum(verticalAmount) * MenuLayout.GRID_STEP * 2));
        return true;
    }

    @Override public void removed() { Config.save(); }
    @Override public boolean shouldPause() { return false; }
}
