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
     * Высокополигональный 3D-керамбит из студии с 5 боевыми PvP-анимациями и 3D-шлейфом удара:
     * 1) Удар PvP (чередует рубящий слэш сверху и обратный комбо-свип с оборотом кольца)
     * 2) BlockHit 1.8 (при зажатой ПКМ — защитный наклон + отскок при ударе)
     * 3) Прокрутка на пальце (клавиша R — двойной спин 720° вокруг кольца)
     * 4) Тактическое доставание (клавиша F или смена слота — быстрый флип-выброс)
     * 5) Неоновый 3D-шлейф дугой (Slash Trail) при каждом ударе!
     */
    public static void renderFirstPerson(MatrixStack matrices, boolean isRightHand, float swingProgress,
                                         float inspectProgress, float drawProgress, boolean blocking,
                                         int comboStep, String skinMode) {
        matrices.push();

        float dir = isRightHand ? 1.0f : -1.0f;
        float scale = KarambitModule.karambitScale;

        // Выставляем идеальную PvP-позицию в руке (как в 3D-студии)
        matrices.translate(0.47f * dir, -0.35f, -0.70f);

        // 1. Анимация тактического доставания (F или смена слота)
        if (drawProgress > 0.001f && swingProgress <= 0.001f) {
            float easeOut = 1.0f - (float) Math.pow(1.0 - drawProgress, 3.0);
            float inv = 1.0f - easeOut;
            matrices.translate(0.18f * dir * inv, -0.38f * inv, 0.14f * inv);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(42f * inv));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-360f * inv * dir));
        }

        // 2. Анимация BlockHit 1.8 при удержании ПКМ
        if (blocking) {
            matrices.translate(-0.18f * dir, 0.09f, -0.06f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(42f * dir));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-26f));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-18f * dir));
        }

        // 3. Боевые PvP-анимации удара (чередование Комбо 1 и Комбо 2)
        if (swingProgress > 0.001f) {
            float sinS = (float) Math.sin(swingProgress * Math.PI);
            float ease = 1.0f - (float) Math.pow(1.0 - swingProgress, 2.3);
            if (blocking) {
                // Мягкий BlockHit-отскок 1.8
                matrices.translate(-0.07f * dir * sinS, 0.05f * sinS, -0.14f * sinS);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-34f * sinS));
            } else if (comboStep % 2 == 0) {
                // Комбо 1: резкий диагональный слэш сверху-вниз + подкрут кисти
                matrices.translate(-0.28f * dir * sinS, 0.14f * sinS - 0.16f * (float) Math.sin(swingProgress * Math.PI * 0.8), -0.32f * sinS);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-62f * sinS));
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(38f * dir * sinS));
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-46f * dir * sinS));
            } else {
                // Комбо 2: обратный режущий выпад + 360° оборот вокруг кольца пальца
                matrices.translate(-0.22f * dir * sinS, 0.15f * sinS, -0.28f * sinS);
                matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-42f * sinS));
                matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(26f * dir * sinS));
                matrices.translate(-0.26f * scale, -0.02f * scale, 0f);
                matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(360f * ease * dir));
                matrices.translate(0.26f * scale, 0.02f * scale, 0f);
            }
        } else if (inspectProgress > 0.001f) {
            // 4. Прокрутка на пальце (клавиша R — 720° вокруг кольца + демонстрация клинка)
            float lift = (float) Math.sin(inspectProgress * Math.PI);
            float spinEase = 1.0f - (float) Math.pow(1.0 - inspectProgress, 3.0);
            matrices.translate(-0.16f * dir * lift, 0.12f * lift, -0.08f * lift);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(28f * dir * lift));
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-18f * lift));
            matrices.translate(-0.26f * scale, -0.02f * scale, 0f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(720f * spinEase * dir));
            matrices.translate(0.26f * scale, 0.02f * scale, 0f);
        } else {
            // Живое дыхание кисти в покое
            double t = System.currentTimeMillis() / 490.0;
            matrices.translate(0f, (float) Math.sin(t) * 0.008f, 0f);
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float) Math.cos(t * 0.85) * 1.5f * dir));
        }

        // Базовая ориентация обратного хвата (коготь дугой вперёд и вниз)
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-64f * dir));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(15f * dir));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-11f));
        matrices.scale(scale, scale, scale);

        Matrix4f mat = matrices.peek().getPositionMatrix();
        drawKarambitGeometry(mat, skinMode);

        // 5. 3D-шлейф дугой (Slash Trail) во время удара!
        if (swingProgress > 0.05f && swingProgress < 0.88f && KarambitModule.slashTrail) {
            drawSlashTrail(mat, swingProgress, skinMode);
        }

        matrices.pop();
    }

    /**
     * Светящаяся 3D-лента следа удара за изогнутым клинком керамбита.
     */
    private static void drawSlashTrail(Matrix4f mat, float swingProgress, String skinMode) {
        float fade = (float) Math.sin(swingProgress * Math.PI);
        int trailCol = getSkinColor(skinMode, ColorEngine.getKarambitColor(), 0.85f);
        int brightTip = ColorEngine.brighten(trailCol, 0.45f);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.TRIANGLES, VertexFormats.POSITION_COLOR);

        int segs = 14;
        for (int i = 0; i < segs; i++) {
            float t1 = (float) i / segs;
            float t2 = (float) (i + 1) / segs;
            float a1 = -0.35f + t1 * 1.55f;
            float a2 = -0.35f + t2 * 1.55f;

            float rOuter = 0.44f;
            float rInner = 0.24f;

            float ox1 = 0.14f + (float) Math.cos(a1) * rOuter;
            float oy1 = -0.10f - (float) Math.sin(a1) * rOuter;
            float ix1 = 0.14f + (float) Math.cos(a1) * rInner;
            float iy1 = -0.10f - (float) Math.sin(a1) * rInner;

            float ox2 = 0.14f + (float) Math.cos(a2) * rOuter;
            float oy2 = -0.10f - (float) Math.sin(a2) * rOuter;
            float ix2 = 0.14f + (float) Math.cos(a2) * rInner;
            float iy2 = -0.10f - (float) Math.sin(a2) * rInner;

            int alphaOut1 = (int) (155 * fade * t1);
            int alphaOut2 = (int) (155 * fade * t2);
            int cOut1 = ColorEngine.withAlpha(brightTip, alphaOut1);
            int cOut2 = ColorEngine.withAlpha(brightTip, alphaOut2);
            int cIn1 = ColorEngine.withAlpha(trailCol, alphaOut1 / 5);
            int cIn2 = ColorEngine.withAlpha(trailCol, alphaOut2 / 5);

            putTriGrad(buf, mat, ox1, oy1, 0.005f, cOut1, ox2, oy2, 0.005f, cOut2, ix2, iy2, -0.02f, cIn2);
            putTriGrad(buf, mat, ox1, oy1, 0.005f, cOut1, ix2, iy2, -0.02f, cIn2, ix1, iy1, -0.02f, cIn1);
        }

        BuiltBuffer built = buf.endNullable();
        if (built != null) BufferRenderer.drawWithGlobalProgram(built);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    /**
     * Высокополигональная 3D-геометрия керамбита из 3D-студии:
     * - 28-сегментное фасочное кольцо с подшипниковой кромкой
     * - 16-сегментная карбоновая рукоять с 3 выемками, скошенными накладками, гардой и 3 винтами Torx
     * - 6 3D-зубцов насечки на обухе (jimping)
     * - 24-сегментный коготь-клинок с двумя спусками, кровостоком, объёмным ребром и бегущим бликом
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

        int gripDark = 0xFF0A0B10;
        int gripCarbonA = 0xFF131620;
        int gripCarbonB = 0xFF181C29;
        int gripBevel = 0xFF222838;
        int linerCol = ColorEngine.withAlpha(getSkinColor(skinMode, customCol, 0.65f), 255);
        int linerBright = ColorEngine.brighten(linerCol, 0.30f);
        int bolsterDark = 0xFF2B3142;
        int bolsterSteel = 0xFF566078;
        int metalChrome = 0xFFCBD5E1;

        // ============================================================
        // 1. 28-СЕГМЕНТНОЕ ФАСОЧНОЕ КОЛЬЦО ДЛЯ ПАЛЬЦА
        // ============================================================
        int ringSegs = 28;
        float ringCx = -0.265f, ringCy = -0.026f;
        float rIn = 0.058f, rMidIn = 0.068f, rMidOut = 0.090f, rOut = 0.102f;
        float zFlat = 0.021f, zEdge = 0.011f;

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

            int ringFace = (i % 2 == 0) ? gripCarbonA : gripCarbonB;
            // Лицевая и обратная грань + двойные скошенные фаски
            addQuad(tris, mat, mix1, miy1, zFlat, mox1, moy1, zFlat, mox2, moy2, zFlat, mix2, miy2, zFlat, ringFace);
            addQuad(tris, mat, mix1, miy1, -zFlat, mix2, miy2, -zFlat, mox2, moy2, -zFlat, mox1, moy1, -zFlat, ringFace);

            addQuad(tris, mat, ix1, iy1, zEdge, mix1, miy1, zFlat, mix2, miy2, zFlat, ix2, iy2, zEdge, gripBevel);
            addQuad(tris, mat, ix1, iy1, -zEdge, ix2, iy2, -zEdge, mix2, miy2, -zFlat, mix1, miy1, -zFlat, gripBevel);
            addQuad(tris, mat, mox1, moy1, zFlat, ox1, oy1, zEdge, ox2, oy2, zEdge, mox2, moy2, zFlat, gripBevel);
            addQuad(tris, mat, mox1, moy1, -zFlat, mox2, moy2, -zFlat, ox2, oy2, -zEdge, ox1, oy1, -zEdge, gripBevel);

            // Внутренний стальной ободок + внешний неоновый/цветной лайнер
            addQuad(tris, mat, ix1, iy1, zEdge, ix2, iy2, zEdge, ix2, iy2, -zEdge, ix1, iy1, -zEdge, bolsterSteel);
            addQuad(tris, mat, ox1, oy1, zEdge, ox1, oy1, -zEdge, ox2, oy2, -zEdge, ox2, oy2, zEdge, linerCol);

            addLine(lines, mat, ox1, oy1, zEdge, ox2, oy2, zEdge, linerBright);
            addLine(lines, mat, ix1, iy1, zEdge, ix2, iy2, zEdge, metalChrome);
        }

        // ============================================================
        // 2. 16-СЕГМЕНТНАЯ ЭРГОНОМИЧНАЯ КАРБОНОВАЯ РУКОЯТЬ + ГАРДА
        // ============================================================
        int gripSegs = 16;
        float[] gx = new float[gripSegs + 1];
        float[] gTop = new float[gripSegs + 1];
        float[] gBot = new float[gripSegs + 1];

        for (int i = 0; i <= gripSegs; i++) {
            float t = (float) i / gripSegs;
            gx[i] = -0.180f + t * 0.252f;
            float arch = (float) Math.sin(t * Math.PI) * 0.045f;
            gTop[i] = 0.038f + arch - t * 0.006f;
            // 3 выраженные подпальцевые выемки + передний упор гарды
            float grooves = (float) Math.abs(Math.sin(t * Math.PI * 3.0)) * 0.019f;
            float guardHook = (t > 0.80f) ? -((t - 0.80f) / 0.20f) * 0.032f : 0f;
            gBot[i] = -0.034f + arch * 0.72f + grooves + guardHook;
        }

        float zGripFull = 0.025f;
        float zGripCh = 0.015f;
        for (int i = 0; i < gripSegs; i++) {
            float x1 = gx[i], x2 = gx[i + 1];
            float t1 = gTop[i], t2 = gTop[i + 1];
            float b1 = gBot[i], b2 = gBot[i + 1];
            float tm1 = t1 - 0.010f, tm2 = t2 - 0.010f;
            float bm1 = b1 + 0.010f, bm2 = b2 + 0.010f;

            boolean isBolster = (i >= gripSegs - 3);
            int sideC = isBolster ? bolsterDark : ((i % 2 == 0) ? gripCarbonA : gripDark);
            int chC = isBolster ? bolsterSteel : gripBevel;

            // Боковые карбоновые накладки
            addQuad(tris, mat, x1, tm1, zGripFull, x2, tm2, zGripFull, x2, bm2, zGripFull, x1, bm1, zGripFull, sideC);
            addQuad(tris, mat, x1, tm1, -zGripFull, x1, bm1, -zGripFull, x2, bm2, -zGripFull, x2, tm2, -zGripFull, sideC);

            // Скошенные верхняя и нижняя фаски
            addQuad(tris, mat, x1, t1, zGripCh, x2, t2, zGripCh, x2, tm2, zGripFull, x1, tm1, zGripFull, chC);
            addQuad(tris, mat, x1, t1, -zGripCh, x1, tm1, -zGripFull, x2, tm2, -zGripFull, x2, t2, -zGripCh, chC);
            addQuad(tris, mat, x1, bm1, zGripFull, x2, bm2, zGripFull, x2, b2, zGripCh, x1, b1, zGripCh, chC);
            addQuad(tris, mat, x1, bm1, -zGripFull, x1, b1, -zGripCh, x2, b2, -zGripCh, x2, bm2, -zGripFull, chC);

            // Цветной металлический лайнер по контуру
            addQuad(tris, mat, x1, t1, zGripCh, x1, t1, -zGripCh, x2, t2, -zGripCh, x2, t2, zGripCh, linerCol);
            addQuad(tris, mat, x1, b1, zGripCh, x2, b2, zGripCh, x2, b2, -zGripCh, x1, b1, -zGripCh, linerCol);

            addLine(lines, mat, x1, t1, zGripCh, x2, t2, zGripCh, linerBright);
            addLine(lines, mat, x1, b1, zGripCh, x2, b2, zGripCh, ColorEngine.darken(linerCol, 0.85f));
        }

        // 3 стальных винта Torx с тёмным внутренним шестигранником с обеих сторон
        float[] boltX = {-0.130f, -0.048f, 0.036f};
        float[] boltY = { 0.017f,  0.033f, 0.016f};
        for (int b = 0; b < boltX.length; b++) {
            float rOuter = (b == 2) ? 0.013f : 0.0095f;
            float rInner = rOuter * 0.48f;
            drawBolt(tris, mat, boltX[b], boltY[b], zGripFull + 0.0018f, rOuter, metalChrome);
            drawBolt(tris, mat, boltX[b], boltY[b], zGripFull + 0.0024f, rInner, gripDark);
            drawBolt(tris, mat, boltX[b], boltY[b], -zGripFull - 0.0018f, rOuter, metalChrome);
            drawBolt(tris, mat, boltX[b], boltY[b], -zGripFull - 0.0024f, rInner, gripDark);
        }

        // ============================================================
        // 3. 24-СЕГМЕНТНЫЙ ИЗОГНУТЫЙ КЛИНОК-КОГОТЬ (CS2 STUDIO GEOMETRY)
        // ============================================================
        int bladeSegs = 24;
        float[] spX = new float[bladeSegs + 1], spY = new float[bladeSegs + 1];
        float[] rgX = new float[bladeSegs + 1], rgY = new float[bladeSegs + 1];
        float[] edX = new float[bladeSegs + 1], edY = new float[bladeSegs + 1];
        float[] spZ = new float[bladeSegs + 1], rgZ = new float[bladeSegs + 1];

        for (int i = 0; i <= bladeSegs; i++) {
            float t = (float) i / bladeSegs;
            // Идеальный агрессивный изгиб обуха керамбита
            spX[i] = cubic(t, 0.070f, 0.225f, 0.365f, 0.415f);
            spY[i] = cubic(t, 0.062f, 0.056f, -0.058f, -0.275f);

            // Глубокая вогнутая режущая кромка, сходящаяся в игольчатое остриё
            edX[i] = cubic(t, 0.070f, 0.170f, 0.285f, 0.415f);
            edY[i] = cubic(t, -0.052f, -0.050f, -0.125f, -0.275f);

            // Центральное ребро спуска (даёт реалистичную игру света и граней)
            float ridgeBias = 0.58f - 0.10f * t;
            rgX[i] = spX[i] * ridgeBias + edX[i] * (1f - ridgeBias);
            rgY[i] = spY[i] * ridgeBias + edY[i] * (1f - ridgeBias);

            float taper = (float) Math.pow(1.0 - t, 0.82);
            spZ[i] = 0.0115f * taper;
            rgZ[i] = 0.0145f * taper;
        }

        // Бегущий металлический блик по лезвию
        float shimmerPos = ((System.currentTimeMillis() % 2600L) / 2600f);

        for (int i = 0; i < bladeSegs; i++) {
            float tMid = (i + 0.5f) / bladeSegs;
            int baseCol = getSkinColor(skinMode, customCol, tMid);

            // Плавная металлическая вспышка блика
            float distShimmer = Math.abs(tMid - shimmerPos);
            float spec = Math.max(0f, 1f - distShimmer * 7f) * 0.26f;

            int upperFlatCol = ColorEngine.brighten(ColorEngine.darken(baseCol, 0.68f), spec * 0.7f);
            int hollowBevelCol = ColorEngine.brighten(baseCol, 0.14f + spec);
            int spineCol = ColorEngine.darken(baseCol, 0.46f);
            int razorEdgeCol = ColorEngine.brighten(baseCol, 0.52f);

            // 1) Верхняя плоскость обуха
            addQuad(tris, mat, spX[i], spY[i], spZ[i], spX[i + 1], spY[i + 1], spZ[i + 1],
                    rgX[i + 1], rgY[i + 1], rgZ[i + 1], rgX[i], rgY[i], rgZ[i], upperFlatCol);
            addQuad(tris, mat, spX[i], spY[i], -spZ[i], rgX[i], rgY[i], -rgZ[i],
                    rgX[i + 1], rgY[i + 1], -rgZ[i + 1], spX[i + 1], spY[i + 1], -spZ[i + 1], upperFlatCol);

            // 2) Бритвенный вогнутый спуск к кромке z = 0
            addQuad(tris, mat, rgX[i], rgY[i], rgZ[i], rgX[i + 1], rgY[i + 1], rgZ[i + 1],
                    edX[i + 1], edY[i + 1], 0f, edX[i], edY[i], 0f, hollowBevelCol);
            addQuad(tris, mat, rgX[i], rgY[i], -rgZ[i], edX[i], edY[i], 0f,
                    edX[i + 1], edY[i + 1], 0f, rgX[i + 1], rgY[i + 1], -rgZ[i + 1], hollowBevelCol);

            // 3) Торец обуха + 6 3D-зубцов насечки под большой палец у основания
            float toothBump = (i >= 1 && i <= 6 && i % 2 == 1) ? 0.008f : 0f;
            addQuad(tris, mat,
                    spX[i], spY[i] + toothBump, spZ[i],
                    spX[i], spY[i] + toothBump, -spZ[i],
                    spX[i + 1], spY[i + 1], -spZ[i + 1],
                    spX[i + 1], spY[i + 1], spZ[i + 1], spineCol);

            // 4) Тёмный 3D-кровосток (канал вдоль верхней грани)
            if (i >= 3 && i <= 15) {
                float fTop1x = spX[i] * 0.72f + rgX[i] * 0.28f;
                float fTop1y = spY[i] * 0.72f + rgY[i] * 0.28f;
                float fBot1x = spX[i] * 0.54f + rgX[i] * 0.46f;
                float fBot1y = spY[i] * 0.54f + rgY[i] * 0.46f;

                float fTop2x = spX[i + 1] * 0.72f + rgX[i + 1] * 0.28f;
                float fTop2y = spY[i + 1] * 0.72f + rgY[i + 1] * 0.28f;
                float fBot2x = spX[i + 1] * 0.54f + rgX[i + 1] * 0.46f;
                float fBot2y = spY[i + 1] * 0.54f + rgY[i + 1] * 0.46f;

                int fullerCol = ColorEngine.darken(baseCol, 0.26f);
                addQuad(tris, mat, fTop1x, fTop1y, rgZ[i] + 0.0007f, fTop2x, fTop2y, rgZ[i + 1] + 0.0007f,
                        fBot2x, fBot2y, rgZ[i + 1] + 0.0007f, fBot1x, fBot1y, rgZ[i] + 0.0007f, fullerCol);
                addQuad(tris, mat, fTop1x, fTop1y, -rgZ[i] - 0.0007f, fBot1x, fBot1y, -rgZ[i] - 0.0007f,
                        fBot2x, fBot2y, -rgZ[i + 1] - 0.0007f, fTop2x, fTop2y, -rgZ[i + 1] - 0.0007f, fullerCol);
            }

            // 5) Сияющая бритвенная кромка и грань ребра
            addLine(lines, mat, edX[i], edY[i], 0f, edX[i + 1], edY[i + 1], 0f, 0xFFFFFFFF);
            addLine(lines, mat, rgX[i], rgY[i], rgZ[i] + 0.0008f, rgX[i + 1], rgY[i + 1], rgZ[i + 1] + 0.0008f, razorEdgeCol);
            addLine(lines, mat, rgX[i], rgY[i], -rgZ[i] - 0.0008f, rgX[i + 1], rgY[i + 1], -rgZ[i + 1] - 0.0008f, razorEdgeCol);
            addLine(lines, mat, spX[i], spY[i], spZ[i], spX[i + 1], spY[i + 1], spZ[i + 1], ColorEngine.withAlpha(razorEdgeCol, 175));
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
            case "Crimson" -> ColorEngine.lerpColor(0xFF6B0F1A, 0xFFF43F5E, t);
            case "Emerald" -> ColorEngine.lerpColor(0xFF064E3B, 0xFF34D399, t);
            case "Ice" -> ColorEngine.lerpColor(0xFF64748B, 0xFFE0F2FE, t);
            case "Carbon" -> ColorEngine.lerpColor(0xFF11141E, 0xFF334155, t);
            default -> {
                int deep = ColorEngine.darken(customCol, 0.34f);
                yield ColorEngine.lerpColor(deep, customCol, (float) Math.pow(t, 0.72));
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
        float a = ((col >>> 24) & 0xFF) / 255f;
        float r = ((col >> 16) & 0xFF) / 255f;
        float g = ((col >> 8) & 0xFF) / 255f;
        float bl = (col & 0xFF) / 255f;
        b.vertex(m, x1, y1, z1).color(r, g, bl, a);
        b.vertex(m, x2, y2, z2).color(r, g, bl, a);
        b.vertex(m, x3, y3, z3).color(r, g, bl, a);
    }

    private static void putTriGrad(BufferBuilder b, Matrix4f m,
                                   float x1, float y1, float z1, int c1,
                                   float x2, float y2, float z2, int c2,
                                   float x3, float y3, float z3, int c3) {
        putV(b, m, x1, y1, z1, c1);
        putV(b, m, x2, y2, z2, c2);
        putV(b, m, x3, y3, z3, c3);
    }

    private static void putV(BufferBuilder b, Matrix4f m, float x, float y, float z, int col) {
        float a = ((col >>> 24) & 0xFF) / 255f;
        float r = ((col >> 16) & 0xFF) / 255f;
        float g = ((col >> 8) & 0xFF) / 255f;
        float bl = (col & 0xFF) / 255f;
        b.vertex(m, x, y, z).color(r, g, bl, a);
    }

    private static void addLine(BufferBuilder b, Matrix4f m,
                                float x1, float y1, float z1,
                                float x2, float y2, float z2, int col) {
        float a = ((col >>> 24) & 0xFF) / 255f;
        float r = ((col >> 16) & 0xFF) / 255f;
        float g = ((col >> 8) & 0xFF) / 255f;
        float bl = (col & 0xFF) / 255f;
        b.vertex(m, x1, y1, z1).color(r, g, bl, a);
        b.vertex(m, x2, y2, z2).color(r, g, bl, a);
    }
}
