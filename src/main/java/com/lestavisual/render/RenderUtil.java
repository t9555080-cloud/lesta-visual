package com.lestavisual.render;

import com.lestavisual.theme.ColorEngine;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import org.joml.Matrix4f;

import java.awt.Color;

public class RenderUtil {
    private static final int ARC_SEGMENTS = 10;

    /**
     * Гладкий векторный скруглённый прямоугольник через OpenGL TRIANGLES (никаких пиксельных лесенок!).
     */
    public static void drawSmoothRect(DrawContext context, float x, float y, float w, float h, float radius, int color) {
        if (w <= 0f || h <= 0f) return;
        int alpha = (color >>> 24) & 0xFF;
        if (alpha == 0) return;

        // Обязательно сбрасываем очередь текста DrawContext перед прямым OpenGL-рендером
        context.draw();

        float r = Math.max(0f, Math.min(radius, Math.min(w * 0.5f, h * 0.5f)));
        Matrix4f mat = context.getMatrices().peek().getPositionMatrix();

        float a = alpha / 255f;
        float red = ((color >> 16) & 0xFF) / 255f;
        float grn = ((color >> 8) & 0xFF) / 255f;
        float blu = (color & 0xFF) / 255f;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);

        if (r <= 0.25f) {
            putQuad(buf, mat, x, y, x + w, y + h, red, grn, blu, a);
        } else {
            float[] px = new float[ARC_SEGMENTS * 4];
            float[] py = new float[ARC_SEGMENTS * 4];
            int idx = 0;

            // Top-Right, Bottom-Right, Bottom-Left, Top-Left
            float[] cx = {x + w - r, x + w - r, x + r, x + r};
            float[] cy = {y + r, y + h - r, y + h - r, y + r};
            double[] startA = {-Math.PI * 0.5, 0.0, Math.PI * 0.5, Math.PI};

            for (int c = 0; c < 4; c++) {
                for (int i = 0; i < ARC_SEGMENTS; i++) {
                    double ang = startA[c] + (Math.PI * 0.5 * i) / (ARC_SEGMENTS - 1);
                    px[idx] = cx[c] + (float) Math.cos(ang) * r;
                    py[idx] = cy[c] + (float) Math.sin(ang) * r;
                    idx++;
                }
            }

            float centerX = x + w * 0.5f;
            float centerY = y + h * 0.5f;
            for (int i = 0; i < idx; i++) {
                int next = (i + 1) % idx;
                buf.vertex(mat, centerX, centerY, 0f).color(red, grn, blu, a);
                buf.vertex(mat, px[i], py[i], 0f).color(red, grn, blu, a);
                buf.vertex(mat, px[next], py[next], 0f).color(red, grn, blu, a);
            }
        }

        BuiltBuffer built = buf.endNullable();
        if (built != null) BufferRenderer.drawWithGlobalProgram(built);

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    /**
     * Гладкий вертикальный градиент со скруглением (для шапок колонок Delta и карточек).
     */
    public static void drawSmoothGradientV(DrawContext context, float x, float y, float w, float h, float radius, int topColor, int bottomColor) {
        if (w <= 0f || h <= 0f) return;
        context.draw();

        float r = Math.max(0f, Math.min(radius, Math.min(w * 0.5f, h * 0.5f)));
        Matrix4f mat = context.getMatrices().peek().getPositionMatrix();

        float[] px = new float[ARC_SEGMENTS * 4];
        float[] py = new float[ARC_SEGMENTS * 4];
        int idx = 0;

        float[] cx = {x + w - r, x + w - r, x + r, x + r};
        float[] cy = {y + r, y + h - r, y + h - r, y + r};
        double[] startA = {-Math.PI * 0.5, 0.0, Math.PI * 0.5, Math.PI};

        for (int c = 0; c < 4; c++) {
            for (int i = 0; i < ARC_SEGMENTS; i++) {
                double ang = startA[c] + (Math.PI * 0.5 * i) / (ARC_SEGMENTS - 1);
                px[idx] = cx[c] + (float) Math.cos(ang) * r;
                py[idx] = cy[c] + (float) Math.sin(ang) * r;
                idx++;
            }
        }

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);

