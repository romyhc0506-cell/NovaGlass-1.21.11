package glass.mixin;
import glass.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.PressableWidget;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(PressableWidget.class)
public class ButtonMixin {
    @Unique private float glow;
    @Inject(method = "drawButton", at = @At("HEAD"), cancellable = true)
    private void glass(DrawContext c, CallbackInfo ci) {
        if (!Config.on("GlassButtons")) return;
        PressableWidget b = (PressableWidget) (Object) this;
        glow += ((b.isSelected() ? 1 : 0) - glow) * .25f;
        Glass.panel(c, b.getX(), b.getY(), b.getWidth(), b.getHeight(), 110 + (int) (110 * glow));
        ci.cancel();
    }
}
