package com.lestavisual.module.impl;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.theme.Theme;
import com.lestavisual.theme.ThemeManager;
import net.minecraft.client.gui.DrawContext;

public class KeystrokesModule extends Module {
    public KeystrokesModule() {
        super("Keystrokes", "Красивое отображение клавиш WASD и пробела", Category.VISUALS, true);
    }

    @Override
    public void onRenderHud(DrawContext context) {
        if (mc.player == null) return;
        Theme theme = ThemeManager.getCurrent();

        int x = 12;
        int y = 46;
        int s = 22;
        int gap = 3;

        drawKey(context, x + s + gap, y, s, s, "W", mc.options.forwardKey.isPressed(), theme);
        drawKey(context, x, y + s + gap, s, s, "A", mc.options.leftKey.isPressed(), theme);
        drawKey(context, x + s + gap, y + s + gap, s, s, "S", mc.options.backKey.isPressed(), theme);
        drawKey(context, x + (s + gap) * 2, y + s + gap, s, s, "D", mc.options.rightKey.isPressed(), theme);
        drawKey(context, x, y + (s + gap) * 2, s * 3 + gap * 2, 16, "SPACE", mc.options.jumpKey.isPressed(), theme);
    }

    private void drawKey(DrawContext context, int x, int y, int w, int h, String label, boolean pressed, Theme theme) {
        int bg = pressed ? RenderUtil.withAlpha(theme.primary, 190) : theme.background;
        int border = pressed ? theme.secondary : RenderUtil.withAlpha(theme.primary, 110);

        RenderUtil.drawRoundedRect(context, x, y, w, h, bg);
        RenderUtil.drawBorder(context, x, y, w, h, border);

        int tw = mc.textRenderer.getWidth(label);
        context.drawTextWithShadow(mc.textRenderer, label, x + (w - tw) / 2, y + (h - 8) / 2 + 1, 0xFFFFFFFF);
    }
}
