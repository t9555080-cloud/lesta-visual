package com.lestavisual.module;

import com.lestavisual.module.impl.*;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ModuleManager {
    private static final List<Module> modules = new ArrayList<>();

    public static void init() {
        modules.clear();
        modules.add(new WatermarkModule());
        modules.add(new ArrayListModule());
        modules.add(new TargetHudModule());
        modules.add(new KeystrokesModule());
        modules.add(new ArmorHudModule());
        modules.add(new CoordsHudModule());
    }

    public static List<Module> getModules() {
        return modules;
    }

    public static List<Module> getByCategory(Category category) {
        return modules.stream()
                .filter(m -> m.getCategory() == category)
                .collect(Collectors.toList());
    }

    public static void onTick() {
        for (Module module : modules) {
            if (module.isEnabled()) {
                module.onTick();
            }
        }
    }

    public static void onRenderHud(DrawContext context) {
        for (Module module : modules) {
            if (module.isEnabled()) {
                module.onRenderHud(context);
            }
        }
    }
}
