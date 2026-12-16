package com.lestavisual.render;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class UiFont {
    public static final Style REGULAR = Style.EMPTY.withFont(Identifier.of("lestavisual", "regular"));
    public static final Style BOLD = Style.EMPTY.withFont(Identifier.of("lestavisual", "bold"));
    public static final Style SMALL = Style.EMPTY.withFont(Identifier.of("lestavisual", "small"));
    public static final Style TITLE = Style.EMPTY.withFont(Identifier.of("lestavisual", "title"));

    public static Text styled(String text, Style style) {
        return Text.literal(text).setStyle(style);
    }

    public static void drawRegular(DrawContext ctx, TextRenderer tr, String text, int x, int y, int color) {
        ctx.drawText(tr, styled(text, REGULAR), x, y, color, false);
    }

    public static void drawBold(DrawContext ctx, TextRenderer tr, String text, int x, int y, int color) {
        ctx.drawText(tr, styled(text, BOLD), x, y, color, false);
    }

    public static void drawSmall(DrawContext ctx, TextRenderer tr, String text, int x, int y, int color) {
        ctx.drawText(tr, styled(text, SMALL), x, y, color, false);
    }

    public static void drawTitle(DrawContext ctx, TextRenderer tr, String text, int x, int y, int color) {
        ctx.drawText(tr, styled(text, TITLE), x, y, color, false);
    }

    public static void drawCentered(DrawContext ctx, TextRenderer tr, String text, Style style, int cx, int y, int color) {
        Text t = styled(text, style);
        int w = tr.getWidth(t);
        ctx.drawText(tr, t, cx - w / 2, y, color, false);
    }

    public static int width(TextRenderer tr, String text, Style style) {
        return tr.getWidth(styled(text, style));
    }

    public static String trim(TextRenderer tr, String text, Style style, int maxWidth) {
        if (width(tr, text, style) <= maxWidth) return text;
        int ellW = width(tr, "...", style);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            sb.append(text.charAt(i));
            if (width(tr, sb.toString(), style) + ellW > maxWidth) {
                sb.setLength(Math.max(0, sb.length() - 1));
                break;
            }
        }
        return sb.toString().trim() + "...";
    }
}
