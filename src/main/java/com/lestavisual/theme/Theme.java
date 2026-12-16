package com.lestavisual.theme;

public enum Theme {
    AMETHYST("Amethyst", 0xFFA855F7, 0xFF6366F1),
    CRIMSON("Crimson", 0xFFFF2A5F, 0xFFFF7B54),
    ICE_CYAN("Ice Cyan", 0xFF00F0FF, 0xFF3B82F6),
    EMERALD("Emerald", 0xFF10B981, 0xFF34D399),
    PURE_WHITE("Mono White", 0xFFFFFFFF, 0xFF94A3B8);

    public final String name;
    public final int primary;
    public final int secondary;

    // Pitch-Black палитра для всего интерфейса
    public static final int BG_MAIN = 0xF508080B;
    public static final int BG_CARD = 0xFF101015;
    public static final int BG_CARD_HOVER = 0xFF17171F;
    public static final int BORDER_DIM = 0xFF22222B;

    Theme(String name, int primary, int secondary) {
        this.name = name;
        this.primary = primary;
        this.secondary = secondary;
    }
}
