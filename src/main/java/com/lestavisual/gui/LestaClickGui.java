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
import net.minecraft.util.math.RotationAxis;

import java.util.List;

public class LestaClickGui extends Screen {
    private static Category selectedCategory = Category.VISUALS;
    public static float guiScale = 1.0f;

    private int guiX = -1, guiY = -1;
    private boolean dragging = false;
    private int dragOffX = 0, dragOffY = 0;

    private float openAnim = 0.0f;
    private float tiltX = 0.0f, tiltY = 0.0f;
    private String activeSlider = null;

    public LestaClickGui() {
        super(Text.literal("Lesta Visual 3D"));
    }

    @Override
    protected void init() {
        openAnim = 0.72f;
        if (guiX == -1 || guiY == -1) {
            guiX = (this.width - 470) / 2;
            guiY = (this.height - 320) / 2;
        }
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x8A040408);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);

        int panelW = 470, panelH = 320;
        int cx = guiX + panelW / 2;
        int cy = guiY + panelH / 2;

        // Плавная физика появления + 3D-наклон за курсором
        openAnim += (1.0f - openAnim) * 0.22f;
        float targetTiltY = Math.max(-7f, Math.min(7f, (mouseX - cx) / 42f));
        float targetTiltX = Math.max(-6f, Math.min(6f, -(mouseY - cy) / 36f));
        tiltX += (targetTiltX - tiltX) * 0.14f;
        tiltY += (targetTiltY - tiltY) * 0.14f;

        double mX = (mouseX - guiX) / guiScale + guiX;
        double mY = (mouseY - guiY) / guiScale + guiY;

        if (activeSlider != null) {
            updateSlider(mX);
        }

        context.getMatrices().push();
        context.getMatrices().translate(cx, cy, 200);
        context.getMatrices().scale(guiScale * openAnim, guiScale * openAnim, 1.0f);
        context.getMatrices().multiply(RotationAxis.POSITIVE_X.rotationDegrees(tiltX));
        context.getMatrices().multiply(RotationAxis.POSITIVE_Y.rotationDegrees(tiltY));
        context.getMatrices().translate(-cx, -cy, 0);

        int x = guiX, y = guiY;
        int accent = ColorEngine.getAccent(0);

        RenderUtil.draw3DGlassPanel(context, x, y, panelW, panelH, accent);
        RenderUtil.drawGradientBar(context, x + 2, y, panelW - 4, 2, ColorEngine.getPrimary(), ColorEngine.getSecondary());

        // Шапка
        context.drawTextWithShadow(this.textRenderer, "LESTA VISUAL", x + 16, y + 13, accent);
        context.drawTextWithShadow(this.textRenderer, "v4.0 3D ENGINE", x + 16 + this.textRenderer.getWidth("LESTA VISUAL") + 8, y + 13, 0xFF64748B);

        // Кнопка Scale
        String scaleText = "Scale: " + Math.round(guiScale * 100) + "%";
        int scaleW = this.textRenderer.getWidth(scaleText) + 14;
        int scaleX = x + panelW - scaleW - 14;
        int scaleY = y + 9;
        boolean scaleHover = isHovered(mX, mY, scaleX, scaleY, scaleW, 19);
        RenderUtil.draw3DCard(context, scaleX, scaleY, scaleW, 19, scaleHover, false, accent);
        context.drawTextWithShadow(this.textRenderer, scaleText, scaleX + 7, scaleY + 6, 0xFFE2E8F0);

        context.fill(x + 12, y + 34, x + panelW - 12, y + 35, ColorEngine.BORDER_DIM);

        // Боковая панель категорий
        int catY = y + 44;
        for (Category cat : Category.values()) {
            boolean sel = (cat == selectedCategory);
            boolean hov = isHovered(mX, mY, x + 14, catY, 96, 26);
            RenderUtil.draw3DCard(context, x + 14, catY, 96, 26, hov, sel, accent);
            context.drawTextWithShadow(this.textRenderer, cat.label, x + 24, catY + 9, sel ? 0xFFFFFFFF : 0xFF94A3B8);
            catY += 32;
        }

        context.drawTextWithShadow(this.textRenderer, "ПКМ — режим", x + 15, y + panelH - 30, 0xFF475569);
        context.drawTextWithShadow(this.textRenderer, "T — HUD Editor", x + 15, y + panelH - 19, 0xFF475569);

        int contentX = x + 122;
        int contentY = y + 44;
        int contentW = panelW - 136;

        if (selectedCategory == Category.COLORS) {
            renderColorPanel(context, contentX, contentY, contentW, mX, mY);
        } else {
            List<Module> list = ModuleManager.getByCategory(selectedCategory);
            int modY = contentY;
            for (Module mod : list) {
                boolean hov = isHovered(mX, mY, contentX, modY, contentW, 30);
                RenderUtil.draw3DCard(context, contentX, modY, contentW, 30, hov, mod.isEnabled(), accent);
                context.drawTextWithShadow(this.textRenderer, mod.getName(), contentX + 10, modY + 5, 0xFFFFFFFF);
                if (mod.hasModes()) {
                    String modeTag = "[" + mod.getCurrentMode() + "]";
                    context.drawTextWithShadow(this.textRenderer, modeTag, contentX + 16 + this.textRenderer.getWidth(mod.getName()), modY + 5, ColorEngine.getSecondary());
                }
                context.drawTextWithShadow(this.textRenderer, mod.getDescription(), contentX + 10, modY + 17, 0xFF64748B);
                RenderUtil.drawToggleSwitch(context, contentX + contentW - 32, modY + 9, mod.isEnabled(), ColorEngine.getPrimary());
                modY += 33;
            }

            if (selectedCategory == Category.CAMERA) {
                renderHandSliders(context, contentX, modY + 6, contentW);
            }
        }

        context.getMatrices().pop();
    }

    private void renderColorPanel(DrawContext context, int x, int y, int w, double mX, double mY) {
        context.drawTextWithShadow(this.textRenderer, "Глобальный цвет всего визуала (3D, HUD, Небо)", x, y, 0xFFFFFFFF);

        // Primary Hue
        context.drawTextWithShadow(this.textRenderer, "Основной цвет (Primary)", x, y + 18, 0xFFCBD5E1);
        RenderUtil.drawHueBar(context, x, y + 30, w, 12);
        int pKnob = x + (int) (ColorEngine.primaryHue * (w - 4));
        RenderUtil.drawRoundedRect(context, pKnob, y + 28, 5, 16, 0xFFFFFFFF);

        // Secondary Hue
        context.drawTextWithShadow(this.textRenderer, "Дополнительный цвет (Secondary)", x, y + 52, 0xFFCBD5E1);
        RenderUtil.drawHueBar(context, x, y + 64, w, 12);
        int sKnob = x + (int) (ColorEngine.secondaryHue * (w - 4));
        RenderUtil.drawRoundedRect(context, sKnob, y + 62, 5, 16, 0xFFFFFFFF);

        // Glow slider
        context.drawTextWithShadow(this.textRenderer, "Яркость свечения (Glow): " + Math.round(ColorEngine.glowIntensity * 100) + "%", x, y + 86, 0xFFCBD5E1);
        RenderUtil.drawRoundedRect(context, x, y + 98, w, 10, 0xFF1A1A26);
        RenderUtil.drawGradientBar(context, x, y + 98, (int) (w * ColorEngine.glowIntensity), 10, ColorEngine.getPrimary(), ColorEngine.getSecondary());

        // Chroma Toggle
        boolean cHov = isHovered(mX, mY, x, y + 120, w, 26);
        RenderUtil.draw3DCard(context, x, y + 120, w, 26, cHov, ColorEngine.chromaMode, ColorEngine.getPrimary());
        context.drawTextWithShadow(this.textRenderer, "Chroma RGB (Перелив всех цветов)", x + 10, y + 129, 0xFFFFFFFF);
        RenderUtil.drawToggleSwitch(context, x + w - 32, y + 127, ColorEngine.chromaMode, ColorEngine.getPrimary());

        // Quick Presets
        context.drawTextWithShadow(this.textRenderer, "Быстрые пресеты:", x, y + 158, 0xFF94A3B8);
        String[] presets = {"Amethyst", "Crimson", "Cyber Mint", "Gold Luxe", "Chroma RGB"};
        int px = x;
        for (String pr : presets) {
            int pw = this.textRenderer.getWidth(pr) + 12;
            boolean hov = isHovered(mX, mY, px, y + 172, pw, 22);
            RenderUtil.draw3DCard(context, px, y + 172, pw, 22, hov, false, ColorEngine.getPrimary());
            context.drawTextWithShadow(this.textRenderer, pr, px + 6, y + 179, 0xFFE2E8F0);
            px += pw + 5;
        }
    }

    private void renderHandSliders(DrawContext context, int x, int y, int w) {
        context.drawTextWithShadow(this.textRenderer, "Положение рук (ViewModel Sliders):", x, y, 0xFFFFFFFF);
        drawFloatSlider(context, x, y + 15, w, "Сдвиг X: " + String.format("%.2f", ViewModelModule.handX), (ViewModelModule.handX + 0.5f));
        drawFloatSlider(context, x, y + 42, w, "Сдвиг Y: " + String.format("%.2f", ViewModelModule.handY), (ViewModelModule.handY + 0.5f));
        drawFloatSlider(context, x, y + 69, w, "Сдвиг Z: " + String.format("%.2f", ViewModelModule.handZ), (ViewModelModule.handZ + 0.5f));
        drawFloatSlider(context, x, y + 96, w, "Размер рук: " + String.format("%.2f", ViewModelModule.handScale), (ViewModelModule.handScale - 0.4f) / 0.8f);
    }

    private void drawFloatSlider(DrawContext context, int x, int y, int w, String label, float norm) {
        norm = Math.max(0f, Math.min(1f, norm));
        context.drawTextWithShadow(this.textRenderer, label, x, y, 0xFFCBD5E1);
        RenderUtil.drawRoundedRect(context, x, y + 11, w, 8, 0xFF1A1A26);
        RenderUtil.drawGradientBar(context, x, y + 11, (int) (w * norm), 8, ColorEngine.getPrimary(), ColorEngine.getSecondary());
    }

    private void updateSlider(double mX) {
        int contentX = guiX + 122;
        int contentW = 470 - 136;
        float norm = (float) Math.max(0.0, Math.min(1.0, (mX - contentX) / contentW));

        switch (activeSlider) {
            case "primary" -> { ColorEngine.chromaMode = false; ColorEngine.primaryHue = norm; }
            case "secondary" -> { ColorEngine.chromaMode = false; ColorEngine.secondaryHue = norm; }
            case "glow" -> ColorEngine.glowIntensity = 0.2f + norm * 0.8f;
            case "handX" -> ViewModelModule.handX = norm - 0.5f;
            case "handY" -> ViewModelModule.handY = norm - 0.5f;
            case "handZ" -> ViewModelModule.handZ = norm - 0.5f;
            case "handScale" -> ViewModelModule.handScale = 0.4f + norm * 0.8f;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int panelW = 470;
        int x = guiX, y = guiY;
        double mX = (mouseX - guiX) / guiScale + guiX;
        double mY = (mouseY - guiY) / guiScale + guiY;

        String scaleText = "Scale: " + Math.round(guiScale * 100) + "%";
        int scaleW = this.textRenderer.getWidth(scaleText) + 14;
        int scaleX = x + panelW - scaleW - 14;
        int scaleY = y + 9;

        if (button == 0) {
            if (isHovered(mX, mY, scaleX, scaleY, scaleW, 19)) {
                guiScale = (guiScale >= 1.14f) ? 0.85f : (guiScale + 0.15f);
                ConfigManager.save();
                return true;
            }
            if (isHovered(mX, mY, x, y, panelW, 34)) {
                dragging = true;
                dragOffX = (int) (mouseX - guiX);
                dragOffY = (int) (mouseY - guiY);
                return true;
            }
            int catY = y + 44;
            for (Category cat : Category.values()) {
                if (isHovered(mX, mY, x + 14, catY, 96, 26)) {
                    selectedCategory = cat;
                    return true;
                }
                catY += 32;
            }
        }

        int contentX = x + 122, contentY = y + 44, contentW = panelW - 136;

        if (selectedCategory == Category.COLORS && button == 0) {
            if (isHovered(mX, mY, contentX, contentY + 28, contentW, 16)) { activeSlider = "primary"; updateSlider(mX); return true; }
            if (isHovered(mX, mY, contentX, contentY + 62, contentW, 16)) { activeSlider = "secondary"; updateSlider(mX); return true; }
            if (isHovered(mX, mY, contentX, contentY + 96, contentW, 14)) { activeSlider = "glow"; updateSlider(mX); return true; }
            if (isHovered(mX, mY, contentX, contentY + 120, contentW, 26)) {
                ColorEngine.chromaMode = !ColorEngine.chromaMode;
                ConfigManager.save();
                return true;
            }
            String[] presets = {"Amethyst", "Crimson", "Cyber Mint", "Gold Luxe", "Chroma RGB"};
            int px = contentX;
            for (String pr : presets) {
                int pw = this.textRenderer.getWidth(pr) + 12;
                if (isHovered(mX, mY, px, contentY + 172, pw, 22)) {
                    ColorEngine.applyPreset(pr);
                    ConfigManager.save();
                    return true;
                }
                px += pw + 5;
            }
            return true;
        }

        List<Module> list = ModuleManager.getByCategory(selectedCategory);
        int modY = contentY;
        for (Module mod : list) {
            if (isHovered(mX, mY, contentX, modY, contentW, 30)) {
                if (button == 0) mod.toggle();
                else if (button == 1 && mod.hasModes()) mod.cycleMode();
                ConfigManager.save();
                return true;
            }
            modY += 33;
        }

        if (selectedCategory == Category.CAMERA && button == 0) {
            int sy = modY + 6;
            if (isHovered(mX, mY, contentX, sy + 24, contentW, 12)) { activeSlider = "handX"; updateSlider(mX); return true; }
            if (isHovered(mX, mY, contentX, sy + 51, contentW, 12)) { activeSlider = "handY"; updateSlider(mX); return true; }
            if (isHovered(mX, mY, contentX, sy + 78, contentW, 12)) { activeSlider = "handZ"; updateSlider(mX); return true; }
            if (isHovered(mX, mY, contentX, sy + 105, contentW, 12)) { activeSlider = "handScale"; updateSlider(mX); return true; }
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
            if (activeSlider != null) {
                activeSlider = null;
                ConfigManager.save();
            }
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private boolean isHovered(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean shouldPause() { return false; }
}
