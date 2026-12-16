package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.HudWidget;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

public class WatermarkModule extends HudWidget {
    public WatermarkModule() {
        super("Watermark", "3D-плашка Lesta Visual + FPS + Ping", Category.HUD, true, 12, 12);
    }

    @Override
    protected void renderWidget(DrawContext context, boolean chatOpen) {
        if (mc.player == null) return;
        int ping = 0;
        if (mc.getNetworkHandler() != null) {
            PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (entry != null) ping = entry.getLatency();
        }

        String title = "LESTA VISUAL";
        String info = "  •  " + mc.getCurrentFps() + " FPS  •  " + ping + " ms  •  " + mc.player.getName().getString();
        int titleW = mc.textRenderer.getWidth(title);
        int infoW = mc.textRenderer.getWidth(info);
        int w = titleW + infoW + 18;
        int h = 22;
        setBaseSize(w, h);

        int accent = ColorEngine.getAccent(0);
        RenderUtil.draw3DGlassPanel(context, 0, 0, w, h, accent);
        RenderUtil.drawGradientBar(context, 2, 0, w - 4, 2, ColorEngine.getPrimary(), ColorEngine.getSecondary());

        context.drawTextWithShadow(mc.textRenderer, title, 9, 7, accent);
        context.drawTextWithShadow(mc.textRenderer, info, 9 + titleW, 7, 0xFFE2E8F0);
    }
}
