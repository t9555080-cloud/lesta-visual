package com.lestavisual.render;

import com.lestavisual.module.impl.wear3d.KarambitModule;
import com.lestavisual.theme.ColorEngine;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;

public class Karambit3DRenderer {

    /**
     * Детализированный 3D-керамбит от первого лица (с анимацией удара и прокруткой на R).
     */
    public static void renderFirstPerson(MatrixStack matrices, boolean isRightHand, float swingProgress, float inspectProgress, String skinMode) {
        matrices.push();

        float dir = isRightHand ? 1.0f : -1.0f;
        float scale = KarambitModule.karambitScale;

        // Удобная CS2-позиция в кадре (изогнутый клинок хорошо виден в руке)
        matrices.translate(0.46f * dir, -0.34f, -0.72f);

        if (swingProgress > 0.001f) {
            // Резкий рубящий выпад + оборот керамбита вокруг кольца
            float sinS = (float) Math.sin(swingProgress * Math.PI);
            float ease = 1.0f - (float) Math.pow(1.0 - swingProgress, 2.2);
            matrices.translate(-0.22f * dir * sinS, 0.14f * sinS, -0.30f * sinS);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-48f * sinS));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(32f * dir * sinS));
            // Смещение к центру кольца для вращения именно вокруг пальца
            matrices.translate(-0.24f * scale, -0.02f * scale, 0f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(360f * ease * dir));
            matrices.translate(0.24f * scale, 0.02f * scale, 0f);
        } else if (inspectProgress > 0.001f) {
            // Красивая прокрутка на пальце по клавише R (двойной оборот + демонстрация клинка)
            float lift = (float) Math.sin(inspectProgress * Math.PI);
            float spinEase = 1.0f - (float) Math.pow(1.0 - inspectProgress, 3.0);
            matrices.translate(-0.14f * dir * lift, 0.11f * lift, -0.06f * lift);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(26f * dir * lift));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-16f * lift));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(720f * spinEase * dir));
        } else {
            // Плавное дыхание в покое
            double t = System.currentTimeMillis() / 520.0;
            matrices.translate(0f, (float) Math.sin(t) * 0.008f, 0f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float) Math.cos(t * 0.8) * 1.6f * dir));
        }

        // Разворот модели в обратном хвате (клинок уходит дугой вперёд и вниз)
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-68f * dir));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(16f * dir));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-10f));
        matrices.scale(scale, scale, scale);

        drawKarambitGeometry(matrices.peek().getPositionMatrix(), skinMode);

        matrices.pop();
    }

    /**
     * Полная многогранная 3D-геометрия керамбита:
     * 1) 24-сегментное фасочное кольцо с металлическим кантом
     * 2) 12-сегментная анатомическая рукоять с 3 подпальцевыми выемками, лайнером и 3 стальными винтами
     * 3) Металлическая гарда-больстер + насечки под большой палец
     * 4) 16-сегментный изогнутый клинок-коготь с гранями спусков, кровостоком и сияющей режущей кромкой
     */
    public static void drawKarambitGeometry(Matrix4f mat, String skinMode) {
        int customCol = ColorEngine.getKarambitColor();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder tris = tess.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);
        BufferBuilder lines = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        int gripMain = 0xFF13151E;
        int gripBevel = 0xFF1E2230;
        int gripDark = 0xFF0A0B10;
        int linerCol = ColorEngine.withAlpha(getSkinColor(skinMode, customCol, 0.55f), 255);
        int metalBolster = 0xFF3A4154;
        int metalHighlight = 0xFF94A3B8;

        // ============================================================
        // 1. КОЛЬЦО ДЛЯ ПАЛЬЦА (24 сегмента, фасочный 3D-профиль)
        // ============================================================
        int ringSegs = 24;
        float ringCx = -0.255f, ringCy = -0.025f;
        float rIn = 0.058f, rMidIn = 0.068f, rMidOut = 0.088f, rOut = 0.098f;
        float zFlat = 0.019f, zEdge = 0.011f;

        for (int i = 0; i < ringSegs; i++) {
            double a1 = (2.0 * Math.PI * i) / ringSegs;
            double a2 = (2.0 * Math.PI * (i + 1)) / ringSegs;
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            float c2 = (float) Math.cos(a2), s2 = (float) Math.sin(a2);

            float ix1 = ringCx + c1 * rIn, iy1 = ringCy + s1 * rIn;
            float ix2 = ringCx + c2 * rIn, iy2 = ringCy + s2 * rIn;
            float mix1 = ringCx + c1 * rMidIn, miy1 = ringCy + s1 * rMidIn;
            float mix2 = ringCx + c2 * rMidIn, miy2 = ringCy + s2 * rMidIn;
            float mox1 = ringCx + c1 * rMidOut, moy1 = ringCy + s1 * rMidOut;
            float mox2 = ringCx + c2 * rMidOut, moy2 = ringCy + s2 * rMidOut;
            float ox1 = ringCx + c1 * rOut, oy1 = ringCy + s1 * rOut;
            float ox2 = ringCx + c2 * rOut, oy2 = ringCy + s2 * rOut;

            // Передняя и задняя плоские грани + скошенные фаски
            addQuad(tris, mat, mix1, miy1, zFlat, mox1, moy1, zFlat, mox2, moy2, zFlat, mix2, miy2, zFlat, gripMain);
            addQuad(tris, mat, mix1, miy1, -zFlat, mix2, miy2, -zFlat, mox2, moy2, -zFlat, mox1, moy1, -zFlat, gripMain);

            addQuad(tris, mat, ix1, iy1, zEdge, mix1, miy1, zFlat, mix2, miy2, zFlat, ix2, iy2, zEdge, gripBevel);
            addQuad(tris, mat, ix1, iy1, -zEdge, ix2, iy2, -zEdge, mix2, miy2, -zFlat, mix1, miy1, -zFlat, gripBevel);
            addQuad(tris, mat, mox1, moy1, zFlat, ox1, oy1, zEdge, ox2, oy2, zEdge, mox2, moy2, zFlat, gripBevel);
            addQuad(tris, mat, mox1, moy1, -zFlat, mox2, moy2, -zFlat, ox2, oy2, -zEdge, ox1, oy1, -zEdge, gripBevel);

            // Внутренний и внешний ободки с цветным лайнером
            addQuad(tris, mat, ix1, iy1, zEdge, ix2, iy2, zEdge, ix2, iy2, -zEdge, ix1, iy1, -zEdge, metalBolster);
            addQuad(tris, mat, ox1, oy1, zEdge, ox1, oy1, -zEdge, ox2, oy2, -zEdge, ox2, oy2, zEdge, linerCol);

            addLine(lines, mat, ox1, oy1, zEdge, ox2, oy2, zEdge, ColorEngine.brighten(linerCol, 0.25f));
            addLine(lines, mat, ix1, iy1, zEdge, ix2, iy2, zEdge, metalHighlight);
        }

        // ============================================================
        // 2. АНАТОМИЧЕСКАЯ РУКОЯТЬ (12 сегментов + 3 выемки под пальцы)
        // ============================================================
        int gripSegs = 12;
        float[] gx = new float[gripSegs + 1];
        float[] gTop = new float[gripSegs + 1];
        float[] gBot = new float[gripSegs + 1];

        for (int i = 0; i <= gripSegs; i++) {
            float t = (float) i / gripSegs;
            gx[i] = -0.175f + t * 0.245f; // от -0.175 до +0.070
            // Плавный изгиб спинки рукояти
            float arch = (float) Math.sin(t * Math.PI) * 0.042f;
            gTop[i] = 0.036f + arch - t * 0.008f;
            // 3 выраженные подпальцевые выемки снизу
            float fingerGrooves = (float) Math.abs(Math.sin(t * Math.PI * 3.0)) * 0.018f;
            float guardDip = (t > 0.82f) ? -((t - 0.82f) / 0.18f) * 0.026f : 0f;
            gBot[i] = -0.032f + arch * 0.72f + fingerGrooves + guardDip;
        }

        float zGripFull = 0.024f;
        float zGripCh = 0.015f;
        for (int i = 0; i < gripSegs; i++) {
            float x1 = gx[i], x2 = gx[i + 1];
            float t1 = gTop[i], t2 = gTop[i + 1];
            float b1 = gBot[i], b2 = gBot[i + 1];
            float tm1 = t1 - 0.010f, tm2 = t2 - 0.010f;
            float bm1 = b1 + 0.010f, bm2 = b2 + 0.010f;

            boolean isBolster = (i >= gripSegs - 2);
            int sideC = isBolster ? metalBolster : ((i % 2 == 0) ? gripMain : gripDark);
            int chC = isBolster ? metalHighlight : gripBevel;

            // Боковые накладки (левая и правая)
            addQuad(tris, mat, x1, tm1, zGripFull, x2, tm2, zGripFull, x2, bm2, zGripFull, x1, bm1, zGripFull, sideC);
            addQuad(tris, mat, x1, tm1, -zGripFull, x1, bm1, -zGripFull, x2, bm2, -zGripFull, x2, tm2, -zGripFull, sideC);

            // Верхние и нижние скошенные фаски
            addQuad(tris, mat, x1, t1, zGripCh, x2, t2, zGripCh, x2, tm2, zGripFull, x1, tm1, zGripFull, chC);
            addQuad(tris, mat, x1, t1, -zGripCh, x1, tm1, -zGripFull, x2, tm2, -zGripFull, x2, t2, -zGripCh, chC);
            addQuad(tris, mat, x1, bm1, zGripFull, x2, bm2, zGripFull, x2, b2, zGripCh, x1, b1, zGripCh, chC);
            addQuad(tris, mat, x1, bm1, -zGripFull, x1, b1, -zGripCh, x2, b2, -zGripCh, x2, bm2, -zGripFull, chC);

            // Цветной металлический лайнер по спинке и животу рукояти
            addQuad(tris, mat, x1, t1, zGripCh, x1, t1, -zGripCh, x2, t2, -zGripCh, x2, t2, zGripCh, linerCol);
            addQuad(tris, mat, x1, b1, zGripCh, x2, b2, zGripCh, x2, b2, -zGripCh, x1, b1, -zGripCh, linerCol);

            // Тонкие линии акцента
            addLine(lines, mat, x1, t1, zGripCh, x2, t2, zGripCh, ColorEngine.brighten(linerCol, 0.25f));
            addLine(lines, mat, x1, b1, zGripCh, x2, b2, zGripCh, ColorEngine.darken(linerCol, 0.85f));
        }

        // 3 стальных винта на накладках рукояти (с обеих сторон)
        float[] boltX = {-0.125f, -0.045f, 0.032f};
        float[] boltY = { 0.016f,  0.030f, 0.014f};
        for (int b = 0; b < boltX.length; b++) {
            float rBolt = (b == 2) ? 0.011f : 0.008f;
            drawBolt(tris, mat, boltX[b], boltY[b], zGripFull + 0.002f, rBolt, metalHighlight);
            drawBolt(tris, mat, boltX[b], boltY[b], -zGripFull - 0.002f, rBolt, metalHighlight);
        }

        // ============================================================
        // 3. ИЗОГНУТЫЙ КЛИНОК-КОГОТЬ (16 плавных сегментов с гранями спусков!)
        // ============================================================
        int bladeSegs = 16;
        float[] spX = new float[bladeSegs + 1], spY = new float[bladeSegs + 1];
        float[] rgX = new float[bladeSegs + 1], rgY = new float[bladeSegs + 1];
        float[] edX = new float[bladeSegs + 1], edY = new float[bladeSegs + 1];
        float[] spZ = new float[bladeSegs + 1], rgZ = new float[bladeSegs + 1];

        for (int i = 0; i <= bladeSegs; i++) {
            float t = (float) i / bladeSegs;
            // Кубическая кривая обуха керамбита (изящный коготь, как в CS2)
            spX[i] = cubic(t, 0.068f, 0.210f, 0.345f, 0.395f);
            spY[i] = cubic(t, 0.056f, 0.048f, -0.055f, -0.255f);

            // Внутренняя режущая кромка (вогнутая дуга, сходится в остриё)
            edX[i] = cubic(t, 0.068f, 0.165f, 0.275f, 0.395f);
            edY[i] = cubic(t, -0.046f, -0.048f, -0.115f, -0.255f);

            // Линия ребра спуска (bevel ridge — даёт объём и игру света на клинке!)
            float ridgeBias = 0.56f - 0.08f * t;
            rgX[i] = spX[i] * ridgeBias + edX[i] * (1f - ridgeBias);
            rgY[i] = spY[i] * ridgeBias + edY[i] * (1f - ridgeBias);

            // Толщина клинка плавно сужается к острию
            float taper = (float) Math.pow(1.0 - t, 0.85);
            spZ[i] = 0.0115f * taper;
            rgZ[i] = 0.0135f * taper;
        }

        for (int i = 0; i < bladeSegs; i++) {
            float tMid = (i + 0.5f) / bladeSegs;
            int baseCol = getSkinColor(skinMode, customCol, tMid);
            int upperFacetCol = ColorEngine.darken(baseCol, 0.72f);
            int lowerBevelCol = ColorEngine.brighten(baseCol, 0.16f);
            int spineCol = ColorEngine.darken(baseCol, 0.52f);
            int razorGlow = ColorEngine.brighten(baseCol, 0.48f);

            // 1) Верхняя плоскость клинка (от обуха до ребра спуска)
            addQuad(tris, mat, spX[i], spY[i], spZ[i], spX[i + 1], spY[i + 1], spZ[i + 1],
                    rgX[i + 1], rgY[i + 1], rgZ[i + 1], rgX[i], rgY[i], rgZ[i], upperFacetCol);
            addQuad(tris, mat, spX[i], spY[i], -spZ[i], rgX[i], rgY[i], -rgZ[i],
                    rgX[i + 1], rgY[i + 1], -rgZ[i + 1], spX[i + 1], spY[i + 1], -spZ[i + 1], upperFacetCol);

            // 2) Бритвенный вогнутый спуск (от ребра спуска до острой кромки z = 0)
            addQuad(tris, mat, rgX[i], rgY[i], rgZ[i], rgX[i + 1], rgY[i + 1], rgZ[i + 1],
                    edX[i + 1], edY[i + 1], 0f, edX[i], edY[i], 0f, lowerBevelCol);
            addQuad(tris, mat, rgX[i], rgY[i], -rgZ[i], edX[i], edY[i], 0f,
                    edX[i + 1], edY[i + 1], 0f, rgX[i + 1], rgY[i + 1], -rgZ[i + 1], lowerBevelCol);

            // 3) Обух клинка (верхний торец)
            addQuad(tris, mat, spX[i], spY[i], spZ[i], spX[i], spY[i], -spZ[i],
                    spX[i + 1], spY[i + 1], -spZ[i + 1], spX[i + 1], spY[i + 1], spZ[i + 1], spineCol);

            // 4) Чёткие металлические блики и сияющая режущая кромка
            addLine(lines, mat, edX[i], edY[i], 0f, edX[i + 1], edY[i + 1], 0f, 0xFFFFFFFF);
            addLine(lines, mat, rgX[i], rgY[i], rgZ[i] + 0.0008f, rgX[i + 1], rgY[i + 1], rgZ[i + 1] + 0.0008f, razorGlow);
            addLine(lines, mat, rgX[i], rgY[i], -rgZ[i] - 0.0008f, rgX[i + 1], rgY[i + 1], -rgZ[i + 1] - 0.0008f, razorGlow);
            addLine(lines, mat, spX[i], spY[i], spZ[i], spX[i + 1], spY[i + 1], spZ[i + 1], ColorEngine.withAlpha(razorGlow, 170));

            // Кровосток (тёмная линия на верхней грани в средней части клинка)
            if (i >= 2 && i <= 10) {
                float fx1 = spX[i] * 0.65f + rgX[i] * 0.35f;
                float fy1 = spY[i] * 0.65f + rgY[i] * 0.35f;
                float fx2 = spX[i + 1] * 0.65f + rgX[i + 1] * 0.35f;
                float fy2 = spY[i + 1] * 0.65f + rgY[i + 1] * 0.35f;
                addLine(lines, mat, fx1, fy1, rgZ[i] + 0.001f, fx2, fy2, rgZ[i + 1] + 0.001f, 0xCC06070B);
                addLine(lines, mat, fx1, fy1, -rgZ[i] - 0.001f, fx2, fy2, -rgZ[i + 1] - 0.001f, 0xCC06070B);
            }
        }

        BuiltBuffer builtTris = tris.endNullable();
        if (builtTris != null) BufferRenderer.drawWithGlobalProgram(builtTris);

        BuiltBuffer builtLines = lines.endNullable();
        if (builtLines != null) BufferRenderer.drawWithGlobalProgram(builtLines);

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static int getSkinColor(String skinMode, int customCol, float t) {
        return switch (skinMode) {
            case "Fade" -> {
                if (t < 0.45f) yield ColorEngine.lerpColor(0xFF4F46E5, 0xFFDB2777, t / 0.45f);
                yield ColorEngine.lerpColor(0xFFDB2777, 0xFFF59E0B, (t - 0.45f) / 0.55f);
            }
            case "Crimson" -> ColorEngine.lerpColor(0xFF7F1D1D, 0xFFF43F5E, t);
            case "Emerald" -> ColorEngine.lerpColor(0xFF065F46, 0xFF34D399, t);
            case "Carbon" -> ColorEngine.lerpColor(0xFF141824, 0xFF334155, t);
            default -> {
                // Doppler: глубокий тёмный сапфир переходит в выбранный пользователем цвет керамбита
                int deep = ColorEngine.darken(customCol, 0.38f);
                yield ColorEngine.lerpColor(deep, customCol, (float) Math.pow(t, 0.7));
            }
        };
    }

    private static void drawBolt(BufferBuilder tris, Matrix4f mat, float cx, float cy, float z, float r, int color) {
        int segs = 6;
        for (int i = 0; i < segs; i++) {
            double a1 = (2.0 * Math.PI * i) / segs;
            double a2 = (2.0 * Math.PI * (i + 1)) / segs;
            addTri(tris, mat, cx, cy, z,
                    cx + (float) Math.cos(a1) * r, cy + (float) Math.sin(a1) * r, z,
                    cx + (float) Math.cos(a2) * r, cy + (float) Math.sin(a2) * r, z, color);
        }
    }

    private static float cubic(float t, float p0, float p1, float p2, float p3) {
        float u = 1f - t;
        return u * u * u * p0 + 3f * u * u * t * p1 + 3f * u * t * t * p2 + t * t * t * p3;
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
