package com.lestavisual.module;

public enum Category {
    VISUALS("Visuals"),
    WEAR3D("3D Models"),
    WORLD("World"),
    HUD("HUD"),
    HANDS("Hands"),
    COLORS("Colors");

    public final String label;

    Category(String label) {
        this.label = label;
    }
}
