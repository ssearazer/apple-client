package dev.applelauncher.client.module.impl;

import dev.applelauncher.client.event.Listen;
import dev.applelauncher.client.event.events.Render2DEvent;
import dev.applelauncher.client.event.events.TickEvent;
import dev.applelauncher.client.lang.Lang;
import dev.applelauncher.client.module.Category;
import dev.applelauncher.client.module.Module;
import dev.applelauncher.client.module.setting.BoolSetting;
import dev.applelauncher.client.module.setting.IntSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;

import java.util.EnumMap;
import java.util.Map;

/**
 * Durability Alert: when a held item or armor piece drops below the chosen durability,
 * the screen edges pulse red and a large warning shows in the middle. Re-arms after repair.
 */
public final class DurabilityAlertModule extends Module {

    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND,
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
    };

    private final IntSetting threshold =
            add(new IntSetting("Threshold", "Warn below this durability, %", 10, 1, 50));
    private final IntSetting duration =
            add(new IntSetting("Duration", "Seconds the warning stays", 4, 1, 10));
    private final BoolSetting armor =
            add(new BoolSetting("Armor", "Also watch armor pieces", true));
    private final BoolSetting offhand =
            add(new BoolSetting("Offhand", "Also watch the offhand item", false));

    /** Slots already warned about; cleared when the item is repaired or swapped. */
    private final Map<EquipmentSlot, ItemStack> warned = new EnumMap<>(EquipmentSlot.class);

    private String alertItem = "";
    private int alertPercent;
    private long alertStart = -1;

    public DurabilityAlertModule() {
        super("Durability Alert", "Warn before gear breaks", Category.UTILITY);
    }

    @Override
    protected void onDisable() {
        warned.clear();
        alertStart = -1;
    }

    @Listen
    public void onTick(TickEvent event) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.player.age % 5 != 0) {
            return;
        }
        for (EquipmentSlot slot : SLOTS) {
            boolean isArmor = slot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR;
            if ((isArmor && !armor.get()) || (slot == EquipmentSlot.OFFHAND && !offhand.get())) {
                continue;
            }
            ItemStack stack = client.player.getEquippedStack(slot);
            if (stack.isEmpty() || !stack.isDamageable()) {
                warned.remove(slot);
                continue;
            }
            int max = stack.getMaxDamage();
            int left = max - stack.getDamage();
            boolean low = left * 100 < max * threshold.get();
            if (!low) {
                warned.remove(slot);
            } else if (warned.get(slot) == null || !ItemStack.areItemsEqual(warned.get(slot), stack)) {
                warned.put(slot, stack.copy());
                alertItem = stack.getName().getString();
                alertPercent = Math.max(0, left * 100 / max);
                alertStart = System.currentTimeMillis();
            }
        }
    }

    @Listen
    public void onRender2D(Render2DEvent event) {
        if (alertStart < 0 || !(event.drawContext() instanceof DrawContext ctx)) {
            return;
        }
        long elapsed = System.currentTimeMillis() - alertStart;
        long total = duration.get() * 1000L;
        if (elapsed > total) {
            alertStart = -1;
            return;
        }
        // Fade in 150 ms, fade out over the last 600 ms, pulse in between.
        float fade = Math.min(1f, Math.min(elapsed / 150f, (total - elapsed) / 600f));
        float pulse = 0.8f + 0.2f * (float) Math.sin(elapsed / 110.0);
        float k = Math.max(0f, fade) * pulse;

        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();

        // Red glow on both sides (and a lighter one top/bottom): stacked strips, fading inwards.
        int steps = 36;
        float sideW = w * 0.14f;
        float edgeH = h * 0.10f;
        for (int i = 0; i < steps; i++) {
            float t = 1f - i / (float) steps;
            int a = (int) (255 * 0.85f * t * t * k);
            if (a <= 0) {
                continue;
            }
            int argb = (a << 24) | 0xFF1010;
            int x0 = (int) (sideW * i / steps);
            int x1 = (int) (sideW * (i + 1) / steps);
            ctx.fill(x0, 0, x1, h, argb);
            ctx.fill(w - x1, 0, w - x0, h, argb);
            int ta = (int) (a * 0.5f);
            int targb = (ta << 24) | 0xFF1010;
            int y0 = (int) (edgeH * i / steps);
            int y1 = (int) (edgeH * (i + 1) / steps);
            ctx.fill(0, y0, w, y1, targb);
            ctx.fill(0, h - y1, w, h - y0, targb);
        }

        // Big warning text.
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        int alpha = Math.max(5, Math.min(255, (int) (255 * Math.max(0f, fade))));
        drawBig(ctx, tr, Lang.tr("DURABILITY LOW!"), w / 2f, h * 0.30f, 3.2f, (alpha << 24) | 0xFF3030);
        drawBig(ctx, tr, Lang.tr(alertItem) + ": " + alertPercent + "%", w / 2f, h * 0.30f + 34, 1.8f,
                (alpha << 24) | 0xFFFFFF);
    }

    private static void drawBig(DrawContext ctx, TextRenderer tr, String text, float cx, float cy,
                                float scale, int argb) {
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(cx, cy);
        ctx.getMatrices().scale(scale, scale);
        ctx.drawText(tr, text, -tr.getWidth(text) / 2, -tr.fontHeight / 2, argb, true);
        ctx.getMatrices().popMatrix();
    }
}
