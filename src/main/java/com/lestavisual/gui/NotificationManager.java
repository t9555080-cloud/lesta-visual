package com.lestavisual.gui;

import com.lestavisual.render.RenderUtil;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class NotificationManager {
    private static class Toast {
        final String title;
        final String message;
        final long created;
        final boolean enabled;

        Toast(String title, String message, boolean enabled) {
            this.title = title;
            this.message = message;
            this.created = System.currentTimeMillis();
            this.enabled = enabled;
        }
    }

    private static final List<Toast> toasts = new ArrayList<>();

    public static void push(String title, String message, boolean enabled) {
        toasts.add(new Toast(title, message, enabled));
        if (toasts.size() > 5) {
            toasts.remove(0);
        }
    }

    public static void render(DrawContext context, MinecraftClient mc) {
        if (toasts.isEmpty()) return;
        int sw = mc.getWindow().getScaledWidth();
        int sh = mc.getWindow().getScaledHeight();
        long now = System.currentTimeMillis();

        int y = sh - 38;
        Iterator<Toast> it = toasts.iterator();
        while (it.hasNext()) {
            Toast t = it.next();
            long age = now - t.created;
            if (age > 2400L) {
                it.remove();
                continue;
            }
            float slide = age < 220L ? (age / 220f) : (age > 2100L ? (2400L - age) / 300f : 1.0f);
            slide = Math.max(0f, Math.min(1f, slide));

            int w = Math.max(mc.textRenderer.getWidth(t.title), mc.textRenderer.getWidth(t.message)) + 24;
            int h = 28;
            int x = (int) (sw - (w + 12) * slide);
            int accent = t.enabled ? ColorEngine.getPrimary() : 0xFF64748B;

            RenderUtil.draw3DGlassPanel(context, x, y, w, h, accent);
            context.fill(x + 2, y + 4, x + 4, y + h - 4, accent);
            context.drawTextWithShadow(mc.textRenderer, t.title, x + 10, y + 5, 0xFFFFFFFF);
            context.drawTextWithShadow(mc.textRenderer, t.message, x + 10, y + 16, 0xFF94A3B8);

            y -= 34;
        }
    }
}
