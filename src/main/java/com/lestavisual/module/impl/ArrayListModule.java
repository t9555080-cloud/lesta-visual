package com.lestavisual.module.impl;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.module.ModuleManager;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.theme.Theme;
import com.lestavisual.theme.ThemeManager;
import net.minecraft.client.gui.DrawContext;

import java.util.Comparator;
import java.util.List;

public class ArrayListModule extends Module {
    public ArrayListModule() {
        super("ArrayList", "Список активных функций справа", Category.HUD, true);
    }

    @Override
    public void onRenderHud(DrawContext context) {
        if (mc.player == null) return;
        Theme theme = ThemeManager.getCurrent();
        int screenWidth = mc.getWindow().getScaledWidth();

        List<Module> active = ModuleManager.getModules().stream()
                .filter(Module::isEnabled)
                .sorted(Comparator.comparingInt((Module m) -> mc.textRenderer.getWidth(m.getName())).reversed())
                .toList();

        int y = 12;
        long offset = 0;
        for (Module mod : active) {
            int w = mc.textRenderer.getWidth(mod.getName()) + 14;
            int x = screenWidth - w - 10;
            int accent = RenderUtil.getAnimatedAccent(theme.primary, theme.secondary, offset);

            RenderUtil.drawRoundedRect(context, x, y, w, 15, theme.background);
            context.fill(x + w - 2, y + 2, x + w, y + 13, accent);
            context.drawTextWithShadow(mc.textRenderer, mod.getName(), x + 6, y + 4, accent);

            y += 17;
            offset += 160;
        }
    }
}
