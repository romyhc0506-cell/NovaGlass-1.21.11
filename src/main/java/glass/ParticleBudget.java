package glass;

import net.minecraft.particle.ParticleEffect;
import net.minecraft.world.World;

/**
 * Shared per-client-tick particle budget for NovaGlass cosmetic effects.
 * Performance mode caps cosmetic particles at 32; normal mode allows up to 64.
 * Vanilla/server particles are not affected.
 */
public final class ParticleBudget {
    private static final int PERFORMANCE_MAX_PER_TICK = 32;
    private static final int NORMAL_MAX_PER_TICK = 64;
    private static World activeWorld;
    private static long activeTick = Long.MIN_VALUE;
    private static int emitted;

    private ParticleBudget() { }

    private static boolean acquire(World world) {
        if (world == null || !world.isClient()) return false;
        long tick = world.getTime();
        if (activeWorld != world || activeTick != tick) {
            activeWorld = world;
            activeTick = tick;
            emitted = 0;
        }
        int limit = Config.performanceMode ? PERFORMANCE_MAX_PER_TICK : NORMAL_MAX_PER_TICK;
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
