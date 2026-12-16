package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.HudWidget;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

public class WatermarkModule extends HudWidget {
    public WatermarkModule() {
        super("Watermark", "Верхняя строгая плашка Lesta Visual + FPS + Ping", Category.HUD, true, 10, 10);
    }

    @Override
    protected void renderWidget(DrawContext context, boolean chatOpen) {
        if (mc.player == null) return;
        int ping = 0;
        if (mc.getNetworkHandler() != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) ping = entry.getLatency();
        }

        String title = "LESTA";
        String info = "  |  " + mc.player.getName().getString() + "  |  " + mc.getCurrentFps() + " fps  |  " + ping + " ms";
        int titleW = mc.textRenderer.getWidth(title);
        int infoW = mc.textRenderer.getWidth(info);
        int w = titleW + infoW + 16;
        int h = 19;
        setBaseSize(w, h);

        int accent = ColorEngine.getUiColor();
        RenderUtil.drawHudBadge(context, 0, 0, w, h, accent);
        context.drawTextWithShadow(mc.textRenderer, title, 8, 6, accent);
        context.drawTextWithShadow(mc.textRenderer, info, 8 + titleW, 6, ColorEngine.TEXT_MAIN);
    }
}
