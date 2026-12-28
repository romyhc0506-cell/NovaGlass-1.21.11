package glass;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.*;

public class Menu extends Screen {
    private static final String[][] TABS = {
        {"Crosshair", "HitParticles", "JumpCircle", "Trail", "Halo", "AlwaysDay", "Rainbow", "Fullbright", "GlassButtons", "MenuBlur", "Snow", "GlassChat", "Vignette", "Cinema", "WarmFilter", "CineFilter"},
        {"Watermark", "FPS", "FrameTime", "Ping", "Coordinates", "Direction", "Speed", "Clock", "CPS", "Keystrokes", "ArmorHUD", "PotionHUD", "TargetHUD", "GlassHotbar", "InvText", "TabList", "Durability", "Memory", "Session", "Nether", "Death", "Totems", "Nearby", "Welcome", "Date", "NewYearCountdown", "Weekday", "Angles", "Compass", "GameMode", "Online", "Entities", "Hostiles", "Height", "Gold", "Blocks", "FoodCount", "XpPercent", "Health", "Fall", "Weather", "Moon", "LookBlock", "LookDist", "Offhand", "PearlCd", "Vertical", "TopSpeed", "SunTimer", "Biome", "Light", "Chunk", "DayCount", "WorldTime", "ArmorPoints", "Food", "Level", "Arrows", "Gapples", "Pearls", "FreeSlots", "HeldDur", "Server", "Air", "Stopwatch", "Distance", "Jumps", "InHand"},
        {"Zoom", "ToggleSprint", "LowMemory", "AutoTotem", "AutoPearl", "CombatFeed", "NameTags", "HurtFlash", "LowFire", "TargetRing", "LowShield", "MyF3", "FpsGraph", "Shadow", "SwordTrail", "ChinaHat", "Aura", "Hearts", "LandWave", "LowHpSmoke", "ArmorWarn", "LowHpWarn", "BreakRemind", "BgLimit", "HideFar", "ArrayList", "DeathPoint", "DeathArrow", "SneakToggle", "HideNick", "DeathPhrase"},
        {"Sakura", "Fireflies", "CritStars", "Footsteps", "ElytraTrail", "GalaxyTrail", "CrystalTrail", "SwingTune", "HideHand", "ArrowTrail", "PearlTrail", "TridentTrail", "EatFx", "LevelFx", "BreakSparks", "DamageNumbers", "ShootingStars", "CaveDust", "Bubbles", "Leaves", "Wings", "Tail", "Ears", "Companion", "MiniPet", "MenuFps", "Tree", "GiftSparkles", "HolidaySnow", "WorldMood", "FireflyOrbit", "FrostMist", "CaveMotes", "WaterSparkles", "EmberField", "CherryVortex", "LeafDrift", "RainGlow", "Butterflies", "GlassShards", "EnergyWings", "FloatingDustRays", "WaterfallMist", "WindDirectionFx"},
        {"SkyFireflies", "SkyBirds", "Aurora", "Constellations", "MeteorShower", "Starfield", "MoonHalo", "Nebula", "SkySparks", "SkyComet", "Eclipse", "SkyWireCubes", "VolumetricSunrays", "DynamicClouds", "CloudShadows", "LightShafts", "LightningFlash", "DepthFog", "BiomeAtmosphere", "DimensionalRift"},
        {"RuneOrbit", "SpiritOrbit", "PulseAura", "SprintBurst", "JumpBurst", "LandingBurst", "FootstepGlow", "TotemSoul", "WaterCaustics", "GlassRefraction", "HeatDistortion", "WetSurface", "SnowAccumulationFx", "CrystalReflections", "PortalDistortion", "LavaFlowGlow", "ShadowSilhouette", "AmbientOcclusionFx", "RainbowRefraction", "CinematicFocus"},
        {}, {}, {}, {}
    };
    private static final Map<String, String[]> NAMES = new HashMap<>();
    static {
        for (String s : ("MiniPet:Синий питомец:Blue pet;Crosshair:Прицел:Мушка;HitParticles:Искры:Искры из глаз;JumpCircle:Круги:Прыг-круг;Trail:След:Хвост;"
                + "Halo:Нимб:Святой;AlwaysDay:Вечный день:Всегда день;Rainbow:Радуга:Цветняк;Fullbright:Макс. яркость:Свет;GlassButtons:Кнопки:Кнопочки;MenuBlur:Мягкий фон:Фон;"
                + "Watermark:Верхняя плашка:Шапка;FPS:ФПС:Фэпэсы;Ping:Пинг:Лаги;Coordinates:Координаты:Где я;Direction:Сторона:Куда смотрю;"
                + "Speed:Скорость:Газ;Clock:Часы:Котлы;CPS:Клики:Тыки;Keystrokes:Клавиши:Клавы;ArmorHUD:Броня:Доспех;PotionHUD:Зелья:Бафы;"
                + "TargetHUD:Цель:Кто это;GlassHotbar:Хотбар:Панелька;InvText:Текст инв.:Подпись;Zoom:Зум:Бинокль;"
                + "ToggleSprint:Автобег:Гонки;Durability:Прочность:Износ;Memory:Память:Оператива;Session:Сессия:Залип;Nether:Незер:Ад;Death:Место смерти:Где помер;Totems:Тотемы:Обереги;LowMemory:Эконом:Жмот;TabList:Таб игроков:Кто тут;Snow:Снег:Снежок;GlassChat:Чат:Базар").split(";")) {
            String[] p = s.split(":");
            NAMES.put(p[0], new String[]{p[2], p[1], p[0]});
        }
        NAMES.put("SkyFireflies", new String[]{"Sky Fireflies", "Небесные светлячки", "Sky Fireflies"});
        NAMES.put("SkyBirds", new String[]{"Sky Birds", "Птицы в небе", "Sky Birds"});
        NAMES.put("GalaxyTrail", new String[]{"Galaxy Trail", "Галактический след", "GalaxyTrail"});
        NAMES.put("CrystalTrail", new String[]{"Crystal Trail", "Кристальный след", "CrystalTrail"});
    }
    static {
        for (String s : "AutoTotem:TOT;AutoPearl:PER;NameTags:Таблички;HurtFlash:Вспышка урона;LowFire:Низкий огонь;TargetRing:Кольцо цели;LowShield:Низкий щит;MyF3:Свой F3;FpsGraph:График FPS;Shadow:Тени окон;SwordTrail:След меча;ChinaHat:Шляпа;Aura:Аура;Hearts:Сердечки;LandWave:Волна;LowHpSmoke:Дым при HP;Vignette:Виньетка;Cinema:Кинополосы;DeathPoint:Точка смерти;BreakRemind:Перерыв;BgLimit:FPS в фоне;HideFar:Скрыть дальнее;ArrayList:Список функций;Biome:Биом;Light:Свет;Chunk:Чанк;DayCount:День;WorldTime:Время мира;ArmorPoints:Защита;Food:Сытость;Level:Уровень;Arrows:Стрелы;Gapples:Гэпплы;Pearls:Перки;FreeSlots:Слоты;HeldDur:Прочность руки;Server:Сервер;Air:Воздух;Stopwatch:Секундомер;Distance:Пройдено;Jumps:Прыжки;InHand:Кол-во в руке;WarmFilter:Тёплый фильтр;Sakura:Сакура;Fireflies:Светлячки;CritStars:Звёзды удара;Footsteps:Следы;ElytraTrail:След элитр;ArmorWarn:Треск брони;LowHpWarn:Мало HP;CombatFeed:Лента боя:clock".split(";")) {
            String[] p = s.split(":");
            NAMES.put(p[0], new String[]{p[1], p[1], p[0]});
        }
    }
    private static final String[][] TAB_NAMES = {
        {"Визуалы", "HUD и инфо", "Бой и управление", "Окружение", "Небо", "FX и графика", "Модели", "Стиль", "Анимации", "КФГ"},
        {"Visuals", "HUD & Info", "Combat & Controls", "Environment", "Sky", "FX & Graphics", "Models", "Style", "Animations", "Config"},
        {"Visuals", "HUD & Info", "Combat & Controls", "Environment", "Sky", "FX & Graphics", "Models", "Style", "Animations", "Config"}
    };
    private static int tab;
    private final Map<String, Float> knobs = new HashMap<>();
    private final Map<String, Float> hoverStates = new HashMap<>();
    private float anim, sel = tab, cards;
    private long lastAnimationNanos;
    private float frameDeltaSeconds = 1f / 60f;
    private int contentScroll;

