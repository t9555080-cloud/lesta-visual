package com.lestavisual.module.impl.world;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;

public class AmbienceModule extends Module {
    public AmbienceModule() {
        super("Ambience", "Визуальная смена времени суток", Category.WORLD, true,
                "Ночь", "Закат", "Полночь", "День");
    }

    public long getCustomTimeOfDay() {
        return switch (getCurrentMode()) {
            case "Закат" -> 12800L;
            case "Полночь" -> 18000L;
            case "День" -> 6000L;
            default -> 14500L;
        };
    }
}
