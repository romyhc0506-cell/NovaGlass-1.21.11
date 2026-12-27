package glass.mixin;
import glass.Config;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(targets = {"net.minecraft.client.gui.hud.ChatHud$Hud", "net.minecraft.client.gui.hud.ChatHud$Interactable"})
public class ChatMixin {
    @ModifyVariable(method = "fill", at = @At("HEAD"), argsOnly = true, ordinal = 4)
    private int glass(int color) {
        return Config.on("GlassChat") ? (color & 0xFF000000) | 0x1C1638 : color;
    }
}
