package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.HudWidget;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.render.UiFont;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;

public class CoordsHudModule extends HudWidget {
    public CoordsHudModule() {
        super("CoordsHUD", "Координаты XYZ и скорость движения (BPS)", Category.HUD, true, 10, 260);
        setBaseSize(150, 20);
    }

    @Override
    protected void renderWidget(DrawContext context, boolean chatOpen) {
        if (mc.player == null) return;
        double dx = mc.player.getX() - mc.player.prevX;
        double dz = mc.player.getZ() - mc.player.prevZ;
        double bps = Math.hypot(dx, dz) * 20.0;

        String bpsText = String.format("%.2f BPS", bps);
        String xyzText = String.format("%d, %d, %d", (int) mc.player.getX(), (int) mc.player.getY(), (int) mc.player.getZ());

        int w1 = UiFont.width(mc.textRenderer, bpsText, UiFont.REGULAR) + 16;
        int w2 = UiFont.width(mc.textRenderer, xyzText, UiFont.REGULAR) + 16;
        setBaseSize(w1 + w2 + 5, 20);

        int accent = ColorEngine.getUiColor();
        RenderUtil.drawHudBadge(context, 0, 0, w1, 20, accent);
        UiFont.drawRegular(context, mc.textRenderer, bpsText, 9, 5, accent);

        RenderUtil.drawHudBadge(context, w1 + 5, 0, w2, 20, ColorEngine.BORDER_SUBTLE);
        UiFont.drawRegular(context, mc.textRenderer, xyzText, w1 + 14, 5, ColorEngine.TEXT_MAIN);
    }
}
