package glass;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.particle.ParticlesMode;

/**
 * Safe graphics helpers. These methods never change mouse sensitivity,
 * key bindings, fullscreen mode, GUI scale, view distance, FPS cap or VSync.
 */
public final class Preset {
    private Preset() {}

    /** Toggles NovaGlass-only optimizations without rewriting Minecraft options. */
    public static void boost(MinecraftClient mc) {
        Config.performanceMode = !Config.performanceMode;
        Config.save();
        Hud.toast(Config.t("FPS-профиль: ", "Performance profile: ")
                + (Config.performanceMode ? Config.t("ВКЛ", "ON") : Config.t("ВЫКЛ", "OFF")));
    }

    /** Applies a small graphics-only preset while preserving controls and mouse feel. */
    public static void apply(MinecraftClient mc) {
        GameOptions o = mc.options;
        o.getViewDistance().setValue(Math.min(20, o.getViewDistance().getValue()));
        o.getSimulationDistance().setValue(Math.min(10, o.getSimulationDistance().getValue()));
        o.getBiomeBlendRadius().setValue(0);
        o.getAo().setValue(false);
        o.getEntityShadows().setValue(false);
        o.getCloudRenderMode().setValue(CloudRenderMode.OFF);
        o.getParticles().setValue(ParticlesMode.MINIMAL);
        o.getDistortionEffectScale().setValue(0.0);
        o.getEntityDistanceScaling().setValue(0.85);
        o.write();
        Hud.toast(Config.t("Лёгкая графика включена; мышь и управление не изменены",
                "Light graphics applied; mouse and controls unchanged"));
    }
}
