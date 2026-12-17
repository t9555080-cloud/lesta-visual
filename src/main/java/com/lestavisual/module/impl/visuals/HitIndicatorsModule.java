package com.lestavisual.module.impl.visuals;

import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.render.UiFont;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.util.*;

public class HitIndicatorsModule extends Module {
    private static class DamagePopup {
        final Vec3d startPos;
        final String text;
        final boolean isCrit;
        final long created;
        final double driftX, driftZ;

        DamagePopup(Vec3d startPos, String text, boolean isCrit) {
            this.startPos = startPos;
            this.text = text;
            this.isCrit = isCrit;
            this.created = System.currentTimeMillis();
            this.driftX = (Math.random() - 0.5) * 0.6;
            this.driftZ = (Math.random() - 0.5) * 0.6;
        }
    }

    private final List<DamagePopup> popups = new ArrayList<>();
    private final Map<Integer, Float> trackedHealth = new HashMap<>();

    public HitIndicatorsModule() {
        super("HitIndicators", "Всплывающий урон и криты над противником", Category.VISUALS, true,
                "Минимал", "Крупный");
    }

    @Override
    public void onAttack(Entity target) {
        if (mc.player == null || !(target instanceof LivingEntity living)) return;
        float prevHp = trackedHealth.getOrDefault(living.getId(), living.getHealth());
        boolean isCrit = mc.player.fallDistance > 0.0f && !mc.player.isOnGround() && !mc.player.isClimbing() && !mc.player.isTouchingWater();
        double estDmg = mc.player.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.ATTACK_DAMAGE);
        if (isCrit) estDmg *= 1.5;

        String label = isCrit ? String.format("CRIT -%.1f", estDmg) : String.format("-%.1f", estDmg);
        Vec3d pos = living.getPos().add(0, living.getHeight() + 0.35, 0);
        popups.add(new DamagePopup(pos, label, isCrit));
        trackedHealth.put(living.getId(), prevHp);
    }

    @Override
    public void onTick() {
        long now = System.currentTimeMillis();
        popups.removeIf(p -> now - p.created > 1200L);
    }

    @Override
    public void onRenderHud(DrawContext context, boolean chatOpen) {
        if (mc.player == null || mc.gameRenderer == null || popups.isEmpty()) return;
        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();
        Vec3d cam = mc.gameRenderer.getCamera().getPos();
        long now = System.currentTimeMillis();
        int accent = ColorEngine.getUiColor();
        boolean big = getCurrentMode().equals("Крупный");

        for (DamagePopup p : popups) {
            float progress = (now - p.created) / 1200f;
            if (progress < 0f || progress > 1f) continue;

            double wx = p.startPos.x + p.driftX * progress - cam.x;
            double wy = p.startPos.y + progress * 0.85 - cam.y;
            double wz = p.startPos.z + p.driftZ * progress - cam.z;

            // Простая проекция относительно взгляда камеры
            float yawRad = (float) Math.toRadians(mc.gameRenderer.getCamera().getYaw());
            float pitchRad = (float) Math.toRadians(mc.gameRenderer.getCamera().getPitch());

            double cosY = Math.cos(yawRad), sinY = Math.sin(yawRad);
            double rx = wx * cosY + wz * sinY;
            double rz = -wx * sinY + wz * cosY;

            double cosP = Math.cos(pitchRad), sinP = Math.sin(pitchRad);
            double ry = wy * cosP - rz * sinP;
            double depth = wy * sinP + rz * cosP;

            if (depth <= 0.15) continue;

            float fovScale = (sh * 0.5f) / (float) Math.tan(Math.toRadians(mc.options.getFov().getValue() * 0.5));
            int sx = (int) (sw * 0.5f - (rx / depth) * fovScale);
            int sy = (int) (sh * 0.5f - (ry / depth) * fovScale);

            if (sx < -40 || sx > sw + 40 || sy < -20 || sy > sh + 20) continue;

            int alpha = (int) ((1f - progress * progress) * 255f);
            int color = p.isCrit ? ColorEngine.withAlpha(0xFF22C55E, alpha) : ColorEngine.withAlpha(accent, alpha);

            if (big || p.isCrit) {
                UiFont.drawCentered(context, mc.textRenderer, p.text, UiFont.BOLD, sx, sy, color);
            } else {
                UiFont.drawCentered(context, mc.textRenderer, p.text, UiFont.SMALL, sx, sy, color);
            }
        }
    }
}
