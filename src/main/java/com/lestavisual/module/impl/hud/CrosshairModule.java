package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;

public class CrosshairModule extends Module {
    public CrosshairModule() {
        super("Crosshair", "Минималистичный динамический прицел", Category.HUD, false);
    }

    @Override
    public void onRenderHud(DrawContext context, boolean chatOpen) {
        if (mc.player == null) return;
        int cx = mc.getWindow().getScaledWidth() / 2;
        int cy = mc.getWindow().getScaledHeight() / 2;
        float cooldown = 1.0f - mc.player.getAttackCooldownProgress(0f);
        int gap = 3 + (int) (cooldown * 5);
        int len = 5;
        int col = ColorEngine.getUiColor();
        context.fill(cx - gap - len, cy, cx - gap, cy + 1, col);
        context.fill(cx + gap + 1, cy, cx + gap + len + 1, cy + 1, col);
        context.fill(cx, cy - gap - len, cx + 1, cy - gap, col);
        context.fill(cx, cy + gap + 1, cx + 1, cy + gap + len + 1, col);
    }
}
