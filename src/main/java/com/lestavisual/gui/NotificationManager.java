package com.lestavisual.gui;

import com.lestavisual.render.RenderUtil;
import com.lestavisual.render.SmoothFontRenderer;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class NotificationManager {
    private static class Toast {
        final String title, message;
        final long created;
        final boolean enabled;

        Toast(String title, String message, boolean enabled) {
            this.title = title; this.message = message;
            this.created = System.currentTimeMillis();
            this.enabled = enabled;
        }
    }

    private static final List<Toast> toasts = new ArrayList<>();

    public static void push(String title, String message, boolean enabled) {
        toasts.add(new Toast(title, message, enabled));
        if (toasts.size() > 4) toasts.remove(0);
    }

    public static void render(DrawContext context, MinecraftClient mc) {
        if (toasts.isEmpty()) return;
        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();
        long now = System.currentTimeMillis();

        SmoothFontRenderer bold = SmoothFontRenderer.bold();
        SmoothFontRenderer reg = SmoothFontRenderer.regular();

        int y = sh - 40;
        Iterator<Toast> it = toasts.iterator();
        while (it.hasNext()) {
            Toast t = it.next();
            long age = now - t.created;
            if (age > 2100L) {
                it.remove();
                continue;
            }
            float slide = age < 200L ? (age / 200f) : (age > 1800L ? (2100L - age) / 300f : 1.0f);
            slide = Math.max(0f, Math.min(1f, slide));

            int w = (int) Math.max(bold.getWidth(t.title), reg.getWidth(t.message)) + 24;
            int h = 28;
            int x = (int) (sw - (w + 10) * slide);
            int accent = t.enabled ? ColorEngine.getUiColor() : 0xFF475569;

            RenderUtil.drawHudBadge(context, x, y, w, h, accent);
            bold.draw(context, t.title, x + 9, y + 3, ColorEngine.TEXT_MAIN);
            reg.draw(context, t.message, x + 9, y + 14, ColorEngine.TEXT_MUTED);
            y -= 33;
        }
    }
}
