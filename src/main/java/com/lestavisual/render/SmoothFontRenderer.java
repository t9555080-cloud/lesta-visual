package com.lestavisual.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.*;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/**
 * Векторный рендерер сглаженного шрифта (через Java2D Anti-Aliased Font Atlas + GL Texture),
 * полностью заменяет пиксельный шрифт Minecraft в GUI и HUD Lesta Client!
 */
public class SmoothFontRenderer {
    private static class Glyph {
        final float u0, v0, u1, v1;
        final int width, height;
        Glyph(float u0, float v0, float u1, float v1, int width, int height) {
            this.u0 = u0; this.v0 = v0; this.u1 = u1; this.v1 = v1;
            this.width = width; this.height = height;
        }
    }

    private static final SmoothFontRenderer REGULAR = new SmoothFontRenderer(24, Font.PLAIN, "regular");
    private static final SmoothFontRenderer BOLD = new SmoothFontRenderer(26, Font.BOLD, "bold");
    private static final SmoothFontRenderer TITLE = new SmoothFontRenderer(44, Font.BOLD, "title");

    private final int fontSizePx;
    private final int fontStyle;
    private final String idSuffix;
    private final Map<Character, Glyph> glyphs = new HashMap<>();
    private Identifier texId = null;
    private int lineHeight = 14;
    private boolean initialized = false;
    private boolean failed = false;

    private SmoothFontRenderer(int fontSizePx, int fontStyle, String idSuffix) {
        this.fontSizePx = fontSizePx;
        this.fontStyle = fontStyle;
        this.idSuffix = idSuffix;
    }

    public static SmoothFontRenderer regular() { return REGULAR; }
    public static SmoothFontRenderer bold() { return BOLD; }
    public static SmoothFontRenderer title() { return TITLE; }

    private void ensureInit() {
        if (initialized || failed) return;
        try {
            // Собираем все символы ASCII + Кириллица + спецсимволы
            StringBuilder sb = new StringBuilder();
            for (char c = 32; c <= 126; c++) sb.append(c);
            for (char c = 0x0400; c <= 0x045F; c++) sb.append(c);
           sb.append("•|[]()+-=%:.,/\\\\!?<>_@#$^&*~№«»—–");
            String charset = sb.toString();

            Font font = pickModernFont(fontStyle, fontSizePx);

            BufferedImage dummy = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g0 = dummy.createGraphics();
            g0.setFont(font);
            FontMetrics fm0 = g0.getFontMetrics();
            int ascent = fm0.getAscent();
            int descent = fm0.getDescent();
            this.lineHeight = ascent + descent + 2;
            g0.dispose();

            int atlasW = 1024;
            int atlasH = 1024;
            BufferedImage atlas = new BufferedImage(atlasW, atlasH, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = atlas.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            g.setFont(font);
            g.setColor(Color.WHITE);

            int x = 4, y = 4;
            for (int i = 0; i < charset.length(); i++) {
                char c = charset.charAt(i);
                if (glyphs.containsKey(c)) continue;
                int cw = Math.max(1, fm0.charWidth(c));
                int ch = this.lineHeight;
                if (x + cw + 6 >= atlasW) {
                    x = 4;
                    y += ch + 6;
                }
                if (y + ch + 6 >= atlasH) break;

                g.drawString(String.valueOf(c), x, y + ascent);
                glyphs.put(c, new Glyph(
                        (float) x / atlasW,
                        (float) y / atlasH,
                        (float) (x + cw) / atlasW,
                        (float) (y + ch) / atlasH,
                        cw, ch
                ));
                x += cw + 6;
            }
            g.dispose();

            NativeImage nativeImg = new NativeImage(NativeImage.Format.RGBA, atlasW, atlasH, false);
            for (int py = 0; py < atlasH; py++) {
                for (int px = 0; px < atlasW; px++) {
                    int argb = atlas.getRGB(px, py);
                    nativeImg.setColorArgb(px, py, argb);
                }
            }

            NativeImageBackedTexture tex = new NativeImageBackedTexture(nativeImg);
            tex.setFilter(true, false); // Линейная фильтрация для идеальной гладкости
            this.texId = Identifier.of("lestavisual", "dynamic_font_" + idSuffix);
            MinecraftClient.getInstance().getTextureManager().registerTexture(this.texId, tex);
            this.initialized = true;
        } catch (Throwable t) {
            this.failed = true;
        }
    }

    private Font pickModernFont(int style, int size) {
        String[] candidates = {"Segoe UI", "Inter", "SF Pro Display", "Montserrat", "Roboto", "Arial", Font.SANS_SERIF};
        for (String name : candidates) {
            Font f = new Font(name, style, size);
            if (!f.getFamily().equals(Font.DIALOG) || name.equals(Font.SANS_SERIF)) {
                return f;
            }
        }
        return new Font(Font.SANS_SERIF, style, size);
    }

    public float getWidth(String text) {
        if (text == null || text.isEmpty()) return 0f;
        ensureInit();
        if (failed) {
            return MinecraftClient.getInstance().textRenderer.getWidth(text);
        }
        float scale = 0.5f; // Рендерим 2x текстуру в 0.5 масштабе для Retina-чёкости
        float w = 0f;
        for (int i = 0; i < text.length(); i++) {
            Glyph g = glyphs.get(text.charAt(i));
            w += (g != null ? g.width : 10) * scale;
        }
        return w;
    }

    public float getHeight() {
        ensureInit();
        return failed ? 9f : (lineHeight * 0.5f);
    }

    public String trimToWidth(String text, float maxWidth) {
        if (text == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            sb.append(text.charAt(i));
            if (getWidth(sb.toString()) > maxWidth) {
                sb.deleteCharAt(sb.length() - 1);
                break;
            }
        }
        return sb.toString();
    }

    public void draw(DrawContext context, String text, float x, float y, int color) {
        if (text == null || text.isEmpty()) return;
        ensureInit();
        if (failed) {
            context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, text, (int) x, (int) y, color);
            return;
        }

        float a = ((color >> 24) & 0xFF) / 255f;
        if (a <= 0.01f) a = 1.0f;
        float r = ((color >> 16) & 0xFF) / 255f;
        float g = ((color >> 8) & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(ShaderProgramKeys.POSITION_TEX_COLOR);
        RenderSystem.setShaderTexture(0, texId);

        Matrix4f mat = context.getMatrices().peek().getPositionMatrix();
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_TEXTURE_COLOR);

        float scale = 0.5f;
        float curX = x;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            Glyph gl = glyphs.get(c);
            if (gl == null) {
                curX += 6f;
                continue;
            }
            float w = gl.width * scale;
            float h = gl.height * scale;

            buf.vertex(mat, curX, y + h, 0).texture(gl.u0, gl.v1).color(r, g, b, a);
            buf.vertex(mat, curX + w, y + h, 0).texture(gl.u1, gl.v1).color(r, g, b, a);
            buf.vertex(mat, curX + w, y, 0).texture(gl.u1, gl.v0).color(r, g, b, a);
            buf.vertex(mat, curX, y, 0).texture(gl.u0, gl.v0).color(r, g, b, a);

            curX += w;
        }

        BuiltBuffer built = buf.endNullable();
        if (built != null) {
            BufferRenderer.drawWithGlobalProgram(built);
        }
        RenderSystem.disableBlend();
    }

    public void drawCentered(DrawContext context, String text, float centerX, float y, int color) {
        draw(context, text, centerX - getWidth(text) * 0.5f, y, color);
    }
}
