package glass;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

/**
 * Lightweight, client-only ambient effects. Every emission passes through
 * ParticleBudget, and the sky effects only run while the player can see sky.
 */
public final class VisualEffects {
    private static final Identifier TOTEM_SKULL = Identifier.of("glassvisuals", "textures/gui/totem_soul_skull.png");
    private static int ticks;
    private static boolean wasGround = true;
    private static long totemUntil;
    private static World totemWorld;
    private static World lastWorld;

    private VisualEffects() { }

    private static ParticleEffect greenDust(float size) {
        return new DustParticleEffect(0x8CFF38, size);
    }

    private static void emit(MinecraftClient mc, ParticleEffect type, double x, double y, double z,
                             double vx, double vy, double vz) {
        ParticleBudget.add(mc.world, type, x, y, z, vx, vy, vz);
    }

    private static void ring(MinecraftClient mc, ParticleEffect type, double x, double y, double z,
                             double radius, int count) {
        int points = mc.getCurrentFps() > 0 && mc.getCurrentFps() < 35 ? Math.max(6, count / 2) : count;
        for (int i = 0; i < points; i++) {
            double a = Math.PI * 2.0 * i / points;
            emit(mc, type, x + Math.cos(a) * radius, y, z + Math.sin(a) * radius, 0, 0, 0);
        }
    }

    static void reset() {
        ticks = 0;
        wasGround = true;
        totemUntil = 0;
        totemWorld = null;
        lastWorld = null;
    }

