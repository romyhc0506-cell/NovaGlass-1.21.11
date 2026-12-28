package glass.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.ParentElement;
import net.minecraft.client.gui.screen.SplashTextRenderer;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.MinecraftClient;
import glass.Menu;
import glass.mixin.ScreenAccessor;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Locale;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {
    @Shadow
    private SplashTextRenderer splashText;

    @Shadow
    @Final
    @Mutable
    private static Text COPYRIGHT;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void novaglass$hideVanillaCopyright(CallbackInfo ci) {
        COPYRIGHT = Text.empty();
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void novaglass$removeRandomSplash(DrawContext context, int mouseX, int mouseY,
                                               float deltaTicks, CallbackInfo ci) {
        this.splashText = null;
    }

    @Inject(method = "isRealmsNotificationsGuiDisplayed", at = @At("HEAD"), cancellable = true)
    private void novaglass$disableRealmsNotifications(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void novaglass$customizeTitleButtons(CallbackInfo ci) {
        ButtonWidget realmsButton = null;
        for (Element element : ((ParentElement) (Object) this).children()) {
            if (!(element instanceof ButtonWidget button)) continue;

            String label = button.getMessage().getString().toLowerCase(Locale.ROOT);
            if (label.contains("realms")) {
                realmsButton = button;
                button.visible = false;
                continue;
            }

            if (label.contains("quit") || label.contains("выйти") || label.contains("ливнуть")) {
                button.setMessage(Text.literal("Хочешь ливнуть?").formatted(Formatting.RED));
            }
        }

        // Reuse the unavailable Realms slot for a real NovaGlass action instead of leaving a hole.
        if (realmsButton != null) {
            ButtonWidget replacement = ButtonWidget.builder(
                    Text.literal("NovaGlass"),
                    button -> MinecraftClient.getInstance().setScreen(new Menu()))
                    .dimensions(realmsButton.getX(), realmsButton.getY(),
                            realmsButton.getWidth(), realmsButton.getHeight())
                    .build();
            ((ScreenAccessor) (Object) this).nova$addDrawableChild(replacement);
        }
    }
}
