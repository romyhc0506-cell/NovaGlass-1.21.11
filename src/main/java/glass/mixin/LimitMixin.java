package glass.mixin;
import glass.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.InactivityFpsLimiter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(InactivityFpsLimiter.class)
public class LimitMixin {
    @Inject(method = "update", at = @At("RETURN"), cancellable = true)
    private void background(CallbackInfoReturnable<Integer> ci) {
        var mc = MinecraftClient.getInstance();
        if (Config.on("BgLimit") && !mc.isWindowFocused()) ci.setReturnValue(15);
        else if (Config.on("MenuFps") && mc.currentScreen != null) ci.setReturnValue(Math.min(60, ci.getReturnValue()));
    }
}
