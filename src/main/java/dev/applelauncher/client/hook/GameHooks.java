package dev.applelauncher.client.hook;

import dev.applelauncher.client.core.AppleClient;
import dev.applelauncher.client.event.EventBus;
import dev.applelauncher.client.event.events.GuiOpenEvent;
import dev.applelauncher.client.event.events.KeyboardEvent;
import dev.applelauncher.client.event.events.MouseEvent;
import dev.applelauncher.client.event.events.PacketEvent;
import org.lwjgl.glfw.GLFW;

/**
 * Static funnel between game-side hooks (mixins) and the Apple Client event bus.
 *
 * <p>Mixins cannot participate in dependency injection, so this is the one
 * deliberate static seam in the architecture. Every method degrades to a
 * no-op when the kernel is not booted, so a failed boot leaves the game
 * untouched.</p>
 */
public final class GameHooks {

    private GameHooks() {
    }

    private static EventBus bus() {
        AppleClient kernel = AppleClient.get();
        if (kernel == null) {
            return null;
        }
        return kernel.services().find(EventBus.class).orElse(null);
    }

    /** @return true if the event was cancelled and the input should be swallowed. */
    public static boolean fireMouseButton(int button, int glfwAction) {
        EventBus bus = bus();
        if (bus == null) {
            return false;
        }
        MouseEvent.Action action = glfwAction == GLFW.GLFW_PRESS ? MouseEvent.Action.PRESS : MouseEvent.Action.RELEASE;
        return bus.post(new MouseEvent(action, button, 0, 0, 0)).isCancelled();
    }

    public static boolean fireMouseScroll(double delta) {
        EventBus bus = bus();
        if (bus == null) {
            return false;
        }
        return bus.post(new MouseEvent(MouseEvent.Action.SCROLL, -1, 0, 0, delta)).isCancelled();
    }

    public static void fireMouseMove(double x, double y) {
        EventBus bus = bus();
        if (bus != null) {
            bus.post(new MouseEvent(MouseEvent.Action.MOVE, -1, x, y, 0));
        }
    }

    public static boolean fireKey(int key, int scancode, int modifiers, int glfwAction) {
        EventBus bus = bus();
        if (bus == null) {
            return false;
        }
        KeyboardEvent.Action action = switch (glfwAction) {
            case GLFW.GLFW_PRESS -> KeyboardEvent.Action.PRESS;
            case GLFW.GLFW_REPEAT -> KeyboardEvent.Action.REPEAT;
            default -> KeyboardEvent.Action.RELEASE;
        };
        return bus.post(new KeyboardEvent(action, key, scancode, modifiers)).isCancelled();
    }

    public static boolean firePacketSend(Object packet) {
        EventBus bus = bus();
        if (bus == null) {
            return false;
        }
        return bus.post(new PacketEvent(PacketEvent.Direction.SEND, packet)).isCancelled();
    }

    public static boolean firePacketReceive(Object packet) {
        EventBus bus = bus();
        if (bus == null) {
            return false;
        }
        return bus.post(new PacketEvent(PacketEvent.Direction.RECEIVE, packet)).isCancelled();
    }

    public static boolean fireGuiOpen(Object screen) {
        EventBus bus = bus();
        if (bus == null) {
            return false;
        }
        return bus.post(new GuiOpenEvent(screen)).isCancelled();
    }

    // --- screen replacement (custom main menu) ---------------------------

    /** Installed by GuiService; maps an incoming screen to a replacement. */
    private static volatile java.util.function.UnaryOperator<Object> screenReplacer;

    public static void setScreenReplacer(java.util.function.UnaryOperator<Object> replacer) {
        screenReplacer = replacer;
    }

    /** Give registered replacers a chance to swap the screen (e.g. TitleScreen -> MainMenu). */
    @SuppressWarnings("unchecked")
    public static <T> T replaceScreen(T screen) {
        java.util.function.UnaryOperator<Object> replacer = screenReplacer;
        if (replacer == null) {
            return screen;
        }
        try {
            return (T) replacer.apply(screen);
        } catch (Throwable t) {
            return screen; // never let a cosmetic swap break navigation
        }
    }
}
