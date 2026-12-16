package com.lestavisual.render;

import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;

import java.awt.Color;

public class RenderUtil {

    public static void drawSleekPanel(DrawContext context, int x, int y, int w, int h, int accentColor) {
        // Мягкая тень под окном
        drawRoundedRect(context, x + 3, y + 5, w, h, 0x55000000);
        drawRoundedRect(context, x + 1, y + 2, w, h, 0x70000000);

        // Тонкий контур + тёмный корпус
        drawRoundedRect(context, x, y, w, h, ColorEngine.BG_WINDOW);
        drawBorder(context, x, y, w, h, ColorEngine.BORDER_SUBTLE);

        // Лёгкий верхний блик
        context.fill(x + 3, y + 1, x + w - 3, y + 2, 0x18FFFFFF);
        // Аккуратная верхняя полоска акцента
        context.fill(x + 12, y, x + Math.min(w - 12, 85), y + 1, ColorEngine.withAlpha(accentColor, 180));
    }

    public static void drawHudBadge(DrawContext context, int x, int y, int w, int h, int accentColor) {
        drawRoundedRect(context, x + 1, y + 2, w, h, 0x55000000);
        drawRoundedRect(context, x, y, w, h, 0xEA0B0B10);
        drawBorder(context, x, y, w, h, ColorEngine.BORDER_SUBTLE);
        context.fill(x + 1, y + 3, x + 2, y + h - 3, accentColor);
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

    public static void drawHueBar(DrawContext context, int x, int y, int w, int h) {
        for (int i = 0; i < w; i++) {
            float hue = (float) i / (float) Math.max(1, w - 1);
            int col = Color.HSBtoRGB(hue, 0.78f, 0.96f);
            context.fill(x + i, y, x + i + 1, y + h, col);
        }
        drawBorder(context, x, y, w, h, ColorEngine.BORDER_SUBTLE);
    }

    public static void drawToggleSwitch(DrawContext context, int x, int y, boolean enabled, int activeColor) {
        int w = 22;
        int h = 11;
        int track = enabled ? ColorEngine.withAlpha(activeColor, 185) : 0xFF1D1D26;
        drawRoundedRect(context, x, y, w, h, track);
        drawBorder(context, x, y, w, h, enabled ? activeColor : 0xFF2D2D3A);
        int knobX = enabled ? (x + w - 9) : (x + 2);
        drawRoundedRect(context, knobX, y + 2, 7, 7, 0xFFFFFFFF);
    }

    public static void drawThinSlider(DrawContext context, int x, int y, int w, float norm, int accent) {
        norm = Math.max(0f, Math.min(1f, norm));
        drawRoundedRect(context, x, y + 2, w, 3, 0xFF1E1E2A);
        int fillW = Math.max(2, (int) (w * norm));
        drawRoundedRect(context, x, y + 2, fillW, 3, accent);
        int kx = x + (int) ((w - 6) * norm);
        drawRoundedRect(context, kx, y, 6, 7, 0xFFFFFFFF);
    }
}
