package com.lestavisual.render;

import net.minecraft.client.gui.DrawContext;

public class RenderUtil {

    public static void drawGlowPanel(DrawContext context, int x, int y, int w, int h, int bgColor, int glowColor) {
        // Мягкая внешняя тень / свечение (3 слоя)
        int g1 = withAlpha(glowColor, 26);
        int g2 = withAlpha(glowColor, 48);
        int g3 = withAlpha(glowColor, 95);

        drawRoundedRect(context, x - 3, y - 3, w + 6, h + 6, g1);
        drawRoundedRect(context, x - 2, y - 2, w + 4, h + 4, g2);
        drawRoundedRect(context, x - 1, y - 1, w + 2, h + 2, g3);

        // Основной фон панели
        drawRoundedRect(context, x, y, w, h, bgColor);

        // Тонкий верхний блик для объёма
        context.fill(x + 3, y + 1, x + w - 3, y + 2, 0x22FFFFFF);
    }

    public static void drawRoundedRect(DrawContext context, int x, int y, int w, int h, int color) {
        if (w <= 4 || h <= 4) {
            context.fill(x, y, x + w, y + h, color);
            return;
        }
        context.fill(x + 2, y, x + w - 2, y + h, color);
        context.fill(x, y + 2, x + w, y + h - 2, color);
        context.fill(x + 1, y + 1, x + w - 1, y + h - 1, color);
    }

    public static void drawBorder(DrawContext context, int x, int y, int w, int h, int color) {
        context.fill(x + 2, y, x + w - 2, y + 1, color);
        context.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
        context.fill(x, y + 2, x + 1, y + h - 2, color);
        context.fill(x + w - 1, y + 2, x + w, y + h - 2, color);
    }

    public static void drawGradientBar(DrawContext context, int x, int y, int w, int h, int c1, int c2) {
        if (w <= 0 || h <= 0) return;
        for (int i = 0; i < w; i++) {
            float t = (float) i / (float) Math.max(1, w - 1);
            context.fill(x + i, y, x + i + 1, y + h, lerpColor(c1, c2, t));
        }
    }

    public static void drawToggleSwitch(DrawContext context, int x, int y, boolean enabled, int activeColor) {
        int w = 26;
        int h = 13;
        int trackColor = enabled ? withAlpha(activeColor, 180) : 0xFF2B2E40;
        drawRoundedRect(context, x, y, w, h, trackColor);
        drawBorder(context, x, y, w, h, enabled ? activeColor : 0xFF3D4159);

        int knobX = enabled ? (x + w - 11) : (x + 2);
        drawRoundedRect(context, knobX, y + 2, 9, 9, 0xFFFFFFFF);
    }

    public static int withAlpha(int color, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (color & 0x00FFFFFF);
    }

    public static int lerpColor(int c1, int c2, float t) {
        int a1 = (c1 >> 24) & 0xFF, r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >> 24) & 0xFF, r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;

        int a = (int) (a1 + (a2 - a1) * t);
        int r = (int) (r1 + (r2 - r1) * t);
        int g = (int) (g1 + (g2 - g1) * t);
        int b = (int) (b1 + (b2 - b1) * t);

        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int getAnimatedAccent(int c1, int c2, long offsetMs) {
        double wave = (Math.sin((System.currentTimeMillis() + offsetMs) / 550.0) + 1.0) / 2.0;
        return lerpColor(c1, c2, (float) wave);
    }
}
