package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.HudWidget;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.render.SmoothFontRenderer;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;

import java.util.Collection;

public class PotionHudModule extends HudWidget {
    public PotionHudModule() {
        super("PotionHUD", "Активные зелья с таймером", Category.HUD, true, 10, 38);
        setBaseSize(110, 19);
    }

    @Override
    protected void renderWidget(DrawContext context, boolean chatOpen) {
        if (mc.player == null) return;
        Collection<StatusEffectInstance> effects = mc.player.getStatusEffects();
        if (effects.isEmpty() && !chatOpen) return;

        int accent = ColorEngine.getUiColor();
        SmoothFontRenderer reg = SmoothFontRenderer.regular();
        if (effects.isEmpty()) {
            RenderUtil.drawHudBadge(context, 0, 0, 110, 19, accent);
            reg.draw(context, "PotionHUD Preview", 8, 3, ColorEngine.TEXT_MAIN);
            setBaseSize(110, 19);
            return;
        }
        int y = 0, maxW = 100;
        for (StatusEffectInstance inst : effects) {
            String name = inst.getEffectType().value().getName().getString();
            int sec = inst.getDuration() / 20;
            String line = name + "  " + String.format("%d:%02d", sec / 60, sec % 60);
            int w = (int) reg.getWidth(line) + 16;
            maxW = Math.max(maxW, w);
            RenderUtil.drawHudBadge(context, 0, y, w, 19, accent);
            reg.draw(context, line, 8, y + 3, ColorEngine.TEXT_MAIN);
            y += 21;
        }
        setBaseSize(maxW, Math.max(19, y - 2));
    }
}
