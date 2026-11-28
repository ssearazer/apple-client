package dev.applelauncher.client.module.impl;

import dev.applelauncher.client.event.Listen;
import dev.applelauncher.client.event.events.Render2DEvent;
import dev.applelauncher.client.event.events.TickEvent;
import dev.applelauncher.client.module.Category;
import dev.applelauncher.client.module.Module;
import dev.applelauncher.client.module.setting.BoolSetting;
import dev.applelauncher.client.module.setting.ColorSetting;
import dev.applelauncher.client.module.setting.FloatSetting;
import dev.applelauncher.client.module.setting.IntSetting;
import dev.applelauncher.client.theme.Color;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/** Damage Numbers: floating damage values above entities you hit. */
public final class DamageNumbersModule extends Module {

    private record Popup(double x, double y, double z, long spawnTick, String text) {
    }

    private final FloatSetting size =
            add(new FloatSetting("Size", "Text scale", 1f, 0.3f, 3f, 0.1f));
    private final IntSetting lifetime =
            add(new IntSetting("Lifetime", "Ticks on screen (20 = 1 s)", 30, 5, 100));
    private final ColorSetting color =
            add(new ColorSetting("Color", "Number color", new Color(0xFFFF5555)));
    private final BoolSetting onlyOwn =
            add(new BoolSetting("Only my hits", "Ignore damage you did not deal", true));
    private final BoolSetting shadow =
            add(new BoolSetting("Shadow", "Text shadow", true));

    private final List<Popup> popups = new ArrayList<>();
    private final Map<Integer, Float> lastHealth = new HashMap<>();
    private final Map<Integer, Long> attacked = new HashMap<>();
    private final Random rng = new Random();

    public DamageNumbersModule() {
        super("Damage Numbers", "Floating damage above targets", Category.RENDER);
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (isEnabled() && world.isClient()) {
                attacked.put(entity.getId(), world.getTime());
            }
            return ActionResult.PASS;
        });
    }

    @Override
    protected void onDisable() {
        popups.clear();
        lastHealth.clear();
        attacked.clear();
    }

    @Listen
    public void onTick(TickEvent event) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) {
            popups.clear();
            lastHealth.clear();
            attacked.clear();
            return;
        }
        long now = mc.world.getTime();
        Set<Integer> seen = new HashSet<>();

        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity living) || e == mc.player) {
                continue;
            }
            int id = e.getId();
            seen.add(id);
            float hp = living.getHealth() + living.getAbsorptionAmount();
            Float prev = lastHealth.put(id, hp);
            if (prev != null && hp < prev - 0.01f) {
                Long t = attacked.get(id);
                boolean own = t != null && now - t <= 10;
                if (!onlyOwn.get() || own) {
                    float dmg = prev - hp;
                    String txt = dmg >= 10 ? String.valueOf(Math.round(dmg))
                            : String.format(Locale.ROOT, "%.1f", dmg).replace(".0", "");
                    popups.add(new Popup(
                            e.getX() + (rng.nextDouble() - 0.5) * 0.6,
                            e.getY() + e.getHeight() + 0.2,
                            e.getZ() + (rng.nextDouble() - 0.5) * 0.6,
                            now, txt));
                }
            }
        }
        lastHealth.keySet().retainAll(seen);
        attacked.values().removeIf(t -> now - t > 40);
        popups.removeIf(p -> now - p.spawnTick() > lifetime.get());
    }

    @Listen
    public void onRender2D(Render2DEvent event) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null || popups.isEmpty()
                || !(event.drawContext() instanceof DrawContext ctx)) {
            return;
        }
        Camera camera = mc.gameRenderer.getCamera();
        Vec3d cam = camera.getCameraPos();
        float yaw = (float) Math.toRadians(camera.getYaw());
        float pitch = (float) Math.toRadians(camera.getPitch());

        // camera basis
        double fx = -Math.sin(yaw) * Math.cos(pitch);
        double fy = -Math.sin(pitch);
        double fz = Math.cos(yaw) * Math.cos(pitch);
        double rx = -Math.cos(yaw);
        double ry = 0;
        double rz = -Math.sin(yaw);
        double ux = ry * fz - rz * fy;
        double uy = rz * fx - rx * fz;
        double uz = rx * fy - ry * fx;

        double tanHalf = Math.tan(Math.toRadians(mc.options.getFov().getValue()) / 2.0);
        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();
        double aspect = (double) w / h;

        long now = mc.world.getTime();
        TextRenderer tr = mc.textRenderer;
        int life = lifetime.get();

        for (Popup p : popups) {
            float age = (now - p.spawnTick()) + event.tickDelta();
            float progress = MathHelper.clamp(age / life, 0f, 1f);
            double rise = 0.8 * (1 - Math.pow(1 - progress, 2));
            double dx = p.x() - cam.x;
            double dy = p.y() + rise - cam.y;
            double dz = p.z() - cam.z;

            double cx = dx * rx + dy * ry + dz * rz;
            double cy = dx * ux + dy * uy + dz * uz;
            double cz = dx * fx + dy * fy + dz * fz;
            if (cz < 0.1) {
                continue;
            }
            double sx = (cx / (cz * tanHalf * aspect) * 0.5 + 0.5) * w;
            double sy = (0.5 - cy / (cz * tanHalf) * 0.5) * h;

            float distScale = (float) MathHelper.clamp(6.0 / cz, 0.6, 2.0);
            float pop = age < 4 ? 1.0f + (1 - age / 4f) * 0.5f : 1.0f;
            float scale = size.get() * distScale * pop;

            float alphaF = progress < 0.7f ? 1f : 1f - (progress - 0.7f) / 0.3f;
            int alpha = MathHelper.clamp((int) (alphaF * 255), 5, 255);
            int argb = (alpha << 24) | (color.get().argb() & 0xFFFFFF);

            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().translate((float) sx, (float) sy);
            ctx.getMatrices().scale(scale, scale);
            ctx.drawText(tr, p.text(), -tr.getWidth(p.text()) / 2, -tr.fontHeight / 2, argb, shadow.get());
            ctx.getMatrices().popMatrix();
        }
    }
}
