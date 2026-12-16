package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.HudWidget;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.theme.Theme;
import com.lestavisual.theme.ThemeManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;

import java.util.Collection;

public class PotionHudModule extends HudWidget {
    public PotionHudModule() {
        super("PotionHUD", "Чёрные плашки активных зелий с таймером", Category.HUD, true, 12, 130);
        setBaseSize(110, 20);
    }

    @Override
    protected void renderWidget(DrawContext context, boolean chatOpen) {
        if (mc.player == null) return;
        Collection<StatusEffectInstance> effects = mc.player.getStatusEffects();
        Theme theme = ThemeManager.getCurrent();

        if (effects.isEmpty() && !chatOpen) return;

        int y = 0;
        int maxW = 100;
        if (effects.isEmpty()) {
            RenderUtil.drawBlackPanel(context, 0, 0, 105, 18, theme.primary);
            context.drawTextWithShadow(mc.textRenderer, "PotionHUD Preview", 7, 5, 0xFFE2E8F0);
            setBaseSize(105, 18);
            return;
        }

        for (StatusEffectInstance inst : effects) {
            String name = inst.getEffectType().value().getName().getString();
            int sec = inst.getDuration() / 20;
            String time = String.format("%d:%02d", sec / 60, sec % 60);
            String line = name + "  " + time;
            int w = mc.textRenderer.getWidth(line) + 14;
            maxW = Math.max(maxW, w);

            RenderUtil.drawBlackPanel(context, 0, y, w, 17, theme.primary);
            context.drawTextWithShadow(mc.textRenderer, line, 7, y + 5, 0xFFFFFFFF);
            y += 20;
        }
        setBaseSize(maxW, Math.max(18, y - 3));
    }
}
