package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.HudWidget;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.render.SmoothFontRenderer;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

public class TargetHudModule extends HudWidget {
    private float animatedHpRatio = 1.0f;

    public TargetHudModule() {
        super("TargetHUD", "Карточка цели (двигается в чате)", Category.HUD, true, 320, 180);
        setBaseSize(148, 44);
    }

    @Override
    protected void renderWidget(DrawContext context, boolean chatOpen) {
        if (mc.player == null) return;
        LivingEntity living = null;
        Entity target = mc.targetedEntity;
        if (target instanceof LivingEntity l) living = l;
        else if (chatOpen) living = mc.player;
        if (living == null) return;

        int w = 148, h = 44;
        setBaseSize(w, h);
        int accent = ColorEngine.getUiColor();
        RenderUtil.drawHudBadge(context, 0, 0, w, h, accent);

        String name = living.getName().getString();
        float hp = living.getHealth();
        float maxHp = Math.max(1f, living.getMaxHealth());
        float targetRatio = Math.max(0f, Math.min(1f, hp / maxHp));
        animatedHpRatio += (targetRatio - animatedHpRatio) * 0.2f;

        SmoothFontRenderer.bold().draw(context, name, 9, 4, ColorEngine.TEXT_MAIN);
        SmoothFontRenderer.regular().draw(context, String.format("%.1f HP  •  %.1fm", hp, mc.player.distanceTo(living)), 9, 17, ColorEngine.TEXT_MUTED);

        int barX = 9, barY = 32, barW = w - 18;
        RenderUtil.drawSmoothRect(context, barX, barY, barW, 5, 2, 0xFF1A1A24);
        RenderUtil.drawSmoothRect(context, barX + 1, barY + 1, Math.max(2, (int) ((barW - 2) * animatedHpRatio)), 3, 1, accent);
    }
}
