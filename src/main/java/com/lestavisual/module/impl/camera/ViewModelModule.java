package com.lestavisual.module.impl.camera;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;

public class ViewModelModule extends Module {
    public static float handX = 0.08f;
    public static float handY = -0.08f;
    public static float handZ = -0.10f;
    public static float handScale = 0.85f;

    public ViewModelModule() {
        super("ViewModel", "Настройка положения рук и анимации удара (ПКМ)", Category.CAMERA, true, "Smooth", "1.8 Block", "Spin", "Swipe");
    }
}
