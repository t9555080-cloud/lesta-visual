package com.lestavisual.module.impl.camera;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;

public class NoRenderModule extends Module {
    public NoRenderModule() {
        super("NoRender", "Убирает огонь на пол-экрана и тряску при уроне", Category.CAMERA, true);
    }
}
