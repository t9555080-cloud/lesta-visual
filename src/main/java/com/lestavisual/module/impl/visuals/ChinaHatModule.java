package com.lestavisual.module.impl.visuals;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.render.WorldRenderUtil;
import com.lestavisual.theme.Theme;
import com.lestavisual.theme.ThemeManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.util.math.Vec3d;

public class ChinaHatModule extends Module {
    public ChinaHatModule() {
        super("ChinaHat", "Неоновая 3D-шляпа над головой (от 3-го лица)", Category.VISUALS, false);
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        if (mc.player == null || mc.options.getPerspective().isFirstPerson()) return;
        Theme theme = ThemeManager.getCurrent();

        float tickDelta = context.tickCounter().getTickDelta(true);
        double px = mc.player.prevX + (mc.player.getX() - mc.player.prevX) * tickDelta;
        double py = mc.player.prevY + (mc.player.getY() - mc.player.prevY) * tickDelta + mc.player.getHeight() + 0.08;
        double pz = mc.player.prevZ + (mc.player.getZ() - mc.player.prevZ) * tickDelta;

        Vec3d base = new Vec3d(px, py, pz);
        Vec3d tip = base.add(0, 0.34, 0);
        double radius = 0.56;

        int ringCol = RenderUtil.withAlpha(theme.primary, 220);
        WorldRenderUtil.drawCircle3D(context, base, radius, 32, ringCol, 0, 0);

        for (int i = 0; i < 16; i++) {
            double angle = (2.0 * Math.PI * i) / 16.0;
            Vec3d edge = base.add(Math.cos(angle) * radius, 0, Math.sin(angle) * radius);
            int ribCol = RenderUtil.withAlpha(RenderUtil.lerpColor(theme.primary, theme.secondary, i / 16f), 170);
            WorldRenderUtil.drawLine3D(context, tip, edge, ribCol);
        }
    }
}
