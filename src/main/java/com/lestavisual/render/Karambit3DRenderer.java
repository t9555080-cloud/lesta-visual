package com.lestavisual.render;

import com.lestavisual.theme.ColorEngine;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

public class Karambit3DRenderer {

    /**
     * Рисует объёмный 3D-керамбит в текущем MatrixStack (и от 1-го лица в руке, и от 3-го лица).
     */
    public static void renderInHand(MatrixStack matrices, boolean isRightHand, float swingProgress, String styleMode) {
        matrices.push();

        float dir = isRightHand ? 1.0f : -1.0f;
        // Позиционируем керамбит в руке от первого лица
        matrices.translate(0.42f * dir, -0.34f, -0.68f);

        // Плавная анимация удара и прокрутки керамбита на пальце!
        if (swingProgress > 0.001f) {
            float sinSwing = (float) Math.sin(swingProgress * Math.PI);
            // Рубящий выпад вперёд + оборот кольца вокруг указательного пальца
            matrices.translate(-0.18f * dir * sinSwing, 0.12f * sinSwing, -0.26f * sinSwing);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-55f * sinSwing));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(25f * dir * sinSwing));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(360f * swingProgress * dir));
        } else {
            // Лёгкое живое покачивание в покое
            float idle = (float) Math.sin(System.currentTimeMillis() / 420.0) * 1.8f;
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(idle * dir));
        }

        // Базовый разворот керамбита: изогнутое лезвие направлено вперёд и вниз (обратный хват)
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-78f * dir));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(18f * dir));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-12f));
        matrices.scale(0.88f, 0.88f, 0.88f);

        drawKarambitGeometry(matrices.peek().getPositionMatrix(), styleMode);

        matrices.pop();
    }

    public static void drawKarambitGeometry(Matrix4f mat, String styleMode) {
        int accent = ColorEngine.getKarambitColor();
        int bladeCore = switch (styleMode) {
            case "Fade Gold" -> 0xFFF59E0B;
            case "Crimson Web" -> 0xFFE11D48;
            case "Carbon Black" -> 0xFF1E293B;
            default -> accent; // Neon Doppler
        };
        int bladeEdge = ColorEngine.brighten(bladeCore, 0.35f);
        int gripDark = 0xFF111118;
        int gripTrim = ColorEngine.withAlpha(accent, 230);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder tris = tess.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
        BufferBuilder lines = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        // 1. Кольцо для пальца (на конце рукояти, слева по X)
        int ringSegs = 16;
        double rIn = 0.055, rOut = 0.088, halfThick = 0.016;
        double ringCx = -0.24, ringCy = -0.02;
        for (int i = 0; i < ringSegs; i++) {
            double a1 = (2.0 * Math.PI * i) / ringSegs;
            double a2 = (2.0 * Math.PI * (i + 1)) / ringSegs;
            float x1i = (float) (ringCx + Math.cos(a1) * rIn), y1i = (float) (ringCy + Math.sin(a1) * rIn);
            float x1o = (float) (ringCx + Math.cos(a1) * rOut), y1o = (float) (ringCy + Math.sin(a1) * rOut);
            float x2i = (float) (ringCx + Math.cos(a2) * rIn), y2i = (float) (ringCy + Math.sin(a2) * rIn);
            float x2o = (float) (ringCx + Math.cos(a2) * rOut), y2o = (float) (ringCy + Math.sin(a2) * rOut);
            float zF = (float) halfThick, zB = (float) -halfThick;

            addQuad(tris, mat, x1i, y1i, zF, x1o, y1o, zF, x2o, y2o, zF, x2i, y2i, zF, gripDark);
            addQuad(tris, mat, x1i, y1i, zB, x2i, y2i, zB, x2o, y2o, zB, x1o, y1o, zB, gripDark);
            addQuad(tris, mat, x1o, y1o, zF, x1o, y1o, zB, x2o, y2o, zB, x2o, y2o, zF, gripTrim);
            addQuad(tris, mat, x1i, y1i, zF, x2i, y2i, zF, x2i, y2i, zB, x1i, y1i, zB, gripTrim);
            addLine(lines, mat, x1o, y1o, zF, x2o, y2o, zF, bladeEdge);
        }

        // 2. Эргономичная изогнутая рукоять (от -0.16 до +0.06)
        double[][] gripPts = {
                {-0.16, -0.01, 0.036},
                {-0.09,  0.02, 0.042},
                {-0.02,  0.03, 0.044},
                { 0.05,  0.01, 0.040}
        };
        float gZ = 0.022f;
        for (int i = 0; i < gripPts.length - 1; i++) {
            float x1 = (float) gripPts[i][0], y1 = (float) gripPts[i][1], h1 = (float) gripPts[i][2];
            float x2 = (float) gripPts[i + 1][0], y2 = (float) gripPts[i + 1][1], h2 = (float) gripPts[i + 1][2];

            addQuad(tris, mat, x1, y1 + h1, gZ, x2, y2 + h2, gZ, x2, y2 - h2, gZ, x1, y1 - h1, gZ, gripDark);
            addQuad(tris, mat, x1, y1 + h1, -gZ, x1, y1 - h1, -gZ, x2, y2 - h2, -gZ, x2, y2 + h2, -gZ, gripDark);
            addQuad(tris, mat, x1, y1 + h1, gZ, x1, y1 + h1, -gZ, x2, y2 + h2, -gZ, x2, y2 + h2, gZ, gripTrim);
            addQuad(tris, mat, x1, y1 - h1, gZ, x2, y2 - h2, gZ, x2, y2 - h2, -gZ, x1, y1 - h1, -gZ, gripTrim);

            addLine(lines, mat, x1, y1 + h1, gZ, x2, y2 + h2, gZ, bladeEdge);
            addLine(lines, mat, x1, y1 - h1, gZ, x2, y2 - h2, gZ, bladeEdge);
        }

        // 3. Изогнутый клинок-коготь керамбита (от +0.05 загибается дугой вперёд и вниз к +0.34, -0.22)
        double[][] spine = {
                {0.05,  0.045},
                {0.14,  0.035},
                {0.23, -0.015},
                {0.30, -0.095},
                {0.35, -0.215} // Остриё
        };
        double[][] innerEdge = {
                {0.05, -0.030},
                {0.12, -0.035},
                {0.19, -0.075},
                {0.25, -0.135},
                {0.35, -0.215} // Сходится в остриё
        };
        float bZ = 0.011f;
        for (int i = 0; i < spine.length - 1; i++) {
            float sx1 = (float) spine[i][0], sy1 = (float) spine[i][1];
            float sx2 = (float) spine[i + 1][0], sy2 = (float) spine[i + 1][1];
            float ix1 = (float) innerEdge[i][0], iy1 = (float) innerEdge[i][1];
            float ix2 = (float) innerEdge[i + 1][0], iy2 = (float) innerEdge[i + 1][1];

            int segCol = (i % 2 == 0) ? bladeCore : ColorEngine.darken(bladeCore, 0.82f);

            // Боковые грани клинка (сходятся в тонкую режущую кромку z = 0)
            addQuad(tris, mat, sx1, sy1, bZ, sx2, sy2, bZ, ix2, iy2, 0f, ix1, iy1, 0f, segCol);
            addQuad(tris, mat, sx1, sy1, -bZ, ix1, iy1, 0f, ix2, iy2, 0f, sx2, sy2, -bZ, segCol);
            // Обух клинка
            addQuad(tris, mat, sx1, sy1, bZ, sx1, sy1, -bZ, sx2, sy2, -bZ, sx2, sy2, bZ, bladeEdge);

            // Неоновые контуры лезвия
            addLine(lines, mat, sx1, sy1, bZ, sx2, sy2, bZ, 0xFFFFFFFF);
            addLine(lines, mat, sx1, sy1, -bZ, sx2, sy2, -bZ, 0xFFFFFFFF);
            addLine(lines, mat, ix1, iy1, 0f, ix2, iy2, 0f, bladeEdge);
        }

        BuiltBuffer builtTris = tris.endNullable();
        if (builtTris != null) BufferRenderer.drawWithGlobalProgram(builtTris);

        BuiltBuffer builtLines = lines.endNullable();
        if (builtLines != null) BufferRenderer.drawWithGlobalProgram(builtLines);

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static void addQuad(BufferBuilder b, Matrix4f m,
                                float x1, float y1, float z1,
                                float x2, float y2, float z2,
                                float x3, float y3, float z3,
                                float x4, float y4, float z4, int col) {
        addTri(b, m, x1, y1, z1, x2, y2, z2, x3, y3, z3, col);
        addTri(b, m, x1, y1, z1, x3, y3, z3, x4, y4, z4, col);
    }

    private static void addTri(BufferBuilder b, Matrix4f m,
                               float x1, float y1, float z1,
                               float x2, float y2, float z2,
                               float x3, float y3, float z3, int col) {
        float a = ((col >> 24) & 0xFF) / 255f;
        float r = ((col >> 16) & 0xFF) / 255f;
        float g = ((col >> 8) & 0xFF) / 255f;
        float bl = (col & 0xFF) / 255f;
        b.vertex(m, x1, y1, z1).color(r, g, bl, a);
        b.vertex(m, x2, y2, z2).color(r, g, bl, a);
        b.vertex(m, x3, y3, z3).color(r, g, bl, a);
    }

    private static void addLine(BufferBuilder b, Matrix4f m,
                                float x1, float y1, float z1,
                                float x2, float y2, float z2, int col) {
        float a = ((col >> 24) & 0xFF) / 255f;
        float r = ((col >> 16) & 0xFF) / 255f;
        float g = ((col >> 8) & 0xFF) / 255f;
        float bl = (col & 0xFF) / 255f;
        b.vertex(m, x1, y1, z1).color(r, g, bl, a);
        b.vertex(m, x2, y2, z2).color(r, g, bl, a);
    }
}
