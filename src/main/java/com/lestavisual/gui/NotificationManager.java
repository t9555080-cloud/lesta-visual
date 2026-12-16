package com.lestavisual.gui;

import com.lestavisual.render.RenderUtil;
import com.lestavisual.render.UiFont;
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

            int tw = Math.max(UiFont.width(mc.textRenderer, t.title, UiFont.BOLD),
                    UiFont.width(mc.textRenderer, t.message, UiFont.SMALL));
            int w = tw + 24;
            int h = 28;
            int x = (int) (sw - (w + 10) * slide);
            int accent = t.enabled ? ColorEngine.getUiColor() : 0xFF475569;

            RenderUtil.drawHudBadge(context, x, y, w, h, accent);
            UiFont.drawBold(context, mc.textRenderer, t.title, x + 10, y + 4, ColorEngine.TEXT_MAIN);
            UiFont.drawSmall(context, mc.textRenderer, t.message, x + 10, y + 15, ColorEngine.TEXT_MUTED);
            y -= 33;
        }
    }
}
