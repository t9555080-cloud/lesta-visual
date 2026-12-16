package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.HudWidget;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.theme.Theme;
import com.lestavisual.theme.ThemeManager;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

public class KeystrokesModule extends HudWidget {
    private final List<Long> leftClicks = new ArrayList<>();
    private final List<Long> rightClicks = new ArrayList<>();
    private boolean wasLeft = false;
    private boolean wasRight = false;

    public KeystrokesModule() {
        super("Keystrokes", "Клавиши WASD + счётчик кликов CPS", Category.HUD, true, 12, 42);
        setBaseSize(68, 76);
    }

    @Override
    public void onTick() {
        long now = System.currentTimeMillis();
        boolean left = mc.options.attackKey.isPressed();
        boolean right = mc.options.useKey.isPressed();
        if (left && !wasLeft) leftClicks.add(now);
        if (right && !wasRight) rightClicks.add(now);
        wasLeft = left;
        wasRight = right;

        leftClicks.removeIf(t -> now - t > 1000L);
        rightClicks.removeIf(t -> now - t > 1000L);
    }

    @Override
    protected void renderWidget(DrawContext context, boolean chatOpen) {
        if (mc.player == null) return;
        Theme theme = ThemeManager.getCurrent();

        int s = 21;
        int gap = 2;
        int totalW = s * 3 + gap * 2;
        setBaseSize(totalW, 76);

        drawKey(context, s + gap, 0, s, s, "W", mc.options.forwardKey.isPressed(), theme);
        drawKey(context, 0, s + gap, s, s, "A", mc.options.leftKey.isPressed(), theme);
        drawKey(context, s + gap, s + gap, s, s, "S", mc.options.backKey.isPressed(), theme);
        drawKey(context, (s + gap) * 2, s + gap, s, s, "D", mc.options.rightKey.isPressed(), theme);

        int halfW = (totalW - gap) / 2;
        drawKey(context, 0, (s + gap) * 2, halfW, 16, leftClicks.size() + " LMB", mc.options.attackKey.isPressed(), theme);
        drawKey(context, halfW + gap, (s + gap) * 2, halfW, 16, rightClicks.size() + " RMB", mc.options.useKey.isPressed(), theme);

        drawKey(context, 0, (s + gap) * 2 + 18, totalW, 14, "SPACE", mc.options.jumpKey.isPressed(), theme);
    }

    private void drawKey(DrawContext context, int x, int y, int w, int h, String label, boolean pressed, Theme theme) {
        int bg = pressed ? RenderUtil.withAlpha(theme.primary, 200) : Theme.BG_MAIN;
        int border = pressed ? theme.secondary : Theme.BORDER_DIM;

        RenderUtil.drawRoundedRect(context, x, y, w, h, bg);
        RenderUtil.drawBorder(context, x, y, w, h, border);

        int tw = mc.textRenderer.getWidth(label);
        context.drawTextWithShadow(mc.textRenderer, label, x + (w - tw) / 2, y + (h - 8) / 2 + 1, 0xFFFFFFFF);
    }
}
