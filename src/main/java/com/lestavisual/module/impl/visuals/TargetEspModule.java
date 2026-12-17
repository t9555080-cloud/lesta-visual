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
        super("TargetESP", "Объёмная 3D-обводка цели при наведении и ударе", Category.VISUALS, true,
                "Ghost", "Crystals", "Laser Halo", "Glow Box");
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
        if (mc.targetedEntity instanceof LivingEntity aimed) target = aimed;
        else if (lastTarget != null && lastTarget.isAlive() && System.currentTimeMillis() - lastHitTime < 5000L) target = lastTarget;
        if (target == null) return;

        float td = context.tickCounter().getTickDelta(true);
        double tx = target.prevX + (target.getX() - target.prevX) * td;
        double ty = target.prevY + (target.getY() - target.prevY) * td;
        double tz = target.prevZ + (target.getZ() - target.prevZ) * td;
        double h = target.getHeight();
        double w = target.getWidth() * 0.55;

        long elapsedHit = System.currentTimeMillis() - lastHitTime;
        double hitPulse = (elapsedHit < 450L) ? (1.0 - elapsedHit / 450.0) : 0.0;
        double time = System.currentTimeMillis() / (360.0 - hitPulse * 140.0);

        int baseCol = ColorEngine.getEspColor();
        int brightCol = ColorEngine.brighten(baseCol, 0.25f);
        String mode = getCurrentMode();

        if (mode.equals("Ghost")) {
            for (int spirit = 0; spirit < 3; spirit++) {
                double baseAngle = time + (Math.PI * 2.0 * spirit) / 3.0;
                for (int tail = 0; tail < 10; tail++) {
                    float fade = 1.0f - (tail / 10.0f);
                    double a = baseAngle - tail * 0.24;
                    double radius = w + 0.42 + hitPulse * 0.18;
                    double yOff = h * 0.5 + Math.sin(time * 1.3 + spirit * 2.1 - tail * 0.18) * (h * 0.4);
                    Vec3d pos = new Vec3d(tx + Math.cos(a) * radius, ty + yOff, tz + Math.sin(a) * radius);
                    int fill = ColorEngine.withGlowAlpha(baseCol, (int) (170 * fade));
                    int edge = ColorEngine.withGlowAlpha(0xFFFFFFFF, (int) (185 * fade));
                    double size = (0.14 + hitPulse * 0.04) * fade;
                    Batch3DRenderer.addOctahedron(pos, size, size, a * 2, fill, edge);
                }
            }
        } else if (mode.equals("Crystals")) {
            int count = 6;
            for (int i = 0; i < count; i++) {
                double angle = time * 0.85 + (Math.PI * 2.0 * i) / count;
                double radius = w + 0.56 - hitPulse * 0.22;
                double yOff = h * 0.5 + Math.sin(time * 1.6 + i * 1.2) * (h * 0.32);
                Vec3d pos = new Vec3d(tx + Math.cos(angle) * radius, ty + yOff, tz + Math.sin(angle) * radius);
                int col = (i % 2 == 0) ? baseCol : brightCol;
                Batch3DRenderer.addOctahedron(pos, 0.15, 0.26, -time * 2.5 + i,
                        ColorEngine.withGlowAlpha(col, 155),
                        ColorEngine.withGlowAlpha(0xFFFFFFFF, 225));
            }
        } else if (mode.equals("Laser Halo")) {
            double scanY = ty + ((Math.sin(time * 1.1) + 1.0) * 0.5) * h;
            double radius = w + 0.36 + hitPulse * 0.12;
            int segs = 28;
            Batch3DRenderer.addCircle(new Vec3d(tx, scanY, tz), radius, segs, ColorEngine.withGlowAlpha(brightCol, 245), 0, 0);
            Batch3DRenderer.addCircle(new Vec3d(tx, ty + 0.05, tz), radius + 0.16, segs, ColorEngine.withGlowAlpha(baseCol, 175), 0, 0);

            int bandFill = ColorEngine.withGlowAlpha(baseCol, 72);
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
            double pad = 0.08 + hitPulse * 0.08;
            int fill = ColorEngine.withGlowAlpha(baseCol, (int) (55 + hitPulse * 75));
            int edge = ColorEngine.withGlowAlpha(brightCol, 245);
            Batch3DRenderer.addBoxFilled(
                    tx - w - pad, ty, tz - w - pad,
                    tx + w + pad, ty + h + pad, tz + w + pad,
                    fill, edge);
        }
    }
}
