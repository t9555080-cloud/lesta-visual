package com.lestavisual.module.impl.camera;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;

public class ViewModelModule extends Module {
    public static float handX = 0.06f;
    public static float handY = -0.06f;
    public static float handZ = -0.08f;
    public static float handScale = 0.88f;

    public ViewModelModule() {
        super("ViewModel", "Положение рук в кадре и анимация удара", Category.HANDS, true,
                "Smooth", "1.8 Block", "Spin", "Swipe");
    }
}
