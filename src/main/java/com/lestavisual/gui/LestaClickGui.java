package com.lestavisual.gui;

import com.lestavisual.config.ConfigManager;
import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.module.ModuleManager;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.theme.Theme;
import com.lestavisual.theme.ThemeManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;

public class LestaClickGui extends Screen {
    private static Category selectedCategory = Category.WORLD;
    public static float guiScale = 1.0f;

    private int guiX = -1;
    private int guiY = -1;
    private boolean dragging = false;
    private int dragOffX = 0;
    private int dragOffY = 0;

    public LestaClickGui() {
        super(Text.literal("Lesta Visual"));
    }

    @Override
    protected void init() {
        if (guiX == -1 || guiY == -1) {
            guiX = (this.width - 450) / 2;
            guiY = (this.height - 295) / 2;
        }
    }

    // Полностью отключаем мыльный блюр Minecraft 1.21.4 — только чистое затемнение
    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x88000000);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        Theme theme = ThemeManager.getCurrent();

        int panelW = 450;
        int panelH = 295;

        double mX = (mouseX - guiX) / guiScale + guiX;
        double mY = (mouseY - guiY) / guiScale + guiY;

        context.getMatrices().push();
        context.getMatrices().translate(guiX, guiY, 0);
        context.getMatrices().scale(guiScale, guiScale, 1.0f);
        context.getMatrices().translate(-guiX, -guiY, 0);

        int x = guiX;
        int y = guiY;

        int accent = RenderUtil.getAnimatedAccent(theme.primary, theme.secondary, 0);
        RenderUtil.drawBlackPanel(context, x, y, panelW, panelH, accent);
        RenderUtil.drawGradientBar(context, x + 2, y, panelW - 4, 2, theme.primary, theme.secondary);

        // Шапка
        context.drawTextWithShadow(this.textRenderer, "LESTA VISUAL", x + 15, y + 13, accent);
        context.drawTextWithShadow(this.textRenderer, "v3.0 PITCH-BLACK", x + 15 + this.textRenderer.getWidth("LESTA VISUAL") + 7, y + 13, 0xFF64748B);

        // Кнопка масштаба GUI
        String scaleText = "Scale: " + Math.round(guiScale * 100) + "%";
        int scaleW = this.textRenderer.getWidth(scaleText) + 14;
        int scaleX = x + panelW - scaleW - 14;
        int scaleY = y + 9;
        boolean scaleHover = isHovered(mX, mY, scaleX, scaleY, scaleW, 19);
        RenderUtil.drawRoundedRect(context, scaleX, scaleY, scaleW, 19, scaleHover ? Theme.BG_CARD_HOVER : Theme.BG_CARD);
        RenderUtil.drawBorder(context, scaleX, scaleY, scaleW, 19, Theme.BORDER_DIM);
        context.drawTextWithShadow(this.textRenderer, scaleText, scaleX + 7, scaleY + 6, 0xFFE2E8F0);

        // Кнопка темы
        String themeText = "Theme: " + theme.name;
        int themeW = this.textRenderer.getWidth(themeText) + 14;
        int themeX = scaleX - themeW - 6;
        int themeY = y + 9;
        boolean themeHover = isHovered(mX, mY, themeX, themeY, themeW, 19);
        RenderUtil.drawRoundedRect(context, themeX, themeY, themeW, 19, themeHover ? Theme.BG_CARD_HOVER : Theme.BG_CARD);
        RenderUtil.drawBorder(context, themeX, themeY, themeW, 19, theme.primary);
        context.drawTextWithShadow(this.textRenderer, themeText, themeX + 7, themeY + 6, 0xFFFFFFFF);

        context.fill(x + 12, y + 34, x + panelW - 12, y + 35, Theme.BORDER_DIM);

        // Вкладки слева
        int catY = y + 44;
        for (Category cat : Category.values()) {
            boolean selected = (cat == selectedCategory);
            boolean hover = isHovered(mX, mY, x + 13, catY, 88, 25);
            int bg = selected ? RenderUtil.withAlpha(theme.primary, 45) : (hover ? Theme.BG_CARD_HOVER : Theme.BG_CARD);
            int border = selected ? theme.primary : Theme.BORDER_DIM;

            RenderUtil.drawRoundedRect(context, x + 13, catY, 88, 25, bg);
            RenderUtil.drawBorder(context, x + 13, catY, 88, 25, border);
            if (selected) {
                context.fill(x + 14, catY + 5, x + 16, catY + 20, theme.primary);
            }
            context.drawTextWithShadow(this.textRenderer, cat.label, x + 23, catY + 8, selected ? 0xFFFFFFFF : 0xFF94A3B8);
            catY += 30;
        }

        // Подсказка внизу слева
        context.drawTextWithShadow(this.textRenderer, "ПКМ по модулю", x + 14, y + panelH - 32, 0xFF475569);
        context.drawTextWithShadow(this.textRenderer, "сменит режим", x + 14, y + panelH - 21, 0xFF475569);

        // Список модулей справа
        List<Module> list = ModuleManager.getByCategory(selectedCategory);
        int modX = x + 112;
        int modY = y + 44;
        int modW = panelW - 125;

        for (Module mod : list) {
            boolean hover = isHovered(mX, mY, modX, modY, modW, 34);
            int bg = hover ? Theme.BG_CARD_HOVER : Theme.BG_CARD;
            int border = mod.isEnabled() ? RenderUtil.withAlpha(theme.primary, 150) : Theme.BORDER_DIM;

            RenderUtil.drawRoundedRect(context, modX, modY, modW, 34, bg);
            RenderUtil.drawBorder(context, modX, modY, modW, 34, border);

            context.drawTextWithShadow(this.textRenderer, mod.getName(), modX + 10, modY + 6, 0xFFFFFFFF);
            if (mod.hasModes()) {
                String modeTag = "[" + mod.getCurrentMode() + "]";
                int nameW = this.textRenderer.getWidth(mod.getName());
                context.drawTextWithShadow(this.textRenderer, modeTag, modX + 16 + nameW, modY + 6, theme.secondary);
            }
            context.drawTextWithShadow(this.textRenderer, mod.getDescription(), modX + 10, modY + 19, 0xFF64748B);

            RenderUtil.drawToggleSwitch(context, modX + modW - 34, modY + 11, mod.isEnabled(), theme.primary);
            modY += 38;
        }

        context.getMatrices().pop();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        Theme theme = ThemeManager.getCurrent();
        int panelW = 450;
        int x = guiX;
        int y = guiY;

        double mX = (mouseX - guiX) / guiScale + guiX;
        double mY = (mouseY - guiY) / guiScale + guiY;

        String scaleText = "Scale: " + Math.round(guiScale * 100) + "%";
        int scaleW = this.textRenderer.getWidth(scaleText) + 14;
        int scaleX = x + panelW - scaleW - 14;
        int scaleY = y + 9;

        String themeText = "Theme: " + theme.name;
        int themeW = this.textRenderer.getWidth(themeText) + 14;
        int themeX = scaleX - themeW - 6;
        int themeY = y + 9;

        if (button == 0) {
            if (isHovered(mX, mY, scaleX, scaleY, scaleW, 19)) {
                guiScale = (guiScale >= 1.14f) ? 0.85f : (guiScale + 0.15f);
                ConfigManager.save();
                return true;
            }
            if (isHovered(mX, mY, themeX, themeY, themeW, 19)) {
                ThemeManager.nextTheme();
                ConfigManager.save();
                return true;
            }
            // Перетаскивание окна за шапку
            if (isHovered(mX, mY, x, y, panelW, 34)) {
                dragging = true;
                dragOffX = (int) (mouseX - guiX);
                dragOffY = (int) (mouseY - guiY);
                return true;
            }

            int catY = y + 44;
            for (Category cat : Category.values()) {
                if (isHovered(mX, mY, x + 13, catY, 88, 25)) {
                    selectedCategory = cat;
                    return true;
                }
                catY += 30;
            }
        }

        List<Module> list = ModuleManager.getByCategory(selectedCategory);
        int modX = x + 112;
        int modY = y + 44;
        int modW = panelW - 125;
        for (Module mod : list) {
            if (isHovered(mX, mY, modX, modY, modW, 34)) {
                if (button == 0) {
                    mod.toggle();
                } else if (button == 1 && mod.hasModes()) {
                    mod.cycleMode();
                }
                ConfigManager.save();
                return true;
            }
            modY += 38;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging && button == 0) {
            guiX = (int) (mouseX - dragOffX);
            guiY = (int) (mouseY - dragOffY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            dragging = false;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private boolean isHovered(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
