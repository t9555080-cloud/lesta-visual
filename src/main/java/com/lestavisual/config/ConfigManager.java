package com.lestavisual.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.lestavisual.gui.LestaClickGui;
import com.lestavisual.module.HudWidget;
import com.lestavisual.module.Module;
import com.lestavisual.module.ModuleManager;
import com.lestavisual.theme.ThemeManager;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("lestavisual.json");

    public static void save() {
        try {
            JsonObject root = new JsonObject();
            root.addProperty("theme", ThemeManager.getCurrent().name());
            root.addProperty("guiScale", LestaClickGui.guiScale);

            JsonObject modsJson = new JsonObject();
            for (Module m : ModuleManager.getModules()) {
                JsonObject mObj = new JsonObject();
                mObj.addProperty("enabled", m.isEnabled());
                if (m.hasModes()) {
                    mObj.addProperty("mode", m.getCurrentMode());
                }
                if (m instanceof HudWidget w) {
                    mObj.addProperty("x", w.getX());
                    mObj.addProperty("y", w.getY());
                    mObj.addProperty("scale", w.getScale());
                }
                modsJson.add(m.getName(), mObj);
            }
            root.add("modules", modsJson);
            Files.writeString(CONFIG_PATH, GSON.toJson(root));
        } catch (Exception ignored) {
        }
    }

    public static void load() {
        try {
            if (!Files.exists(CONFIG_PATH)) return;
            JsonObject root = GSON.fromJson(Files.readString(CONFIG_PATH), JsonObject.class);
            if (root == null) return;

            if (root.has("theme")) {
                ThemeManager.setTheme(root.get("theme").getAsString());
            }
            if (root.has("guiScale")) {
                LestaClickGui.guiScale = root.get("guiScale").getAsFloat();
            }
            if (root.has("modules")) {
                JsonObject modsJson = root.getAsJsonObject("modules");
                for (Module m : ModuleManager.getModules()) {
                    if (modsJson.has(m.getName())) {
                        JsonObject mObj = modsJson.getAsJsonObject(m.getName());
                        if (mObj.has("enabled")) {
                            m.setEnabled(mObj.get("enabled").getAsBoolean());
                        }
                        if (mObj.has("mode") && m.hasModes()) {
                            m.setMode(mObj.get("mode").getAsString());
                        }
                        if (m instanceof HudWidget w) {
                            if (mObj.has("x") && mObj.has("y")) {
                                w.setPosition(mObj.get("x").getAsFloat(), mObj.get("y").getAsFloat());
                            }
                            if (mObj.has("scale")) {
                                w.setScale(mObj.get("scale").getAsFloat());
                            }
                        }
                    }
                }
            }
        } catch (Exception ignored) {
        }
    }
}
