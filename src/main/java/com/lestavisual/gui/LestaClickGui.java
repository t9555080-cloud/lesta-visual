package com.lestavisual.gui;

import com.lestavisual.config.ConfigManager;
import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.module.ModuleManager;
import com.lestavisual.module.impl.camera.ViewModelModule;
import com.lestavisual.module.impl.wear3d.KarambitModule;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.render.UiFont;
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
    private float catIndicatorY = 0.0f;
    private float scrollCurrent = 0.0f;
    private float scrollTarget = 0.0f;
    private String activeSlider = null;

    private String searchQuery = "";
    private boolean searchFocused = false;

    private static final int PANEL_W = 540;
    private static final int PANEL_H = 350;
    private static final int RAIL_W = 112;
    private static final int HEADER_H = 42;

    public LestaClickGui() {
        super(Text.literal("Lesta Visual"));
    }

    @Override
    protected void init() {
        openAnim = 0.90f;
        if (guiX == -1 || guiY == -1) {
            guiX = (this.width - PANEL_W) / 2;
            guiY = (this.height - PANEL_H) / 2;
        }
        catIndicatorY = selectedCategory.ordinal() * 32f;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x88030408);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        openAnim += (1.0f - openAnim) * 0.25f;
        scrollCurrent += (scrollTarget - scrollCurrent) * 0.25f;

        float targetCatY = selectedCategory.ordinal() * 32f;
        catIndicatorY += (targetCatY - catIndicatorY) * 0.24f;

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

        // 1. Главный корпус окна в стиле Delta (гладкий карбон + стекло)
        RenderUtil.drawDeltaWindow(context, x, y, PANEL_W, PANEL_H, accent);

        // 2. Левая навигационная панель (Navigation Rail)
        RenderUtil.drawSmoothRect(context, x + 1, y + 1, RAIL_W, PANEL_H - 2, 9, ColorEngine.BG_RAIL);
        context.fill(x + RAIL_W, y + 10, x + RAIL_W + 1, y + PANEL_H - 10, ColorEngine.BORDER_SUBTLE);

        // Брендинг клиента
        RenderUtil.drawSmoothRect(context, x + 13, y + 13, 20, 20, 6, ColorEngine.withAlpha(accent, 38));
        RenderUtil.drawSmoothBorder(context, x + 13, y + 13, 20, 20, 6, accent);
        UiFont.drawCentered(context, this.textRenderer, "L", UiFont.BOLD, x + 23, y + 18, accent);

        UiFont.drawBold(context, this.textRenderer, "LESTA", x + 39, y + 13, ColorEngine.TEXT_MAIN);
        UiFont.drawSmall(context, this.textRenderer, "Visual v8.0", x + 39, y + 24, ColorEngine.TEXT_MUTED);

        // Плавно скользящая подложка активной категории
        if (searchQuery.isEmpty()) {
            int indY = y + 48 + Math.round(catIndicatorY);
            RenderUtil.drawSmoothRect(context, x + 9, indY, RAIL_W - 18, 27, 7, ColorEngine.withAlpha(accent, 34));
            RenderUtil.drawSmoothBorder(context, x + 9, indY, RAIL_W - 18, 27, 7, ColorEngine.withAlpha(accent, 140));
            RenderUtil.drawSmoothRect(context, x + 12, indY + 7, 2, 13, 1, accent);
        }

        // Список категорий с векторными иконками
        int catY = y + 48;
        for (Category cat : Category.values()) {
            boolean sel = (cat == selectedCategory && searchQuery.isEmpty());
            boolean hov = isHovered(mX, mY, x + 9, catY, RAIL_W - 18, 27);
            if (!sel && hov) {
                RenderUtil.drawSmoothRect(context, x + 9, catY, RAIL_W - 18, 27, 7, 0xFF11131C);
            }
            int iconCol = sel ? accent : (hov ? ColorEngine.TEXT_SECOND : ColorEngine.TEXT_MUTED);
            RenderUtil.drawCategoryIcon(context, x + 18, catY + 9, cat.ordinal(), iconCol);
            UiFont.drawRegular(context, this.textRenderer, cat.label, x + 33, catY + 9, sel ? ColorEngine.TEXT_MAIN : (hov ? ColorEngine.TEXT_SECOND : ColorEngine.TEXT_MUTED));
            catY += 32;
        }

        // Нижняя кнопка масштаба в сайдбаре
        String scaleLbl = "Масштаб: " + Math.round(guiScale * 100) + "%";
        boolean sHov = isHovered(mX, mY, x + 10, y + PANEL_H - 30, RAIL_W - 20, 20);
        RenderUtil.drawSmoothRect(context, x + 10, y + PANEL_H - 30, RAIL_W - 20, 20, 6, sHov ? ColorEngine.BG_CARD_HOVER : ColorEngine.BG_CARD);
        RenderUtil.drawSmoothBorder(context, x + 10, y + PANEL_H - 30, RAIL_W - 20, 20, 6, sHov ? accent : ColorEngine.BORDER_SUBTLE);
        UiFont.drawCentered(context, this.textRenderer, scaleLbl, UiFont.SMALL, x + RAIL_W / 2, y + PANEL_H - 24, ColorEngine.TEXT_SECOND);

        // 3. Верхняя шапка рабочей зоны + поиск
        int mainX = x + RAIL_W + 14;
        int mainW = PANEL_W - RAIL_W - 28;

        String title = searchQuery.isEmpty() ? selectedCategory.label : "Результаты поиска";
        String sub = searchQuery.isEmpty() ? selectedCategory.subtitle : ("Запрос: " + searchQuery);
        UiFont.drawBold(context, this.textRenderer, title, mainX, y + 10, ColorEngine.TEXT_MAIN);
        UiFont.drawSmall(context, this.textRenderer, sub, mainX, y + 23, ColorEngine.TEXT_MUTED);

        int searchW = 148;
        int searchX = x + PANEL_W - searchW - 14;
        int searchY = y + 11;
        RenderUtil.drawSmoothRect(context, searchX, searchY, searchW, 21, 7, ColorEngine.BG_CARD);
        RenderUtil.drawSmoothBorder(context, searchX, searchY, searchW, 21, 7, searchFocused ? accent : ColorEngine.BORDER_SUBTLE);
        String disp = searchQuery.isEmpty() ? (searchFocused ? "|" : "Поиск модулей...") : (searchQuery + (searchFocused ? "|" : ""));
        UiFont.drawSmall(context, this.textRenderer, UiFont.trim(this.textRenderer, disp, UiFont.SMALL, searchW - 18),
                searchX + 9, searchY + 6, searchQuery.isEmpty() ? 0xFF566075 : ColorEngine.TEXT_MAIN);

        context.fill(mainX, y + HEADER_H, x + PANEL_W - 14, y + HEADER_H + 1, ColorEngine.BORDER_SUBTLE);

        // 4. Содержимое выбранной вкладки
        int contentY = y + HEADER_H + 10;
        int contentH = PANEL_H - HEADER_H - 18;

        if (selectedCategory == Category.COLORS && searchQuery.isEmpty()) {
            renderColorsPanel(context, mainX, contentY, mainW, mX, mY);
        } else {
            int scX1 = (int) (guiX + (mainX - guiX) * guiScale * openAnim);
            int scY1 = (int) (guiY + (contentY - guiY) * guiScale * openAnim);
            int scX2 = (int) (guiX + (mainX + mainW - guiX) * guiScale * openAnim);
            int scY2 = (int) (guiY + (contentY + contentH - guiY) * guiScale * openAnim);

            context.enableScissor(Math.max(0, scX1), Math.max(0, scY1), Math.max(0, scX2), Math.max(0, scY2));
            renderModuleColumns(context, mainX, contentY - Math.round(scrollCurrent), mainW, mX, mY);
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

    private int getCardHeight(Module mod, int colW) {
        int h = 40;
        if (mod.hasModes()) {
            int px = 10;
            int rows = 1;
            for (String mName : mod.getModes()) {
                int pw = UiFont.width(this.textRenderer, mName, UiFont.SMALL) + 12;
                if (px + pw > colW - 8 && px > 10) {
                    px = 10;
                    rows++;
                }
                px += pw + 4;
            }
            h += rows * 19 + 4;
        }
        if (mod instanceof ViewModelModule) h += 92;
        if (mod instanceof KarambitModule) h += 46;
        return h;
    }

    private void renderModuleColumns(DrawContext context, int x, int startY, int totalW, double mX, double mY) {
        List<Module> list = getDisplayedModules();
        int colGap = 10;
        int colW = (totalW - colGap) / 2;
        int[] colY = {startY, startY};
        int accent = ColorEngine.getUiColor();

        if (list.isEmpty()) {
            UiFont.drawRegular(context, this.textRenderer, "Модули по запросу не найдены", x + 4, startY + 6, ColorEngine.TEXT_MUTED);
            return;
        }

        for (Module mod : list) {
            int col = (colY[0] <= colY[1]) ? 0 : 1;
            int cx = x + col * (colW + colGap);
            int cy = colY[col];
            int ch = getCardHeight(mod, colW);

            boolean hov = isHovered(mX, mY, cx, cy, colW, ch);
            RenderUtil.drawDeltaCard(context, cx, cy, colW, ch, hov, mod.isEnabled(), accent);

            // Заголовок и плавный тумблер
            UiFont.drawBold(context, this.textRenderer, mod.getName(), cx + 10, cy + 8, mod.isEnabled() ? ColorEngine.TEXT_MAIN : ColorEngine.TEXT_SECOND);
            float tAnim = mod.updateToggleAnim();
            RenderUtil.drawAnimatedToggle(context, cx + colW - 35, cy + 7, tAnim, accent);

            // Описание в чистом мелком векторном шрифте
            String desc = UiFont.trim(this.textRenderer, mod.getDescription(), UiFont.SMALL, colW - 20);
            UiFont.drawSmall(context, this.textRenderer, desc, cx + 10, cy + 23, ColorEngine.TEXT_MUTED);

            int innerY = cy + 38;

            // Встроенные чипы режимов
            if (mod.hasModes()) {
                int px = cx + 10;
                int py = innerY;
                for (String mName : mod.getModes()) {
                    int pw = UiFont.width(this.textRenderer, mName, UiFont.SMALL) + 12;
                    if (px + pw > cx + colW - 8 && px > cx + 10) {
                        px = cx + 10;
                        py += 19;
                    }
                    boolean activeMode = mName.equals(mod.getCurrentMode());
                    int pBg = activeMode ? ColorEngine.withAlpha(accent, 48) : ColorEngine.BG_PILL;
                    int pBorder = activeMode ? accent : ColorEngine.BORDER_SUBTLE;
                    RenderUtil.drawSmoothRect(context, px, py, pw, 15, 5, pBg);
                    RenderUtil.drawSmoothBorder(context, px, py, pw, 15, 5, pBorder);
                    UiFont.drawSmall(context, this.textRenderer, mName, px + 6, py + 3, activeMode ? 0xFFFFFFFF : ColorEngine.TEXT_MUTED);
                    px += pw + 4;
                }
                innerY = py + 21;
            }

            // Ползунок размера и кнопка прокрутки для 3D-керамбита
            if (mod instanceof KarambitModule) {
                drawInlineSlider(context, cx + 10, innerY, colW - 20, "Размер ножа",
                        Math.round(KarambitModule.karambitScale * 100) + "%",
                        (KarambitModule.karambitScale - 0.6f) / 0.8f, accent);
                boolean bHov = isHovered(mX, mY, cx + 10, innerY + 23, colW - 20, 17);
                RenderUtil.drawSmoothRect(context, cx + 10, innerY + 23, colW - 20, 17, 5, bHov ? ColorEngine.withAlpha(accent, 45) : ColorEngine.BG_PILL);
                RenderUtil.drawSmoothBorder(context, cx + 10, innerY + 23, colW - 20, 17, 5, bHov ? accent : ColorEngine.BORDER_SUBTLE);
                UiFont.drawCentered(context, this.textRenderer, "Прокрутить керамбит (R)", UiFont.SMALL, cx + colW / 2, innerY + 27, ColorEngine.TEXT_MAIN);
            }

            // Ползунки положения рук для ViewModel
            if (mod instanceof ViewModelModule) {
                drawInlineSlider(context, cx + 10, innerY, colW - 20, "Сдвиг X", String.format("%.2f", ViewModelModule.handX), ViewModelModule.handX + 0.5f, accent);
                drawInlineSlider(context, cx + 10, innerY + 22, colW - 20, "Сдвиг Y", String.format("%.2f", ViewModelModule.handY), ViewModelModule.handY + 0.5f, accent);
                drawInlineSlider(context, cx + 10, innerY + 44, colW - 20, "Сдвиг Z", String.format("%.2f", ViewModelModule.handZ), ViewModelModule.handZ + 0.5f, accent);
                drawInlineSlider(context, cx + 10, innerY + 66, colW - 20, "Размер рук", String.format("%.2f", ViewModelModule.handScale), (ViewModelModule.handScale - 0.4f) / 0.8f, accent);
            }

            colY[col] += ch + 9;
        }
    }

    private void drawInlineSlider(DrawContext context, int x, int y, int w, String label, String val, float norm, int accent) {
        UiFont.drawSmall(context, this.textRenderer, label, x, y, ColorEngine.TEXT_MUTED);
        int vw = UiFont.width(this.textRenderer, val, UiFont.SMALL);
        UiFont.drawSmall(context, this.textRenderer, val, x + w - vw, y, ColorEngine.TEXT_MAIN);
        RenderUtil.drawModernSlider(context, x, y + 10, w, norm, accent);
    }

    private void renderColorsPanel(DrawContext context, int x, int y, int w, double mX, double mY) {
        int accent = ColorEngine.getUiColor();
        int colGap = 10;
        int colW = (w - colGap) / 2;

        drawColorChannel(context, x, y, colW, "3D-шляпы и крылья", ColorEngine.getHatColor(), ColorEngine.hatHue, ColorEngine.hatWhiteMode, true);
        drawColorChannel(context, x + colW + colGap, y, colW, "3D-керамбит", ColorEngine.getKarambitColor(), ColorEngine.karambitHue, false, false);

        drawColorChannel(context, x, y + 52, colW, "Обводка TargetESP", ColorEngine.getEspColor(), ColorEngine.espHue, false, false);
        drawColorChannel(context, x + colW + colGap, y + 52, colW, "Меню и HUD", ColorEngine.getUiColor(), ColorEngine.uiHue, ColorEngine.uiWhiteMode, true);

        drawColorChannel(context, x, y + 104, w, "3D-небо, туман и шлейф", ColorEngine.getWorldColor(), ColorEngine.worldHue, false, false);

        // Яркость свечения
        UiFont.drawSmall(context, this.textRenderer, "Яркость 3D-свечения: " + Math.round(ColorEngine.glowIntensity * 100) + "%", x, y + 160, ColorEngine.TEXT_MUTED);
        RenderUtil.drawModernSlider(context, x, y + 172, w, (ColorEngine.glowIntensity - 0.2f) / 0.8f, accent);

        // Строгие пресеты без радуги
        UiFont.drawSmall(context, this.textRenderer, "Строгие пресеты для всего клиента:", x, y + 194, ColorEngine.TEXT_MUTED);
        String[] presets = {"Белый", "Небесный", "Фиолет", "Алый", "Изумруд", "Золото"};
        int px = x;
        for (String pr : presets) {
            int pw = UiFont.width(this.textRenderer, pr, UiFont.SMALL) + 14;
            boolean hov = isHovered(mX, mY, px, y + 208, pw, 21);
            RenderUtil.drawSmoothRect(context, px, y + 208, pw, 21, 6, hov ? ColorEngine.BG_CARD_HOVER : ColorEngine.BG_CARD);
            RenderUtil.drawSmoothBorder(context, px, y + 208, pw, 21, 6, hov ? accent : ColorEngine.BORDER_SUBTLE);
            UiFont.drawSmall(context, this.textRenderer, pr, px + 7, y + 214, ColorEngine.TEXT_MAIN);
            px += pw + 6;
        }
    }

    private void drawColorChannel(DrawContext context, int x, int y, int w, String label, int previewColor, float hue, boolean isWhite, boolean hasWhiteBtn) {
        RenderUtil.drawDeltaCard(context, x, y, w, 44, false, false, previewColor);
        RenderUtil.drawSmoothRect(context, x + 9, y + 8, 10, 10, 3, previewColor);
        UiFont.drawRegular(context, this.textRenderer, label, x + 24, y + 8, ColorEngine.TEXT_MAIN);

        if (hasWhiteBtn) {
            int bx = x + w - 48;
            RenderUtil.drawSmoothRect(context, bx, y + 7, 40, 13, 4, isWhite ? 0xFFE2E8F0 : ColorEngine.BG_PILL);
            UiFont.drawCentered(context, this.textRenderer, "Белый", UiFont.SMALL, bx + 20, y + 9, isWhite ? 0xFF0A0A0E : ColorEngine.TEXT_MUTED);
        }

        RenderUtil.drawHueBar(context, x + 9, y + 26, w - 18, 10);
        int knobX = x + 9 + (int) (hue * (w - 22));
        RenderUtil.drawSmoothRect(context, knobX, y + 24, 4, 14, 2, 0xFFFFFFFF);
    }

    private void updateSlider(double mX) {
        int mainX = guiX + RAIL_W + 14;
        int mainW = PANEL_W - RAIL_W - 28;
        int colGap = 10;
        int colW = (mainW - colGap) / 2;

        if (activeSlider.startsWith("color_")) {
            switch (activeSlider) {
                case "color_hat" -> ColorEngine.setHatHue((float) ((mX - (mainX + 9)) / (colW - 18)));
                case "color_karambit" -> ColorEngine.setKarambitHue((float) ((mX - (mainX + colW + colGap + 9)) / (colW - 18)));
                case "color_esp" -> ColorEngine.setEspHue((float) ((mX - (mainX + 9)) / (colW - 18)));
                case "color_ui" -> ColorEngine.setUiHue((float) ((mX - (mainX + colW + colGap + 9)) / (colW - 18)));
                case "color_world" -> ColorEngine.setWorldHue((float) ((mX - (mainX + 9)) / (mainW - 18)));
                case "color_glow" -> ColorEngine.glowIntensity = 0.2f + (float) Math.max(0.0, Math.min(1.0, (mX - mainX) / mainW)) * 0.8f;
            }
            return;
        }

        int col = activeSlider.endsWith("_1") ? 1 : 0;
        int sliderX = mainX + col * (colW + colGap) + 10;
        float norm = (float) Math.max(0.0, Math.min(1.0, (mX - sliderX) / (colW - 20)));

        if (activeSlider.startsWith("kScale")) KarambitModule.karambitScale = 0.6f + norm * 0.8f;
        else if (activeSlider.startsWith("handX")) ViewModelModule.handX = norm - 0.5f;
        else if (activeSlider.startsWith("handY")) ViewModelModule.handY = norm - 0.5f;
        else if (activeSlider.startsWith("handZ")) ViewModelModule.handZ = norm - 0.5f;
        else if (activeSlider.startsWith("handS")) ViewModelModule.handScale = 0.4f + norm * 0.8f;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = guiX, y = guiY;
        double mX = (mouseX - guiX) / guiScale + guiX;
        double mY = (mouseY - guiY) / guiScale + guiY;

        int mainX = x + RAIL_W + 14;
        int mainW = PANEL_W - RAIL_W - 28;
        int searchW = 148;
        int searchX = x + PANEL_W - searchW - 14;
        int searchY = y + 11;

        searchFocused = isHovered(mX, mY, searchX, searchY, searchW, 21);
        if (searchFocused) return true;

        if (button == 0) {
            if (isHovered(mX, mY, x + 10, y + PANEL_H - 30, RAIL_W - 20, 20)) {
                guiScale = (guiScale >= 1.14f) ? 0.85f : (guiScale + 0.15f);
                ConfigManager.save();
                return true;
            }
            int catY = y + 48;
            for (Category cat : Category.values()) {
                if (isHovered(mX, mY, x + 9, catY, RAIL_W - 18, 27)) {
                    selectedCategory = cat;
                    searchQuery = "";
                    scrollTarget = 0;
                    return true;
                }
                catY += 32;
            }
            if (isHovered(mX, mY, x, y, PANEL_W - searchW - 20, HEADER_H)) {
                dragging = true;
                dragOffX = (int) (mouseX - guiX);
                dragOffY = (int) (mouseY - guiY);
                return true;
            }
        }

        int contentY = y + HEADER_H + 10;

        if (selectedCategory == Category.COLORS && searchQuery.isEmpty() && button == 0) {
            int colGap = 10;
            int colW = (mainW - colGap) / 2;

            if (isHovered(mX, mY, mainX + colW - 48, contentY + 7, 40, 13)) { ColorEngine.hatWhiteMode = !ColorEngine.hatWhiteMode; ConfigManager.save(); return true; }
            if (isHovered(mX, mY, mainX + colW + colGap + colW - 48, contentY + 59, 40, 13)) { ColorEngine.uiWhiteMode = !ColorEngine.uiWhiteMode; ConfigManager.save(); return true; }

            if (isHovered(mX, mY, mainX + 9, contentY + 24, colW - 18, 14)) { activeSlider = "color_hat"; updateSlider(mX); return true; }
            if (isHovered(mX, mY, mainX + colW + colGap + 9, contentY + 24, colW - 18, 14)) { activeSlider = "color_karambit"; updateSlider(mX); return true; }
            if (isHovered(mX, mY, mainX + 9, contentY + 76, colW - 18, 14)) { activeSlider = "color_esp"; updateSlider(mX); return true; }
            if (isHovered(mX, mY, mainX + colW + colGap + 9, contentY + 76, colW - 18, 14)) { activeSlider = "color_ui"; updateSlider(mX); return true; }
            if (isHovered(mX, mY, mainX + 9, contentY + 128, mainW - 18, 14)) { activeSlider = "color_world"; updateSlider(mX); return true; }
            if (isHovered(mX, mY, mainX, contentY + 170, mainW, 12)) { activeSlider = "color_glow"; updateSlider(mX); return true; }

            String[] presets = {"Белый", "Небесный", "Фиолет", "Алый", "Изумруд", "Золото"};
            int px = mainX;
            for (String pr : presets) {
                int pw = UiFont.width(this.textRenderer, pr, UiFont.SMALL) + 14;
                if (isHovered(mX, mY, px, contentY + 208, pw, 21)) {
                    ColorEngine.applyStrictPreset(pr);
                    ConfigManager.save();
                    return true;
                }
                px += pw + 6;
            }
            return true;
        }

        List<Module> list = getDisplayedModules();
        int colGap = 10;
        int colW = (mainW - colGap) / 2;
        int[] colY = {contentY - Math.round(scrollCurrent), contentY - Math.round(scrollCurrent)};

        for (Module mod : list) {
            int col = (colY[0] <= colY[1]) ? 0 : 1;
            int cx = mainX + col * (colW + colGap);
            int cy = colY[col];
            int ch = getCardHeight(mod, colW);

            if (isHovered(mX, mY, cx, cy, colW, ch)) {
                int innerY = cy + 38;
                if (mod.hasModes() && button == 0) {
                    int px = cx + 10;
                    int py = innerY;
                    List<String> modes = mod.getModes();
                    for (int mi = 0; mi < modes.size(); mi++) {
                        int pw = UiFont.width(this.textRenderer, modes.get(mi), UiFont.SMALL) + 12;
                        if (px + pw > cx + colW - 8 && px > cx + 10) {
                            px = cx + 10;
                            py += 19;
                        }
                        if (isHovered(mX, mY, px, py, pw, 15)) {
                            mod.setModeIndex(mi);
                            ConfigManager.save();
                            return true;
                        }
                        px += pw + 4;
                    }
                    innerY = py + 21;
                }

                if (mod instanceof KarambitModule && button == 0) {
                    if (isHovered(mX, mY, cx + 10, innerY + 8, colW - 20, 12)) { activeSlider = "kScale_" + col; updateSlider(mX); return true; }
                    if (isHovered(mX, mY, cx + 10, innerY + 23, colW - 20, 17)) {
                        KarambitModule.triggerInspect();
                        if (this.client != null) this.client.setScreen(null);
                        return true;
                    }
                }

                if (mod instanceof ViewModelModule && button == 0) {
                    if (isHovered(mX, mY, cx + 10, innerY + 8, colW - 20, 11)) { activeSlider = "handX_" + col; updateSlider(mX); return true; }
                    if (isHovered(mX, mY, cx + 10, innerY + 30, colW - 20, 11)) { activeSlider = "handY_" + col; updateSlider(mX); return true; }
                    if (isHovered(mX, mY, cx + 10, innerY + 52, colW - 20, 11)) { activeSlider = "handZ_" + col; updateSlider(mX); return true; }
                    if (isHovered(mX, mY, cx + 10, innerY + 74, colW - 20, 11)) { activeSlider = "handS_" + col; updateSlider(mX); return true; }
                }

                if (button == 0 && mY <= cy + 36) {
                    mod.toggle();
                    ConfigManager.save();
                    return true;
                } else if (button == 1 && mod.hasModes()) {
                    mod.cycleMode();
                    ConfigManager.save();
                    return true;
                }
            }
            colY[col] += ch + 9;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scrollTarget = Math.max(0f, Math.min(280f, scrollTarget - (float) verticalAmount * 22f));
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
            scrollTarget = 0;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (searchFocused) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !searchQuery.isEmpty()) {
                searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
                scrollTarget = 0;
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
