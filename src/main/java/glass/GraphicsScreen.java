package glass;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Lightweight visual presets; deliberately avoids expensive shader/post-processing pipelines. */
public final class GraphicsScreen extends Screen {
    private final Screen parent;

    public GraphicsScreen(Screen parent) {
        super(Text.literal("NovaGlass — Graphics"));
        this.parent = parent;
    }

    @Override protected void init() {
        int cx = width / 2;
        int y = Math.max(42, height / 2 - 76);
        addDrawableChild(ButtonWidget.builder(Text.literal("Чистая картинка"), b -> {
            set("WarmFilter", false); set("Vignette", false); set("Cinema", false);
            set("CineFilter", false); set("Fireflies", false); set("Sakura", false);
            Config.save(); clearAndInit();
        }).dimensions(cx - 102, y, 204, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Кино — мягкие края"), b -> {
            set("WarmFilter", true); set("Vignette", true); set("Cinema", true);
            Config.save(); clearAndInit();
        }).dimensions(cx - 102, y + 25, 204, 20).build());
        addToggle(cx, y + 50, "WarmFilter");
        addToggle(cx, y + 75, "Vignette");
        addToggle(cx, y + 100, "CineFilter");
        addToggle(cx, y + 125, "Fireflies");
        addDrawableChild(ButtonWidget.builder(Text.literal("Назад"), b -> client.setScreen(parent))
                .dimensions(cx - 102, y + 155, 204, 20).build());
    }

    private void addToggle(int cx, int y, String key) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label(key)), b -> {
            Config.MODS.put(key, !Config.configured(key));
            Config.save();
            clearAndInit();
        }).dimensions(cx - 102, y, 204, 20).build());
    }

    private static void set(String key, boolean value) { Config.MODS.put(key, value); }
    private static String label(String key) { return key + ": " + (Config.configured(key) ? "ВКЛ" : "ВЫКЛ"); }

    @Override public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // This screen intentionally uses a plain fill, not Minecraft post-processing shaders.
        context.fill(0, 0, width, height, Config.on("MenuBlur") ? 0x78000000 : 0x60000000);
    }

    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.fill(0, 0, width, height, 0x90000000);
        Glass.round(context, width / 2 - 132, height / 2 - 105, 264, 222, 12, 0xF2000000 | Config.bg());
        Glass.frame(context, width / 2 - 132, height / 2 - 105, 264, 222, Config.accent());
        context.drawCenteredTextWithShadow(textRenderer, "NovaGlass — Графика", width / 2, height / 2 - 94, Config.accent());
        context.drawCenteredTextWithShadow(textRenderer, "Лёгкие фильтры без настоящих шейдеров", width / 2, height / 2 - 80, 0xFFAAAAAA);
        super.render(context, mouseX, mouseY, delta);
    }

    @Override public void close() { client.setScreen(parent); }
    @Override public boolean shouldPause() { return false; }
}
