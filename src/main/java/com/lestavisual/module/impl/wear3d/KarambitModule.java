package com.lestavisual.module.impl.wear3d;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.render.Batch3DRenderer;
import com.lestavisual.render.Karambit3DRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;

public class KarambitModule extends Module {
    public static float karambitScale = 0.94f;
    public static boolean slashTrail = true;

    private static long inspectStartTime = 0L;
    private static final long INSPECT_DURATION_MS = 1150L;

    private static long drawStartTime = 0L;
    private static final long DRAW_DURATION_MS = 480L;

    private static int comboCounter = 0;
    private static int lastHotbarSlot = -1;
    private static boolean wasSwinging = false;

    public KarambitModule() {
        super("3D Karambit", "Высокополигональный 3D-керамбит с PvP-анимациями и шлейфом", Category.WEAR3D, true,
                "Doppler", "Fade", "Crimson", "Emerald", "Ice", "Carbon");
    }

    public static void triggerInspect() {
        inspectStartTime = System.currentTimeMillis();
    }

    public static void triggerDraw() {
        drawStartTime = System.currentTimeMillis();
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

    public static float getDrawProgress() {
        if (drawStartTime == 0L) return 0f;
        long elapsed = System.currentTimeMillis() - drawStartTime;
        if (elapsed >= DRAW_DURATION_MS) {
            drawStartTime = 0L;
            return 0f;
        }
        return (float) elapsed / (float) DRAW_DURATION_MS;
    }

    public static int getComboStep() {
        return comboCounter;
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;

        // Автоматическая анимация доставания при переключении слота хотбара
        int slot = mc.player.getInventory().selectedSlot;
        if (lastHotbarSlot != -1 && slot != lastHotbarSlot) {
            triggerDraw();
        }
        lastHotbarSlot = slot;

        // Чередуем PvP-комбо на каждом взмахе руки
        boolean swinging = mc.player.handSwinging;
        if (swinging && !wasSwinging) {
            comboCounter++;
        }
        wasSwinging = swinging;
    }

    @Override
    public void onAttack(Entity target) {
        comboCounter++;
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        if (mc.player == null || mc.options.getPerspective().isFirstPerson()) return;
        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;

        float td = context.tickCounter().getTickDelta(true);
        double px = MathHelper.lerp(td, mc.player.prevX, mc.player.getX());
        double py = MathHelper.lerp(td, mc.player.prevY, mc.player.getY());
        double pz = MathHelper.lerp(td, mc.player.prevZ, mc.player.getZ());
        float bodyYaw = MathHelper.lerpAngleDegrees(td, mc.player.prevBodyYaw, mc.player.bodyYaw);
        float swing = mc.player.getHandSwingProgress(td);

        double swingFwd = Math.sin(swing * Math.PI) * 0.36;
        double swingUp = Math.sin(swing * Math.PI) * 0.24;
        Vec3d handWorld = Batch3DRenderer.transformEntityLocal(
                new Vec3d(px, py + (mc.player.isInSneakingPose() ? 0.72 : 0.88) + swingUp, pz),
                0.38, 0.0, 0.28 + swingFwd, bodyYaw, 0f);

        Vec3d cam = context.camera().getPos();
        matrices.push();
        matrices.translate(handWorld.x - cam.x, handWorld.y - cam.y, handWorld.z - cam.z);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-bodyYaw - 90f));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(-18f + (float) Math.sin(swing * Math.PI) * 85f));
        matrices.scale(0.64f * karambitScale, 0.64f * karambitScale, 0.64f * karambitScale);

        Karambit3DRenderer.drawKarambitGeometry(matrices.peek().getPositionMatrix(), getCurrentMode());
        matrices.pop();
    }
}
