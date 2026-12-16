package com.lestavisual.module.impl.visuals;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.render.Batch3DRenderer;
import com.lestavisual.theme.ColorEngine;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

public class TrailsModule extends Module {
    private static class Point {
        final Vec3d pos;
        final long time;
        Point(Vec3d pos) { this.pos = pos; this.time = System.currentTimeMillis(); }
    }

    private final List<Point> points = new ArrayList<>();

    public TrailsModule() {
        super("Trails", "Светящийся объёмный шлейф за игроком", Category.VISUALS, true);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        Vec3d current = mc.player.getPos().add(0, 0.12, 0);
        if (points.isEmpty() || points.get(points.size() - 1).pos.distanceTo(current) > 0.12) {
            points.add(new Point(current));
        }
        long now = System.currentTimeMillis();
        points.removeIf(p -> now - p.time > 800L);
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        if (points.size() < 2) return;
        for (int i = 1; i < points.size(); i++) {
            Point p1 = points.get(i - 1);
            Point p2 = points.get(i);
            float ratio = (float) i / points.size();
            int col = ColorEngine.lerpColor(ColorEngine.getSecondary(), ColorEngine.getPrimary(), ratio);
            Batch3DRenderer.addQuad(p1.pos, p2.pos, p2.pos.add(0, 0.35, 0), p1.pos.add(0, 0.35, 0),
                    ColorEngine.withGlowAlpha(col, (int) (ratio * 130)));
            Batch3DRenderer.addLine(p1.pos.add(0, 0.35, 0), p2.pos.add(0, 0.35, 0),
                    ColorEngine.withGlowAlpha(col, (int) (ratio * 230)));
        }
    }
}
