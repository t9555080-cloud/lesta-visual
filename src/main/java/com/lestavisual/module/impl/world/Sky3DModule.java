package com.lestavisual.module.impl.world;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.render.Batch3DRenderer;
import com.lestavisual.theme.ColorEngine;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.util.math.Vec3d;

public class Sky3DModule extends Module {
    public Sky3DModule() {
        super("3D Sky", "Неоновое 3D-небо и купол над миром", Category.WORLD, true, "Aurora", "Starfield", "Cyber Grid");
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        if (mc.player == null) return;
        Vec3d base = mc.player.getPos().add(0, 46, 0);
        double time = System.currentTimeMillis() / 1900.0;
        int pCol = ColorEngine.getPrimary();
        int sCol = ColorEngine.getSecondary();
        String mode = getCurrentMode();

        if (mode.equals("Aurora")) {
            for (int layer = 0; layer < 4; layer++) {
                double radius = 36 + layer * 14;
                double yOff = layer * 6 + Math.sin(time + layer) * 2.5;
                int col = ColorEngine.withGlowAlpha(ColorEngine.lerpColor(pCol, sCol, layer / 3f), 145);
                Batch3DRenderer.addCircle(base.add(0, yOff, 0), radius, 36, col,
                        Math.sin(time * 0.6 + layer) * 0.14,
                        Math.cos(time * 0.5 + layer) * 0.14);
            }
        } else if (mode.equals("Starfield")) {
            for (int i = 0; i < 32; i++) {
                double angle = (i * 2.39996) + time * 0.15;
                double dist = 16 + (i % 6) * 11;
                Vec3d starPos = base.add(Math.cos(angle) * dist, 10 + (i % 5) * 5 + Math.sin(time * 2 + i) * 1.2, Math.sin(angle) * dist);
                int col = ColorEngine.withGlowAlpha((i % 2 == 0) ? pCol : sCol, 200);
                Batch3DRenderer.addLine(starPos.add(-1.1, 0, 0), starPos.add(1.1, 0, 0), col);
                Batch3DRenderer.addLine(starPos.add(0, 0, -1.1), starPos.add(0, 0, 1.1), col);
                Batch3DRenderer.addLine(starPos.add(0, -1.1, 0), starPos.add(0, 1.1, 0), col);
            }
        } else {
            int col1 = ColorEngine.withGlowAlpha(pCol, 120);
            int col2 = ColorEngine.withGlowAlpha(sCol, 120);
            for (int r = 20; r <= 80; r += 20) {
                Batch3DRenderer.addCircle(base.add(0, 12, 0), r, 32, col1, 0, 0);
            }
            for (int i = 0; i < 8; i++) {
                double a = (Math.PI * i) / 4.0 + time * 0.1;
                Batch3DRenderer.addLine(base.add(Math.cos(a) * 80, 12, Math.sin(a) * 80),
                        base.add(-Math.cos(a) * 80, 12, -Math.sin(a) * 80), col2);
            }
        }
    }
}
