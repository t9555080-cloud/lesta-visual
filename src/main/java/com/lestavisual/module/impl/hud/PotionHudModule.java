package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.HudWidget;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;

import java.util.Collection;

public class PotionHudModule extends HudWidget {
    public PotionHudModule() {
        super("PotionHUD", "Плашки активных зелий с таймером", Category.HUD, true, 10, 38);
        setBaseSize(110, 18);
    }

    @Override
    protected void renderWidget(DrawContext context, boolean chatOpen) {
        if (mc.player == null) return;
        Collection<StatusEffectInstance> effects = mc.player.getStatusEffects();
        if (effects.isEmpty() && !chatOpen) return;

        int accent = ColorEngine.getUiColor();
        if (effects.isEmpty()) {
            RenderUtil.drawHudBadge(context, 0, 0, 108, 17, accent);
            context.drawTextWithShadow(mc.textRenderer, "PotionHUD Preview", 8, 5, ColorEngine.TEXT_MAIN);
            setBaseSize(108, 17);
            return;
        }
        int y = 0, maxW = 100;
        for (StatusEffectInstance inst : effects) {
            String name = inst.getEffectType().value().getName().getString();
            int sec = inst.getDuration() / 20;
            String line = name + "  " + String.format("%d:%02d", sec / 60, sec % 60);
            int w = mc.textRenderer.getWidth(line) + 14;
            maxW = Math.max(maxW, w);
            RenderUtil.drawHudBadge(context, 0, y, w, 17, accent);
            context.drawTextWithShadow(mc.textRenderer, line, 7, y + 5, ColorEngine.TEXT_MAIN);
            y += 19;
        }
        setBaseSize(maxW, Math.max(17, y - 2));
    }
}
