package com.lestavisual.module.impl.visuals;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.render.WorldRenderUtil;
import com.lestavisual.theme.Theme;
import com.lestavisual.theme.ThemeManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

public class TargetEspModule extends Module {
    private LivingEntity lastTarget = null;
    private long lastHitTime = 0L;

    public TargetEspModule() {
        super("TargetESP", "3D-сферы и орбиты вокруг цели при ударе", Category.VISUALS, true, "Orbs", "Double Ring", "Ghost", "Hit Burst");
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
        } else if (lastTarget != null && lastTarget.isAlive() && System.currentTimeMillis() - lastHitTime < 4500L) {
            target = lastTarget;
        }
        if (target == null) return;

        Theme theme = ThemeManager.getCurrent();
        float tickDelta = context.tickCounter().getTickDelta(true);
        double tx = target.prevX + (target.getX() - target.prevX) * tickDelta;
        double ty = target.prevY + (target.getY() - target.prevY) * tickDelta;
        double tz = target.prevZ + (target.getZ() - target.prevZ) * tickDelta;
        double height = target.getHeight();

        long elapsedHit = System.currentTimeMillis() - lastHitTime;
        double hitBoost = (elapsedHit < 500L) ? (1.0 - elapsedHit / 500.0) : 0.0;
        double time = System.currentTimeMillis() / (320.0 - hitBoost * 140.0);

        String mode = getCurrentMode();
        if (mode.equals("Orbs")) {
            int count = 4;
            for (int i = 0; i < count; i++) {
                double angle = time + (Math.PI * 2.0 * i) / count;
                double radius = target.getWidth() * 0.9 + 0.35 + hitBoost * 0.25;
                double yOff = height * 0.5 + Math.sin(time * 1.4 + i * 1.5) * (height * 0.38);
                Vec3d orbPos = new Vec3d(tx + Math.cos(angle) * radius, ty + yOff, tz + Math.sin(angle) * radius);
                int col = RenderUtil.withAlpha((i % 2 == 0) ? theme.primary : theme.secondary, 235);
                WorldRenderUtil.drawSphereWire3D(context, orbPos, 0.14 + hitBoost * 0.06, col);
            }
        } else if (mode.equals("Double Ring")) {
            Vec3d center = new Vec3d(tx, ty + height * 0.55, tz);
            double radius = target.getWidth() * 0.95 + 0.4 + hitBoost * 0.2;
            WorldRenderUtil.drawCircle3D(context, center, radius, 36, RenderUtil.withAlpha(theme.primary, 220),
                    Math.sin(time * 0.7) * 0.45, Math.cos(time * 0.7) * 0.45);
            WorldRenderUtil.drawCircle3D(context, center, radius, 36, RenderUtil.withAlpha(theme.secondary, 220),
                    -Math.cos(time * 0.7) * 0.45, Math.sin(time * 0.7) * 0.45);
        } else if (mode.equals("Ghost")) {
            for (int i = 0; i < 14; i++) {
                double progress = i / 14.0;
                double angle = time * 1.5 - progress * 4.5;
                double radius = target.getWidth() * 0.8 + 0.35;
                double yOff = ((time * 0.45 + progress) % 1.0) * height;
                Vec3d pos = new Vec3d(tx + Math.cos(angle) * radius, ty + yOff, tz + Math.sin(angle) * radius);
                int alpha = (int) ((1.0 - progress) * 230);
                int col = RenderUtil.withAlpha(RenderUtil.lerpColor(theme.primary, theme.secondary, (float) progress), alpha);
                WorldRenderUtil.drawSphereWire3D(context, pos, 0.11 * (1.0 - progress * 0.5), col);
            }
        } else {
            // Hit Burst
            double expand = (elapsedHit < 900L) ? (elapsedHit / 900.0) : 0.25;
            int alpha = (elapsedHit < 900L) ? (int) ((1.0 - expand) * 255) : 130;
            for (int i = 0; i < 6; i++) {
                double angle = (Math.PI * 2.0 * i) / 6.0 + time * 0.6;
                double radius = 0.4 + expand * 1.3;
                Vec3d pos = new Vec3d(tx + Math.cos(angle) * radius, ty + height * 0.5 + Math.sin(angle * 2) * 0.3, tz + Math.sin(angle) * radius);
                int col = RenderUtil.withAlpha((i % 2 == 0) ? theme.primary : theme.secondary, alpha);
                WorldRenderUtil.drawSphereWire3D(context, pos, 0.13, col);
            }
        }
    }
}
