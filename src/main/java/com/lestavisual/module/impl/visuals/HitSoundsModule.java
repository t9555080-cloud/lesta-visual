package com.lestavisual.module.impl.visuals;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import javazoom.jl.player.Player;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.Entity;
import net.minecraft.sound.SoundEvents;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class HitSoundsModule extends Module {
    private static final Path SOUNDS_DIR = FabricLoader.getInstance().getConfigDir().resolve("lestavisual_sounds");

    public HitSoundsModule() {
        super("HitSounds", "Звук при ударе (встроенный стон / Crystal / Bell / свой MP3)", Category.VISUALS, true,
                "Anime Moan", "Crystal", "Bell", "Ghast", "Villager", "Custom File");
        try {
            Files.createDirectories(SOUNDS_DIR);
        } catch (Exception ignored) {}
    }

    @Override
    public void onAttack(Entity target) {
        if (mc.player == null) return;
        switch (getCurrentMode()) {
            case "Anime Moan" -> playEmbeddedMp3("/assets/lestavisual/sounds/hit_moan.mp3");
            case "Crystal" -> mc.player.playSound(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.2f, 1.35f);
            case "Bell" -> mc.player.playSound(SoundEvents.BLOCK_NOTE_BLOCK_BELL.value(), 1.1f, 1.6f);
            case "Ghast" -> mc.player.playSound(SoundEvents.ENTITY_GHAST_HURT, 0.75f, 1.15f);
            case "Villager" -> mc.player.playSound(SoundEvents.ENTITY_VILLAGER_HURT, 1.0f, 1.1f);
            case "Custom File" -> playCustomFileOrFallback();
        }
    }

    private void playEmbeddedMp3(String resourcePath) {
        new Thread(() -> {
            try (InputStream is = HitSoundsModule.class.getResourceAsStream(resourcePath)) {
                if (is != null) {
                    Player player = new Player(new BufferedInputStream(is));
                    player.play();
                }
            } catch (Throwable ignored) {}
        }, "Lesta-HitMoan").start();
    }

    private void playCustomFileOrFallback() {
        File dir = SOUNDS_DIR.toFile();
        File target = null;
        if (dir.isDirectory()) {
            File[] audioFiles = dir.listFiles((d, name) -> {
                String low = name.toLowerCase();
                return low.endsWith(".mp3") || low.endsWith(".wav");
            });
            if (audioFiles != null && audioFiles.length > 0) target = audioFiles[0];
        }
        if (target != null && target.exists()) {
            final File soundFile = target;
            new Thread(() -> {
                try {
                    if (soundFile.getName().toLowerCase().endsWith(".mp3")) {
                        try (InputStream is = new BufferedInputStream(new FileInputStream(soundFile))) {
                            Player player = new Player(is);
                            player.play();
                        }
                    } else {
                        try (AudioInputStream ais = AudioSystem.getAudioInputStream(soundFile)) {
                            Clip clip = AudioSystem.getClip();
                            clip.open(ais);
                            clip.start();
                        }
                    }
                } catch (Throwable ignored) {}
            }, "Lesta-CustomHitSound").start();
        } else {
            playEmbeddedMp3("/assets/lestavisual/sounds/hit_moan.mp3");
        }
    }
}
