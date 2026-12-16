package com.lestavisual.module.impl.wear3d;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.render.Batch3DRenderer;
import com.lestavisual.render.Karambit3DRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

public class KarambitModule extends Module {
    public static float karambitScale = 0.92f;
    private static long inspectStartTime = 0L;
    private static final long INSPECT_DURATION_MS = 1150L;

    public KarambitModule() {
        super("3D Karambit", "3D-керамбит в руке вместо предмета (R — прокрутка)", Category.WEAR3D, true,
                "Doppler", "Fade", "Crimson", "Emerald", "Carbon");
    }

    public static void triggerInspect() {
        inspectStartTime = System.currentTimeMillis();
    }

    public static float getInspectProgress() {
        if (inspectStartTime == 0L) return 0f;
        long elapsed = System.currentTimeMillis() - inspectStartTime;
        if (elapsed >= INSPECT_DURATION_MS) {
            inspectStartTime = 0L;
            return 0f;
        }
        return (float) elapsed / (float) INSPECT_DURATION_MS;
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        // Полноценная детализированная 3D-модель керамбита в руке от 3-го лица
        if (mc.player == null || mc.options.getPerspective().isFirstPerson()) return;
        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;

        float td = context.tickCounter().getTickDelta(true);
        double px = MathHelper.lerp(td, mc.player.prevX, mc.player.getX());
        double py = MathHelper.lerp(td, mc.player.prevY, mc.player.getY());
        double pz = MathHelper.lerp(td, mc.player.prevZ, mc.player.getZ());
        float bodyYaw = MathHelper.lerpAngleDegrees(td, mc.player.prevBodyYaw, mc.player.bodyYaw);
        float swing = mc.player.getHandSwingProgress(td);

        double swingFwd = Math.sin(swing * Math.PI) * 0.34;
        double swingUp = Math.sin(swing * Math.PI) * 0.22;
        Vec3d handWorld = Batch3DRenderer.transformEntityLocal(
                new Vec3d(px, py + (mc.player.isInSneakingPose() ? 0.72 : 0.88) + swingUp, pz),
                0.38, 0.0, 0.28 + swingFwd, bodyYaw, 0f);

        Vec3d cam = context.camera().getPos();
        matrices.push();
        matrices.translate(handWorld.x - cam.x, handWorld.y - cam.y, handWorld.z - cam.z);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-bodyYaw - 90f));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-18f + (float) Math.sin(swing * Math.PI) * 75f));
        matrices.scale(0.62f * karambitScale, 0.62f * karambitScale, 0.62f * karambitScale);

        Karambit3DRenderer.drawKarambitGeometry(matrices.peek().getPositionMatrix(), getCurrentMode());
        matrices.pop();
    }
}
