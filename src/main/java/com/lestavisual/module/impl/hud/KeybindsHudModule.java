package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.HudWidget;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.render.UiFont;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;

public class KeybindsHudModule extends HudWidget {
    public KeybindsHudModule() {
        super("KeybindsHUD", "Компактный список горячих клавиш слева", Category.HUD, true, 10, 96);
        setBaseSize(124, 58);
    }

    @Override
    protected void renderWidget(DrawContext context, boolean chatOpen) {
        if (mc.player == null) return;
        int w = 124, h = 58;
        setBaseSize(w, h);
        int accent = ColorEngine.getUiColor();

        RenderUtil.drawHudBadge(context, 0, 0, w, h, accent);
        UiFont.drawBold(context, mc.textRenderer, "Клавиши", 10, 5, ColorEngine.TEXT_MAIN);
        context.fill(8, 17, w - 8, 18, ColorEngine.BORDER_SUBTLE);

        drawRow(context, w, 21, "Меню", "RSHIFT", accent);
        drawRow(context, w, 33, "Прокрутка", "R", accent);
        drawRow(context, w, 45, "Зум", "C", accent);
    }

    private void drawRow(DrawContext ctx, int w, int y, String label, String key, int accent) {
        UiFont.drawSmall(ctx, mc.textRenderer, label, 10, y, ColorEngine.TEXT_MUTED);
        int kw = UiFont.width(mc.textRenderer, key, UiFont.SMALL);
        UiFont.drawSmall(ctx, mc.textRenderer, key, w - kw - 8, y, accent);
    }
}
