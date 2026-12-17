package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.HudWidget;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.render.UiFont;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

public class KeystrokesModule extends HudWidget {
    private final List<Long> leftClicks = new ArrayList<>();
    private final List<Long> rightClicks = new ArrayList<>();
    private boolean wasLeft = false, wasRight = false;

    public KeystrokesModule() {
        super("Keystrokes", "Индикатор клавиш WASD и счётчик CPS", Category.HUD, false, 10, 162);
        setBaseSize(68, 78);
    }

    @Override
    public void onTick() {
        long now = System.currentTimeMillis();
        boolean left = mc.options.attackKey.isPressed();
        boolean right = mc.options.useKey.isPressed();
        if (left && !wasLeft) leftClicks.add(now);
        if (right && !wasRight) rightClicks.add(now);
        wasLeft = left; wasRight = right;
        leftClicks.removeIf(t -> now - t > 1000L);
        rightClicks.removeIf(t -> now - t > 1000L);
    }

    @Override
    protected void renderWidget(DrawContext context, boolean chatOpen) {
        if (mc.player == null) return;
        int s = 22, gap = 2, totalW = s * 3 + gap * 2;
        setBaseSize(totalW, 80);

        drawKey(context, s + gap, 0, s, s, "W", mc.options.forwardKey.isPressed());
        drawKey(context, 0, s + gap, s, s, "A", mc.options.leftKey.isPressed());
        drawKey(context, s + gap, s + gap, s, s, "S", mc.options.backKey.isPressed());
        drawKey(context, (s + gap) * 2, s + gap, s, s, "D", mc.options.rightKey.isPressed());

        int halfW = (totalW - gap) / 2;
        drawKey(context, 0, (s + gap) * 2, halfW, 16, leftClicks.size() + " LMB", mc.options.attackKey.isPressed());
        drawKey(context, halfW + gap, (s + gap) * 2, halfW, 16, rightClicks.size() + " RMB", mc.options.useKey.isPressed());
        drawKey(context, 0, (s + gap) * 2 + 18, totalW, 14, "SPACE", mc.options.jumpKey.isPressed());
    }

    private void drawKey(DrawContext context, int x, int y, int w, int h, String label, boolean pressed) {
        int accent = ColorEngine.getUiColor();
        int bg = pressed ? ColorEngine.withAlpha(accent, 190) : 0xEB090A0F;
        int border = pressed ? accent : ColorEngine.BORDER_SUBTLE;
        RenderUtil.drawSmoothRect(context, x, y, w, h, 5, bg);
        RenderUtil.drawSmoothBorder(context, x, y, w, h, 5, border);
        UiFont.drawCentered(context, mc.textRenderer, label, UiFont.SMALL, x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
    }
}
