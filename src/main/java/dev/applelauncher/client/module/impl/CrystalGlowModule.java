package dev.applelauncher.client.module.impl;

import dev.applelauncher.client.module.setting.BoolSetting;
import dev.applelauncher.client.module.setting.IntSetting;

import java.lang.reflect.Field;

/**
 * Crystal Glow: glow, bloom and overlays on end crystals. The mod's own settings screen needs
 * YACL, so the useful switches are exposed here and written straight into its live config.
 */
public final class CrystalGlowModule extends ExternalMod {

    private final BoolSetting bloom =
            add(new BoolSetting("Bloom", "Soft glow around the crystal core", true));
    private final IntSetting intensity =
            add(new IntSetting("Bloom intensity", "Bloom strength", 175, 0, 300));
    private final IntSetting spread =
            add(new IntSetting("Bloom spread", "Bloom size", 11, 1, 50));
    private final BoolSetting gateway =
            add(new BoolSetting("Gateway overlay", "Animated End Gateway look", true));
    private final BoolSetting portal =
            add(new BoolSetting("Portal overlay", "Animated Nether Portal look", false));
    private final BoolSetting glint =
            add(new BoolSetting("Glint", "Enchant glint on the crystal", false));

    public CrystalGlowModule() {
        super("Crystal Glow", "Glow and bloom on end crystals", "crystalglow");
        Runnable resync = () -> {
            if (isEnabled()) {
                sync();
            }
        };
        bloom.onChange(v -> resync.run());
        intensity.onChange(v -> resync.run());
        spread.onChange(v -> resync.run());
        gateway.onChange(v -> resync.run());
        portal.onChange(v -> resync.run());
        glint.onChange(v -> resync.run());
    }

    @Override
    protected void apply(boolean on) throws Throwable {
        Object config = cls("me.cutebow.crystalfx.config.CrystalFXConfigManager").getMethod("get").invoke(null);
        config.getClass().getField("enabled").setBoolean(config, on);
        if (!on) {
            return;
        }
        for (String part : new String[] {"core", "glass"}) {
            Object p = config.getClass().getField(part).get(config);
            boolean core = part.equals("core");
            setBool(p, "naturalCoreBloomEnabled", core && bloom.get());
            setBool(p, "glintBloomEnabled", !core && bloom.get());
            setInt(p, "naturalCoreBloomIntensity", intensity.get());
            setInt(p, "naturalCoreBloomSpread", spread.get());
            setInt(p, "glintBloomIntensity", intensity.get());
            setInt(p, "glintBloomSpread", spread.get());
            setBool(p, "endGatewayEffectEnabled", gateway.get());
            setBool(p, "netherPortalEffectEnabled", portal.get());
            setBool(p, "glintEnabled", glint.get());
        }
        // Let the mod normalise/clamp what we wrote.
        try {
            cls("me.cutebow.crystalfx.config.CrystalFXConfigManager")
                    .getMethod("sanitize", config.getClass()).invoke(null, config);
        } catch (Throwable ignored) {
        }
    }

    private static void setBool(Object target, String name, boolean v) {
        try {
            target.getClass().getField(name).setBoolean(target, v);
        } catch (ReflectiveOperationException ignored) {
        }
    }

    private static void setInt(Object target, String name, int v) {
        try {
            Field f = target.getClass().getField(name);
            f.setInt(target, v);
        } catch (ReflectiveOperationException ignored) {
        }
    }
}
