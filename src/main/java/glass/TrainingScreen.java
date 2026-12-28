package glass;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** Guided, safe in-game walkthrough for NovaGlass settings. */
public final class TrainingScreen extends Screen {
    private static final String[][] LESSONS = {
        {"Добро пожаловать в NovaGlass", "Это короткое обучение настройкам. Изменения применяются только в твоём клиенте.", "Watermark"},
        {"Урок 1 · HUD", "HUD показывает полезную информацию поверх игры. Включи FPS и координаты, чтобы увидеть пример.", "FPS"},
        {"Урок 2 · Координаты", "Координаты помогают ориентироваться в мире. Переключатель можно найти во вкладке HUD & Info.", "Coordinates"},
        {"Урок 3 · Прицел", "Прицел можно настроить под себя. Попробуй включить Crosshair и открой настройки модуля.", "Crosshair"},
        {"Урок 4 · Визуальные эффекты", "Косметические эффекты меняют только отображение. Для начала попробуй Sakura или Fireflies.", "Fireflies"},
        {"Урок 5 · Производительность", "Если кадры становятся тяжёлыми, отключай эффекты по одному и сравнивай Frame Time.", "FrameTime"},
        {"Урок 6 · Профили", "Сохраняй разные наборы настроек в слоты конфигурации и переключай их через вкладку Config.", "Watermark"},
        {"Готово!", "Ты прошёл обзор. Открой меню NovaGlass клавишей Right Shift, чтобы продолжить практику.", "Watermark"}
    };

    private int lesson;
    private final Screen parent;

    public TrainingScreen(Screen parent) {
        super(Text.literal("NovaGlass Training"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        addDrawableChild(ButtonWidget.builder(Text.literal("Назад"), b -> {
            lesson = Math.max(0, lesson - 1);
            clearAndInit();
        }).dimensions(cx - 154, this.height - 42, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Показать пример"), b -> {
            String feature = LESSONS[lesson][2];
            if (feature.equals("FrameTime")) {
                Config.performanceMode = !Config.performanceMode;
            } else {
                Config.MODS.put(feature, !Config.on(feature));
            }
            Config.save();
            b.setMessage(Text.literal("Пример переключён: " + feature));
        }).dimensions(cx - 50, this.height - 42, 130, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(lesson >= LESSONS.length - 1 ? "Закрыть" : "Далее"), b -> {
            if (lesson >= LESSONS.length - 1) MinecraftClient.getInstance().setScreen(parent);
            else { lesson++; clearAndInit(); }
        }).dimensions(cx + 84, this.height - 42, 70, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int cx = this.width / 2;
        context.drawCenteredTextWithShadow(textRenderer, "NovaGlass · Обучение", cx, 28, 0xFF75D7FF);
        context.drawCenteredTextWithShadow(textRenderer, LESSONS[lesson][0], cx, 68, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer, LESSONS[lesson][1], cx, 96, 0xFFE0E0E0);
        context.drawCenteredTextWithShadow(textRenderer, "Урок " + (lesson + 1) + " / " + LESSONS.length, cx, 132, 0xFFAAAAAA);
        String feature = LESSONS[lesson][2];
        context.drawCenteredTextWithShadow(textRenderer, "Пример: " + feature + " · " + (Config.on(feature) ? "включено" : "выключено"), cx, 154, 0xFF9FE8C0);
        super.render(context, mouseX, mouseY, delta);
    }
}