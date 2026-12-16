package com.lestavisual.module.impl.visuals;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import net.minecraft.entity.Entity;
import net.minecraft.sound.SoundEvents;

public class HitSoundsModule extends Module {
    public HitSoundsModule() {
        super("HitSounds", "Крутые звуки при ударе по врагу (ПКМ — звук)", Category.VISUALS, true, "Crystal", "Bell", "Ghast Groan", "Villager", "Bubble", "Anvil");
    }

    @Override
    public void onAttack(Entity target) {
        if (mc.player == null) return;
        switch (getCurrentMode()) {
            case "Crystal" -> mc.player.playSound(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.2f, 1.35f);
            case "Bell" -> mc.player.playSound(SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), 1.1f, 1.6f);
            case "Ghast Groan" -> mc.player.playSound(SoundEvents.ENTITY_GHAST_HURT, 0.75f, 1.15f);
            case "Villager" -> mc.player.playSound(SoundEvents.ENTITY_VILLAGER_HURT, 1.0f, 1.1f);
            case "Bubble" -> mc.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.9f, 1.5f);
            case "Anvil" -> mc.player.playSound(SoundEvents.BLOCK_ANVIL_LAND, 0.45f, 1.5f);
        }
    }
}
