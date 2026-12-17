package com.lestavisual.theme;

import java.awt.Color;

public class ColorEngine {
    public static int uiColor = 0xFF38BDF8;
    public static int hatColor = 0xFFF1F5F9;
    public static int espColor = 0xFF818CF8;
    public static int worldColor = 0xFF38BDF8;
    public static int karambitColor = 0xFF38BDF8;

    public static float uiHue = 0.55f;
    public static float hatHue = 0.58f;
    public static float espHue = 0.66f;
    public static float worldHue = 0.55f;
    public static float karambitHue = 0.55f;

    public static boolean hatWhiteMode = true;
    public static boolean uiWhiteMode = false;
    public static float glowIntensity = 0.88f;

    // Глубокая матовая палитра Delta / Carbon Glass
    public static final int BG_WINDOW = 0xF5090A0F;
    public static final int BG_RAIL = 0xFA06070B;
    public static final int BG_CARD = 0xFF10121A;
    public static final int BG_CARD_TOP = 0xFF131620;
    public static final int BG_CARD_HOVER = 0xFF161924;
    public static final int BG_PILL = 0xFF191C28;
    public static final int BORDER_SUBTLE = 0xFF222636;
    public static final int TEXT_MAIN = 0xFFF8FAFC;
    public static final int TEXT_SECOND = 0xFFCBD5E1;
    public static final int TEXT_MUTED = 0xFF7D89A0;

    public static int getUiColor() { return uiWhiteMode ? 0xFFE2E8F0 : uiColor; }
    public static int getHatColor() { return hatWhiteMode ? 0xFFF8FAFC : hatColor; }
    public static int getEspColor() { return espColor; }
    public static int getWorldColor() { return worldColor; }
    public static int getKarambitColor() { return karambitColor; }

    public static void setUiHue(float hue) {
        uiHue = clamp01(hue);
        uiWhiteMode = false;
        uiColor = Color.HSBtoRGB(uiHue, 0.74f, 0.98f);
    }

    public static void setHatHue(float hue) {
        hatHue = clamp01(hue);
        hatWhiteMode = false;
        hatColor = Color.HSBtoRGB(hatHue, 0.76f, 0.98f);
    }

    public static void setEspHue(float hue) {
        espHue = clamp01(hue);
        espColor = Color.HSBtoRGB(espHue, 0.78f, 0.98f);
    }

    public static void setWorldHue(float hue) {
        worldHue = clamp01(hue);
        worldColor = Color.HSBtoRGB(worldHue, 0.72f, 0.96f);
    }

    public static void setKarambitHue(float hue) {
        karambitHue = clamp01(hue);
        karambitColor = Color.HSBtoRGB(karambitHue, 0.80f, 0.98f);
    }

    public static void applyStrictPreset(String preset) {
        hatWhiteMode = false;
        uiWhiteMode = false;
        switch (preset) {
            case "Белый" -> {
                uiWhiteMode = true; hatWhiteMode = true;
                uiColor = 0xFFE2E8F0; hatColor = 0xFFF8FAFC;
                espColor = 0xFFCBD5E1; worldColor = 0xFF94A3B8; karambitColor = 0xFFE2E8F0;
            }
            case "Небесный" -> {
                uiHue = 0.55f; hatHue = 0.55f; espHue = 0.55f; worldHue = 0.57f; karambitHue = 0.55f;
                uiColor = 0xFF38BDF8; hatColor = 0xFF38BDF8;
                espColor = 0xFF38BDF8; worldColor = 0xFF0EA5E9; karambitColor = 0xFF38BDF8;
            }
            case "Фиолет" -> {
                uiHue = 0.67f; hatHue = 0.67f; espHue = 0.68f; worldHue = 0.70f; karambitHue = 0.67f;
                uiColor = 0xFF818CF8; hatColor = 0xFFA5B4FC;
                espColor = 0xFF818CF8; worldColor = 0xFF6366F1; karambitColor = 0xFF818CF8;
            }
            case "Алый" -> {
                uiHue = 0.96f; hatHue = 0.96f; espHue = 0.96f; worldHue = 0.97f; karambitHue = 0.96f;
                uiColor = 0xFFF43F5E; hatColor = 0xFFFB7185;
                espColor = 0xFFF43F5E; worldColor = 0xFFE11D48; karambitColor = 0xFFF43F5E;
            }
            case "Изумруд" -> {
                uiHue = 0.43f; hatHue = 0.43f; espHue = 0.43f; worldHue = 0.45f; karambitHue = 0.43f;
                uiColor = 0xFF10B981; hatColor = 0xFF34D399;
                espColor = 0xFF10B981; worldColor = 0xFF059669; karambitColor = 0xFF10B981;
            }
            case "Золото" -> {
                uiHue = 0.11f; hatHue = 0.12f; espHue = 0.11f; worldHue = 0.10f; karambitHue = 0.11f;
                uiColor = 0xFFF59E0B; hatColor = 0xFFFBBF24;
                espColor = 0xFFF59E0B; worldColor = 0xFFD97706; karambitColor = 0xFFF59E0B;
            }
        }
    }

    public static int darken(int color, float factor) {
        int a = (color >> 24) & 0xFF;
        int r = (int) (((color >> 16) & 0xFF) * factor);
        int g = (int) (((color >> 8) & 0xFF) * factor);
        int b = (int) ((color & 0xFF) * factor);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int brighten(int color, float amount) {
        int a = (color >> 24) & 0xFF;
        int r = Math.min(255, (int) (((color >> 16) & 0xFF) + 255 * amount));
        int g = Math.min(255, (int) (((color >> 8) & 0xFF) + 255 * amount));
        int b = Math.min(255, (int) ((color & 0xFF) + 255 * amount));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int withGlowAlpha(int color, int baseAlpha) {
        int scaled = Math.max(12, Math.min(255, (int) (baseAlpha * glowIntensity)));
        return (scaled << 24) | (color & 0x00FFFFFF);
    }

    public static int withAlpha(int color, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (color & 0x00FFFFFF);
    }

    public static int lerpColor(int c1, int c2, float t) {
        t = clamp01(t);
        int a1 = (c1 >> 24) & 0xFF, r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >> 24) & 0xFF, r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
        int a = (int) (a1 + (a2 - a1) * t);
        int r = (int) (r1 + (r2 - r1) * t);
        int g = (int) (g1 + (g2 - g1) * t);
        int b = (int) (b1 + (b2 - b1) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static float clamp01(float v) {
        return Math.max(0f, Math.min(1f, v));
    }
}
