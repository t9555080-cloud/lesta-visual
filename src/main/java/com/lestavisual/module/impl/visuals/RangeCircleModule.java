package com.lestavisual.module.impl.visuals;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.render.Batch3DRenderer;
import com.lestavisual.theme.ColorEngine;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

public class RangeCircleModule extends Module {
    public static float attackRange = 3.0f;

    public RangeCircleModule() {
        super("RangeCircle", "Круг зоны удара вокруг цели (зелёный в зоне хита)", Category.VISUALS, true,
                "Около цели", "Двойной");
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        if (mc.player == null || mc.world == null) return;

        LivingEntity nearest = null;
        double bestDist = 12.0;

        if (mc.targetedEntity instanceof LivingEntity aimed && aimed.isAlive()) {
            nearest = aimed;
            bestDist = mc.player.distanceTo(aimed);
        } else {
            for (Entity e : mc.world.getEntities()) {
                if (e instanceof LivingEntity living && living != mc.player && living.isAlive()) {
                    double d = mc.player.distanceTo(living);
                    if (d < bestDist) {
                        bestDist = d;
                        nearest = living;
                    }
                }
            }
        }

        if (nearest == null) return;

        float td = context.tickCounter().getTickDelta(true);
        double tx = nearest.prevX + (nearest.getX() - nearest.prevX) * td;
        double ty = nearest.prevY + (nearest.getY() - nearest.prevY) * td + 0.05;
        double tz = nearest.prevZ + (nearest.getZ() - nearest.prevZ) * td;

        boolean inRange = bestDist <= attackRange;
        int col = inRange
                ? ColorEngine.withGlowAlpha(0xFF22C55E, 235)
                : ColorEngine.withGlowAlpha(ColorEngine.getEspColor(), 185);

        Vec3d center = new Vec3d(tx, ty, tz);
        Batch3DRenderer.addCircle(center, attackRange, 48, col, 0, 0);
        if (getCurrentMode().equals("Двойной")) {
            Batch3DRenderer.addCircle(center.add(0, 0.06, 0), attackRange - 0.12, 40,
                    ColorEngine.withAlpha(inRange ? 0xFF4ADE80 : ColorEngine.getEspColor(), 110), 0, 0);
        }
    }
}
