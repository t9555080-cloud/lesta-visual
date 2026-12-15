package com.pulsevisual.render;

import net.minecraft.client.gui.DrawContext;

public class RenderUtil {

    public static void drawPanel(DrawContext context, int x, int y, int width, int height, int bgColor, int borderColor) {
        // Основной фон с аккуратным срезом углов (имитация скругления без шейдеров)
        context.fill(x + 2, y, x + width - 2, y + height, bgColor);
        context.fill(x, y + 2, x + width, y + height - 2, bgColor);
        context.fill(x + 1, y + 1, x + width - 1, y + height - 1, bgColor);

        // Тонкая неоновая рамка
        context.fill(x + 2, y, x + width - 2, y + 1, borderColor);
        context.fill(x + 2, y + height - 1, x + width - 2, y + height, borderColor);
        context.fill(x, y + 2, x + 1, y + height - 2, borderColor);
        context.fill(x + width - 1, y + 2, x + width, y + height - 2, borderColor);
    }

    public static void drawGradientBar(DrawContext context, int x, int y, int width, int height, int colorStart, int colorEnd) {
        int steps = Math.max(1, width);
        for (int i = 0; i < steps; i++) {
            float progress = (float) i / (float) steps;
            int col = lerpColor(colorStart, colorEnd, progress);
            context.fill(x + i, y, x + i + 1, y + height, col);
        }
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
        double wave = (Math.sin((System.currentTimeMillis() + offsetMs) / 600.0) + 1.0) / 2.0;
        return lerpColor(c1, c2, (float) wave);
    }
}
