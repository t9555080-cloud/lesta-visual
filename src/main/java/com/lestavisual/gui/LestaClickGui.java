package com.lestavisual.gui;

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
    private Category selectedCategory = Category.HUD;

    public LestaClickGui() {
        super(Text.literal("Lesta Visual"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        Theme theme = ThemeManager.getCurrent();

        int panelW = 420;
        int panelH = 265;
        int x = (this.width - panelW) / 2;
        int y = (this.height - panelH) / 2;

        // Затемнение экрана
        context.fill(0, 0, this.width, this.height, 0x9906070B);

        // Главная панель со свечением
        int accent = RenderUtil.getAnimatedAccent(theme.primary, theme.secondary, 0);
        RenderUtil.drawGlowPanel(context, x, y, panelW, panelH, theme.background, accent);
        RenderUtil.drawGradientBar(context, x + 3, y + 1, panelW - 6, 3, theme.primary, theme.secondary);

        // Шапка
        context.drawTextWithShadow(this.textRenderer, "LESTA VISUAL", x + 16, y + 14, accent);
        context.drawTextWithShadow(this.textRenderer, "v2.0", x + 16 + this.textRenderer.getWidth("LESTA VISUAL") + 6, y + 14, 0xFF7C849E);

        // Кнопка смены темы
        String themeText = "Theme: " + theme.name;
        int themeBtnW = this.textRenderer.getWidth(themeText) + 18;
        int themeBtnX = x + panelW - themeBtnW - 14;
        int themeBtnY = y + 10;
        boolean themeHover = isHovered(mouseX, mouseY, themeBtnX, themeBtnY, themeBtnW, 20);
        RenderUtil.drawRoundedRect(context, themeBtnX, themeBtnY, themeBtnW, 20, themeHover ? theme.cardHover : theme.card);
        RenderUtil.drawBorder(context, themeBtnX, themeBtnY, themeBtnW, 20, theme.secondary);
        context.drawTextWithShadow(this.textRenderer, themeText, themeBtnX + 9, themeBtnY + 6, 0xFFFFFFFF);

        // Разделительная линия под шапкой
        context.fill(x + 12, y + 36, x + panelW - 12, y + 37, 0x22FFFFFF);

        // Боковая панель категорий
        int catY = y + 48;
        for (Category cat : Category.values()) {
            boolean selected = (cat == selectedCategory);
            boolean hover = isHovered(mouseX, mouseY, x + 14, catY, 92, 26);
            int bg = selected ? RenderUtil.withAlpha(theme.primary, 175) : (hover ? theme.cardHover : theme.card);
            int border = selected ? theme.secondary : 0xFF282C3F;

            RenderUtil.drawRoundedRect(context, x + 14, catY, 92, 26, bg);
            RenderUtil.drawBorder(context, x + 14, catY, 92, 26, border);
            context.drawTextWithShadow(this.textRenderer, cat.label, x + 26, catY + 9, 0xFFFFFFFF);
            catY += 32;
        }

        // Карточки модулей справа
        List<Module> list = ModuleManager.getByCategory(selectedCategory);
        int modX = x + 118;
        int modY = y + 48;
        int modW = panelW - 132;

        for (Module mod : list) {
            boolean hover = isHovered(mouseX, mouseY, modX, modY, modW, 38);
            int bg = hover ? theme.cardHover : theme.card;
            int border = mod.isEnabled() ? theme.primary : 0xFF282C3F;

            RenderUtil.drawRoundedRect(context, modX, modY, modW, 38, bg);
            RenderUtil.drawBorder(context, modX, modY, modW, 38, border);

            context.drawTextWithShadow(this.textRenderer, mod.getName(), modX + 12, modY + 7, 0xFFFFFFFF);
            context.drawTextWithShadow(this.textRenderer, mod.getDescription(), modX + 12, modY + 21, 0xFF9AA3BD);

            RenderUtil.drawToggleSwitch(context, modX + modW - 36, modY + 12, mod.isEnabled(), theme.primary);

            modY += 44;
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            Theme theme = ThemeManager.getCurrent();
            int panelW = 420;
            int panelH = 265;
            int x = (this.width - panelW) / 2;
            int y = (this.height - panelH) / 2;

            // Смена темы
            String themeText = "Theme: " + theme.name;
            int themeBtnW = this.textRenderer.getWidth(themeText) + 18;
            int themeBtnX = x + panelW - themeBtnW - 14;
            int themeBtnY = y + 10;
            if (isHovered(mouseX, mouseY, themeBtnX, themeBtnY, themeBtnW, 20)) {
                ThemeManager.nextTheme();
                return true;
            }

            // Категории
            int catY = y + 48;
            for (Category cat : Category.values()) {
                if (isHovered(mouseX, mouseY, x + 14, catY, 92, 26)) {
                    selectedCategory = cat;
                    return true;
                }
                catY += 32;
            }

            // Модули
            List<Module> list = ModuleManager.getByCategory(selectedCategory);
            int modX = x + 118;
            int modY = y + 48;
            int modW = panelW - 132;
            for (Module mod : list) {
                if (isHovered(mouseX, mouseY, modX, modY, modW, 38)) {
                    mod.toggle();
                    return true;
                }
                modY += 44;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean isHovered(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
