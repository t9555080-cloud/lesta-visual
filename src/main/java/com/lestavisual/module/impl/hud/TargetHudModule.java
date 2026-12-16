package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.HudWidget;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

public class TargetHudModule extends HudWidget {
    private float animatedHpRatio = 1.0f;

    public TargetHudModule() {
        super("TargetHUD", "Карточка цели (двигается мышкой в чате)", Category.HUD, true, 320, 180);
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
        int accent = ColorEngine.getAccent(0);
        RenderUtil.draw3DGlassPanel(context, 0, 0, w, h, accent);

        String name = living.getName().getString();
        float hp = living.getHealth();
        float maxHp = Math.max(1f, living.getMaxHealth());
        float targetRatio = Math.max(0f, Math.min(1f, hp / maxHp));
        animatedHpRatio += (targetRatio - animatedHpRatio) * 0.2f;

        context.drawTextWithShadow(mc.textRenderer, name, 9, 7, 0xFFFFFFFF);
        context.drawTextWithShadow(mc.textRenderer, String.format("%.1f HP  •  %.1fm", hp, mc.player.distanceTo(living)), 9, 19, 0xFF94A3B8);

        int barX = 9, barY = 32, barW = w - 18;
        RenderUtil.drawRoundedRect(context, barX, barY, barW, 5, 0xFF1A1A26);
        RenderUtil.drawGradientBar(context, barX + 1, barY + 1, (int) ((barW - 2) * animatedHpRatio), 3, ColorEngine.getPrimary(), ColorEngine.getSecondary());
    }
}
