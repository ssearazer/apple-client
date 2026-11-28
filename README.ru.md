<p align="center"><img src="src/main/resources/assets/applelauncherclient/icon_128.png" width="96" alt="Apple Client"></p>

# Apple Client

Клиентский Fabric-мод для Minecraft **1.21.11** в Apple-стиле: монохромная палитра, hairline-карточки, белый/чёрный акцент, сегментированные переключатели, стеклянное окно меню и значок-яблоко с орбитой.

Основа: **G1ax Client** (akatriggered) — модули, HUD-виджеты, редактор HUD, движок отрисовки и сервисное ядро сохранены, переделаны название, тема и экраны.

## Что поменялось

| Было (G1ax) | Стало (Apple Client) |
| --- | --- |
| Тема Ember: тёмно-серый + янтарный акцент `#F59E42` | **Apple Dark / Apple Light** — палитра: `#0b0b0b / #141414 / #222222 / #8e8e93` и `#ffffff / #fafafa / #e5e5e7 / #737373`; акцент = цвет текста |
| Заголовок `G1AX CLIENT` | Значок-яблоко + «**Apple** Client» (semibold + 72 % прозрачности) |
| Кнопки с янтарной заливкой и свечением | Primary: белая (в светлой теме чёрная) заливка, hover = 90 % непрозрачности. Secondary: карточка + hairline, hover = `bg-hover` |
| Переключатели с янтарной дорожкой | Дорожка `border`, включённая — акцент, ползунок меняет цвет на `accent-fg` |
| Вкладки-«пилюля» | Segmented control: дорожка `bg-hover`, активный сегмент — карточка с hairline |
| Главное меню: пылинки, `G1AX`, `C L I E N T`, капс-кнопки | Плоский фон, яблоко с плавным появлением, «Apple Client», кнопки *Singleplayer / Multiplayer / Settings / Quit* |
| Сплэш и экран загрузки: Ember + блочные буквы | Яблоко (антиалиасный битмап из заливок — безопасно до загрузки шейдеров), белая тонкая полоса прогресса; цвета следуют активной теме |
| Окно мода и ID `g1axclientsidemod`, пакет `dev.akatriggered.g1ax` | `applelauncherclient`, пакет `dev.applelauncher.client`, конфиг в `.minecraft/applelauncher/profiles/` |
| Вкладка `G1axMods` | Убрана |

Шрифт — Inter, он уже был вшит в мод.

## Установка

Нужны: Minecraft **1.21.11**, Fabric Loader **0.19+**, Fabric API, Java **21+**. Положите `appleclient-1.1.0.jar` и Fabric API в `mods`. Меню модулей — клавиша <kbd>`</kbd> (grave).

## Сборка

```bash
./gradlew build        # jar в build/libs/
./gradlew runClient    # запуск для разработки
```

## Настройка

- **Название, версия, ссылки:** `src/main/java/dev/applelauncher/client/Branding.java`.
- **Цвета и радиусы:** `theme/Theme.java` (`appleDark()`, `appleLight()`).
- **Логотип:** `assets/applelauncherclient/textures/gui/logo.png` (белый на прозрачном, окрашивается темой) и битмап в `hook/SplashPainter.java`.

## Лицензия

Исходный код G1ax Client © 2026 akatriggered, **все права защищены** — см. [LICENSE](LICENSE). Для публикации и распространения переработанной версии нужно разрешение автора, если вы им не являетесь. Шрифт Inter — SIL Open Font License.


## Язык, темы и сезоны (v1.1.0)

Меню (клавиша <kbd>`</kbd>) → вкладка **Mods**:

- **Appearance** → *Theme*: Apple Dark, Apple Light, Winter, Spring, Summer, Autumn, Midnight, Ocean, Sunset, Forest, Lavender. Язык (RU / EN) переключается кнопкой в левом нижнем углу меню.
- **Seasons** (включить переключателем): сезон выбирается кнопкой в левом нижнем углу меню — ЛКМ переключает Winter / Spring / Summer / Autumn, ПКМ открывает доп. настройки (*Intensity*, *Menu effects*, *Match theme*). В меню — плоские снежинки / лепестки. В мире: Winter — настоящий ванильный снег в любом биоме и при любой погоде (дождь заменяется снегом); Spring / Autumn — настоящие листья-частицы, которые падают сверху на землю (в открытых местах, не под крышей); Summer — без эффекта.

Перевод: строки в коде остаются английскими, а `lang/Lang.java` переводит их при отрисовке. Чтобы добавить или поправить перевод, измените таблицу в конце этого файла.
