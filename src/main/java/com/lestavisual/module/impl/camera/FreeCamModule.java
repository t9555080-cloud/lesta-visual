package com.lestavisual.module.impl.camera;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import net.minecraft.util.math.Vec3d;

public class FreeCamModule extends Module {
    public static boolean active = false;
    public static Vec3d prevCamPos = Vec3d.ZERO;
    public static Vec3d camPos = Vec3d.ZERO;
    public static float camSpeed = 0.45f;

    public FreeCamModule() {
        super("FreeCam", "Свободная камера для облёта (клавиша V)", Category.HANDS, false,
                "Медленно", "Норма", "Быстро");
    }

    @Override
    public void toggle() {
        super.toggle();
        active = isEnabled();
        if (active && mc.player != null) {
            camPos = mc.player.getEyePos();
            prevCamPos = camPos;
        }
    }

    public static Vec3d getInterpolatedPos(float tickDelta) {
        return prevCamPos.lerp(camPos, tickDelta);
    }

    @Override
    public void onTick() {
        active = isEnabled();
        if (!active || mc.player == null) return;

        prevCamPos = camPos;
        camSpeed = switch (getCurrentMode()) {
            case "Медленно" -> 0.25f;
            case "Быстро" -> 0.85f;
            default -> 0.45f;
        };

        // Держим тело на месте, пока летает свободная камера
        mc.player.setVelocity(0, mc.player.isOnGround() ? 0 : mc.player.getVelocity().y, 0);

        double yaw = Math.toRadians(mc.player.getYaw());
        double fwdX = -Math.sin(yaw);
        double fwdZ = Math.cos(yaw);
        double rightX = Math.cos(yaw);
        double rightZ = Math.sin(yaw);

        Vec3d move = Vec3d.ZERO;
        if (mc.options.forwardKey.isPressed()) move = move.add(fwdX, 0, fwdZ);
        if (mc.options.backKey.isPressed()) move = move.add(-fwdX, 0, -fwdZ);
        if (mc.options.leftKey.isPressed()) move = move.add(rightX, 0, rightZ);
        if (mc.options.rightKey.isPressed()) move = move.add(-rightX, 0, -rightZ);
        if (mc.options.jumpKey.isPressed()) move = move.add(0, 1, 0);
        if (mc.options.sneakKey.isPressed()) move = move.add(0, -1, 0);

        if (move.lengthSquared() > 0.0001) {
            camPos = camPos.add(move.normalize().multiply(camSpeed));
        }
    }
}
