package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.HudWidget;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.theme.Theme;
import com.lestavisual.theme.ThemeManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;

public class TargetHudModule extends HudWidget {
    private float animatedHpRatio = 1.0f;

    public TargetHudModule() {
        super("TargetHUD", "Карточка цели (двигается мышкой в чате)", Category.HUD, true, 320, 180);
        setBaseSize(146, 44);
    }

    @Override
    protected void renderWidget(DrawContext context, boolean chatOpen) {
        if (mc.player == null) return;

        LivingEntity living = null;
        Entity target = mc.targetedEntity;
        if (target instanceof LivingEntity l) {
            living = l;
        } else if (chatOpen) {
            living = mc.player; // Превью для удобного перетаскивания в чате
        }
        if (living == null) return;

        Theme theme = ThemeManager.getCurrent();
        int w = 146;
        int h = 44;
        setBaseSize(w, h);

        int accent = RenderUtil.getAnimatedAccent(theme.primary, theme.secondary, 0);
        RenderUtil.drawBlackPanel(context, 0, 0, w, h, accent);

        String name = living.getName().getString();
        float hp = living.getHealth();
        float maxHp = Math.max(1f, living.getMaxHealth());
        float targetRatio = Math.max(0f, Math.min(1f, hp / maxHp));
        animatedHpRatio += (targetRatio - animatedHpRatio) * 0.2f;
        double dist = mc.player.distanceTo(living);

        context.drawTextWithShadow(mc.textRenderer, name, 9, 7, 0xFFFFFFFF);
        String stats = String.format("%.1f HP  •  %.1fm", hp, dist);
        context.drawTextWithShadow(mc.textRenderer, stats, 9, 19, 0xFF94A3B8);

        int barX = 9;
        int barY = 32;
        int barW = w - 18;
        RenderUtil.drawRoundedRect(context, barX, barY, barW, 5, 0xFF1A1A22);
        RenderUtil.drawGradientBar(context, barX + 1, barY + 1, (int) ((barW - 2) * animatedHpRatio), 3, theme.primary, theme.secondary);
    }
}
