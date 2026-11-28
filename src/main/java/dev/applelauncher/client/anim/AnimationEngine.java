package dev.applelauncher.client.anim;

import dev.applelauncher.client.core.Service;
import dev.applelauncher.client.core.ServiceRegistry;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Frame clock + registry for animated values.
 *
 * <p>The render loop calls {@link #tickFrame()} once per frame; every
 * registered {@link AnimatedValue} is advanced by the measured wall-clock
 * delta. Values are held weakly-by-contract: owners must {@link #release}
 * what they {@link #track} (UI components do this on dispose).</p>
 */
public final class AnimationEngine implements Service {

    private final Set<AnimatedValue> tracked = ConcurrentHashMap.newKeySet();
    private long lastFrameNanos = -1;
    private float lastDelta;

    @Override
    public String name() {
        return "animation-engine";
    }

    @Override
    public void init(ServiceRegistry registry) {
    }

    /** Register a value to be advanced automatically each frame. */
    public AnimatedValue track(AnimatedValue value) {
        tracked.add(value);
        return value;
    }

    /** Convenience: create and track in one call. */
    public AnimatedValue create(float initial) {
        return track(new AnimatedValue(initial));
    }

    /** Stop advancing a value (call when its owner is disposed). */
    public void release(AnimatedValue value) {
        tracked.remove(value);
    }

    /**
     * Advance the clock and every tracked value. Called once per frame by
     * the render hook, before any Apple Client drawing.
     */
    public void tickFrame() {
        long now = System.nanoTime();
        if (lastFrameNanos < 0) {
            lastFrameNanos = now;
            return;
        }
        // Clamp: a 5s freeze should not fast-forward animations by 5s.
        float dt = Math.min((now - lastFrameNanos) / 1_000_000_000f, 0.1f);
        lastFrameNanos = now;
        lastDelta = dt;
        for (AnimatedValue value : tracked) {
            value.update(dt);
        }
    }

    /** Seconds elapsed between the two most recent frames. */
    public float deltaSeconds() {
        return lastDelta;
    }
}
