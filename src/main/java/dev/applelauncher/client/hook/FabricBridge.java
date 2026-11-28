package dev.applelauncher.client.hook;

import dev.applelauncher.client.anim.AnimationEngine;
import dev.applelauncher.client.core.Service;
import dev.applelauncher.client.core.ServiceRegistry;
import dev.applelauncher.client.event.EventBus;
import dev.applelauncher.client.event.events.ChatEvent;
import dev.applelauncher.client.event.events.ConnectionEvent;
import dev.applelauncher.client.event.events.Render2DEvent;
import dev.applelauncher.client.event.events.Render3DEvent;
import dev.applelauncher.client.event.events.TickEvent;
import dev.applelauncher.client.event.events.WorldEvent;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientWorldEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.util.Identifier;

/**
 * Bridges Fabric API callbacks into the Apple Client {@link EventBus}. Game events
 * that Fabric already exposes cleanly are subscribed here; only hooks Fabric
 * does not provide (raw input, packets, screen swaps) use our own mixins.
 */
public final class FabricBridge implements Service {

    private static final Identifier OVERLAY_LAYER = Identifier.of("applelauncherclient", "overlay");

    private EventBus bus;
    private AnimationEngine animations;
    private boolean hadWorld;

    @Override
    public String name() {
        return "fabric-bridge";
    }

    @Override
    public void init(ServiceRegistry registry) {
        bus = registry.get(EventBus.class);
        animations = registry.find(AnimationEngine.class).orElse(null);

        ClientTickEvents.END_CLIENT_TICK.register(client -> bus.post(TickEvent.INSTANCE));

        // Our overlay draws above the whole vanilla HUD; this pass also
        // drives the animation clock so all UI motion is delta-timed.
        HudElementRegistry.addLast(OVERLAY_LAYER, (context, tickCounter) -> {
            if (animations != null) {
                animations.tickFrame();
            }
            bus.post(new Render2DEvent(context, tickCounter.getTickProgress(true)));
        });

        WorldRenderEvents.AFTER_ENTITIES.register(context ->
                bus.post(new Render3DEvent(context, 0f)));

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) {
                bus.post(new ChatEvent(message.getString()));
            }
        });
        ClientReceiveMessageEvents.CHAT.register((message, signed, sender, params, timestamp) ->
                bus.post(new ChatEvent(message.getString())));

        // World load/unload derived from the world-change callback: null world
        // means we left to the menu, non-null means a (new) world is active.
        ClientWorldEvents.AFTER_CLIENT_WORLD_CHANGE.register((client, world) -> {
            if (hadWorld) {
                bus.post(new WorldEvent(WorldEvent.State.UNLOAD));
            }
            hadWorld = world != null;
            if (hadWorld) {
                bus.post(new WorldEvent(WorldEvent.State.LOAD));
            }
        });

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) ->
                bus.post(new ConnectionEvent(ConnectionEvent.State.JOIN)));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
                bus.post(new ConnectionEvent(ConnectionEvent.State.DISCONNECT)));
    }
}
