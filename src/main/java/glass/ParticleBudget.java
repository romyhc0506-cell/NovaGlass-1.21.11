package glass;

import net.minecraft.particle.ParticleEffect;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.World;

/**
 * Shared per-client-tick particle budget for NovaGlass cosmetic effects.
 * The per-tick cap adapts to FPS; performance mode allows 12–32 and normal mode 20–64.
 * Vanilla/server particles are not affected.
 */
public final class ParticleBudget {
    private static final int PERFORMANCE_MAX_PER_TICK = 32;
    private static final int NORMAL_MAX_PER_TICK = 64;
    private static World activeWorld;
    private static long activeTick = Long.MIN_VALUE;
    private static int emitted;
    private static int activeLimit = NORMAL_MAX_PER_TICK;

    private ParticleBudget() { }

    private static int currentLimit() {
        int fps = MinecraftClient.getInstance().getCurrentFps();
        if (fps <= 0) fps = 60;
        if (Config.performanceMode) {
            if (fps < 24) return 12;
            if (fps < 40) return 18;
            if (fps < 55) return 24;
            return 32;
        }
        if (fps < 24) return 20;
        if (fps < 40) return 30;
        if (fps < 55) return 44;
        return 64;
    }

    private static boolean acquire(World world) {
        if (world == null || !world.isClient()) return false;
        long tick = world.getTime();
        if (activeWorld != world || activeTick != tick) {
            activeWorld = world;
            activeTick = tick;
            emitted = 0;
            activeLimit = currentLimit();
        }
        int limit = activeLimit;
        if (emitted >= limit) return false;
        emitted++;
        return true;
    }

    public static void add(World world, ParticleEffect effect,
                           double x, double y, double z,
                           double velocityX, double velocityY, double velocityZ) {
        if (acquire(world)) {
            world.addParticleClient(effect, x, y, z, velocityX, velocityY, velocityZ);
        }
    }

    public static void add(World world, ParticleEffect effect,
                           boolean force, boolean important,
                           double x, double y, double z,
                           double velocityX, double velocityY, double velocityZ) {
        if (acquire(world)) {
            world.addParticleClient(effect, force, important,
                    x, y, z, velocityX, velocityY, velocityZ);
        }
    }

    static void reset() {
        activeWorld = null;
        activeTick = Long.MIN_VALUE;
        emitted = 0;
    }
}