        float centerX = x + w * 0.5f;
        float centerY = y + h * 0.5f;
        int midCol = ColorEngine.lerpColor(topColor, bottomColor, 0.5f);

        for (int i = 0; i < idx; i++) {
            int next = (i + 1) % idx;
            int c1 = ColorEngine.lerpColor(topColor, bottomColor, (py[i] - y) / Math.max(1f, h));
            int c2 = ColorEngine.lerpColor(topColor, bottomColor, (py[next] - y) / Math.max(1f, h));
            putVertex(buf, mat, centerX, centerY, midCol);
            putVertex(buf, mat, px[i], py[i], c1);
            putVertex(buf, mat, px[next], py[next], c2);
        }

        BuiltBuffer built = buf.endNullable();
        if (built != null) BufferRenderer.drawWithGlobalProgram(built);

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    /**
     * Идеально гладкая тонкая векторная рамка со скруглением (без дырок в углах).
     */
    public static void drawSmoothBorder(DrawContext context, float x, float y, float w, float h, float radius, float thickness, int color) {
        if (w <= 1f || h <= 1f) return;
        int alpha = (color >>> 24) & 0xFF;
        if (alpha == 0) return;

        context.draw();

        float rOut = Math.max(0.5f, Math.min(radius, Math.min(w * 0.5f, h * 0.5f)));
        float rIn = Math.max(0.2f, rOut - thickness);
        Matrix4f mat = context.getMatrices().peek().getPositionMatrix();

        float[] ox = new float[ARC_SEGMENTS * 4];
        float[] oy = new float[ARC_SEGMENTS * 4];
        float[] ix = new float[ARC_SEGMENTS * 4];
        float[] iy = new float[ARC_SEGMENTS * 4];
        int idx = 0;

        float[] cx = {x + w - rOut, x + w - rOut, x + rOut, x + rOut};
        float[] cy = {y + rOut, y + h - rOut, y + h - rOut, y + rOut};
        double[] startA = {-Math.PI * 0.5, 0.0, Math.PI * 0.5, Math.PI};

        for (int c = 0; c < 4; c++) {
            for (int i = 0; i < ARC_SEGMENTS; i++) {
                double ang = startA[c] + (Math.PI * 0.5 * i) / (ARC_SEGMENTS - 1);
                float cos = (float) Math.cos(ang);
                float sin = (float) Math.sin(ang);
                ox[idx] = cx[c] + cos * rOut;
                oy[idx] = cy[c] + sin * rOut;
                ix[idx] = cx[c] + cos * rIn;
                iy[idx] = cy[c] + sin * rIn;
                idx++;
            }
        }

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);

        for (int i = 0; i < idx; i++) {
            int next = (i + 1) % idx;
            putVertex(buf, mat, ox[i], oy[i], color);
            putVertex(buf, mat, ox[next], oy[next], color);
            putVertex(buf, mat, ix[next], iy[next], color);

            putVertex(buf, mat, ox[i], oy[i], color);
            putVertex(buf, mat, ix[next], iy[next], color);
            putVertex(buf, mat, ix[i], iy[i], color);
        }

        BuiltBuffer built = buf.endNullable();
        if (built != null) BufferRenderer.drawWithGlobalProgram(built);

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    public static void drawSmoothBorder(DrawContext context, int x, int y, int w, int h, int radius, int color) {
        drawSmoothBorder(context, (float) x, (float) y, (float) w, (float) h, (float) radius, 1.0f, color);
    }

    public static void drawCircle(DrawContext context, float cx, float cy, float radius, int color) {
        if (radius <= 0f) return;
        context.draw();
        Matrix4f mat = context.getMatrices().peek().getPositionMatrix();
        int segs = 18;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);

        for (int i = 0; i < segs; i++) {
            double a1 = (2.0 * Math.PI * i) / segs;
            double a2 = (2.0 * Math.PI * (i + 1)) / segs;
            putVertex(buf, mat, cx, cy, color);
            putVertex(buf, mat, cx + (float) Math.cos(a1) * radius, cy + (float) Math.sin(a1) * radius, color);
            putVertex(buf, mat, cx + (float) Math.cos(a2) * radius, cy + (float) Math.sin(a2) * radius, color);
        }

