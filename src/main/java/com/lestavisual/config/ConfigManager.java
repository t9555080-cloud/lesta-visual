package com.lestavisual.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.lestavisual.gui.LestaClickGui;
import com.lestavisual.module.HudWidget;
import com.lestavisual.module.Module;
import com.lestavisual.module.ModuleManager;
import com.lestavisual.module.combat.MeleeModule;
import com.lestavisual.module.impl.camera.ViewModelModule;
import com.lestavisual.theme.ColorEngine;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("lestaclient_v7.json");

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

            root.addProperty("handX", ViewModelModule.handX);
            root.addProperty("handY", ViewModelModule.handY);
            root.addProperty("handZ", ViewModelModule.handZ);
            root.addProperty("handScale", ViewModelModule.handScale);

            MeleeModule melee = ModuleManager.getModule(MeleeModule.class);
            if (melee != null) {
                JsonObject mJson = new JsonObject();
                mJson.addProperty("range", melee.getRange());
                mJson.addProperty("cpsCap", melee.getCpsCap());
                mJson.addProperty("rotationSpeed", melee.getRotationSpeed());
                mJson.addProperty("fov", melee.getFov());
                mJson.addProperty("reactionDelayMs", melee.getReactionDelayMs());
                mJson.addProperty("missChance", melee.getMissChance());
                mJson.addProperty("modeIndex", melee.getModeIndex());
                root.add("meleeSettings", mJson);
            }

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

            if (root.has("handX")) ViewModelModule.handX = root.get("handX").getAsFloat();
            if (root.has("handY")) ViewModelModule.handY = root.get("handY").getAsFloat();
            if (root.has("handZ")) ViewModelModule.handZ = root.get("handZ").getAsFloat();
            if (root.has("handScale")) ViewModelModule.handScale = root.get("handScale").getAsFloat();

            MeleeModule melee = ModuleManager.getModule(MeleeModule.class);
            if (melee != null && root.has("meleeSettings")) {
                JsonObject mJson = root.getAsJsonObject("meleeSettings");
                if (mJson.has("range")) melee.setRange(mJson.get("range").getAsFloat());
                if (mJson.has("cpsCap")) melee.setCpsCap(mJson.get("cpsCap").getAsInt());
                if (mJson.has("rotationSpeed")) melee.setRotationSpeed(mJson.get("rotationSpeed").getAsFloat());
                if (mJson.has("fov")) melee.setFov(mJson.get("fov").getAsFloat());
                if (mJson.has("reactionDelayMs")) melee.setReactionDelayMs(mJson.get("reactionDelayMs").getAsInt());
                if (mJson.has("missChance")) melee.setMissChance(mJson.get("missChance").getAsFloat());
                if (mJson.has("modeIndex")) melee.setModeIndex(mJson.get("modeIndex").getAsInt());
            }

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
