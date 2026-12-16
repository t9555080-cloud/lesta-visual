package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;

public class CrosshairModule extends Module {
    public CrosshairModule() {
        super("Crosshair", "Кастомный прицел (полностью заменяет стандартный)", Category.HUD, true,
                "Dynamic Cross", "Circle Dot", "Cyber T");
    }

    @Override
    public void onRenderHud(DrawContext context, boolean chatOpen) {
        if (mc.player == null || !mc.options.getPerspective().isFirstPerson()) return;
        int cx = mc.getWindow().getScaledWidth() / 2;
        int cy = mc.getWindow().getScaledHeight() / 2;

        float cooldown = 1.0f - mc.player.getAttackCooldownProgress(0f);
        int col = ColorEngine.getUiColor();
        int outline = 0xCC050508;
        String mode = getCurrentMode();

        if (mode.equals("Circle Dot")) {
            int r = 4 + (int) (cooldown * 4);
            // Центр
            context.fill(cx - 1, cy - 1, cx + 2, cy + 2, outline);
            context.fill(cx, cy, cx + 1, cy + 1, 0xFFFFFFFF);
            // Аккуратное кольцо вокруг
            for (int i = 0; i < 24; i++) {
                double a = (2.0 * Math.PI * i) / 24.0;
                int px = cx + (int) Math.round(Math.cos(a) * r);
                int py = cy + (int) Math.round(Math.sin(a) * r);
                context.fill(px, py, px + 1, py + 1, col);
            }
        } else if (mode.equals("Cyber T")) {
            int gap = 3 + (int) (cooldown * 5);
            int len = 5;
            // Левая, правая и нижняя палочки + точка в центре
            drawBar(context, cx - gap - len, cy, cx - gap, cy + 1, col, outline);
            drawBar(context, cx + gap + 1, cy, cx + gap + len + 1, cy + 1, col, outline);
            drawBar(context, cx, cy + gap + 1, cx + 1, cy + gap + len + 1, col, outline);
            context.fill(cx - 1, cy - 1, cx + 2, cy + 2, outline);
            context.fill(cx, cy, cx + 1, cy + 1, 0xFFFFFFFF);
        } else {
            // Dynamic Cross с тонкой тёмной обводкой для читаемости на любом фоне
            int gap = 3 + (int) (cooldown * 5);
            int len = 5;
            drawBar(context, cx - gap - len, cy, cx - gap, cy + 1, col, outline);
            drawBar(context, cx + gap + 1, cy, cx + gap + len + 1, cy + 1, col, outline);
            drawBar(context, cx, cy - gap - len, cx + 1, cy - gap, col, outline);
            drawBar(context, cx, cy + gap + 1, cx + 1, cy + gap + len + 1, col, outline);
            context.fill(cx, cy, cx + 1, cy + 1, 0xFFFFFFFF);
        }
    }

    private void drawBar(DrawContext ctx, int x1, int y1, int x2, int y2, int color, int outline) {
        ctx.fill(x1 - 1, y1 - 1, x2 + 1, y2 + 1, outline);
        ctx.fill(x1, y1, x2, y2, color);
    }
}
