package com.lestavisual.module.impl;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.theme.Theme;
import com.lestavisual.theme.ThemeManager;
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

        String coords = String.format("XYZ  %d, %d, %d",
                (int) mc.player.getX(),
                (int) mc.player.getY(),
                (int) mc.player.getZ());

        int w = mc.textRenderer.getWidth(coords) + 16;
        int x = 12;
        int y = screenHeight - 30;

        RenderUtil.drawGlowPanel(context, x, y, w, 20, theme.background, theme.secondary);
        context.drawTextWithShadow(mc.textRenderer, coords, x + 8, y + 6, 0xFFEAEFF8);
    }
}
