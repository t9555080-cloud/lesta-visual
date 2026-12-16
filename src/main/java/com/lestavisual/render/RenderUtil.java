package com.lestavisual.render;

import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;

public class RenderUtil {

    public static void draw3DGlassPanel(DrawContext context, int x, int y, int w, int h, int accentColor) {
        // Глубокая 3D-тень (эффект парения)
        drawRoundedRect(context, x + 4, y + 6, w, h, 0x55000000);
        drawRoundedRect(context, x + 2, y + 3, w, h, 0x77000000);

        // Неоновое свечение по контуру
        drawRoundedRect(context, x - 2, y - 2, w + 4, h + 4, ColorEngine.withGlowAlpha(accentColor, 34));
        drawRoundedRect(context, x - 1, y - 1, w + 2, h + 2, ColorEngine.withGlowAlpha(accentColor, 85));

        // Основной тёмный корпус
        drawRoundedRect(context, x, y, w, h, ColorEngine.BG_MAIN);
        drawBorder(context, x, y, w, h, ColorEngine.BORDER_DIM);

        // Верхний стеклянный блик
        context.fill(x + 3, y + 1, x + w - 3, y + 2, 0x28FFFFFF);
    }

    public static void draw3DCard(DrawContext context, int x, int y, int w, int h, boolean hovered, boolean active, int accent) {
        int offsetY = hovered ? -1 : 0;
        int shadowColor = hovered ? 0x88000000 : 0x55000000;
        drawRoundedRect(context, x + 1, y + 2, w, h, shadowColor);

        int bg = hovered ? ColorEngine.BG_CARD_HOVER : ColorEngine.BG_CARD;
        drawRoundedRect(context, x, y + offsetY, w, h, bg);

        int border = active ? ColorEngine.withGlowAlpha(accent, 190) : (hovered ? 0xFF3A3A52 : ColorEngine.BORDER_DIM);
        drawBorder(context, x, y + offsetY, w, h, border);

        if (active) {
            context.fill(x + 1, y + offsetY + 4, x + 3, y + offsetY + h - 4, accent);
        }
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
            context.fill(x + i, y, x + i + 1, y + h, ColorEngine.lerpColor(c1, c2, t));
        }
    }

    public static void drawHueBar(DrawContext context, int x, int y, int w, int h) {
        for (int i = 0; i < w; i++) {
            float hue = (float) i / (float) Math.max(1, w - 1);
            int col = java.awt.Color.HSBtoRGB(hue, 0.85f, 1.0f);
            context.fill(x + i, y, x + i + 1, y + h, col);
        }
        drawBorder(context, x, y, w, h, 0xFF333344);
    }

    public static void drawToggleSwitch(DrawContext context, int x, int y, boolean enabled, int activeColor) {
        int w = 24;
        int h = 12;
        int trackColor = enabled ? ColorEngine.withAlpha(activeColor, 200) : 0xFF1F1F2B;
        drawRoundedRect(context, x, y, w, h, trackColor);
        drawBorder(context, x, y, w, h, enabled ? activeColor : 0xFF35354A);
        int knobX = enabled ? (x + w - 10) : (x + 2);
        drawRoundedRect(context, knobX, y + 2, 8, 8, 0xFFFFFFFF);
    }
}
