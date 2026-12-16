package com.lestavisual.gui;

import com.lestavisual.render.RenderUtil;
import com.lestavisual.render.SmoothFontRenderer;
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
        super(Text.literal("Lesta Client"));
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
        context.fill(0, 0, this.width, this.height, 0xFF050508);

        int accent = ColorEngine.getUiColor();
        for (int i = 0; i < 95; i++) {
            int a = (int) ((1f - i / 95f) * 24);
            context.fill(0, i, this.width, i + 1, ColorEngine.withAlpha(accent, a));
        }

        int gridColor = 0x0EFFFFFF;
        for (int gx = 0; gx < this.width; gx += 46) {
            context.fill(gx, 0, gx + 1, this.height, gridColor);
        }
        for (int gy = 0; gy < this.height; gy += 46) {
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

        SmoothFontRenderer titleFont = SmoothFontRenderer.title();
        SmoothFontRenderer boldFont = SmoothFontRenderer.bold();
        SmoothFontRenderer regFont = SmoothFontRenderer.regular();

        titleFont.drawCentered(context, "LESTA CLIENT", cx, cy - 86, 0xFFFFFFFF);

        int barW = 140;
        context.fill(cx - barW / 2, cy - 56, cx + barW / 2, cy - 55, accent);
        regFont.drawCentered(context, "LESTA CLIENT v7.0  •  DELTA UI  •  FABRIC 1.21.4", cx, cy - 48, ColorEngine.TEXT_MUTED);

        int panelW = 224;
        int panelH = 152;
        int px = cx - panelW / 2;
        int py = cy - 22;
        RenderUtil.drawDeltaColumn(context, px, py, panelW, panelH, accent);

        int btnW = panelW - 24;
        int btnH = 26;
        int bx = px + 12;
        int by = py + 15;

        for (String label : labels) {
            boolean hover = isHovered(mouseX, mouseY, bx, by, btnW, btnH);
            int bg = hover ? ColorEngine.BG_MODULE_HOVER : ColorEngine.BG_MODULE;
            int border = hover ? accent : ColorEngine.BORDER_SUBTLE;

            RenderUtil.drawSmoothRect(context, bx, by, btnW, btnH, 6, bg);
            RenderUtil.drawSmoothBorder(context, bx, by, btnW, btnH, 6, border);
            if (hover) {
                context.fill(bx + 2, by + 6, bx + 4, by + btnH - 6, accent);
            }
            boldFont.drawCentered(context, label, bx + btnW / 2f, by + 7, hover ? 0xFFFFFFFF : 0xFFCBD5E1);
            by += 31;
        }

        String vanText = "Vanilla Menu";
        int vw = (int) regFont.getWidth(vanText) + 14;
        int vx = this.width - vw - 10;
        int vy = this.height - 26;
        boolean vHov = isHovered(mouseX, mouseY, vx, vy, vw, 18);
        RenderUtil.drawSmoothRect(context, vx, vy, vw, 18, 5, vHov ? ColorEngine.BG_MODULE_HOVER : ColorEngine.BG_MODULE);
        RenderUtil.drawSmoothBorder(context, vx, vy, vw, 18, 5, vHov ? accent : ColorEngine.BORDER_SUBTLE);
        regFont.draw(context, vanText, vx + 7, vy + 3, ColorEngine.TEXT_MUTED);

        regFont.draw(context, "Lesta Client 7.0.0  •  Right Shift — ClickGUI", 10, this.height - 18, 0xFF475569);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || this.client == null) return super.mouseClicked(mouseX, mouseY, button);

        int cx = this.width / 2;
        int cy = this.height / 2;
        int panelW = 224;
        int px = cx - panelW / 2;
        int py = cy - 22;
        int btnW = panelW - 24;
        int btnH = 26;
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
            by += 31;
        }

        String vanText = "Vanilla Menu";
        int vw = (int) SmoothFontRenderer.regular().getWidth(vanText) + 14;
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
    public boolean shouldCloseOnEsc() { return false; }
}
