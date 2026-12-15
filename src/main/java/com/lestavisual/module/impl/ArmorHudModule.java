package com.lestavisual.module.impl;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

public class ArmorHudModule extends Module {
    public ArmorHudModule() {
        super("ArmorHUD", "Иконки надетой брони над хотбаром", Category.HUD, true);
    }

    @Override
    public void onRenderHud(DrawContext context) {
        if (mc.player == null) return;
        int screenWidth = mc.getWindow().getScaledWidth();
        int screenHeight = mc.getWindow().getScaledHeight();

        int x = screenWidth / 2 + 12;
        int y = screenHeight - 56;

        for (ItemStack stack : mc.player.getArmorItems()) {
            if (!stack.isEmpty()) {
                context.drawItem(stack, x, y);
                context.drawStackOverlay(mc.textRenderer, stack, x, y);
                x += 18;
            }
        }
    }
}
