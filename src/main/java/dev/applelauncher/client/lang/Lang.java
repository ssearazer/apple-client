package dev.applelauncher.client.lang;

import java.util.HashMap;
import java.util.Map;

/**
 * Tiny UI translation layer. All UI strings in the code stay in English (they are
 * also the keys for saved settings), and the renderer passes every string it draws
 * through {@link #tr(String)}. Unknown strings are drawn unchanged.
 */
public final class Lang {

    public enum Language { ENGLISH, RUSSIAN }

    private static volatile Language current = Language.ENGLISH;

    private static final Map<String, String> RU = new HashMap<>();

    private Lang() {
    }

    public static Language current() {
        return current;
    }

    public static void set(Language language) {
        current = language == null ? Language.ENGLISH : language;
    }

    /** Translate a UI string for the active language. */
    public static String tr(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        // Language names are always shown in their own language.
        if (text.equals("Russian")) {
            return "Русский";
        }
        if (current == Language.ENGLISH) {
            return text;
        }
        String hit = RU.get(text);
        if (hit != null) {
            return hit;
        }
        if (text.startsWith("<  ")) {
            String rest = text.substring(3);
            String inner = RU.get(rest);
            return "<  " + (inner != null ? inner : rest);
        }
        return text;
    }

    private static void p(String en, String ru) {
        RU.put(en, ru);
    }

