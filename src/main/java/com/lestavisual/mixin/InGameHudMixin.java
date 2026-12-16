package com.lestavisual.mixin;

import com.lestavisual.module.ModuleManager;
import com.lestavisual.module.impl.hud.CrosshairModule;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {

    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void onRenderCrosshair(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        CrosshairModule custom = ModuleManager.getModule(CrosshairModule.class);
        if (custom != null && custom.isEnabled()) {
            ci.cancel(); // Полностью отключаем стандартный белый прицел Minecraft!
        }
    }
}