        BuiltBuffer built = buf.endNullable();
        if (built != null) BufferRenderer.drawWithGlobalProgram(built);

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    public static void drawSoftShadow(DrawContext context, float x, float y, float w, float h, float radius, int maxAlpha) {
        for (int i = 3; i >= 1; i--) {
            float spread = i * 2.2f;
            int a = (int) (maxAlpha * (1.0f - (i - 1) / 3.4f) * 0.45f);
            drawSmoothRect(context, x - spread * 0.35f, y + i * 1.4f, w + spread * 0.7f, h + spread * 0.7f, radius + i, (a << 24));
        }
    }

    public static void drawDeltaColumn(DrawContext context, int x, int y, int w, int h, int accent) {
        drawSoftShadow(context, x, y, w, h, 8f, 115);
        // Тонкий внешний ореол акцента
        drawSmoothRect(context, x - 0.8f, y - 0.8f, w + 1.6f, h + 1.6f, 8.5f, ColorEngine.withAlpha(accent, 28));
        // Матовый карбоновый корпус
        drawSmoothGradientV(context, x, y, w, h, 8f, 0xF50B0D14, 0xF508090E);
        drawSmoothBorder(context, x, y, w, h, 8f, 1.0f, 0xFF202433);
    }

    public static void drawDeltaWindow(DrawContext context, int x, int y, int w, int h, int accent) {
        drawSoftShadow(context, x, y, w, h, 10f, 130);
        drawSmoothRect(context, x - 1f, y - 1f, w + 2f, h + 2f, 11f, ColorEngine.withAlpha(accent, 34));
        drawSmoothGradientV(context, x, y, w, h, 10f, 0xF50B0D14, 0xF507080D);
        drawSmoothBorder(context, x, y, w, h, 10f, 1.0f, ColorEngine.BORDER_SUBTLE);
    }

    public static void drawHudBadge(DrawContext context, int x, int y, int w, int h, int accentColor) {
        drawSoftShadow(context, x, y, w, h, 6f, 85);
        drawSmoothRect(context, x, y, w, h, 6f, 0xEB090B11);
        drawSmoothBorder(context, x, y, w, h, 6f, 0.9f, 0xFF202434);
        drawSmoothRect(context, x + 2.5f, y + 4f, 2f, Math.max(4f, h - 8f), 1f, accentColor);
    }

    public static void drawHueBar(DrawContext context, float x, float y, float w, float h) {
        context.draw();
        Matrix4f mat = context.getMatrices().peek().getPositionMatrix();
        int segs = 24;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);

        for (int i = 0; i < segs; i++) {
            float t1 = (float) i / segs;
            float t2 = (float) (i + 1) / segs;
            int c1 = Color.HSBtoRGB(t1, 0.78f, 0.96f);
            int c2 = Color.HSBtoRGB(t2, 0.78f, 0.96f);
            float x1 = x + t1 * w;
            float x2 = x + t2 * w;
            putVertex(buf, mat, x1, y, c1);
            putVertex(buf, mat, x2, y, c2);
            putVertex(buf, mat, x2, y + h, c2);

            putVertex(buf, mat, x1, y, c1);
            putVertex(buf, mat, x2, y + h, c2);
            putVertex(buf, mat, x1, y + h, c1);
        }

        BuiltBuffer built = buf.endNullable();
        if (built != null) BufferRenderer.drawWithGlobalProgram(built);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();

