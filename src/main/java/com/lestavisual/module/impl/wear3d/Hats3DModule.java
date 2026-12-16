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
        super("3D Hats", "7 3D-шляп (двигаются и поворачиваются вместе с головой)", Category.WEAR3D, true,
                "China Hat", "Crown", "Angel Halo", "Demon Horns", "Wizard Hat", "Cyber Ears", "Top Hat");
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        if (mc.player == null || mc.options.getPerspective().isFirstPerson()) return;

        float td = context.tickCounter().getTickDelta(true);
        double px = MathHelper.lerp(td, mc.player.prevX, mc.player.getX());
        double py = MathHelper.lerp(td, mc.player.prevY, mc.player.getY());
        double pz = MathHelper.lerp(td, mc.player.prevZ, mc.player.getZ());

        // Точка шеи (ось вращения головы игрока в Minecraft: y + 1.50)
        double neckY = py + (mc.player.isInSneakingPose() ? 1.24 : 1.50);
        Vec3d neckPivot = new Vec3d(px, neckY, pz);

        float headYaw = MathHelper.lerpAngleDegrees(td, mc.player.prevHeadYaw, mc.player.headYaw);
        float headPitch = mc.player.getPitch(td);

        int mainCol = ColorEngine.getHatColor();
        int darkCol = ColorEngine.withAlpha(0xFF14141E, 235);
        int midCol = ColorEngine.withAlpha(ColorEngine.darken(mainCol, 0.72f), 220);
        int brightCol = ColorEngine.withAlpha(mainCol, 230);
        int edgeCol = ColorEngine.withGlowAlpha(ColorEngine.brighten(mainCol, 0.25f), 245);

        // В локальных координатах относительно шеи: макушка головы находится на y = +0.50
        switch (getCurrentMode()) {
            case "China Hat" -> {
                Batch3DRenderer.addFrustumLocal(neckPivot, headYaw, headPitch,
                        0, 0.48, 0, 0.62, 0, 0.82, 0, 0.02, 24,
                        ColorEngine.withAlpha(0xFF161620, 225),
                        ColorEngine.withAlpha(ColorEngine.darken(mainCol, 0.35f), 225),
                        edgeCol, true);
                Batch3DRenderer.addFrustumLocal(neckPivot, headYaw, headPitch,
                        0, 0.50, 0, 0.56, 0, 0.54, 0, 0.48, 24,
                        brightCol, midCol, edgeCol, true);
                Vec3d apex = Batch3DRenderer.transformEntityLocal(neckPivot, 0, 0.85, 0, headYaw, headPitch);
                Batch3DRenderer.addOctahedron(apex, 0.055, 0.065, System.currentTimeMillis() / 500.0, brightCol, edgeCol, true);
            }
            case "Crown" -> {
                int goldBase = ColorEngine.withAlpha(ColorEngine.darken(mainCol, 0.85f), 240);
                int goldShade = ColorEngine.withAlpha(ColorEngine.darken(mainCol, 0.60f), 240);
                Batch3DRenderer.addFrustumLocal(neckPivot, headYaw, headPitch,
                        0, 0.49, 0, 0.31, 0, 0.61, 0, 0.33, 16,
                        goldBase, goldShade, edgeCol, true);
                int spikes = 8;
                for (int i = 0; i < spikes; i++) {
                    double a1 = (2.0 * Math.PI * i) / spikes;
                    double aMid = a1 + (Math.PI / spikes);
                    double a2 = (2.0 * Math.PI * (i + 1)) / spikes;
                    Vec3d b1 = Batch3DRenderer.transformEntityLocal(neckPivot, Math.cos(a1) * 0.33, 0.61, Math.sin(a1) * 0.33, headYaw, headPitch);
                    Vec3d b2 = Batch3DRenderer.transformEntityLocal(neckPivot, Math.cos(a2) * 0.33, 0.61, Math.sin(a2) * 0.33, headYaw, headPitch);
                    Vec3d tip = Batch3DRenderer.transformEntityLocal(neckPivot, Math.cos(aMid) * 0.36, 0.79, Math.sin(aMid) * 0.36, headYaw, headPitch);
                    Batch3DRenderer.addTri(b1, b2, tip, brightCol, true);
                    Batch3DRenderer.addLine(b1, tip, edgeCol, true);
                    Batch3DRenderer.addLine(b2, tip, edgeCol, true);
                    Batch3DRenderer.addOctahedron(tip, 0.032, 0.042, aMid, 0xFFFFFFFF, edgeCol, true);
                }
            }
            case "Angel Halo" -> {
                double bob = Math.sin(System.currentTimeMillis() / 360.0) * 0.035;
                Batch3DRenderer.addTorusLocal(neckPivot, headYaw, headPitch,
                        0.72 + bob, 0.34, 0.038, 26, 8,
                        ColorEngine.withGlowAlpha(mainCol, 200), edgeCol, true);
                Batch3DRenderer.addTorusLocal(neckPivot, headYaw, headPitch,
                        0.72 + bob, 0.34, 0.018, 20, 6,
                        0xEEFFFFFF, 0, true);
            }
            case "Demon Horns" -> {
                for (int side : new int[]{-1, 1}) {
                    double[] cx = {0.22 * side, 0.33 * side, 0.41 * side, 0.40 * side};
                    double[] cy = {0.48, 0.60, 0.74, 0.88};
                    double[] cz = {-0.04, -0.09, -0.17, -0.24};
                    double[] rad = {0.072, 0.056, 0.036, 0.005};
                    for (int seg = 0; seg < 3; seg++) {
                        int fill1 = (seg == 0) ? darkCol : midCol;
                        int fill2 = (seg == 2) ? brightCol : darkCol;
                        Batch3DRenderer.addFrustumLocal(neckPivot, headYaw, headPitch,
                                cx[seg], cy[seg], cz[seg], rad[seg],
                                cx[seg + 1] - cx[seg], cy[seg + 1], cz[seg + 1] - cz[seg], rad[seg + 1],
                                10, fill1, fill2, edgeCol, true);
                    }
                }
            }
            case "Wizard Hat" -> {
                Batch3DRenderer.addFrustumLocal(neckPivot, headYaw, headPitch,
                        0, 0.50, 0, 0.56, 0, 0.53, 0, 0.30, 22,
                        darkCol, ColorEngine.withAlpha(0xFF1C1C28, 240), edgeCol, true);
                Batch3DRenderer.addFrustumLocal(neckPivot, headYaw, headPitch,
                        0, 0.53, 0, 0.30, 0, 0.61, 0, 0.27, 20,
                        brightCol, midCol, edgeCol, true);
                Batch3DRenderer.addFrustumLocal(neckPivot, headYaw, headPitch,
                        0, 0.61, 0, 0.27, 0.05, 0.92, -0.08, 0.11, 18,
                        darkCol, ColorEngine.withAlpha(0xFF191926, 240), 0, true);
                Batch3DRenderer.addFrustumLocal(neckPivot, headYaw, headPitch,
                        0.05, 0.92, -0.08, 0.11, 0.12, 1.16, -0.22, 0.004, 14,
                        darkCol, midCol, edgeCol, true);
            }
            case "Cyber Ears" -> {
                Batch3DRenderer.addLocalBox(neckPivot, headYaw, headPitch, -0.29, 0.49, -0.05, 0.29, 0.55, 0.05, darkCol, edgeCol, true);
                for (int side : new int[]{-1, 1}) {
                    Vec3d bOut = Batch3DRenderer.transformEntityLocal(neckPivot, 0.27 * side, 0.54, 0.0, headYaw, headPitch);
                    Vec3d bIn = Batch3DRenderer.transformEntityLocal(neckPivot, 0.08 * side, 0.54, 0.0, headYaw, headPitch);
                    Vec3d bBack = Batch3DRenderer.transformEntityLocal(neckPivot, 0.18 * side, 0.54, -0.09, headYaw, headPitch);
                    Vec3d bFront = Batch3DRenderer.transformEntityLocal(neckPivot, 0.18 * side, 0.54, 0.07, headYaw, headPitch);
                    Vec3d tip = Batch3DRenderer.transformEntityLocal(neckPivot, 0.26 * side, 0.82, -0.01, headYaw, headPitch);

                    Batch3DRenderer.addTri(bOut, bFront, tip, darkCol, true);
                    Batch3DRenderer.addTri(bIn, bFront, tip, darkCol, true);
                    Batch3DRenderer.addTri(bOut, bBack, tip, darkCol, true);
                    Batch3DRenderer.addTri(bIn, bBack, tip, darkCol, true);
                    Batch3DRenderer.addLine(bOut, tip, edgeCol, true);
                    Batch3DRenderer.addLine(bIn, tip, edgeCol, true);

                    Vec3d i1 = Batch3DRenderer.transformEntityLocal(neckPivot, 0.23 * side, 0.58, 0.05, headYaw, headPitch);
                    Vec3d i2 = Batch3DRenderer.transformEntityLocal(neckPivot, 0.13 * side, 0.58, 0.05, headYaw, headPitch);
                    Vec3d iTip = Batch3DRenderer.transformEntityLocal(neckPivot, 0.22 * side, 0.75, 0.03, headYaw, headPitch);
                    Batch3DRenderer.addTri(i1, i2, iTip, brightCol, true);
                }
            }
            case "Top Hat" -> {
                Batch3DRenderer.addFrustumLocal(neckPivot, headYaw, headPitch,
                        0, 0.49, 0, 0.44, 0, 0.52, 0, 0.44, 22,
                        darkCol, ColorEngine.withAlpha(0xFF181822, 245), edgeCol, true);
                Batch3DRenderer.addFrustumLocal(neckPivot, headYaw, headPitch,
                        0, 0.52, 0, 0.30, 0, 0.61, 0, 0.30, 20,
                        brightCol, midCol, edgeCol, true);
                Batch3DRenderer.addFrustumLocal(neckPivot, headYaw, headPitch,
                        0, 0.61, 0, 0.295, 0, 0.98, 0, 0.315, 20,
                        darkCol, ColorEngine.withAlpha(0xFF15151E, 245), edgeCol, true);
            }
        }
    }
}
