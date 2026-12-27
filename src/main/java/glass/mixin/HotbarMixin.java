package glass.mixin;
import glass.Config;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(InGameHud.class)
public class HotbarMixin {
    @Inject(method = "renderHotbar", at = @At("HEAD"), cancellable = true)
    private void hide(DrawContext c, RenderTickCounter t, CallbackInfo ci) {
        var p = MinecraftClient.getInstance().player;
        if (Config.on("GlassHotbar") && p != null && !p.isSpectator()) ci.cancel();
    }
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void noVanillaCross(DrawContext c, RenderTickCounter t, CallbackInfo ci) {
        if (Config.on("Crosshair") && MinecraftClient.getInstance().options.getPerspective().isFirstPerson()) ci.cancel();
    }
}
