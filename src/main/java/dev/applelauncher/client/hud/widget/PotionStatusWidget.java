package dev.applelauncher.client.hud.widget;

import dev.applelauncher.client.hud.HudWidget;
import dev.applelauncher.client.render.Renderer;
import dev.applelauncher.client.theme.Color;
import dev.applelauncher.client.theme.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.util.StringHelper;

import java.util.Collection;

/** Active potion effects with remaining time. */
public final class PotionStatusWidget extends HudWidget {

    public PotionStatusWidget() {
        super("potion-status", "Potion Status");
        defaultPlacement(Anchor.TOP_RIGHT, 10, 202);
        setEnabled(false);
    }

    @Override
    public void render(DrawContext draw, Renderer renderer, Theme theme,
                       float x, float y, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        Collection<StatusEffectInstance> effects =
                client.player != null ? client.player.getStatusEffects() : java.util.List.of();

        float rowH = 14;
        float pad = 6;
        float w = 118;
        float h = effects.isEmpty() ? 22 : pad * 2 + effects.size() * rowH;
        measured(w, h);

        renderer.roundedRect(draw, x, y, w, h, 5f, theme.color("surface.raised").fade(0.85f));
        renderer.roundedOutline(draw, x, y, w, h, 5f, 1f, theme.color("surface.stroke").fade(0.6f));

        if (effects.isEmpty()) {
            renderer.text(draw, "No effects", x + pad + 2, y + (h - renderer.textHeight()) / 2f,
                    theme.color("text.disabled"));
            return;
        }
        float rowY = y + pad;
        for (StatusEffectInstance effect : effects) {
            String name = effect.getEffectType().value().getName().getString();
            if (effect.getAmplifier() > 0) {
                name += " " + (effect.getAmplifier() + 1);
            }
            String time = effect.isInfinite() ? "∞"
                    : StringHelper.formatTicks(effect.getDuration(), 20f);
            renderer.text(draw, name, x + pad + 2, rowY, theme.color("text.primary"));
            float tw = renderer.textWidth(time);
            renderer.text(draw, time, x + w - pad - tw, rowY, theme.color("accent.primary"));
            rowY += rowH;
        }
    }
}
