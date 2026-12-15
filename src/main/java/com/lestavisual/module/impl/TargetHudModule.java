package com.lestavisual.module.impl;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.theme.Theme;
import com.lestavisual.theme.ThemeManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

public class TargetHudModule extends Module {
    private float animatedHpRatio = 1.0f;

    public TargetHudModule() {
        super("TargetHUD", "Плавная карточка цели с HP и дистанцией", Category.VISUALS, true);
    }

    @Override
    public void onRenderHud(DrawContext context) {
        if (mc.player == null) return;
        Entity target = mc.targetedEntity;
        if (!(target instanceof LivingEntity living)) return;

        Theme theme = ThemeManager.getCurrent();
        int screenWidth = mc.getWindow().getScaledWidth();
        int screenHeight = mc.getWindow().getScaledHeight();

        int width = 148;
        int height = 46;
        int x = screenWidth / 2 + 18;
        int y = screenHeight / 2 - 23;

        int accent = RenderUtil.getAnimatedAccent(theme.primary, theme.secondary, 0);
        RenderUtil.drawGlowPanel(context, x, y, width, height, theme.background, accent);

        String name = living.getName().getString();
        float hp = living.getHealth();
        float maxHp = Math.max(1f, living.getMaxHealth());
        float targetRatio = Math.max(0f, Math.min(1f, hp / maxHp));
        animatedHpRatio += (targetRatio - animatedHpRatio) * 0.18f;
        double dist = mc.player.distanceTo(living);

        context.drawTextWithShadow(mc.textRenderer, name, x + 10, y + 8, 0xFFFFFFFF);
        String stats = String.format("%.1f HP  •  %.1fm", hp, dist);
        context.drawTextWithShadow(mc.textRenderer, stats, x + 10, y + 20, 0xFFB5BCD1);

        int barX = x + 10;
        int barY = y + 34;
        int barW = width - 20;
        RenderUtil.drawRoundedRect(context, barX, barY, barW, 6, 0xFF232638);
        RenderUtil.drawGradientBar(context, barX + 1, barY + 1, (int) ((barW - 2) * animatedHpRatio), 4, theme.primary, theme.secondary);
    }
}
