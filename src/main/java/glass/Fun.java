package glass;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import java.io.File;
import java.util.*;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public final class Fun {
    public static final File SOUNDS = FabricLoader.getInstance().getGameDir().resolve("novaglass_sounds").toFile();
    public static final String[] SWINGS = {"Обычный", "Рубка", "Разрез", "Тычок", "Волчок", "Как в 1.7", "Взмах"};

    public static void init() {
        SOUNDS.mkdirs();
        ScreenEvents.AFTER_INIT.register((mc, screen, w, h) -> {
            if (screen instanceof TitleScreen || screen instanceof SelectWorldScreen || screen instanceof MultiplayerScreen)
                ScreenEvents.afterRender(screen).register((s, c, mx, my, d) -> snow(c, s.width, s.height));
        });
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient() && player.getMainHandStack().isIn(ItemTags.SWORDS)) play();
            return ActionResult.PASS;
        });
    }

    public static void snow(DrawContext c, int w, int h) {
        if (!Config.on("Snow")) return;
        double t = System.currentTimeMillis() % 1_000_000 / 1000.0;
        for (int i = 0; i < 140; i++) {
            int x = Math.floorMod((int) (i * 137 + Math.sin(t + i) * 8), Math.max(1, w));
            int y = (int) ((i * 71 + t * (14 + i % 5 * 7)) % (h + 4));
            int size = i % 7 == 0 ? 2 : 1;
            c.fill(x, y, x + size, y + size, 0xC0FFFFFF);
        }
    }

    public static List<String> sounds() {
        List<String> list = new ArrayList<>(List.of("Выкл", "Колокол", "Наковальня", "Опыт"));
        String[] files = SOUNDS.list((dir, name) -> name.toLowerCase().endsWith(".wav"));
        if (files != null) { Arrays.sort(files); list.addAll(Arrays.asList(files)); }
        return list;
    }

    public static void nextSound() {
        List<String> list = sounds();
        Config.sound = list.get((list.indexOf(Config.sound) + 1) % list.size());
        play();
    }

    // One bounded daemon worker avoids creating a new audio thread on every custom-sound hit.
    private static final ThreadPoolExecutor SOUND_WORKER = new ThreadPoolExecutor(
            1, 1, 0L, TimeUnit.MILLISECONDS, new ArrayBlockingQueue<>(2),
            task -> { Thread t = new Thread(task, "NovaGlass-Sound"); t.setDaemon(true); return t; },
            new ThreadPoolExecutor.DiscardOldestPolicy());

    private static long played;

    public static void play() {
        if (System.currentTimeMillis() - played < 150) return;
        played = System.currentTimeMillis();
        var p = MinecraftClient.getInstance().player;
        switch (Config.sound) {
            case "Выкл" -> { }
            case "Колокол" -> { if (p != null) p.playSound(SoundEvents.BLOCK_BELL_USE, .7f, 1.4f); }
            case "Наковальня" -> { if (p != null) p.playSound(SoundEvents.BLOCK_ANVIL_LAND, .4f, 1.6f); }
            case "Опыт" -> { if (p != null) p.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, .8f, 1f); }
            default -> SOUND_WORKER.execute(() -> {
                Clip clip = null;
                try {
                    File root = SOUNDS.getCanonicalFile();
                    File file = new File(SOUNDS, Config.sound).getCanonicalFile();
                    if (!file.toPath().startsWith(root.toPath()) || !file.isFile()
                            || !file.getName().toLowerCase(Locale.ROOT).endsWith(".wav")) return;
                    clip = AudioSystem.getClip();
                    Clip active = clip;
                    active.addLineListener(e -> {
                        if (e.getType() == LineEvent.Type.STOP || e.getType() == LineEvent.Type.CLOSE) active.close();
                    });
                    try (var stream = AudioSystem.getAudioInputStream(file)) {
                        active.open(stream);
                    }
                    active.start();
                } catch (Exception ignored) {
                    if (clip != null) clip.close();
                }
            });
        }
    }
}
