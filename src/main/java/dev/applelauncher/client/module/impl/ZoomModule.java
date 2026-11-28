package dev.applelauncher.client.module.impl;

import dev.applelauncher.client.event.Listen;
import dev.applelauncher.client.event.Priority;
import dev.applelauncher.client.event.events.KeyboardEvent;
import dev.applelauncher.client.event.events.MouseEvent;
import dev.applelauncher.client.hook.VisualHooks;
import dev.applelauncher.client.module.Category;
import dev.applelauncher.client.module.Module;
import dev.applelauncher.client.module.setting.BoolSetting;
import dev.applelauncher.client.module.setting.FloatSetting;
import dev.applelauncher.client.module.setting.KeybindSetting;
import org.lwjgl.glfw.GLFW;

/**
 * Zoom (OptiFine-style): hold the zoom key to magnify; scroll adjusts the
 * level while held. Smoothly interpolated via the module's own spring so
 * the FOV glides instead of snapping.
 */
public final class ZoomModule extends Module {

    private final FloatSetting strength =
            add(new FloatSetting("Strength", "Zoom magnification", 4f, 2f, 10f, 0.5f));
    private final BoolSetting scrollAdjust =
            add(new BoolSetting("Scroll to adjust", "Mouse wheel changes zoom while held", true));
    private final KeybindSetting zoomKey =
            add(new KeybindSetting("Zoom key", "Hold to zoom", GLFW.GLFW_KEY_C));

    private boolean holding;
    private float level;

    public ZoomModule() {
        super("Zoom", "Hold a key to zoom your view", Category.RENDER);
        setEnabled(true);
        activation().snapTo(1f);
    }

    @Listen(priority = Priority.HIGH)
    public void onKey(KeyboardEvent event) {
        if (!zoomKey.isBound() || event.key() != zoomKey.get()) {
            return;
        }
        if (event.action() == KeyboardEvent.Action.PRESS) {
            holding = true;
            level = strength.get();
        } else if (event.action() == KeyboardEvent.Action.RELEASE) {
            holding = false;
        }
        apply();
    }

    @Listen(priority = Priority.HIGH)
    public void onScroll(MouseEvent event) {
        if (holding && scrollAdjust.get() && event.action() == MouseEvent.Action.SCROLL) {
            level = Math.max(1.5f, Math.min(20f, level + (float) event.scrollDelta()));
            apply();
            event.cancel(); // don't switch hotbar slot while zooming
        }
    }

    private void apply() {
        VisualHooks.zoomFactor = holding ? 1f / level : 1f;
    }

    @Override
    protected void onDisable() {
        holding = false;
        VisualHooks.zoomFactor = 1f;
    }
}
