package com.lestavisual.module;

import com.lestavisual.gui.NotificationManager;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;

import java.util.List;

public abstract class Module {
    protected final MinecraftClient mc = MinecraftClient.getInstance();
    private final String name;
    private final String description;
    private final Category category;
    private boolean enabled;
    private final List<String> modes;
    private int modeIndex = 0;
    private boolean expanded = false;

    public Module(String name, String description, Category category, boolean defaultEnabled, String... modes) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.enabled = defaultEnabled;
        this.modes = List.of(modes);
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public boolean isEnabled() { return enabled; }
    public boolean isExpanded() { return expanded; }
    public void toggleExpanded() { this.expanded = !this.expanded; }

    public void setEnabled(boolean enabled) { this.enabled = enabled; }

    public void toggle() {
        this.enabled = !this.enabled;
        NotificationManager.push(name, enabled ? "Enabled" : "Disabled", enabled);
    }

    public boolean hasModes() { return !modes.isEmpty(); }
    public List<String> getModes() { return modes; }
    public String getCurrentMode() { return modes.isEmpty() ? "" : modes.get(modeIndex); }

    public void setMode(String modeName) {
        for (int i = 0; i < modes.size(); i++) {
            if (modes.get(i).equalsIgnoreCase(modeName)) {
                setModeIndex(i);
                return;
            }
        }
    }

    public void setModeIndex(int idx) {
        if (idx >= 0 && idx < modes.size()) {
            this.modeIndex = idx;
            NotificationManager.push(name, "Mode: " + getCurrentMode(), true);
        }
    }

    public void cycleMode() {
        if (!modes.isEmpty()) {
            setModeIndex((modeIndex + 1) % modes.size());
        }
    }

    public void onTick() {}
    public void onAttack(Entity target) {}
    public void onRenderHud(DrawContext context, boolean chatOpen) {}
    public void onRenderWorld(WorldRenderContext context) {}
}
