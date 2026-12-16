package com.lestavisual.mixin;

import com.lestavisual.module.ModuleManager;
import com.lestavisual.module.impl.world.AmbienceModule;
import com.lestavisual.module.impl.world.CustomFogModule;
import com.lestavisual.theme.ThemeManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public class ClientWorldMixin {

    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void onGetSkyColor(Vec3d cameraPos, float tickDelta, CallbackInfoReturnable<Integer> cir) {
        CustomFogModule fog = ModuleManager.getModule(CustomFogModule.class);
        if (fog != null && fog.isEnabled()) {
            int p = ThemeManager.getCurrent().primary;
            int r = ((p >> 16) & 0xFF) / 3;
            int g = ((p >> 8) & 0xFF) / 3;
            int b = (p & 0xFF) / 3;
            cir.setReturnValue((r << 16) | (g << 8) | b);
        }
    }
}
