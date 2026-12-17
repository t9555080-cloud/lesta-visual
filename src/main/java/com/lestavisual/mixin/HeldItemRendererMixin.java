package com.lestavisual.mixin;

import com.lestavisual.module.ModuleManager;
import com.lestavisual.module.impl.camera.ViewModelModule;
import com.lestavisual.module.impl.wear3d.KarambitModule;
import com.lestavisual.render.Karambit3DRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"), cancellable = true)
    private void onRenderFirstPersonItem(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        boolean right = (hand == Hand.MAIN_HAND && player.getMainArm() == Arm.RIGHT)
                || (hand == Hand.OFF_HAND && player.getMainArm() == Arm.LEFT);
        float dir = right ? 1.0f : -1.0f;

        KarambitModule karambit = ModuleManager.getModule(KarambitModule.class);
        if (karambit != null && karambit.isEnabled() && hand == Hand.MAIN_HAND) {
            ViewModelModule vm = ModuleManager.getModule(ViewModelModule.class);
            if (vm != null && vm.isEnabled()) {
                matrices.translate(ViewModelModule.handX * dir, ViewModelModule.handY, ViewModelModule.handZ);
                matrices.scale(ViewModelModule.handScale, ViewModelModule.handScale, ViewModelModule.handScale);
            }
            MinecraftClient mc = MinecraftClient.getInstance();
            boolean blocking = mc.options.useKey.isPressed();
            Karambit3DRenderer.renderFirstPerson(
                    matrices, right, swingProgress,
                    KarambitModule.getInspectProgress(),
                    KarambitModule.getDrawProgress(),
                    blocking,
                    KarambitModule.getComboStep(),
                    karambit.getCurrentMode()
            );
            ci.cancel();
            return;
        }

        ViewModelModule vm = ModuleManager.getModule(ViewModelModule.class);
        if (vm != null && vm.isEnabled() && !item.isEmpty()) {
            matrices.translate(ViewModelModule.handX * dir, ViewModelModule.handY, ViewModelModule.handZ);
            matrices.scale(ViewModelModule.handScale, ViewModelModule.handScale, ViewModelModule.handScale);

            if (swingProgress > 0.01f && hand == Hand.MAIN_HAND) {
                String mode = vm.getCurrentMode();
                float s = (float) Math.sin(swingProgress * Math.PI);
                if (mode.equals("1.8 Block")) {
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-45f * s));
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(30f * dir * s));
                } else if (mode.equals("Spin")) {
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(360f * swingProgress * dir));
                } else if (mode.equals("Swipe")) {
                    matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-70f * dir * s));
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-35f * s));
                }
            }
        }
    }
}
