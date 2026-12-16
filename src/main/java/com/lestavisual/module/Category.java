package com.lestavisual.module;

public enum Category {
    COMBAT("Combat", "C"),
    WEAR3D("3D Wear", "3D"),
    VISUALS("Visuals", "V"),
    WORLD("World", "W"),
    HUD("HUD", "H"),
    HANDS("Hands", "A");

    public final String label;
    public final String badge;

    Category(String label, String badge) {
        this.label = label;
        this.badge = badge;
    }
}
