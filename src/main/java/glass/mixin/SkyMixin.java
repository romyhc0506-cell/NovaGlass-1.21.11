package glass.mixin;
import glass.Config;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.SkyRendering;
import net.minecraft.client.render.state.SkyRenderState;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(SkyRendering.class)
public class SkyMixin {
    @Inject(method = "updateRenderState", at = @At("TAIL"))
    private void tint(ClientWorld world, float delta, Camera camera, SkyRenderState state, CallbackInfo ci) {
        if (!Config.off && Config.sky != 0) state.skyColor = 0xFF000000 | Config.pick(Config.sky);
    }
}
