package glass;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import glass.mixin.ScreenAccessor;
import net.minecraft.text.Text;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class GlassVisuals implements ClientModInitializer {
    private KeyBinding menu, zoom, pearl, vanilla, freecam, autoBuff;
    private int oldFov = -1, oldMax = -1, oldView = -1, oldSim = -1;
    private double oldGamma = -1.0;
    private boolean wasGround = true, sprinting, sneaking;

    @Override public void onInitializeClient() {
        Config.load();
        SmartConfigs.init();
        Extras.init();
        Fun.init();
        var category = KeyBinding.Category.create(Identifier.of("glassvisuals", "main"));
        menu = KeyBindingHelper.registerKeyBinding(new KeyBinding("Glass Visuals menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));
        zoom = KeyBindingHelper.registerKeyBinding(new KeyBinding("Glass Visuals zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, category));
        Tags.init();
        Plus.init();
        News.init();
        Fifteen.init();
        // vanilla hides the player list when you are alone in your own world; show ours anyway
        HudElementRegistry.addLast(Identifier.of("glassvisuals", "solo_tab"), (ctx, counter) -> {
            var mc = MinecraftClient.getInstance();
            if (Config.on("TabList") && mc.options.playerListKey.isPressed() && mc.isInSingleplayer() && mc.world != null
                    && mc.player != null && mc.player.networkHandler != null
                    && mc.player.networkHandler.getListedPlayerListEntries().size() <= 1
                    && mc.world.getScoreboard().getObjectiveForSlot(net.minecraft.scoreboard.ScoreboardDisplaySlot.LIST) == null)
                mc.inGameHud.getPlayerListHud().render(ctx, ctx.getScaledWindowWidth(), mc.world.getScoreboard(), null);
        });
        vanilla = KeyBindingHelper.registerKeyBinding(new KeyBinding("Glass Visuals off", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_CONTROL, category));
        pearl = KeyBindingHelper.registerKeyBinding(new KeyBinding("Glass Visuals PER", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, category));
        autoBuff = KeyBindingHelper.registerKeyBinding(new KeyBinding("NovaGlass Auto Buff", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_B, category));
        freecam = KeyBindingHelper.registerKeyBinding(new KeyBinding("NovaGlass Free Camera", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_F6, category));
        Freecam.init();
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, helper, context) -> {
            if (entityRenderer instanceof PlayerEntityRenderer playerRenderer) {
                @SuppressWarnings({"rawtypes", "unchecked"})
                var feature = new NovaWingsFeatureRenderer(playerRenderer, context);
                helper.register(feature);
                helper.register(new MiniPetFeatureRenderer(playerRenderer));
            }
        });
        net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AFTER_INIT.register((mc, screen, w, h) -> {
            if (screen instanceof GameMenuScreen) {
                ((ScreenAccessor) screen).nova$addDrawableChild(ButtonWidget.builder(Text.literal("NovaGlass: меню"), b -> mc.setScreen(new Menu()))
                        .dimensions(w / 2 + 104, h / 4 + 8, 92, 20).build());
                ((ScreenAccessor) screen).nova$addDrawableChild(ButtonWidget.builder(Text.literal("NovaGlass: Admin Menu"), b -> mc.setScreen(new AdminAddonScreen(screen)))
                        .dimensions(w / 2 + 104, h / 4 + 80, 92, 20).build());
                ((ScreenAccessor) screen).nova$addDrawableChild(ButtonWidget.builder(Text.literal("NovaGlass: обучение"), b -> mc.setScreen(new TrainingScreen(screen)))
                        .dimensions(w / 2 + 104, h / 4 + 56, 92, 20).build());
                ((ScreenAccessor) screen).nova$addDrawableChild(ButtonWidget.builder(Text.literal(Config.off ? "NovaGlass: ВКЛ" : "NovaGlass: ВЫКЛ"), b -> {
                    Config.off = !Config.off;
                    Config.save();
                    b.setMessage(Text.literal(Config.off ? "NovaGlass: ВКЛ" : "NovaGlass: ВЫКЛ"));
                    if (Config.off) Freecam.stop(mc);
                }).dimensions(w / 2 + 104, h / 4 + 32, 92, 20).build());
            }
        });
        HudElementRegistry.addLast(Identifier.of("glassvisuals", "hud"), (ctx, counter) -> Hud.render(ctx));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> {
            if (oldFov >= 0) mc.options.getFov().setValue(oldFov);
            if (oldMax >= 0) mc.options.getMaxFps().setValue(oldMax);
            if (oldView > 0) mc.options.getViewDistance().setValue(oldView);
            if (oldSim > 0) mc.options.getSimulationDistance().setValue(oldSim);
            if (oldGamma >= 0) mc.options.getGamma().setValue(oldGamma);
            mc.options.write();
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient()) {
                Actions.target = entity;
                if (entity instanceof net.minecraft.entity.LivingEntity living) Fifteen.attack(living);
                Actions.targetTime = System.currentTimeMillis();
                for (int i = 0; i < 6; i++) {
                    if (Config.on("Hearts")) ParticleBudget.add(world, net.minecraft.particle.ParticleTypes.HEART, entity.getParticleX(.8), entity.getRandomBodyY(), entity.getParticleZ(.8), 0, 0, 0);
                    if (Config.on("CritStars")) ParticleBudget.add(world, net.minecraft.particle.ParticleTypes.ENCHANTED_HIT, entity.getParticleX(.8), entity.getRandomBodyY(), entity.getParticleZ(.8), 0, 0, 0);
                }
            }
            if (world.isClient() && Config.on("HitParticles"))
                for (int i = 0; i < 24; i++)
                    ParticleBudget.add(world, dust(1.0f), false, false, entity.getParticleX(.8), entity.getRandomBodyY(), entity.getParticleZ(.8), 0, 0, 0);
            return ActionResult.PASS;
        });
    }

    private static DustParticleEffect dust(float size) {
        int c = Config.dust == 0 ? Config.accent() : Config.pick(Config.dust);
        return new DustParticleEffect(c & 0xFFFFFF, size);
    }

    private void tick(MinecraftClient mc) {
        while (vanilla.wasPressed()) { Plus.toggle(); Config.save(); }
        while (freecam.wasPressed()) if (!Config.off) Freecam.toggle(mc);
        if (Config.off) Freecam.stop(mc);
        Freecam.tick(mc);
        while (menu.wasPressed()) if (mc.currentScreen == null) mc.setScreen(new Menu());
        boolean z = Config.on("Zoom") && zoom.isPressed() && mc.currentScreen == null;
        if (z && oldFov < 0) { oldFov = mc.options.getFov().getValue(); mc.options.getFov().setValue(Plus.num("Zoom", "fov")); }
        else if (!z && oldFov >= 0) { mc.options.getFov().setValue(oldFov); oldFov = -1; }

        boolean fullbright = Config.on("Fullbright");
        if (fullbright) {
            if (oldGamma < 0) oldGamma = mc.options.getGamma().getValue();
            mc.options.getGamma().setValue(1.0);
        } else if (oldGamma >= 0) {
            mc.options.getGamma().setValue(oldGamma);
            oldGamma = -1.0;
        }
        if (Config.on("LowMemory") && !mc.isWindowFocused()) {
            if (oldMax < 0) { oldMax = mc.options.getMaxFps().getValue(); mc.options.getMaxFps().setValue(30); }
        } else if (oldMax >= 0) { mc.options.getMaxFps().setValue(oldMax); oldMax = -1; }
        var view = mc.options.getViewDistance();
        var sim = mc.options.getSimulationDistance();
        if (Config.on("LowMemory")) {
            if (view.getValue() > 20) { oldView = view.getValue(); view.setValue(20); }
            if (sim.getValue() > 10) { oldSim = sim.getValue(); sim.setValue(10); }
        } else {
            if (oldView > 0) view.setValue(oldView);
            if (oldSim > 0) sim.setValue(oldSim);
            oldView = oldSim = -1;
        }
        Actions.tickPearl(mc);
        Actions.tickBuff(mc);
        if (Config.off) {
            if (sprinting) { mc.options.sprintKey.setPressed(false); sprinting = false; }
            if (sneaking) { mc.options.sneakKey.setPressed(false); sneaking = false; }
            return;
        }
        if (mc.player == null || mc.world == null) { MiniMap.reset(); return; }
        MiniMap.tick(mc);
        CombatFeed.tick(mc);

        if (Config.on("ToggleSprint") && mc.currentScreen == null) { mc.options.sprintKey.setPressed(true); sprinting = true; }
        else if (sprinting) { mc.options.sprintKey.setPressed(false); sprinting = false; }

        Extras.setDay(mc);

        Actions.totem(mc);
        while (pearl.wasPressed()) Actions.pearl(mc);
        while (autoBuff.wasPressed()) Actions.queueBuff(mc);
        // Give sky effects the first share of the per-tick cosmetic particle budget.
        VisualEffects.tick(mc);
        Fx.tick(mc, dust(.6f));
        More.tick(mc);
        News.tick(mc);
        Fifteen.tick(mc, dust(.8f));
        if (Config.on("SneakToggle") && mc.currentScreen == null) { mc.options.sneakKey.setPressed(true); sneaking = true; }
        else if (sneaking) { mc.options.sneakKey.setPressed(false); sneaking = false; }
        var t = Actions.target;
        if (Config.on("TargetRing") && t != null && t.isAlive() && !t.isInvisible() && t.getEntityWorld() == mc.world
                && System.currentTimeMillis() - Actions.targetTime < Plus.num("TargetRing", "time") * 1000L) {
            double ry = t.getY() + t.getHeight() * (.5 + .5 * Math.sin(System.currentTimeMillis() / 250.0));
            int dots = Plus.num("TargetRing", "count");
            for (int i = 0; i < dots; i++) {
                double a = i * Math.PI * 2 / dots;
                ParticleBudget.add(mc.world, dust(.5f), false, false, t.getX() + Math.cos(a) * t.getWidth(), ry, t.getZ() + Math.sin(a) * t.getWidth(), 0, 0, 0);
            }
        }
        var p = mc.player;
        double x = p.getX(), y = p.getY(), z0 = p.getZ();
        boolean ground = p.isOnGround();
        if (Config.on("JumpCircle") && wasGround && !ground && p.getVelocity().y > 0)
            for (int i = 0; i < 40; i++) {
                double a = i * Math.PI / 20;
                ParticleBudget.add(mc.world, dust(.8f), false, false, x + Math.cos(a), y + .05, z0 + Math.sin(a), 0, 0, 0);
            }
        wasGround = ground;
        boolean third = !mc.options.getPerspective().isFirstPerson();
        if (Config.on("Trail") && third && p.getVelocity().horizontalLengthSquared() > .002)
            ParticleBudget.add(mc.world, dust(1.2f), false, false, x, y + .15, z0, 0, 0, 0);
        if (Config.on("Halo") && third && p.age % 4 == 0)
            for (int i = 0; i < 16; i++) {
                double a = i * Math.PI / 8;
                ParticleBudget.add(mc.world, dust(.5f), false, false, x + Math.cos(a) * .45, y + p.getHeight() + .3, z0 + Math.sin(a) * .45, 0, 0, 0);
            }
    }
}
