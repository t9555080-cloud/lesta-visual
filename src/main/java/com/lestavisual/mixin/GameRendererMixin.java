package com.lestavisual.mixin;

import com.lestavisual.module.ModuleManager;
import com.lestavisual.module.impl.camera.NoRenderModule;
import com.lestavisual.module.impl.camera.ZoomModule;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void onTiltViewWhenHurt(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        NoRenderModule noRender = ModuleManager.getModule(NoRenderModule.class);
        if (noRender != null && noRender.isEnabled()) {
            ci.cancel();
        }
    }

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void onGetFov(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Float> cir) {
        ZoomModule zoom = ModuleManager.getModule(ZoomModule.class);
        float mult = ZoomModule.getFovMultiplier(zoom != null && zoom.isEnabled());
        if (Math.abs(mult - 1.0f) > 0.001f) {
            cir.setReturnValue(cir.getReturnValue() * mult);
        }
    }
}
