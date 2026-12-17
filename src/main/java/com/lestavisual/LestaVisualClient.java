package com.lestavisual;

import com.lestavisual.gui.LestaClickGui;
import com.lestavisual.gui.LestaTitleScreen;
import com.lestavisual.module.ModuleManager;
import com.lestavisual.module.impl.camera.FreeCamModule;
import com.lestavisual.module.impl.camera.ZoomModule;
import com.lestavisual.module.impl.wear3d.KarambitModule;
import com.lestavisual.module.impl.world.AmbienceModule;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public class LestaVisualClient implements ClientModInitializer {
    private static KeyBinding openGuiKey;
    private static KeyBinding zoomKey;
    private static KeyBinding inspectKey;
    private static KeyBinding drawKey;
    private static KeyBinding freecamKey;

    @Override
    public void onInitializeClient() {
        ModuleManager.init();

        openGuiKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.lestavisual.clickgui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.lestavisual"
        ));

        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.lestavisual.zoom",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                "category.lestavisual"
        ));

        inspectKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.lestavisual.inspect",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_R,
                "category.lestavisual"
        ));

        drawKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.lestavisual.draw",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_G,
                "category.lestavisual"
        ));

        freecamKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.lestavisual.freecam",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                "category.lestavisual"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.currentScreen instanceof TitleScreen && !LestaTitleScreen.useVanilla) {
                client.setScreen(new LestaTitleScreen());
            }

            while (openGuiKey.wasPressed()) {
                client.setScreen(new LestaClickGui());
            }
            while (inspectKey.wasPressed()) {
                KarambitModule.triggerInspect();
            }
            while (drawKey.wasPressed()) {
                KarambitModule.triggerDraw();
            }
            while (freecamKey.wasPressed()) {
                FreeCamModule fc = ModuleManager.getModule(FreeCamModule.class);
                if (fc != null) fc.toggle();
            }

            ZoomModule.zoomKeyPressed = zoomKey.isPressed();
            ModuleManager.onTick();

            if (client.world != null) {
                AmbienceModule amb = ModuleManager.getModule(AmbienceModule.class);
                if (amb != null && amb.isEnabled()) {
                    client.world.setTime(client.world.getTime(), amb.getCustomTimeOfDay(), false);
                }
            }
        });

        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient && player == MinecraftClient.getInstance().player) {
                ModuleManager.onAttack(entity);
            }
            return ActionResult.PASS;
        });

        HudRenderCallback.EVENT.register((drawContext, renderTickCounter) -> {
            ModuleManager.onRenderHud(drawContext, MinecraftClient.getInstance());
        });

        WorldRenderEvents.AFTER_TRANSLUCENT.register(context -> {
            ModuleManager.onRenderWorld(context);
        });

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (screen instanceof TitleScreen && !LestaTitleScreen.useVanilla) {
                client.execute(() -> {
                    if (client.currentScreen instanceof TitleScreen && !LestaTitleScreen.useVanilla) {
                        client.setScreen(new LestaTitleScreen());
                    }
                });
                return;
            }
            ScreenMouseEvents.afterMouseScroll(screen).register((scr, mouseX, mouseY, horizontalAmount, verticalAmount) -> {
                ModuleManager.onMouseScroll(verticalAmount, client);
            });
        });
    }
}
