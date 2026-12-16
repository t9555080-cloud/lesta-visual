package com.lestavisual.module.impl.world;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.render.WorldRenderUtil;
import com.lestavisual.theme.Theme;
import com.lestavisual.theme.ThemeManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.util.math.Vec3d;

public class Sky3DModule extends Module {
    public Sky3DModule() {
        super("3D Sky", "Неоновое 3D-небо и купол над миром", Category.WORLD, true, "Aurora", "Starfield", "Cyber Grid");
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        if (mc.player == null) return;
        Theme theme = ThemeManager.getCurrent();
        Vec3d base = mc.player.getPos().add(0, 48, 0);
        double time = System.currentTimeMillis() / 1800.0;
        String mode = getCurrentMode();

        if (mode.equals("Aurora")) {
            for (int layer = 0; layer < 4; layer++) {
                double radius = 38 + layer * 14;
                double yOff = layer * 6 + Math.sin(time + layer) * 2.5;
                int col = RenderUtil.withAlpha(RenderUtil.lerpColor(theme.primary, theme.secondary, layer / 3f), 130);
                WorldRenderUtil.drawCircle3D(context, base.add(0, yOff, 0), radius, 48, col,
                        Math.sin(time * 0.6 + layer) * 0.14,
                        Math.cos(time * 0.5 + layer) * 0.14);
            }
        } else if (mode.equals("Starfield")) {
            for (int i = 0; i < 36; i++) {
                double angle = (i * 2.39996) + time * 0.15;
                double dist = 16 + (i % 6) * 11;
                double sx = Math.cos(angle) * dist;
                double sz = Math.sin(angle) * dist;
                double sy = 10 + (i % 5) * 5 + Math.sin(time * 2 + i) * 1.2;
                int col = RenderUtil.withAlpha((i % 2 == 0) ? theme.primary : theme.secondary, 190);
                Vec3d starPos = base.add(sx, sy, sz);
                WorldRenderUtil.drawLine3D(context, starPos.add(-1.1, 0, 0), starPos.add(1.1, 0, 0), col);
                WorldRenderUtil.drawLine3D(context, starPos.add(0, 0, -1.1), starPos.add(0, 0, 1.1), col);
                WorldRenderUtil.drawLine3D(context, starPos.add(0, -1.1, 0), starPos.add(0, 1.1, 0), col);
            }
        } else {
            // Cyber Grid
            int col1 = RenderUtil.withAlpha(theme.primary, 110);
            int col2 = RenderUtil.withAlpha(theme.secondary, 110);
            for (int r = 20; r <= 80; r += 20) {
                WorldRenderUtil.drawCircle3D(context, base.add(0, 12, 0), r, 40, col1, 0, 0);
            }
            for (int i = 0; i < 8; i++) {
                double a = (Math.PI * i) / 4.0 + time * 0.1;
                Vec3d p1 = base.add(Math.cos(a) * 80, 12, Math.sin(a) * 80);
                Vec3d p2 = base.add(-Math.cos(a) * 80, 12, -Math.sin(a) * 80);
                WorldRenderUtil.drawLine3D(context, p1, p2, col2);
            }
        }
    }
}