    /** Called by the entity-status mixin for the local player's vanilla totem-pop event. */
    public static void totemPop() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || !Config.on("TotemSoul") || Config.totem != 4) return;
        totemWorld = mc.world;
        totemUntil = System.currentTimeMillis() + 1650L;
    }

    static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null || Config.off) return;
        if (lastWorld != mc.world) {
            lastWorld = mc.world;
            wasGround = mc.player.isOnGround();
            totemUntil = 0;
            totemWorld = null;
        }
        ticks++;
        var p = mc.player;
        var random = p.getRandom();
        double x = p.getX(), y = p.getY(), z = p.getZ();
        double dx = x - p.lastX, dz = z - p.lastZ;
        boolean sky = mc.world.isSkyVisible(p.getBlockPos());
        long dayTime = mc.world.getTimeOfDay() % 24000L;
        boolean night = dayTime >= 13000 && dayTime <= 23000;
        boolean lowFps = mc.getCurrentFps() > 0 && mc.getCurrentFps() < 40;

        // 1–9: layered night-sky effects.
        if (sky && night) {
            if (Config.on("Aurora") && ticks % (lowFps ? 12 : 5) == 0) {
                for (int i = 0; i < 4; i++) {
                    double a = ticks * .018 + i * .72;
                    emit(mc, greenDust(.8f), x + Math.cos(a) * 13, y + 15 + Math.sin(a * 1.7) * 2,
                            z + Math.sin(a) * 13, -Math.sin(a) * .012, .002, Math.cos(a) * .012);
                }
            }
            if (Config.on("Constellations") && ticks % 18 == 0) {
                for (int i = 0; i < 6; i++) {
                    double a = i * Math.PI / 3.0;
                    emit(mc, ParticleTypes.END_ROD, x + Math.cos(a) * 17, y + 19 + (i % 2) * 1.4,
                            z + Math.sin(a) * 17, 0, 0, 0);
                }
            }
            if (Config.on("MeteorShower") && ticks % 180 == 0) {
                double sx = x + random.nextInt(25) - 12, sz = z + random.nextInt(25) - 12;
                double sy = y + 20 + random.nextInt(5);
                for (int i = 0; i < 7; i++)
                    emit(mc, ParticleTypes.FIREWORK, sx - i * .45, sy - i * .28, sz + i * .35, -.03, -.025, .02);
            }
            if (Config.on("Starfield") && ticks % (lowFps ? 12 : 6) == 0)
                emit(mc, ParticleTypes.END_ROD, x + random.nextInt(33) - 16, y + 12 + random.nextInt(10),
                        z + random.nextInt(33) - 16, 0, .001, 0);
            if (Config.on("MoonHalo") && ticks % 20 == 0) {
                double phase = ticks * .01;
                for (int i = 0; i < 8; i++) {
                    double a = phase + i * Math.PI / 4.0;
                    emit(mc, greenDust(.65f), x + Math.cos(a) * 4, y + 20, z + Math.sin(a) * 4, 0, 0, 0);
                }
            }
            if (Config.on("Nebula") && ticks % (lowFps ? 14 : 8) == 0)
                for (int i = 0; i < 3; i++)
                    emit(mc, ParticleTypes.PORTAL, x + random.nextInt(19) - 9, y + 13 + random.nextInt(5),
                            z + random.nextInt(19) - 9, 0, .012, 0);
            if (Config.on("SkySparks") && ticks % (lowFps ? 16 : 9) == 0)
                for (int i = 0; i < 2; i++)
                    emit(mc, ParticleTypes.ELECTRIC_SPARK, x + random.nextInt(23) - 11, y + 10 + random.nextInt(8),
                            z + random.nextInt(23) - 11, 0, .012, 0);
            if (Config.on("SkyComet") && ticks % 48 == 0) {
                double sx = x + random.nextInt(17) - 8, sy = y + 18, sz = z + random.nextInt(17) - 8;
                for (int i = 0; i < 5; i++)
                    emit(mc, ParticleTypes.END_ROD, sx - i * .5, sy - i * .22, sz + i * .3, -.02, -.01, .01);
            }
            if (Config.on("Eclipse") && ticks % 24 == 0)
                ring(mc, ParticleTypes.SOUL_FIRE_FLAME, x, y + 16, z, 3.2, 8);
        }

        // 10–17: environment-specific ambience.
        if (Config.on("FireflyOrbit") && night && ticks % (lowFps ? 8 : 4) == 0) {
            for (int i = 0; i < 2; i++) {
                double a = ticks * .12 + i * Math.PI;
                emit(mc, ParticleTypes.END_ROD, x + Math.cos(a) * 1.4, y + .8 + Math.sin(a * 1.8) * .35,
                        z + Math.sin(a) * 1.4, 0, .006, 0);
            }
        }
        if (Config.on("FrostMist") && sky && night && ticks % 11 == 0)
            emit(mc, ParticleTypes.WHITE_ASH, x + random.nextDouble() * 3 - 1.5, y + .4,
                    z + random.nextDouble() * 3 - 1.5, 0, .008, 0);
        if (Config.on("CaveMotes") && !sky && ticks % (lowFps ? 10 : 6) == 0)
            emit(mc, ParticleTypes.END_ROD, x + random.nextDouble() * 5 - 2.5,
                    y + random.nextDouble() * 3, z + random.nextDouble() * 5 - 2.5, 0, .006, 0);
        if (Config.on("WaterSparkles") && p.isSubmergedInWater() && ticks % 4 == 0)
            for (int i = 0; i < 2; i++)
                emit(mc, ParticleTypes.BUBBLE_POP, x + random.nextDouble() - .5, y + .4 + random.nextDouble(),
                        z + random.nextDouble() - .5, 0, .025, 0);
        if (Config.on("EmberField") && mc.world.getRegistryKey() == World.NETHER && ticks % 5 == 0)
            emit(mc, ParticleTypes.SOUL_FIRE_FLAME, x + random.nextDouble() * 3 - 1.5, y + random.nextDouble() * 2,
                    z + random.nextDouble() * 3 - 1.5, 0, .012, 0);
        if (Config.on("CherryVortex") && sky && ticks % 5 == 0) {
            double a = ticks * .16;
            emit(mc, ParticleTypes.CHERRY_LEAVES, x + Math.cos(a) * 1.5, y + 1.5,
                    z + Math.sin(a) * 1.5, -Math.sin(a) * .025, -.018, Math.cos(a) * .025);
        }
        if (Config.on("LeafDrift") && sky && ticks % 12 == 0)
            emit(mc, ParticleTypes.CHERRY_LEAVES, x + random.nextInt(9) - 4, y + 4,
                    z + random.nextInt(9) - 4, .005, -.025, .003);
        if (Config.on("RainGlow") && mc.world.isRaining() && sky && ticks % 7 == 0)
            emit(mc, ParticleTypes.END_ROD, x + random.nextInt(13) - 6, y + 4 + random.nextInt(5),
                    z + random.nextInt(13) - 6, 0, -.025, 0);

        // 18–25: movement and player-centred animations.
        if (Config.on("RuneOrbit") && ticks % (lowFps ? 6 : 3) == 0) {
            for (int i = 0; i < 3; i++) {
                double a = ticks * .095 + i * Math.PI * 2 / 3.0;
                emit(mc, ParticleTypes.ENCHANTED_HIT, x + Math.cos(a) * .8, y + 1.1 + Math.sin(a * 2) * .18,
                        z + Math.sin(a) * .8, 0, .006, 0);
            }
        }
        if (Config.on("SpiritOrbit") && ticks % 7 == 0) {
            double a = ticks * .07;
            emit(mc, ParticleTypes.SOUL_FIRE_FLAME, x + Math.cos(a) * 1.05, y + 1.1,
                    z + Math.sin(a) * 1.05, 0, .01, 0);
            emit(mc, ParticleTypes.SOUL_FIRE_FLAME, x - Math.cos(a) * 1.05, y + .65,
                    z - Math.sin(a) * 1.05, 0, .01, 0);
        }
        if (Config.on("PulseAura") && ticks % 24 == 0)
            ring(mc, greenDust(.65f), x, y + .08, z, .75, 12);
        if (Config.on("SprintBurst") && p.isSprinting() && p.getVelocity().horizontalLengthSquared() > .02 && ticks % 4 == 0) {
            double len = Math.sqrt(dx * dx + dz * dz);
            if (len > .001) {
                double bx = -dx / len, bz = -dz / len;
                for (int i = 0; i < 3; i++)
                    emit(mc, ParticleTypes.ELECTRIC_SPARK, x + bx * (.5 + i * .25), y + .12,
                            z + bz * (.5 + i * .25), bx * .025, .01, bz * .025);
            }
        }
        boolean onGround = p.isOnGround();
        if (Config.on("JumpBurst") && wasGround && !onGround && p.getVelocity().y > 0)
            ring(mc, ParticleTypes.END_ROD, x, y + .06, z, .85, 12);
        if (Config.on("LandingBurst") && !wasGround && onGround) {
            ring(mc, ParticleTypes.CLOUD, x, y + .05, z, 1.05, 12);
            emit(mc, ParticleTypes.ELECTRIC_SPARK, x, y + .2, z, 0, .05, 0);
        }
        if (Config.on("FootstepGlow") && onGround && Math.sqrt(dx * dx + dz * dz) > .06 && ticks % (lowFps ? 10 : 6) == 0)
            emit(mc, ParticleTypes.END_ROD, x, y + .08, z, 0, .018, 0);
        wasGround = onGround;

        // The skull burst is tied exclusively to the fifth (skull) totem skin.
        if (Config.on("TotemSoul") && Config.totem == 4 && totemUntil > System.currentTimeMillis()
                && totemWorld == mc.world && ticks % 3 == 0) {
            emit(mc, greenDust(1.05f), x + random.nextDouble() * .8 - .4, y + .8,
                    z + random.nextDouble() * .8 - .4, 0, .035, 0);
            emit(mc, ParticleTypes.ELECTRIC_SPARK, x + random.nextDouble() * .8 - .4, y + 1.1,
                    z + random.nextDouble() * .8 - .4, 0, .025, 0);
        }
    }

    static void renderTotem(DrawContext context) {
        long remaining = totemUntil - System.currentTimeMillis();
        if (remaining <= 0 || totemWorld != MinecraftClient.getInstance().world
                || !Config.on("TotemSoul") || Config.totem != 4) return;
        int w = context.getScaledWindowWidth(), h = context.getScaledWindowHeight();
        float progress = 1f - remaining / 1650f;
        float pulse = progress < .2f ? .7f + progress * 1.5f : 1f - Math.max(0, progress - .82f) * 1.5f;
        int size = Math.max(32, Math.round((62 + 20 * (float) Math.sin(progress * Math.PI)) * pulse));
        int x = w / 2 - size / 2;
        int y = h / 2 - size / 2 - Math.round(progress * 66);
        context.getMatrices().pushMatrix();
        context.getMatrices().translate(w / 2f, h / 2f);
        context.getMatrices().scale(pulse, pulse);
        context.getMatrices().translate(-w / 2f, -h / 2f);
        context.drawTexture(RenderPipelines.GUI_TEXTURED, TOTEM_SKULL, x, y, 0, 0, size, size, 64, 64);
        context.getMatrices().popMatrix();
    }
}
