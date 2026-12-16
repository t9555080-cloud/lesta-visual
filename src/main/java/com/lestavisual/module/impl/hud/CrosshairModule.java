package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.theme.Theme;
import com.lestavisual.theme.ThemeManager;
import net.minecraft.client.gui.DrawContext;

public class CrosshairModule extends Module {
    public CrosshairModule() {
        super("Crosshair", "Неоновый динамический прицел по центру", Category.HUD, false);
    }

    @Override
    public void onRenderHud(DrawContext context, boolean chatOpen) {
        if (mc.player == null) return;
        Theme theme = ThemeManager.getCurrent();
        int cx = mc.getWindow().getScaledWidth() / 2;
        int cy = mc.getWindow().getScaledHeight() / 2;

        float cooldown = 1.0f - mc.player.getAttackCooldownProgress(0f);
        int gap = 3 + (int) (cooldown * 5);
        int len = 5;
        int col = theme.primary;

        context.fill(cx - gap - len, cy, cx - gap, cy + 1, col);
        context.fill(cx + gap + 1, cy, cx + gap + len + 1, cy + 1, col);
        context.fill(cx, cy - gap - len, cx + 1, cy - gap, col);
        context.fill(cx, cy + gap + 1, cx + 1, cy + gap + len + 1, col);
    }
}
