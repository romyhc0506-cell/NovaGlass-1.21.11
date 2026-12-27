package glass.mixin;
import glass.Config;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(EntityRenderManager.class)
public class CullMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void far(Entity e, Frustum f, double x, double y, double z, CallbackInfoReturnable<Boolean> ci) {
        if (Config.on("HideFar") && (e instanceof ItemEntity || e instanceof ArmorStandEntity || e instanceof ItemFrameEntity)
                && e.squaredDistanceTo(x, y, z) > 32 * 32) ci.setReturnValue(false);
    }
}
