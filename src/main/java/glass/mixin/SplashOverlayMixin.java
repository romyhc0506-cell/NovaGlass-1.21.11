package glass.mixin;

import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SplashOverlay.class)
public abstract class SplashOverlayMixin {
    @Shadow
    @Final
    @Mutable
    public static Identifier LOGO;

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void novaglass$replaceSplashLogo(CallbackInfo ci) {
        LOGO = Identifier.of("glassvisuals", "textures/gui/title/romyhc_studios.png");
    }

    // Make the progress bar follow the engine's reported reload progress without
    // an extra easing delay. This does not bypass or fake resource loading.
    @ModifyConstant(
            method = "render",
            constant = @Constant(floatValue = 0.95F),
            require = 0
    )
    private float novaglass$useReportedProgressImmediately(float original) {
        return 1.0F;
    }
}
