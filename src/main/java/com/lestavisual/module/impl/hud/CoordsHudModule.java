package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.HudWidget;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.render.SmoothFontRenderer;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;

public class CoordsHudModule extends HudWidget {
    public CoordsHudModule() {
        super("CoordsHUD", "Скорость BPS и координаты XYZ", Category.HUD, true, 10, 260);
        setBaseSize(150, 20);
    }

    @Override
    protected void renderWidget(DrawContext context, boolean chatOpen) {
        if (mc.player == null) return;
        double dx = mc.player.getX() - mc.player.prevX;
        double dz = mc.player.getZ() - mc.player.prevZ;
        double bps = Math.hypot(dx, dz) * 20.0;

        SmoothFontRenderer reg = SmoothFontRenderer.regular();
        String bpsText = String.format("%.2f BPS", bps);
        String xyzText = String.format("%d, %d, %d", (int) mc.player.getX(), (int) mc.player.getY(), (int) mc.player.getZ());

        int w1 = (int) reg.getWidth(bpsText) + 14;
        int w2 = (int) reg.getWidth(xyzText) + 14;
        setBaseSize(w1 + w2 + 4, 20);

        int accent = ColorEngine.getUiColor();
        RenderUtil.drawHudBadge(context, 0, 0, w1, 20, accent);
        reg.draw(context, bpsText, 7, 4, accent);

        RenderUtil.drawHudBadge(context, w1 + 4, 0, w2, 20, ColorEngine.BORDER_SUBTLE);
        reg.draw(context, xyzText, w1 + 11, 4, ColorEngine.TEXT_MAIN);
    }
}
