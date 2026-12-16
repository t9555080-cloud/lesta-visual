package com.lestavisual.gui;

import com.lestavisual.config.ConfigManager;
import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.module.ModuleManager;
import com.lestavisual.module.impl.camera.ViewModelModule;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class LestaClickGui extends Screen {
    private static Category selectedCategory = Category.VISUALS;
    public static float guiScale = 1.0f;

    private int guiX = -1, guiY = -1;
    private boolean dragging = false;
    private int dragOffX = 0, dragOffY = 0;

    private float openAnim = 0.0f;
    private float scrollY = 0.0f;
    private String activeSlider = null;

    private String searchQuery = "";
    private boolean searchFocused = false;

    private static final int PANEL_W = 480;
    private static final int PANEL_H = 315;
    private static final int SIDEBAR_W = 78;

    public LestaClickGui() {
        super(Text.literal("Lesta Visual"));
    }

    @Override
    protected void init() {
        openAnim = 0.86f;
        if (guiX == -1 || guiY == -1) {
            guiX = (this.width - PANEL_W) / 2;
            guiY = (this.height - PANEL_H) / 2;
        }
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x7A040407);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        openAnim += (1.0f - openAnim) * 0.28f;

        double mX = (mouseX - guiX) / guiScale + guiX;
        double mY = (mouseY - guiY) / guiScale + guiY;

        if (activeSlider != null) {
            updateSlider(mX);
        }

        int x = guiX, y = guiY;
        int accent = ColorEngine.getUiColor();

        context.getMatrices().push();
        context.getMatrices().translate(x, y, 0);
        context.getMatrices().scale(guiScale * openAnim, guiScale * openAnim, 1.0f);
        context.getMatrices().translate(-x, -y, 0);

        // Главный строгий чёрный корпус
        RenderUtil.drawSleekPanel(context, x, y, PANEL_W, PANEL_H, accent);

        // Узкая левая боковая панель (как на скриншоте)
        RenderUtil.drawRoundedRect(context, x + 1, y + 1, SIDEBAR_W, PANEL_H - 2, ColorEngine.BG_SIDEBAR);
        context.fill(x + SIDEBAR_W, y + 1, x + SIDEBAR_W + 1, y + PANEL_H - 1, ColorEngine.BORDER_SUBTLE);

        // Лого вверху сайдбара
        context.drawTextWithShadow(this.textRenderer, "LESTA", x + 14, y + 13, accent);
        context.drawTextWithShadow(this.textRenderer, "v5.0", x + 48, y + 13, ColorEngine.TEXT_MUTED);
        context.fill(x + 10, y + 28, x + SIDEBAR_W - 10, y + 29, ColorEngine.BORDER_SUBTLE);

        // Вкладки в сайдбаре
        int catY = y + 38;
        for (Category cat : Category.values()) {
            boolean sel = (cat == selectedCategory && searchQuery.isEmpty());
            boolean hov = isHovered(mX, mY, x + 5, catY, SIDEBAR_W - 10, 24);
            if (sel) {
                RenderUtil.drawRoundedRect(context, x + 5, catY, SIDEBAR_W - 10, 24, ColorEngine.BG_CARD_HOVER);
                context.fill(x + 2, catY + 4, x + 4, catY + 20, accent);
            } else if (hov) {
                RenderUtil.drawRoundedRect(context, x + 5, catY, SIDEBAR_W - 10, 24, 0xFF12121A);
            }
            context.drawTextWithShadow(this.textRenderer, cat.label, x + 12, catY + 8, sel ? ColorEngine.TEXT_MAIN : ColorEngine.TEXT_MUTED);
            catY += 28;
        }

        // Кнопка масштаба внизу сайдбара
        String scaleLbl = Math.round(guiScale * 100) + "%";
        boolean sHov = isHovered(mX, mY, x + 8, y + PANEL_H - 28, SIDEBAR_W - 16, 18);
        RenderUtil.drawRoundedRect(context, x + 8, y + PANEL_H - 28, SIDEBAR_W - 16, 18, sHov ? ColorEngine.BG_CARD_HOVER : ColorEngine.BG_CARD);
        RenderUtil.drawBorder(context, x + 8, y + PANEL_H - 28, SIDEBAR_W - 16, 18, ColorEngine.BORDER_SUBTLE);
        context.drawTextWithShadow(this.textRenderer, "Scale " + scaleLbl, x + 12, y + PANEL_H - 23, ColorEngine.TEXT_MUTED);

        // Заголовок правой зоны + строка поиска сверху/снизу
        int contentX = x + SIDEBAR_W + 10;
        int contentY = y + 10;
        int contentW = PANEL_W - SIDEBAR_W - 20;
        int contentH = PANEL_H - 42;

        if (selectedCategory == Category.COLORS && searchQuery.isEmpty()) {
            renderColorsPanel(context, contentX, contentY, contentW, mX, mY);
        } else {
            // 2-колоночный скроллируемый список модулей со встроенными чипами режимов и ползунками
            int scX1 = (int) (guiX + (contentX - guiX) * guiScale * openAnim);
            int scY1 = (int) (guiY + (contentY - guiY) * guiScale * openAnim);
            int scX2 = (int) (guiX + (contentX + contentW - guiX) * guiScale * openAnim);
            int scY2 = (int) (guiY + (contentY + contentH - guiY) * guiScale * openAnim);

            context.enableScissor(Math.max(0, scX1), Math.max(0, scY1), Math.max(0, scX2), Math.max(0, scY2));
            renderModuleColumns(context, contentX, contentY - (int) scrollY, contentW, mX, mY);
            context.disableScissor();
        }

        // Строка поиска внизу (search...) как на скриншоте
        int searchY = y + PANEL_H - 26;
        RenderUtil.drawRoundedRect(context, contentX, searchY, contentW, 18, ColorEngine.BG_CARD);
        RenderUtil.drawBorder(context, contentX, searchY, contentW, 18, searchFocused ? accent : ColorEngine.BORDER_SUBTLE);
        String disp = searchQuery.isEmpty() ? (searchFocused ? "|" : "search...") : (searchQuery + (searchFocused ? "|" : ""));
        context.drawTextWithShadow(this.textRenderer, disp, contentX + 8, searchY + 5, searchQuery.isEmpty() ? 0xFF475569 : ColorEngine.TEXT_MAIN);

        context.getMatrices().pop();
    }

    private List<Module> getDisplayedModules() {
        if (!searchQuery.isEmpty()) {
            String q = searchQuery.toLowerCase();
            List<Module> res = new ArrayList<>();
            for (Module m : ModuleManager.getModules()) {
                if (m.getName().toLowerCase().contains(q) || m.getDescription().toLowerCase().contains(q)) {
                    res.add(m);
                }
            }
            return res;
        }
        return ModuleManager.getByCategory(selectedCategory);
    }

    private int getCardHeight(Module mod) {
        int h = 34;
        if (mod.hasModes()) {
            int rows = (mod.getModes().size() + 2) / 3;
            h += rows * 16 + 4;
        }
        if (mod instanceof ViewModelModule) {
            h += 88;
        }
        return h;
    }

    private void renderModuleColumns(DrawContext context, int x, int startY, int totalW, double mX, double mY) {
        List<Module> list = getDisplayedModules();
        int colGap = 8;
        int colW = (totalW - colGap) / 2;
        int[] colY = {startY, startY};
        int accent = ColorEngine.getUiColor();

        for (int idx = 0; idx < list.size(); idx++) {
            Module mod = list.get(idx);
            int col = (colY[0] <= colY[1]) ? 0 : 1;
            int cx = x + col * (colW + colGap);
            int cy = colY[col];
            int ch = getCardHeight(mod);

            boolean hov = isHovered(mX, mY, cx, cy, colW, ch);
            RenderUtil.drawRoundedRect(context, cx, cy, colW, ch, hov ? ColorEngine.BG_CARD_HOVER : ColorEngine.BG_CARD);
            RenderUtil.drawBorder(context, cx, cy, colW, ch, mod.isEnabled() ? ColorEngine.withAlpha(accent, 145) : ColorEngine.BORDER_SUBTLE);

            // Заголовок и тумблер
            context.drawTextWithShadow(this.textRenderer, mod.getName(), cx + 8, cy + 7, mod.isEnabled() ? ColorEngine.TEXT_MAIN : 0xFFCBD5E1);
            RenderUtil.drawToggleSwitch(context, cx + colW - 30, cy + 6, mod.isEnabled(), accent);

            // Краткое описание (обрезаем если длинное)
            String desc = mod.getDescription();
            if (this.textRenderer.getWidth(desc) > colW - 16) {
                desc = this.textRenderer.trimToWidth(desc, colW - 22) + "..";
            }
            context.drawTextWithShadow(this.textRenderer, desc, cx + 8, cy + 20, ColorEngine.TEXT_MUTED);

            int innerY = cy + 33;

            // Встроенные чипы-пилюли режимов (как на скриншоте!)
            if (mod.hasModes()) {
                int px = cx + 8;
                int py = innerY;
                List<String> modes = mod.getModes();
                for (int mi = 0; mi < modes.size(); mi++) {
                    String mName = modes.get(mi);
                    int pw = this.textRenderer.getWidth(mName) + 8;
                    if (px + pw > cx + colW - 6) {
                        px = cx + 8;
                        py += 16;
                    }
                    boolean activeMode = mName.equals(mod.getCurrentMode());
                    int pBg = activeMode ? ColorEngine.withAlpha(accent, 55) : ColorEngine.BG_PILL;
                    int pBorder = activeMode ? accent : ColorEngine.BORDER_SUBTLE;
                    RenderUtil.drawRoundedRect(context, px, py, pw, 13, pBg);
                    RenderUtil.drawBorder(context, px, py, pw, 13, pBorder);
                    context.drawTextWithShadow(this.textRenderer, mName, px + 4, py + 3, activeMode ? 0xFFFFFFFF : ColorEngine.TEXT_MUTED);
                    px += pw + 4;
                }
                innerY = py + 18;
            }

            // Встроенные ползунки рук прямо в карточке ViewModel
            if (mod instanceof ViewModelModule) {
                drawInlineSlider(context, cx + 8, innerY, colW - 16, "X", String.format("%.2f", ViewModelModule.handX), ViewModelModule.handX + 0.5f, accent);
                drawInlineSlider(context, cx + 8, innerY + 21, colW - 16, "Y", String.format("%.2f", ViewModelModule.handY), ViewModelModule.handY + 0.5f, accent);
                drawInlineSlider(context, cx + 8, innerY + 42, colW - 16, "Z", String.format("%.2f", ViewModelModule.handZ), ViewModelModule.handZ + 0.5f, accent);
                drawInlineSlider(context, cx + 8, innerY + 63, colW - 16, "Scale", String.format("%.2f", ViewModelModule.handScale), (ViewModelModule.handScale - 0.4f) / 0.8f, accent);
            }

            colY[col] += ch + 7;
        }
    }

    private void drawInlineSlider(DrawContext context, int x, int y, int w, String label, String val, float norm, int accent) {
        context.drawTextWithShadow(this.textRenderer, label, x, y, ColorEngine.TEXT_MUTED);
        context.drawTextWithShadow(this.textRenderer, val, x + w - this.textRenderer.getWidth(val), y, ColorEngine.TEXT_MAIN);
        RenderUtil.drawThinSlider(context, x, y + 10, w, norm, accent);
    }

    private void renderColorsPanel(DrawContext context, int x, int y, int w, double mX, double mY) {
        int accent = ColorEngine.getUiColor();
        context.drawTextWithShadow(this.textRenderer, "Независимая настройка цветов (без радуги)", x, y + 2, ColorEngine.TEXT_MAIN);

        // 1. Цвет Шляп и 3D-аксессуаров
        drawColorChannel(context, x, y + 20, w, "3D Шляпы и крылья", ColorEngine.getHatColor(), ColorEngine.hatHue, ColorEngine.hatWhiteMode, true);
        // 2. Цвет Обводки (TargetESP / BlockOverlay / KillEffects)
        drawColorChannel(context, x, y + 66, w, "Обводка цели (TargetESP / ESP)", ColorEngine.getEspColor(), ColorEngine.espHue, false, false);
        // 3. Цвет Меню и HUD
        drawColorChannel(context, x, y + 112, w, "Акцент меню и HUD", ColorEngine.getUiColor(), ColorEngine.uiHue, ColorEngine.uiWhiteMode, true);
        // 4. Цвет 3D-неба, тумана и шлейфа
        drawColorChannel(context, x, y + 158, w, "3D Небо, туман и шлейф", ColorEngine.getWorldColor(), ColorEngine.worldHue, false, false);

        // Яркость свечения
        context.drawTextWithShadow(this.textRenderer, "Яркость свечения 3D: " + Math.round(ColorEngine.glowIntensity * 100) + "%", x, y + 204, ColorEngine.TEXT_MUTED);
        RenderUtil.drawThinSlider(context, x, y + 216, w, (ColorEngine.glowIntensity - 0.2f) / 0.8f, accent);

        // Строгие пресеты
        context.drawTextWithShadow(this.textRenderer, "Строгие пресеты для всего клиента:", x, y + 234, ColorEngine.TEXT_MUTED);
        String[] presets = {"Ice White", "Ice Blue", "Slate Violet", "Crimson", "Emerald", "Gold"};
        int px = x;
        for (String pr : presets) {
            int pw = this.textRenderer.getWidth(pr) + 10;
            boolean hov = isHovered(mX, mY, px, y + 248, pw, 18);
            RenderUtil.drawRoundedRect(context, px, y + 248, pw, 18, hov ? ColorEngine.BG_CARD_HOVER : ColorEngine.BG_CARD);
            RenderUtil.drawBorder(context, px, y + 248, pw, 18, hov ? accent : ColorEngine.BORDER_SUBTLE);
            context.drawTextWithShadow(this.textRenderer, pr, px + 5, y + 253, ColorEngine.TEXT_MAIN);
            px += pw + 5;
        }
    }

    private void drawColorChannel(DrawContext context, int x, int y, int w, String label, int previewColor, float hue, boolean isWhite, boolean hasWhiteBtn) {
        RenderUtil.drawRoundedRect(context, x, y, w, 40, ColorEngine.BG_CARD);
        RenderUtil.drawBorder(context, x, y, w, 40, ColorEngine.BORDER_SUBTLE);

        // Квадратик текущего цвета
        RenderUtil.drawRoundedRect(context, x + 8, y + 6, 10, 10, previewColor);
        context.drawTextWithShadow(this.textRenderer, label, x + 23, y + 7, ColorEngine.TEXT_MAIN);

        if (hasWhiteBtn) {
            int bx = x + w - 44;
            RenderUtil.drawRoundedRect(context, bx, y + 5, 36, 12, isWhite ? 0xFFE2E8F0 : ColorEngine.BG_PILL);
            context.drawTextWithShadow(this.textRenderer, "White", bx + 5, y + 7, isWhite ? 0xFF0A0A0E : ColorEngine.TEXT_MUTED);
        }

        RenderUtil.drawHueBar(context, x + 8, y + 22, w - 16, 11);
        int knobX = x + 8 + (int) (hue * (w - 20));
        RenderUtil.drawRoundedRect(context, knobX, y + 20, 4, 15, 0xFFFFFFFF);
    }

    private void updateSlider(double mX) {
        int contentX = guiX + SIDEBAR_W + 10;
        int contentW = PANEL_W - SIDEBAR_W - 20;

        if (activeSlider.startsWith("color_")) {
            float norm = (float) Math.max(0.0, Math.min(1.0, (mX - (contentX + 8)) / (contentW - 16)));
            switch (activeSlider) {
                case "color_hat" -> ColorEngine.setHatHue(norm);
                case "color_esp" -> ColorEngine.setEspHue(norm);
                case "color_ui" -> ColorEngine.setUiHue(norm);
                case "color_world" -> ColorEngine.setWorldHue(norm);
                case "color_glow" -> ColorEngine.glowIntensity = 0.2f + (float) Math.max(0.0, Math.min(1.0, (mX - contentX) / contentW)) * 0.8f;
            }
            return;
        }

        // ViewModel inline sliders (находятся в левой или правой колонке)
        int colGap = 8;
        int colW = (contentW - colGap) / 2;
        int col = activeSlider.endsWith("_1") ? 1 : 0;
        int sliderX = contentX + col * (colW + colGap) + 8;
        float norm = (float) Math.max(0.0, Math.min(1.0, (mX - sliderX) / (colW - 16)));

        if (activeSlider.startsWith("handX")) ViewModelModule.handX = norm - 0.5f;
        else if (activeSlider.startsWith("handY")) ViewModelModule.handY = norm - 0.5f;
        else if (activeSlider.startsWith("handZ")) ViewModelModule.handZ = norm - 0.5f;
        else if (activeSlider.startsWith("handS")) ViewModelModule.handScale = 0.4f + norm * 0.8f;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = guiX, y = guiY;
        double mX = (mouseX - guiX) / guiScale + guiX;
        double mY = (mouseY - guiY) / guiScale + guiY;

        int contentX = x + SIDEBAR_W + 10;
        int contentY = y + 10;
        int contentW = PANEL_W - SIDEBAR_W - 20;
        int searchY = y + PANEL_H - 26;

        searchFocused = isHovered(mX, mY, contentX, searchY, contentW, 18);
        if (searchFocused) return true;

        if (button == 0) {
            // Масштаб GUI
            if (isHovered(mX, mY, x + 8, y + PANEL_H - 28, SIDEBAR_W - 16, 18)) {
                guiScale = (guiScale >= 1.14f) ? 0.85f : (guiScale + 0.15f);
                ConfigManager.save();
                return true;
            }
            // Вкладки сайдбара
            int catY = y + 38;
            for (Category cat : Category.values()) {
                if (isHovered(mX, mY, x + 5, catY, SIDEBAR_W - 10, 24)) {
                    selectedCategory = cat;
                    searchQuery = "";
                    scrollY = 0;
                    return true;
                }
                catY += 28;
            }
            // Перетаскивание окна за шапку сайдбара
            if (isHovered(mX, mY, x, y, SIDEBAR_W, 32)) {
                dragging = true;
                dragOffX = (int) (mouseX - guiX);
                dragOffY = (int) (mouseY - guiY);
                return true;
            }
        }

        // Вкладка Colors
        if (selectedCategory == Category.COLORS && searchQuery.isEmpty() && button == 0) {
            if (isHovered(mX, mY, contentX + contentW - 44, contentY + 25, 36, 12)) { ColorEngine.hatWhiteMode = !ColorEngine.hatWhiteMode; ConfigManager.save(); return true; }
            if (isHovered(mX, mY, contentX + contentW - 44, contentY + 117, 36, 12)) { ColorEngine.uiWhiteMode = !ColorEngine.uiWhiteMode; ConfigManager.save(); return true; }

            if (isHovered(mX, mY, contentX + 8, contentY + 40, contentW - 16, 15)) { activeSlider = "color_hat"; updateSlider(mX); return true; }
            if (isHovered(mX, mY, contentX + 8, contentY + 86, contentW - 16, 15)) { activeSlider = "color_esp"; updateSlider(mX); return true; }
            if (isHovered(mX, mY, contentX + 8, contentY + 132, contentW - 16, 15)) { activeSlider = "color_ui"; updateSlider(mX); return true; }
            if (isHovered(mX, mY, contentX + 8, contentY + 178, contentW - 16, 15)) { activeSlider = "color_world"; updateSlider(mX); return true; }
            if (isHovered(mX, mY, contentX, contentY + 214, contentW, 12)) { activeSlider = "color_glow"; updateSlider(mX); return true; }

            String[] presets = {"Ice White", "Ice Blue", "Slate Violet", "Crimson", "Emerald", "Gold"};
            int px = contentX;
            for (String pr : presets) {
                int pw = this.textRenderer.getWidth(pr) + 10;
                if (isHovered(mX, mY, px, contentY + 248, pw, 18)) {
                    ColorEngine.applyStrictPreset(pr);
                    ConfigManager.save();
                    return true;
                }
                px += pw + 5;
            }
            return true;
        }

        // Клики по карточкам модулей, пилюлям режимов и ползункам
        List<Module> list = getDisplayedModules();
        int colGap = 8;
        int colW = (contentW - colGap) / 2;
        int[] colY = {contentY - (int) scrollY, contentY - (int) scrollY};

        for (Module mod : list) {
            int col = (colY[0] <= colY[1]) ? 0 : 1;
            int cx = contentX + col * (colW + colGap);
            int cy = colY[col];
            int ch = getCardHeight(mod);

            if (isHovered(mX, mY, cx, cy, colW, ch)) {
                int innerY = cy + 33;
                // Проверка клика по пилюле режима
                if (mod.hasModes() && button == 0) {
                    int px = cx + 8;
                    int py = innerY;
                    List<String> modes = mod.getModes();
                    for (int mi = 0; mi < modes.size(); mi++) {
                        int pw = this.textRenderer.getWidth(modes.get(mi)) + 8;
                        if (px + pw > cx + colW - 6) {
                            px = cx + 8;
                            py += 16;
                        }
                        if (isHovered(mX, mY, px, py, pw, 13)) {
                            mod.setModeIndex(mi);
                            ConfigManager.save();
                            return true;
                        }
                        px += pw + 4;
                    }
                    innerY = py + 18;
                }

                // Проверка клика по ползункам ViewModel
                if (mod instanceof ViewModelModule && button == 0) {
                    if (isHovered(mX, mY, cx + 8, innerY + 8, colW - 16, 11)) { activeSlider = "handX_" + col; updateSlider(mX); return true; }
                    if (isHovered(mX, mY, cx + 8, innerY + 29, colW - 16, 11)) { activeSlider = "handY_" + col; updateSlider(mX); return true; }
                    if (isHovered(mX, mY, cx + 8, innerY + 50, colW - 16, 11)) { activeSlider = "handZ_" + col; updateSlider(mX); return true; }
                    if (isHovered(mX, mY, cx + 8, innerY + 71, colW - 16, 11)) { activeSlider = "handS_" + col; updateSlider(mX); return true; }
                }

                // Клик по заголовку карточки включает/выключает модуль
                if (button == 0 && mY <= cy + 32) {
                    mod.toggle();
                    ConfigManager.save();
                    return true;
                } else if (button == 1 && mod.hasModes()) {
                    mod.cycleMode();
                    ConfigManager.save();
                    return true;
                }
            }
            colY[col] += ch + 7;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scrollY = Math.max(0f, Math.min(260f, scrollY - (float) verticalAmount * 18f));
        return true;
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
            if (activeSlider != null) {
                activeSlider = null;
                ConfigManager.save();
            }
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (searchFocused && !Character.isISOControl(chr) && searchQuery.length() < 24) {
            searchQuery += chr;
            scrollY = 0;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (searchFocused) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !searchQuery.isEmpty()) {
                searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
                scrollY = 0;
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                searchFocused = false;
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private boolean isHovered(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean shouldPause() { return false; }
}
