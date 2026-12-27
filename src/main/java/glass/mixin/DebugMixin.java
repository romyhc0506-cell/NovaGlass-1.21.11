package glass.mixin;
import glass.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.DebugHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(DebugHud.class)
public class DebugMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void own(DrawContext c, CallbackInfo ci) {
        var mc = MinecraftClient.getInstance();
        if (Config.on("MyF3") && mc.getDebugHud().shouldShowDebugHud() && mc.player != null && mc.world != null) { Fx.debug(c, mc); ci.cancel(); }
    }
}
