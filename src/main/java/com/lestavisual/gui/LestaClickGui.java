package com.lestavisual.gui;

import com.lestavisual.config.ConfigManager;
import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.module.ModuleManager;
import com.lestavisual.module.impl.camera.ViewModelModule;
import com.lestavisual.module.impl.visuals.RangeCircleModule;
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

/**
 * Настоящий Delta-style Dropdown ClickGUI:
 * - 6 независимых вертикальных карбоновых колонок (каждая перетаскивается за шапку)
 * - Идеально гладкие OpenGL-скругления, мягкие тени и чёткий векторный шрифт Noto Sans 1:1 без мыла
 * - Ровные строки модулей одинаковой высоты + плавный аккордеон настроек по ПКМ
 * - Парящая строка поиска внизу по центру и быстрый сброс позиций колонок
 */
public class LestaClickGui extends Screen {
    public static float guiScale = 1.0f;

    private static final int COL_COUNT = Category.values().length;
    private static final float[] colX = new float[COL_COUNT];
    private static final float[] colY = new float[COL_COUNT];
    private static boolean layoutInitialized = false;

    private int draggingCol = -1;
    private float dragOffX = 0f, dragOffY = 0f;

    private float openSlide = 18f;
    private float scrollY = 0f;
    private float scrollTarget = 0f;
    private String activeSlider = null;
    private int activeSliderCol = -1;

    private String searchQuery = "";
    private boolean searchFocused = false;

    private static final int HEADER_H = 28;
    private static final int ROW_H = 22;

    public LestaClickGui() {
        super(Text.literal("Lesta Visual Delta GUI"));
    }

    private int getColWidth() {
        // Адаптивная ширина колонки, чтобы все 6 колонок идеально помещались на любом экране
        int avail = Math.max(480, this.width - 36);
        int gap = 8;
        int w = (avail - gap * (COL_COUNT - 1)) / COL_COUNT;
        return Math.max(96, Math.min(132, w));
    }

    private void resetLayout() {
        int colW = getColWidth();
        int gap = 8;
        int totalW = colW * COL_COUNT + gap * (COL_COUNT - 1);
        int startX = Math.max(10, (this.width - totalW) / 2);
        int startY = 26;
        for (int i = 0; i < COL_COUNT; i++) {
            colX[i] = startX + i * (colW + gap);
            colY[i] = startY;
        }
        scrollY = 0f;
        scrollTarget = 0f;
        layoutInitialized = true;
    }

    @Override
    protected void init() {
        openSlide = 14f;
        if (!layoutInitialized) {
            resetLayout();
        } else {
            // Если окно стало уже, поправляем уехавшие колонки
            int colW = getColWidth();
            boolean outOfBounds = false;
            for (int i = 0; i < COL_COUNT; i++) {
                if (colX[i] + colW > this.width + 20) outOfBounds = true;
            }
            if (outOfBounds) resetLayout();
        }
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Затемнённый фон без ванильного мыльного блюра Minecraft 1.21.4
        context.fill(0, 0, this.width, this.height, 0x82030408);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);

        // Плавный въезд по целым пикселям (шрифт всегда 100% чёткий, без дробного скейла!)
        openSlide += (0f - openSlide) * 0.28f;
        if (Math.abs(openSlide) < 0.25f) openSlide = 0f;

        scrollY += (scrollTarget - scrollY) * 0.25f;
        int slideInt = Math.round(openSlide);
        int scrollInt = Math.round(scrollY);

        int colW = getColWidth();
        int accent = ColorEngine.getUiColor();

        if (activeSlider != null && activeSliderCol >= 0) {
            updateSlider(mouseX, Math.round(colX[activeSliderCol]), colW);
        }

        // Рисуем все 6 вертикальных Delta-колонок
        Category[] cats = Category.values();
        for (int ci = 0; ci < cats.length; ci++) {
            Category cat = cats[ci];
            int cx = Math.round(colX[ci]);
            int cy = Math.round(colY[ci]) + slideInt - scrollInt;
            renderCategoryColumn(context, cat, ci, cx, cy, colW, mouseX, mouseY, accent);
        }

