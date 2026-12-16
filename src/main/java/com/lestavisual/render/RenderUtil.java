package com.lestavisual.render;

import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;

import java.awt.Color;

public class RenderUtil {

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

    public static void drawDeltaColumn(DrawContext context, int x, int y, int w, int h, int accent) {
        // Рассеянная тень парящей колонны Delta
        drawSmoothRect(context, x + 4, y + 6, w, h, 9, 0x45000000);
        drawSmoothRect(context, x + 2, y + 3, w, h, 8, 0x60000000);

        // Тонкий неоновый ореол
        drawSmoothRect(context, x - 1, y - 1, w + 2, h + 2, 9, ColorEngine.withAlpha(accent, 38));

        // Матовый чёрный корпус
        drawSmoothRect(context, x, y, w, h, 8, ColorEngine.BG_COLUMN);
        drawSmoothBorder(context, x, y, w, h, 8, ColorEngine.BORDER_SUBTLE);
    }

    public static void drawHudBadge(DrawContext context, int x, int y, int w, int h, int accentColor) {
        drawSmoothRect(context, x + 1, y + 2, w, h, 6, 0x55000000);
        drawSmoothRect(context, x, y, w, h, 6, 0xEA09090E);
        drawSmoothBorder(context, x, y, w, h, 6, ColorEngine.BORDER_SUBTLE);
        drawSmoothRect(context, x + 2, y + 4, 2, h - 8, 1, accentColor);
    }

    public static void drawHueBar(DrawContext context, int x, int y, int w, int h) {
        for (int i = 0; i < w; i++) {
            float hue = (float) i / (float) Math.max(1, w - 1);
            int col = Color.HSBtoRGB(hue, 0.78f, 0.96f);
            context.fill(x + i, y, x + i + 1, y + h, col);
        }
        drawSmoothBorder(context, x, y, w, h, 3, ColorEngine.BORDER_SUBTLE);
    }

    public static void drawDeltaSlider(DrawContext context, int x, int y, int w, float norm, int accent) {
        norm = Math.max(0f, Math.min(1f, norm));
        drawSmoothRect(context, x, y + 2, w, 3, 1, 0xFF1A1A24);
        int fillW = Math.max(3, (int) (w * norm));
        drawSmoothRect(context, x, y + 2, fillW, 3, 1, accent);
        int kx = x + (int) ((w - 7) * norm);
        drawSmoothRect(context, kx, y, 7, 7, 3, 0xFFFFFFFF);
    }
}
