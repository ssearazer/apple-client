package dev.applelauncher.client.module;

import com.google.gson.JsonObject;
import dev.applelauncher.client.anim.AnimationEngine;
import dev.applelauncher.client.config.ConfigManager;
import dev.applelauncher.client.config.ConfigSection;
import dev.applelauncher.client.core.Service;
import dev.applelauncher.client.core.ServiceRegistry;
import dev.applelauncher.client.event.EventBus;
import dev.applelauncher.client.event.Listen;
import dev.applelauncher.client.event.events.KeyboardEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * Registry and lifecycle owner for all {@link Module}s: registration,
 * keybind toggling, search, and profile persistence.
 */
public final class ModuleManager implements Service, ConfigSection {

    private final Map<String, Module> modules = new LinkedHashMap<>();
    private EventBus bus;

    @Override
    public String name() {
        return "module-manager";
    }

    @Override
    public void init(ServiceRegistry registry) {
        bus = registry.get(EventBus.class);
        AnimationEngine animations = registry.find(AnimationEngine.class).orElse(null);

        registerBuiltins(registry);

        for (Module module : modules.values()) {
            module.bindBus(bus);
            if (module.isEnabled()) {
                bus.subscribe(module);
            }
            if (animations != null) {
                animations.track(module.activation());
            }
        }

        // Keybind toggling listens on the manager itself.
        bus.subscribe(this);

        // Persistence: attach after modules exist so restore hits real objects.
        registry.find(ConfigManager.class).ifPresent(config -> config.attach(this));
    }

    /** Built-in modules register here as features land. */
    private void registerBuiltins(ServiceRegistry registry) {
        register(new dev.applelauncher.client.module.impl.FullbrightModule());
        register(new dev.applelauncher.client.module.impl.ZoomModule());
        register(new dev.applelauncher.client.module.impl.CrosshairModule());
        register(new dev.applelauncher.client.module.impl.FreelookModule());
        register(new dev.applelauncher.client.module.impl.NoHurtCamModule());
        register(new dev.applelauncher.client.module.impl.TimeChangerModule());
        register(new dev.applelauncher.client.module.impl.ToggleSprintModule());
        register(new dev.applelauncher.client.module.impl.ToggleSneakModule());
        register(new dev.applelauncher.client.module.impl.DynamicFpsModule());
        register(new dev.applelauncher.client.module.impl.PerformanceModule());
        register(new dev.applelauncher.client.module.impl.ParticleLimitModule());
        register(new dev.applelauncher.client.module.impl.EntityCullModule());
        register(new dev.applelauncher.client.module.impl.DurabilityAlertModule());
        register(new dev.applelauncher.client.module.impl.DamageNumbersModule());
        register(new dev.applelauncher.client.module.impl.WaveyCapesModule());
        register(new dev.applelauncher.client.module.impl.HoldMyItemsModule());
        register(new dev.applelauncher.client.module.impl.HitParticlesModule());
        register(new dev.applelauncher.client.module.impl.CrystalGlowModule());
        registry.find(dev.applelauncher.client.theme.ThemeManager.class).ifPresent(themes -> {
            var appearance = new dev.applelauncher.client.module.impl.AppearanceModule(themes);
            register(appearance);
            register(new dev.applelauncher.client.module.impl.SeasonsModule(appearance));
        });
        register(new dev.applelauncher.client.module.impl.InterfaceModule());
    }

    public void register(Module module) {
        modules.put(module.id(), module);
    }

    public List<Module> all() {
        return new ArrayList<>(modules.values());
    }

    public Optional<Module> byId(String id) {
        return Optional.ofNullable(modules.get(id));
    }

    public List<Module> byCategory(Category category) {
        return modules.values().stream()
                .filter(m -> m.category() == category)
                .toList();
    }

    /** Case-insensitive fuzzy search over name and description, best first. */
    public List<Module> search(String query) {
        String q = query.toLowerCase(Locale.ROOT).trim();
        if (q.isEmpty()) {
            return all();
        }
        record Scored(Module module, int score) {
        }
        List<Scored> scored = new ArrayList<>();
        for (Module module : modules.values()) {
            String moduleName = module.displayName().toLowerCase(Locale.ROOT);
            int score;
            if (moduleName.startsWith(q)) {
                score = 3;
            } else if (moduleName.contains(q)) {
                score = 2;
            } else if (module.description().toLowerCase(Locale.ROOT).contains(q)) {
                score = 1;
            } else {
                continue;
            }
            scored.add(new Scored(module, score));
        }
        return scored.stream()
                .sorted(Comparator.comparingInt((Scored s) -> s.score()).reversed())
                .map(Scored::module)
                .toList();
    }

    @Listen
    public void onKey(KeyboardEvent event) {
        if (event.action() != KeyboardEvent.Action.PRESS) {
            return;
        }
        for (Module module : modules.values()) {
            if (module.keybind().isBound() && module.keybind().get() == event.key()) {
                module.toggle();
            }
        }
    }

    // --- persistence -----------------------------------------------------

    @Override
    public String configId() {
        return "modules";
    }

    @Override
    public JsonObject saveConfig() {
        JsonObject json = new JsonObject();
        for (Module module : modules.values()) {
            json.add(module.id(), module.saveState());
        }
        return json;
    }

    @Override
    public void loadConfig(JsonObject json) {
        for (Module module : modules.values()) {
            if (json.has(module.id()) && json.get(module.id()).isJsonObject()) {
                module.loadState(json.getAsJsonObject(module.id()));
            }
        }
    }
}
