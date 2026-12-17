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

    public static void drawDeltaWindow(DrawContext context, int x, int y, int w, int h, int accent) {
        // Мягкая многослойная тень для эффекта парящего окна
        drawSmoothRect(context, x + 7, y + 10, w, h, 14, 0x35000000);
        drawSmoothRect(context, x + 4, y + 5, w, h, 12, 0x55000000);
        drawSmoothRect(context, x + 1, y + 2, w, h, 11, 0x70000000);

        // Тонкий внешний контур-свечение
        drawSmoothRect(context, x - 1, y - 1, w + 2, h + 2, 11, ColorEngine.withAlpha(accent, 34));

        // Матовый чёрный корпус
        drawSmoothRect(context, x, y, w, h, 10, ColorEngine.BG_WINDOW);
        drawSmoothBorder(context, x, y, w, h, 10, ColorEngine.BORDER_SUBTLE);

        // Верхний тонкий стеклянный блик
        context.fill(x + 16, y + 1, x + w - 16, y + 2, 0x1EFFFFFF);
    }

    public static void drawDeltaCard(DrawContext context, int x, int y, int w, int h, boolean hovered, boolean enabled, int accent) {
        int bg = hovered ? ColorEngine.BG_CARD_HOVER : ColorEngine.BG_CARD;
        drawSmoothRect(context, x, y + 2, w, h, 8, 0x3A000000);
        drawSmoothRect(context, x, y, w, h, 8, bg);
        // Верхняя полоска мягкого блика внутри карточки
        context.fill(x + 8, y + 1, x + w - 8, y + 2, enabled ? ColorEngine.withAlpha(accent, 45) : 0x0EFFFFFF);
        int border = enabled ? ColorEngine.withAlpha(accent, 140) : (hovered ? 0xFF32384D : ColorEngine.BORDER_SUBTLE);
        drawSmoothBorder(context, x, y, w, h, 8, border);
    }

    public static void drawHudBadge(DrawContext context, int x, int y, int w, int h, int accentColor) {
        drawSmoothRect(context, x + 1, y + 2, w, h, 6, 0x50000000);
        drawSmoothRect(context, x, y, w, h, 6, 0xEC090A0F);
        drawSmoothBorder(context, x, y, w, h, 6, ColorEngine.BORDER_SUBTLE);
        drawSmoothRect(context, x + 2, y + 4, 2, Math.max(4, h - 8), 1, accentColor);
    }

    public static void drawHueBar(DrawContext context, int x, int y, int w, int h) {
        for (int i = 0; i < w; i++) {
            float hue = (float) i / (float) Math.max(1, w - 1);
            int col = Color.HSBtoRGB(hue, 0.78f, 0.96f);
            context.fill(x + i, y, x + i + 1, y + h, col);
        }
        drawSmoothBorder(context, x, y, w, h, 3, ColorEngine.BORDER_SUBTLE);
    }

    // Плавный анимированный переключатель (t от 0.0 до 1.0)
    public static void drawAnimatedToggle(DrawContext context, int x, int y, float t, int activeColor) {
        int w = 26, h = 13;
        int track = ColorEngine.lerpColor(0xFF1D202C, ColorEngine.withAlpha(activeColor, 200), t);
        int border = ColorEngine.lerpColor(0xFF2D3144, activeColor, t);
        drawSmoothRect(context, x, y, w, h, 6, track);
        drawSmoothBorder(context, x, y, w, h, 6, border);

        int knobX = x + 2 + Math.round(t * (w - 13));
        drawSmoothRect(context, knobX, y + 2, 9, 9, 4, 0xFFFFFFFF);
    }

    public static void drawModernSlider(DrawContext context, int x, int y, int w, float norm, int accent) {
        norm = Math.max(0f, Math.min(1f, norm));
        drawSmoothRect(context, x, y + 3, w, 3, 1, 0xFF1D202E);
        int fillW = Math.max(3, (int) (w * norm));
        drawSmoothRect(context, x, y + 3, fillW, 3, 1, accent);
        int kx = x + (int) ((w - 8) * norm);
        drawSmoothRect(context, kx, y + 1, 8, 7, 3, 0xFFFFFFFF);
    }

    // Чистые геометрические векторные иконки для боковой панели категорий
    public static void drawCategoryIcon(DrawContext ctx, int x, int y, int catOrdinal, int color) {
        switch (catOrdinal) {
            case 0 -> { // 3D Wear — стилизованный ромб/клинок
                ctx.fill(x + 4, y + 1, x + 6, y + 3, color);
                ctx.fill(x + 2, y + 3, x + 8, y + 7, color);
                ctx.fill(x + 4, y + 7, x + 6, y + 9, color);
                ctx.fill(x + 4, y + 4, x + 6, y + 6, ColorEngine.BG_RAIL);
            }
            case 1 -> { // Visuals — прицел/глаз
                drawSmoothBorder(ctx, x + 1, y + 2, 8, 6, 3, color);
                ctx.fill(x + 4, y + 4, x + 6, y + 6, color);
            }
            case 2 -> { // World — сфера/орбита
                drawSmoothBorder(ctx, x + 1, y + 1, 8, 8, 4, color);
                ctx.fill(x + 2, y + 5, x + 8, y + 6, color);
            }
            case 3 -> { // HUD — сетка виджетов
                drawSmoothRect(ctx, x + 1, y + 1, 3, 3, 1, color);
                drawSmoothRect(ctx, x + 6, y + 1, 3, 3, 1, color);
                drawSmoothRect(ctx, x + 1, y + 6, 3, 3, 1, color);
                drawSmoothRect(ctx, x + 6, y + 6, 3, 3, 1, ColorEngine.withAlpha(color, 130));
            }
            case 4 -> { // Hands — рукоять/прицел
                ctx.fill(x + 2, y + 2, x + 4, y + 8, color);
                ctx.fill(x + 5, y + 4, x + 8, y + 6, color);
                ctx.fill(x + 4, y + 2, x + 8, y + 3, ColorEngine.withAlpha(color, 150));
            }
            default -> { // Colors — палитра/капля
                drawSmoothRect(ctx, x + 2, y + 2, 6, 6, 3, color);
                ctx.fill(x + 4, y + 3, x + 6, y + 5, 0xFFFFFFFF);
            }
        }
    }
}
