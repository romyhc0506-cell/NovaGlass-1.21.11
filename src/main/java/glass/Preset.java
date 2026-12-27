package glass;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.*;
import net.minecraft.client.util.InputUtil;
import net.minecraft.particle.ParticlesMode;

/** Player's own settings, applied once on first launch or from the menu button. */
public final class Preset {
    public static void boost(MinecraftClient mc) {
        GameOptions o = mc.options;
        o.getViewDistance().setValue(8);
        o.getSimulationDistance().setValue(5);
        o.getAo().setValue(false);
        o.getBiomeBlendRadius().setValue(0);
        o.getEntityShadows().setValue(false);
        o.getEntityDistanceScaling().setValue(0.75);
        o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        o.getParticles().setValue(ParticlesMode.MINIMAL);
        o.getEnableVsync().setValue(false);
        o.getMaxFps().setValue(260);
        o.write();
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void apply(MinecraftClient mc) {
        GameOptions o = mc.options;
        o.sprintKey.setBoundKey(InputUtil.fromTranslationKey("key.keyboard.left.control"));
        o.sneakKey.setBoundKey(InputUtil.fromTranslationKey("key.keyboard.left.shift"));
        KeyBinding.updateKeysByCode();

        o.getMouseSensitivity().setValue(0.31);
        o.getBiomeBlendRadius().setValue(2);
        o.getViewDistance().setValue(18);
        o.getSimulationDistance().setValue(15);
        o.getAo().setValue(true);
        o.getMaxFps().setValue(260);
        o.getEnableVsync().setValue(false);
        o.getBobView().setValue(false);
        o.getGuiScale().setValue(3);
        o.getAttackIndicator().setValue(AttackIndicator.CROSSHAIR);
        o.getGamma().setValue(1.0);
        o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        o.getFullscreen().setValue(true);
        o.getParticles().setValue(ParticlesMode.MINIMAL);
        o.getMipmapLevels().setValue(3);
        o.getEntityShadows().setValue(true);
        o.getDistortionEffectScale().setValue(0.0);
        o.getEntityDistanceScaling().setValue(1.0);
        o.getFovEffectScale().setValue(0.21);
        o.getShowAutosaveIndicator().setValue(true);
        o.getGlintSpeed().setValue(0.49);
        o.getGlintStrength().setValue(0.75);
        SimpleOption blur = o.getMenuBackgroundBlurriness();
        blur.setValue(blur.getValue() instanceof Integer ? (Object) 0 : (Object) 0.0);

        o.write();
        mc.onResolutionChanged();
    }
}
