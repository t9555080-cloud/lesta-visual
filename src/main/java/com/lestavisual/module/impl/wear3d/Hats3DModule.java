package com.lestavisual.module.impl.wear3d;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.render.Batch3DRenderer;
import com.lestavisual.theme.ColorEngine;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class Hats3DModule extends Module {
    public Hats3DModule() {
        super("3D Hats", "7 красивых 3D-шляп на голову (вид от 3-го лица)", Category.WEAR3D, true,
                "China Hat", "Crown", "Angel Halo", "Demon Horns", "Wizard Hat", "Cyber Ears", "Top Hat");
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        if (mc.player == null || mc.options.getPerspective().isFirstPerson()) return;

        float td = context.tickCounter().getTickDelta(true);
        double px = MathHelper.lerp(td, mc.player.prevX, mc.player.getX());
        double py = MathHelper.lerp(td, mc.player.prevY, mc.player.getY());
        double pz = MathHelper.lerp(td, mc.player.prevZ, mc.player.getZ());

        // Центр головы игрока (над плечами)
        double eyeOffset = mc.player.getStandingEyeHeight() - 0.12;
        Vec3d headPivot = new Vec3d(px, py + eyeOffset, pz);

        double yawRad = Math.toRadians(-MathHelper.lerpAngleDegrees(td, mc.player.prevHeadYaw, mc.player.headYaw));
        double pitchRad = Math.toRadians(mc.player.getPitch(td));

        int mainCol = ColorEngine.getHatColor();
        int darkCol = ColorEngine.withAlpha(0xFF14141E, 235);
        int midCol = ColorEngine.withAlpha(ColorEngine.darken(mainCol, 0.72f), 220);
        int brightCol = ColorEngine.withAlpha(mainCol, 230);
        int edgeCol = ColorEngine.withGlowAlpha(ColorEngine.brighten(mainCol, 0.25f), 245);

        String mode = getCurrentMode();

        switch (mode) {
            case "China Hat" -> {
                // Многослойная китайская 3D-шляпа: тёмный конус + светящаяся кромка + вершина
                Batch3DRenderer.addFrustumLocal(headPivot, yawRad, pitchRad,
                        0, 0.34, 0, 0.62, 0, 0.68, 0, 0.02, 24,
                        ColorEngine.withAlpha(0xFF161620, 225),
                        ColorEngine.withAlpha(ColorEngine.darken(mainCol, 0.35f), 225),
                        edgeCol, true);
                // Светящееся кольцо по внутреннему поясу
                Batch3DRenderer.addFrustumLocal(headPivot, yawRad, pitchRad,
                        0, 0.36, 0, 0.56, 0, 0.40, 0, 0.48, 24,
                        brightCol, midCol, edgeCol, true);
                // Верхушка
                Vec3d apex = Batch3DRenderer.transformLocal(headPivot, 0, 0.71, 0, yawRad, pitchRad);
                Batch3DRenderer.addOctahedron(apex, 0.055, 0.065, System.currentTimeMillis() / 500.0, brightCol, edgeCol, true);
            }
            case "Crown" -> {
                // Королевская 3D-корона с 8 зубцами и светящимися кристаллами
                int goldBase = ColorEngine.withAlpha(ColorEngine.darken(mainCol, 0.85f), 240);
                int goldShade = ColorEngine.withAlpha(ColorEngine.darken(mainCol, 0.60f), 240);
                Batch3DRenderer.addFrustumLocal(headPivot, yawRad, pitchRad,
                        0, 0.35, 0, 0.31, 0, 0.47, 0, 0.33, 16,
                        goldBase, goldShade, edgeCol, true);

                int spikes = 8;
                for (int i = 0; i < spikes; i++) {
                    double a1 = (2.0 * Math.PI * i) / spikes;
                    double aMid = a1 + (Math.PI / spikes);
                    double a2 = (2.0 * Math.PI * (i + 1)) / spikes;
                    Vec3d b1 = Batch3DRenderer.transformLocal(headPivot, Math.cos(a1) * 0.33, 0.47, Math.sin(a1) * 0.33, yawRad, pitchRad);
                    Vec3d b2 = Batch3DRenderer.transformLocal(headPivot, Math.cos(a2) * 0.33, 0.47, Math.sin(a2) * 0.33, yawRad, pitchRad);
                    Vec3d tip = Batch3DRenderer.transformLocal(headPivot, Math.cos(aMid) * 0.36, 0.65, Math.sin(aMid) * 0.36, yawRad, pitchRad);
                    Batch3DRenderer.addTri(b1, b2, tip, brightCol, true);
                    Batch3DRenderer.addLine(b1, tip, edgeCol, true);
                    Batch3DRenderer.addLine(b2, tip, edgeCol, true);
                    // Драгоценный камень на кончике
                    Batch3DRenderer.addOctahedron(tip, 0.032, 0.042, aMid, 0xFFFFFFFF, edgeCol, true);
                }
            }
            case "Angel Halo" -> {
                // Объёмный 3D-тор (настоящее 3D-кольцо с толщиной, мягко парит)
                double bob = Math.sin(System.currentTimeMillis() / 360.0) * 0.035;
                Batch3DRenderer.addTorusLocal(headPivot, yawRad, pitchRad,
                        0.60 + bob, 0.34, 0.038, 26, 8,
                        ColorEngine.withGlowAlpha(mainCol, 200), edgeCol, true);
                Batch3DRenderer.addTorusLocal(headPivot, yawRad, pitchRad,
                        0.60 + bob, 0.34, 0.018, 20, 6,
                        0xEEFFFFFF, 0, true);
            }
            case "Demon Horns" -> {
                // Изогнутые многосегментные 3D-рога демона
                for (int side : new int[]{-1, 1}) {
                    double[] cx = {0.22 * side, 0.33 * side, 0.41 * side, 0.40 * side};
                    double[] cy = {0.34, 0.46, 0.60, 0.74};
                    double[] cz = {-0.04, -0.09, -0.17, -0.24};
                    double[] rad = {0.072, 0.056, 0.036, 0.005};
                    for (int seg = 0; seg < 3; seg++) {
                        int fill1 = (seg == 0) ? darkCol : midCol;
                        int fill2 = (seg == 2) ? brightCol : darkCol;
                        Batch3DRenderer.addFrustumLocal(headPivot, yawRad, pitchRad,
                                cx[seg], cy[seg], cz[seg], rad[seg],
                                cx[seg + 1] - cx[seg], cy[seg + 1], cz[seg + 1] - cz[seg], rad[seg + 1],
                                10, fill1, fill2, edgeCol, true);
                    }
                }
            }
            case "Wizard Hat" -> {
                // Широкие поля + изогнутый остроконечный колпак мага + светящийся пояс
                Batch3DRenderer.addFrustumLocal(headPivot, yawRad, pitchRad,
                        0, 0.36, 0, 0.56, 0, 0.39, 0, 0.30, 22,
                        darkCol, ColorEngine.withAlpha(0xFF1C1C28, 240), edgeCol, true);
                // Пояс
                Batch3DRenderer.addFrustumLocal(headPivot, yawRad, pitchRad,
                        0, 0.39, 0, 0.30, 0, 0.47, 0, 0.27, 20,
                        brightCol, midCol, edgeCol, true);
                // Основной колпак + изогнутый кончик
                Batch3DRenderer.addFrustumLocal(headPivot, yawRad, pitchRad,
                        0, 0.47, 0, 0.27, 0.05, 0.78, -0.08, 0.11, 18,
                        darkCol, ColorEngine.withAlpha(0xFF191926, 240), 0, true);
                Batch3DRenderer.addFrustumLocal(headPivot, yawRad, pitchRad,
                        0.05, 0.78, -0.08, 0.11, 0.12, 1.02, -0.22, 0.004, 14,
                        darkCol, midCol, edgeCol, true);
            }
            case "Cyber Ears" -> {
                // Тёмный ободок + 2 объёмных кибер-ушка с неоновыми вставками
                Batch3DRenderer.addLocalBox(headPivot, yawRad, pitchRad, -0.29, 0.35, -0.05, 0.29, 0.41, 0.05, darkCol, edgeCol, true);
                for (int side : new int[]{-1, 1}) {
                    Vec3d bOut = Batch3DRenderer.transformLocal(headPivot, 0.27 * side, 0.40, 0.0, yawRad, pitchRad);
                    Vec3d bIn = Batch3DRenderer.transformLocal(headPivot, 0.08 * side, 0.40, 0.0, yawRad, pitchRad);
                    Vec3d bBack = Batch3DRenderer.transformLocal(headPivot, 0.18 * side, 0.40, -0.09, yawRad, pitchRad);
                    Vec3d bFront = Batch3DRenderer.transformLocal(headPivot, 0.18 * side, 0.40, 0.07, yawRad, pitchRad);
                    Vec3d tip = Batch3DRenderer.transformLocal(headPivot, 0.26 * side, 0.68, -0.01, yawRad, pitchRad);

                    Batch3DRenderer.addTri(bOut, bFront, tip, darkCol, true);
                    Batch3DRenderer.addTri(bIn, bFront, tip, darkCol, true);
                    Batch3DRenderer.addTri(bOut, bBack, tip, darkCol, true);
                    Batch3DRenderer.addTri(bIn, bBack, tip, darkCol, true);

                    Batch3DRenderer.addLine(bOut, tip, edgeCol, true);
                    Batch3DRenderer.addLine(bIn, tip, edgeCol, true);

                    // Светящаяся внутренняя вставка спереди
                    Vec3d i1 = Batch3DRenderer.transformLocal(headPivot, 0.23 * side, 0.44, 0.05, yawRad, pitchRad);
                    Vec3d i2 = Batch3DRenderer.transformLocal(headPivot, 0.13 * side, 0.44, 0.05, yawRad, pitchRad);
                    Vec3d iTip = Batch3DRenderer.transformLocal(headPivot, 0.22 * side, 0.61, 0.03, yawRad, pitchRad);
                    Batch3DRenderer.addTri(i1, i2, iTip, brightCol, true);
                }
            }
            case "Top Hat" -> {
                // Элегантный чёрный 3D-цилиндр со светящейся лентой
                Batch3DRenderer.addFrustumLocal(headPivot, yawRad, pitchRad,
                        0, 0.35, 0, 0.44, 0, 0.38, 0, 0.44, 22,
                        darkCol, ColorEngine.withAlpha(0xFF181822, 245), edgeCol, true);
                // Лента
                Batch3DRenderer.addFrustumLocal(headPivot, yawRad, pitchRad,
                        0, 0.38, 0, 0.30, 0, 0.47, 0, 0.30, 20,
                        brightCol, midCol, edgeCol, true);
                // Основная тулья цилиндра
                Batch3DRenderer.addFrustumLocal(headPivot, yawRad, pitchRad,
                        0, 0.47, 0, 0.295, 0, 0.84, 0, 0.315, 20,
                        darkCol, ColorEngine.withAlpha(0xFF15151E, 245), edgeCol, true);
            }
        }
    }
}
