package com.lestavisual.module.impl.hud;

import com.lestavisual.module.Category;
import com.lestavisual.module.HudWidget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

public class ArmorHudModule extends HudWidget {
    public ArmorHudModule() {
        super("ArmorHUD", "Надетая броня (двигается в чате)", Category.HUD, true, 260, 220);
        setBaseSize(74, 18);
    }

    @Override
    protected void renderWidget(DrawContext context, boolean chatOpen) {
        if (mc.player == null) return;
        int x = 0;
        for (ItemStack stack : mc.player.getArmorItems()) {
            if (!stack.isEmpty()) {
                context.drawItem(stack, x, 0);
                context.drawStackOverlay(mc.textRenderer, stack, x, 0);
            }
            x += 18;
        }
        setBaseSize(74, 18);
    }
}
