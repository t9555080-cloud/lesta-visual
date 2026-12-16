package com.lestavisual.module.impl.world;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;

public class CustomFogModule extends Module {
    public CustomFogModule() {
        super("CustomFog", "Окрашивает небо в выбранный цвет мира", Category.WORLD, true);
    }
}
