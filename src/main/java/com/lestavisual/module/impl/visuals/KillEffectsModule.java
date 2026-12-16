package com.lestavisual.module.impl.visuals;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.render.Batch3DRenderer;
import com.lestavisual.theme.ColorEngine;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

import java.util.*;

public class KillEffectsModule extends Module {
    private static class Shard {
        Vec3d pos, vel;
        double size, rot;
        Shard(Vec3d pos, Vec3d vel, double size) {
            this.pos = pos; this.vel = vel; this.size = size;
            this.rot = Math.random() * 6.28;
        }
    }

    private static class ActiveEffect {
        final Vec3d pos;
        final double width, height;
        final long created;
        final String mode;
        final List<Shard> shards = new ArrayList<>();
        boolean shattered = false;

        ActiveEffect(Vec3d pos, double width, double height, String mode) {
            this.pos = pos; this.width = width; this.height = height;
            this.created = System.currentTimeMillis();
            this.mode = mode;
        }
    }

    private final Map<Integer, LivingEntity> trackedTargets = new HashMap<>();
    private final List<ActiveEffect> effects = new ArrayList<>();
    private final Random random = new Random();

    public KillEffectsModule() {
        super("KillEffects", "3D-эффекты при убийстве: заморозка и разрушение и др.", Category.VISUALS, true, "Freeze Shatter", "Crystal Burst", "Neon Beam", "Lightning");
    }

    @Override
    public void onAttack(Entity target) {
        if (target instanceof LivingEntity living) {
            trackedTargets.put(living.getId(), living);
        }
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.world == null) return;

        Iterator<Map.Entry<Integer, LivingEntity>> it = trackedTargets.entrySet().iterator();
        while (it.hasNext()) {
            LivingEntity entity = it.next().getValue();
            if (entity.isDead() || entity.getHealth() <= 0 || entity.isRemoved()) {
                spawnEffect(entity);
                it.remove();
            } else if (mc.player.distanceTo(entity) > 40) {
                it.remove();
            }
        }

