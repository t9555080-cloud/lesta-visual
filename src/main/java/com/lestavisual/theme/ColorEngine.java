package com.lestavisual.theme;

import java.awt.Color;

public class ColorEngine {
    public static float primaryHue = 0.76f;    // Фиолетовый неон
    public static float secondaryHue = 0.56f;  // Голубой неон
    public static float glowIntensity = 0.85f; // Яркость свечения (0.2 - 1.0)
    public static boolean chromaMode = false;  // RGB перелив

    public static final int BG_MAIN = 0xF208080D;
    public static final int BG_SURFACE = 0xFF101018;
    public static final int BG_CARD = 0xFF14141E;
    public static final int BG_CARD_HOVER = 0xFF1C1C2A;
    public static final int BORDER_DIM = 0xFF252535;

    public static int getPrimary() {
        if (chromaMode) {
            float h = (System.currentTimeMillis() % 4000L) / 4000f;
            return Color.HSBtoRGB(h, 0.82f, 1.0f);
        }
        return Color.HSBtoRGB(primaryHue, 0.82f, 1.0f);
    }

    public static int getSecondary() {
        if (chromaMode) {
            float h = ((System.currentTimeMillis() + 1200L) % 4000L) / 4000f;
            return Color.HSBtoRGB(h, 0.82f, 1.0f);
        }
        return Color.HSBtoRGB(secondaryHue, 0.82f, 1.0f);
    }

    public static int getAccent(long offsetMs) {
        double wave = (Math.sin((System.currentTimeMillis() + offsetMs) / 600.0) + 1.0) / 2.0;
        return lerpColor(getPrimary(), getSecondary(), (float) wave);
    }

    public static int withGlowAlpha(int color, int baseAlpha) {
        int scaled = Math.max(15, Math.min(255, (int) (baseAlpha * glowIntensity)));
        return (scaled << 24) | (color & 0x00FFFFFF);
    }

    public static int withAlpha(int color, int alpha) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (color & 0x00FFFFFF);
    }

    public static int lerpColor(int c1, int c2, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int a1 = (c1 >> 24) & 0xFF, r1 = (c1 >> 16) & 0xFF, g1 = (c1 >> 8) & 0xFF, b1 = c1 & 0xFF;
        int a2 = (c2 >> 24) & 0xFF, r2 = (c2 >> 16) & 0xFF, g2 = (c2 >> 8) & 0xFF, b2 = c2 & 0xFF;
        int a = (int) (a1 + (a2 - a1) * t);
        int r = (int) (r1 + (r2 - r1) * t);
        int g = (int) (g1 + (g2 - g1) * t);
        int b = (int) (b1 + (b2 - b1) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static void applyPreset(String preset) {
        chromaMode = false;
        switch (preset) {
            case "Amethyst" -> { primaryHue = 0.76f; secondaryHue = 0.56f; }
            case "Crimson" -> { primaryHue = 0.96f; secondaryHue = 0.05f; }
            case "Cyber Mint" -> { primaryHue = 0.46f; secondaryHue = 0.58f; }
            case "Gold Luxe" -> { primaryHue = 0.12f; secondaryHue = 0.06f; }
            case "Chroma RGB" -> { chromaMode = true; }
        }
    }
}
