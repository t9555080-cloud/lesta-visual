package com.pulsevisual.gui;

import com.pulsevisual.module.Category;
import com.pulsevisual.module.Module;
import com.pulsevisual.module.ModuleManager;
import com.pulsevisual.render.RenderUtil;
import com.pulsevisual.theme.Theme;
import com.pulsevisual.theme.ThemeManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.List;

public class PulseClickGui extends Screen {
    private Category selectedCategory = Category.HUD;

    public PulseClickGui() {
        super(Text.literal("Pulse ClickGUI"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        Theme theme = ThemeManager.getCurrent();

        int panelW = 380;
        int panelH = 240;
        int x = (this.width - panelW) / 2;
        int y = (this.height - panelH) / 2;

        // Затемнение фона
        context.fill(0, 0, this.width, this.height, 0x88000000);

        // Главная панель
        RenderUtil.drawPanel(context, x, y, panelW, panelH, theme.background, theme.primary);
        RenderUtil.drawGradientBar(context, x + 2, y + 1, panelW - 4, 3, theme.primary, theme.secondary);

        // Заголовок
        context.drawTextWithShadow(this.textRenderer, "PULSE VISUAL CLIENT", x + 14, y + 12, theme.primary);

        // Кнопка смены темы справа сверху
        String themeText = "Theme: " + theme.name;
        int themeBtnW = this.textRenderer.getWidth(themeText) + 14;
        int themeBtnX = x + panelW - themeBtnW - 12;
        int themeBtnY = y + 8;
        RenderUtil.drawPanel(context, themeBtnX, themeBtnY, themeBtnW, 18, theme.card, theme.secondary);
        context.drawTextWithShadow(this.textRenderer, themeText, themeBtnX + 7, themeBtnY + 5, 0xFFFFFFFF);

        // Вкладки категорий слева
        int catY = y + 40;
        for (Category cat : Category.values()) {
            boolean selected = (cat == selectedCategory);
            int bg = selected ? theme.primary : theme.card;
            RenderUtil.drawPanel(context, x + 12, catY, 85, 24, bg, selected ? theme.secondary : 0xFF2D2D3F);
            context.drawTextWithShadow(this.textRenderer, cat.label, x + 22, catY + 8, 0xFFFFFFFF);
            catY += 30;
        }

        // Карточки модулей справа
        List<Module> list = ModuleManager.getByCategory(selectedCategory);
        int modX = x + 110;
        int modY = y + 40;
        int modW = panelW - 124;

        for (Module mod : list) {
            int border = mod.isEnabled() ? theme.primary : 0xFF2D2D3F;
            RenderUtil.drawPanel(context, modX, modY, modW, 34, theme.card, border);
            context.drawTextWithShadow(this.textRenderer, mod.getName(), modX + 10, modY + 6, 0xFFFFFFFF);
            context.drawTextWithShadow(this.textRenderer, mod.getDescription(), modX + 10, modY + 18, 0xFFA0A0B5);

            String state = mod.isEnabled() ? "ON" : "OFF";
            int stateColor = mod.isEnabled() ? theme.secondary : 0xFF777788;
            context.drawTextWithShadow(this.textRenderer, state, modX + modW - 28, modY + 12, stateColor);

            modY += 40;
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            Theme theme = ThemeManager.getCurrent();
            int panelW = 380;
            int panelH = 240;
            int x = (this.width - panelW) / 2;
            int y = (this.height - panelH) / 2;

            // Клик по кнопке смены темы
            String themeText = "Theme: " + theme.name;
            int themeBtnW = this.textRenderer.getWidth(themeText) + 14;
            int themeBtnX = x + panelW - themeBtnW - 12;
            int themeBtnY = y + 8;
            if (isHovered(mouseX, mouseY, themeBtnX, themeBtnY, themeBtnW, 18)) {
                ThemeManager.nextTheme();
                return true;
            }

            // Клик по категориям
            int catY = y + 40;
            for (Category cat : Category.values()) {
                if (isHovered(mouseX, mouseY, x + 12, catY, 85, 24)) {
                    selectedCategory = cat;
                    return true;
                }
                catY += 30;
            }

            // Клик по модулям
            List<Module> list = ModuleManager.getByCategory(selectedCategory);
            int modX = x + 110;
            int modY = y + 40;
            int modW = panelW - 124;
            for (Module mod : list) {
                if (isHovered(mouseX, mouseY, modX, modY, modW, 34)) {
                    mod.toggle();
                    return true;
                }
                modY += 40;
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
