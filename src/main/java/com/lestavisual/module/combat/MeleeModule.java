package com.lestavisual.module.combat;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;

import java.util.ArrayDeque;
import java.util.Comparator;
import java.util.Deque;
import java.util.Random;

public class MeleeModule extends Module {

    // ---- настройки (геттеры/сеттеры — под ClickGUI v7.0) ----
    private float range = 3.0f;
    private int cpsCap = 12;
    private float rotationSpeed = 12.0f;
    private float jitterMin = 0.2f;
    private float jitterMax = 0.6f;
    private int reactionDelayMs = 120;
    private float missChance = 0.04f;
    private float fov = 90.0f;
    private int modeIndex = 0; // 0 = Normal, 1 = FunTime, 2 = SpookyTime

    // ---- runtime ----
    private final Random random = new Random();
    private final Deque<Long> attackTimes = new ArrayDeque<>();
    private Entity currentTarget = null;
    private long targetFirstSeenMs = 0L;
    private long lastAttackMs = 0L;
    private int tickCounter = 0;
    private int breathPhase = 0;

    public MeleeModule() {
        super("Melee", "Combat tick handler with 3 bypass modes", Category.COMBAT, false,
                "Normal", "FunTime", "SpookyTime");
    }

    @Override
    public void onTick() {
        if (!isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) return;
        tickCounter++;

        Entity target = findBestTarget(mc);
        if (target == null) {
            currentTarget = null;
            targetFirstSeenMs = 0L;
            return;
        }
        if (target != currentTarget) {
            currentTarget = target;
            targetFirstSeenMs = System.currentTimeMillis();
        }

        // reaction delay
        if (System.currentTimeMillis() - targetFirstSeenMs < reactionDelayMs) return;

        // raycast: eyes -> torso, and eyes -> feet (для bypass-режимов)
        Vec3d eye = mc.player.getEyePos();
        Vec3d torso = new Vec3d(target.getX(), target.getY() + target.getHeight() * 0.65, target.getZ());
        if (isBlocked(mc, eye, torso)) return;
        if (modeIndex == 2 && isBlocked(mc, eye, new Vec3d(target.getX(), target.getY(), target.getZ()))) {
            // SpookyTime: двойная проверка — ноги тоже должны быть видны
            return;
        }

        // rotation
        double dx = torso.x - eye.x;
        double dy = torso.y - eye.y;
        double dz = torso.z - eye.z;
        double dist = Math.sqrt(dx * dx + dz * dz);

        float targetYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0f);
        float targetPitch = (float) -Math.toDegrees(Math.atan2(dy, dist));

        float currentYaw = mc.player.getYaw();
        float currentPitch = mc.player.getPitch();

        float speed = rotationSpeed;
        if (modeIndex == 1) {
            // FunTime: пауза каждый 3-й тик
            if (tickCounter % 3 == 0) speed = 0.0f;
        } else if (modeIndex == 2) {
            // SpookyTime: дыхание — раз в 5 тиков снижаем скорость
            if (breathPhase > 0) {
                speed = 0.0f;
                breathPhase--;
            } else if (tickCounter % 5 == 0) {
                breathPhase = 2;
            }
        }

        if (speed > 0.0f) {
            float jitter = jitterMin + random.nextFloat() * (jitterMax - jitterMin);
            float jitterYaw = (random.nextBoolean() ? 1 : -1) * jitter;
            float jitterPitch = (random.nextBoolean() ? 1 : -1) * jitter * 0.6f;

            float newYaw = stepAngle(currentYaw, targetYaw, speed) + jitterYaw;
            float newPitch = stepAngle(currentPitch, targetPitch, speed) + jitterPitch;

            mc.player.setYaw(newYaw);
            mc.player.setPitch(clampPitch(newPitch));
        }

        // attack
        long now = System.currentTimeMillis();
        long minInterval = switch (modeIndex) {
            case 1 -> 90;   // FunTime: 90–130 мс
            case 2 -> 100;  // SpookyTime: 100–140 мс
            default -> 50;
        };
        if (now - lastAttackMs < minInterval) return;

