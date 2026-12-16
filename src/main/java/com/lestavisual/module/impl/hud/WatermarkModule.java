package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.HudWidget;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.render.UiFont;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

public class WatermarkModule extends HudWidget {
    public WatermarkModule() {
        super("Watermark", "Верхняя плашка клиента: FPS, пинг и ник", Category.HUD, true, 10, 10);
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
        String info = "  •  " + mc.player.getName().getString() + "  •  " + mc.getCurrentFps() + " FPS  •  " + ping + " ms";
        int titleW = UiFont.width(mc.textRenderer, title, UiFont.BOLD);
        int infoW = UiFont.width(mc.textRenderer, info, UiFont.REGULAR);
        int w = titleW + infoW + 18;
        int h = 21;
        setBaseSize(w, h);

        int accent = ColorEngine.getUiColor();
        RenderUtil.drawHudBadge(context, 0, 0, w, h, accent);
        UiFont.drawBold(context, mc.textRenderer, title, 9, 6, accent);
        UiFont.drawRegular(context, mc.textRenderer, info, 9 + titleW, 6, ColorEngine.TEXT_MAIN);
    }
}
