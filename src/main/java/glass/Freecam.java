package glass;

import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import glass.mixin.CameraAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.Vec3d;

/** Client-only detached camera. The player entity and network position are never moved. */
public final class Freecam {
    private static boolean active;
    private static Vec3d position = Vec3d.ZERO;
    private static float yaw, pitch;

    private Freecam() {}

    public static void init() {
        WorldRenderEvents.BEFORE_ENTITIES.register(context -> apply(MinecraftClient.getInstance()));
    }

    public static boolean active() { return active; }

    public static void toggle(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) return;
        if (active) { stop(mc); return; }
        position = mc.player.getCameraPosVec(1.0f);
        yaw = mc.player.getYaw();
        pitch = mc.player.getPitch();
        active = true;
        Hud.toast("Free Camera: ON (F6 — выключить)");
    }

    public static void stop(MinecraftClient mc) {
        if (!active) return;
        active = false;
        Hud.toast("Free Camera: OFF");
    }

    public static void tick(MinecraftClient mc) {
        if (!active) return;
        if (mc.player == null || mc.world == null || mc.currentScreen != null || Config.off) {
            stop(mc);
            return;
        }
        double forward = (mc.options.forwardKey.isPressed() ? 1 : 0) - (mc.options.backKey.isPressed() ? 1 : 0);
        double strafe = (mc.options.rightKey.isPressed() ? 1 : 0) - (mc.options.leftKey.isPressed() ? 1 : 0);
        double vertical = (mc.options.jumpKey.isPressed() ? 1 : 0) - (mc.options.sneakKey.isPressed() ? 1 : 0);
        double length = Math.sqrt(forward * forward + strafe * strafe);
        if (length > 1) { forward /= length; strafe /= length; }
        double speed = mc.options.sprintKey.isPressed() ? 0.9 : 0.35;
        double r = Math.toRadians(yaw);
        position = position.add((-Math.sin(r) * forward + Math.cos(r) * strafe) * speed,
                vertical * speed, (Math.cos(r) * forward + Math.sin(r) * strafe) * speed);
        yaw = mc.player.getYaw();
        pitch = mc.player.getPitch();
    }

    private static void apply(MinecraftClient mc) {
        if (!active || mc.player == null || mc.world == null) return;
        var camera = mc.gameRenderer.getCamera();
        CameraAccessor accessor = (CameraAccessor) camera;
        accessor.nova$setPos(position.x, position.y, position.z);
        accessor.nova$setRotation(yaw, pitch);
    }
}
