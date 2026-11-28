package dev.applelauncher.client.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * The AppleClient kernel: owns the {@link ServiceRegistry}, boots every subsystem
 * under a crash guard, and exposes the single accessor the rest of the mod
 * uses to reach services.
 *
 * <p>Failure policy: a service that throws during {@code init} is logged,
 * evicted from the registry, and the boot continues. The game must never
 * crash because an Apple Client subsystem failed.</p>
 */
public final class AppleClient {

    private static final Logger LOGGER = LoggerFactory.getLogger("AppleClient");

    private static volatile AppleClient instance;

    private final ServiceRegistry registry = new ServiceRegistry();
    private final List<Service> started = new ArrayList<>();

    private AppleClient() {
    }

    /** Boot the kernel. Called once from the Fabric entrypoint. */
    public static void boot() {
        if (instance != null) {
            LOGGER.warn("boot() called twice — ignoring.");
            return;
        }
        AppleClient kernel = new AppleClient();
        instance = kernel;
        kernel.registerServices();
        kernel.initServices();
        Runtime.getRuntime().addShutdownHook(new Thread(kernel::shutdownServices, "appleclient-shutdown"));
        LOGGER.info("AppleClient kernel online — {} service(s) running.", kernel.started.size());
    }

    /** The running kernel, or null if boot failed/never happened. */
    public static AppleClient get() {
        return instance;
    }

    public ServiceRegistry services() {
        return registry;
    }

    /**
     * Registration point for all subsystems. Order matters: services are
     * initialised top-to-bottom, so lower entries may depend on higher ones.
     */
    private void registerServices() {
        // event bus -> config -> themes -> animation -> render -> fonts ->
        // input/keybinds -> modules -> UI -> HUD -> notifications -> commands.
        registry.register(dev.applelauncher.client.event.EventBus.class,
                new dev.applelauncher.client.event.EventBus());
        registry.register(dev.applelauncher.client.config.ConfigManager.class,
                new dev.applelauncher.client.config.ConfigManager());
        registry.register(dev.applelauncher.client.theme.ThemeManager.class,
                new dev.applelauncher.client.theme.ThemeManager());
        registry.register(dev.applelauncher.client.anim.AnimationEngine.class,
                new dev.applelauncher.client.anim.AnimationEngine());
        registry.register(dev.applelauncher.client.render.Renderer.class,
                new dev.applelauncher.client.render.Renderer());
        registry.register(dev.applelauncher.client.font.FontManager.class,
                new dev.applelauncher.client.font.FontManager());
        registry.register(dev.applelauncher.client.module.ModuleManager.class,
                new dev.applelauncher.client.module.ModuleManager());
        registry.register(dev.applelauncher.client.hud.HudManager.class,
                new dev.applelauncher.client.hud.HudManager());
        registry.register(dev.applelauncher.client.gui.GuiService.class,
                new dev.applelauncher.client.gui.GuiService());
        registry.register(dev.applelauncher.client.hook.FabricBridge.class,
                new dev.applelauncher.client.hook.FabricBridge());
    }

    private void initServices() {
        for (Map.Entry<Class<?>, Service> entry : registry.entries()) {
            Service service = entry.getValue();
            try {
                service.init(registry);
                started.add(service);
                LOGGER.info("Service '{}' initialised.", service.name());
            } catch (Throwable t) {
                registry.evict(entry.getKey());
                LOGGER.error("Service '{}' failed to initialise — running without it.", service.name(), t);
            }
        }
    }

    private void shutdownServices() {
        for (int i = started.size() - 1; i >= 0; i--) {
            Service service = started.get(i);
            try {
                service.shutdown();
            } catch (Throwable t) {
                LOGGER.error("Service '{}' failed to shut down cleanly.", service.name(), t);
            }
        }
    }
}
