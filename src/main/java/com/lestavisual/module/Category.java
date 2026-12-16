package com.lestavisual.module;

public enum Category {
    VISUALS("Visuals"),
    WORLD("World"),
    HUD("HUD"),
    CAMERA("Hands & Cam"),
    COLORS("Colors 3D");

    public final String label;

    Category(String label) {
        this.label = label;
    }
}
