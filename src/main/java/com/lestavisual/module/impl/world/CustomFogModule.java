package com.lestavisual.module.impl.world;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;

public class CustomFogModule extends Module {
    public CustomFogModule() {
        super("CustomFog", "Окрашивает небо и атмосферу в выбранный цвет", Category.WORLD, true);
    }
}
