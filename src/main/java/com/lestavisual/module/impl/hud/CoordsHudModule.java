package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.HudWidget;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;

public class CoordsHudModule extends HudWidget {
    public CoordsHudModule() {
        super("CoordsHUD", "Нижняя плашка BPS (скорость) + XYZ", Category.HUD, true, 10, 260);
        setBaseSize(150, 18);
    }

    @Override
    protected void renderWidget(DrawContext context, boolean chatOpen) {
        if (mc.player == null) return;
        double dx = mc.player.getX() - mc.player.prevX;
        double dz = mc.player.getZ() - mc.player.prevZ;
        double bps = Math.hypot(dx, dz) * 20.0;

        String bpsText = String.format("%.2f BPS", bps);
        String xyzText = String.format("%d, %d, %d", (int) mc.player.getX(), (int) mc.player.getY(), (int) mc.player.getZ());

        int w1 = mc.textRenderer.getWidth(bpsText) + 12;
        int w2 = mc.textRenderer.getWidth(xyzText) + 12;
        setBaseSize(w1 + w2 + 4, 18);

        int accent = ColorEngine.getUiColor();
        RenderUtil.drawHudBadge(context, 0, 0, w1, 18, accent);
        context.drawTextWithShadow(mc.textRenderer, bpsText, 6, 5, accent);

        RenderUtil.drawHudBadge(context, w1 + 4, 0, w2, 18, ColorEngine.BORDER_SUBTLE);
        context.drawTextWithShadow(mc.textRenderer, xyzText, w1 + 10, 5, ColorEngine.TEXT_MAIN);
    }
}
