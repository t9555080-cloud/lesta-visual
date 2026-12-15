package com.pulsevisual.module.impl;

import com.pulsevisual.module.Category;
import com.pulsevisual.module.Module;
import com.pulsevisual.module.ModuleManager;
import com.pulsevisual.render.RenderUtil;
import com.pulsevisual.theme.Theme;
import com.pulsevisual.theme.ThemeManager;
import net.minecraft.client.gui.DrawContext;

import java.util.Comparator;
import java.util.List;

public class ArrayListModule extends Module {
    public ArrayListModule() {
        super("ArrayList", "Список активных модулей справа", Category.HUD, true);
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

        int y = 10;
        long offset = 0;
        for (Module mod : active) {
            int w = mc.textRenderer.getWidth(mod.getName()) + 10;
            int x = screenWidth - w - 8;
            int accent = RenderUtil.getAnimatedAccent(theme.primary, theme.secondary, offset);

            context.fill(x, y, x + w, y + 14, theme.background);
            context.fill(x + w - 2, y, x + w, y + 14, accent);
            context.drawTextWithShadow(mc.textRenderer, mod.getName(), x + 4, y + 3, accent);

            y += 15;
            offset += 180;
        }
    }
}
