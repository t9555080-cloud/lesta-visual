package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.HudWidget;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.render.UiFont;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;

import java.util.Collection;

public class PotionHudModule extends HudWidget {
    public PotionHudModule() {
        super("PotionHUD", "Активные эффекты зелий с таймерами", Category.HUD, true, 10, 40);
        setBaseSize(116, 19);
    }

    @Override
    protected void renderWidget(DrawContext context, boolean chatOpen) {
        if (mc.player == null) return;
        Collection<StatusEffectInstance> effects = mc.player.getStatusEffects();
        if (effects.isEmpty() && !chatOpen) return;

        int accent = ColorEngine.getUiColor();
        if (effects.isEmpty()) {
            RenderUtil.drawHudBadge(context, 0, 0, 118, 19, accent);
            UiFont.drawSmall(context, mc.textRenderer, "Зелья (превью)", 10, 5, ColorEngine.TEXT_MAIN);
            setBaseSize(118, 19);
            return;
        }
        int y = 0, maxW = 100;
        for (StatusEffectInstance inst : effects) {
            String name = inst.getEffectType().value().getName().getString();
            int sec = inst.getDuration() / 20;
            String line = name + "  " + String.format("%d:%02d", sec / 60, sec % 60);
            int w = UiFont.width(mc.textRenderer, line, UiFont.SMALL) + 18;
            maxW = Math.max(maxW, w);
            RenderUtil.drawHudBadge(context, 0, y, w, 19, accent);
            UiFont.drawSmall(context, mc.textRenderer, line, 10, y + 5, ColorEngine.TEXT_MAIN);
            y += 21;
        }
        setBaseSize(maxW, Math.max(19, y - 2));
    }
}
