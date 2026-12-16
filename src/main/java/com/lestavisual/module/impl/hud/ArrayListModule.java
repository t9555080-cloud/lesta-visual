package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.module.ModuleManager;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.render.SmoothFontRenderer;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;

import java.util.Comparator;
import java.util.List;

public class ArrayListModule extends Module {
    public ArrayListModule() {
        super("ArrayList", "Список активных модулей справа", Category.HUD, true);
    }

    @Override
    public void onRenderHud(DrawContext context, boolean chatOpen) {
        if (mc.player == null) return;
        int screenWidth = mc.getWindow().getScaledWidth();
        int accent = ColorEngine.getUiColor();
        SmoothFontRenderer reg = SmoothFontRenderer.regular();

        List<Module> active = ModuleManager.getModules().stream()
                .filter(Module::isEnabled)
                .sorted(Comparator.comparingDouble((Module m) -> reg.getWidth(m.getName())).reversed())
                .toList();

        int y = 8;
        for (Module mod : active) {
            String label = mod.getName();
            int w = (int) reg.getWidth(label) + 14;
            int x = screenWidth - w - 8;
            RenderUtil.drawSmoothRect(context, x, y, w, 15, 3, 0xE609090E);
            context.fill(x + w - 2, y + 2, x + w, y + 13, accent);
            reg.draw(context, label, x + 6, y + 1, ColorEngine.TEXT_MAIN);
            y += 16;
        }
    }
}
