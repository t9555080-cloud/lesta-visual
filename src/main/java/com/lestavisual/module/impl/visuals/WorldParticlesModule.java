package com.lestavisual.module.impl.visuals;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.render.Batch3DRenderer;
import com.lestavisual.theme.ColorEngine;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class WorldParticlesModule extends Module {
    private static class Particle {
        Vec3d pos, vel;
        double rot, rotSpeed;
        long created;

        Particle(Vec3d pos, Vec3d vel, double rotSpeed) {
            this.pos = pos; this.vel = vel; this.rotSpeed = rotSpeed;
            this.rot = Math.random() * 6.28;
            this.created = System.currentTimeMillis();
        }
    }

    private final List<Particle> particles = new ArrayList<>();
    private final Random random = new Random();

    public WorldParticlesModule() {
        super("WorldParticles", "Падающие 3D-частицы: Снег, Деньги, Сакура, Светлячки", Category.VISUALS, true, "Snowflakes", "Money", "Sakura", "Fireflies");
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        String mode = getCurrentMode();

        if (particles.size() < 48) {
            double rx = (random.nextDouble() - 0.5) * 22.0;
            double rz = (random.nextDouble() - 0.5) * 22.0;
            double ry = mode.equals("Fireflies") ? (random.nextDouble() * 5.0) : (6.0 + random.nextDouble() * 6.0);
            Vec3d pos = mc.player.getPos().add(rx, ry, rz);
            Vec3d vel = mode.equals("Fireflies")
                    ? new Vec3d((random.nextDouble() - 0.5) * 0.04, (random.nextDouble() - 0.5) * 0.03, (random.nextDouble() - 0.5) * 0.04)
                    : new Vec3d((random.nextDouble() - 0.5) * 0.025, -0.045 - random.nextDouble() * 0.03, (random.nextDouble() - 0.5) * 0.025);
            particles.add(new Particle(pos, vel, (random.nextDouble() - 0.5) * 0.15));
        }

        long now = System.currentTimeMillis();
        Iterator<Particle> it = particles.iterator();
        while (it.hasNext()) {
            Particle p = it.next();
            if (now - p.created > 4500L || mc.player.getPos().distanceTo(p.pos) > 26) {
                it.remove();
                continue;
            }
            p.pos = p.pos.add(p.vel);
            p.rot += p.rotSpeed;
        }
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        String mode = getCurrentMode();
        long now = System.currentTimeMillis();

        for (Particle p : particles) {
            float age = (now - p.created) / 4500f;
            float fade = age < 0.15f ? (age / 0.15f) : (1f - age);
            int alpha = (int) (Math.max(0f, fade) * 220);

            if (mode.equals("Money")) {
                // 3D-купюра денег (зелёный прямоугольник с золотой каймой)
                double dx = Math.cos(p.rot) * 0.16;
                double dz = Math.sin(p.rot) * 0.16;
                Vec3d a = p.pos.add(-dx, 0.07, -dz);
                Vec3d b = p.pos.add(dx, 0.07, dz);
                Vec3d c = p.pos.add(dx, -0.07, dz);
                Vec3d d = p.pos.add(-dx, -0.07, -dz);
                Batch3DRenderer.addQuad(a, b, c, d, ColorEngine.withAlpha(0xFF16A34A, alpha));
                Batch3DRenderer.addLine(a, b, ColorEngine.withAlpha(0xFF86EFAC, alpha));
                Batch3DRenderer.addLine(b, c, ColorEngine.withAlpha(0xFF86EFAC, alpha));
                Batch3DRenderer.addLine(c, d, ColorEngine.withAlpha(0xFF86EFAC, alpha));
                Batch3DRenderer.addLine(d, a, ColorEngine.withAlpha(0xFF86EFAC, alpha));
            } else if (mode.equals("Snowflakes")) {
                int col = ColorEngine.withAlpha(0xFFE0F2FE, alpha);
                double r = 0.11;
                double cx = Math.cos(p.rot) * r, cz = Math.sin(p.rot) * r;
                Batch3DRenderer.addLine(p.pos.add(-cx, 0, -cz), p.pos.add(cx, 0, cz), col);
                Batch3DRenderer.addLine(p.pos.add(-cz, 0, cx), p.pos.add(cz, 0, -cx), col);
                Batch3DRenderer.addLine(p.pos.add(0, -r, 0), p.pos.add(0, r, 0), col);
            } else if (mode.equals("Sakura")) {
                double dx = Math.cos(p.rot) * 0.11;
                double dz = Math.sin(p.rot) * 0.11;
                Vec3d a = p.pos.add(-dx, 0.05, -dz);
                Vec3d b = p.pos.add(dx, 0.06, dz);
                Vec3d c = p.pos.add(dx, -0.05, dz);
                Vec3d d = p.pos.add(-dx, -0.06, -dz);
                Batch3DRenderer.addQuad(a, b, c, d, ColorEngine.withAlpha(0xFFF472B6, alpha));
            } else {
                // Fireflies
                int col = ColorEngine.withGlowAlpha(ColorEngine.getAccent((long) (p.rot * 300)), alpha);
                Batch3DRenderer.addOctahedron(p.pos, 0.06, 0.06, p.rot, col, ColorEngine.withAlpha(0xFFFFFFFF, alpha));
            }
        }
    }
}
