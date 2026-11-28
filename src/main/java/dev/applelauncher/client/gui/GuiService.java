package dev.applelauncher.client.gui;

import dev.applelauncher.client.anim.AnimationEngine;
import dev.applelauncher.client.config.ConfigManager;
import dev.applelauncher.client.core.Service;
import dev.applelauncher.client.core.ServiceRegistry;
import dev.applelauncher.client.event.EventBus;
import dev.applelauncher.client.event.Listen;
import dev.applelauncher.client.event.events.KeyboardEvent;
import dev.applelauncher.client.hud.HudEditor;
import dev.applelauncher.client.hud.HudManager;
import dev.applelauncher.client.module.ModuleManager;
import dev.applelauncher.client.render.Renderer;
import dev.applelauncher.client.theme.ThemeManager;
import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

/**
 * One key, one surface: {@code `} toggles the Apple Client menu. The menu itself
 * has tabs (Mods / Widgets); the HUD drag editor opens from the
 * Widgets tab and returns to it. Config is saved every time either screen
 * closes, so settings survive any kind of exit.
 */
public final class GuiService implements Service {

    private Renderer renderer;
    private ThemeManager themes;
    private AnimationEngine animations;
    private ModuleManager modules;
    private HudManager hud;
    private ConfigManager config;

    @Override
    public String name() {
        return "gui-service";
    }

    @Override
    public void init(ServiceRegistry registry) {
        renderer = registry.get(Renderer.class);
        themes = registry.get(ThemeManager.class);
        animations = registry.get(AnimationEngine.class);
        modules = registry.get(ModuleManager.class);
        hud = registry.get(HudManager.class);
        config = registry.find(ConfigManager.class).orElse(null);
        registry.get(EventBus.class).subscribe(this);

        // Swap vanilla's TitleScreen for the Apple Client home screen.
        dev.applelauncher.client.hook.GameHooks.setScreenReplacer(screen -> {
            if (screen instanceof net.minecraft.client.gui.screen.TitleScreen) {
                return new MainMenu(renderer, themes, animations);
            }
            return screen;
        });
    }

    /** Persist everything now (called when an Apple Client screen closes). */
    public void saveNow() {
        if (config != null) {
            config.save();
        }
    }

    /** Where the menu was when it was last closed (kept for the whole game session). */
    public static final class MenuState {
        public String tab = TabBar.TAB_MODS;
        public String category;     // Category name, null = All
        public String openModuleId; // settings pane that was open, null = card list
        public String search = "";
        public float scroll;
    }

    private final MenuState menuState = new MenuState();

    public MenuState menuState() {
        return menuState;
    }

    /** Open the menu on a specific tab (state of that tab is restored if it was the last one). */
    public void openMenu(MinecraftClient client, String tab) {
        if (!menuState.tab.equals(tab)) {
            menuState.tab = tab;
            menuState.category = null;
            menuState.openModuleId = null;
            menuState.search = "";
            menuState.scroll = 0f;
        }
        client.setScreen(new ClickGui(renderer, themes, animations, modules, hud, this, menuState));
    }

    /** Open the menu exactly where it was closed last time. */
    public void openLast(MinecraftClient client) {
        openMenu(client, menuState.tab);
    }

    public void openMods(MinecraftClient client) {
        openMenu(client, TabBar.TAB_MODS);
    }

    /** Widgets tab — where the "Edit Layout" button lives. */
    public void openWidgets(MinecraftClient client) {
        openMenu(client, TabBar.TAB_WIDGETS);
    }

    public void openHudEditor(MinecraftClient client) {
        client.setScreen(new HudEditor(renderer, themes, animations, hud, this));
    }

    @Listen
    public void onKey(KeyboardEvent event) {
        if (event.action() != KeyboardEvent.Action.PRESS
                || event.key() != GLFW.GLFW_KEY_GRAVE_ACCENT) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.currentScreen == null) {
            openLast(client);
        } else if (client.currentScreen instanceof ClickGui
                || client.currentScreen instanceof HudEditor) {
            client.currentScreen.close();
        }
    }
}
