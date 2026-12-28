package glass;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import java.util.*;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

/** Per-module settings, descriptions, chat commands and hitboxes. */
public final class Plus {
    // Hitbox candidates are rescanned at 8 Hz; positions are interpolated every frame.
    private static final List<Entity> HITBOX_CANDIDATES = new ArrayList<>();
    private static net.minecraft.client.world.ClientWorld hitboxWorld;
    private static long nextHitboxScan;
    /** module -> options: key, label, values (the first value is the default) */
    private static final Map<String, String[][]> OPTS = new HashMap<>();
    private static final Map<String, String> INFO = new HashMap<>();

    private static void opt(String module, String... rows) {
        OPTS.put(module, Arrays.stream(rows).map(r -> r.split(",")).toArray(String[][]::new));
    }

    static {
        opt("SwingTune", "speed,Скорость %,100,150,60", "amount,Размах %,100,160,50");
        opt("Wings", "size,Размер %,100,140,70");
        opt("Footsteps", "style,Стиль,Частицы,Кольца,Крылья,Следы");
        opt("Aura", "radius,Радиус %,100,150,70", "count,Шариков,3,6,10", "speed,Скорость,2,4,1", "first,От 1-го лица,нет,да");
        opt("SwordTrail", "count,Густота,6,12,3", "radius,Радиус %,100,140,70");
        opt("TargetRing", "time,Секунд,3,6,10", "count,Точек,16,32,8");
        opt("Hitboxes", "who,Кого,все,игроки,мобы", "color,Цвет,белый,акцент,красный", "dist,Дальность,64,128,32", "walls,Через стены,да,нет");
        opt("Crosshair", "len,Длина,4,6,2", "gap,Зазор,3,5,1", "thick,Толщина,1,2,3");
        opt("Zoom", "fov,Приближение (FOV),30,40,50");
        opt("LowFire", "height,Опустить %,30,45,15");
        opt("HurtFlash", "power,Сила,14,22,7");
        opt("CombatFeed", "rows,Строки,5,7,3");
        for (String s : ("Crosshair=Свой прицел вместо обычного|HitParticles=Искры из цели при ударе|JumpCircle=Круг частиц при прыжке|Trail=След за тобой (F5)|Halo=Нимб над головой (F5)|AlwaysDay=Всегда светлое небо|Rainbow=Цвет мода переливается|"
                + "GlassButtons=Стеклянные кнопки в меню игры|MenuBlur=Мягкое затемнение за меню без шейдеров|Snow=Снег в главном меню|GlassChat=Цветной фон чата|Watermark=Плашка с ником, FPS и пингом|FPS=Кадры в секунду|Ping=Задержка до сервера|Coordinates=Твои координаты|"
                + "Direction=Куда ты смотришь|Speed=Скорость в блоках за секунду|Clock=Настоящее время|CPS=Клики в секунду|Keystrokes=Нажатые клавиши|ArmorHUD=Твоя броня сбоку|PotionHUD=Активные зелья|TargetHUD=Карточка цели под прицелом|GlassHotbar=Стеклянный хотбар|"
                + "InvText=Подпись в инвентаре|TabList=Свой список игроков|Zoom=Приближение на клавишу C|ToggleSprint=Бег без удержания клавиши|LowMemory=Режет дальность и FPS в фоне|Durability=Проценты прочности брони|Memory=Сколько занято памяти|Session=Время в игре|"
                + "Nether=Пересчёт координат в Незер|Death=Где ты умер|Totems=Сколько тотемов|AutoTotem=Сам кладёт тотем в левую руку|AutoPearl=Кидает перку по клавише G|NameTags=Таблички с бронёй и HP|HurtFlash=Красные края при уроне|LowFire=Огонь не закрывает обзор|"
                + "TargetRing=Кольцо вокруг того, кого ударил|LowShield=Щит опущен ниже|MyF3=Свой экран F3|FpsGraph=График FPS, CPU и TPS|Shadow=Тени под окнами|SwordTrail=Частицы по дуге при взмахе меча|ChinaHat=Конус над головой (F5)|"
                + "Aura=Шарики летают вокруг тебя. Обычно видны только в F5|Hearts=Сердечки при ударе|LandWave=Волна при приземлении|LowHpSmoke=Дым при малом HP (F5)|Vignette=Тёмные края экрана|Cinema=Чёрные полосы как в кино|DeathPoint=Счётчик и место смерти|BreakRemind=Напомнит отдохнуть через час|"
                + "BgLimit=15 FPS, когда окно свёрнуто|HideFar=Не рисует дальний мусор|ArrayList=Список включённого справа|Hitboxes=Рамки вокруг игроков и мобов|WarmFilter=Тёплый оттенок экрана|Sakura=Падающие лепестки|Fireflies=Огоньки ночью|CritStars=Звёзды при ударе|Footsteps=След при ходьбе: частицы, кольца, 3D-крылья или следы|ElytraTrail=След на элитрах|"
                + "ArmorWarn=Предупредит о сломанной броне|LowHpWarn=Предупредит о малом HP|CombatFeed=Лента последних попаданий, убийств и полученного урона|Fullbright=Максимальная стандартная яркость; прежняя яркость восстанавливается после выключения").split("\\|")) {
            String[] a = s.split("=", 2);
            INFO.put(a[0], a[1]);
        }
    }


