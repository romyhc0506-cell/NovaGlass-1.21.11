package glass.mixin;

import glass.Freecam;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps the real client player stationary while the detached camera is moving. */
@Mixin(ClientPlayerEntity.class)
public abstract class FreecamPlayerMixin {
    @Inject(method = "tickMovement", at = @At("HEAD"), cancellable = true)
    private void nova$freezePlayerMovement(CallbackInfo ci) {
        if (Freecam.active()) ci.cancel();
    }
}
