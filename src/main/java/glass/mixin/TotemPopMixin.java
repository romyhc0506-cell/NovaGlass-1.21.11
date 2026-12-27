package glass.mixin;

import glass.VisualEffects;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EntityStatuses;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class TotemPopMixin {
    @Inject(method = "handleStatus", at = @At("HEAD"))
    private void nova$onEntityStatus(byte status, CallbackInfo ci) {
        if (status == EntityStatuses.USE_TOTEM_OF_UNDYING
                && (Object) this == MinecraftClient.getInstance().player)
            VisualEffects.totemPop();
    }
}
