package glass;

import java.util.*;

/**
 * Static presentation metadata for the NovaGlass menu.
 *
 * Kept separate from the Screen lifecycle and input/rendering code so menu
 * content can be reviewed and evolved independently of interaction behavior.
 */
final class MenuCatalog {
    private MenuCatalog() {}

    static final String[][] TABS = {
        {"Crosshair", "HitParticles", "JumpCircle", "Trail", "Halo", "AlwaysDay", "Rainbow", "Fullbright", "GlassButtons", "MenuBlur", "Snow", "GlassChat", "Vignette", "Cinema", "WarmFilter", "CineFilter"},
        {"Watermark", "FPS", "FrameTime", "Ping", "Coordinates", "Direction", "Speed", "Clock", "CPS", "Keystrokes", "ArmorHUD", "PotionHUD", "TargetHUD", "GlassHotbar", "InvText", "TabList", "Durability", "Memory", "Session", "Nether", "Death", "Totems", "Nearby", "Welcome", "Date", "NewYearCountdown", "Weekday", "Angles", "Compass", "GameMode", "Online", "Entities", "Hostiles", "Height", "Gold", "Blocks", "FoodCount", "XpPercent", "Health", "Fall", "Weather", "Moon", "LookBlock", "LookDist", "Offhand", "PearlCd", "Vertical", "TopSpeed", "SunTimer", "Biome", "Light", "Chunk", "DayCount", "WorldTime", "ArmorPoints", "Food", "Level", "Arrows", "Gapples", "Pearls", "FreeSlots", "HeldDur", "Server", "Air", "Stopwatch", "Distance", "Jumps", "InHand"},
        {"Zoom", "ToggleSprint", "LowMemory", "AutoTotem", "AutoPearl", "CombatFeed", "NameTags", "HurtFlash", "LowFire", "TargetRing", "LowShield", "MyF3", "FpsGraph", "Shadow", "SwordTrail", "ChinaHat", "Aura", "Hearts", "LandWave", "LowHpSmoke", "ArmorWarn", "LowHpWarn", "BreakRemind", "BgLimit", "HideFar", "ArrayList", "DeathPoint", "DeathArrow", "SneakToggle", "HideNick", "DeathPhrase"},
        {"Sakura", "Fireflies", "CritStars", "Footsteps", "ElytraTrail", "GalaxyTrail", "CrystalTrail", "SwingTune", "HideHand", "ArrowTrail", "PearlTrail", "TridentTrail", "EatFx", "LevelFx", "BreakSparks", "DamageNumbers", "ShootingStars", "CaveDust", "Bubbles", "Leaves", "Wings", "Tail", "Ears", "Companion", "MiniPet", "MenuFps", "Tree", "GiftSparkles", "HolidaySnow", "WorldMood", "FireflyOrbit", "FrostMist", "CaveMotes", "WaterSparkles", "EmberField", "CherryVortex", "LeafDrift", "RainGlow", "Butterflies", "GlassShards", "EnergyWings", "FloatingDustRays", "WaterfallMist", "WindDirectionFx"},
        {"SkyFireflies", "SkyBirds", "Aurora", "Constellations", "MeteorShower", "Starfield", "MoonHalo", "Nebula", "SkySparks", "SkyComet", "Eclipse", "SkyWireCubes", "VolumetricSunrays", "DynamicClouds", "CloudShadows", "LightShafts", "LightningFlash", "DepthFog", "BiomeAtmosphere", "DimensionalRift"},
        {"RuneOrbit", "SpiritOrbit", "PulseAura", "SprintBurst", "JumpBurst", "LandingBurst", "FootstepGlow", "TotemSoul", "WaterCaustics", "GlassRefraction", "HeatDistortion", "WetSurface", "SnowAccumulationFx", "CrystalReflections", "PortalDistortion", "LavaFlowGlow", "ShadowSilhouette", "AmbientOcclusionFx", "RainbowRefraction", "CinematicFocus"},
        {}, {}, {}, {}
    };
    static final Map<String, String[]> NAMES = new HashMap<>();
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
    static final String[][] TAB_NAMES = {
        {"Визуалы", "HUD и инфо", "Бой и управление", "Окружение", "Небо", "FX и графика", "Модели", "Стиль", "Анимации", "КФГ"},
        {"Visuals", "HUD & Info", "Combat & Controls", "Environment", "Sky", "FX & Graphics", "Models", "Style", "Animations", "Config"},
        {"Visuals", "HUD & Info", "Combat & Controls", "Environment", "Sky", "FX & Graphics", "Models", "Style", "Animations", "Config"}
    };
    private static int tab;
    private final Map<String, Float> knobs = new HashMap<>();
    private float anim, sel = tab, cards;
    private int contentScroll;
    private String query = "";
    private String cachedSearch = null;
    private String[] cachedSearchResults = new String[0];
    static final String SIZED = " FPS Ping Coordinates Direction Speed Clock CPS Memory Session Nether Totems Death ";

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
    static final Map<String, net.minecraft.item.Item> ICONS = new HashMap<>();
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

    static final String[] ROWS = {"Тотем бессмертия", "Алмазный и незеритовый меч"};
    static final String[][] SKINS = {{"Обычный", "Мандарин", "Старый", "Тёмный", "Череп"}, {"Обычный", "Неон", "Радуга", "Свой"}};
    static final net.minecraft.util.Identifier[][] PICS = {
        {pic("minecraft", "totem_of_undying"), pic("glassvisuals", "totem_orange"), pic("glassvisuals", "totem_old"), pic("glassvisuals", "totem_dark"), pic("glassvisuals", "totem_soul")},
        {pic("minecraft", "diamond_sword"), pic("glassvisuals", "sword_neon"), pic("glassvisuals", "sword_rainbow"), pic("glassvisuals", "sword_tile")}};
    static net.minecraft.util.Identifier pic(String ns, String name) {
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

}