        long now = System.currentTimeMillis();
        Iterator<ActiveEffect> effIt = effects.iterator();
        while (effIt.hasNext()) {
            ActiveEffect ef = effIt.next();
            long age = now - ef.created;
            if (age > 1700L) {
                effIt.remove();
                continue;
            }
            if (ef.mode.equals("Freeze Shatter") && age >= 550L && !ef.shattered) {
                ef.shattered = true;
                mc.player.playSound(SoundEvents.BLOCK_GLASS_BREAK, 0.9f, 1.15f);
                spawnShards(ef, 22);
            } else if (ef.mode.equals("Crystal Burst") && !ef.shattered) {
                ef.shattered = true;
                mc.player.playSound(SoundEvents.BLOCK_AMETHYST_CLUSTER_BREAK, 1.0f, 1.0f);
                spawnShards(ef, 18);
            }

            for (Shard s : ef.shards) {
                s.pos = s.pos.add(s.vel);
                s.vel = s.vel.multiply(0.95).add(0, -0.015, 0);
                s.rot += 0.18;
            }
        }
    }

    private void spawnEffect(LivingEntity entity) {
        String mode = getCurrentMode();
        ActiveEffect ef = new ActiveEffect(entity.getPos(), entity.getWidth() * 0.65, entity.getHeight(), mode);
        effects.add(ef);
        if (mc.player != null) {
            if (mode.equals("Freeze Shatter")) {
                mc.player.playSound(SoundEvents.BLOCK_GLASS_PLACE, 0.8f, 1.4f);
            } else if (mode.equals("Lightning")) {
                mc.player.playSound(SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER, 0.45f, 1.3f);
            } else if (mode.equals("Neon Beam")) {
                mc.player.playSound(SoundEvents.BLOCK_BEACON_ACTIVATE, 0.7f, 1.3f);
            }
        }
    }

    private void spawnShards(ActiveEffect ef, int count) {
        Vec3d center = ef.pos.add(0, ef.height * 0.5, 0);
        for (int i = 0; i < count; i++) {
            Vec3d vel = new Vec3d(
                    (random.nextDouble() - 0.5) * 0.34,
                    random.nextDouble() * 0.24 + 0.06,
                    (random.nextDouble() - 0.5) * 0.34
            );
            ef.shards.add(new Shard(center, vel, 0.08 + random.nextDouble() * 0.1));
        }
    }

    @Override
    public void onRenderWorld(WorldRenderContext context) {
        long now = System.currentTimeMillis();
        int pCol = ColorEngine.getPrimary();
        int sCol = ColorEngine.getSecondary();

        for (ActiveEffect ef : effects) {
            long age = now - ef.created;
            float progress = age / 1700f;

            if (ef.mode.equals("Freeze Shatter")) {
                if (!ef.shattered) {
                    // Фаза заморозки: ледяной 3D-блок вокруг цели
                    float grow = Math.min(1f, age / 250f);
                    int iceFill = ColorEngine.withAlpha(0xFF7DD3FC, (int) (135 * grow));
                    int iceEdge = ColorEngine.withAlpha(0xFFE0F2FE, 240);
                    double r = ef.width + 0.15;
                    Batch3DRenderer.addBoxFilled(
                            ef.pos.x - r, ef.pos.y, ef.pos.z - r,
                            ef.pos.x + r, ef.pos.y + ef.height * grow + 0.15, ef.pos.z + r,
                            iceFill, iceEdge);
                } else {
                    // Фаза разрушения: разлетающиеся 3D-осколки льда
                    float fade = 1f - Math.min(1f, (age - 550f) / 1150f);
                    int fill = ColorEngine.withAlpha(0xFF38BDF8, (int) (190 * fade));
                    int edge = ColorEngine.withAlpha(0xFFFFFFFF, (int) (230 * fade));
                    for (Shard s : ef.shards) {
                        Batch3DRenderer.addOctahedron(s.pos, s.size, s.size * 1.4, s.rot, fill, edge);
                    }
                }
            } else if (ef.mode.equals("Crystal Burst")) {
                float fade = 1f - progress;
                for (int i = 0; i < ef.shards.size(); i++) {
                    Shard s = ef.shards.get(i);
                    int col = (i % 2 == 0) ? pCol : sCol;
                    Batch3DRenderer.addOctahedron(s.pos, s.size, s.size * 1.6, s.rot,
                            ColorEngine.withGlowAlpha(col, (int) (185 * fade)),
                            ColorEngine.withAlpha(0xFFFFFFFF, (int) (220 * fade)));
                }
            } else if (ef.mode.equals("Neon Beam")) {
                float fade = 1f - progress;
                double radius = 0.45 * fade + 0.1;
                int fill = ColorEngine.withGlowAlpha(pCol, (int) (110 * fade));
                int edge = ColorEngine.withGlowAlpha(sCol, (int) (220 * fade));
                Batch3DRenderer.addBoxFilled(
                        ef.pos.x - radius, ef.pos.y, ef.pos.z - radius,
                        ef.pos.x + radius, ef.pos.y + 32.0, ef.pos.z + radius,
                        fill, edge);
                Batch3DRenderer.addCircle(ef.pos.add(0, 0.1, 0), 0.5 + progress * 3.2, 28, edge, 0, 0);
            } else {
                // Lightning
                float fade = 1f - progress;
                int col = ColorEngine.withGlowAlpha(pCol, (int) (255 * fade));
                Vec3d cur = ef.pos;
                for (int i = 0; i < 10; i++) {
                    Vec3d next = cur.add(Math.sin(i * 3.1 + ef.created) * 0.6, 2.2, Math.cos(i * 2.7 + ef.created) * 0.6);
                    Batch3DRenderer.addLine(cur, next, col);
                    Batch3DRenderer.addLine(cur.add(0.06, 0, 0), next.add(0.06, 0, 0), ColorEngine.withAlpha(0xFFFFFFFF, (int) (220 * fade)));
                    cur = next;
                }
            }
        }
    }
}
