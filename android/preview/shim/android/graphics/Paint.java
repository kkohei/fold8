package android.graphics;

import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.font.LineMetrics;
import java.awt.font.TextAttribute;
import java.awt.font.TextLayout;
import java.awt.geom.AffineTransform;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** JVM stand-in for android.graphics.Paint, with system-font fallback for CJK like Android's. */
public class Paint {
    public static final int ANTI_ALIAS_FLAG = 1;
    public static final int FILTER_BITMAP_FLAG = 2;

    public enum Style { FILL, STROKE, FILL_AND_STROKE }

    public enum Align { LEFT, CENTER, RIGHT }

    public enum Cap { BUTT, ROUND, SQUARE }

    public static class FontMetrics {
        public float top, ascent, descent, bottom, leading;
    }

    static final FontRenderContext FRC = new FontRenderContext(null, true, true);
    private static Font fallback;

    int flags;
    int color = 0xFF000000;
    Style style = Style.FILL;
    float strokeWidth;
    Cap cap = Cap.BUTT;
    Shader shader;
    Typeface typeface;
    float textSize = 12f;
    Align align = Align.LEFT;
    float letterSpacing;

    public Paint() {
    }

    public Paint(int flags) {
        this.flags = flags;
    }

    public void setAntiAlias(boolean on) {
        flags = on ? flags | ANTI_ALIAS_FLAG : flags & ~ANTI_ALIAS_FLAG;
    }

    public void setFilterBitmap(boolean on) {
        flags = on ? flags | FILTER_BITMAP_FLAG : flags & ~FILTER_BITMAP_FLAG;
    }

    public void setColor(int c) {
        color = c;
    }

    public int getColor() {
        return color;
    }

    public void setAlpha(int a) {
        color = (color & 0xFFFFFF) | ((a & 0xFF) << 24);
    }

    public int getAlpha() {
        return color >>> 24;
    }

    public void setStyle(Style s) {
        style = s;
    }

    public void setStrokeWidth(float w) {
        strokeWidth = w;
    }

    public float getStrokeWidth() {
        return strokeWidth;
    }

    public void setStrokeCap(Cap c) {
        cap = c;
    }

    public Shader setShader(Shader s) {
        shader = s;
        return s;
    }

    public Typeface setTypeface(Typeface t) {
        typeface = t;
        return t;
    }

    public void setTextSize(float s) {
        textSize = s;
    }

    public float getTextSize() {
        return textSize;
    }

    public void setTextAlign(Align a) {
        align = a;
    }

    public void setLetterSpacing(float em) {
        letterSpacing = em;
    }

    public float measureText(String s) {
        float w = 0f;
        for (Object[] r : runs(s)) w += layout((String) r[0], (Font) r[1]).getAdvance();
        return w;
    }

    public FontMetrics getFontMetrics() {
        LineMetrics lm = font(base()).getLineMetrics("Ag", FRC);
        FontMetrics m = new FontMetrics();
        m.ascent = -lm.getAscent();
        m.descent = lm.getDescent();
        m.top = m.ascent * 1.1f;
        m.bottom = m.descent * 1.1f;
        m.leading = lm.getLeading();
        return m;
    }

    void drawText(Graphics2D g, String s, float x, float y) {
        float w = measureText(s);
        float x0 = align == Align.CENTER ? x - w / 2f : (align == Align.RIGHT ? x - w : x);
        for (Object[] r : runs(s)) {
            TextLayout tl = layout((String) r[0], (Font) r[1]);
            if (style == Style.FILL) {
                tl.draw(g, x0, y);
            } else {
                Shape outline = tl.getOutline(AffineTransform.getTranslateInstance(x0, y));
                if (style == Style.FILL_AND_STROKE) g.fill(outline);
                g.draw(outline);
            }
            x0 += tl.getAdvance();
        }
    }

    private Font base() {
        return typeface != null ? typeface.font : Typeface.DEFAULT.font;
    }

    private Font font(Font base) {
        Map<TextAttribute, Object> attrs = new HashMap<>();
        attrs.put(TextAttribute.SIZE, textSize);
        if (letterSpacing != 0f) attrs.put(TextAttribute.TRACKING, letterSpacing);
        return base.deriveFont(attrs);
    }

    private static TextLayout layout(String s, Font f) {
        return new TextLayout(s.isEmpty() ? " " : s, f, FRC);
    }

    /** Runs the typeface can draw, and runs for the CJK fallback font. */
    private List<Object[]> runs(String s) {
        Font primary = font(base());
        Font fb = font(fallbackFont());
        List<Object[]> out = new ArrayList<>();
        int i = 0;
        while (i < s.length()) {
            boolean prim = primary.canDisplay(s.codePointAt(i));
            int j = i;
            while (j < s.length()) {
                int cp = s.codePointAt(j);
                if (primary.canDisplay(cp) != prim) break;
                j += Character.charCount(cp);
            }
            out.add(new Object[]{s.substring(i, j), prim ? primary : fb});
            i = j;
        }
        if (out.isEmpty()) out.add(new Object[]{"", primary});
        return out;
    }

    private static synchronized Font fallbackFont() {
        if (fallback == null) {
            String[] paths = {"/usr/share/fonts/opentype/ipafont-gothic/ipagp.ttf", "/usr/share/fonts/opentype/ipafont-gothic/ipag.ttf",
                    "/usr/share/fonts/truetype/fonts-japanese-gothic.ttf"};
            for (String p : paths) {
                if (new File(p).exists()) {
                    try {
                        fallback = Font.createFont(Font.TRUETYPE_FONT, new File(p));
                        break;
                    } catch (Exception ignored) {
                    }
                }
            }
            if (fallback == null) fallback = new Font("Dialog", Font.PLAIN, 1);
        }
        return fallback;
    }
}
