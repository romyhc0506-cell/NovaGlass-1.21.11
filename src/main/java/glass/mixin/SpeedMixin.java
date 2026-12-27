package glass.mixin;
import glass.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(LivingEntity.class)
public class SpeedMixin {
    @Inject(method = "getHandSwingDuration", at = @At("RETURN"), cancellable = true)
    private void speed(CallbackInfoReturnable<Integer> ci) {
        if ((Object) this == MinecraftClient.getInstance().player && Config.on("SwingTune")) {
            int speed = Math.max(1, Plus.num("SwingTune", "speed"));
            ci.setReturnValue(Math.max(2, ci.getReturnValue() * 100 / speed));
        }
    }
}
