package com.lestavisual.module.impl.camera;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;

public class ZoomModule extends Module {
    public static boolean zoomKeyPressed = false;
    private static float currentMultiplier = 1.0f;

    public ZoomModule() {
        super("SmoothZoom", "Плавное приближение камеры на клавишу C", Category.CAMERA, true);
    }

    public static float getFovMultiplier(boolean enabled) {
        float target = (enabled && zoomKeyPressed) ? 0.28f : 1.0f;
        currentMultiplier += (target - currentMultiplier) * 0.22f;
        return currentMultiplier;
    }
}
