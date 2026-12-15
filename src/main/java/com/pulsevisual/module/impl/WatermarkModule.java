package com.pulsevisual.module.impl;

import com.pulsevisual.module.Category;
import com.pulsevisual.module.Module;
import com.pulsevisual.render.RenderUtil;
import com.pulsevisual.theme.Theme;
import com.pulsevisual.theme.ThemeManager;
import net.minecraft.client.gui.DrawContext;

public class WatermarkModule extends Module {
    public WatermarkModule() {
        super("Watermark", "Неоновая плашка с названием и FPS", Category.HUD, true);
    }

    @Override
    public void onRenderHud(DrawContext context) {
        if (mc.player == null) return;
        Theme theme = ThemeManager.getCurrent();

        String title = "PULSE VISUAL";
        String info = " | " + mc.getCurrentFps() + " FPS";
        String full = title + info;

        int x = 10;
        int y = 10;
        int textWidth = mc.textRenderer.getWidth(full);
        int width = textWidth + 16;
        int height = 22;

        RenderUtil.drawPanel(context, x, y, width, height, theme.background, theme.primary);
        RenderUtil.drawGradientBar(context, x + 2, y + 1, width - 4, 2, theme.primary, theme.secondary);

        int accent = RenderUtil.getAnimatedAccent(theme.primary, theme.secondary, 0);
        context.drawTextWithShadow(mc.textRenderer, title, x + 8, y + 8, accent);
        context.drawTextWithShadow(mc.textRenderer, info, x + 8 + mc.textRenderer.getWidth(title), y + 8, 0xFFE0E0E0);
    }
}
