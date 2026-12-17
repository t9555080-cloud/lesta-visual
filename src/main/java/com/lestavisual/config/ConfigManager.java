package com.lestavisual.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.lestavisual.gui.LestaClickGui;
import com.lestavisual.module.HudWidget;
import com.lestavisual.module.Module;
import com.lestavisual.module.ModuleManager;
import com.lestavisual.module.impl.camera.ViewModelModule;
import com.lestavisual.module.impl.visuals.RangeCircleModule;
import com.lestavisual.module.impl.wear3d.KarambitModule;
import com.lestavisual.theme.ColorEngine;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("lestavisual_v8_1.json");

    public static void save() {
        try {
            JsonObject root = new JsonObject();
            root.addProperty("uiColor", ColorEngine.uiColor);
            root.addProperty("hatColor", ColorEngine.hatColor);
            root.addProperty("espColor", ColorEngine.espColor);
            root.addProperty("worldColor", ColorEngine.worldColor);
            root.addProperty("karambitColor", ColorEngine.karambitColor);
            root.addProperty("uiHue", ColorEngine.uiHue);
            root.addProperty("hatHue", ColorEngine.hatHue);
            root.addProperty("espHue", ColorEngine.espHue);
            root.addProperty("worldHue", ColorEngine.worldHue);
            root.addProperty("karambitHue", ColorEngine.karambitHue);
            root.addProperty("hatWhiteMode", ColorEngine.hatWhiteMode);
            root.addProperty("uiWhiteMode", ColorEngine.uiWhiteMode);
            root.addProperty("glowIntensity", ColorEngine.glowIntensity);
            root.addProperty("guiScale", LestaClickGui.guiScale);
            root.addProperty("karambitScale", KarambitModule.karambitScale);
            root.addProperty("slashTrail", KarambitModule.slashTrail);
            root.addProperty("attackRange", RangeCircleModule.attackRange);

            root.addProperty("handX", ViewModelModule.handX);
            root.addProperty("handY", ViewModelModule.handY);
            root.addProperty("handZ", ViewModelModule.handZ);
            root.addProperty("handScale", ViewModelModule.handScale);

            JsonObject modsJson = new JsonObject();
            for (Module m : ModuleManager.getModules()) {
                JsonObject mObj = new JsonObject();
                mObj.addProperty("enabled", m.isEnabled());
                if (m.hasModes()) mObj.addProperty("mode", m.getCurrentMode());
                if (m instanceof HudWidget w) {
                    mObj.addProperty("x", w.getX());
                    mObj.addProperty("y", w.getY());
                    mObj.addProperty("scale", w.getScale());
                }
                modsJson.add(m.getName(), mObj);
            }
            root.add("modules", modsJson);
            Files.writeString(CONFIG_PATH, GSON.toJson(root));
        } catch (Exception ignored) {}
    }

    public static void load() {
        try {
            if (!Files.exists(CONFIG_PATH)) return;
            JsonObject root = GSON.fromJson(Files.readString(CONFIG_PATH), JsonObject.class);
            if (root == null) return;

            if (root.has("uiColor")) ColorEngine.uiColor = root.get("uiColor").getAsInt();
            if (root.has("hatColor")) ColorEngine.hatColor = root.get("hatColor").getAsInt();
            if (root.has("espColor")) ColorEngine.espColor = root.get("espColor").getAsInt();
            if (root.has("worldColor")) ColorEngine.worldColor = root.get("worldColor").getAsInt();
            if (root.has("karambitColor")) ColorEngine.karambitColor = root.get("karambitColor").getAsInt();
            if (root.has("uiHue")) ColorEngine.uiHue = root.get("uiHue").getAsFloat();
            if (root.has("hatHue")) ColorEngine.hatHue = root.get("hatHue").getAsFloat();
            if (root.has("espHue")) ColorEngine.espHue = root.get("espHue").getAsFloat();
            if (root.has("worldHue")) ColorEngine.worldHue = root.get("worldHue").getAsFloat();
            if (root.has("karambitHue")) ColorEngine.karambitHue = root.get("karambitHue").getAsFloat();
            if (root.has("hatWhiteMode")) ColorEngine.hatWhiteMode = root.get("hatWhiteMode").getAsBoolean();
            if (root.has("uiWhiteMode")) ColorEngine.uiWhiteMode = root.get("uiWhiteMode").getAsBoolean();
            if (root.has("glowIntensity")) ColorEngine.glowIntensity = root.get("glowIntensity").getAsFloat();
            if (root.has("guiScale")) LestaClickGui.guiScale = root.get("guiScale").getAsFloat();
            if (root.has("karambitScale")) KarambitModule.karambitScale = root.get("karambitScale").getAsFloat();
            if (root.has("slashTrail")) KarambitModule.slashTrail = root.get("slashTrail").getAsBoolean();
            if (root.has("attackRange")) RangeCircleModule.attackRange = root.get("attackRange").getAsFloat();

            if (root.has("handX")) ViewModelModule.handX = root.get("handX").getAsFloat();
            if (root.has("handY")) ViewModelModule.handY = root.get("handY").getAsFloat();
            if (root.has("handZ")) ViewModelModule.handZ = root.get("handZ").getAsFloat();
            if (root.has("handScale")) ViewModelModule.handScale = root.get("handScale").getAsFloat();

            if (root.has("modules")) {
                JsonObject modsJson = root.getAsJsonObject("modules");
                for (Module m : ModuleManager.getModules()) {
                    if (modsJson.has(m.getName())) {
                        JsonObject mObj = modsJson.getAsJsonObject(m.getName());
                        if (mObj.has("enabled")) m.setEnabled(mObj.get("enabled").getAsBoolean());
                        if (mObj.has("mode") && m.hasModes()) m.setMode(mObj.get("mode").getAsString());
                        if (m instanceof HudWidget w) {
                            if (mObj.has("x") && mObj.has("y")) w.setPosition(mObj.get("x").getAsFloat(), mObj.get("y").getAsFloat());
                            if (mObj.has("scale")) w.setScale(mObj.get("scale").getAsFloat());
                        }
                    }
                }
            }
        } catch (Exception ignored) {}
    }
}
