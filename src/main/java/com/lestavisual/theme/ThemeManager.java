package com.lestavisual.theme;

public class ThemeManager {
    private static Theme current = Theme.AMETHYST;

    public static Theme getCurrent() {
        return current;
    }

    public static void setTheme(String name) {
        for (Theme t : Theme.values()) {
            if (t.name.equalsIgnoreCase(name) || t.name().equalsIgnoreCase(name)) {
                current = t;
                return;
            }
        }
    }

    public static void nextTheme() {
        Theme[] values = Theme.values();
        current = values[(current.ordinal() + 1) % values.length];
    }
}