    /** Frame-rate independent exponential easing; clamped after pauses/debugger stops. */
    private float ease(float current, float target, float speed) {
        float dt = Math.max(0.001f, Math.min(0.05f, frameDeltaSeconds));
        float amount = 1f - (float) Math.exp(-speed * dt);
        float next = current + (target - current) * amount;
        return Math.abs(target - next) < 0.0015f ? target : next;
    }

    private static int blend(int from, int to, float amount) {
        float t = Math.max(0f, Math.min(1f, amount));
        int a = Math.round(((from >>> 24) & 255) + (((to >>> 24) & 255) - ((from >>> 24) & 255)) * t);
        int r = Math.round(((from >>> 16) & 255) + (((to >>> 16) & 255) - ((from >>> 16) & 255)) * t);
        int g = Math.round(((from >>> 8) & 255) + (((to >>> 8) & 255) - ((from >>> 8) & 255)) * t);
        int b = Math.round((from & 255) + ((to & 255) - (from & 255)) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }
    private static final int GRID_TOP = 14, GRID_BOTTOM = 246, GRID_STEP = 27;
    private String query = "";
    private String cachedSearch = null;
    private String[] cachedSearchResults = new String[0];
    private static final String SIZED = " FPS Ping Coordinates Direction Speed Clock CPS Memory Session Nether Totems Death ";

    private String[] mods() {
        if (query.isEmpty()) return TABS[tab];
        if (!query.equals(cachedSearch)) {
            cachedSearch = query;
            String q = query.toLowerCase(Locale.ROOT);
            cachedSearchResults = Arrays.stream(TABS).flatMap(Arrays::stream)
                    .filter(m -> String.join(" ", NAMES.getOrDefault(m, new String[]{m, m, m}))
                            .toLowerCase(Locale.ROOT).contains(q))
                    .limit(16).toArray(String[]::new);
        }
        return cachedSearchResults;
    }

    @Override public boolean charTyped(CharInput input) {
        if (query.length() < 12 && input.isValidChar()) query += input.asString();
        return true;
    }

    @Override public boolean keyPressed(KeyInput input) {
        if (input.key() == 259 && !query.isEmpty()) { query = query.substring(0, query.length() - 1); return true; }
        return super.keyPressed(input);
    }
    private static final Map<String, net.minecraft.item.Item> ICONS = new HashMap<>();
    static {
        String[] ids = ("Crosshair:spectral_arrow,HitParticles:blaze_powder,JumpCircle:slime_ball,Trail:feather,Halo:gold_ingot,AlwaysDay:sunflower,"
                + "Rainbow:prismarine_crystals,Fullbright:sea_lantern,GlassButtons:glass,MenuBlur:glass_pane,Watermark:name_tag,FPS:redstone,Ping:ender_pearl,Coordinates:map,"
                + "Direction:compass,Speed:sugar,Clock:clock,CPS:wooden_sword,Keystrokes:lever,ArmorHUD:iron_chestplate,PotionHUD:potion,"
                + "TargetHUD:player_head,GlassHotbar:chest,InvText:writable_book,TabList:paper,Zoom:spyglass,ToggleSprint:leather_boots,LowMemory:hopper,Durability:anvil,Memory:repeater,Session:recovery_compass,Nether:obsidian,Death:skeleton_skull,Totems:totem_of_undying,Snow:snowball,GlassChat:oak_sign").split(",");
        for (String s : ids) {
            String[] p = s.split(":");
            ICONS.put(p[0], net.minecraft.registry.Registries.ITEM.get(net.minecraft.util.Identifier.ofVanilla(p[1])));
        }
    }

    static {
        for (String s : "AutoTotem:totem_of_undying;AutoPearl:ender_pearl;NameTags:name_tag;HurtFlash:red_dye;LowFire:campfire;TargetRing:target;LowShield:shield;MyF3:book;FpsGraph:redstone;Shadow:black_dye;SwordTrail:diamond_sword;ChinaHat:bamboo;Aura:blaze_powder;Hearts:poppy;LandWave:water_bucket;LowHpSmoke:gunpowder;Vignette:ink_sac;Cinema:painting;DeathPoint:bone;BreakRemind:cookie;BgLimit:hopper;HideFar:item_frame;ArrayList:paper;Biome:map;Light:torch;Chunk:grass_block;DayCount:clock;WorldTime:sunflower;ArmorPoints:shield;Food:bread;Level:experience_bottle;Arrows:arrow;Gapples:golden_apple;Pearls:ender_pearl;FreeSlots:chest;HeldDur:anvil;Server:beacon;Air:pufferfish;Stopwatch:repeater;Distance:leather_boots;Jumps:rabbit_foot;InHand:bundle;WarmFilter:orange_dye;Sakura:cherry_sapling;Fireflies:glowstone_dust;CritStars:nether_star;Footsteps:feather;ElytraTrail:elytra;ArmorWarn:iron_chestplate;LowHpWarn:redstone".split(";")) {
            String[] p = s.split(":");
            ICONS.put(p[0], net.minecraft.registry.Registries.ITEM.get(net.minecraft.util.Identifier.ofVanilla(p[1])));
        }
    }

    static {
        NAMES.put("FrameTime", new String[]{"Время кадра", "Время кадра", "Frame time"});
        NAMES.put("NewYearCountdown", new String[]{"До Нового года", "До Нового года", "New Year countdown"});
        NAMES.put("GiftSparkles", new String[]{"Искры подарков", "Искры подарков", "Gift sparkles"});
        NAMES.put("HolidaySnow", new String[]{"Праздничный снег", "Праздничный снег", "Holiday snow"});
        NAMES.put("WorldMood", new String[]{"Атмосфера мира", "Атмосфера мира", "World mood"});
        NAMES.put("Hitboxes", new String[]{"Хитбоксы", "Хитбоксы", "Hitboxes"});
        ICONS.put("FrameTime", net.minecraft.item.Items.CLOCK);
        ICONS.put("NewYearCountdown", net.minecraft.item.Items.CLOCK);
        ICONS.put("GiftSparkles", net.minecraft.item.Items.GOLD_INGOT);
        ICONS.put("HolidaySnow", net.minecraft.item.Items.SNOWBALL);
        ICONS.put("WorldMood", net.minecraft.item.Items.COMPASS);
        ICONS.put("Hitboxes", net.minecraft.item.Items.GLASS);
    }

    static {
        for (String s : "Nearby:Игроки рядом:player_head;Welcome:Приветствие:bell;AutoClean:Очистка ОЗУ:sponge;Date:Дата:paper;Weekday:День недели:map;Angles:Углы взгляда:compass;Compass:Компас:recovery_compass;GameMode:Режим игры:grass_block;Online:Онлайн:ender_eye;Entities:Существа рядом:egg;Hostiles:Враги рядом:zombie_head;Height:Высота над землёй:ladder;Gold:Золото:gold_ingot;Blocks:Всего блоков:bricks;FoodCount:Еды в инвентаре:cooked_beef;XpPercent:Опыт %:experience_bottle;Health:Здоровье:apple;Fall:Высота падения:feather;Weather:Погода:water_bucket;Moon:Фаза луны:clock;LookBlock:Блок в прицеле:spyglass;LookDist:Дистанция до блока:arrow;Offhand:Левая рука:shield;PearlCd:Кулдаун перки:ender_pearl;Vertical:Скорость вверх:rabbit_foot;TopSpeed:Рекорд скорости:sugar;SunTimer:До ночи и утра:sunflower".split(";")) {
            String[] p = s.split(":");
            NAMES.put(p[0], new String[]{p[1], p[1], p[0]});
            ICONS.put(p[0], net.minecraft.registry.Registries.ITEM.get(net.minecraft.util.Identifier.ofVanilla(p[2])));
        }
    }

    static {
        for (String s : "VolumetricSunrays:Объёмные лучи солнца:Sunrays:glowstone_dust;WaterCaustics:Световые узоры под водой:Caustics:prismarine_shard;GlassRefraction:Преломление света в стекле:Refraction:glass;HeatDistortion:Марево над лавой:Heat:fire_charge;DynamicClouds:Движущиеся облака:Clouds:white_wool;CloudShadows:Тени облаков:Cloud Shadows:gray_wool;LightShafts:Световые лучи в пещерах:Light Shafts:end_rod;WetSurface:Блики после дождя:Wet Surface:water_bucket;SnowAccumulationFx:Снежная пыль у земли:Snow FX:snowball;LightningFlash:Световые вспышки грозы:Lightning:lightning_rod;CrystalReflections:Переливы кристаллов:Crystal:amethyst_shard;PortalDistortion:Эффект портала:Portal:ender_eye;WaterfallMist:Дымка у водопадов:Mist:cloud;FloatingDustRays:Пылинки в лучах света:Dust Rays:glowstone_dust;LavaFlowGlow:Свечение лавы:Lava Glow:magma_cream;BiomeAtmosphere:Атмосфера биома:Biome FX:grass_block;DepthFog:Многослойная дальняя дымка:Depth Fog:gray_dye;GlassShards:Парящие осколки стекла:Glass Shards:glass;EnergyWings:Энергетические крылья:Energy Wings:elytra;ShadowSilhouette:Мягкий силуэт игрока:Silhouette:player_head;AmbientOcclusionFx:Мягкое затемнение углов:AO FX:black_dye;RainbowRefraction:Радужные переливы:Rainbow Refraction:prismarine_crystals;WindDirectionFx:Потоки частиц по ветру:Wind FX:feather;DimensionalRift:Декоративный разрыв пространства:Rift:crying_obsidian;CinematicFocus:Кинематографический фокус:Cinematic Focus:spyglass".split(";")) {
            String[] p = s.split(":");
            NAMES.put(p[0], new String[]{p[1], p[1], p[2]});
            ICONS.put(p[0], net.minecraft.registry.Registries.ITEM.get(net.minecraft.util.Identifier.ofVanilla(p[3])));
        }
    }

    private static final String[] ROWS = {"Тотем бессмертия", "Алмазный и незеритовый меч"};
    private static final String[][] SKINS = {{"Обычный", "Мандарин", "Старый", "Тёмный", "Череп"}, {"Обычный", "Неон", "Радуга", "Свой"}};
    private static final net.minecraft.util.Identifier[][] PICS = {
        {pic("minecraft", "totem_of_undying"), pic("glassvisuals", "totem_orange"), pic("glassvisuals", "totem_old"), pic("glassvisuals", "totem_dark"), pic("glassvisuals", "totem_soul")},
        {pic("minecraft", "diamond_sword"), pic("glassvisuals", "sword_neon"), pic("glassvisuals", "sword_rainbow"), pic("glassvisuals", "sword_tile")}};
    private static net.minecraft.util.Identifier pic(String ns, String name) {
        return net.minecraft.util.Identifier.of(ns, "textures/item/" + name + ".png");
    }

    static {
        for (String s : "SwingTune:Настройка удара:iron_sword;HideHand:Скрыть руку:leather;ArrowTrail:След стрелы:arrow;PearlTrail:След перки:ender_pearl;TridentTrail:След трезубца:trident;EatFx:Эффект еды:cooked_beef;LevelFx:Новый уровень:experience_bottle;BreakSparks:Искры блоков:iron_pickaxe;DamageNumbers:Цифры урона:redstone;ShootingStars:Падающие звёзды:nether_star;CaveDust:Пыль в пещерах:gravel;Bubbles:Пузыри:water_bucket;Leaves:Листопад:oak_leaves;Wings:Крылья:elytra;Tail:Хвост:string;Ears:Ушки:pink_dye;Companion:Спутник:allay_spawn_egg;CineFilter:Фильтр кино:painting;MenuFps:FPS в меню:hopper;DeathArrow:К месту смерти:compass;SneakToggle:Присед без удержания:leather_boots;HideNick:Скрыть ник:name_tag;DeathPhrase:Фраза смерти:skeleton_skull;Tree:Ёлка в меню:spruce_sapling".split(";")) {
            String[] p = s.split(":");
            NAMES.put(p[0], new String[]{p[1], p[1], p[0]});
            ICONS.put(p[0], net.minecraft.registry.Registries.ITEM.get(net.minecraft.util.Identifier.ofVanilla(p[2])));
        }
    }


    static {
        String[] visualNames = {
            "SkyFireflies:Небесные светлячки:Sky Fireflies:glow_berries","SkyBirds:Птицы в небе:Sky Birds:feather",
            "Aurora:Северное сияние:Aurora:amethyst_shard","Constellations:Созвездия:Constellations:nether_star",
            "SkyWireCubes:Кубы из света:Sky Wire Cubes:amethyst_cluster",
            "Butterflies:Светящиеся бабочки:Butterflies:glow_berries",
            "MeteorShower:Метеорный дождь:Meteor Shower:firework_rocket","Starfield:Звёздное небо:Starfield:glowstone_dust",
            "MoonHalo:Ореол луны:Moon Halo:end_crystal","Nebula:Туманность:Nebula:purple_dye",
            "SkySparks:Искры в небе:Sky Sparks:blaze_powder","SkyComet:Комета:Sky Comet:blaze_rod","Eclipse:Затмение:Eclipse:black_dye",
            "FireflyOrbit:Рой светлячков:Firefly Orbit:glow_berries","FrostMist:Морозная дымка:Frost Mist:snowball",
            "CaveMotes:Пещерные огоньки:Cave Motes:glow_ink_sac","WaterSparkles:Блики воды:Water Sparkles:prismarine_shard",
            "EmberField:Жаркие искры:Ember Field:magma_cream","CherryVortex:Вихрь лепестков:Cherry Vortex:cherry_sapling",
            "LeafDrift:Листопад:Leaf Drift:oak_leaves","RainGlow:Сияние дождя:Rain Glow:water_bucket",
            "RuneOrbit:Орбита рун:Rune Orbit:enchanted_book","SpiritOrbit:Орбита духов:Spirit Orbit:soul_lantern",
            "PulseAura:Пульсирующая аура:Pulse Aura:amethyst_cluster","SprintBurst:Искры бега:Sprint Burst:feather",
            "JumpBurst:Вспышка прыжка:Jump Burst:slime_ball","LandingBurst:Вспышка приземления:Landing Burst:hay_block",
            "FootstepGlow:Светящиеся шаги:Footstep Glow:glowstone_dust","TotemSoul:Дух тотема:Totem Soul:totem_of_undying"
        };
        for (String row : visualNames) {
            String[] p = row.split(":");
            NAMES.put(p[0], new String[]{p[1], p[1], p[2]});
            ICONS.put(p[0], net.minecraft.registry.Registries.ITEM.get(net.minecraft.util.Identifier.ofVanilla(p[3])));
        }
    }

    private static final Map<net.minecraft.item.Item, net.minecraft.item.ItemStack> STACKS = new HashMap<>();

    public Menu() { super(Text.literal("Nova Glass")); }

    @Override public void renderBackground(DrawContext c, int mx, int my, float d) {
        // Cheap theme wash: no shader pipeline, blur capture or per-pixel work.
        int accent = Config.accent();
        int glow = (accent & 0x00FFFFFF) | (Config.on("MenuBlur") ? 0x36000000 : 0x22000000);
        c.fillGradient(0, 0, width, height, 0xD8000000 | Config.bg(), 0xF6000000 | Config.bg());
        c.fillGradient(0, 0, width, Math.max(1, height / 2), glow, 0x00000000);
        c.fill(0, 0, width, 1, (accent & 0x00FFFFFF) | 0x66000000);
        Fun.snow(c, width, height);
        Fifteen.tree(c, width, height);
    }

    private int left() { return width >= 500 ? width / 2 - 248 : width / 2 - 190; }
    private static final int PANEL_HEIGHT = 300;
    private int top() { return height / 2 - PANEL_HEIGHT / 2; }

    private String[] extra() {
        if (tab == TABS.length - 3) return new String[]{"Клинок: " + Config.PICK_NAMES[Config.swordColor], "Небо: " + Config.PICK_NAMES[Config.sky],
                "Искры: " + Config.PICK_NAMES[Config.dust], "Время: " + new String[]{"день", "закат", "ночь"}[Config.time]};
        if (tab == TABS.length - 2) return new String[]{"Удар: " + Fun.SWINGS[Config.swing], "Меч: " + Config.SWORD_NAMES[Config.sword],
                "Предмет: " + new String[]{"обычный", "мелкий", "крупный"}[Config.size],
                "Щит: " + (Config.on("LowShield") ? "низкий" : "обычный"), "Огонь: " + (Config.on("LowFire") ? "низкий" : "обычный"),
                "Положение обычных предметов"};
        if (tab == TABS.length - 1) {
            String[] out = new String[10];
            for (int n = 1; n <= 3; n++) {
                out[n * 2 - 2] = "Сохранить в слот " + n;
                out[n * 2 - 1] = java.nio.file.Files.exists(Config.slot(n)) ? "Загрузить слот " + n : "Слот " + n + " пустой";
                out[5 + n] = SmartConfigs.bindingLabel(n, client);
            }
            out[9] = "Smart Configs: " + (SmartConfigs.enabled() ? "ВКЛ" : "ВЫКЛ");
            return out;
        }
        return tab != 2 ? new String[0] : new String[]{Config.t("Переместить", "Move"), Config.t("Бинды", "Binds"), Config.t("Лёгкая графика", "Light graphics"), Config.t("Тема: ", "Theme: ") + Config.t(new String[]{"фиолет", "лёд", "роза", "мята", "янтарь", "моно"}[Config.color], new String[]{"violet", "ice", "rose", "mint", "amber", "mono"}[Config.color]),
                Config.t("Прозрачнее", "Clearer"), Config.t("Плотнее", "Denser"), new String[]{"Пацанский", "Русский", "English"}[Config.lang], Config.t("Оптимизация: " + (Config.performanceMode ? "ВКЛ" : "ВЫКЛ"), "Optimization: " + (Config.performanceMode ? "ON" : "OFF")), Config.t("Удар: " + Fun.SWINGS[Config.swing], "Swing: " + Fun.SWINGS[Config.swing]), textRenderer.trimToWidth(Config.t("Звук: ", "Sound: ") + switch (Config.sound) { case "Выкл" -> Config.t("Выкл", "Off"); case "Колокол" -> Config.t("Колокол", "Bell"); case "Наковальня" -> Config.t("Наковальня", "Anvil"); case "Опыт" -> Config.t("Опыт", "XP"); default -> Config.sound; }, 126), Config.t("Папка звуков", "Sound folder"), Config.t("Сброс позиций", "Reset positions")};
    }

    @Override public void render(DrawContext c, int mx, int my, float d) {
        super.render(c, mx, my, d);
        long nowNanos = System.nanoTime();
        if (lastAnimationNanos != 0L) {
            frameDeltaSeconds = Math.max(0.001f, Math.min(0.05f,
                    (nowNanos - lastAnimationNanos) / 1_000_000_000f));
        }
        lastAnimationNanos = nowNanos;
        // All menu motion is time-based, so 30/60/144+ FPS look consistent.
        anim = ease(anim, 1f, 13f);
        c.getMatrices().pushMatrix();
        float fit = Math.min(1f, Math.max(.55f, (height - 24f) / PANEL_HEIGHT));
        float zoom = (.85f + .15f * anim) * fit;
        c.getMatrices().translate(width / 2f, height / 2f);
        c.getMatrices().scale(zoom, zoom);
        c.getMatrices().translate(-width / 2f, -height / 2f);
        sel = ease(sel, tab, 18f);
        cards = ease(cards, 1f, 11f);
        int x = left(), y = top();
        Glass.round(c, x, y, 380, PANEL_HEIGHT, 10, 0xF2000000 | Config.bg());
        int titleAccent = Config.accent();
        Glass.frame(c, x, y, 380, PANEL_HEIGHT, titleAccent);
        c.drawTexture(RenderPipelines.GUI_TEXTURED, net.minecraft.util.Identifier.of("glassvisuals", "icon.png"), x + 10, y + 9, 0, 0, 16, 16, 16, 16);
        int gx = x + 30;
        long titleTime = System.currentTimeMillis();
        for (int i = 0; i < 10; i++) { // sample time and accent once per rendered frame
            String ch = "Nova Glass".substring(i, i + 1);
            float f = (float) Math.max(0, Math.sin(titleTime / 300.0 - i * .6));
            int a = titleAccent, r = a >> 16 & 255, g = a >> 8 & 255, bl = a & 255;
            int col = 0xFF000000 | (int) (r + (255 - r) * f) << 16 | (int) (g + (255 - g) * f) << 8 | (int) (bl + (255 - bl) * f);
            c.drawText(textRenderer, ch, gx, y + 13, col, true);
            gx += textRenderer.getWidth(ch);
        }
        c.drawText(textRenderer, "17.5.1", x + 334, y + 13, 0xFF8F90A5, false);
        Glass.round(c, x + 8, y + 30 + Math.round(sel * 11), 82, 11, 6, 0xFF23232F);
        c.fill(x + 8, y + 32 + Math.round(sel * 11), x + 10, y + 39 + Math.round(sel * 11),
                (titleAccent & 0x00FFFFFF) | 0xDD000000);
        for (int t = 0; t < TABS.length; t++) {
            c.drawText(textRenderer, TAB_NAMES[Config.lang][t], x + 18, y + 32 + t * 21, t == tab ? -1 : 0xFF777788, false);
        }
        String[] mods = mods();
        int maxScroll = Math.max(0, ((mods.length + 1) / 2) * GRID_STEP - (GRID_BOTTOM - GRID_TOP));
        contentScroll = Math.max(0, Math.min(contentScroll, maxScroll));
        c.drawText(textRenderer, query.isEmpty() ? Config.t("Поиск: печатай", "Type to search") : query + "_", x + 12, y + 263, query.isEmpty() ? 0xFF555566 : -1, false);
        c.drawText(textRenderer, Config.t("ПКМ: настройки", "RMB: settings"), x + 12, y + 276, 0xFF555566, false);
        for (int i = 0; i < mods.length; i++) {
            int bx = x + 100 + (i % 2) * 132 + Math.round((1 - cards) * (20 + i * 2)), by = y + GRID_TOP + (i / 2) * GRID_STEP - contentScroll;
            if (by + 23 < y + GRID_TOP || by > y + GRID_BOTTOM) continue;
            boolean selected = Config.configured(mods[i]);
            boolean on = Config.on(mods[i]);
            boolean hover = mx >= bx && mx < bx + 132 && my >= by && my < by + 23;
            float hoverAmount = ease(hoverStates.getOrDefault(mods[i], 0f), hover ? 1f : 0f, 20f);
            hoverStates.put(mods[i], hoverAmount);
            int baseCard = on ? 0xFF1B1B25 : 0xFF15151C;
            int hoverCard = on ? 0xFF292438 : 0xFF242331;
            Glass.round(c, bx, by, 132, 23, 7, blend(baseCard, hoverCard, hoverAmount));
            if (on) c.fill(bx, by + 3, bx + 2, by + 20, (titleAccent & 0x00FFFFFF) | 0xCC000000);
            else if (hoverAmount > 0.01f) c.fill(bx, by + 3, bx + 2, by + 20, blend(0x00000000, 0x667F8499, hoverAmount));
            net.minecraft.item.Item icon = ICONS.getOrDefault(mods[i], net.minecraft.item.Items.PAPER);
            c.drawItem(STACKS.computeIfAbsent(icon, net.minecraft.item.ItemStack::new), bx + 4, by + 3);
            String[] labels = NAMES.getOrDefault(mods[i], new String[]{mods[i], mods[i], mods[i]});
            String label = labels[Math.max(0, Math.min(Config.lang, labels.length - 1))];
            c.drawText(textRenderer, textRenderer.trimToWidth(label, 78), bx + 23, by + 8, on ? -1 : selected ? 0xFFFFC060 : 0xFF666677, false);
            float k = ease(knobs.getOrDefault(mods[i], on ? 1f : 0f), on ? 1f : 0f, 19f);
            knobs.put(mods[i], k);
            Glass.round(c, bx + 104, by + 6, 22, 11, 6, on ? Config.accent() : selected ? 0xFF70552B : 0xFF2C2C38);
            Glass.round(c, bx + 106 + (int) (k * 11), by + 8, 7, 7, 4, on ? -1 : 0xFF777788);
        }
        if (query.isEmpty() && tab == TABS.length - 4)
            for (int row = 0; row < 2; row++) {
                int ry = y + 14 + row * 108;
                c.drawText(textRenderer, ROWS[row], x + 102, ry, Config.accent(), false);
                for (int v = 0; v < SKINS[row].length; v++) {
                    int bx = x + 100 + v * 53;
                    boolean chosen = (row == 0 ? Config.totem : Config.blade) == v;
                    Glass.round(c, bx, ry + 12, 50, 86, 8, chosen ? Config.accent() : 0xFF23232F);
                    Glass.round(c, bx + 2, ry + 14, 46, 82, 7, 0xFF15151C);
                    int textureSize = row == 0 && v == 4 ? 64 : 48;
                    c.drawTexture(RenderPipelines.GUI_TEXTURED, PICS[row][v], bx + 3, ry + 22, 0, 0, 44, 44, textureSize, textureSize);
                    c.drawCenteredTextWithShadow(textRenderer, SKINS[row][v], bx + 25, ry + 80, chosen ? -1 : 0xFF888899);
                }
            }
        // every card is captioned: hovering shows what the function does
        for (int i = 0; i < mods.length; i++) {
            int bx = x + 100 + (i % 2) * 132, by = y + GRID_TOP + (i / 2) * GRID_STEP - contentScroll;
            if (by + 23 < y + GRID_TOP || by > y + GRID_BOTTOM) continue;
            if (mx >= bx && mx < bx + 132 && my >= by && my < by + 23)
                c.drawCenteredTextWithShadow(textRenderer, Plus.info(mods[i]), x + 190, y + 286, -1);
        }
        String[] ex = query.isEmpty() ? extra() : new String[0];
        for (int i = 0; i < ex.length; i++) {
            int bx = x + 100 + (i % 2) * 138, by = y + (tab >= TABS.length - 3 ? 14 : 76) + (i / 2) * 27;
            Glass.round(c, bx, by, 132, 23, 6, 0xFF23232F);
            c.drawCenteredTextWithShadow(textRenderer, ex[i], bx + 66, by + 8, -1);
        }
        if (maxScroll > 0) {
            int trackX = x + 372, trackY = y + GRID_TOP, trackH = GRID_BOTTOM - GRID_TOP;
            int thumbH = Math.max(24, trackH * trackH / (trackH + maxScroll));
            int thumbY = trackY + (trackH - thumbH) * contentScroll / maxScroll;
            Glass.round(c, trackX, trackY, 3, trackH, 2, 0xFF292936);
            Glass.round(c, trackX, thumbY, 3, thumbH, 2, Config.accent());
        }
        if (width >= 500 && client.player != null && client.world != null) player(c, x + 386, y, mx, my);
        c.getMatrices().popMatrix();
    }

    /** Full-height model of the player with armor and held item; it turns towards the mouse. */
    private void player(DrawContext c, int x, int y, int mx, int my) {
        Glass.round(c, x, y, 110, PANEL_HEIGHT, 10, 0xF2000000 | Config.bg());
        Glass.frame(c, x, y, 110, PANEL_HEIGHT, Config.accent());
        c.drawCenteredTextWithShadow(textRenderer, textRenderer.trimToWidth(client.player.getName().getString(), 100), x + 55, y + 12, Config.accent());
        net.minecraft.client.gui.screen.ingame.InventoryScreen.drawEntity(c, x + 5, y + 43, x + 105, y + 245, 72, 0.0625f, mx, my, client.player);
        String server = client.getCurrentServerEntry() == null ? "Одиночная игра" : client.getCurrentServerEntry().address;
        c.drawCenteredTextWithShadow(textRenderer, textRenderer.trimToWidth(server, 100), x + 55, y + 270, 0xFF9999AA);
        var entry = client.getNetworkHandler() == null ? null : client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
        c.drawCenteredTextWithShadow(textRenderer, "Пинг " + (entry == null ? 0 : entry.getLatency()) + " ms", x + 55, y + 282, -1);
    }

    @Override public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int b = click.button();
        int x = left(), y = top();
        for (int t = 0; t < TABS.length; t++)
            if (mx >= x + 8 && mx < x + 90 && my >= y + 30 + t * 21 && my < y + 48 + t * 21) { tab = t; cards = 0; contentScroll = 0; return true; }
        if (query.isEmpty() && tab == TABS.length - 4)
            for (int row = 0; row < 2; row++)
                for (int v = 0; v < SKINS[row].length; v++) {
                    int bx = x + 100 + v * 53, by = y + 26 + row * 108;
                    if (mx < bx || mx >= bx + 50 || my < by || my >= by + 86) continue;
                    if (row == 0) Config.totem = v; else Config.blade = v;
                    Hud.toast(ROWS[row] + ": " + SKINS[row][v]);
                    return true;
                }
        String[] mods = mods();
        for (int i = 0; i < mods.length; i++) {
            int bx = x + 100 + (i % 2) * 132, by = y + GRID_TOP + (i / 2) * GRID_STEP - contentScroll;
            if (by + 23 < y + GRID_TOP || by > y + GRID_BOTTOM) continue;
            if (mx < bx || mx >= bx + 132 || my < by || my >= by + 23) continue;
            String m = mods[i];
            String[] labels = NAMES.getOrDefault(m, new String[]{m, m, m});
            String name = labels[Math.max(0, Math.min(Config.lang, labels.length - 1))];
            if (b == 1) {
                client.setScreen(new Plus.Settings(this, m, name));
            } else {
                Config.MODS.put(m, !Config.configured(m));
                String state = Config.configured(m) ? Config.t("вкл", "on") : Config.t("выкл", "off");
                if (Config.off && Config.configured(m))
                    state += Config.t(" (NovaGlass выключен)", " (NovaGlass disabled)");
                Hud.toast(name + ": " + state);
            }
            client.getSoundManager().play(net.minecraft.client.sound.PositionedSoundInstance.ui(net.minecraft.sound.SoundEvents.UI_BUTTON_CLICK, 1.3f));
            return true;
        }
        if (!query.isEmpty()) return super.mouseClicked(click, doubled);
        for (int i = 0; i < extra().length; i++) {
            int bx = x + 100 + (i % 2) * 138, by = y + (tab >= TABS.length - 3 ? 14 : 76) + (i / 2) * 27;
            if (mx < bx || mx >= bx + 132 || my < by || my >= by + 23) continue;
            if (tab == TABS.length - 3) {
                if (i == 0) Config.swordColor = (Config.swordColor + 1) % 7;
                if (i == 1) Config.sky = (Config.sky + 1) % 7;
                if (i == 2) Config.dust = (Config.dust + 1) % 7;
                if (i == 3) Config.time = (Config.time + 1) % 3;
                return true;
            }
            if (tab == TABS.length - 2) {
                if (i == 0) Config.swing = (Config.swing + 1) % Fun.SWINGS.length;
                if (i == 1) Config.sword = (Config.sword + 1) % Config.SWORD.length;
                if (i == 2) Config.size = (Config.size + 1) % 3;
                if (i == 3) Config.MODS.put("LowShield", !Config.MODS.get("LowShield"));
                if (i == 4) Config.MODS.put("LowFire", !Config.MODS.get("LowFire"));
                if (i == 5) client.setScreen(new HeldItemEditorScreen(this));
                return true;
            }
            if (tab == TABS.length - 1) {
                if (i < 6) {
                    int slot = i / 2 + 1;
                    if (i % 2 == 0) { Config.save(Config.slot(slot)); Hud.toast("Сохранено в слот " + slot); }
                    else if (java.nio.file.Files.exists(Config.slot(slot))) { Config.load(Config.slot(slot)); Hud.toast("Загружен слот " + slot); }
                    else Hud.toast("Слот " + slot + " пустой, сначала сохрани");
                } else if (i >= 6 && i <= 8) {
                    SmartConfigs.bindCurrentServer(i - 5, client);
                } else if (i == 9) {
                    SmartConfigs.toggle();
                }
                return true;
            }
            if (i == 0) client.setScreen(new Extras.Move());
            if (i == 1) client.setScreen(new Extras.Binds());
            if (i == 2) client.setScreen(new GraphicsScreen(this));
            if (i == 3) Config.color = (Config.color + 1) % Config.COLORS.length;
            if (i == 4) Config.alpha = Math.max(30, Config.alpha - 20);
            if (i == 5) Config.alpha = Math.min(145, Config.alpha + 20);
            if (i == 6) Config.lang = (Config.lang + 1) % 3;
            if (i == 7) Preset.boost(client);
            if (i == 8) Config.swing = (Config.swing + 1) % Fun.SWINGS.length;
            if (i == 9) Fun.nextSound();
            if (i == 10) net.minecraft.util.Util.getOperatingSystem().open(Fun.SOUNDS);
            if (i == 11) Config.POS.clear();
            Config.save();
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int x = left(), y = top();
        if (mouseX < x + 96 || mouseX > x + 376 || mouseY < y + GRID_TOP || mouseY > y + GRID_BOTTOM)
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        String[] visible = mods();
        int maxScroll = Math.max(0, ((visible.length + 1) / 2) * GRID_STEP - (GRID_BOTTOM - GRID_TOP));
        if (maxScroll == 0) return true;
        contentScroll = Math.max(0, Math.min(maxScroll, contentScroll - (int) Math.signum(verticalAmount) * GRID_STEP * 2));
        return true;
    }

    @Override public void removed() { Config.save(); }
    @Override public boolean shouldPause() { return false; }
}
