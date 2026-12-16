package com.lestavisual.module;

public enum Category {
    WORLD("World"),
    VISUALS("Visuals"),
    HUD("HUD"),
    CAMERA("Camera");

    public final String label;

    Category(String label) {
        this.label = label;
    }
}
