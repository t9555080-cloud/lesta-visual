package com.lestavisual.gui;

import com.lestavisual.render.RenderUtil;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

import java.util.Random;

public class LestaTitleScreen extends Screen {
    public static boolean useVanilla = false;

    private static class Star {
        float x, y, speed, size;
        int alpha;
    }

    private final Star[] stars = new Star[55];
    private final String[] labels = {"Одиночная игра", "Сетевая игра", "Настройки", "Выход"};

    public LestaTitleScreen() {
        super(Text.literal("Lesta Visual"));
        Random r = new Random(1337L);
        for (int i = 0; i < stars.length; i++) {
            stars[i] = new Star();
            stars[i].x = r.nextFloat();
            stars[i].y = r.nextFloat();
            stars[i].speed = 0.00015f + r.nextFloat() * 0.00045f;
            stars[i].size = 1f + r.nextFloat() * 1.5f;
            stars[i].alpha = 45 + r.nextInt(110);
        }
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Глубокий строгий чёрный фон с тонкой сеткой и частицами
        context.fill(0, 0, this.width, this.height, 0xFF060609);

        int accent = ColorEngine.getUiColor();
        // Мягкое свечение в верхней части экрана
        for (int i = 0; i < 90; i++) {
            int a = (int) ((1f - i / 90f) * 26);
            context.fill(0, i, this.width, i + 1, ColorEngine.withAlpha(accent, a));
        }

        // Тонкая декоративная сетка внизу
        int gridColor = 0x10FFFFFF;
        for (int gx = 0; gx < this.width; gx += 44) {
            context.fill(gx, 0, gx + 1, this.height, gridColor);
        }
        for (int gy = 0; gy < this.height; gy += 44) {
            context.fill(0, gy, this.width, gy + 1, gridColor);
        }

        // Плывущие звёзды-частицы
        for (Star s : stars) {
            s.y -= s.speed;
            if (s.y < 0f) s.y = 1f;
            int sx = (int) (s.x * this.width);
            int sy = (int) (s.y * this.height);
            int sz = Math.max(1, Math.round(s.size));
            context.fill(sx, sy, sx + sz, sy + sz, ColorEngine.withAlpha(accent, s.alpha));
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);

        int accent = ColorEngine.getUiColor();
        int cx = this.width / 2;
        int cy = this.height / 2;

        // Крупная стильная надпись клиента LESTA VISUAL
        context.getMatrices().push();
        context.getMatrices().translate(cx, cy - 82, 0);
        context.getMatrices().scale(2.5f, 2.5f, 1.0f);
        String logo = "LESTA VISUAL";
        int lw = this.textRenderer.getWidth(logo);
        context.drawTextWithShadow(this.textRenderer, logo, -lw / 2, 0, 0xFFFFFFFF);
        context.getMatrices().pop();

        // Тонкая линия под логотипом и подпись версии
        int barW = 132;
        context.fill(cx - barW / 2, cy - 52, cx + barW / 2, cy - 51, accent);
        String sub = "CLIENT v5.0  •  FABRIC 1.21.4  •  3D EDITION";
        context.drawTextWithShadow(this.textRenderer, sub, cx - this.textRenderer.getWidth(sub) / 2, cy - 43, ColorEngine.TEXT_MUTED);

        // Центральная тёмная панель с кнопками
        int panelW = 216;
        int panelH = 148;
        int px = cx - panelW / 2;
        int py = cy - 22;
        RenderUtil.drawSleekPanel(context, px, py, panelW, panelH, accent);

        int btnW = panelW - 24;
        int btnH = 26;
        int bx = px + 12;
        int by = py + 14;

        for (String label : labels) {
            boolean hover = isHovered(mouseX, mouseY, bx, by, btnW, btnH);
            int bg = hover ? ColorEngine.BG_CARD_HOVER : ColorEngine.BG_CARD;
            int border = hover ? accent : ColorEngine.BORDER_SUBTLE;

            RenderUtil.drawRoundedRect(context, bx, by, btnW, btnH, bg);
            RenderUtil.drawBorder(context, bx, by, btnW, btnH, border);
            if (hover) {
                context.fill(bx + 1, by + 5, bx + 3, by + btnH - 5, accent);
            }
            int tw = this.textRenderer.getWidth(label);
            context.drawTextWithShadow(this.textRenderer, label, bx + (btnW - tw) / 2, by + 9, hover ? 0xFFFFFFFF : 0xFFCBD5E1);
            by += 31;
        }

        // Кнопка переключения на стандартное меню (в правом нижнем углу)
        String vanText = "Vanilla Menu";
        int vw = this.textRenderer.getWidth(vanText) + 14;
        int vx = this.width - vw - 10;
        int vy = this.height - 26;
        boolean vHov = isHovered(mouseX, mouseY, vx, vy, vw, 18);
        RenderUtil.drawRoundedRect(context, vx, vy, vw, 18, vHov ? ColorEngine.BG_CARD_HOVER : ColorEngine.BG_CARD);
        RenderUtil.drawBorder(context, vx, vy, vw, 18, vHov ? accent : ColorEngine.BORDER_SUBTLE);
        context.drawTextWithShadow(this.textRenderer, vanText, vx + 7, vy + 5, ColorEngine.TEXT_MUTED);

        // Инфо в левом нижнем углу
        context.drawTextWithShadow(this.textRenderer, "Lesta Visual 5.0.0  •  Right Shift — меню в игре", 10, this.height - 16, 0xFF475569);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || this.client == null) return super.mouseClicked(mouseX, mouseY, button);

        int cx = this.width / 2;
        int cy = this.height / 2;
        int panelW = 216;
        int px = cx - panelW / 2;
        int py = cy - 22;
        int btnW = panelW - 24;
        int btnH = 26;
        int bx = px + 12;
        int by = py + 14;

        for (int i = 0; i < labels.length; i++) {
            if (isHovered(mouseX, mouseY, bx, by, btnW, btnH)) {
                switch (i) {
                    case 0 -> this.client.setScreen(new SelectWorldScreen(this));
                    case 1 -> this.client.setScreen(new MultiplayerScreen(this));
                    case 2 -> this.client.setScreen(new OptionsScreen(this, this.client.options));
                    case 3 -> this.client.scheduleStop();
                }
                return true;
            }
            by += 31;
        }

        String vanText = "Vanilla Menu";
        int vw = this.textRenderer.getWidth(vanText) + 14;
        int vx = this.width - vw - 10;
        int vy = this.height - 26;
        if (isHovered(mouseX, mouseY, vx, vy, vw, 18)) {
            useVanilla = true;
            this.client.setScreen(new TitleScreen());
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean isHovered(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
