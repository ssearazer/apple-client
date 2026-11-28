package dev.applelauncher.client.event;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a public method as an event listener. The method must take exactly
 * one parameter whose type extends {@link Event}; the parameter type decides
 * which events the method receives.
 *
 * <pre>{@code
 * @Listen(priority = Priority.HIGH)
 * public void onTick(TickEvent event) { ... }
 * }</pre>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Listen {

    /** Higher priority listeners run first. */
    Priority priority() default Priority.NORMAL;

    /** If true, the listener still receives events already cancelled upstream. */
    boolean receiveCancelled() default false;
}
