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

    // Reuse immutable particle descriptors instead of allocating them on every tick.
    private static final DustParticleEffect GREEN_DUST_80 = new DustParticleEffect(0x8CFF38, .8f);
    private static final DustParticleEffect GREEN_DUST_65 = new DustParticleEffect(0x8CFF38, .65f);
    private static final DustParticleEffect GREEN_DUST_105 = new DustParticleEffect(0x8CFF38, 1.05f);
    private static final DustParticleEffect BUTTERFLY_CYAN = new DustParticleEffect(0x75E7FF, .9f);
    private static final DustParticleEffect BUTTERFLY_PURPLE = new DustParticleEffect(0xB58CFF, .85f);
    private static final DustParticleEffect BUTTERFLY_PINK = new DustParticleEffect(0xFF91D5, .9f);
    private static final DustParticleEffect BUTTERFLY_CYAN_SMALL = new DustParticleEffect(0x75E7FF, .85f);
    private static final DustParticleEffect GOLD_DUST = new DustParticleEffect(0xFFE7A0, .75f);
    private static final DustParticleEffect WATER_DUST = new DustParticleEffect(0xA9E9FF, .7f);
    private static final DustParticleEffect WING_BLUE = new DustParticleEffect(0x7CCBFF, .85f);
    private static final DustParticleEffect WING_PURPLE = new DustParticleEffect(0xC58BFF, .85f);
    private static final DustParticleEffect WING_GLOW = new DustParticleEffect(0x8B83FF, .55f);

    private VisualEffects() { }

    private static void emit(MinecraftClient mc, ParticleEffect type, double x, double y, double z,
                             double vx, double vy, double vz) {
        ParticleBudget.add(mc.world, type, x, y, z, vx, vy, vz);
    }

    private static void skyParticle(MinecraftClient mc, ParticleEffect type,
                                    double forward, double lateral, double height,
                                    double vx, double vy, double vz) {
        var player = mc.player;
        double yaw = Math.toRadians(player.getYaw());
        double forwardX = -Math.sin(yaw), forwardZ = Math.cos(yaw);
        double rightX = forwardZ, rightZ = -forwardX;
        double px = player.getX() + forwardX * forward + rightX * lateral;
        double pz = player.getZ() + forwardZ * forward + rightZ * lateral;
        ParticleBudget.add(mc.world, type, false, false, px, player.getY() + height, pz, vx, vy, vz);
    }

    private static void skyRing(MinecraftClient mc, ParticleEffect type, double forward,
                                double radius, double height, double verticalRadius,
                                int count, double phase) {
        for (int i = 0; i < count; i++) {
            double angle = phase + Math.PI * 2.0 * i / count;
            skyParticle(mc, type, forward, Math.cos(angle) * radius,
                    height + Math.sin(angle) * verticalRadius, 0, 0, 0);
        }
    }

    private static void ring(MinecraftClient mc, ParticleEffect type, double x, double y, double z,
                             double radius, int count) {
        int fps = mc.getCurrentFps();
        int points = fps > 0 && fps < 35 ? Math.max(6, count / 2) : count;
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
        int currentFps = mc.getCurrentFps();
        boolean lowFps = currentFps > 0 && currentFps < 40;

        // Sky particles are anchored in front of the camera and work at any time of day.
        if (sky) {
            // Sky Life: client-only ambient fireflies and tiny bird silhouettes.
            if (Config.on("SkyFireflies") && ticks % (lowFps ? 9 : 5) == 0) {
                int density = Math.max(1, Math.min(4, Config.OPT.getOrDefault("skyLifeDensity", 2)));
                for (int i = 0; i < density; i++) {
                    double phase = ticks * .035 + i * 2.1;
                    skyParticle(mc, i % 2 == 0 ? GOLD_DUST : BUTTERFLY_CYAN,
                            16 + i * 1.5, Math.sin(phase) * 7, 9 + Math.cos(phase * 1.4) * 2,
                            -Math.sin(phase) * .008, .002, Math.cos(phase) * .008);
                    if (ticks % 15 == 0)
                        skyParticle(mc, ParticleTypes.END_ROD, 16 + i * 1.5,
                                Math.sin(phase) * 7, 9 + Math.cos(phase * 1.4) * 2, 0, 0, 0);
                }
            }
            if (Config.on("SkyBirds") && ticks % (lowFps ? 12 : 7) == 0) {
                for (int flock = 0; flock < 2; flock++) {
                    double phase = ticks * .025 + flock * Math.PI;
                    double forward = 20 + flock * 4;
                    double lateral = Math.sin(phase) * 8;
                    double height = 13 + Math.cos(phase * .7) * 2;
                    double vx = -.012, vz = .008 * Math.cos(phase);
                    // Three tiny particle strokes suggest a distant flying bird.
                    skyParticle(mc, ParticleTypes.WHITE_ASH, forward, lateral, height, vx, .001, vz);
                    skyParticle(mc, ParticleTypes.WHITE_ASH, forward, lateral - .22, height + .12, vx, .001, vz);
                    skyParticle(mc, ParticleTypes.WHITE_ASH, forward, lateral + .22, height + .12, vx, .001, vz);
                }
            }
            if (SkyEffectRules.shouldEmit(true, Config.on("Aurora"), ticks, 5, 0)) {
                for (int i = 0; i < 4; i++) {
                    double a = ticks * .018 + i * .72;
                    skyParticle(mc, GREEN_DUST_80, 13 + i * .35, Math.cos(a) * 4,
                            12 + Math.sin(a * 1.7) * 1.6, -Math.sin(a) * .012, .002, Math.cos(a) * .012);
                }
            }
            if (SkyEffectRules.shouldEmit(true, Config.on("Constellations"), ticks, 18, 3)) {
                double[][] stars = {{-3, 0}, {-1, 2}, {1, 1}, {3, 3}, {2, -2}, {-2, -3}};
                for (double[] star : stars)
                    skyParticle(mc, ParticleTypes.END_ROD, 14, star[0], 12 + star[1], 0, 0, 0);
            }
            if (SkyEffectRules.shouldEmit(true, Config.on("MeteorShower"), ticks, 180, 22)) {
                double distance = 12 + random.nextInt(6);
                double lateral = random.nextInt(11) - 5;
                double height = 13 + random.nextInt(3);
                for (int i = 0; i < 7; i++)
                    skyParticle(mc, ParticleTypes.FIREWORK, distance - i * .45, lateral - i * .3,
                            height + i * .28, -.03, -.025, .02);
            }
            if (SkyEffectRules.shouldEmit(true, Config.on("Starfield"), ticks, lowFps ? 12 : 6, 1))
                skyParticle(mc, ParticleTypes.END_ROD, 10 + random.nextInt(9), random.nextInt(13) - 6,
                        9 + random.nextInt(7), 0, .001, 0);
            if (SkyEffectRules.shouldEmit(true, Config.on("MoonHalo"), ticks, 20, 7))
                skyRing(mc, GREEN_DUST_65, 16, 3.2, 13, 1.2, 8, ticks * .01);
            if (SkyEffectRules.shouldEmit(true, Config.on("Nebula"), ticks, lowFps ? 14 : 8, 2)) {
                for (int i = 0; i < 3; i++)
                    skyParticle(mc, ParticleTypes.PORTAL, 11 + random.nextInt(8), random.nextInt(13) - 6,
                            10 + random.nextInt(5), 0, .012, 0);
            }
            if (SkyEffectRules.shouldEmit(true, Config.on("SkySparks"), ticks, lowFps ? 16 : 9, 4)) {
                for (int i = 0; i < 2; i++)
                    skyParticle(mc, ParticleTypes.ELECTRIC_SPARK, 9 + random.nextInt(9), random.nextInt(13) - 6,
                            8 + random.nextInt(8), 0, .012, 0);
            }
            if (SkyEffectRules.shouldEmit(true, Config.on("SkyComet"), ticks, 48, 11)) {
                double distance = 13 + random.nextInt(5);
                double lateral = random.nextInt(9) - 4;
                for (int i = 0; i < 5; i++)
                    skyParticle(mc, ParticleTypes.END_ROD, distance - i * .5, lateral - i * .25,
                            13 + i * .22, -.02, -.01, .01);
            }
            if (SkyEffectRules.shouldEmit(true, Config.on("Eclipse"), ticks, 24, 13))
                skyRing(mc, ParticleTypes.SOUL_FIRE_FLAME, 15, 2.8, 12, 1.4, 8, ticks * .025);
        }

        // 10–17: environment-specific ambience.
        if (Config.on("FireflyOrbit") && night && ticks % (lowFps ? 8 : 4) == 0) {
            for (int i = 0; i < 2; i++) {
                double a = ticks * .12 + i * Math.PI;
                emit(mc, ParticleTypes.END_ROD, x + Math.cos(a) * 1.4, y + .8 + Math.sin(a * 1.8) * .35,
                        z + Math.sin(a) * 1.4, 0, .006, 0);
            }
        }
        // Delicate particle butterflies: paired luminous wings, a bright body and a slow figure-eight flight.
        if (Config.on("Butterflies") && ticks % (lowFps ? 10 : 6) == 0) {
            for (int butterfly = 0; butterfly < 2; butterfly++) {
                double phase = ticks * .045 + butterfly * Math.PI;
                double orbitX = x + Math.cos(phase) * 2.15;
                double orbitY = y + 1.25 + Math.sin(phase * 2.0) * .42;
                double orbitZ = z + Math.sin(phase) * 1.65;
                double wingBeat = .12 + Math.abs(Math.sin(ticks * .22 + butterfly)) * .24;
                double tilt = Math.sin(phase) * .10;
                emit(mc, BUTTERFLY_CYAN,
                        orbitX - wingBeat, orbitY + tilt + .10, orbitZ, 0, .006, 0);
                emit(mc, BUTTERFLY_PURPLE,
                        orbitX - wingBeat * .65, orbitY + tilt - .08, orbitZ, 0, .006, 0);
                emit(mc, BUTTERFLY_PINK,
                        orbitX + wingBeat, orbitY - tilt + .10, orbitZ, 0, .006, 0);
                emit(mc, BUTTERFLY_CYAN_SMALL,
                        orbitX + wingBeat * .65, orbitY - tilt - .08, orbitZ, 0, .006, 0);
                emit(mc, ParticleTypes.END_ROD, orbitX, orbitY, orbitZ, 0, .008, 0);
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
            ring(mc, GREEN_DUST_65, x, y + .08, z, .75, 12);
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

        // Extra Visual Studio ambience: conservative particle-based fallbacks, all budgeted.
        if (sky && Config.on("VolumetricSunrays") && ticks % 18 == 0)
            skyParticle(mc, ParticleTypes.END_ROD, 9, random.nextInt(7) - 3, 5 + random.nextInt(4), 0, -.006, 0);
        if (Config.on("WaterCaustics") && p.isSubmergedInWater() && ticks % 8 == 0)
            emit(mc, ParticleTypes.BUBBLE_POP, x + random.nextDouble() - .5, y + .25, z + random.nextDouble() - .5, 0, .012, 0);
        if (Config.on("GlassRefraction") && ticks % 13 == 0)
            emit(mc, ParticleTypes.END_ROD, x + random.nextDouble() * 2 - 1, y + 1 + random.nextDouble(), z + random.nextDouble() * 2 - 1, 0, .004, 0);
        if (Config.on("HeatDistortion") && mc.world.getBlockState(p.getBlockPos().down()).isOf(net.minecraft.block.Blocks.LAVA) && ticks % 5 == 0)
            emit(mc, ParticleTypes.FLAME, x + random.nextDouble() - .5, y + .2, z + random.nextDouble() - .5, 0, .025, 0);
        if (Config.on("DynamicClouds") && sky && ticks % 12 == 0)
            skyParticle(mc, ParticleTypes.CLOUD, 12, random.nextInt(11) - 5, 8 + random.nextInt(4), .008, 0, 0);
        if (Config.on("CloudShadows") && sky && ticks % 16 == 0)
            emit(mc, ParticleTypes.WHITE_ASH, x + random.nextInt(9) - 4, y + 4, z + random.nextInt(9) - 4, .002, 0, .002);
        if (Config.on("LightShafts") && !sky && ticks % 9 == 0)
            emit(mc, ParticleTypes.END_ROD, x + random.nextDouble() * 3 - 1.5, y + 1 + random.nextDouble() * 2, z + random.nextDouble() * 3 - 1.5, 0, -.008, 0);
        if (Config.on("WetSurface") && mc.world.isRaining() && ticks % 10 == 0)
            emit(mc, ParticleTypes.DRIPPING_WATER, x + random.nextDouble() * 3 - 1.5, y + 2, z + random.nextDouble() * 3 - 1.5, 0, -.02, 0);
        if (Config.on("SnowAccumulationFx") && sky && mc.world.isRaining() && ticks % 11 == 0)
            emit(mc, ParticleTypes.SNOWFLAKE, x + random.nextDouble() * 4 - 2, y + 2.5, z + random.nextDouble() * 4 - 2, 0, -.012, 0);
        if (Config.on("LightningFlash") && mc.world.isThundering() && ticks % 28 == 0)
            emit(mc, ParticleTypes.ELECTRIC_SPARK, x + random.nextDouble() * 8 - 4, y + 3, z + random.nextDouble() * 8 - 4, 0, .04, 0);
        if (Config.on("CrystalReflections") && ticks % 10 == 0)
            emit(mc, ParticleTypes.END_ROD, x + random.nextDouble() * 2 - 1, y + .8 + random.nextDouble(), z + random.nextDouble() * 2 - 1, 0, .006, 0);
        if (Config.on("PortalDistortion") && mc.world.getRegistryKey() == World.END && ticks % 8 == 0)
            emit(mc, ParticleTypes.PORTAL, x + random.nextDouble() * 3 - 1.5, y + 1, z + random.nextDouble() * 3 - 1.5, 0, .012, 0);
        if (Config.on("WaterfallMist") && p.isTouchingWater() && ticks % 8 == 0)
            emit(mc, ParticleTypes.CLOUD, x + random.nextDouble() * 2 - 1, y + .5 + random.nextDouble(), z + random.nextDouble() * 2 - 1, 0, .008, 0);
        if (Config.on("FloatingDustRays") && sky && ticks % 9 == 0)
            skyParticle(mc, GOLD_DUST, 8, random.nextInt(9) - 4, 6 + random.nextInt(4), 0, .004, 0);
        if (Config.on("LavaFlowGlow") && mc.world.getBlockState(p.getBlockPos().down()).isOf(net.minecraft.block.Blocks.LAVA) && ticks % 7 == 0)
            emit(mc, ParticleTypes.SOUL_FIRE_FLAME, x + random.nextDouble() - .5, y + .1, z + random.nextDouble() - .5, 0, .016, 0);
        if (Config.on("BiomeAtmosphere") && ticks % 12 == 0)
            emit(mc, ParticleTypes.END_ROD, x + random.nextDouble() * 4 - 2, y + 1 + random.nextDouble() * 2, z + random.nextDouble() * 4 - 2, 0, .004, 0);
        if (Config.on("DepthFog") && sky && ticks % 13 == 0)
            skyParticle(mc, ParticleTypes.WHITE_ASH, 16, random.nextInt(13) - 6, 3 + random.nextInt(5), 0, 0, 0);
        if (Config.on("GlassShards") && ticks % 10 == 0)
            emit(mc, WATER_DUST, x + random.nextDouble() * 2 - 1, y + .6 + random.nextDouble(), z + random.nextDouble() * 2 - 1, 0, .012, 0);
        if (Config.on("EnergyWings") && ticks % (lowFps ? 12 : 7) == 0) {
            double wing = Math.sin(ticks * .12) * .8;
            emit(mc, WING_BLUE, x - .7, y + 1.1 + wing, z - .25, -.008, .01, 0);
            emit(mc, WING_PURPLE, x + .7, y + 1.1 - wing, z - .25, .008, .01, 0);
        }
        if (Config.on("ShadowSilhouette") && ticks % 14 == 0)
            emit(mc, WING_GLOW, x, y + 1.0, z - .55, 0, .003, 0);
        if (Config.on("AmbientOcclusionFx") && ticks % 15 == 0)
            emit(mc, ParticleTypes.SMOKE, x + random.nextDouble() * 1.5 - .75, y + .1, z + random.nextDouble() * 1.5 - .75, 0, .002, 0);
        if (Config.on("RainbowRefraction") && ticks % 6 == 0) {
            int rgb = java.awt.Color.HSBtoRGB((ticks % 120) / 120f, .8f, 1f) & 0xFFFFFF;
            emit(mc, new DustParticleEffect(rgb, .7f), x + random.nextDouble() * 2 - 1, y + .8 + random.nextDouble(), z + random.nextDouble() * 2 - 1, 0, .006, 0);
        }
        if (Config.on("WindDirectionFx") && sky && ticks % 8 == 0)
            skyParticle(mc, ParticleTypes.CLOUD, 7, random.nextInt(9) - 4, 2 + random.nextInt(3), .018, 0, .004);
        if (Config.on("DimensionalRift") && ticks % 9 == 0)
            emit(mc, ParticleTypes.PORTAL, x + Math.cos(ticks * .08) * 1.6, y + 1 + Math.sin(ticks * .08) * .5, z + Math.sin(ticks * .08) * 1.6, 0, .008, 0);
        if (Config.on("CinematicFocus") && ticks % 18 == 0)
            emit(mc, ParticleTypes.END_ROD, x + random.nextDouble() * 2 - 1, y + 1.4, z + random.nextDouble() * 2 - 1, 0, .002, 0);

        // The skull burst is tied exclusively to the fifth (skull) totem skin.
        if (Config.on("TotemSoul") && Config.totem == 4 && totemUntil > System.currentTimeMillis()
                && totemWorld == mc.world && ticks % 3 == 0) {
            emit(mc, GREEN_DUST_105, x + random.nextDouble() * .8 - .4, y + .8,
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
