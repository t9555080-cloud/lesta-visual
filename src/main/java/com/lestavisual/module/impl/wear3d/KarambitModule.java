package com.lestavisual.module.impl.wear3d;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.render.Batch3DRenderer;
import com.lestavisual.theme.ColorEngine;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class KarambitModule extends Module {
    public KarambitModule() {
        super("3D Karambit", "3D-керамбит в руке вместо любого предмета с анимацией удара", Category.WEAR3D, true,
                "Neon Doppler", "Fade Gold", "Crimson Web", "Carbon Black");
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        // Отображение 3D-керамбита в правой руке игрока при виде от 3-го лица
        if (mc.player == null || mc.options.getPerspective().isFirstPerson()) return;

        float td = context.tickCounter().getTickDelta(true);
        double px = MathHelper.lerp(td, mc.player.prevX, mc.player.getX());
        double py = MathHelper.lerp(td, mc.player.prevY, mc.player.getY());
        double pz = MathHelper.lerp(td, mc.player.prevZ, mc.player.getZ());
        float bodyYaw = MathHelper.lerpAngleDegrees(td, mc.player.prevBodyYaw, mc.player.bodyYaw);
        float swing = mc.player.getHandSwingProgress(td);

        // Правая кисть игрока от 3-го лица + взмах при ударе
        double swingFwd = Math.sin(swing * Math.PI) * 0.35;
        double swingUp = Math.sin(swing * Math.PI) * 0.22;
        Vec3d handOrigin = Batch3DRenderer.transformEntityLocal(
                new Vec3d(px, py + 0.85 + swingUp, pz),
                0.36, 0.0, 0.22 + swingFwd, bodyYaw, 0f);

        int col = switch (getCurrentMode()) {
            case "Fade Gold" -> 0xFFF59E0B;
            case "Crimson Web" -> 0xFFE11D48;
            case "Carbon Black" -> 0xFF334155;
            default -> ColorEngine.getKarambitColor();
        };
        int edge = ColorEngine.brighten(col, 0.3f);

        // Изогнутый клинок керамбита в руке от 3-го лица
        Vec3d p0 = Batch3DRenderer.transformEntityLocal(handOrigin, 0, 0, 0.0, bodyYaw, 0);
        Vec3d p1 = Batch3DRenderer.transformEntityLocal(handOrigin, 0, -0.04, 0.16, bodyYaw, 0);
        Vec3d p2 = Batch3DRenderer.transformEntityLocal(handOrigin, 0, -0.14, 0.28, bodyYaw, 0);
        Vec3d pTip = Batch3DRenderer.transformEntityLocal(handOrigin, 0, -0.26, 0.34, bodyYaw, 0);

        Batch3DRenderer.addTri(p0, p1, p2, ColorEngine.withAlpha(col, 235), true);
        Batch3DRenderer.addTri(p1, p2, pTip, ColorEngine.withAlpha(edge, 245), true);
        Batch3DRenderer.addLine(p0, p1, 0xFFFFFFFF, true);
        Batch3DRenderer.addLine(p1, p2, 0xFFFFFFFF, true);
        Batch3DRenderer.addLine(p2, pTip, 0xFFFFFFFF, true);
    }
}