    static {
        INFO.put("SkyFireflies", "Небесные светлячки летают перед игроком даже днём; плотность настраивается в Admin Addon.");
        INFO.put("SkyBirds", "Декоративные силуэты птиц пролетают стаями по открытому небу; видны только на этом клиенте.");
        INFO.put("SkyFireflies", "Небесные светлячки летают перед игроком даже днём; плотность настраивается в дополнительном меню.");
        INFO.put("SkyBirds", "Декоративные силуэты птиц пролетают стаями по открытому небу; видны только на этом клиенте.");
        INFO.put("AutoBuff", "Активация предмета в основной руке по клавише B с задержкой в 3 игровых тика.");
        INFO.put("MiniPet", "Маленькая летающая копия игрока с его скином и голубым свечением.");
        INFO.put("GalaxyTrail", "Космический след из фиолетовых портальных частиц и редких звёздных вспышек позади игрока.");
        INFO.put("AutoBuff", "Активация предмета в основной руке по клавише B с задержкой в 3 игровых тика.");
        INFO.put("CrystalTrail", "Холодный голубой след из снежинок и светящихся кристальных искр позади игрока.");
        INFO.put("FrameTime", "Время одного кадра в миллисекундах; помогает замечать микрофризы и скачки времени кадра.");\n        INFO.put("MiniMap", "Карта местности сверху: цвета поверхности, направление взгляда, координаты и игроки рядом. Обновляет кэш раз в 10 тиков или при повороте/перемещении.");
        INFO.put("NewYearCountdown", "Показывает обратный отсчёт до ближайшего 1 января; обновляется раз в секунду.");
        INFO.put("GiftSparkles", "Редкие светящиеся искры вокруг игрока; эффект ограничен общим бюджетом частиц.");
        INFO.put("HolidaySnow", "Небольшое количество снежинок вокруг игрока независимо от погоды; работает через лимит частиц.");
        INFO.put("WorldMood", "Меняет акцентный цвет меню и HUD по игровому времени и дождю; не меняет сам мир.");
        INFO.put("Butterflies", "Две светящиеся бабочки из бирюзовых, розовых и фиолетовых частиц плавно летают по траектории восьмёрки.");
        INFO.put("SkyWireCubes", "Три лёгких проволочных куба медленно вращаются и парят высоко в небе.");
        INFO.put("VolumetricSunrays", "Редкие световые частицы в небе имитируют солнечные лучи.");
        INFO.put("WaterCaustics", "Мерцающие световые точки под водой.");
        INFO.put("GlassRefraction", "Лёгкие голубые блики вокруг игрока как декоративная имитация преломления.");
        INFO.put("HeatDistortion", "Тёплые искры возле лавы.");
        INFO.put("DynamicClouds", "Движущиеся облачные частицы над открытым небом.");
        INFO.put("CloudShadows", "Редкие мягкие пылинки, имитирующие тень облаков.");
        INFO.put("LightShafts", "Светящиеся пылинки в тёмных местах.");
        INFO.put("WetSurface", "Капли и блики во время дождя.");
        INFO.put("SnowAccumulationFx", "Снежинки возле игрока во время снегопада.");
        INFO.put("LightningFlash", "Электрические вспышки во время грозы.");
        INFO.put("CrystalReflections", "Мерцающие кристальные частицы.");
        INFO.put("PortalDistortion", "Портальные частицы в измерении Края.");
        INFO.put("WaterfallMist", "Лёгкая дымка рядом с водой.");
        INFO.put("FloatingDustRays", "Золотистые пылинки в открытом небе.");
        INFO.put("LavaFlowGlow", "Огненные частицы возле лавы.");
        INFO.put("BiomeAtmosphere", "Небольшие атмосферные частицы вокруг игрока.");
        INFO.put("DepthFog", "Редкая дымка вдали над открытым небом.");
        INFO.put("GlassShards", "Парящие голубые стеклянные частицы.");
        INFO.put("EnergyWings", "Две светящиеся частицы-крыла за игроком.");
        INFO.put("ShadowSilhouette", "Мягкий декоративный контурный блик за игроком.");
        INFO.put("AmbientOcclusionFx", "Лёгкая дымка у земли.");
        INFO.put("RainbowRefraction", "Переливающиеся радужные частицы.");
        INFO.put("WindDirectionFx", "Частицы движутся в одном направлении.");
        INFO.put("DimensionalRift", "Портальные частицы движутся по орбите.");
        INFO.put("CinematicFocus", "Редкие световые акценты вокруг игрока.");
        INFO.put("Offhand", "Показывает реальный предмет в левой руке и обновляет его без задержки");
        INFO.put("Aurora", "Северное сияние над игроком — работает при открытом небе днём и ночью");
        INFO.put("Constellations", "Созвездия из светящихся точек над открытым небом");
        INFO.put("MeteorShower", "Редкие метеоры с коротким светящимся хвостом");
        INFO.put("Starfield", "Дополнительные светящиеся точки над открытым небом");
        INFO.put("MoonHalo", "Кольцевой ореол высоко над игроком");
        INFO.put("Nebula", "Портальные облака перед игроком на открытом небе");
        INFO.put("SkySparks", "Мелкие электрические искры в небе");
        INFO.put("SkyComet", "Длинная светящаяся комета через небо");
        INFO.put("Eclipse", "Светящиеся точки в кольце затмения");
        INFO.put("FireflyOrbit", "Светлячки кружат вокруг игрока ночью");
        INFO.put("FrostMist", "Лёгкая морозная дымка вокруг игрока");
        INFO.put("CaveMotes", "Светящиеся пылинки в пещерах");
        INFO.put("WaterSparkles", "Мерцающие пузырьки и блики под водой");
        INFO.put("EmberField", "Искры и угольки в Нижнем мире");
        INFO.put("CherryVortex", "Спираль падающих лепестков вокруг игрока");
        INFO.put("LeafDrift", "Редкие листья дрейфуют в воздухе");
        INFO.put("RainGlow", "Светящиеся частицы во время дождя");
        INFO.put("RuneOrbit", "Светящиеся руны вращаются вокруг игрока");
        INFO.put("SpiritOrbit", "Духовные огоньки движутся по орбите");
        INFO.put("PulseAura", "Пульсирующее кольцо энергии вокруг игрока");
        INFO.put("SprintBurst", "Световые всплески позади при быстром беге");
        INFO.put("JumpBurst", "Кольцо частиц при отрыве от земли");
        INFO.put("LandingBurst", "Объёмная вспышка при приземлении");
        INFO.put("FootstepGlow", "Небольшие световые частицы под ногами");
        INFO.put("TotemSoul", "Череп с зелёной энергией при срабатывании выбранного тотема");
    }

