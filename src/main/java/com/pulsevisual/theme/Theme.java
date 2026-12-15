package com.pulsevisual.theme;

public enum Theme {
    PULSE_VIOLET("Pulse Violet", 0xFF9D4EDD, 0xFF5A189A, 0xE612121A, 0xFF1E1E2E),
    CYBER_CYAN("Cyber Cyan", 0xFF00F5D4, 0xFF00BBF9, 0xE60D151C, 0xFF162430),
    SUNSET("Sunset", 0xFFFF6B6B, 0xFFFFD93D, 0xE61C1214, 0xFF2B1B1E),
    EMERALD("Emerald", 0xFF2EC4B6, 0xFF06D6A0, 0xE60E1A17, 0xFF182C26);

    public final String name;
    public final int primary;
    public final int secondary;
    public final int background;
    public final int card;

    Theme(String name, int primary, int secondary, int background, int card) {
        this.name = name;
        this.primary = primary;
        this.secondary = secondary;
        this.background = background;
        this.card = card;
    }
}
