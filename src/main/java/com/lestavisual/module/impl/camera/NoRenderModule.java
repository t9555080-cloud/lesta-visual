package com.lestavisual.module.impl.camera;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;

public class NoRenderModule extends Module {
    public NoRenderModule() {
        super("NoRender", "Низкий огонь и без тряски камеры при уроне", Category.HANDS, true);
    }
}