    static String info(String module) { return INFO.getOrDefault(module, ""); }

    static {
        for (String s : "Nearby=Головы и ники игроков в 100 блоках|Welcome=Приветствие при заходе|AutoClean=Чистит память, когда это незаметно|Date=Сегодняшняя дата|Weekday=День недели|Angles=Углы поворота камеры|Compass=Сторона света|GameMode=Твой режим игры|Online=Сколько игроков онлайн|Entities=Существа в 32 блоках|Hostiles=Враждебные мобы в 32 блоках|Height=Блоков воздуха под тобой|Gold=Золотые слитки в инвентаре|Blocks=Все блоки в инвентаре|FoodCount=Вся еда в инвентаре|XpPercent=Прогресс до уровня|Health=HP и поглощение|Fall=Высота твоего падения|Weather=Погода в мире|Moon=Фаза луны|LookBlock=Название блока в прицеле|LookDist=Расстояние до блока|Offhand=Что в левой руке|PearlCd=Перка перезаряжается|Vertical=Скорость вверх и вниз|TopSpeed=Твой рекорд скорости|SunTimer=Сколько до ночи или утра|Biome=Биом вокруг|Light=Уровень света|Chunk=Номер чанка|DayCount=Номер игрового дня|WorldTime=Игровое время|ArmorPoints=Очки брони|Food=Голод и насыщение|Level=Уровень опыта|Arrows=Стрелы в инвентаре|Gapples=Гэпплы в инвентаре|Pearls=Перки в инвентаре|FreeSlots=Свободные слоты|HeldDur=Прочность предмета в руке|Server=Адрес сервера|Air=Запас воздуха|Stopwatch=Время с запуска игры|Distance=Пройденные метры|Jumps=Счётчик прыжков|InHand=Сколько таких предметов у тебя".split("\\|")) {
            String[] a = s.split("=", 2);
            INFO.put(a[0], a[1]);
        }
    }

