package com.lestavisual.module;

public enum Category {
    WEAR3D("3D-модели", "3D-аксессуары и керамбит"),
    VISUALS("Эффекты", "Обводка цели, убийства и звуки"),
    WORLD("Мир", "3D-небо, атмосфера и освещение"),
    HUD("Интерфейс", "Виджеты HUD и кастомный прицел"),
    HANDS("Руки", "Положение рук и настройки камеры"),
    COLORS("Цвета", "Независимая палитра клиента");

    public final String label;
    public final String subtitle;

    Category(String label, String subtitle) {
        this.label = label;
        this.subtitle = subtitle;
    }
}
