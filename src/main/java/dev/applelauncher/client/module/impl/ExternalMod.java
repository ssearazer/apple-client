package dev.applelauncher.client.module.impl;

import dev.applelauncher.client.module.Category;
import dev.applelauncher.client.module.Module;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Render module backed by a bundled third-party Fabric mod (nested jar).
 * The mod is reached through reflection only, so Apple Client has no compile-time
 * dependency on it and keeps working if the nested mod is missing or changes.
 * The module state is pushed into the mod on startup and on every toggle/setting change.
 */
abstract class ExternalMod extends Module {

    protected static final Logger LOG = LoggerFactory.getLogger("AppleClient/External");

    private final String modId;

    protected ExternalMod(String name, String description, String modId) {
        super(name, description, Category.RENDER);
        this.modId = modId;
        // After every mod initialised and our config is restored: sync once (covers "off" at startup).
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> sync());
    }

    /** Push the current on/off state into the wrapped mod. */
    protected abstract void apply(boolean on) throws Throwable;

    protected final boolean present() {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    protected final void sync() {
        if (!present()) {
            net.minecraft.client.MinecraftClient mc = net.minecraft.client.MinecraftClient.getInstance();
            if (isEnabled() && mc != null && mc.player != null) {
                mc.player.sendMessage(net.minecraft.text.Text.literal(
                        "[Apple Client] " + displayName() + ": bundled mod '" + modId + "' is not loaded"), false);
            }
            return;
        }
        try {
            apply(isEnabled());
            LOG.info("'{}' applied: {}", displayName(), isEnabled() ? "on" : "off");
        } catch (Throwable t) {
            LOG.warn("Could not apply state of '{}'", displayName(), t);
            net.minecraft.client.MinecraftClient mc = net.minecraft.client.MinecraftClient.getInstance();
            if (isEnabled() && mc != null && mc.player != null) {
                mc.player.sendMessage(net.minecraft.text.Text.literal(
                        "[Apple Client] " + displayName() + ": " + t), false);
            }
        }
    }

    protected static Class<?> cls(String name) throws ClassNotFoundException {
        return Class.forName(name, true, ExternalMod.class.getClassLoader());
    }

    @Override
    protected void onEnable() {
        sync();
    }

    @Override
    protected void onDisable() {
        sync();
    }
}
