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

    private float toggleAnim = 0f;
    private boolean expanded = false;
    private float expandAnim = 0f;

    public Module(String name, String description, Category category, boolean defaultEnabled, String... modes) {
        this.name = name;
        this.description = description;
        this.category = category;
        this.enabled = defaultEnabled;
        this.toggleAnim = defaultEnabled ? 1f : 0f;
        this.modes = List.of(modes);
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public boolean isEnabled() { return enabled; }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        this.toggleAnim = enabled ? 1f : 0f;
    }

    public void toggle() {
        this.enabled = !this.enabled;
        NotificationManager.push(name, enabled ? "Включено" : "Выключено", enabled);
    }

    public float updateToggleAnim() {
        float target = enabled ? 1f : 0f;
        toggleAnim += (target - toggleAnim) * 0.24f;
        if (Math.abs(target - toggleAnim) < 0.01f) toggleAnim = target;
        return toggleAnim;
    }

    public boolean isExpanded() { return expanded; }
    public void toggleExpanded() { this.expanded = !this.expanded; }
    public void setExpanded(boolean expanded) { this.expanded = expanded; }

    public float updateExpandAnim() {
        float target = expanded ? 1f : 0f;
        expandAnim += (target - expandAnim) * 0.24f;
        if (Math.abs(target - expandAnim) < 0.01f) expandAnim = target;
        return expandAnim;
    }

    public boolean hasModes() { return !modes.isEmpty(); }
    public List<String> getModes() { return modes; }
    public String getCurrentMode() { return modes.isEmpty() ? "" : modes.get(modeIndex); }

    public void setMode(String modeName) {
        for (int i = 0; i < modes.size(); i++) {
            if (modes.get(i).equalsIgnoreCase(modeName)) {
                modeIndex = i;
                return;
            }
        }
    }

    public void setModeIndex(int idx) {
        if (idx >= 0 && idx < modes.size()) {
            this.modeIndex = idx;
            NotificationManager.push(name, "Режим: " + getCurrentMode(), true);
        }
    }

    public void cycleMode() {
        if (!modes.isEmpty()) {
            modeIndex = (modeIndex + 1) % modes.size();
            NotificationManager.push(name, "Режим: " + getCurrentMode(), true);
        }
    }

    public void onTick() {}
    public void onAttack(Entity target) {}
    public void onRenderHud(DrawContext context, boolean chatOpen) {}
    public void onRenderWorld(WorldRenderContext context) {}
}
