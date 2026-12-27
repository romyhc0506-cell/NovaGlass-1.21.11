package glass.mixin;
import glass.Config;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(InGameOverlayRenderer.class)
public class FireMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"))
    private static void lower(MatrixStack m, VertexConsumerProvider v, Sprite sprite, CallbackInfo ci) {
        m.push();
        if (Config.on("LowFire")) m.translate(0, -glass.Plus.num("LowFire", "height") / 100f, 0);
    }
    @Inject(method = "renderFireOverlay", at = @At("RETURN"))
    private static void restore(MatrixStack m, VertexConsumerProvider v, Sprite sprite, CallbackInfo ci) { m.pop(); }
}
