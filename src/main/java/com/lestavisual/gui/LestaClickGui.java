package com.lestavisual.gui;

import com.lestavisual.config.ConfigManager;
import com.lestavisual.module.Category;
import com.lestavisual.module.Module;
import com.lestavisual.module.ModuleManager;
import com.lestavisual.module.combat.MeleeModule;
import com.lestavisual.module.impl.camera.ViewModelModule;
import com.lestavisual.render.RenderUtil;
import com.lestavisual.render.SmoothFontRenderer;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Настоящий Delta-style Dropdown ClickGUI для Lesta Client v7.0:
 * - Отдельные парящие чёрные колонны по категориям (двигаются мышкой за шапку)
 * - Плавный векторный шрифт SmoothFontRenderer (никакого пиксельного шрифта Minecraft)
 * - Раскрытие настроек любого модуля по ПКМ (аккордеон с ползунками и режимами)
 * - Отдельная панель Colors для настройки цветов шляп, керамбита, обводки и UI
 */
public class LestaClickGui extends Screen {
    public static float guiScale = 1.0f;

    private static final Map<Category, int[]> panelPos = new EnumMap<>(Category.class);
    private static int[] colorPanelPos = null;

    private Category draggingCat = null;
    private boolean draggingColorPanel = false;
    private int dragOffX = 0, dragOffY = 0;

    private String activeSlider = null;
    private float openAnim = 0.0f;

    private String searchQuery = "";
    private boolean searchFocused = false;

    private static final int COL_W = 114;
    private static final int HEADER_H = 24;

    public LestaClickGui() {
        super(Text.literal("Lesta Client"));
    }

    @Override
    protected void init() {
        openAnim = 0.88f;
        if (panelPos.isEmpty()) {
            Category[] cats = Category.values();
            int startX = Math.max(12, (this.width - (cats.length * (COL_W + 8))) / 2);
            for (int i = 0; i < cats.length; i++) {
                panelPos.put(cats[i], new int[]{startX + i * (COL_W + 8), 36});
            }
        }
        if (colorPanelPos == null) {
            colorPanelPos = new int[]{Math.max(14, this.width - 210), 210};
        }
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x78030306);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        openAnim += (1.0f - openAnim) * 0.28f;

        double mX = mouseX / guiScale;
        double mY = mouseY / guiScale;

        if (activeSlider != null) {
            updateSlider(mX);
        }

        int accent = ColorEngine.getUiColor();
        SmoothFontRenderer bold = SmoothFontRenderer.bold();
        SmoothFontRenderer reg = SmoothFontRenderer.regular();

        context.getMatrices().push();
        context.getMatrices().scale(guiScale * openAnim, guiScale * openAnim, 1.0f);

        // Верхняя плашка бренда LESTA CLIENT + поиск + кнопка масштаба
        int topW = 340;
        int topX = (int) ((this.width / (guiScale * openAnim) - topW) / 2f);
        int topY = 8;
        RenderUtil.drawDeltaColumn(context, topX, topY, topW, 22, accent);
        bold.draw(context, "LESTA CLIENT", topX + 10, topY + 4, accent);
        reg.draw(context, "v7.0", topX + 86, topY + 4, ColorEngine.TEXT_MUTED);

        // Поле поиска в верхней плашке
        int sBoxX = topX + 122;
        int sBoxW = 140;
        RenderUtil.drawSmoothRect(context, sBoxX, topY + 3, sBoxW, 16, 4, ColorEngine.BG_MODULE);
        RenderUtil.drawSmoothBorder(context, sBoxX, topY + 3, sBoxW, 16, 4, searchFocused ? accent : ColorEngine.BORDER_SUBTLE);
        String disp = searchQuery.isEmpty() ? (searchFocused ? "|" : "Search modules...") : (searchQuery + (searchFocused ? "|" : ""));
        reg.draw(context, disp, sBoxX + 6, topY + 4, searchQuery.isEmpty() ? 0xFF4B5563 : ColorEngine.TEXT_MAIN);