        drawSmoothBorder(context, x, y, w, h, 2f, 0.8f, ColorEngine.BORDER_SUBTLE);
    }

    public static void drawAnimatedToggle(DrawContext context, float x, float y, float t, int activeColor) {
        float w = 22f, h = 11f;
        int track = ColorEngine.lerpColor(0xFF1B1E2A, ColorEngine.withAlpha(activeColor, 200), t);
        int border = ColorEngine.lerpColor(0xFF2B3042, activeColor, t);
        drawSmoothRect(context, x, y, w, h, 5.5f, track);
        drawSmoothBorder(context, x, y, w, h, 5.5f, 0.85f, border);
        float knobCx = x + 5.5f + t * (w - 11f);
        drawCircle(context, knobCx, y + h * 0.5f, 3.6f, 0xFFFFFFFF);
    }

    public static void drawModernSlider(DrawContext context, float x, float y, float w, float norm, int accent) {
        norm = Math.max(0f, Math.min(1f, norm));
        drawSmoothRect(context, x, y + 3f, w, 3f, 1.5f, 0xFF1C202E);
        float fillW = Math.max(3f, w * norm);
        drawSmoothRect(context, x, y + 3f, fillW, 3f, 1.5f, accent);
        float kx = x + Math.max(3.5f, Math.min(w - 3.5f, w * norm));
        drawCircle(context, kx, y + 4.5f, 3.8f, 0xFFFFFFFF);
    }

    public static void drawCategoryIcon(DrawContext ctx, int x, int y, int catOrdinal, int color) {
        switch (catOrdinal) {
            case 0 -> { // 3D-модели — клинок/ромб
                drawSmoothRect(ctx, x + 2, y + 2, 6, 6, 2, ColorEngine.withAlpha(color, 55));
                drawSmoothBorder(ctx, x + 2, y + 2, 6, 6, 2, 1f, color);
                drawCircle(ctx, x + 5f, y + 5f, 1.5f, color);
            }
            case 1 -> { // Эффекты — прицел/глаз
                drawSmoothBorder(ctx, x + 1, y + 2, 8, 6, 3, 1f, color);
                drawCircle(ctx, x + 5f, y + 5f, 1.6f, color);
            }
            case 2 -> { // Мир — сфера
                drawSmoothBorder(ctx, x + 1, y + 1, 8, 8, 4, 1f, color);
                drawSmoothRect(ctx, x + 2, y + 4.5f, 6, 1f, 0.5f, color);
            }
            case 3 -> { // Интерфейс — 4 плитки
                drawSmoothRect(ctx, x + 1, y + 1, 3.3f, 3.3f, 1f, color);
                drawSmoothRect(ctx, x + 5.7f, y + 1, 3.3f, 3.3f, 1f, color);
                drawSmoothRect(ctx, x + 1, y + 5.7f, 3.3f, 3.3f, 1f, color);
                drawSmoothRect(ctx, x + 5.7f, y + 5.7f, 3.3f, 3.3f, 1f, ColorEngine.withAlpha(color, 130));
            }
            case 4 -> { // Руки и камера
                drawSmoothRect(ctx, x + 1.5f, y + 2, 2.5f, 6, 1f, color);
                drawSmoothRect(ctx, x + 5f, y + 3.5f, 3.5f, 3, 1f, ColorEngine.withAlpha(color, 180));
            }
            default -> { // Цвета — капля/кружок
                drawCircle(ctx, x + 5f, y + 5f, 3.8f, color);
                drawCircle(ctx, x + 5f, y + 5f, 1.6f, 0xFF0A0C12);
            }
        }
    }

    private static void putQuad(BufferBuilder buf, Matrix4f mat, float x1, float y1, float x2, float y2, float r, float g, float b, float a) {
        buf.vertex(mat, x1, y1, 0f).color(r, g, b, a);
        buf.vertex(mat, x2, y1, 0f).color(r, g, b, a);
        buf.vertex(mat, x2, y2, 0f).color(r, g, b, a);
        buf.vertex(mat, x1, y1, 0f).color(r, g, b, a);
        buf.vertex(mat, x2, y2, 0f).color(r, g, b, a);
        buf.vertex(mat, x1, y2, 0f).color(r, g, b, a);
    }

    private static void putVertex(BufferBuilder buf, Matrix4f mat, float x, float y, int color) {
        float a = ((color >>> 24) & 0xFF) / 255f;
        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;
        buf.vertex(mat, x, y, 0f).color(r, g, b, a);
    }
}
