package com.lestavisual.theme;

public enum Theme {
    LESTA_NEON("Lesta Neon", 0xFFA855F7, 0xFF38BDF8, 0xEC0D0E16, 0xFF171926, 0xFF23263A),
    CRIMSON_PULSE("Crimson Pulse", 0xFFFF3366, 0xFFFF9933, 0xEC160D11, 0xFF24141B, 0xFF361E29),
    CYBER_MINT("Cyber Mint", 0xFF00F5D4, 0xFF00BBF9, 0xEC0B151A, 0xFF13222A, 0xFF1D3440),
    GOLD_LUXE("Gold Luxe", 0xFFFFD166, 0xFFF4A261, 0xEC16130C, 0xFF241F14, 0xFF38301F),
    EMERALD("Emerald", 0xFF10B981, 0xFF34D399, 0xEC0B1612, 0xFF13261F, 0xFF1D3B30);

    public final String name;
    public final int primary;
    public final int secondary;
    public final int background;
    public final int card;
    public final int cardHover;

    Theme(String name, int primary, int secondary, int background, int card, int cardHover) {
        this.name = name;
        this.primary = primary;
        this.secondary = secondary;
        this.background = background;
        this.card = card;
        this.cardHover = cardHover;
    }
}
