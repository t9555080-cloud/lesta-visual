package com.lestavisual.module.impl.visuals;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.render.WorldRenderUtil;
import com.lestavisual.theme.Theme;
import com.lestavisual.theme.ThemeManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class HitParticlesModule extends Module {
    private static class Spark {
        Vec3d pos;
        Vec3d vel;
        final long created;
        final boolean secondary;

        Spark(Vec3d pos, Vec3d vel, boolean secondary) {
            this.pos = pos;
            this.vel = vel;
            this.created = System.currentTimeMillis();
            this.secondary = secondary;
        }
    }

    private final List<Spark> sparks = new ArrayList<>();
    private final Random random = new Random();

    public HitParticlesModule() {
        super("HitParticles", "Неоновые 3D-искры при ударе по противнику", Category.VISUALS, true);
    }

    @Override
    public void onAttack(Entity target) {
        Vec3d center = target.getPos().add(0, target.getHeight() * 0.6, 0);
        for (int i = 0; i < 14; i++) {
            Vec3d vel = new Vec3d(
                    (random.nextDouble() - 0.5) * 0.22,
                    random.nextDouble() * 0.16 + 0.04,
                    (random.nextDouble() - 0.5) * 0.22
            );
            sparks.add(new Spark(center, vel, i % 2 == 0));
        }
    }

    @Override
    public void onTick() {
        Iterator<Spark> it = sparks.iterator();
        long now = System.currentTimeMillis();
        while (it.hasNext()) {
            Spark s = it.next();
            if (now - s.created > 700L) {
                it.remove();
                continue;
            }
            s.pos = s.pos.add(s.vel);
            s.vel = s.vel.multiply(0.92).add(0, -0.008, 0);
        }
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        Theme theme = ThemeManager.getCurrent();
        long now = System.currentTimeMillis();
        for (Spark s : sparks) {
            float progress = (now - s.created) / 700f;
            int alpha = (int) ((1f - progress) * 240);
            int col = RenderUtil.withAlpha(s.secondary ? theme.secondary : theme.primary, alpha);
            WorldRenderUtil.drawSphereWire3D(context, s.pos, 0.06, col);
        }
    }
}
