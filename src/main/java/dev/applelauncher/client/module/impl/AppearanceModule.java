package dev.applelauncher.client.module.impl;

import dev.applelauncher.client.lang.Lang;
import dev.applelauncher.client.module.Category;
import dev.applelauncher.client.module.Module;
import dev.applelauncher.client.module.setting.EnumSetting;

import java.util.Locale;

/**
 * Client-category module exposing the active theme and the interface language
 * as settings: live theme switching and translation from the GUI.
 */
public final class AppearanceModule extends Module {

    public enum ThemeChoice {
        APPLE_DARK, APPLE_LIGHT, WINTER, SPRING, SUMMER, AUTUMN,
        MIDNIGHT, OCEAN, SUNSET, FOREST, LAVENDER;

        /** Theme id used by ThemeManager: APPLE_DARK -> apple-dark. */
        public String themeId() {
            return name().toLowerCase(Locale.ROOT).replace('_', '-');
        }
    }

    private final EnumSetting<ThemeChoice> theme;
    private final EnumSetting<Lang.Language> language;

    public AppearanceModule(dev.applelauncher.client.theme.ThemeManager themes) {
        super("Appearance", "Theme and visual preferences", Category.CLIENT);
        theme = add(new EnumSetting<>("Theme", "Active color theme", ThemeChoice.APPLE_DARK));
        theme.onChange(choice -> themes.setActive(choice.themeId()));
        language = add(new EnumSetting<>("Language", "Interface language", Lang.Language.ENGLISH));
        language.onChange(Lang::set);
        // Switched from the RU/EN button in the bottom-left corner of the menu; the setting
        // stays registered (so it is saved in the config) but is not shown in the module pane.
        language.visibleWhen(() -> false);
        Lang.set(language.get());
        setEnabled(true);
        activation().snapTo(1f);
    }

    /** The language setting, driven by the corner RU/EN switch in the menu. */
    public EnumSetting<Lang.Language> languageSetting() {
        return language;
    }

    /** The theme setting, so other modules (Seasons) can switch themes consistently. */
    public EnumSetting<ThemeChoice> themeSetting() {
        return theme;
    }
}
