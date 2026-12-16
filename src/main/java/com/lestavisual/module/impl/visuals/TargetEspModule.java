package com.lestavisual.module.impl.visuals;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.render.Batch3DRenderer;
import com.lestavisual.theme.ColorEngine;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

public class TargetEspModule extends Module {
    private LivingEntity lastTarget = null;
    private long lastHitTime = 0L;

    public TargetEspModule() {
        super("TargetESP", "4 вида объёмной 3D-обводки цели (ПКМ — режим)", Category.VISUALS, true, "Ghost", "Crystals", "Laser Halo", "Glow Box");
    }

    @Override
    public void onAttack(Entity target) {
        if (target instanceof LivingEntity living) {
            this.lastTarget = living;
            this.lastHitTime = System.currentTimeMillis();
        }
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        if (mc.player == null) return;

        LivingEntity target = null;
        if (mc.targetedEntity instanceof LivingEntity aimed) {
            target = aimed;
        } else if (lastTarget != null && lastTarget.isAlive() && System.currentTimeMillis() - lastHitTime < 5000L) {
            target = lastTarget;
        }
        if (target == null) return;

        float tickDelta = context.tickCounter().getTickDelta(true);
        double tx = target.prevX + (target.getX() - target.prevX) * tickDelta;
        double ty = target.prevY + (target.getY() - target.prevY) * tickDelta;
        double tz = target.prevZ + (target.getZ() - target.prevZ) * tickDelta;
        double h = target.getHeight();
        double w = target.getWidth() * 0.55;

        long elapsedHit = System.currentTimeMillis() - lastHitTime;
        double hitPulse = (elapsedHit < 450L) ? (1.0 - elapsedHit / 450.0) : 0.0;
        double time = System.currentTimeMillis() / (360.0 - hitPulse * 140.0);

        int pCol = ColorEngine.getPrimary();
        int sCol = ColorEngine.getSecondary();
        String mode = getCurrentMode();

        if (mode.equals("Ghost")) {
            // 3 спиральных призрака-духа с затухающим хвостом
            for (int spirit = 0; spirit < 3; spirit++) {
                double baseAngle = time + (Math.PI * 2.0 * spirit) / 3.0;
                for (int tail = 0; tail < 10; tail++) {
                    float fade = 1.0f - (tail / 10.0f);
                    double a = baseAngle - tail * 0.24;
                    double radius = w + 0.42 + hitPulse * 0.18;
                    double yOff = h * 0.5 + Math.sin(time * 1.3 + spirit * 2.1 - tail * 0.18) * (h * 0.4);
                    Vec3d pos = new Vec3d(tx + Math.cos(a) * radius, ty + yOff, tz + Math.sin(a) * radius);
                    int col = ColorEngine.lerpColor(pCol, sCol, tail / 10.0f);
                    int fill = ColorEngine.withGlowAlpha(col, (int) (175 * fade));
                    int edge = ColorEngine.withGlowAlpha(0xFFFFFFFF, (int) (190 * fade));
                    double size = (0.14 + hitPulse * 0.04) * fade;
                    Batch3DRenderer.addOctahedron(pos, size, size, a * 2, fill, edge);
                }
            }
        } else if (mode.equals("Crystals")) {
            // 6 парящих объёмных 3D-кристаллов
            int count = 6;
            for (int i = 0; i < count; i++) {
                double angle = time * 0.85 + (Math.PI * 2.0 * i) / count;
                double radius = w + 0.55 - hitPulse * 0.22;
                double yOff = h * 0.5 + Math.sin(time * 1.6 + i * 1.2) * (h * 0.32);
                Vec3d pos = new Vec3d(tx + Math.cos(angle) * radius, ty + yOff, tz + Math.sin(angle) * radius);
                int col = (i % 2 == 0) ? pCol : sCol;
                int fill = ColorEngine.withGlowAlpha(col, 150);
                int edge = ColorEngine.withGlowAlpha(0xFFFFFFFF, 220);
                Batch3DRenderer.addOctahedron(pos, 0.15, 0.26, -time * 2.5 + i, fill, edge);
            }
        } else if (mode.equals("Laser Halo")) {
            // 3D-сканер с полупрозрачным цилиндром и кольцами
            double scanY = ty + ((Math.sin(time * 1.1) + 1.0) * 0.5) * h;
            double radius = w + 0.35 + hitPulse * 0.12;
            int segs = 28;
            int ringCol = ColorEngine.withGlowAlpha(pCol, 240);
            int bandFill = ColorEngine.withGlowAlpha(sCol, 75);

            Batch3DRenderer.addCircle(new Vec3d(tx, scanY, tz), radius, segs, ringCol, 0, 0);
            Batch3DRenderer.addCircle(new Vec3d(tx, ty + 0.05, tz), radius + 0.15, segs, ColorEngine.withGlowAlpha(sCol, 170), 0, 0);

            double bandH = 0.28;
            for (int i = 0; i < segs; i++) {
                double a1 = (2.0 * Math.PI * i) / segs;
                double a2 = (2.0 * Math.PI * (i + 1)) / segs;
                Vec3d p1 = new Vec3d(tx + Math.cos(a1) * radius, scanY, tz + Math.sin(a1) * radius);
                Vec3d p2 = new Vec3d(tx + Math.cos(a2) * radius, scanY, tz + Math.sin(a2) * radius);
                Vec3d p3 = new Vec3d(tx + Math.cos(a2) * radius, scanY - bandH, tz + Math.sin(a2) * radius);
                Vec3d p4 = new Vec3d(tx + Math.cos(a1) * radius, scanY - bandH, tz + Math.sin(a1) * radius);
                Batch3DRenderer.addQuad(p1, p2, p3, p4, bandFill);
            }
        } else {
            // Glow Box — объёмный 3D-бокс с заливкой и ярким каркасом
            double pad = 0.08 + hitPulse * 0.08;
            int fill = ColorEngine.withGlowAlpha(pCol, (int) (55 + hitPulse * 70));
            int edge = ColorEngine.withGlowAlpha(ColorEngine.lerpColor(pCol, sCol, (float) ((Math.sin(time) + 1) * 0.5)), 245);
            Batch3DRenderer.addBoxFilled(
                    tx - w - pad, ty, tz - w - pad,
                    tx + w + pad, ty + h + pad, tz + w + pad,
                    fill, edge);
        }
    }
}
