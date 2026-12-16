package com.lestavisual.module.impl.visuals;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.render.Batch3DRenderer;
import com.lestavisual.theme.ColorEngine;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.util.math.Vec3d;

public class AccessoriesModule extends Module {
    public AccessoriesModule() {
        super("3D Accessories", "3D-аксессуары на персонажа (вид от 3-го лица)", Category.VISUALS, true, "Angel Halo", "China Hat", "Demon Horns", "Cyber Wings");
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        if (mc.player == null || mc.options.getPerspective().isFirstPerson()) return;

        float tickDelta = context.tickCounter().getTickDelta(true);
        double px = mc.player.prevX + (mc.player.getX() - mc.player.prevX) * tickDelta;
        double py = mc.player.prevY + (mc.player.getY() - mc.player.prevY) * tickDelta;
        double pz = mc.player.prevZ + (mc.player.getZ() - mc.player.prevZ) * tickDelta;
        double headY = py + mc.player.getHeight();
        double yawRad = Math.toRadians(mc.player.bodyYaw + 180.0);

        int pCol = ColorEngine.getPrimary();
        int sCol = ColorEngine.getSecondary();
        String mode = getCurrentMode();

        if (mode.equals("Angel Halo")) {
            double floatY = headY + 0.24 + Math.sin(System.currentTimeMillis() / 350.0) * 0.04;
            Vec3d c = new Vec3d(px, floatY, pz);
            Batch3DRenderer.addCircle(c, 0.36, 28, ColorEngine.withGlowAlpha(pCol, 240), 0, 0);
            Batch3DRenderer.addCircle(c, 0.32, 28, ColorEngine.withGlowAlpha(0xFFFFFFFF, 200), 0, 0);
        } else if (mode.equals("China Hat")) {
            Vec3d base = new Vec3d(px, headY + 0.06, pz);
            Vec3d tip = base.add(0, 0.35, 0);
            double r = 0.56;
            int segs = 20;
            for (int i = 0; i < segs; i++) {
                double a1 = (2.0 * Math.PI * i) / segs;
                double a2 = (2.0 * Math.PI * (i + 1)) / segs;
                Vec3d p1 = base.add(Math.cos(a1) * r, 0, Math.sin(a1) * r);
                Vec3d p2 = base.add(Math.cos(a2) * r, 0, Math.sin(a2) * r);
                int col = ColorEngine.lerpColor(pCol, sCol, i / (float) segs);
                Batch3DRenderer.addTri(tip, p1, p2, ColorEngine.withGlowAlpha(col, 110));
                Batch3DRenderer.addLine(p1, p2, ColorEngine.withGlowAlpha(col, 230));
            }
        } else if (mode.equals("Demon Horns")) {
            double rightX = Math.cos(yawRad);
            double rightZ = Math.sin(yawRad);
            for (int side : new int[]{-1, 1}) {
                Vec3d root = new Vec3d(px + rightX * 0.2 * side, headY - 0.05, pz + rightZ * 0.2 * side);
                Vec3d mid = root.add(rightX * 0.14 * side, 0.18, rightZ * 0.14 * side);
                Vec3d tip = mid.add(rightX * 0.06 * side, 0.22, rightZ * 0.06 * side);
                int fill = ColorEngine.withGlowAlpha(pCol, 190);
                int edge = ColorEngine.withGlowAlpha(sCol, 245);
                Batch3DRenderer.addOctahedron(mid, 0.06, 0.14, yawRad, fill, edge);
                Batch3DRenderer.addLine(root, mid, edge);
                Batch3DRenderer.addLine(mid, tip, edge);
            }
        } else {
            // Cyber Wings
            double backX = -Math.sin(yawRad) * 0.22;
            double backZ = Math.cos(yawRad) * 0.22;
            double rightX = Math.cos(yawRad);
            double rightZ = Math.sin(yawRad);
            double flap = Math.sin(System.currentTimeMillis() / 280.0) * 0.15;

            Vec3d spine = new Vec3d(px + backX, py + 1.18, pz + backZ);
            for (int side : new int[]{-1, 1}) {
                Vec3d upper = spine.add(rightX * (0.95 + flap) * side + backX * 0.7, 0.42, rightZ * (0.95 + flap) * side + backZ * 0.7);
                Vec3d lower = spine.add(rightX * (0.65 + flap * 0.5) * side + backX * 0.4, -0.35, rightZ * (0.65 + flap * 0.5) * side + backZ * 0.4);
                Vec3d base = spine.add(0, -0.25, 0);
                Batch3DRenderer.addTri(spine, upper, lower, ColorEngine.withGlowAlpha(pCol, 115));
                Batch3DRenderer.addTri(spine, lower, base, ColorEngine.withGlowAlpha(sCol, 115));
                Batch3DRenderer.addLine(spine, upper, ColorEngine.withGlowAlpha(pCol, 240));
                Batch3DRenderer.addLine(upper, lower, ColorEngine.withGlowAlpha(sCol, 240));
                Batch3DRenderer.addLine(lower, base, ColorEngine.withGlowAlpha(pCol, 240));
            }
        }
    }
}
