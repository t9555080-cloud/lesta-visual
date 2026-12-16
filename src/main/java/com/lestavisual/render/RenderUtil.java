package com.lestavisual.render;

import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;

import java.awt.Color;

public class RenderUtil {

    // Многоступенчатое скругление для плавного современного UI без пиксельных углов
    public static void drawSmoothRect(DrawContext context, int x, int y, int w, int h, int radius, int color) {
        if (w <= 0 || h <= 0) return;
        radius = Math.min(radius, Math.min(w / 2, h / 2));
        if (radius <= 0) {
            context.fill(x, y, x + w, y + h, color);
            return;
        }
        context.fill(x + radius, y, x + w - radius, y + h, color);
        for (int i = 0; i < radius; i++) {
            double dy = radius - i - 0.5;
            int inset = (int) Math.round(radius - Math.sqrt(Math.max(0, radius * radius - dy * dy)));
            context.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            context.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
    }

    public static void drawSmoothBorder(DrawContext context, int x, int y, int w, int h, int radius, int color) {
        if (w <= 2 || h <= 2) return;
        radius = Math.min(radius, Math.min(w / 2, h / 2));
        context.fill(x + radius, y, x + w - radius, y + 1, color);
        context.fill(x + radius, y + h - 1, x + w - radius, y + h, color);
        context.fill(x, y + radius, x + 1, y + h - radius, color);
        context.fill(x + w - 1, y + radius, x + w, y + h - radius, color);
        for (int i = 1; i < radius; i++) {
            double dy = radius - i - 0.5;
            int inset = (int) Math.round(radius - Math.sqrt(Math.max(0, radius * radius - dy * dy)));
            context.fill(x + inset, y + i, x + inset + 1, y + i + 1, color);
            context.fill(x + w - inset - 1, y + i, x + w - inset, y + i + 1, color);
            context.fill(x + inset, y + h - i - 1, x + inset + 1, y + h - i, color);
            context.fill(x + w - inset - 1, y + h - i - 1, x + w - inset, y + h - i, color);
        }
    }

    public static void drawModernWindow(DrawContext context, int x, int y, int w, int h, int accent) {
        // Глубокая рассеянная тень (Floating Window)
        drawSmoothRect(context, x + 6, y + 8, w, h, 10, 0x45000000);
        drawSmoothRect(context, x + 3, y + 4, w, h, 9, 0x65000000);

        // Тонкий неоновый ореол
        drawSmoothRect(context, x - 1, y - 1, w + 2, h + 2, 9, ColorEngine.withAlpha(accent, 42));

        // Матовый чёрный корпус
        drawSmoothRect(context, x, y, w, h, 8, ColorEngine.BG_WINDOW);
        drawSmoothBorder(context, x, y, w, h, 8, ColorEngine.BORDER_SUBTLE);

        // Верхний стеклянный блик
        context.fill(x + 12, y + 1, x + w - 12, y + 2, 0x1AFFFFFF);
    }

    public static void drawHudBadge(DrawContext context, int x, int y, int w, int h, int accentColor) {
        drawSmoothRect(context, x + 1, y + 2, w, h, 5, 0x55000000);
        drawSmoothRect(context, x, y, w, h, 5, 0xEB0A0A0F);
        drawSmoothBorder(context, x, y, w, h, 5, ColorEngine.BORDER_SUBTLE);
        context.fill(x + 2, y + 4, x + 3, y + h - 4, accentColor);
    }

    public static void drawHueBar(DrawContext context, int x, int y, int w, int h) {
        for (int i = 0; i < w; i++) {
            float hue = (float) i / (float) Math.max(1, w - 1);
            int col = Color.HSBtoRGB(hue, 0.78f, 0.96f);
            context.fill(x + i, y, x + i + 1, y + h, col);
        }
        drawSmoothBorder(context, x, y, w, h, 3, ColorEngine.BORDER_SUBTLE);
    }

    public static void drawModernToggle(DrawContext context, int x, int y, boolean enabled, int activeColor) {
        int w = 24, h = 12;
        int track = enabled ? ColorEngine.withAlpha(activeColor, 195) : 0xFF1C1C26;
        drawSmoothRect(context, x, y, w, h, 6, track);
        drawSmoothBorder(context, x, y, w, h, 6, enabled ? activeColor : 0xFF2E2E3E);
        int knobX = enabled ? (x + w - 10) : (x + 2);
        drawSmoothRect(context, knobX, y + 2, 8, 8, 4, 0xFFFFFFFF);
    }

    public static void drawModernSlider(DrawContext context, int x, int y, int w, float norm, int accent) {
        norm = Math.max(0f, Math.min(1f, norm));
        drawSmoothRect(context, x, y + 3, w, 3, 1, 0xFF1D1D28);
        int fillW = Math.max(3, (int) (w * norm));
        drawSmoothRect(context, x, y + 3, fillW, 3, 1, accent);
        int kx = x + (int) ((w - 8) * norm);
        drawSmoothRect(context, kx, y + 1, 8, 7, 3, 0xFFFFFFFF);
    }
}
