package com.lestavisual.module;

import com.lestavisual.render.RenderUtil;
import com.lestavisual.render.SmoothFontRenderer;
import com.lestavisual.theme.ColorEngine;
import net.minecraft.client.gui.DrawContext;

public abstract class HudWidget extends Module {
    private float x, y;
    private float scale = 1.0f;
    private int baseWidth = 100, baseHeight = 24;

    public HudWidget(String name, String description, Category category, boolean defaultEnabled, float defaultX, float defaultY, String... modes) {
        super(name, description, category, defaultEnabled, modes);
        this.x = defaultX;
        this.y = defaultY;
    }

    public float getX() { return x; }
    public float getY() { return y; }
    public float getScale() { return scale; }

    public void setPosition(float x, float y) {
        this.x = Math.max(2, x);
        this.y = Math.max(2, y);
    }

    public void setScale(float scale) {
        this.scale = Math.max(0.65f, Math.min(1.65f, scale));
    }

    protected void setBaseSize(int w, int h) {
        this.baseWidth = w;
        this.baseHeight = h;
    }

    public float getScaledWidth() { return baseWidth * scale; }
    public float getScaledHeight() { return baseHeight * scale; }

    public boolean isHovered(double mouseX, double mouseY) {
        return mouseX >= x && mouseX <= x + getScaledWidth()
                && mouseY >= y && mouseY <= y + getScaledHeight();
    }

    @Override
    public final void onRenderHud(DrawContext context, boolean chatOpen) {
        context.getMatrices().push();
        context.getMatrices().translate(x, y, 0);
        context.getMatrices().scale(scale, scale, 1.0f);

        renderWidget(context, chatOpen);

        if (chatOpen) {
            int accent = ColorEngine.getUiColor();
            RenderUtil.drawSmoothBorder(context, -2, -2, baseWidth + 4, baseHeight + 4, 4, accent);
            String tag = getName() + " (" + Math.round(scale * 100) + "%)";
            SmoothFontRenderer.regular().draw(context, tag, 0, -13, accent);
        }

        context.getMatrices().pop();
    }

    protected abstract void renderWidget(DrawContext context, boolean chatOpen);
}
