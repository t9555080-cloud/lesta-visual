package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.module.ModuleManager;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.render.UiFont;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;

import java.util.Comparator;
import java.util.List;

public class ArrayListModule extends Module {
    public ArrayListModule() {
        super("ArrayList", "Список активных модулей в правом углу", Category.HUD, true);
    }

    @Override
    public void onRenderHud(DrawContext context, boolean chatOpen) {
        if (mc.player == null) return;
        int screenWidth = mc.getWindow().getScaledWidth();
        int accent = ColorEngine.getUiColor();

        List<Module> active = ModuleManager.getModules().stream()
                .filter(Module::isEnabled)
                .sorted(Comparator.comparingInt((Module m) -> UiFont.width(mc.textRenderer, m.getName(), UiFont.SMALL)).reversed())
                .toList();

        int y = 10;
        for (Module mod : active) {
            String label = mod.getName();
            int w = UiFont.width(mc.textRenderer, label, UiFont.SMALL) + 14;
            int x = screenWidth - w - 10;
            RenderUtil.drawSmoothRect(context, x, y, w, 14, 4, 0xE6090A0F);
            context.fill(x + w - 2, y + 3, x + w, y + 11, accent);
            UiFont.drawSmall(context, mc.textRenderer, label, x + 6, y + 3, ColorEngine.TEXT_MAIN);
            y += 15;
        }
    }
}
