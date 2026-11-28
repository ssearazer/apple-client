package dev.applelauncher.client.module.impl;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Hold My Items: first-person hand animations.
 *
 * <p>The mod ships its animation pack as an always-enabled built-in resource pack, so the pack
 * itself cannot be switched off (and toggling it would force a resource reload). The animations
 * are produced by Lua script caches that each start with {@code if (!canRun) return;}, so the
 * module flips that flag instead: instant, no resource reload, vanilla hands when off.</p>
 *
 * <p>The mod rebuilds those caches whenever resources reload (F3+T, resource pack change, ...),
 * which resets the flag to {@code true}; while the module is off it is therefore re-applied every
 * client tick.</p>
 */
public final class HoldMyItemsModule extends ExternalMod {

    private static final String HOLDER = "com.holdmylua.source.lua_runtime.ScriptHolder";
    private static final String[] CACHES = {
            "handScriptCache", "handRelativeScriptCache", "itemScriptCache", "itemModelCache"
    };

    private final Map<Class<?>, Field> canRunFields = new HashMap<>();
    /** True once we forced the scripts off, so enabling only undoes our own change. */
    private boolean suppressed;
    private boolean broken;

    public HoldMyItemsModule() {
        super("Hold My Items", "First-person hands and animations", "holdmyitems");
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (!isEnabled() && !broken && present()) {
                try {
                    setRunnable(false);
                } catch (Throwable t) {
                    broken = true;
                    LOG.warn("Could not keep 'Hold My Items' switched off", t);
                }
            }
        });
    }

    @Override
    protected void apply(boolean on) throws Throwable {
        if (on && !suppressed) {
            return;
        }
        setRunnable(on);
    }

    private void setRunnable(boolean run) throws ReflectiveOperationException {
        Class<?> holder = cls(HOLDER);
        for (String name : CACHES) {
            Object cache = holder.getField(name).get(null);
            if (cache == null) {
                continue; // scripts not loaded yet; the tick hook catches them later
            }
            canRun(cache.getClass()).setBoolean(cache, run);
        }
        suppressed = !run;
    }

    private Field canRun(Class<?> type) throws NoSuchFieldException {
        Field field = canRunFields.get(type);
        if (field == null) {
            field = type.getDeclaredField("canRun");
            field.setAccessible(true);
            canRunFields.put(type, field);
        }
        return field;
    }
}
