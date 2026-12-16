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

public class JumpCirclesModule extends Module {
    private static class Circle {
        final Vec3d pos;
        final long created;
        Circle(Vec3d pos) { this.pos = pos; this.created = System.currentTimeMillis(); }
    }

    private final List<Circle> circles = new ArrayList<>();
    private boolean wasOnGround = true;

    public JumpCirclesModule() {
        super("JumpCircles", "Неоновые круги под ногами при прыжке", Category.VISUALS, true);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        boolean onGround = mc.player.isOnGround();
        if (wasOnGround && !onGround && mc.player.getVelocity().y > 0.1) {
            circles.add(new Circle(mc.player.getPos().add(0, 0.04, 0)));
        }
        wasOnGround = onGround;
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        long now = System.currentTimeMillis();
        Iterator<Circle> it = circles.iterator();
        while (it.hasNext()) {
            Circle c = it.next();
            long age = now - c.created;
            if (age > 900L) {
                it.remove();
                continue;
            }
            float progress = age / 900f;
            int col = ColorEngine.lerpColor(ColorEngine.getPrimary(), ColorEngine.getSecondary(), progress);
            Batch3DRenderer.addCircle(c.pos, 0.25 + progress * 1.45, 28, ColorEngine.withGlowAlpha(col, (int) ((1f - progress) * 235)), 0, 0);
        }
    }
}
