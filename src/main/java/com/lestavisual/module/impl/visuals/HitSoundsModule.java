package com.lestavisual.module.impl.visuals;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.Entity;
import net.minecraft.sound.SoundEvents;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

public class HitSoundsModule extends Module {
    private static final Path SOUNDS_DIR = FabricLoader.getInstance().getConfigDir().resolve("lestavisual_sounds");

    public HitSoundsModule() {
        super("HitSounds", "Звуки ударов + свой WAV из config/lestavisual_sounds", Category.VISUALS, true,
                "Crystal", "Bell", "Ghast", "Villager", "Cat", "Custom WAV");
        try {
            Files.createDirectories(SOUNDS_DIR);
        } catch (Exception ignored) {}
    }

    @Override
    public void onAttack(Entity target) {
        if (mc.player == null) return;
        switch (getCurrentMode()) {
            case "Crystal" -> mc.player.playSound(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.2f, 1.35f);
            case "Bell" -> mc.player.playSound(SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), 1.1f, 1.6f);
            case "Ghast" -> mc.player.playSound(SoundEvents.ENTITY_GHAST_HURT, 0.75f, 1.15f);
            case "Villager" -> mc.player.playSound(SoundEvents.ENTITY_VILLAGER_HURT, 1.0f, 1.1f);
            case "Cat" -> mc.player.playSound(SoundEvents.ENTITY_CAT_AMBIENT, 0.9f, 1.25f);
            case "Custom WAV" -> playCustomWavOrFallback();
        }
    }

    private void playCustomWavOrFallback() {
        File dir = SOUNDS_DIR.toFile();
        File target = new File(dir, "hit.wav");
        if (!target.exists() && dir.isDirectory()) {
            File[] wavs = dir.listFiles((d, name) -> name.toLowerCase().endsWith(".wav"));
            if (wavs != null && wavs.length > 0) target = wavs[0];
        }
        if (target.exists()) {
            final File soundFile = target;
            new Thread(() -> {
                try (AudioInputStream ais = AudioSystem.getAudioInputStream(soundFile)) {
                    Clip clip = AudioSystem.getClip();
                    clip.open(ais);
                    clip.start();
                } catch (Throwable ignored) {}
            }, "Lesta-CustomSound").start();
        } else if (mc.player != null) {
            mc.player.playSound(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.0f, 1.2f);
        }
    }
}