    static {
        // Tabs, categories, main menu
        p("Mods", "Моды");
        p("Widgets", "Виджеты");
        p("All", "Все");
        p("Combat", "Бой");
        p("Movement", "Движение");
        p("Render", "Графика");
        p("HUD", "Интерфейс");
        p("Utility", "Утилиты");
        p("Client", "Клиент");
        p("Singleplayer", "Одиночная игра");
        p("Multiplayer", "Сетевая игра");
        p("Settings", "Настройки");
        p("Quit", "Выйти");
        p("Search...", "Поиск...");
        p("No matches.", "Ничего не найдено.");
        p("Nothing here yet.", "Здесь пока пусто.");
        p("Edit Layout", "Изменить расположение");
        p("<  Back to Widgets", "<  Назад к виджетам");
        p("Drag widgets to move   |   Shift = snap to grid   |   Esc = save & close",
                "Перетаскивайте виджеты   |   Shift = привязка к сетке   |   Esc = сохранить и закрыть");
        p("Press a key...", "Нажмите клавишу...");
        p("Toggle Bind", "Клавиша включения");
        p("Keybind", "Клавиша");
        p("Toggle key", "Клавиша включения");
        p("None", "Нет");
        p("Hidden", "Скрыто");
        p("Scroll to adjust", "Прокрутите для изменения");

        // Client modules
        p("Appearance", "Оформление");
        p("Theme and visual preferences", "Тема и внешний вид");
        p("Theme", "Тема");
        p("Active color theme", "Активная цветовая тема");
        p("Language", "Язык");
        p("Interface language", "Язык интерфейса");
        p("English", "English");
        p("Interface", "Интерфейс");
        p("How much of the game UI Apple Client restyles", "Насколько Apple Client меняет интерфейс игры");
        p("Themed screens", "Темы на всех экранах");
        p("Apple Client backdrop on all vanilla menus", "Фон Apple Client на всех меню игры");
        p("Hide chunk preview", "Скрыть карту чанков");
        p("Skip the terrain-loading chunk map", "Не показывать карту чанков при загрузке мира");
        p("Seasons", "Сезоны");
        p("Falling snow or petals over the screen", "Падающий снег или лепестки на экране");
        p("Season", "Сезон");
        p("Which season effect to show (summer = no effect)", "Какой сезонный эффект показывать (лето = без эффекта)");
        p("Intensity", "Интенсивность");
        p("How many snowflakes or petals are on screen", "Сколько снежинок или лепестков на экране");
        p("Menu effects", "Эффект в меню");
        p("Also show the effect on menu screens", "Показывать эффект и на экранах меню");
        p("Match theme", "Менять тему");
        p("Switch to the matching season theme when the season changes", "Включать тему сезона при смене сезона");

        // Themes
        p("Apple Dark", "Apple тёмная");
        p("Apple Light", "Apple светлая");
        p("Winter", "Зима");
        p("Spring", "Весна");
        p("Summer", "Лето");
        p("Autumn", "Осень");
        p("Midnight", "Полночь");
        p("Ocean", "Океан");
        p("Sunset", "Закат");
        p("Forest", "Лес");
        p("Lavender", "Лаванда");

        // Render / utility modules
        p("Fullbright", "Яркость");
        p("See clearly in the dark", "Видно в темноте");
        p("Brightness multiplier", "Множитель яркости");
        p("Zoom", "Приближение");
        p("Hold a key to zoom your view", "Удерживайте клавишу, чтобы приблизить обзор");
        p("Zoom key", "Клавиша приближения");
        p("Hold to zoom", "Удерживайте для приближения");
        p("Zoom magnification", "Кратность приближения");
        p("Mouse wheel changes zoom while held", "Колесо мыши меняет приближение");
        p("Crosshair", "Прицел");
        p("Custom crosshair styles", "Свои стили прицела");
        p("Style", "Стиль");
        p("Crosshair shape", "Форма прицела");
        p("Dot", "Точка");
        p("Cross", "Крест");
        p("Circle", "Круг");
        p("Size", "Размер");
        p("Crosshair size", "Размер прицела");
        p("Color", "Цвет");
        p("Crosshair color", "Цвет прицела");
        p("Outline", "Обводка");
        p("Dark outline for visibility", "Тёмная обводка для лучшей видимости");
        p("Freelook", "Свободный обзор");
        p("Hold a key for third-person front view", "Удерживайте клавишу для вида от третьего лица");
        p("Freelook key", "Клавиша обзора");
        p("Hold to look at yourself", "Удерживайте, чтобы посмотреть на себя");
        p("No Hurt Cam", "Без тряски при уроне");
        p("Remove the damage screen shake", "Убирает тряску экрана при получении урона");
        p("Time Changer", "Смена времени");
        p("Lock the visual time of day", "Зафиксировать время суток (только визуально)");
        p("Time", "Время");
        p("Visual time of day", "Время суток");
        p("Sunrise", "Рассвет");
        p("Day", "День");
        p("Night", "Ночь");
        p("Toggle Sprint", "Авто-бег");
        p("Sprint without holding the key", "Бег без удержания клавиши");
        p("Toggle Sneak", "Авто-приседание");
        p("Sneak without holding the key", "Приседание без удержания клавиши");
        p("Dynamic FPS", "Динамический FPS");
        p("Save GPU when the game is in the background", "Экономит видеокарту, когда игра свёрнута");
        p("Unfocused FPS", "FPS в фоне");
        p("Frame cap while the window is in the background", "Лимит кадров, когда окно не в фокусе");
        p("Performance", "Производительность");
        p("Core optimization switches", "Основные настройки оптимизации");
        p("No effects", "Без эффектов");
        p("No weather render", "Без дождя и снега");
        p("Skip rain and snow rendering", "Не рисовать дождь и снег");
        p("No tutorial", "Без обучения");
        p("Skip tutorial ticking and hints", "Отключает подсказки обучения");
        p("No telemetry", "Без телеметрии");
        p("Never send Mojang telemetry", "Не отправлять телеметрию Mojang");
        p("Particle Limit", "Лимит частиц");
        p("Cap particle spawns to protect FPS", "Ограничивает частицы, чтобы не падал FPS");
        p("Max per tick", "Максимум за тик");
        p("Particle spawns allowed per tick", "Сколько частиц можно создать за тик");
        p("Entity Culling", "Отсечение сущностей");
        p("Skip rendering far-away entities", "Не рисовать далёкие сущности");
        p("Distance", "Дистанция");
        p("Entity render radius in blocks", "Радиус отрисовки сущностей в блоках");

        // HUD widgets
        p("Armor Status", "Состояние брони");
        p("Arrow Count", "Стрелы");
        p("Clock", "Часы");
        p("Coordinates", "Координаты");
        p("Keystrokes", "Нажатия клавиш");
        p("Ping", "Пинг");
        p("Pot Count", "Зелья");
        p("Potion Status", "Эффекты зелий");
        p("Reach Display", "Дальность удара");
        p("Server IP", "IP сервера");
        p("Speed", "Скорость");
        p("Totem Count", "Тотемы");
        p("Visible on your HUD", "Показывается на экране");
        p("count how many of item X I'm carrying", "считает, сколько предметов у вас с собой");
        p("Strength", "Сила");
        p("Top Left", "Сверху слева");
        p("Top Right", "Сверху справа");
        p("Bottom Left", "Снизу слева");
        p("Bottom Right", "Снизу справа");

        // Render / utility: newer modules
        p("Snow, falling petals and leaves", "Снег, лепестки и листья");
        p("Damage Numbers", "Цифры урона");
        p("Floating damage above targets", "Всплывающий урон над целью");
        p("Text scale", "Масштаб текста");
        p("Lifetime", "Время показа");
        p("Ticks on screen (20 = 1 s)", "Сколько тиков на экране (20 = 1 с)");
        p("Number color", "Цвет цифр");
        p("Only my hits", "Только мои удары");
        p("Ignore damage you did not deal", "Не показывать чужой урон");
        p("Shadow", "Тень");
        p("Text shadow", "Тень текста");
        p("Durability Alert", "Прочность");
        p("Warn before gear breaks", "Предупреждает до поломки вещей");
        p("Threshold", "Порог");
        p("Warn below this durability, %", "Предупреждать ниже этой прочности, %");
        p("Armor", "Броня");
        p("Also watch armor pieces", "Следить и за бронёй");
        p("Offhand", "Вторая рука");
        p("Also watch the offhand item", "Следить и за предметом во второй руке");
        p("Hit Particles", "Частицы при ударе");
        p("Particles on hit", "Частицы при ударе по цели");
        p("Count", "Количество");
        p("DURABILITY LOW!", "ПРОЧНОСТЬ НА ИСХОДЕ!");
        p("Duration", "Длительность");
        p("Seconds the warning stays", "Сколько секунд показывать предупреждение");
        p("Bloom", "Блум");
        p("Soft glow around the crystal core", "Мягкое свечение вокруг ядра кристалла");
        p("Bloom intensity", "Сила блума");
        p("Bloom strength", "Яркость блума");
        p("Bloom spread", "Размер блума");
        p("Bloom size", "Радиус свечения");
        p("Gateway overlay", "Узор портала Энда");
        p("Animated End Gateway look", "Анимированный вид врат Энда");
        p("Portal overlay", "Узор портала Незера");
        p("Animated Nether Portal look", "Анимированный вид портала Незера");
        p("Glint", "Мерцание");
        p("Enchant glint on the crystal", "Эффект зачарования на кристалле");
        p("Particles per hit", "Частиц за удар");
        p("Crystal Glow", "Свечение кристаллов");
        p("Glow and bloom on end crystals", "Свечение и блум у кристаллов Энда");
        p("Hold My Items", "Руки от первого лица");
        p("First-person hands and animations", "Руки и анимации от первого лица");
        p("Wavey Capes", "Волнистые плащи");
        p("Physics-based cape", "Плащ с физикой");
        p("Cape shape", "Форма плаща");
        p("Smooth", "Плавный");
        p("Blocky", "Блочный");
        p("Wind", "Ветер");
        p("Wind effect", "Эффект ветра");
        p("Waves", "Волны");
        p("Gravity", "Гравитация");
        p("Cape weight", "Вес плаща");
        p("Height", "Высота");
        p("Cape swing height", "Высота качания плаща");
        p("Side swing", "Боковое качание");
        p("Sideways movement", "Движение в стороны");
    }
}
