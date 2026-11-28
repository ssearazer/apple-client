package dev.applelauncher.client.anim;

/**
 * A single animated float driven by wall-clock delta time, so motion speed
 * is identical at 30 FPS and 300 FPS.
 *
 * <p>Two modes:</p>
 * <ul>
 *   <li><b>Tween</b> — {@link #animateTo(float, float, Easing)} runs a fixed
 *   duration curve from the current value to the target.</li>
 *   <li><b>Spring</b> — {@link #springTo(float)} critically-damped spring
 *   toward the target; retargeting mid-flight keeps velocity, which is what
 *   makes hover/press interactions feel alive.</li>
 * </ul>
 *
 * <p>Call {@link #update(float)} once per frame with seconds elapsed.</p>
 */
public final class AnimatedValue {

    private enum Mode { IDLE, TWEEN, SPRING }

    private Mode mode = Mode.IDLE;
    private float value;
    private float target;

    // Tween state
    private float tweenFrom;
    private float tweenDuration;
    private float tweenElapsed;
    private Easing easing = Easing.CUBIC_OUT;

    // Spring state
    private float velocity;
    private float stiffness = 320f;
    private float damping = 34f;

    public AnimatedValue(float initial) {
        this.value = initial;
        this.target = initial;
    }

    /** Current interpolated value. */
    public float get() {
        return value;
    }

    /** Where the animation is heading. */
    public float target() {
        return target;
    }

    /** Jump instantly, killing any running animation. */
    public void snapTo(float v) {
        this.value = v;
        this.target = v;
        this.velocity = 0;
        this.mode = Mode.IDLE;
    }

    /** Tween to {@code target} over {@code durationSeconds} with {@code easing}. */
    public void animateTo(float target, float durationSeconds, Easing easing) {
        if (durationSeconds <= 0) {
            snapTo(target);
            return;
        }
        this.tweenFrom = value;
        this.target = target;
        this.tweenDuration = durationSeconds;
        this.tweenElapsed = 0;
        this.easing = easing;
        this.mode = Mode.TWEEN;
    }

    /** Spring toward {@code target}, keeping current velocity if already moving. */
    public void springTo(float target) {
        this.target = target;
        this.mode = Mode.SPRING;
    }

    /** Tune the spring (stiffness ~100-600, damping ~10-50). */
    public AnimatedValue spring(float stiffness, float damping) {
        this.stiffness = stiffness;
        this.damping = damping;
        return this;
    }

    /** True while a tween or spring is still moving the value. */
    public boolean isAnimating() {
        return mode != Mode.IDLE;
    }

    /** Advance by {@code dt} seconds. */
    public void update(float dt) {
        switch (mode) {
            case TWEEN -> {
                tweenElapsed += dt;
                float t = Math.min(1f, tweenElapsed / tweenDuration);
                value = tweenFrom + (target - tweenFrom) * easing.apply(t);
                if (t >= 1f) {
                    value = target;
                    mode = Mode.IDLE;
                }
            }
            case SPRING -> {
                // Semi-implicit Euler; clamp dt so a lag spike can't explode the sim.
                float step = Math.min(dt, 1f / 30f);
                float force = (target - value) * stiffness - velocity * damping;
                velocity += force * step;
                value += velocity * step;
                if (Math.abs(target - value) < 0.0005f && Math.abs(velocity) < 0.0005f) {
                    value = target;
                    velocity = 0;
                    mode = Mode.IDLE;
                }
            }
            case IDLE -> {
            }
        }
    }
}
