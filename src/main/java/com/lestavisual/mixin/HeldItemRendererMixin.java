package com.lestavisual.mixin;

import com.lestavisual.module.ModuleManager;
import com.lestavisual.module.impl.camera.ViewModelModule;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void onRenderFirstPersonItem(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        ViewModelModule vm = ModuleManager.getModule(ViewModelModule.class);
        if (vm != null && vm.isEnabled() && !item.isEmpty()) {
            boolean mainHand = (hand == Hand.MAIN_HAND && player.getMainArm() == Arm.RIGHT)
                    || (hand == Hand.OFF_HAND && player.getMainArm() == Arm.LEFT);
            matrices.translate(mainHand ? 0.06 : -0.06, -0.08, -0.08);
            matrices.scale(0.86f, 0.86f, 0.86f);
        }
    }
}
