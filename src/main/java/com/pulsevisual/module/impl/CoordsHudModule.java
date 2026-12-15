package com.pulsevisual.module.impl;

import com.pulsevisual.module.Category;
import com.pulsevisual.module.Module;
import com.pulsevisual.render.RenderUtil;
import com.pulsevisual.theme.Theme;
import com.pulsevisual.theme.ThemeManager;
import net.minecraft.client.gui.DrawContext;

public class CoordsHudModule extends Module {
    public CoordsHudModule() {
        super("CoordsHUD", "Координаты XYZ внизу слева", Category.MISC, true);
    }

    @Override
    public void onRenderHud(DrawContext context) {
        if (mc.player == null) return;
        Theme theme = ThemeManager.getCurrent();
        int screenHeight = mc.getWindow().getScaledHeight();

        String coords = String.format("XYZ: %d, %d, %d",
                (int) mc.player.getX(),
                (int) mc.player.getY(),
                (int) mc.player.getZ());

        int w = mc.textRenderer.getWidth(coords) + 14;
        int x = 10;
        int y = screenHeight - 28;

        RenderUtil.drawPanel(context, x, y, w, 18, theme.background, theme.secondary);
        context.drawTextWithShadow(mc.textRenderer, coords, x + 7, y + 5, 0xFFEAEAEA);
    }
}
