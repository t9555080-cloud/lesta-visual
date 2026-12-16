package com.lestavisual.gui;

import com.lestavisual.render.RenderUtil;
import com.lestavisual.render.UiFont;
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

    private final Star[] stars = new Star[60];
    private final String[] labels = {"Одиночная игра", "Сетевая игра", "Настройки", "Выход из игры"};

    public LestaTitleScreen() {
        super(Text.literal("Lesta Visual"));
        Random r = new Random(1337L);
        for (int i = 0; i < stars.length; i++) {
            stars[i] = new Star();
            stars[i].x = r.nextFloat();
            stars[i].y = r.nextFloat();
            stars[i].speed = 0.00014f + r.nextFloat() * 0.00040f;
            stars[i].size = 1f + r.nextFloat() * 1.4f;
            stars[i].alpha = 40 + r.nextInt(110);
        }
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xFF05060A);

        int accent = ColorEngine.getUiColor();
        for (int i = 0; i < 100; i++) {
            int a = (int) ((1f - i / 100f) * 22);
            context.fill(0, i, this.width, i + 1, ColorEngine.withAlpha(accent, a));
        }

        int gridColor = 0x0BFFFFFF;
        for (int gx = 0; gx < this.width; gx += 48) {
            context.fill(gx, 0, gx + 1, this.height, gridColor);
        }
        for (int gy = 0; gy < this.height; gy += 48) {
            context.fill(0, gy, this.width, gy + 1, gridColor);
        }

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

        // Чёткий векторный логотип клиента (без пикселей)
        UiFont.drawCentered(context, this.textRenderer, "LESTA VISUAL", UiFont.TITLE, cx, cy - 88, 0xFFFFFFFF);
        int barW = 120;
        context.fill(cx - barW / 2, cy - 58, cx + barW / 2, cy - 57, accent);
        UiFont.drawCentered(context, this.textRenderer, "Версия 7.0  •  Fabric 1.21.4  •  3D Edition", UiFont.SMALL, cx, cy - 49, ColorEngine.TEXT_MUTED);

        int panelW = 232;
        int panelH = 158;
        int px = cx - panelW / 2;
        int py = cy - 26;
        RenderUtil.drawDeltaWindow(context, px, py, panelW, panelH, accent);

        int btnW = panelW - 24;
        int btnH = 28;
        int bx = px + 12;
        int by = py + 15;

        for (String label : labels) {
            boolean hover = isHovered(mouseX, mouseY, bx, by, btnW, btnH);
            int bg = hover ? ColorEngine.BG_CARD_HOVER : ColorEngine.BG_CARD;
            int border = hover ? accent : ColorEngine.BORDER_SUBTLE;

            RenderUtil.drawSmoothRect(context, bx, by, btnW, btnH, 7, bg);
            RenderUtil.drawSmoothBorder(context, bx, by, btnW, btnH, 7, border);
            if (hover) {
                RenderUtil.drawSmoothRect(context, bx + 3, by + 7, 2, btnH - 14, 1, accent);
            }
            UiFont.drawCentered(context, this.textRenderer, label, UiFont.REGULAR, bx + btnW / 2, by + 9, hover ? 0xFFFFFFFF : ColorEngine.TEXT_SECOND);
            by += 33;
        }

        String vanText = "Стандартное меню";
        int vw = UiFont.width(this.textRenderer, vanText, UiFont.SMALL) + 16;
        int vx = this.width - vw - 12;
        int vy = this.height - 28;
        boolean vHov = isHovered(mouseX, mouseY, vx, vy, vw, 19);
        RenderUtil.drawSmoothRect(context, vx, vy, vw, 19, 6, vHov ? ColorEngine.BG_CARD_HOVER : ColorEngine.BG_CARD);
        RenderUtil.drawSmoothBorder(context, vx, vy, vw, 19, 6, vHov ? accent : ColorEngine.BORDER_SUBTLE);
        UiFont.drawSmall(context, this.textRenderer, vanText, vx + 8, vy + 5, ColorEngine.TEXT_MUTED);

        UiFont.drawSmall(context, this.textRenderer, "Lesta Visual 7.0  •  Right Shift — меню  •  R — прокрутка керамбита", 12, this.height - 17, 0xFF525E75);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || this.client == null) return super.mouseClicked(mouseX, mouseY, button);

        int cx = this.width / 2;
        int cy = this.height / 2;
        int panelW = 232;
        int px = cx - panelW / 2;
        int py = cy - 26;
        int btnW = panelW - 24;
        int btnH = 28;
        int bx = px + 12;
        int by = py + 15;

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
            by += 33;
        }

        String vanText = "Стандартное меню";
        int vw = UiFont.width(this.textRenderer, vanText, UiFont.SMALL) + 16;
        int vx = this.width - vw - 12;
        int vy = this.height - 28;
        if (isHovered(mouseX, mouseY, vx, vy, vw, 19)) {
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
    public boolean shouldCloseOnEsc() { return false; }
}
