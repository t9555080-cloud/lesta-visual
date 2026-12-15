package com.lestavisual.module;

public enum Category {
    HUD("HUD"),
    VISUALS("Visuals"),
    MISC("Misc");

    public final String label;

    Category(String label) {
        this.label = label;
    }
}
