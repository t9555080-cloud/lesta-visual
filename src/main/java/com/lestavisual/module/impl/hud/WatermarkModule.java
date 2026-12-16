package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.HudWidget;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.render.SmoothFontRenderer;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

public class WatermarkModule extends HudWidget {
    public WatermarkModule() {
        super("Watermark", "Верхняя плашка Lesta Client", Category.HUD, true, 10, 10);
    }

    @Override
    protected void renderWidget(DrawContext context, boolean chatOpen) {
        if (mc.player == null) return;
        int ping = 0;
        if (mc.getNetworkHandler() != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) ping = entry.getLatency();
        }

        SmoothFontRenderer bold = SmoothFontRenderer.bold();
        SmoothFontRenderer reg = SmoothFontRenderer.regular();

        String title = "LESTA CLIENT";
        String info = "  |  " + mc.player.getName().getString() + "  |  " + mc.getCurrentFps() + " fps  |  " + ping + " ms";
        float titleW = bold.getWidth(title);
        float infoW = reg.getWidth(info);
        int w = (int) (titleW + infoW + 18);
        int h = 21;
        setBaseSize(w, h);

        int accent = ColorEngine.getUiColor();
        RenderUtil.drawHudBadge(context, 0, 0, w, h, accent);
        bold.draw(context, title, 9, 4, accent);
        reg.draw(context, info, 9 + titleW, 4, ColorEngine.TEXT_MAIN);
    }
}
