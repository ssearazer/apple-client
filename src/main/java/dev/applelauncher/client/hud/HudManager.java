package dev.applelauncher.client.hud;

import com.google.gson.JsonObject;
import dev.applelauncher.client.config.ConfigManager;
import dev.applelauncher.client.config.ConfigSection;
import dev.applelauncher.client.core.Service;
import dev.applelauncher.client.core.ServiceRegistry;
import dev.applelauncher.client.event.EventBus;
import dev.applelauncher.client.event.Listen;
import dev.applelauncher.client.event.events.Render2DEvent;
import dev.applelauncher.client.hud.widget.CoordsWidget;
import dev.applelauncher.client.hud.widget.FpsWidget;
import dev.applelauncher.client.hud.widget.PingWidget;
import dev.applelauncher.client.render.Renderer;
import dev.applelauncher.client.theme.ThemeManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Owns all {@link HudWidget}s: renders enabled ones every overlay frame
 * and persists their layout into the active profile.
 */
public final class HudManager implements Service, ConfigSection {

    private final Map<String, HudWidget> widgets = new LinkedHashMap<>();
    private Renderer renderer;
    private ThemeManager themes;
    /** While the HUD editor is open it takes over rendering. */
    private boolean suspended;

    @Override
    public String name() {
        return "hud-manager";
    }

    @Override
    public void init(ServiceRegistry registry) {
        renderer = registry.get(Renderer.class);
        themes = registry.get(ThemeManager.class);

        register(new FpsWidget());
        register(new CoordsWidget());
        register(new PingWidget());
        register(new dev.applelauncher.client.hud.widget.KeystrokesWidget());
        register(new dev.applelauncher.client.hud.widget.CpsWidget());
        register(new dev.applelauncher.client.hud.widget.SpeedWidget());
        register(new dev.applelauncher.client.hud.widget.ClockWidget());
        register(new dev.applelauncher.client.hud.widget.ServerIpWidget());
        register(new dev.applelauncher.client.hud.widget.ReachWidget());
        register(new dev.applelauncher.client.hud.widget.ArrowCountWidget());
        register(new dev.applelauncher.client.hud.widget.PotCountWidget());
        register(new dev.applelauncher.client.hud.widget.TotemCountWidget());
        register(new dev.applelauncher.client.hud.widget.PotionStatusWidget());
        register(new dev.applelauncher.client.hud.widget.ArmorStatusWidget());

        registry.get(EventBus.class).subscribe(this);
        registry.find(ConfigManager.class).ifPresent(config -> config.attach(this));
    }

    public void register(HudWidget widget) {
        widgets.put(widget.id(), widget);
    }

    public List<HudWidget> all() {
        return new ArrayList<>(widgets.values());
    }

    public void setSuspended(boolean suspended) {
        this.suspended = suspended;
    }

    @Listen
    public void onRender2D(Render2DEvent event) {
        if (suspended || !(event.drawContext() instanceof DrawContext draw)) {
            return;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getDebugHud().shouldShowDebugHud()) {
            return; // stay out of F3's way
        }
        int sw = draw.getScaledWindowWidth();
        int sh = draw.getScaledWindowHeight();
        for (HudWidget widget : widgets.values()) {
            if (!widget.isEnabled()) {
                continue;
            }
            try {
                widget.render(draw, renderer, themes.active(),
                        widget.resolveX(sw), widget.resolveY(sh), event.tickDelta());
            } catch (Throwable t) {
                widget.setEnabled(false);
                org.slf4j.LoggerFactory.getLogger("AppleClient/HUD")
                        .error("Widget '{}' threw during render — disabled.", widget.id(), t);
            }
        }
    }

    // --- persistence -----------------------------------------------------

    @Override
    public String configId() {
        return "hud";
    }

    @Override
    public JsonObject saveConfig() {
        JsonObject json = new JsonObject();
        for (HudWidget widget : widgets.values()) {
            json.add(widget.id(), widget.save());
        }
        return json;
    }

    @Override
    public void loadConfig(JsonObject json) {
        for (HudWidget widget : widgets.values()) {
            if (json.has(widget.id()) && json.get(widget.id()).isJsonObject()) {
                widget.load(json.getAsJsonObject(widget.id()));
            }
        }
    }
}
