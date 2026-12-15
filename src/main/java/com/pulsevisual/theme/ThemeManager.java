package com.pulsevisual.theme;

public class ThemeManager {
    private static Theme current = Theme.PULSE_VIOLET;

    public static Theme getCurrent() {
        return current;
    }

    public static void nextTheme() {
        Theme[] values = Theme.values();
        current = values[(current.ordinal() + 1) % values.length];
    }
}
