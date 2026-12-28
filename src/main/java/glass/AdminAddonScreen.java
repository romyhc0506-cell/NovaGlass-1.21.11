package glass;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;

/** Local convenience panel. The PIN is only a casual UI gate, not security. */
public final class AdminAddonScreen extends Screen {
    private static final String PIN = "2013";
    private final Screen parent;
    private String entered = "";
    private boolean unlocked;
    private String status = "Введите пароль и нажмите Enter";

    public AdminAddonScreen(Screen parent) {
        super(Text.literal("NovaGlass Addon"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        clearChildren();
        int cx = width / 2;
        if (!unlocked) {
            addDrawableChild(ButtonWidget.builder(Text.literal("Подтвердить"), b -> authenticate())
                    .dimensions(cx - 65, height / 2 + 28, 130, 20).build());
            addDrawableChild(ButtonWidget.builder(Text.literal("Назад"), b -> MinecraftClient.getInstance().setScreen(parent))
                    .dimensions(cx - 65, height / 2 + 56, 130, 20).build());
            return;
        }
        int y = height / 2 - 84;
        addDrawableChild(ButtonWidget.builder(Text.literal("Открыть главное меню"), b -> MinecraftClient.getInstance().setScreen(new Menu()))
                .dimensions(cx - 105, y, 210, 20).build());
        y += 25;
        addDrawableChild(ButtonWidget.builder(Text.literal("Pearl Manager: " + (Config.on("AutoPearl") ? "ВКЛ" : "ВЫКЛ")), b -> {
            Config.MODS.put("AutoPearl", !Config.on("AutoPearl")); Config.save(); clearAndInit();
        }).dimensions(cx - 105, y, 210, 20).build());
        y += 25;
        addDrawableChild(ButtonWidget.builder(Text.literal("Sky Life preset"), b -> {
            Config.MODS.put("SkyFireflies", true); Config.MODS.put("SkyBirds", true);
            Config.MODS.put("Butterflies", true); Config.MODS.put("ShootingStars", true);
            Config.OPT.put("skyLifeDensity", 2); Config.save(); status = "Sky Life включён";
        }).dimensions(cx - 105, y, 210, 20).build());
        y += 25;
        addDrawableChild(ButtonWidget.builder(Text.literal("Soft Visuals preset"), b -> {
            Config.MODS.put("SkyFireflies", true); Config.MODS.put("SkyBirds", true);
            Config.MODS.put("Butterflies", true); Config.MODS.put("Aurora", false);
            Config.MODS.put("MeteorShower", false); Config.MODS.put("SkyComet", false);
            Config.save(); status = "Soft Visuals сохранён";
        }).dimensions(cx - 105, y, 210, 20).build());
        y += 25;
        addDrawableChild(ButtonWidget.builder(Text.literal("Performance preset"), b -> {
            Config.performanceMode = true; Config.OPT.put("skyLifeDensity", 1);
            Config.MODS.put("MeteorShower", false); Config.MODS.put("Nebula", false);
            Config.save(); status = "Лёгкий режим включён";
        }).dimensions(cx - 105, y, 210, 20).build());
        y += 25;
        addDrawableChild(ButtonWidget.builder(Text.literal("Плотность неба: " + Config.OPT.getOrDefault("skyLifeDensity", 2)), b -> {
            int density = Config.OPT.getOrDefault("skyLifeDensity", 2) % 4 + 1;
            Config.OPT.put("skyLifeDensity", density); Config.save(); clearAndInit();
        }).dimensions(cx - 105, y, 210, 20).build());
        y += 25;
        addDrawableChild(ButtonWidget.builder(Text.literal("Закрыть"), b -> MinecraftClient.getInstance().setScreen(parent))
                .dimensions(cx - 105, y, 210, 20).build());
    }

    private void authenticate() {
        if (PIN.equals(entered)) {
            unlocked = true;
            status = "Доступ открыт";
            clearAndInit();
        } else {
            entered = "";
            status = "Неверный пароль";
        }
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (!unlocked && input.isValidChar() && entered.length() < 4) {
            entered += input.asString();
            return true;
        }
        return super.charTyped(input);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (!unlocked) {
            if (input.key() == 259 && !entered.isEmpty()) {
                entered = entered.substring(0, entered.length() - 1);
                return true;
            }
            if (input.key() == 257 || input.key() == 335) {
                authenticate();
                return true;
            }
        }
        if (input.key() == 256) {
            MinecraftClient.getInstance().setScreen(parent);
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int cx = width / 2;
        context.drawCenteredTextWithShadow(textRenderer, "NovaGlass · Admin Addon", cx, height / 2 - 112, 0xFF75D7FF);
        if (!unlocked) {
            context.drawCenteredTextWithShadow(textRenderer, "Пароль: " + "•".repeat(entered.length()), cx, height / 2 - 12, -1);
            context.drawCenteredTextWithShadow(textRenderer, status, cx, height / 2 + 8, 0xFFAAAAAA);
            context.drawCenteredTextWithShadow(textRenderer, "Локальная блокировка интерфейса", cx, height / 2 + 88, 0xFF888899);
        } else {
            context.drawCenteredTextWithShadow(textRenderer, "Настройки аддона · Auto Buff: клавиша B (3 тика)", cx, height / 2 - 102, 0xFFE0E0E0);
            context.drawCenteredTextWithShadow(textRenderer, status, cx, height / 2 + 112, 0xFF9FE8C0);
            context.drawCenteredTextWithShadow(textRenderer, "PIN не является защитой аккаунта или сервера", cx, height - 18, 0xFF888899);
        }
        super.render(context, mouseX, mouseY, delta);
    }
}
