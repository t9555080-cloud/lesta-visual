package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.HudWidget;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;

public class CoordsHudModule extends HudWidget {
    public CoordsHudModule() {
        super("CoordsHUD", "Координаты XYZ (двигается в чате)", Category.HUD, true, 12, 220);
        setBaseSize(105, 19);
    }

    @Override
    protected void renderWidget(DrawContext context, boolean chatOpen) {
        if (mc.player == null) return;
        String coords = String.format("XYZ  %d, %d, %d", (int) mc.player.getX(), (int) mc.player.getY(), (int) mc.player.getZ());
        int w = mc.textRenderer.getWidth(coords) + 14;
        setBaseSize(w, 19);
        RenderUtil.draw3DGlassPanel(context, 0, 0, w, 19, ColorEngine.getSecondary());
        context.drawTextWithShadow(mc.textRenderer, coords, 7, 6, 0xFFF1F5F9);
    }
}