        // Парящая нижняя строка поиска Delta + кнопка сброса колонок
        renderBottomBar(context, mouseX, mouseY, accent);
    }

    private void renderCategoryColumn(DrawContext context, Category cat, int colIdx, int x, int y, int w, int mouseX, int mouseY, int accent) {
        if (cat == Category.COLORS) {
            renderColorsColumn(context, colIdx, x, y, w, mouseX, mouseY, accent);
            return;
        }

        List<Module> modules = getFilteredModules(cat);
        int bodyH = 6;
        for (Module m : modules) {
            bodyH += ROW_H;
            float exp = m.updateExpandAnim();
            if (exp > 0.01f && hasSettings(m)) {
                bodyH += Math.round(getSettingsHeight(m, w) * exp);
            }
        }
        if (modules.isEmpty()) bodyH = 26;
        int totalH = HEADER_H + bodyH;

        // 1. Корпус колонки Delta
        RenderUtil.drawDeltaColumn(context, x, y, w, totalH, accent);

        // 2. Шапка колонки
        RenderUtil.drawSmoothGradientV(context, x + 1, y + 1, w - 2, HEADER_H - 1, 7f, 0xFF131724, 0xFF0C0E16);
        RenderUtil.drawSmoothRect(context, x + 10, y + HEADER_H - 1, w - 20, 1.2f, 0.5f, ColorEngine.withAlpha(accent, 175));

        RenderUtil.drawCategoryIcon(context, x + 8, y + 9, cat.ordinal(), accent);
        UiFont.drawBold(context, this.textRenderer, cat.label, x + 22, y + 9, ColorEngine.TEXT_MAIN);

        // Счётчик активных модулей в этой колонке
        long activeCount = modules.stream().filter(Module::isEnabled).count();
        String badge = activeCount + "/" + modules.size();
        int bw = UiFont.width(this.textRenderer, badge, UiFont.SMALL) + 8;
        RenderUtil.drawSmoothRect(context, x + w - bw - 6, y + 8, bw, 12, 4f, 0xFF171B29);
        UiFont.drawSmall(context, this.textRenderer, badge, x + w - bw - 2, y + 10, activeCount > 0 ? accent : ColorEngine.TEXT_MUTED);

        // 3. Строки модулей + аккордеон настроек
        int curY = y + HEADER_H + 3;
        if (modules.isEmpty()) {
            UiFont.drawCentered(context, this.textRenderer, "Нет совпадений", UiFont.SMALL, x + w / 2, curY + 6, ColorEngine.TEXT_MUTED);
            return;
        }

        for (Module mod : modules) {
            boolean rowHov = isHovered(mouseX, mouseY, x + 3, curY, w - 6, ROW_H - 1);
            float tAnim = mod.updateToggleAnim();

            // Фон строки (подсвечивается при включении или наведении)
            if (tAnim > 0.02f) {
                int activeBg = ColorEngine.withAlpha(accent, (int) (36 * tAnim));
                RenderUtil.drawSmoothRect(context, x + 4, curY + 1, w - 8, ROW_H - 2, 5f, activeBg);
                RenderUtil.drawSmoothRect(context, x + 4, curY + 5, 2.2f, ROW_H - 10, 1f, ColorEngine.withAlpha(accent, (int) (255 * tAnim)));
            } else if (rowHov) {
                RenderUtil.drawSmoothRect(context, x + 4, curY + 1, w - 8, ROW_H - 2, 5f, 0xFF141824);
            }

            // Индикаторная точка
            int dotCol = ColorEngine.lerpColor(0xFF333A4F, accent, tAnim);
            RenderUtil.drawCircle(context, x + 12f, curY + ROW_H * 0.5f, 2.3f, dotCol);

            // Название модуля (строго ровное, без пикселизации)
            int nameCol = ColorEngine.lerpColor(rowHov ? ColorEngine.TEXT_SECOND : ColorEngine.TEXT_MUTED, ColorEngine.TEXT_MAIN, tAnim);
            String label = UiFont.trim(this.textRenderer, mod.getName(), UiFont.REGULAR, w - 34);
            UiFont.drawRegular(context, this.textRenderer, label, x + 19, curY + 6, nameCol);

            // Индикатор раскрытия настроек справа
            if (hasSettings(mod)) {
                String arrow = mod.isExpanded() ? "−" : "+";
                UiFont.drawSmall(context, this.textRenderer, arrow, x + w - 13, curY + 7, mod.isExpanded() ? accent : 0xFF566078);
            }

            curY += ROW_H;

            // Аккордеон настроек под модулем (раскрывается по ПКМ)
            float exp = mod.updateExpandAnim();
            if (exp > 0.01f && hasSettings(mod)) {
                int fullH = getSettingsHeight(mod, w);
                int drawH = Math.round(fullH * exp);
                if (drawH > 4) {
                    context.draw();
                    context.enableScissor(x + 4, curY, x + w - 4, curY + drawH);
                    renderModuleSettings(context, mod, x + 5, curY, w - 10, fullH, mouseX, mouseY, accent);
                    context.draw();
                    context.disableScissor();
                }
                curY += drawH;
            }
        }
    }

    private void renderModuleSettings(DrawContext context, Module mod, int x, int y, int w, int h, int mouseX, int mouseY, int accent) {
        // Тёмная утопленная подложка настроек (как в Delta)
        RenderUtil.drawSmoothRect(context, x, y + 1, w, h - 3, 5f, 0xFF07080D);
        RenderUtil.drawSmoothBorder(context, x, y + 1, w, h - 3, 5f, 0.8f, 0xFF181C28);

        int sy = y + 5;

        // Режимы (аккуратные пилюли)
        if (mod.hasModes()) {
            int px = x + 5;
            int py = sy;
            for (String mName : mod.getModes()) {
                int pw = UiFont.width(this.textRenderer, mName, UiFont.SMALL) + 9;
                if (px + pw > x + w - 4 && px > x + 5) {
                    px = x + 5;
                    py += 16;
                }
                boolean active = mName.equals(mod.getCurrentMode());
                int bg = active ? ColorEngine.withAlpha(accent, 52) : 0xFF121520;
                int bd = active ? accent : 0xFF222738;
                RenderUtil.drawSmoothRect(context, px, py, pw, 13, 4f, bg);
                RenderUtil.drawSmoothBorder(context, px, py, pw, 13, 4f, 0.8f, bd);
                UiFont.drawSmall(context, this.textRenderer, mName, px + 4, py + 2, active ? 0xFFFFFFFF : ColorEngine.TEXT_MUTED);
                px += pw + 3;
            }
            sy = py + 17;
        }

        // Специфические настройки для KarambitModule
        if (mod instanceof KarambitModule) {
            drawSubSlider(context, x + 5, sy, w - 10, "Размер", Math.round(KarambitModule.karambitScale * 100) + "%",
                    (KarambitModule.karambitScale - 0.6f) / 0.8f, accent);
            sy += 22;

            // Переключатель 3D-шлейфа удара
            UiFont.drawSmall(context, this.textRenderer, "3D-шлейф", x + 5, sy + 2, ColorEngine.TEXT_SECOND);
            RenderUtil.drawAnimatedToggle(context, x + w - 27, sy, KarambitModule.slashTrail ? 1f : 0f, accent);
            sy += 17;

            // Кнопка прокрутки
            boolean bHov = isHovered(mouseX, mouseY, x + 5, sy, w - 10, 15);
            RenderUtil.drawSmoothRect(context, x + 5, sy, w - 10, 15, 4f, bHov ? ColorEngine.withAlpha(accent, 48) : 0xFF141825);
            RenderUtil.drawSmoothBorder(context, x + 5, sy, w - 10, 15, 4f, 0.8f, bHov ? accent : 0xFF252B3E);
            UiFont.drawCentered(context, this.textRenderer, "Прокрутка (R)", UiFont.SMALL, x + w / 2, sy + 3, ColorEngine.TEXT_MAIN);
        }

        // Ползунок радиуса удара для RangeCircleModule
        if (mod instanceof RangeCircleModule) {
            drawSubSlider(context, x + 5, sy, w - 10, "Радиус", String.format("%.1fм", RangeCircleModule.attackRange),
                    (RangeCircleModule.attackRange - 2.0f) / 3.0f, accent);
        }

        // Ползунки положения рук для ViewModelModule
        if (mod instanceof ViewModelModule) {
            drawSubSlider(context, x + 5, sy, w - 10, "Сдвиг X", String.format("%.2f", ViewModelModule.handX), ViewModelModule.handX + 0.5f, accent);
            drawSubSlider(context, x + 5, sy + 21, w - 10, "Сдвиг Y", String.format("%.2f", ViewModelModule.handY), ViewModelModule.handY + 0.5f, accent);
            drawSubSlider(context, x + 5, sy + 42, w - 10, "Сдвиг Z", String.format("%.2f", ViewModelModule.handZ), ViewModelModule.handZ + 0.5f, accent);
            drawSubSlider(context, x + 5, sy + 63, w - 10, "Размер", String.format("%.2f", ViewModelModule.handScale), (ViewModelModule.handScale - 0.4f) / 0.8f, accent);
        }
    }

    private void renderColorsColumn(DrawContext context, int colIdx, int x, int y, int w, int mouseX, int mouseY, int accent) {
        int totalH = HEADER_H + 246;
        RenderUtil.drawDeltaColumn(context, x, y, w, totalH, accent);
        RenderUtil.drawSmoothGradientV(context, x + 1, y + 1, w - 2, HEADER_H - 1, 7f, 0xFF131724, 0xFF0C0E16);
        RenderUtil.drawSmoothRect(context, x + 10, y + HEADER_H - 1, w - 20, 1.2f, 0.5f, ColorEngine.withAlpha(accent, 175));

        RenderUtil.drawCategoryIcon(context, x + 8, y + 9, Category.COLORS.ordinal(), accent);
        UiFont.drawBold(context, this.textRenderer, Category.COLORS.label, x + 22, y + 9, ColorEngine.TEXT_MAIN);

        int sy = y + HEADER_H + 6;
        int iw = w - 14;
        int ix = x + 7;

        drawColorMiniRow(context, ix, sy, iw, "Шляпы 3D", ColorEngine.getHatColor(), ColorEngine.hatHue, ColorEngine.hatWhiteMode, true);
        drawColorMiniRow(context, ix, sy + 28, iw, "Керамбит", ColorEngine.getKarambitColor(), ColorEngine.karambitHue, false, false);
        drawColorMiniRow(context, ix, sy + 56, iw, "TargetESP", ColorEngine.getEspColor(), ColorEngine.espHue, false, false);
        drawColorMiniRow(context, ix, sy + 84, iw, "Меню/HUD", ColorEngine.getUiColor(), ColorEngine.uiHue, ColorEngine.uiWhiteMode, true);
        drawColorMiniRow(context, ix, sy + 112, iw, "3D-мир", ColorEngine.getWorldColor(), ColorEngine.worldHue, false, false);

        // Яркость 3D
        drawSubSlider(context, ix, sy + 142, iw, "Свечение", Math.round(ColorEngine.glowIntensity * 100) + "%",
                (ColorEngine.glowIntensity - 0.2f) / 0.8f, accent);

        // Строгие пресеты (2x3 сетка)
        UiFont.drawSmall(context, this.textRenderer, "Пресеты:", ix, sy + 166, ColorEngine.TEXT_MUTED);
        String[] presets = {"Белый", "Небесный", "Фиолет", "Алый", "Изумруд", "Золото"};
        int bw = (iw - 4) / 2;
        for (int i = 0; i < presets.length; i++) {
            int col = i % 2;
            int row = i / 2;
            int bx = ix + col * (bw + 4);
            int by = sy + 178 + row * 19;
            boolean hov = isHovered(mouseX, mouseY, bx, by, bw, 15);
            RenderUtil.drawSmoothRect(context, bx, by, bw, 15, 4f, hov ? 0xFF1B2030 : 0xFF121520);
            RenderUtil.drawSmoothBorder(context, bx, by, bw, 15, 4f, 0.8f, hov ? accent : 0xFF23283A);
            UiFont.drawCentered(context, this.textRenderer, presets[i], UiFont.SMALL, bx + bw / 2, by + 3, ColorEngine.TEXT_SECOND);
        }
    }

    private void drawColorMiniRow(DrawContext context, int x, int y, int w, String label, int col, float hue, boolean isWhite, boolean hasWhite) {
        RenderUtil.drawCircle(context, x + 4.5f, y + 4.5f, 3.5f, col);
        UiFont.drawSmall(context, this.textRenderer, label, x + 12, y, ColorEngine.TEXT_SECOND);
        if (hasWhite) {
            int wx = x + w - 26;
            RenderUtil.drawSmoothRect(context, wx, y - 1, 26, 10, 3f, isWhite ? 0xFFE2E8F0 : 0xFF161A26);
            UiFont.drawCentered(context, this.textRenderer, "Бел", UiFont.SMALL, wx + 13, y, isWhite ? 0xFF0A0B10 : ColorEngine.TEXT_MUTED);
        }
        RenderUtil.drawHueBar(context, x, y + 12, w, 8f);
        float kx = x + Math.max(2f, Math.min(w - 2f, hue * w));
        RenderUtil.drawSmoothRect(context, kx - 1.5f, y + 10.5f, 3f, 11f, 1.5f, 0xFFFFFFFF);
    }

    private void drawSubSlider(DrawContext context, int x, int y, int w, String label, String val, float norm, int accent) {
        UiFont.drawSmall(context, this.textRenderer, label, x, y, ColorEngine.TEXT_MUTED);
        int vw = UiFont.width(this.textRenderer, val, UiFont.SMALL);
        UiFont.drawSmall(context, this.textRenderer, val, x + w - vw, y, ColorEngine.TEXT_MAIN);
        RenderUtil.drawModernSlider(context, x, y + 10, w, norm, accent);
    }

    private void renderBottomBar(DrawContext context, int mouseX, int mouseY, int accent) {
        int searchW = 190;
        int resetW = 54;
        int barH = 24;
        int totalW = searchW + 6 + resetW;
        int bx = (this.width - totalW) / 2;
        int by = this.height - 36;

        // Парящее поле поиска Delta
        RenderUtil.drawSoftShadow(context, bx, by, searchW, barH, 8f, 95);
        RenderUtil.drawSmoothRect(context, bx, by, searchW, barH, 8f, 0xEE0A0C13);
        RenderUtil.drawSmoothBorder(context, bx, by, searchW, barH, 8f, 1.0f, searchFocused ? accent : 0xFF23283A);

        String disp = searchQuery.isEmpty() ? (searchFocused ? "|" : "Поиск модулей... (ПКМ — настройки)") : (searchQuery + (searchFocused ? "|" : ""));
        UiFont.drawSmall(context, this.textRenderer, UiFont.trim(this.textRenderer, disp, UiFont.SMALL, searchW - 16),
                bx + 9, by + 7, searchQuery.isEmpty() ? 0xFF5D6882 : ColorEngine.TEXT_MAIN);

        // Кнопка сброса позиций колонок
        int rx = bx + searchW + 6;
        boolean rHov = isHovered(mouseX, mouseY, rx, by, resetW, barH);
        RenderUtil.drawSoftShadow(context, rx, by, resetW, barH, 8f, 80);
        RenderUtil.drawSmoothRect(context, rx, by, resetW, barH, 8f, rHov ? 0xEE181C2A : 0xEE0A0C13);
        RenderUtil.drawSmoothBorder(context, rx, by, resetW, barH, 8f, 1.0f, rHov ? accent : 0xFF23283A);
        UiFont.drawCentered(context, this.textRenderer, "Сброс", UiFont.SMALL, rx + resetW / 2, by + 7, rHov ? 0xFFFFFFFF : ColorEngine.TEXT_SECOND);
    }

    private List<Module> getFilteredModules(Category cat) {
        List<Module> base = ModuleManager.getByCategory(cat);
        if (searchQuery.isEmpty()) return base;
        String q = searchQuery.toLowerCase();
        List<Module> res = new ArrayList<>();
        for (Module m : base) {
            if (m.getName().toLowerCase().contains(q) || m.getDescription().toLowerCase().contains(q)) {
                res.add(m);
            }
        }
        return res;
    }

    private boolean hasSettings(Module mod) {
        return mod.hasModes() || mod instanceof KarambitModule || mod instanceof ViewModelModule || mod instanceof RangeCircleModule;
    }

    private int getSettingsHeight(Module mod, int colW) {
        int innerW = colW - 10;
        int h = 8;
        if (mod.hasModes()) {
            int px = 5;
            int rows = 1;
            for (String mName : mod.getModes()) {
                int pw = UiFont.width(this.textRenderer, mName, UiFont.SMALL) + 9;
                if (px + pw > innerW - 4 && px > 5) {
                    px = 5;
                    rows++;
                }
                px += pw + 3;
            }
            h += rows * 16 + 4;
        }
        if (mod instanceof KarambitModule) h += 58;
        if (mod instanceof RangeCircleModule) h += 24;
        if (mod instanceof ViewModelModule) h += 88;
        return h;
    }

    private void updateSlider(double mX, int colStartX, int colW) {
        if (activeSlider.startsWith("color_")) {
            float sx = colStartX + 7f;
            float sw = colW - 14f;
            float norm = (float) Math.max(0.0, Math.min(1.0, (mX - sx) / sw));
            switch (activeSlider) {
                case "color_hat" -> ColorEngine.setHatHue(norm);
                case "color_karambit" -> ColorEngine.setKarambitHue(norm);
                case "color_esp" -> ColorEngine.setEspHue(norm);
                case "color_ui" -> ColorEngine.setUiHue(norm);
                case "color_world" -> ColorEngine.setWorldHue(norm);
                case "color_glow" -> ColorEngine.glowIntensity = 0.2f + norm * 0.8f;
            }
            return;
        }

        float sx = colStartX + 10f;
        float sw = colW - 20f;
        float norm = (float) Math.max(0.0, Math.min(1.0, (mX - sx) / sw));
        switch (activeSlider) {
            case "kScale" -> KarambitModule.karambitScale = 0.6f + norm * 0.8f;
            case "range" -> RangeCircleModule.attackRange = 2.0f + norm * 3.0f;
            case "handX" -> ViewModelModule.handX = norm - 0.5f;
            case "handY" -> ViewModelModule.handY = norm - 0.5f;
            case "handZ" -> ViewModelModule.handZ = norm - 0.5f;
            case "handS" -> ViewModelModule.handScale = 0.4f + norm * 0.8f;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int colW = getColWidth();
        int scrollInt = Math.round(scrollY);

        // Проверка клика по нижней панели (поиск + сброс)
        int searchW = 190, resetW = 54, barH = 24;
        int bx = (this.width - (searchW + 6 + resetW)) / 2;
        int by = this.height - 36;
        searchFocused = isHovered(mouseX, mouseY, bx, by, searchW, barH);
        if (searchFocused) return true;

        if (button == 0 && isHovered(mouseX, mouseY, bx + searchW + 6, by, resetW, barH)) {
            resetLayout();
            return true;
        }

        Category[] cats = Category.values();
        for (int ci = cats.length - 1; ci >= 0; ci--) {
            Category cat = cats[ci];
            int cx = Math.round(colX[ci]);
            int cy = Math.round(colY[ci]) - scrollInt;

            // Перетаскивание колонки за шапку
            if (button == 0 && isHovered(mouseX, mouseY, cx, cy, colW, HEADER_H)) {
                draggingCol = ci;
                dragOffX = (float) (mouseX - colX[ci]);
                dragOffY = (float) (mouseY - colY[ci]);
                return true;
            }

            // Вкладка Цветов
            if (cat == Category.COLORS && button == 0) {
                int sy = cy + HEADER_H + 6;
                int ix = cx + 7, iw = colW - 14;
                if (isHovered(mouseX, mouseY, ix + iw - 26, sy - 1, 26, 10)) { ColorEngine.hatWhiteMode = !ColorEngine.hatWhiteMode; ConfigManager.save(); return true; }
                if (isHovered(mouseX, mouseY, ix + iw - 26, sy + 83, 26, 10)) { ColorEngine.uiWhiteMode = !ColorEngine.uiWhiteMode; ConfigManager.save(); return true; }

                if (isHovered(mouseX, mouseY, ix, sy + 10, iw, 12)) { activeSlider = "color_hat"; activeSliderCol = ci; updateSlider(mouseX, cx, colW); return true; }
                if (isHovered(mouseX, mouseY, ix, sy + 38, iw, 12)) { activeSlider = "color_karambit"; activeSliderCol = ci; updateSlider(mouseX, cx, colW); return true; }
                if (isHovered(mouseX, mouseY, ix, sy + 66, iw, 12)) { activeSlider = "color_esp"; activeSliderCol = ci; updateSlider(mouseX, cx, colW); return true; }
                if (isHovered(mouseX, mouseY, ix, sy + 94, iw, 12)) { activeSlider = "color_ui"; activeSliderCol = ci; updateSlider(mouseX, cx, colW); return true; }
                if (isHovered(mouseX, mouseY, ix, sy + 122, iw, 12)) { activeSlider = "color_world"; activeSliderCol = ci; updateSlider(mouseX, cx, colW); return true; }
                if (isHovered(mouseX, mouseY, ix, sy + 150, iw, 12)) { activeSlider = "color_glow"; activeSliderCol = ci; updateSlider(mouseX, cx, colW); return true; }

                String[] presets = {"Белый", "Небесный", "Фиолет", "Алый", "Изумруд", "Золото"};
                int bw = (iw - 4) / 2;
                for (int i = 0; i < presets.length; i++) {
                    int px = ix + (i % 2) * (bw + 4);
                    int py = sy + 178 + (i / 2) * 19;
                    if (isHovered(mouseX, mouseY, px, py, bw, 15)) {
                        ColorEngine.applyStrictPreset(presets[i]);
                        ConfigManager.save();
                        return true;
                    }
                }
                continue;
            }

            // Клики по модулям и раскрытым настройкам
            List<Module> modules = getFilteredModules(cat);
            int curY = cy + HEADER_H + 3;
            for (Module mod : modules) {
                if (isHovered(mouseX, mouseY, cx + 3, curY, colW - 6, ROW_H)) {
                    if (button == 1 && hasSettings(mod)) {
                        mod.toggleExpanded();
                        return true;
                    } else if (button == 0) {
                        // Клик по иконке +/- справа раскрывает настройки, по остальной строке — вкл/выкл
                        if (hasSettings(mod) && mouseX >= cx + colW - 18) {
                            mod.toggleExpanded();
                        } else {
                            mod.toggle();
                            ConfigManager.save();
                        }
                        return true;
                    }
                }
                curY += ROW_H;

                float exp = mod.updateExpandAnim();
                if (exp > 0.5f && hasSettings(mod)) {
                    int fullH = getSettingsHeight(mod, colW);
                    if (button == 0 && isHovered(mouseX, mouseY, cx + 5, curY, colW - 10, fullH)) {
                        if (handleSettingsClick(mod, cx + 5, curY, colW - 10, ci, mouseX, mouseY)) {
                            return true;
                        }
                    }
                    curY += Math.round(fullH * exp);
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean handleSettingsClick(Module mod, int x, int y, int w, int colIdx, double mouseX, double mouseY) {
        int sy = y + 5;
        if (mod.hasModes()) {
            int px = x + 5;
            int py = sy;
            List<String> modes = mod.getModes();
            for (int mi = 0; mi < modes.size(); mi++) {
                int pw = UiFont.width(this.textRenderer, modes.get(mi), UiFont.SMALL) + 9;
                if (px + pw > x + w - 4 && px > x + 5) {
                    px = x + 5;
                    py += 16;
                }
                if (isHovered(mouseX, mouseY, px, py, pw, 13)) {
                    mod.setModeIndex(mi);
                    ConfigManager.save();
                    return true;
                }
                px += pw + 3;
            }
            sy = py + 17;
        }

        if (mod instanceof KarambitModule) {
            if (isHovered(mouseX, mouseY, x + 5, sy + 8, w - 10, 12)) {
                activeSlider = "kScale"; activeSliderCol = colIdx; updateSlider(mouseX, x - 5, w + 10);
                return true;
            }
            sy += 22;
            if (isHovered(mouseX, mouseY, x + 5, sy - 1, w - 10, 14)) {
                KarambitModule.slashTrail = !KarambitModule.slashTrail;
                ConfigManager.save();
                return true;
            }
            sy += 17;
            if (isHovered(mouseX, mouseY, x + 5, sy, w - 10, 15)) {
                KarambitModule.triggerInspect();
                if (this.client != null) this.client.setScreen(null);
                return true;
            }
        }

        if (mod instanceof RangeCircleModule) {
            if (isHovered(mouseX, mouseY, x + 5, sy + 8, w - 10, 12)) {
                activeSlider = "range"; activeSliderCol = colIdx; updateSlider(mouseX, x - 5, w + 10);
                return true;
            }
        }

        if (mod instanceof ViewModelModule) {
            if (isHovered(mouseX, mouseY, x + 5, sy + 8, w - 10, 12)) { activeSlider = "handX"; activeSliderCol = colIdx; updateSlider(mouseX, x - 5, w + 10); return true; }
            if (isHovered(mouseX, mouseY, x + 5, sy + 29, w - 10, 12)) { activeSlider = "handY"; activeSliderCol = colIdx; updateSlider(mouseX, x - 5, w + 10); return true; }
            if (isHovered(mouseX, mouseY, x + 5, sy + 50, w - 10, 12)) { activeSlider = "handZ"; activeSliderCol = colIdx; updateSlider(mouseX, x - 5, w + 10); return true; }
            if (isHovered(mouseX, mouseY, x + 5, sy + 71, w - 10, 12)) { activeSlider = "handS"; activeSliderCol = colIdx; updateSlider(mouseX, x - 5, w + 10); return true; }
        }

        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scrollTarget = Math.max(-60f, Math.min(240f, scrollTarget - (float) verticalAmount * 22f));
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingCol >= 0 && button == 0) {
            colX[draggingCol] = (float) mouseX - dragOffX;
            colY[draggingCol] = (float) mouseY - dragOffY;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            draggingCol = -1;
            if (activeSlider != null) {
                activeSlider = null;
                activeSliderCol = -1;
                ConfigManager.save();
            }
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (searchFocused && !Character.isISOControl(chr) && searchQuery.length() < 24) {
            searchQuery += chr;
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (searchFocused) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !searchQuery.isEmpty()) {
                searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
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
