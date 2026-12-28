package glass;

import java.util.*;

/**
 * Static tab definitions and localized feature labels for the main menu.
 * Rendering, input state and Minecraft screen lifecycle remain in Menu.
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
}