    static { for (String s : "SwingTune=Скорость и размах удара|HideHand=Убирает пустую руку|ArrowTrail=Частицы за стрелой|PearlTrail=Частицы за перкой|TridentTrail=Частицы за трезубцем|EatFx=Сердечки во время еды|LevelFx=Вспышка при уровне|BreakSparks=Искры при ломании|DamageNumbers=Сколько HP сняла цель|ShootingStars=Звёзды ночью|CaveDust=Пыль, где не видно неба|Bubbles=Пузыри под водой|Leaves=Падающие листья|Wings=Крылья из частиц (F5)|Tail=Хвост из частиц (F5)|Ears=Ушки из частиц (F5)|Companion=Огонёк летает рядом (F5)|CineFilter=Тёплые края кадра|MenuFps=60 FPS, пока открыто меню|DeathArrow=Направление и дистанция|SneakToggle=Приседание включено постоянно|HideNick=Для стрима: ник в шапке скрыт|DeathPhrase=Шутка при смерти|Tree=Новогодняя ёлка".split("\\|")) { String[] a = s.split("=", 2); INFO.put(a[0], a[1]); } }

    public static String val(String module, String key) {
        String[][] options = OPTS.get(module);
        if (options == null || key == null) return "0";
        for (String[] r : options) {
            if (r.length < 3 || !r[0].equals(key)) continue;
            int choices = r.length - 2;
            int selected = Math.floorMod(Config.OPT.getOrDefault(module + "." + key, 0), choices);
            return r[2 + selected];
        }
        return "0";
    }

    public static int num(String module, String key) {
        try { return Integer.parseInt(val(module, key)); }
        catch (NumberFormatException ignored) { return 0; }
    }

    static void clearRenderCaches() {
        HITBOX_CANDIDATES.clear();
        hitboxWorld = null;
        nextHitboxScan = 0;
    }

    static void init() {
        ClientCommandRegistrationCallback.EVENT.register((d, access) -> {
            d.register(literal("kfg")
                    .then(argument("n", IntegerArgumentType.integer(1, 3)).executes(c -> load(IntegerArgumentType.getInteger(c, "n"))))
                    .then(literal("save").then(argument("n", IntegerArgumentType.integer(1, 3)).executes(c -> {
                        int n = IntegerArgumentType.getInteger(c, "n");
                        Config.save(Config.slot(n));
                        Hud.toast("КФГ " + n + " сохранён");
                        return 1;
                    }))));
        });
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(Plus::boxes);
    }

    static int setPerformance(boolean enabled) {
        Config.performanceMode = enabled;
        Config.save();
        Hud.toast(Config.t("FPS-профиль: ", "Performance profile: ")
                + (enabled ? Config.t("ВКЛ", "ON") : Config.t("ВЫКЛ", "OFF")));
        return 1;
    }

    static int status() {
        var mc = MinecraftClient.getInstance();
        if (mc.player == null) return 1;
        String line = "FPS " + mc.getCurrentFps()
                + " | frame " + String.format(Locale.ROOT, "%.2f ms", Hud.frameTimeMs())
                + " | peak " + String.format(Locale.ROOT, "%.2f ms", Hud.peakFrameTimeMs())
                + " | cap " + mc.options.getMaxFps().getValue()
                + " | Optimization " + (Config.performanceMode ? "ON" : "OFF")
                + " | RD " + mc.options.getViewDistance().getValue()
                + " | SD " + mc.options.getSimulationDistance().getValue()
                + " | VSync " + (mc.options.getEnableVsync().getValue() ? "ON" : "OFF");
        mc.player.sendMessage(Text.literal("[Nova] " + line), false);
        return 1;
    }

