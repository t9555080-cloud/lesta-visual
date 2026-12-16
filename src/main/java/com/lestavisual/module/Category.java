package com.lestavisual.module;

public enum Category {
    WEAR3D("3D Wear", "3D Аксессуары и Керамбит"),
    VISUALS("Visuals", "Эффекты, TargetESP и Звуки"),
    WORLD("World", "3D Небо, Атмосфера и Свет"),
    HUD("HUD", "Виджеты и Кастомный Прицел"),
    HANDS("Hands", "Положение рук и Камера"),
    COLORS("Colors", "Палитра цветов клиента");

    public final String label;
    public final String subtitle;

    Category(String label, String subtitle) {
        this.label = label;
        this.subtitle = subtitle;
    }
}
