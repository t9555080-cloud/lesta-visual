package com.pulsevisual.module.impl;

import com.pulsevisual.module.Category;
import com.pulsevisual.module.Module;
import com.pulsevisual.render.RenderUtil;
import com.pulsevisual.theme.Theme;
import com.pulsevisual.theme.ThemeManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

public class TargetHudModule extends Module {
    public TargetHudModule() {
        super("TargetHUD", "Карточка цели с HP и дистанцией", Category.VISUALS, true);
    }

    @Override
    public void onRenderHud(DrawContext context) {
        if (mc.player == null) return;
        Entity target = mc.targetedEntity;
        if (!(target instanceof LivingEntity living)) return;

        Theme theme = ThemeManager.getCurrent();
        int screenWidth = mc.getWindow().getScaledWidth();
        int screenHeight = mc.getWindow().getScaledHeight();

        int width = 135;
        int height = 42;
        int x = screenWidth / 2 + 16;
        int y = screenHeight / 2 - 21;

        RenderUtil.drawPanel(context, x, y, width, height, theme.background, theme.primary);

        String name = living.getName().getString();
        float hp = living.getHealth();
        float maxHp = Math.max(1f, living.getMaxHealth());
        float ratio = Math.min(1f, hp / maxHp);
        double dist = mc.player.distanceTo(living);

        context.drawTextWithShadow(mc.textRenderer, name, x + 8, y + 7, 0xFFFFFFFF);
        String stats = String.format("%.1f HP  |  %.1fm", hp, dist);
        context.drawTextWithShadow(mc.textRenderer, stats, x + 8, y + 18, 0xFFB8B8C8);

        int barX = x + 8;
        int barY = y + 31;
        int barW = width - 16;
        context.fill(barX, barY, barX + barW, barY + 5, 0xFF262636);
        RenderUtil.drawGradientBar(context, barX, barY, (int) (barW * ratio), 5, theme.primary, theme.secondary);
    }
}
