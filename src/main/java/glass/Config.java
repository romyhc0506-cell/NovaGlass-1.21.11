package glass;

import net.fabricmc.loader.api.FabricLoader;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public final class Config {
    public static final Map<String, Boolean> MODS = new LinkedHashMap<>();
    public static int color = 0, alpha = 110;
    public static int totem = 1, blade = 0;
    public static boolean applied = false, off = false;
    // Enabled by default for a lighter out-of-the-box HUD. Can be toggled in-menu or with /nova perf.
    public static boolean performanceMode = true;
    // Legacy compatibility setting: optimization profile must never suppress configured features.
    public static final Map<String, Integer> OPT = new HashMap<>();
    public static int sword = 0, size = 0, swordColor = 0, sky = 0, dust = 0, time = 0;
    public static String hex = "FFFFFF";
    public static final float[][] SWORD = {{0, 0, 0}, {0, -.18f, 0}, {-.2f, 0, 0}, {.2f, 0, 0}, {0, 0, -.3f}};
    public static final String[] SWORD_NAMES = {"обычный", "ниже", "к центру", "вбок", "дальше"};
    public static final String[] PICK_NAMES = {"обычный", "красный", "зелёный", "синий", "розовый", "жёлтый", "радуга"};
    private static final int[] PICK = {-1, 0xFFFF4040, 0xFF40FF70, 0xFF4080FF, 0xFFFF60C0, 0xFFFFD040};
    public static int pick(int i) {
        int index = Math.floorMod(i, PICK.length + 1);
        return index == 6 ? 0xFF000000 | java.awt.Color.HSBtoRGB(System.currentTimeMillis() % 4000 / 4000f, .7f, 1f) : PICK[index];
    }
    public static void setHex(String s) {
        hex = s;
        if (s.matches("[0-9a-fA-F]{6}")) COLORS[5] = Integer.parseInt(s, 16);
    }
    public static Path slot(int n) { return FILE.resolveSibling("glassvisuals-cfg" + n + ".properties"); }
    public static final int[] COLORS = {0x7C5CFF, 0x55CCFF, 0xFF6090, 0x60FFA0, 0xFFB040, 0xFFFFFF};
    public static int lang = 1, swing = 1;
    public static String sound = "Выкл";
    public static String invText = "Nova Glass";
    public static final String[] cmds = {"/spawn", "", "", "", ""};
    public static final int[] keys = new int[5];
    public static final Map<String, int[]> POS = new LinkedHashMap<>();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("glassvisuals.properties");

    static {
        for (String s : new String[]{"Watermark", "FPS", "Ping", "Coordinates", "Direction", "Speed",
                "Clock", "Keystrokes", "CPS", "ArmorHUD", "PotionHUD", "TargetHUD", "GlassHotbar", "Crosshair",
                "Zoom", "ToggleSprint", "HitParticles", "JumpCircle", "Trail", "Halo", "AlwaysDay", "Rainbow", "GlassButtons", "MenuBlur", "InvText", "LowMemory", "TabList", "Snow", "GlassChat", "Durability", "Memory", "Session", "Nether", "Death", "Totems", "Hitboxes", "SwingTune", "HideHand", "ArrowTrail", "PearlTrail", "TridentTrail", "EatFx", "LevelFx", "BreakSparks", "DamageNumbers", "ShootingStars", "CaveDust", "Bubbles", "Leaves", "Wings", "Tail", "Ears", "Companion", "CineFilter", "MenuFps", "DeathArrow", "SneakToggle", "HideNick", "DeathPhrase", "Tree", "Nearby", "Welcome", "AutoClean", "Date", "Weekday", "Angles", "Compass", "GameMode", "Online", "Entities", "Hostiles", "Height", "Gold", "Blocks", "FoodCount", "XpPercent", "Health", "Fall", "Weather", "Moon", "LookBlock", "LookDist", "Offhand", "PearlCd", "Vertical", "TopSpeed", "SunTimer", "AutoTotem", "AutoPearl", "NameTags", "HurtFlash", "LowFire", "TargetRing", "LowShield", "MyF3", "FpsGraph", "Shadow", "SwordTrail", "ChinaHat", "Aura", "Hearts", "LandWave", "LowHpSmoke", "Vignette", "Cinema", "DeathPoint", "BreakRemind", "BgLimit", "HideFar", "ArrayList", "Biome", "Light", "Chunk", "DayCount", "WorldTime", "ArmorPoints", "Food", "Level", "Arrows", "Gapples", "Pearls", "FreeSlots", "HeldDur", "Server", "Air", "Stopwatch", "Distance", "Jumps", "InHand", "WarmFilter", "Sakura", "Fireflies", "CritStars", "Footsteps", "ElytraTrail", "ArmorWarn", "LowHpWarn", "CombatFeed"})
            MODS.put(s, !(s.equals("Trail") || s.equals("AlwaysDay") || s.equals("Rainbow") || s.equals("LowMemory") || s.equals("ToggleSprint") || s.equals("MenuBlur")));
        for (String s : "SwingTune HideHand ArrowTrail PearlTrail TridentTrail EatFx LevelFx BreakSparks DamageNumbers ShootingStars CaveDust Bubbles Leaves Wings Tail Ears Companion CineFilter MenuFps DeathArrow SneakToggle HideNick DeathPhrase Tree Date Weekday Angles Compass GameMode Online Entities Hostiles Height Gold Blocks FoodCount XpPercent Health Fall Weather Moon LookBlock LookDist Offhand PearlCd Vertical TopSpeed SunTimer Hitboxes LowShield FpsGraph SwordTrail ChinaHat Aura Hearts LandWave LowHpSmoke Vignette Cinema DeathPoint BreakRemind HideFar ArrayList Biome Light Chunk DayCount WorldTime ArmorPoints Food Level Arrows Gapples Pearls FreeSlots HeldDur Server Air Stopwatch Distance Jumps InHand WarmFilter Sakura Fireflies CritStars Footsteps ElytraTrail ArmorWarn LowHpWarn CombatFeed".split(" ")) MODS.put(s, false);
    }

    private static final int[] BG = {0x111118, 0x0C1A26, 0x1E0E16, 0x0C1C14, 0x1E160A, 0x121212};
    public static int bg() { return BG[Math.floorMod(color, BG.length)]; }
    public static final Map<String, Float> SCALE = new HashMap<>();
    // Visual-only offsets for ordinary (non-combat) held items: main hand and offhand.
    public static final float[][] HELD_ITEM_POS = new float[2][3];
    public static final float[] HELD_ITEM_SCALE = {1.0f, 1.0f};

    public static String t(String ru, String en) { return lang == 2 ? en : ru; }

    public static int clampX(int v, int size, int max) { return Math.max(0, Math.min(v, max - size)); }

    public static boolean configured(String name) { return MODS.getOrDefault(name, false); }

    public static boolean on(String name) {
        return !off && configured(name);
    }

    public static int accent() {
        if (on("Rainbow")) return 0xFF000000 | java.awt.Color.HSBtoRGB(System.currentTimeMillis() % 4000 / 4000f, .6f, 1f);
        return 0xFF000000 | COLORS[Math.floorMod(color, COLORS.length)];
    }

    public static void load() { load(FILE); }

    public static void load(Path file) {
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(file)) {
            p.load(r);
            for (String k : MODS.keySet()) if (p.containsKey(k)) MODS.put(k, Boolean.parseBoolean(p.getProperty(k)));
            color = Math.floorMod(num(p, "color", 0), COLORS.length);
            alpha = Math.max(30, Math.min(145, num(p, "alpha", 110)));
            lang = Math.floorMod(num(p, "lang", 1), 3);
            swing = Math.floorMod(num(p, "swing", 1), 7);
            sound = p.getProperty("sound", sound);
            invText = p.getProperty("invText", invText);
            sword = Math.floorMod(num(p, "sword", 0), 5);
            size = Math.floorMod(num(p, "size", 0), 3);
            swordColor = Math.floorMod(num(p, "swordColor", 0), 7);
            sky = Math.floorMod(num(p, "sky", 0), 7);
            dust = Math.floorMod(num(p, "dust", 0), 7);
            time = Math.floorMod(num(p, "time", 0), 3);
            setHex(p.getProperty("hex", "FFFFFF"));
            totem = Math.floorMod(num(p, "totem", 1), 4);
            blade = Math.floorMod(num(p, "blade", 0), 4);
            POS.clear();
            SCALE.clear();
            OPT.clear();
            for (String k : p.stringPropertyNames()) if (k.startsWith("opt.")) OPT.put(k.substring(4), num(p, k, 0));
            for (int i = 0; i < 5; i++) {
                cmds[i] = p.getProperty("cmd" + i, cmds[i]);
                keys[i] = num(p, "key" + i, 0);
            }
            for (String k : p.stringPropertyNames()) if (k.startsWith("pos.")) {
                String[] a = p.getProperty(k).split(",");
                try { POS.put(k.substring(4), new int[]{Integer.parseInt(a[0].trim()), Integer.parseInt(a[1].trim())}); }
                catch (NumberFormatException | ArrayIndexOutOfBoundsException ignored) { }
            }
            for (String k : p.stringPropertyNames()) if (k.startsWith("size.")) {
                try {
                    float scale = Float.parseFloat(p.getProperty(k));
                    if (Float.isFinite(scale)) SCALE.put(k.substring(5), Math.max(.5f, Math.min(2.0f, scale)));
                } catch (NumberFormatException ignored) { }
            }
            for (int i = 0; i < HELD_ITEM_POS.length; i++) {
                HELD_ITEM_POS[i][0] = boundedFloat(p, "heldItem." + i + ".x", 0.0f, -1.0f, 1.0f);
                HELD_ITEM_POS[i][1] = boundedFloat(p, "heldItem." + i + ".y", 0.0f, -1.0f, 1.0f);
                HELD_ITEM_POS[i][2] = boundedFloat(p, "heldItem." + i + ".z", 0.0f, -0.6f, 0.6f);
                HELD_ITEM_SCALE[i] = boundedFloat(p, "heldItem." + i + ".scale", 1.0f, 0.65f, 1.4f);
            }
            applied = Boolean.parseBoolean(p.getProperty("applied2", "false"));
            performanceMode = Boolean.parseBoolean(p.getProperty("performanceMode", "true"));
            off = Boolean.parseBoolean(p.getProperty("modOff", "false"));
        } catch (IOException | IllegalArgumentException ignored) { }
    }

    private static float boundedFloat(Properties p, String key, float fallback, float min, float max) {
        try {
            float value = Float.parseFloat(p.getProperty(key, Float.toString(fallback)).trim());
            return Float.isFinite(value) ? Math.max(min, Math.min(max, value)) : fallback;
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static int num(Properties p, String key, int fallback) {
        try { return Integer.parseInt(p.getProperty(key, "" + fallback).trim()); }
        catch (NumberFormatException e) { return fallback; }
    }

    public static void save() { save(FILE); }

    public static void save(Path file) {
        Properties p = new Properties();
        MODS.forEach((k, v) -> p.setProperty(k, v.toString()));
        p.setProperty("sword", "" + sword);
        p.setProperty("size", "" + size);
        p.setProperty("swordColor", "" + swordColor);
        p.setProperty("sky", "" + sky);
        p.setProperty("dust", "" + dust);
        p.setProperty("time", "" + time);
        p.setProperty("hex", hex);
        p.setProperty("totem", "" + totem);
        p.setProperty("blade", "" + blade);
        OPT.forEach((k, v) -> p.setProperty("opt." + k, "" + v));
        p.setProperty("lang", "" + lang);
        p.setProperty("swing", "" + swing);
        p.setProperty("sound", sound);
        p.setProperty("invText", invText);
        for (int i = 0; i < 5; i++) { p.setProperty("cmd" + i, cmds[i]); p.setProperty("key" + i, "" + keys[i]); }
        POS.forEach((k, v) -> p.setProperty("pos." + k, v[0] + "," + v[1]));
        SCALE.forEach((k, v) -> p.setProperty("size." + k, "" + v));
        for (int i = 0; i < HELD_ITEM_POS.length; i++) {
            p.setProperty("heldItem." + i + ".x", Float.toString(HELD_ITEM_POS[i][0]));
            p.setProperty("heldItem." + i + ".y", Float.toString(HELD_ITEM_POS[i][1]));
            p.setProperty("heldItem." + i + ".z", Float.toString(HELD_ITEM_POS[i][2]));
            p.setProperty("heldItem." + i + ".scale", Float.toString(HELD_ITEM_SCALE[i]));
        }
        p.setProperty("color", "" + color);
        p.setProperty("applied2", "" + applied);
        p.setProperty("performanceMode", "" + performanceMode);
        p.setProperty("modOff", "" + off);
        p.setProperty("alpha", "" + alpha);
        Path tmp = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            try (Writer w = Files.newBufferedWriter(tmp)) { p.store(w, "Glass Visuals"); }
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ignored) { }
    }
}