    private static int load(int n) {
        boolean found = java.nio.file.Files.exists(Config.slot(n));
        if (found) Config.load(Config.slot(n));
        Hud.toast("КФГ " + n + (found ? " загружен" : " пустой"));
        return 1;
    }

    static void toggle() {
        Config.off = !Config.off;
        Config.save();
        var p = MinecraftClient.getInstance().player;
        if (p != null) p.sendMessage(Text.literal(Config.off ? "Nova выключен, обычный Minecraft" : "Nova включён"), true);
    }

    private static void boxes(WorldRenderContext ctx) {
        var mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        skyWireCubes(mc);
        if (!Config.on("Hitboxes")) return;
        String who = val("Hitboxes", "who"), color = val("Hitboxes", "color");
        int argb = color.equals("белый") ? 0xFFFFFFFF : color.equals("красный") ? 0xFFFF4040 : Config.accent();
        double max = num("Hitboxes", "dist");
        boolean walls = val("Hitboxes", "walls").equals("да");
        var cam = mc.gameRenderer.getCamera().getCameraPos();
        long now = System.currentTimeMillis();
        if (hitboxWorld != mc.world || now >= nextHitboxScan) {
            hitboxWorld = mc.world;
            nextHitboxScan = now + 120;
            HITBOX_CANDIDATES.clear();
            for (Entity e : mc.world.getEntities()) {
                if (e != mc.player && (e instanceof PlayerEntity || e instanceof MobEntity || e instanceof PassiveEntity))
                    HITBOX_CANDIDATES.add(e);
            }
        }
        float td = mc.getRenderTickCounter().getTickProgress(false);
        for (Entity e : HITBOX_CANDIDATES) {
            boolean player = e instanceof PlayerEntity;
            if (e.isRemoved() || e.isSpectator() || e.squaredDistanceTo(cam) > max * max) continue;
            if (who.equals("игроки") && !player || who.equals("мобы") && player) continue;
            var box = e.getBoundingBox().offset(e.getLerpedPos(td).subtract(e.getEntityPos()));
            if (player) {
                drawPlayerContour(box, argb, walls, (float) Math.min(1.0, Math.max(.45, 64.0 / Math.max(1.0, Math.sqrt(e.squaredDistanceTo(cam))))));
            } else {
                var gizmo = GizmoDrawing.box(box, DrawStyle.stroked(argb));
                if (walls) gizmo.ignoreOcclusion();
            }
        }
    }

    private static void drawPlayerContour(net.minecraft.util.math.Box box, int color, boolean throughWalls, float scale) {
        double cx = (box.minX + box.maxX) * .5;
        double cz = (box.minZ + box.maxZ) * .5;
        double halfWidth = Math.max(.25, (box.maxX - box.minX) * .5 + .025);
        double bottom = box.minY + .025;
        double top = box.maxY - .025;
        double middle = bottom + (top - bottom) * .54;
        // A rounded, body-shaped contour: two soft elliptical rings and curved side rails.
        drawContourPass(cx, cz, halfWidth, bottom, middle, top, color & 0x00FFFFFF | 0x50000000, 4.2f * scale, throughWalls);
        drawContourPass(cx, cz, halfWidth, bottom, middle, top, color | 0xFF000000, 1.65f * scale, throughWalls);
    }

