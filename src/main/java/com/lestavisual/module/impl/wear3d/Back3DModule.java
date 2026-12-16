package com.lestavisual.module.impl.wear3d;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.render.Batch3DRenderer;
import com.lestavisual.theme.ColorEngine;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class Back3DModule extends Module {
    public Back3DModule() {
        super("3D Back", "Крылья, Катаны и Дрон (двигаются вместе с телом)", Category.WEAR3D, true,
                "Cyber Wings", "Dual Katanas", "Shoulder Drone");
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        if (mc.player == null || mc.options.getPerspective().isFirstPerson()) return;

        float td = context.tickCounter().getTickDelta(true);
        double px = MathHelper.lerp(td, mc.player.prevX, mc.player.getX());
        double py = MathHelper.lerp(td, mc.player.prevY, mc.player.getY());
        double pz = MathHelper.lerp(td, mc.player.prevZ, mc.player.getZ());

        double torsoY = py + (mc.player.isInSneakingPose() ? 0.98 : 1.15);
        Vec3d backOrigin = new Vec3d(px, torsoY, pz);

        // Привязка к повороту туловища игрока (bodyYaw) + лёгкий наклон при приседании
        float bodyYaw = MathHelper.lerpAngleDegrees(td, mc.player.prevBodyYaw, mc.player.bodyYaw);
        float sneakPitch = mc.player.isInSneakingPose() ? 22f : 0f;

        int mainCol = ColorEngine.getHatColor();
        int darkCol = ColorEngine.withAlpha(0xFF14141E, 235);
        int energyCol = ColorEngine.withGlowAlpha(mainCol, 140);
        int edgeCol = ColorEngine.withGlowAlpha(ColorEngine.brighten(mainCol, 0.25f), 245);

        String mode = getCurrentMode();
        double time = System.currentTimeMillis() / 320.0;

        if (mode.equals("Cyber Wings")) {
            Batch3DRenderer.addLocalBox(backOrigin, bodyYaw, sneakPitch, -0.10, -0.14, -0.22, 0.10, 0.14, -0.14, darkCol, edgeCol, true);
            double flap = Math.sin(time) * 0.16;
            for (int side : new int[]{-1, 1}) {
                for (int f = 0; f < 3; f++) {
                    double spread = 0.85 - f * 0.18 + flap;
                    double hTop = 0.45 - f * 0.24;
                    double hBot = 0.05 - f * 0.25;
                    double backZ = -0.22 - f * 0.06 - Math.abs(flap) * 0.25;

                    Vec3d root = Batch3DRenderer.transformEntityLocal(backOrigin, 0.08 * side, 0.06 - f * 0.08, -0.18, bodyYaw, sneakPitch);
                    Vec3d tip = Batch3DRenderer.transformEntityLocal(backOrigin, spread * side, hTop, backZ - 0.18, bodyYaw, sneakPitch);
                    Vec3d mid = Batch3DRenderer.transformEntityLocal(backOrigin, (spread * 0.72) * side, hBot, backZ - 0.08, bodyYaw, sneakPitch);
                    Vec3d rootLow = Batch3DRenderer.transformEntityLocal(backOrigin, 0.06 * side, -0.12 - f * 0.07, -0.18, bodyYaw, sneakPitch);

                    Batch3DRenderer.addTri(root, tip, mid, energyCol, true);
                    Batch3DRenderer.addTri(root, mid, rootLow, ColorEngine.withGlowAlpha(ColorEngine.darken(mainCol, 0.6f), 115), true);
                    Batch3DRenderer.addLine(root, tip, edgeCol, true);
                    Batch3DRenderer.addLine(tip, mid, edgeCol, true);
                    Batch3DRenderer.addLine(mid, rootLow, edgeCol, true);
                }
            }
        } else if (mode.equals("Dual Katanas")) {
            for (int side : new int[]{-1, 1}) {
                double bx1 = -0.34 * side, by1 = -0.45, bz1 = -0.22;
                double bx2 = 0.36 * side, by2 = 0.38, bz2 = -0.22;
                double dx = bx2 - bx1, dy = by2 - by1;
                double len = Math.hypot(dx, dy);
                double nx = -dy / len * 0.032;
                double ny = dx / len * 0.032;

                double sx = bx1 + dx * 0.74, sy = by1 + dy * 0.74;
                Vec3d a1 = Batch3DRenderer.transformEntityLocal(backOrigin, bx1 + nx, by1 + ny, bz1, bodyYaw, sneakPitch);
                Vec3d a2 = Batch3DRenderer.transformEntityLocal(backOrigin, bx1 - nx, by1 - ny, bz1, bodyYaw, sneakPitch);
                Vec3d b1 = Batch3DRenderer.transformEntityLocal(backOrigin, sx + nx, sy + ny, bz1, bodyYaw, sneakPitch);
                Vec3d b2 = Batch3DRenderer.transformEntityLocal(backOrigin, sx - nx, sy - ny, bz1, bodyYaw, sneakPitch);
                Vec3d a1b = Batch3DRenderer.transformEntityLocal(backOrigin, bx1 + nx, by1 + ny, bz1 - 0.05, bodyYaw, sneakPitch);
                Vec3d a2b = Batch3DRenderer.transformEntityLocal(backOrigin, bx1 - nx, by1 - ny, bz1 - 0.05, bodyYaw, sneakPitch);
                Vec3d b1b = Batch3DRenderer.transformEntityLocal(backOrigin, sx + nx, sy + ny, bz1 - 0.05, bodyYaw, sneakPitch);
                Vec3d b2b = Batch3DRenderer.transformEntityLocal(backOrigin, sx - nx, sy - ny, bz1 - 0.05, bodyYaw, sneakPitch);

                Batch3DRenderer.addQuad(a1, a2, b2, b1, darkCol, true);
                Batch3DRenderer.addQuad(a1b, a2b, b2b, b1b, darkCol, true);
                Batch3DRenderer.addQuad(a1, b1, b1b, a1b, ColorEngine.withAlpha(mainCol, 200), true);
                Batch3DRenderer.addQuad(a2, b2, b2b, a2b, darkCol, true);
                Batch3DRenderer.addLine(a1, b1, edgeCol, true);
                Batch3DRenderer.addLine(a2, b2, edgeCol, true);

                Vec3d h1 = Batch3DRenderer.transformEntityLocal(backOrigin, bx2 + nx * 0.8, by2 + ny * 0.8, bz1 - 0.025, bodyYaw, sneakPitch);
                Vec3d h2 = Batch3DRenderer.transformEntityLocal(backOrigin, bx2 - nx * 0.8, by2 - ny * 0.8, bz1 - 0.025, bodyYaw, sneakPitch);
                Batch3DRenderer.addQuad(b1, b2, h2, h1, ColorEngine.withAlpha(mainCol, 220), true);
                Batch3DRenderer.addLine(b1, h1, edgeCol, true);
                Batch3DRenderer.addLine(b2, h2, edgeCol, true);

                Vec3d g1 = Batch3DRenderer.transformEntityLocal(backOrigin, sx + nx * 2.8, sy + ny * 2.8, bz1 - 0.025, bodyYaw, sneakPitch);
                Vec3d g2 = Batch3DRenderer.transformEntityLocal(backOrigin, sx - nx * 2.8, sy - ny * 2.8, bz1 - 0.025, bodyYaw, sneakPitch);
                Batch3DRenderer.addLine(g1, g2, 0xFFFFFFFF, true);
            }
        } else {
            double bob = Math.sin(time * 1.2) * 0.08;
            Vec3d dronePos = Batch3DRenderer.transformEntityLocal(backOrigin, 0.62, 0.36 + bob, -0.15, bodyYaw, 0f);
            Batch3DRenderer.addOctahedron(dronePos, 0.13, 0.15, time * 1.4, darkCol, edgeCol, true);
            Batch3DRenderer.addOctahedron(dronePos, 0.06, 0.07, -time * 2.2, ColorEngine.withGlowAlpha(mainCol, 235), 0xFFFFFFFF, true);
            Batch3DRenderer.addCircle(dronePos, 0.22, 20, edgeCol, Math.sin(time) * 0.35, Math.cos(time) * 0.35);
        }
    }
}
