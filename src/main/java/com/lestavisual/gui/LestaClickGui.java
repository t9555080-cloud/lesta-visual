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
    private static Category selectedCategory = Category.WEAR3D;
    public static float guiScale = 1.0f;

    private int guiX = -1, guiY = -1;
    private boolean dragging = false;
    private int dragOffX = 0, dragOffY = 0;

    private float openAnim = 0.0f;
    private float scrollY = 0.0f;
    private String activeSlider = null;

    private String searchQuery = "";
    private boolean searchFocused = false;

    private static final int PANEL_W = 500;
    private static final int PANEL_H = 330;
    private static final int RAIL_W = 92;
    private static final int HEADER_H = 36;

    public LestaClickGui() {
        super(Text.literal("Lesta Visual"));
    }

    @Override
    protected void init() {
        openAnim = 0.88f;
        if (guiX == -1 || guiY == -1) {
            guiX = (this.width - PANEL_W) / 2;
            guiY = (this.height - PANEL_H) / 2;
        }
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x80030306);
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

        // Главное окно со скруглёнными краями и глубокой тенью
        RenderUtil.drawModernWindow(context, x, y, PANEL_W, PANEL_H, accent);

        // Левая навигационная панель (Navigation Rail)
        RenderUtil.drawSmoothRect(context, x + 1, y + 1, RAIL_W, PANEL_H - 2, 7, ColorEngine.BG_RAIL);
        context.fill(x + RAIL_W, y + 8, x + RAIL_W + 1, y + PANEL_H - 8, ColorEngine.BORDER_SUBTLE);

        // Брендинг в левом верхнем углу
        RenderUtil.drawSmoothRect(context, x + 12, y + 11, 14, 14, 4, ColorEngine.withAlpha(accent, 45));
        RenderUtil.drawSmoothBorder(context, x + 12, y + 11, 14, 14, 4, accent);
        context.drawTextWithShadow(this.textRenderer, "L", x + 16, y + 14, accent);
        context.drawTextWithShadow(this.textRenderer, "LESTA", x + 31, y + 11, ColorEngine.TEXT_MAIN);
        context.drawTextWithShadow(this.textRenderer, "v6.0", x + 31, y + 20, ColorEngine.TEXT_MUTED);

        // Навигационные вкладки с векторными индикаторами
        int catY = y + 40;
        for (Category cat : Category.values()) {
            boolean sel = (cat == selectedCategory && searchQuery.isEmpty());
            boolean hov = isHovered(mX, mY, x + 7, catY, RAIL_W - 14, 26);

            if (sel) {
                RenderUtil.drawSmoothRect(context, x + 7, catY, RAIL_W - 14, 26, 6, ColorEngine.withAlpha(accent, 34));
                RenderUtil.drawSmoothBorder(context, x + 7, catY, RAIL_W - 14, 26, 6, ColorEngine.withAlpha(accent, 140));
                RenderUtil.drawSmoothRect(context, x + 11, catY + 8, 3, 10, 1, accent);
            } else if (hov) {
                RenderUtil.drawSmoothRect(context, x + 7, catY, RAIL_W - 14, 26, 6, 0xFF111119);
            }
            context.drawTextWithShadow(this.textRenderer, cat.label, x + 18, catY + 9, sel ? ColorEngine.TEXT_MAIN : ColorEngine.TEXT_MUTED);
            catY += 30;
        }

        // Кнопка масштаба внизу сайдбара
        String scaleLbl = "Scale " + Math.round(guiScale * 100) + "%";
        boolean sHov = isHovered(mX, mY, x + 8, y + PANEL_H - 28, RAIL_W - 16, 19);
        RenderUtil.drawSmoothRect(context, x + 8, y + PANEL_H - 28, RAIL_W - 16, 19, 5, sHov ? ColorEngine.BG_CARD_HOVER : ColorEngine.BG_CARD);
        RenderUtil.drawSmoothBorder(context, x + 8, y + PANEL_H - 28, RAIL_W - 16, 19, 5, ColorEngine.BORDER_SUBTLE);
        context.drawTextWithShadow(this.textRenderer, scaleLbl, x + 15, y + PANEL_H - 22, ColorEngine.TEXT_MUTED);

        // Верхняя панель заголовка + строка поиска справа сверху
        int mainX = x + RAIL_W + 12;
        int mainW = PANEL_W - RAIL_W - 24;

        String headerTitle = searchQuery.isEmpty() ? selectedCategory.subtitle : ("Поиск: " + searchQuery);
        context.drawTextWithShadow(this.textRenderer, headerTitle, mainX, y + 14, ColorEngine.TEXT_MAIN);

        int searchW = 135;
        int searchX = x + PANEL_W - searchW - 12;
        int searchY = y + 9;
        RenderUtil.drawSmoothRect(context, searchX, searchY, searchW, 19, 6, ColorEngine.BG_CARD);
        RenderUtil.drawSmoothBorder(context, searchX, searchY, searchW, 19, 6, searchFocused ? accent : ColorEngine.BORDER_SUBTLE);
        String disp = searchQuery.isEmpty() ? (searchFocused ? "|" : "Search...") : (searchQuery + (searchFocused ? "|" : ""));
        context.drawTextWithShadow(this.textRenderer, disp, searchX + 8, searchY + 6, searchQuery.isEmpty() ? 0xFF4B5563 : ColorEngine.TEXT_MAIN);

        context.fill(mainX, y + HEADER_H, x + PANEL_W - 12, y + HEADER_H + 1, ColorEngine.BORDER_SUBTLE);

        // Основная рабочая область
        int contentY = y + HEADER_H + 8;
        int contentH = PANEL_H - HEADER_H - 16;

        if (selectedCategory == Category.COLORS && searchQuery.isEmpty()) {
            renderColorsPanel(context, mainX, contentY, mainW, mX, mY);
        } else {
            int scX1 = (int) (guiX + (mainX - guiX) * guiScale * openAnim);
            int scY1 = (int) (guiY + (contentY - guiY) * guiScale * openAnim);
            int scX2 = (int) (guiX + (mainX + mainW - guiX) * guiScale * openAnim);
            int scY2 = (int) (guiY + (contentY + contentH - guiY) * guiScale * openAnim);

            context.enableScissor(Math.max(0, scX1), Math.max(0, scY1), Math.max(0, scX2), Math.max(0, scY2));
            renderModuleColumns(context, mainX, contentY - (int) scrollY, mainW, mX, mY);
            context.disableScissor();
        }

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
        int h = 36;
        if (mod.hasModes()) {
            int rows = (mod.getModes().size() + 2) / 3;
            h += rows * 17 + 4;
        }
        if (mod instanceof ViewModelModule) {
            h += 90;
        }
        return h;
    }

    private void renderModuleColumns(DrawContext context, int x, int startY, int totalW, double mX, double mY) {
        List<Module> list = getDisplayedModules();
        int colGap = 9;
        int colW = (totalW - colGap) / 2;
        int[] colY = {startY, startY};
        int accent = ColorEngine.getUiColor();

        for (Module mod : list) {
            int col = (colY[0] <= colY[1]) ? 0 : 1;
            int cx = x + col * (colW + colGap);
            int cy = colY[col];
            int ch = getCardHeight(mod);

            boolean hov = isHovered(mX, mY, cx, cy, colW, ch);
            RenderUtil.drawSmoothRect(context, cx, cy, colW, ch, 7, hov ? ColorEngine.BG_CARD_HOVER : ColorEngine.BG_CARD);
            RenderUtil.drawSmoothBorder(context, cx, cy, colW, ch, 7, mod.isEnabled() ? ColorEngine.withAlpha(accent, 145) : ColorEngine.BORDER_SUBTLE);

            context.drawTextWithShadow(this.textRenderer, mod.getName(), cx + 9, cy + 8, mod.isEnabled() ? ColorEngine.TEXT_MAIN : 0xFFCBD5E1);
            RenderUtil.drawModernToggle(context, cx + colW - 32, cy + 7, mod.isEnabled(), accent);

            String desc = mod.getDescription();
            if (this.textRenderer.getWidth(desc) > colW - 18) {
                desc = this.textRenderer.trimToWidth(desc, colW - 24) + "..";
            }
            context.drawTextWithShadow(this.textRenderer, desc, cx + 9, cy + 21, ColorEngine.TEXT_MUTED);

            int innerY = cy + 35;

            if (mod.hasModes()) {
                int px = cx + 9;
                int py = innerY;
                for (String mName : mod.getModes()) {
                    int pw = this.textRenderer.getWidth(mName) + 10;
                    if (px + pw > cx + colW - 7) {
                        px = cx + 9;
                        py += 17;
                    }
                    boolean activeMode = mName.equals(mod.getCurrentMode());
                    int pBg = activeMode ? ColorEngine.withAlpha(accent, 52) : ColorEngine.BG_PILL;
                    int pBorder = activeMode ? accent : ColorEngine.BORDER_SUBTLE;
                    RenderUtil.drawSmoothRect(context, px, py, pw, 14, 4, pBg);
                    RenderUtil.drawSmoothBorder(context, px, py, pw, 14, 4, pBorder);
                    context.drawTextWithShadow(this.textRenderer, mName, px + 5, py + 3, activeMode ? 0xFFFFFFFF : ColorEngine.TEXT_MUTED);
                    px += pw + 4;
                }
                innerY = py + 19;
            }

            if (mod instanceof ViewModelModule) {
                drawInlineSlider(context, cx + 9, innerY, colW - 18, "Hand X", String.format("%.2f", ViewModelModule.handX), ViewModelModule.handX + 0.5f, accent);
                drawInlineSlider(context, cx + 9, innerY + 21, colW - 18, "Hand Y", String.format("%.2f", ViewModelModule.handY), ViewModelModule.handY + 0.5f, accent);
                drawInlineSlider(context, cx + 9, innerY + 42, colW - 18, "Hand Z", String.format("%.2f", ViewModelModule.handZ), ViewModelModule.handZ + 0.5f, accent);
                drawInlineSlider(context, cx + 9, innerY + 63, colW - 18, "Scale", String.format("%.2f", ViewModelModule.handScale), (ViewModelModule.handScale - 0.4f) / 0.8f, accent);
            }

            colY[col] += ch + 8;
        }
    }

    private void drawInlineSlider(DrawContext context, int x, int y, int w, String label, String val, float norm, int accent) {
        context.drawTextWithShadow(this.textRenderer, label, x, y, ColorEngine.TEXT_MUTED);
        context.drawTextWithShadow(this.textRenderer, val, x + w - this.textRenderer.getWidth(val), y, ColorEngine.TEXT_MAIN);
        RenderUtil.drawModernSlider(context, x, y + 10, w, norm, accent);
    }

    private void renderColorsPanel(DrawContext context, int x, int y, int w, double mX, double mY) {
        int accent = ColorEngine.getUiColor();
        int colGap = 8;
        int colW = (w - colGap) / 2;

        // 5 независимых каналов цвета в аккуратной сетке
        drawColorChannel(context, x, y, colW, "3D Шляпы и Крылья", ColorEngine.getHatColor(), ColorEngine.hatHue, ColorEngine.hatWhiteMode, true);
        drawColorChannel(context, x + colW + colGap, y, colW, "3D Керамбит", ColorEngine.getKarambitColor(), ColorEngine.karambitHue, false, false);

        drawColorChannel(context, x, y + 48, colW, "Обводка TargetESP", ColorEngine.getEspColor(), ColorEngine.espHue, false, false);
        drawColorChannel(context, x + colW + colGap, y + 48, colW, "Меню и HUD", ColorEngine.getUiColor(), ColorEngine.uiHue, ColorEngine.uiWhiteMode, true);

        drawColorChannel(context, x, y + 96, w, "3D Небо, туман и шлейф", ColorEngine.getWorldColor(), ColorEngine.worldHue, false, false);

        // Яркость свечения
        context.drawTextWithShadow(this.textRenderer, "Яркость 3D свечения: " + Math.round(ColorEngine.glowIntensity * 100) + "%", x, y + 148, ColorEngine.TEXT_MUTED);
        RenderUtil.drawModernSlider(context, x, y + 160, w, (ColorEngine.glowIntensity - 0.2f) / 0.8f, accent);

        // Пресеты
        context.drawTextWithShadow(this.textRenderer, "Строгие пресеты для всего клиента:", x, y + 180, ColorEngine.TEXT_MUTED);
        String[] presets = {"Ice White", "Ice Blue", "Slate Violet", "Crimson", "Emerald", "Gold"};
        int px = x;
        for (String pr : presets) {
            int pw = this.textRenderer.getWidth(pr) + 12;
            boolean hov = isHovered(mX, mY, px, y + 194, pw, 20);
            RenderUtil.drawSmoothRect(context, px, y + 194, pw, 20, 5, hov ? ColorEngine.BG_CARD_HOVER : ColorEngine.BG_CARD);
            RenderUtil.drawSmoothBorder(context, px, y + 194, pw, 20, 5, hov ? accent : ColorEngine.BORDER_SUBTLE);
            context.drawTextWithShadow(this.textRenderer, pr, px + 6, y + 200, ColorEngine.TEXT_MAIN);
            px += pw + 5;
        }
    }

    private void drawColorChannel(DrawContext context, int x, int y, int w, String label, int previewColor, float hue, boolean isWhite, boolean hasWhiteBtn) {
        RenderUtil.drawSmoothRect(context, x, y, w, 42, 6, ColorEngine.BG_CARD);
        RenderUtil.drawSmoothBorder(context, x, y, w, 42, 6, ColorEngine.BORDER_SUBTLE);

        RenderUtil.drawSmoothRect(context, x + 8, y + 7, 10, 10, 3, previewColor);
        context.drawTextWithShadow(this.textRenderer, label, x + 22, y + 8, ColorEngine.TEXT_MAIN);

        if (hasWhiteBtn) {
            int bx = x + w - 42;
            RenderUtil.drawSmoothRect(context, bx, y + 6, 34, 12, 4, isWhite ? 0xFFE2E8F0 : ColorEngine.BG_PILL);
            context.drawTextWithShadow(this.textRenderer, "White", bx + 4, y + 8, isWhite ? 0xFF0A0A0E : ColorEngine.TEXT_MUTED);
        }

        RenderUtil.drawHueBar(context, x + 8, y + 24, w - 16, 10);
        int knobX = x + 8 + (int) (hue * (w - 20));
        RenderUtil.drawSmoothRect(context, knobX, y + 22, 4, 14, 2, 0xFFFFFFFF);
    }

    private void updateSlider(double mX) {
        int mainX = guiX + RAIL_W + 12;
        int mainW = PANEL_W - RAIL_W - 24;
        int colGap = 8;
        int colW = (mainW - colGap) / 2;

        if (activeSlider.startsWith("color_")) {
            switch (activeSlider) {
                case "color_hat" -> ColorEngine.setHatHue((float) ((mX - (mainX + 8)) / (colW - 16)));
                case "color_karambit" -> ColorEngine.setKarambitHue((float) ((mX - (mainX + colW + colGap + 8)) / (colW - 16)));
                case "color_esp" -> ColorEngine.setEspHue((float) ((mX - (mainX + 8)) / (colW - 16)));
                case "color_ui" -> ColorEngine.setUiHue((float) ((mX - (mainX + colW + colGap + 8)) / (colW - 16)));
                case "color_world" -> ColorEngine.setWorldHue((float) ((mX - (mainX + 8)) / (mainW - 16)));
                case "color_glow" -> ColorEngine.glowIntensity = 0.2f + (float) Math.max(0.0, Math.min(1.0, (mX - mainX) / mainW)) * 0.8f;
            }
            return;
        }

        int mColGap = 9;
        int mColW = (mainW - mColGap) / 2;
        int col = activeSlider.endsWith("_1") ? 1 : 0;
        int sliderX = mainX + col * (mColW + mColGap) + 9;
        float norm = (float) Math.max(0.0, Math.min(1.0, (mX - sliderX) / (mColW - 18)));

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

        int mainX = x + RAIL_W + 12;
        int mainW = PANEL_W - RAIL_W - 24;
        int searchW = 135;
        int searchX = x + PANEL_W - searchW - 12;
        int searchY = y + 9;

        searchFocused = isHovered(mX, mY, searchX, searchY, searchW, 19);
        if (searchFocused) return true;

        if (button == 0) {
            if (isHovered(mX, mY, x + 8, y + PANEL_H - 28, RAIL_W - 16, 19)) {
                guiScale = (guiScale >= 1.14f) ? 0.85f : (guiScale + 0.15f);
                ConfigManager.save();
                return true;
            }
            int catY = y + 40;
            for (Category cat : Category.values()) {
                if (isHovered(mX, mY, x + 7, catY, RAIL_W - 14, 26)) {
                    selectedCategory = cat;
                    searchQuery = "";
                    scrollY = 0;
                    return true;
                }
                catY += 30;
            }
            if (isHovered(mX, mY, x, y, PANEL_W - searchW - 20, HEADER_H)) {
                dragging = true;
                dragOffX = (int) (mouseX - guiX);
                dragOffY = (int) (mouseY - guiY);
                return true;
            }
        }

        int contentY = y + HEADER_H + 8;

        if (selectedCategory == Category.COLORS && searchQuery.isEmpty() && button == 0) {
            int colGap = 8;
            int colW = (mainW - colGap) / 2;

            if (isHovered(mX, mY, mainX + colW - 42, contentY + 6, 34, 12)) { ColorEngine.hatWhiteMode = !ColorEngine.hatWhiteMode; ConfigManager.save(); return true; }
            if (isHovered(mX, mY, mainX + colW + colGap + colW - 42, contentY + 54, 34, 12)) { ColorEngine.uiWhiteMode = !ColorEngine.uiWhiteMode; ConfigManager.save(); return true; }

            if (isHovered(mX, mY, mainX + 8, contentY + 22, colW - 16, 14)) { activeSlider = "color_hat"; updateSlider(mX); return true; }
            if (isHovered(mX, mY, mainX + colW + colGap + 8, contentY + 22, colW - 16, 14)) { activeSlider = "color_karambit"; updateSlider(mX); return true; }
            if (isHovered(mX, mY, mainX + 8, contentY + 70, colW - 16, 14)) { activeSlider = "color_esp"; updateSlider(mX); return true; }
            if (isHovered(mX, mY, mainX + colW + colGap + 8, contentY + 70, colW - 16, 14)) { activeSlider = "color_ui"; updateSlider(mX); return true; }
            if (isHovered(mX, mY, mainX + 8, contentY + 118, mainW - 16, 14)) { activeSlider = "color_world"; updateSlider(mX); return true; }
            if (isHovered(mX, mY, mainX, contentY + 158, mainW, 12)) { activeSlider = "color_glow"; updateSlider(mX); return true; }

            String[] presets = {"Ice White", "Ice Blue", "Slate Violet", "Crimson", "Emerald", "Gold"};
            int px = mainX;
            for (String pr : presets) {
                int pw = this.textRenderer.getWidth(pr) + 12;
                if (isHovered(mX, mY, px, contentY + 194, pw, 20)) {
                    ColorEngine.applyStrictPreset(pr);
                    ConfigManager.save();
                    return true;
                }
                px += pw + 5;
            }
            return true;
        }

        List<Module> list = getDisplayedModules();
        int colGap = 9;
        int colW = (mainW - colGap) / 2;
        int[] colY = {contentY - (int) scrollY, contentY - (int) scrollY};

        for (Module mod : list) {
            int col = (colY[0] <= colY[1]) ? 0 : 1;
            int cx = mainX + col * (colW + colGap);
            int cy = colY[col];
            int ch = getCardHeight(mod);

            if (isHovered(mX, mY, cx, cy, colW, ch)) {
                int innerY = cy + 35;
                if (mod.hasModes() && button == 0) {
                    int px = cx + 9;
                    int py = innerY;
                    List<String> modes = mod.getModes();
                    for (int mi = 0; mi < modes.size(); mi++) {
                        int pw = this.textRenderer.getWidth(modes.get(mi)) + 10;
                        if (px + pw > cx + colW - 7) {
                            px = cx + 9;
                            py += 17;
                        }
                        if (isHovered(mX, mY, px, py, pw, 14)) {
                            mod.setModeIndex(mi);
                            ConfigManager.save();
                            return true;
                        }
                        px += pw + 4;
                    }
                    innerY = py + 19;
                }

                if (mod instanceof ViewModelModule && button == 0) {
                    if (isHovered(mX, mY, cx + 9, innerY + 8, colW - 18, 11)) { activeSlider = "handX_" + col; updateSlider(mX); return true; }
                    if (isHovered(mX, mY, cx + 9, innerY + 29, colW - 18, 11)) { activeSlider = "handY_" + col; updateSlider(mX); return true; }
                    if (isHovered(mX, mY, cx + 9, innerY + 50, colW - 18, 11)) { activeSlider = "handZ_" + col; updateSlider(mX); return true; }
                    if (isHovered(mX, mY, cx + 9, innerY + 71, colW - 18, 11)) { activeSlider = "handS_" + col; updateSlider(mX); return true; }
                }

                if (button == 0 && mY <= cy + 34) {
                    mod.toggle();
                    ConfigManager.save();
                    return true;
                } else if (button == 1 && mod.hasModes()) {
                    mod.cycleMode();
                    ConfigManager.save();
                    return true;
                }
            }
            colY[col] += ch + 8;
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
