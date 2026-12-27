package glass.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.SplashTextRenderer;
import net.minecraft.client.gui.screen.TitleScreen;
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

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {
    @Shadow
    private SplashTextRenderer splashText;

    @Shadow
    public abstract java.util.List<? extends Element> children();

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

    @Inject(method = "init", at = @At("TAIL"))
    private void novaglass$renameQuitButton(CallbackInfo ci) {
        for (Element element : this.children()) {
            if (!(element instanceof ButtonWidget button)) continue;

            String label = button.getMessage().getString().toLowerCase(java.util.Locale.ROOT);
            if (label.contains("quit") || label.contains("выйти") || label.contains("ливнуть")) {
                button.setMessage(Text.literal("Хочешь ливнуть?").formatted(Formatting.RED));
            }
        }
    }
}
