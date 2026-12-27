package glass.mixin;
import glass.Config;
import glass.HeldItemEditorScreen;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(HeldItemRenderer.class)
public class SwingMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"), cancellable = true)
    private void before(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing, ItemStack item,
                        float equip, MatrixStack m, OrderedRenderCommandQueue v, int light, CallbackInfo ci) {
        if (hand == Hand.MAIN_HAND && item.isEmpty() && Config.on("HideHand")) { ci.cancel(); return; }
        m.push();
        if (glass.Config.off) return;
        // The drag editor only affects ordinary held items; combat-item poses stay unchanged.
        if (HeldItemEditorScreen.isEditable(item)) {
            int poseIndex = hand == Hand.MAIN_HAND ? 0 : 1;
            float[] position = Config.HELD_ITEM_POS[poseIndex];
            m.translate(position[0], position[1], position[2]);
            float customScale = Config.HELD_ITEM_SCALE[poseIndex];
            if (!Float.isFinite(customScale)) customScale = 1.0f;
            customScale = Math.max(0.65f, Math.min(1.4f, customScale));
            m.scale(customScale, customScale, customScale);
        }
        if (Config.on("LowShield") && item.getItem() instanceof net.minecraft.item.ShieldItem) m.translate(0, -.2f, 0);
        float k = new float[]{1, .8f, 1.2f}[Config.size];
        if (!item.isEmpty() && k != 1) {
            float side = hand == Hand.MAIN_HAND ? .56f : -.56f;
            m.translate(side, -.52f, -.72f);
            m.scale(k, k, k);
            m.translate(-side, .52f, .72f);
        }
        if (hand == Hand.MAIN_HAND && item.isIn(ItemTags.SWORDS)) {
            float[] o = Config.SWORD[Config.sword];
            m.translate(o[0], o[1], o[2]);
        }
        if (hand != Hand.MAIN_HAND || swing <= 0 || !item.isIn(ItemTags.SWORDS)) return;
        float s = MathHelper.sin(swing * MathHelper.PI) * (Config.on("SwingTune") ? glass.Plus.num("SwingTune", "amount") / 100f : 1);
        m.translate(.5f, -.4f, -.8f);
        if (Config.swing == 1) m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-55 * s));
        if (Config.swing == 2) m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(70 * s));
        if (Config.swing == 3) m.translate(0, 0, -.5f * s);
        if (Config.swing == 4) m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(360 * swing));
        if (Config.swing == 5) { m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(45 * s)); m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-35 * s)); }
        if (Config.swing == 6) { m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-40 * s)); m.translate(-.3f * s, .15f * s, 0); }
        m.translate(-.5f, .4f, .8f);
    }
    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void after(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing, ItemStack item,
                       float equip, MatrixStack m, OrderedRenderCommandQueue v, int light, CallbackInfo ci) {
        m.pop();
    }
}