        // Кнопка Scale
        String scaleTxt = Math.round(guiScale * 100) + "%";
        int scX = topX + topW - 44;
        RenderUtil.drawSmoothRect(context, scX, topY + 3, 36, 16, 4, ColorEngine.BG_MODULE);
        RenderUtil.drawSmoothBorder(context, scX, topY + 3, 36, 16, 4, ColorEngine.BORDER_SUBTLE);
        reg.drawCentered(context, scaleTxt, scX + 18f, topY + 4, ColorEngine.TEXT_MUTED);

        // Рендерим все колонны категорий Delta
        for (Category cat : Category.values()) {
            int[] pos = panelPos.get(cat);
            renderCategoryColumn(context, cat, pos[0], pos[1], mX, mY, accent, bold, reg);
        }

        // Отдельная плавающая панель Colors (настройка цветов шляп, керамбита, обводки и UI)
        renderColorsColumn(context, colorPanelPos[0], colorPanelPos[1], mX, mY, accent, bold, reg);

        context.getMatrices().pop();
    }

    private int getExpandedHeight(Module mod) {
        int h = 0;
        if (mod.hasModes()) {
            int rows = (mod.getModes().size() + 1) / 2;
            h += rows * 16 + 4;
        }
        if (mod instanceof MeleeModule) {
            h += 6 * 20 + 4; // Range, CPS, RotSpeed, FOV, Delay, Miss
        } else if (mod instanceof ViewModelModule) {
            h += 4 * 20 + 4; // X, Y, Z, Scale
        }
        return h;
    }

    private void renderCategoryColumn(DrawContext context, Category cat, int x, int y, double mX, double mY,
                                      int accent, SmoothFontRenderer bold, SmoothFontRenderer reg) {
        List<Module> list = ModuleManager.getByCategory(cat);
        int bodyH = 6;
        for (Module m : list) {
            bodyH += 21;
            if (m.isExpanded()) bodyH += getExpandedHeight(m);
        }
        int totalH = HEADER_H + bodyH;

        RenderUtil.drawDeltaColumn(context, x, y, COL_W, totalH, accent);

        // Шапка колонны Delta
        RenderUtil.drawSmoothRect(context, x + 1, y + 1, COL_W - 2, HEADER_H - 1, 7, ColorEngine.BG_HEADER);
        context.fill(x + 8, y + HEADER_H, x + COL_W - 8, y + HEADER_H + 1, ColorEngine.BORDER_SUBTLE);

        // Бейдж категории + заголовок
        RenderUtil.drawSmoothRect(context, x + 7, y + 6, 15, 12, 3, ColorEngine.withAlpha(accent, 42));
        reg.drawCentered(context, cat.badge, x + 14.5f, y + 5, accent);
        bold.draw(context, cat.label, x + 26, y + 5, ColorEngine.TEXT_MAIN);

        int curY = y + HEADER_H + 4;
        for (Module mod : list) {
            boolean matchesSearch = searchQuery.isEmpty() || mod.getName().toLowerCase().contains(searchQuery.toLowerCase());
            boolean hov = isHovered(mX, mY, x + 4, curY, COL_W - 8, 19);

            int rowBg = mod.isEnabled()
                    ? ColorEngine.withAlpha(accent, hov ? 48 : 32)
                    : (hov ? ColorEngine.BG_MODULE_HOVER : ColorEngine.BG_MODULE);

            RenderUtil.drawSmoothRect(context, x + 4, curY, COL_W - 8, 19, 4, rowBg);
            if (mod.isEnabled()) {
                RenderUtil.drawSmoothRect(context, x + 5, curY + 4, 2, 11, 1, accent);
            }

            int textCol = !matchesSearch ? 0xFF3F3F50 : (mod.isEnabled() ? 0xFFFFFFFF : 0xFF9AA5B8);
            bold.draw(context, mod.getName(), x + 11, curY + 3, textCol);

            // Индикатор настроек (шестерёнка / стрелка) если у модуля есть режимы или слайдеры
            if (mod.hasModes() || mod instanceof MeleeModule || mod instanceof ViewModelModule) {
                reg.draw(context, mod.isExpanded() ? "-" : "+", x + COL_W - 14, curY + 3, ColorEngine.TEXT_MUTED);
            }

            curY += 21;

            // Раскрытые настройки модуля (аккордеон по ПКМ)
            if (mod.isExpanded()) {
                int expH = getExpandedHeight(mod);
                RenderUtil.drawSmoothRect(context, x + 5, curY - 1, COL_W - 10, expH, 4, ColorEngine.BG_SETTINGS);
                int sy = curY + 2;

                if (mod.hasModes()) {
                    int px = x + 8;
                    for (String modeName : mod.getModes()) {
                        int pw = (COL_W - 20) / 2;
                        if (px + pw > x + COL_W - 6) {
                            px = x + 8;
                            sy += 16;
                        }
                        boolean act = modeName.equals(mod.getCurrentMode());
                        RenderUtil.drawSmoothRect(context, px, sy, pw, 13, 3, act ? ColorEngine.withAlpha(accent, 65) : ColorEngine.BG_PILL);
                        RenderUtil.drawSmoothBorder(context, px, sy, pw, 13, 3, act ? accent : ColorEngine.BORDER_SUBTLE);
                        reg.drawCentered(context, modeName, px + pw / 2f, sy, act ? 0xFFFFFFFF : ColorEngine.TEXT_MUTED);
                        px += pw + 4;
                    }
                    sy += 17;
                }

                if (mod instanceof MeleeModule melee) {
                    drawMiniSlider(context, reg, x + 8, sy, COL_W - 16, "Range", String.format("%.1f", melee.getRange()), (melee.getRange() - 2.0f) / 4.0f, accent);
                    drawMiniSlider(context, reg, x + 8, sy + 20, COL_W - 16, "CPS", String.valueOf(melee.getCpsCap()), (melee.getCpsCap() - 4f) / 16f, accent);
                    drawMiniSlider(context, reg, x + 8, sy + 40, COL_W - 16, "RotSpd", String.format("%.0f", melee.getRotationSpeed()), (melee.getRotationSpeed() - 2f) / 38f, accent);
                    drawMiniSlider(context, reg, x + 8, sy + 60, COL_W - 16, "FOV", String.format("%.0f", melee.getFov()), (melee.getFov() - 30f) / 150f, accent);
                    drawMiniSlider(context, reg, x + 8, sy + 80, COL_W - 16, "Delay", melee.getReactionDelayMs() + "ms", melee.getReactionDelayMs() / 400f, accent);
                    drawMiniSlider(context, reg, x + 8, sy + 100, COL_W - 16, "Miss", Math.round(melee.getMissChance() * 100) + "%", melee.getMissChance() / 0.30f, accent);
                } else if (mod instanceof ViewModelModule) {
                    drawMiniSlider(context, reg, x + 8, sy, COL_W - 16, "Hand X", String.format("%.2f", ViewModelModule.handX), ViewModelModule.handX + 0.5f, accent);
                    drawMiniSlider(context, reg, x + 8, sy + 20, COL_W - 16, "Hand Y", String.format("%.2f", ViewModelModule.handY), ViewModelModule.handY + 0.5f, accent);
                    drawMiniSlider(context, reg, x + 8, sy + 40, COL_W - 16, "Hand Z", String.format("%.2f", ViewModelModule.handZ), ViewModelModule.handZ + 0.5f, accent);
                    drawMiniSlider(context, reg, x + 8, sy + 60, COL_W - 16, "Scale", String.format("%.2f", ViewModelModule.handScale), (ViewModelModule.handScale - 0.4f) / 0.8f, accent);
                }

                curY += expH + 2;
            }
        }
    }

    private void drawMiniSlider(DrawContext context, SmoothFontRenderer reg, int x, int y, int w, String name, String val, float norm, int accent) {
        reg.draw(context, name, x, y, ColorEngine.TEXT_MUTED);
        reg.draw(context, val, x + w - reg.getWidth(val), y, ColorEngine.TEXT_MAIN);
        RenderUtil.drawDeltaSlider(context, x, y + 11, w, norm, accent);
    }

    private void renderColorsColumn(DrawContext context, int x, int y, double mX, double mY,
                                    int accent, SmoothFontRenderer bold, SmoothFontRenderer reg) {
        int w = 188;
        int h = 186;
        RenderUtil.drawDeltaColumn(context, x, y, w, h, accent);
        RenderUtil.drawSmoothRect(context, x + 1, y + 1, w - 2, HEADER_H - 1, 7, ColorEngine.BG_HEADER);
        bold.draw(context, "Colors & Theme", x + 10, y + 5, ColorEngine.TEXT_MAIN);

        int sy = y + HEADER_H + 6;
        drawColorRow(context, reg, x + 8, sy, w - 16, "3D Hats & Wings", ColorEngine.getHatColor(), ColorEngine.hatHue, ColorEngine.hatWhiteMode, true);
        drawColorRow(context, reg, x + 8, sy + 28, w - 16, "3D Karambit", ColorEngine.getKarambitColor(), ColorEngine.karambitHue, false, false);
        drawColorRow(context, reg, x + 8, sy + 56, w - 16, "TargetESP / Glow", ColorEngine.getEspColor(), ColorEngine.espHue, false, false);
        drawColorRow(context, reg, x + 8, sy + 84, w - 16, "UI & HUD Accent", ColorEngine.getUiColor(), ColorEngine.uiHue, ColorEngine.uiWhiteMode, true);
        drawColorRow(context, reg, x + 8, sy + 112, w - 16, "3D Sky & World", ColorEngine.getWorldColor(), ColorEngine.worldHue, false, false);

        // Быстрые строгие пресеты внизу
        String[] presets = {"White", "Blue", "Violet", "Crimson"};
        int px = x + 8;
        int pw = (w - 16 - 9) / 4;
        for (String pr : presets) {
            boolean hov = isHovered(mX, mY, px, sy + 140, pw, 15);
            RenderUtil.drawSmoothRect(context, px, sy + 140, pw, 15, 3, hov ? ColorEngine.BG_MODULE_HOVER : ColorEngine.BG_MODULE);
            RenderUtil.drawSmoothBorder(context, px, sy + 140, pw, 15, 3, ColorEngine.BORDER_SUBTLE);
            reg.drawCentered(context, pr, px + pw / 2f, sy + 141, ColorEngine.TEXT_MAIN);
            px += pw + 3;
        }
    }

    private void drawColorRow(DrawContext context, SmoothFontRenderer reg, int x, int y, int w, String label, int preview, float hue, boolean isWhite, boolean hasWhite) {
        RenderUtil.drawSmoothRect(context, x, y + 1, 8, 8, 2, preview);
        reg.draw(context, label, x + 12, y - 1, ColorEngine.TEXT_MAIN);
        if (hasWhite) {
            RenderUtil.drawSmoothRect(context, x + w - 30, y, 30, 10, 3, isWhite ? 0xFFE2E8F0 : ColorEngine.BG_PILL);
            reg.drawCentered(context, "White", x + w - 15f, y - 1, isWhite ? 0xFF0A0A0E : ColorEngine.TEXT_MUTED);
        }
        RenderUtil.drawHueBar(context, x, y + 12, w, 8);
        int kx = x + (int) (hue * (w - 4));
        RenderUtil.drawSmoothRect(context, kx, y + 10, 4, 12, 2, 0xFFFFFFFF);
    }

    private void updateSlider(double mX) {
        if (activeSlider.startsWith("col_")) {
            int cx = colorPanelPos[0] + 8;
            int cw = 188 - 16;
            float norm = (float) Math.max(0.0, Math.min(1.0, (mX - cx) / cw));
            switch (activeSlider) {
                case "col_hat" -> ColorEngine.setHatHue(norm);
                case "col_karambit" -> ColorEngine.setKarambitHue(norm);
                case "col_esp" -> ColorEngine.setEspHue(norm);
                case "col_ui" -> ColorEngine.setUiHue(norm);
                case "col_world" -> ColorEngine.setWorldHue(norm);
            }
            return;
        }

        if (activeSlider.startsWith("melee_")) {
            int[] pos = panelPos.get(Category.COMBAT);
            int sx = pos[0] + 8;
            int sw = COL_W - 16;
            float norm = (float) Math.max(0.0, Math.min(1.0, (mX - sx) / sw));
            MeleeModule melee = ModuleManager.getModule(MeleeModule.class);
            if (melee == null) return;
            switch (activeSlider) {
                case "melee_range" -> melee.setRange(Math.round((2.0f + norm * 4.0f) * 10f) / 10f);
                case "melee_cps" -> melee.setCpsCap(Math.round(4 + norm * 16));
                case "melee_rot" -> melee.setRotationSpeed(Math.round(2 + norm * 38));
                case "melee_fov" -> melee.setFov(Math.round(30 + norm * 150));
                case "melee_delay" -> melee.setReactionDelayMs(Math.round(norm * 400));
                case "melee_miss" -> melee.setMissChance(Math.round(norm * 30f) / 100f);
            }
            return;
        }

        if (activeSlider.startsWith("hand_")) {
            int[] pos = panelPos.get(Category.HANDS);
            int sx = pos[0] + 8;
            int sw = COL_W - 16;
            float norm = (float) Math.max(0.0, Math.min(1.0, (mX - sx) / sw));
            switch (activeSlider) {
                case "hand_x" -> ViewModelModule.handX = norm - 0.5f;
                case "hand_y" -> ViewModelModule.handY = norm - 0.5f;
                case "hand_z" -> ViewModelModule.handZ = norm - 0.5f;
                case "hand_s" -> ViewModelModule.handScale = 0.4f + norm * 0.8f;
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        double mX = mouseX / guiScale;
        double mY = mouseY / guiScale;

        int topW = 340;
        int topX = (int) ((this.width / (guiScale * openAnim) - topW) / 2f);
        int topY = 8;

        searchFocused = isHovered(mX, mY, topX + 122, topY + 3, 140, 16);
        if (searchFocused) return true;

        if (button == 0 && isHovered(mX, mY, topX + topW - 44, topY + 3, 36, 16)) {
            guiScale = (guiScale >= 1.14f) ? 0.85f : (guiScale + 0.15f);
            ConfigManager.save();
            return true;
        }

        // Проверка кликов по панели Colors
        int cx = colorPanelPos[0], cy = colorPanelPos[1];
        if (isHovered(mX, mY, cx, cy, 188, HEADER_H) && button == 0) {
            draggingColorPanel = true;
            dragOffX = (int) (mX - cx);
            dragOffY = (int) (mY - cy);
            return true;
        }
        if (isHovered(mX, mY, cx, cy, 188, 186) && button == 0) {
            int sy = cy + HEADER_H + 6;
            if (isHovered(mX, mY, cx + 188 - 38, sy, 30, 10)) { ColorEngine.hatWhiteMode = !ColorEngine.hatWhiteMode; ConfigManager.save(); return true; }
            if (isHovered(mX, mY, cx + 188 - 38, sy + 84, 30, 10)) { ColorEngine.uiWhiteMode = !ColorEngine.uiWhiteMode; ConfigManager.save(); return true; }

            if (isHovered(mX, mY, cx + 8, sy + 10, 172, 12)) { activeSlider = "col_hat"; updateSlider(mX); return true; }
            if (isHovered(mX, mY, cx + 8, sy + 38, 172, 12)) { activeSlider = "col_karambit"; updateSlider(mX); return true; }
            if (isHovered(mX, mY, cx + 8, sy + 66, 172, 12)) { activeSlider = "col_esp"; updateSlider(mX); return true; }
            if (isHovered(mX, mY, cx + 8, sy + 94, 172, 12)) { activeSlider = "col_ui"; updateSlider(mX); return true; }
            if (isHovered(mX, mY, cx + 8, sy + 122, 172, 12)) { activeSlider = "col_world"; updateSlider(mX); return true; }

            String[] presets = {"Ice White", "Ice Blue", "Slate Violet", "Crimson"};
            int px = cx + 8;
            int pw = (188 - 16 - 9) / 4;
            for (String pr : presets) {
                if (isHovered(mX, mY, px, sy + 140, pw, 15)) {
                    ColorEngine.applyStrictPreset(pr);
                    ConfigManager.save();
                    return true;
                }
                px += pw + 3;
            }
            return true;
        }

        // Проверка кликов по колоннам категорий Delta
        Category[] cats = Category.values();
        for (int i = cats.length - 1; i >= 0; i--) {
            Category cat = cats[i];
            int[] pos = panelPos.get(cat);
            int x = pos[0], y = pos[1];

            if (button == 0 && isHovered(mX, mY, x, y, COL_W, HEADER_H)) {
                draggingCat = cat;
                dragOffX = (int) (mX - x);
                dragOffY = (int) (mY - y);
                return true;
            }

            List<Module> list = ModuleManager.getByCategory(cat);
            int curY = y + HEADER_H + 4;
            for (Module mod : list) {
                if (isHovered(mX, mY, x + 4, curY, COL_W - 8, 19)) {
                    if (button == 0) {
                        mod.toggle();
                        ConfigManager.save();
                    } else if (button == 1) {
                        if (mod.hasModes() || mod instanceof MeleeModule || mod instanceof ViewModelModule) {
                            mod.toggleExpanded();
                        }
                    }
                    return true;
                }
                curY += 21;

                if (mod.isExpanded()) {
                    int expH = getExpandedHeight(mod);
                    int sy = curY + 2;
                    if (mod.hasModes() && button == 0) {
                        int px = x + 8;
                        List<String> modes = mod.getModes();
                        for (int mi = 0; mi < modes.size(); mi++) {
                            int pw = (COL_W - 20) / 2;
                            if (px + pw > x + COL_W - 6) {
                                px = x + 8;
                                sy += 16;
                            }
                            if (isHovered(mX, mY, px, sy, pw, 13)) {
                                mod.setModeIndex(mi);
                                ConfigManager.save();
                                return true;
                            }
                            px += pw + 4;
                        }
                        sy += 17;
                    }

                    if (mod instanceof MeleeModule && button == 0) {
                        if (isHovered(mX, mY, x + 8, sy + 9, COL_W - 16, 11)) { activeSlider = "melee_range"; updateSlider(mX); return true; }
                        if (isHovered(mX, mY, x + 8, sy + 29, COL_W - 16, 11)) { activeSlider = "melee_cps"; updateSlider(mX); return true; }
                        if (isHovered(mX, mY, x + 8, sy + 49, COL_W - 16, 11)) { activeSlider = "melee_rot"; updateSlider(mX); return true; }
                        if (isHovered(mX, mY, x + 8, sy + 69, COL_W - 16, 11)) { activeSlider = "melee_fov"; updateSlider(mX); return true; }
                        if (isHovered(mX, mY, x + 8, sy + 89, COL_W - 16, 11)) { activeSlider = "melee_delay"; updateSlider(mX); return true; }
                        if (isHovered(mX, mY, x + 8, sy + 109, COL_W - 16, 11)) { activeSlider = "melee_miss"; updateSlider(mX); return true; }
                    } else if (mod instanceof ViewModelModule && button == 0) {
                        if (isHovered(mX, mY, x + 8, sy + 9, COL_W - 16, 11)) { activeSlider = "hand_x"; updateSlider(mX); return true; }
                        if (isHovered(mX, mY, x + 8, sy + 29, COL_W - 16, 11)) { activeSlider = "hand_y"; updateSlider(mX); return true; }
                        if (isHovered(mX, mY, x + 8, sy + 49, COL_W - 16, 11)) { activeSlider = "hand_z"; updateSlider(mX); return true; }
                        if (isHovered(mX, mY, x + 8, sy + 69, COL_W - 16, 11)) { activeSlider = "hand_s"; updateSlider(mX); return true; }
                    }
                    curY += expH + 2;
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        double mX = mouseX / guiScale;
        double mY = mouseY / guiScale;
        if (button == 0) {
            if (draggingCat != null) {
                panelPos.put(draggingCat, new int[]{(int) (mX - dragOffX), (int) (mY - dragOffY)});
                return true;
            }
            if (draggingColorPanel) {
                colorPanelPos = new int[]{(int) (mX - dragOffX), (int) (mY - dragOffY)};
                return true;
            }
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            draggingCat = null;
            draggingColorPanel = false;
            if (activeSlider != null) {
                activeSlider = null;
                ConfigManager.save();
            }
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (searchFocused && !Character.isISOControl(chr) && searchQuery.length() < 20) {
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
