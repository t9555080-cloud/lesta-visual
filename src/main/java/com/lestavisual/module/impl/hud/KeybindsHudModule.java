package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.HudWidget;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.render.SmoothFontRenderer;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;

public class KeybindsHudModule extends HudWidget {
    public KeybindsHudModule() {
        super("KeybindsHUD", "Плашка биндов слева", Category.HUD, true, 10, 100);
        setBaseSize(116, 48);
    }

    @Override
    protected void renderWidget(DrawContext context, boolean chatOpen) {
        if (mc.player == null) return;
        int w = 116, h = 48;
        setBaseSize(w, h);
        int accent = ColorEngine.getUiColor();
        SmoothFontRenderer bold = SmoothFontRenderer.bold();
        SmoothFontRenderer reg = SmoothFontRenderer.regular();

        RenderUtil.drawHudBadge(context, 0, 0, w, h, accent);
        bold.draw(context, "keybinds", 9, 4, ColorEngine.TEXT_MAIN);
        context.fill(7, 18, w - 7, 19, ColorEngine.BORDER_SUBTLE);

        reg.draw(context, "ClickGUI", 9, 22, ColorEngine.TEXT_MUTED);
        reg.draw(context, "[RSHIFT]", w - 48, 22, accent);

        reg.draw(context, "Zoom", 9, 34, ColorEngine.TEXT_MUTED);
        reg.draw(context, "[C]", w - 22, 34, accent);
    }
}
