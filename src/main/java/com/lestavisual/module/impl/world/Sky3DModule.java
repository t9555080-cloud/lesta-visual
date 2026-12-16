package com.lestavisual.module.impl.world;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.render.Batch3DRenderer;
import com.lestavisual.theme.ColorEngine;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.util.math.Vec3d;

public class Sky3DModule extends Module {
    public Sky3DModule() {
        super("3D Sky", "Кастомное 3D-небо и купол над миром", Category.WORLD, true,
                "Aurora", "Starfield", "Cyber Grid");
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        if (mc.player == null) return;
        Vec3d base = mc.player.getPos().add(0, 46, 0);
        double time = System.currentTimeMillis() / 1900.0;
        int col = ColorEngine.getWorldColor();
        int bright = ColorEngine.brighten(col, 0.25f);
        String mode = getCurrentMode();

        if (mode.equals("Aurora")) {
            for (int layer = 0; layer < 4; layer++) {
                double radius = 36 + layer * 14;
                double yOff = layer * 6 + Math.sin(time + layer) * 2.5;
                int c = ColorEngine.withGlowAlpha(ColorEngine.lerpColor(col, bright, layer / 3f), 140);
                Batch3DRenderer.addCircle(base.add(0, yOff, 0), radius, 36, c,
                        Math.sin(time * 0.6 + layer) * 0.14,
                        Math.cos(time * 0.5 + layer) * 0.14);
            }
        } else if (mode.equals("Starfield")) {
            for (int i = 0; i < 32; i++) {
                double angle = (i * 2.39996) + time * 0.15;
                double dist = 16 + (i % 6) * 11;
                Vec3d starPos = base.add(Math.cos(angle) * dist, 10 + (i % 5) * 5 + Math.sin(time * 2 + i) * 1.2, Math.sin(angle) * dist);
                int c = ColorEngine.withGlowAlpha((i % 2 == 0) ? col : bright, 200);
                Batch3DRenderer.addLine(starPos.add(-1.1, 0, 0), starPos.add(1.1, 0, 0), c);
                Batch3DRenderer.addLine(starPos.add(0, 0, -1.1), starPos.add(0, 0, 1.1), c);
                Batch3DRenderer.addLine(starPos.add(0, -1.1, 0), starPos.add(0, 1.1, 0), c);
            }
        } else {
            int c1 = ColorEngine.withGlowAlpha(col, 120);
            int c2 = ColorEngine.withGlowAlpha(bright, 115);
            for (int r = 20; r <= 80; r += 20) {
                Batch3DRenderer.addCircle(base.add(0, 12, 0), r, 32, c1, 0, 0);
            }
            for (int i = 0; i < 8; i++) {
                double a = (Math.PI * i) / 4.0 + time * 0.1;
                Batch3DRenderer.addLine(base.add(Math.cos(a) * 80, 12, Math.sin(a) * 80),
                        base.add(-Math.cos(a) * 80, 12, -Math.sin(a) * 80), c2);
            }
        }
    }
}
