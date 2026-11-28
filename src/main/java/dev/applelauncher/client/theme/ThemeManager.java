package dev.applelauncher.client.theme;

import com.google.gson.JsonObject;
import dev.applelauncher.client.config.ConfigSection;
import dev.applelauncher.client.core.Service;
import dev.applelauncher.client.core.ServiceRegistry;
import dev.applelauncher.client.hook.VisualHooks;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Owns the theme catalogue and the active theme. UI components read tokens
 * through {@link #active()} every frame, so switching themes restyles
 * everything immediately; listeners exist for components that cache derived
 * resources (e.g. pre-tinted textures).
 */
public final class ThemeManager implements Service, ConfigSection {

    private final Map<String, Theme> themes = new LinkedHashMap<>();
    private final List<Runnable> listeners = new CopyOnWriteArrayList<>();
    private Theme active;

    @Override
    public String name() {
        return "theme-manager";
    }

    @Override
    public void init(ServiceRegistry registry) {
        register(Theme.appleDark());
        register(Theme.appleLight());
        register(Themes.winter());
        register(Themes.spring());
        register(Themes.summer());
        register(Themes.autumn());
        register(Themes.midnight());
        register(Themes.ocean());
        register(Themes.sunset());
        register(Themes.forest());
        register(Themes.lavender());
        if (active == null) {
            active = themes.get("apple-dark");
        }
        publishPalette();
        // Persist the theme choice; attach also hydrates from the profile.
        registry.find(dev.applelauncher.client.config.ConfigManager.class)
                .ifPresent(config -> config.attach(this));
    }

    public void register(Theme theme) {
        themes.put(theme.id(), theme);
    }

    /** The theme all UI should currently resolve tokens from. Never null after init. */
    public Theme active() {
        return active;
    }

    public List<Theme> all() {
        return new ArrayList<>(themes.values());
    }

    /** Switch by id; unknown ids are ignored so bad configs can't null the theme. */
    public void setActive(String id) {
        Theme theme = themes.get(id);
        if (theme != null && theme != active) {
            active = theme;
            publishPalette();
            listeners.forEach(Runnable::run);
        }
    }

    /** Mirror the active theme into the static palette used by splash / vanilla-screen painters. */
    private void publishPalette() {
        Theme t = active;
        if (t == null) {
            return;
        }
        VisualHooks.bgTop = t.color("surface.raised").argb();
        VisualHooks.bgBottom = t.color("surface.base").argb();
        VisualHooks.dim = t.color("surface.base").withAlpha(0x70).argb();
        VisualHooks.text = t.color("text.primary").argb();
        VisualHooks.muted = t.color("text.secondary").argb();
        VisualHooks.track = t.color("surface.stroke").argb();
        VisualHooks.accent = t.color("accent.primary").argb();
    }

    /** Notified after every theme switch. */
    public void onThemeChanged(Runnable listener) {
        listeners.add(listener);
    }

    // --- persistence -----------------------------------------------------

    @Override
    public String configId() {
        return "theme";
    }

    @Override
    public JsonObject saveConfig() {
        JsonObject json = new JsonObject();
        json.addProperty("active", active != null ? active.id() : "apple-dark");
        return json;
    }

    @Override
    public void loadConfig(JsonObject json) {
        if (json.has("active")) {
            setActive(json.get("active").getAsString());
        }
    }
}