        // CPS counter
        while (!attackTimes.isEmpty() && now - attackTimes.peekFirst() > 1000L) {
            attackTimes.pollFirst();
        }
        if (attackTimes.size() >= cpsCap) return;

        // miss chance
        if (random.nextFloat() < missChance) {
            lastAttackMs = now;
            return;
        }

        // explicit look packet перед атакой (FunTime и SpookyTime требуют синхронизации)
        if (modeIndex >= 1 && mc.player.networkHandler != null) {
            mc.player.networkHandler.sendPacket(new PlayerMoveC2SPacket.LookAndOnGround(
                    mc.player.getYaw(), mc.player.getPitch(), mc.player.isOnGround(),
                    mc.player.horizontalCollision));
        }

        mc.interactionManager.attackEntity(mc.player, target);
        mc.player.swingHand(Hand.MAIN_HAND);
        attackTimes.addLast(now);
        lastAttackMs = now;
    }

    private Entity findBestTarget(MinecraftClient mc) {
        float halfFov = fov * 0.5f;
        Vec3d look = mc.player.getRotationVec(1.0f).normalize();
        Vec3d eye = mc.player.getEyePos();

       return java.util.stream.StreamSupport.stream(mc.world.getEntities().spliterator(), false)
                .filter(e -> e instanceof LivingEntity)
                .filter(e -> e != mc.player)
                .filter(Entity::isAlive)
                .filter(e -> mc.player.squaredDistanceTo(e) <= range * range)
                .filter(e -> {
                    Vec3d to = new Vec3d(e.getX(), e.getY() + e.getHeight() * 0.65, e.getZ())
                            .subtract(eye).normalize();
                    double dot = look.dotProduct(to);
                    double angle = Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, dot))));
                    return angle <= halfFov;
                })
                .min(Comparator.comparingDouble(e -> mc.player.squaredDistanceTo(e)))
                .orElse(null);
    }

    private boolean isBlocked(MinecraftClient mc, Vec3d from, Vec3d to) {
        HitResult hit = mc.world.raycast(new RaycastContext(
                from, to, RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE, mc.player));
        return hit.getType() != HitResult.Type.MISS;
    }

    private float stepAngle(float current, float target, float maxStep) {
        float delta = wrapDegrees(target - current);
        if (Math.abs(delta) <= maxStep) return target;
        return current + Math.signum(delta) * maxStep;
    }

    private float wrapDegrees(float angle) {
        angle %= 360.0f;
        if (angle >= 180.0f) angle -= 360.0f;
        if (angle < -180.0f) angle += 360.0f;
        return angle;
    }

    private float clampPitch(float pitch) {
        return Math.max(-90.0f, Math.min(90.0f, pitch));
    }

    // ---- геттеры/сеттеры под ClickGUI v7.0 ----
    public float getRange() { return range; }
    public void setRange(float v) { this.range = v; }
    public int getCpsCap() { return cpsCap; }
    public void setCpsCap(int v) { this.cpsCap = v; }
    public float getRotationSpeed() { return rotationSpeed; }
    public void setRotationSpeed(float v) { this.rotationSpeed = v; }
    public float getJitterMin() { return jitterMin; }
    public void setJitterMin(float v) { this.jitterMin = v; }
    public float getJitterMax() { return jitterMax; }
    public void setJitterMax(float v) { this.jitterMax = v; }
    public int getReactionDelayMs() { return reactionDelayMs; }
    public void setReactionDelayMs(int v) { this.reactionDelayMs = v; }
    public float getMissChance() { return missChance; }
    public void setMissChance(float v) { this.missChance = v; }
    public float getFov() { return fov; }
    public void setFov(float v) { this.fov = v; }
    public int getModeIndex() { return modeIndex; }

    @Override
    public void setModeIndex(int v) {
        this.modeIndex = Math.max(0, Math.min(2, v));
        super.setModeIndex(this.modeIndex);
    }
}
