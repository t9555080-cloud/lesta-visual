package com.lestavisual.module.impl.hud;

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
        super("ArrayList", "Список включённых модулей справа сверху", Category.HUD, true);
    }

    @Override
    public void onRenderHud(DrawContext context, boolean chatOpen) {
        if (mc.player == null) return;
        Theme theme = ThemeManager.getCurrent();
        int screenWidth = mc.getWindow().getScaledWidth();

        List<Module> active = ModuleManager.getModules().stream()
                .filter(Module::isEnabled)
                .sorted(Comparator.comparingInt((Module m) -> mc.textRenderer.getWidth(getLabel(m))).reversed())
                .toList();

        int y = 10;
        long offset = 0;
        for (Module mod : active) {
            String label = getLabel(mod);
            int w = mc.textRenderer.getWidth(label) + 12;
            int x = screenWidth - w - 8;
            int accent = RenderUtil.getAnimatedAccent(theme.primary, theme.secondary, offset);

            RenderUtil.drawRoundedRect(context, x, y, w, 14, Theme.BG_MAIN);
            context.fill(x + w - 2, y + 1, x + w, y + 13, accent);
            context.drawTextWithShadow(mc.textRenderer, label, x + 5, y + 3, accent);

            y += 15;
            offset += 140;
        }
    }

    private String getLabel(Module m) {
        return m.hasModes() ? (m.getName() + " [" + m.getCurrentMode() + "]") : m.getName();
    }
}
