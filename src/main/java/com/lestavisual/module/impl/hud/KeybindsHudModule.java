package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.HudWidget;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;

public class KeybindsHudModule extends HudWidget {
    public KeybindsHudModule() {
        super("KeybindsHUD", "Компактная плашка биндов слева", Category.HUD, true, 10, 100);
        setBaseSize(112, 44);
    }

    @Override
    protected void renderWidget(DrawContext context, boolean chatOpen) {
        if (mc.player == null) return;
        int w = 112, h = 44;
        setBaseSize(w, h);
        int accent = ColorEngine.getUiColor();

        RenderUtil.drawHudBadge(context, 0, 0, w, h, accent);
        context.drawTextWithShadow(mc.textRenderer, "keybinds", 8, 5, ColorEngine.TEXT_MAIN);
        context.fill(6, 16, w - 6, 17, ColorEngine.BORDER_SUBTLE);

        context.drawTextWithShadow(mc.textRenderer, "ClickGUI", 8, 21, ColorEngine.TEXT_MUTED);
        context.drawTextWithShadow(mc.textRenderer, "[RSHIFT]", w - 48, 21, accent);

        context.drawTextWithShadow(mc.textRenderer, "Zoom", 8, 32, ColorEngine.TEXT_MUTED);
        context.drawTextWithShadow(mc.textRenderer, "[C]", w - 22, 32, accent);
    }
}