    private static void drawContourPass(double cx, double cz, double radius, double bottom, double middle,
                                        double top, int color, float width, boolean throughWalls) {
        int segments = 12;
        double[] levels = {bottom, middle, top};
        for (double level : levels) {
            double r = level == middle ? radius * .94 : radius * (level == top ? .78 : 1.0);
            for (int i = 0; i < segments; i++) {
                double a = Math.PI * 2.0 * i / segments;
                double b = Math.PI * 2.0 * (i + 1) / segments;
                drawContourLine(new Vec3d(cx + Math.cos(a) * r, level, cz + Math.sin(a) * r),
                        new Vec3d(cx + Math.cos(b) * r, level, cz + Math.sin(b) * r), color, width, throughWalls);
            }
        }
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * 2.0 * i / 8.0;
            double x = Math.cos(a), z = Math.sin(a);
            drawContourLine(new Vec3d(cx + x * radius, bottom, cz + z * radius),
                    new Vec3d(cx + x * radius * .94, middle, cz + z * radius * .94), color, width, throughWalls);
            drawContourLine(new Vec3d(cx + x * radius * .94, middle, cz + z * radius * .94),
                    new Vec3d(cx + x * radius * .78, top, cz + z * radius * .78), color, width, throughWalls);
        }
    }

    private static void drawContourLine(Vec3d start, Vec3d end, int color, float width, boolean throughWalls) {
        var line = GizmoDrawing.line(start, end, color, width);
        if (throughWalls) line.ignoreOcclusion();
    }

    private static void skyWireCubes(MinecraftClient mc) {
        if (!Config.on("SkyWireCubes") || mc.player == null || mc.world == null
                || !mc.world.isSkyVisible(mc.player.getBlockPos())) return;
        var p = mc.player;
        double time = System.currentTimeMillis() * .00022;
        for (int cube = 0; cube < 3; cube++) {
            double radius = 5.5 + cube * 2.4;
            double angle = time * (cube % 2 == 0 ? 1 : -0.72) + cube * 2.1;
            double cx = p.getX() + Math.cos(angle) * radius;
            double cz = p.getZ() + Math.sin(angle) * radius;
            double cy = p.getY() + 10.0 + cube * 2.1 + Math.sin(time * 1.4 + cube) * .7;
            double size = .75 + cube * .12;
            double rot = time * (cube + 1) * .45;
            Vec3d[] corners = new Vec3d[8];
            for (int i = 0; i < 8; i++) {
                double lx = ((i & 1) == 0 ? -size : size);
                double ly = ((i & 2) == 0 ? -size : size);
                double lz = ((i & 4) == 0 ? -size : size);
                double rx = lx * Math.cos(rot) - lz * Math.sin(rot);
                double rz = lx * Math.sin(rot) + lz * Math.cos(rot);
                corners[i] = new Vec3d(cx + rx, cy + ly, cz + rz);
            }
            int color = cube == 0 ? 0xB060DFFF : cube == 1 ? 0xA0C58BFF : 0xA0FF9BCB;
            for (int i = 0; i < 8; i++) for (int bit = 0; bit < 3; bit++) {
                int other = i ^ (1 << bit);
                if (i < other) {
                    var glow = GizmoDrawing.line(corners[i], corners[other], color & 0x00FFFFFF | 0x35000000, 4.0f);
                    glow.ignoreOcclusion();
                    var core = GizmoDrawing.line(corners[i], corners[other], color, 1.15f);
                    core.ignoreOcclusion();
                }
            }
        }
    }

    public static final class Settings extends Screen {
        private final Screen back;
        private final String module, name;
        Settings(Screen back, String module, String name) {
            super(Text.literal(name));
            this.back = back;
            this.module = module;
            this.name = name;
        }
        private void row(int y, java.util.function.Supplier<String> label, Runnable click) {
            addDrawableChild(ButtonWidget.builder(Text.literal(label.get()), b -> { click.run(); b.setMessage(Text.literal(label.get())); })
                    .dimensions(width / 2 - 100, y, 200, 20).build());
        }
        @Override protected void init() {
            row(70, () -> Config.MODS.getOrDefault(module, false) ? "Включено" : "Выключено",
                    () -> Config.MODS.put(module, !Config.MODS.getOrDefault(module, false)));
            int y = 94;
            for (String[] r : OPTS.getOrDefault(module, new String[0][])) {
                row(y, () -> r[1] + ": " + val(module, r[0]), () -> Config.OPT.merge(module + "." + r[0], 1, Integer::sum));
                y += 24;
            }
            row(y, () -> "Размер плашки: " + Math.round(Config.SCALE.getOrDefault(module, 1f) * 100) + "%", () -> {
                float k = Config.SCALE.getOrDefault(module, 1f) + .25f;
                Config.SCALE.put(module, k > 1.75f ? .75f : k);
            });
            row(y + 30, () -> "Назад", this::close);
        }
        @Override public void render(DrawContext c, int mx, int my, float d) {
            super.render(c, mx, my, d);
            c.drawCenteredTextWithShadow(textRenderer, name, width / 2, 30, Config.accent());
            c.drawCenteredTextWithShadow(textRenderer, INFO.getOrDefault(module, ""), width / 2, 48, -1);
        }
        @Override public void close() { client.setScreen(back); }
        @Override public void removed() { Config.save(); }
    }
}
