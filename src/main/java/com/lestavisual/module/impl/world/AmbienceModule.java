package com.lestavisual.module.impl.world;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;

public class AmbienceModule extends Module {
    public AmbienceModule() {
        super("Ambience", "Визуальная смена времени суток и атмосферы", Category.WORLD, true, "Night", "Sunset", "Midnight", "Day");
    }

    public long getCustomTimeOfDay() {
        return switch (getCurrentMode()) {
            case "Sunset" -> 12800L;
            case "Midnight" -> 18000L;
            case "Day" -> 6000L;
            default -> 14500L; // Night
        };
    }
}
