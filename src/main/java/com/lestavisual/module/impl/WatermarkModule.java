package com.lestavisual.module.impl;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.theme.Theme;
import com.lestavisual.theme.ThemeManager;
import net.minecraft.client.gui.DrawContext;

public class WatermarkModule extends Module {
    public WatermarkModule() {
        super("Watermark", "Неоновая плашка Lesta Visual + FPS", Category.HUD, true);
    }

    @Override
    public void onRenderHud(DrawContext context) {
        if (mc.player == null) return;
        Theme theme = ThemeManager.getCurrent();

        String title = "LESTA VISUAL";
        String sep = "  •  ";
        String fps = mc.getCurrentFps() + " FPS";
        String user = mc.player.getName().getString();
        String rightText = sep + fps + sep + user;

        int x = 12;
        int y = 12;
        int titleW = mc.textRenderer.getWidth(title);
        int rightW = mc.textRenderer.getWidth(rightText);
        int width = titleW + rightW + 20;
        int height = 24;

        int accent = RenderUtil.getAnimatedAccent(theme.primary, theme.secondary, 0);
        RenderUtil.drawGlowPanel(context, x, y, width, height, theme.background, accent);
        RenderUtil.drawGradientBar(context, x + 3, y + 1, width - 6, 2, theme.primary, theme.secondary);

        context.drawTextWithShadow(mc.textRenderer, title, x + 10, y + 9, accent);
        context.drawTextWithShadow(mc.textRenderer, rightText, x + 10 + titleW, y + 9, 0xFFDCE1F0);
    }
}
