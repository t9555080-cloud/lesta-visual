package com.lestavisual.module;

import com.lestavisual.config.ConfigManager;
import com.lestavisual.gui.NotificationManager;
import com.lestavisual.module.impl.camera.*;
import com.lestavisual.module.impl.hud.*;
import com.lestavisual.module.impl.visuals.*;
import com.lestavisual.module.impl.wear3d.*;
import com.lestavisual.module.impl.world.*;
import com.lestavisual.render.Batch3DRenderer;
import com.lestavisual.render.UiFont;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.entity.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ModuleManager {
    private static final List<Module> modules = new ArrayList<>();
    private static HudWidget draggingWidget = null;
    private static float dragOffsetX = 0, dragOffsetY = 0;
    private static boolean wasMouseDown = false;

    public static void init() {
        modules.clear();
        // 3D Wear
        modules.add(new KarambitModule());
        modules.add(new Hats3DModule());
        modules.add(new Back3DModule());

        // Visuals
        modules.add(new TargetEspModule());
        modules.add(new KillEffectsModule());
        modules.add(new HitIndicatorsModule());
        modules.add(new RangeCircleModule());
        modules.add(new HitSoundsModule());
        modules.add(new WorldParticlesModule());
        modules.add(new JumpCirclesModule());
        modules.add(new TrailsModule());
        modules.add(new BlockOverlayModule());

        // World
        modules.add(new Sky3DModule());
        modules.add(new AmbienceModule());
        modules.add(new CustomFogModule());
        modules.add(new FullbrightModule());

        // HUD
        modules.add(new CrosshairModule());
        modules.add(new WatermarkModule());
        modules.add(new KeybindsHudModule());
        modules.add(new TargetHudModule());
        modules.add(new CoordsHudModule());
        modules.add(new ArrayListModule());
        modules.add(new PotionHudModule());
        modules.add(new KeystrokesModule());

        // Hands & Camera
        modules.add(new ViewModelModule());
        modules.add(new NoRenderModule());
        modules.add(new ZoomModule());
        modules.add(new FreeCamModule());

        ConfigManager.load();
    }

    public static List<Module> getModules() { return modules; }

    @SuppressWarnings("unchecked")
    public static <T extends Module> T getModule(Class<T> clazz) {
        for (Module m : modules) {
            if (clazz.isInstance(m)) return (T) m;
        }
        return null;
    }

    public static List<Module> getByCategory(Category category) {
        return modules.stream().filter(m -> m.getCategory() == category).collect(Collectors.toList());
    }

    public static void onTick() {
        for (Module m : modules) {
            if (m.isEnabled()) m.onTick();
        }
    }

    public static void onAttack(Entity target) {
        for (Module m : modules) {
            if (m.isEnabled()) m.onAttack(target);
        }
    }

    public static void onRenderHud(DrawContext context, MinecraftClient mc) {
        boolean chatOpen = mc.currentScreen instanceof ChatScreen;
        if (chatOpen) {
            handleHudDragging(mc);
        } else {
            if (draggingWidget != null) {
                draggingWidget = null;
                ConfigManager.save();
            }
            wasMouseDown = false;
        }

        for (Module m : modules) {
            if (m.isEnabled()) m.onRenderHud(context, chatOpen);
        }
        NotificationManager.render(context, mc);

        if (chatOpen) {
            String hint = "Редактор HUD: ЛКМ — перетаскивание  •  Колёсико мыши — масштаб";
            UiFont.drawCentered(context, mc.textRenderer, hint, UiFont.REGULAR,
                    mc.getWindow().getScaledWidth() / 2, 10, 0xFFCBD5E1);
        }
    }

    private static void handleHudDragging(MinecraftClient mc) {
        double mouseX = mc.mouse.getX() * mc.getWindow().getScaledWidth() / Math.max(1, mc.getWindow().getWidth());
        double mouseY = mc.mouse.getY() * mc.getWindow().getScaledHeight() / Math.max(1, mc.getWindow().getHeight());
        boolean mouseDown = org.lwjgl.glfw.GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_LEFT) == org.lwjgl.glfw.GLFW.GLFW_PRESS;

        if (mouseDown && !wasMouseDown) {
            for (int i = modules.size() - 1; i >= 0; i--) {
                if (modules.get(i) instanceof HudWidget widget && widget.isEnabled() && widget.isHovered(mouseX, mouseY)) {
                    draggingWidget = widget;
                    dragOffsetX = (float) (mouseX - widget.getX());
                    dragOffsetY = (float) (mouseY - widget.getY());
                    break;
                }
            }
        } else if (mouseDown && draggingWidget != null) {
            draggingWidget.setPosition((float) mouseX - dragOffsetX, (float) mouseY - dragOffsetY);
        } else if (!mouseDown && draggingWidget != null) {
            draggingWidget = null;
            ConfigManager.save();
        }
        wasMouseDown = mouseDown;
    }

    public static void onMouseScroll(double vertical, MinecraftClient mc) {
        if (!(mc.currentScreen instanceof ChatScreen)) return;
        double mouseX = mc.mouse.getX() * mc.getWindow().getScaledWidth() / Math.max(1, mc.getWindow().getWidth());
        double mouseY = mc.mouse.getY() * mc.getWindow().getScaledHeight() / Math.max(1, mc.getWindow().getHeight());

        for (int i = modules.size() - 1; i >= 0; i--) {
            if (modules.get(i) instanceof HudWidget widget && widget.isEnabled() && widget.isHovered(mouseX, mouseY)) {
                widget.setScale(widget.getScale() + (float) vertical * 0.08f);
                ConfigManager.save();
                break;
            }
        }
    }

    public static void onRenderWorld(WorldRenderContext context) {
        Batch3DRenderer.clear();
        for (Module m : modules) {
            if (m.isEnabled()) m.onRenderWorld(context);
        }
        Batch3DRenderer.flush(context);
    }
}
