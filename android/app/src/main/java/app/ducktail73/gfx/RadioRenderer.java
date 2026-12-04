package app.ducktail73.gfx;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;

import java.util.Locale;

/**
 * Draws the car-stereo face: chrome-trimmed brushed faceplate, backlit dial window with a
 * UKW/MW scale, dual concentric knobs, a STEREO lamp, a source plate and chrome piano keys.
 * The red dial needle is not drawn here: the widget shows it as a ProgressBar overlay so it can
 * move without re-sending this bitmap. {@link #needleX} gives the matching position.
 *
 * Original drawing in the idiom of early-70s German in-dash radios; no maker names or logos.
 */
public final class RadioRenderer {
    public static final int NEEDLE_RED = 0xFFE63B2E;
    private static final int AMBER = 0xFFF4BD68;
    private static final int AMBER_GLOW = 0xFFFF9A2E;
    private static final int PHOSPHOR = 0xFFDCE8CD;
    private static final int PHOSPHOR_GLOW = 0xFF8FD6A0;
    private static final int UNLIT = 0xFF4A463F;
    private static final int MESSAGE = 0xFFB4AEA2;
    private static final int CREAM = 0xFFECE8DC;
    private static final int ENGRAVED = 0xFF7A766D;
    private static final String[] KEYS = {"prev", "play", "next", "minus", "plus"};

    private final Res res;
    private final Typeface bold;
    private final Typeface medium;
    private final Typeface wideFace;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Matrix m = new Matrix();
    private final RectF tmp = new RectF();

    public RadioRenderer(Res res) {
        this.res = res;
        bold = res.font("barlow-sc-600.ttf");
        medium = res.font("barlow-sc-500.ttf");
        wideFace = res.font("michroma.ttf");
    }

    public static boolean isWide(float w, float h) {
        return w >= h * RadioLayout.WIDE_ASPECT;
    }

    /**
     * Layout variant for a widget of w x h: an index into RadioLayout.TALL_FRACTION. Tall widgets
     * get the classic face letterboxed at about RadioLayout.FACE_ASPECT instead of a stretched one.
     */
    public static int tallVariant(float w, float h) {
        if (isWide(w, h)) return 0;
        float a = w / h;
        int best = 0;
        double bestErr = Double.MAX_VALUE;
        for (int i = 0; i < RadioLayout.TALL_FRACTION.length; i++) {
            double err = Math.abs(Math.log(a / RadioLayout.TALL_FRACTION[i] / RadioLayout.FACE_ASPECT));
            if (err < bestErr) {
                bestErr = err;
                best = i;
            }
        }
        return best;
    }

    /** The needle band (overlay area) in pixels for a face of w x h. */
    public static RectF band(float w, float h) {
        return rect(isWide(w, h) ? RadioLayout.W_NEEDLE : RadioLayout.C_NEEDLE, w, h);
    }

    /** Needle centre for a position 0..1: 2dp inside both ends of the band. */
    public static float needleX(RectF band, float pos, float density) {
        return band.left + 2f * density + clamp01(pos) * (band.width() - 4f * density);
    }

    /**
     * ProgressBar level 0..1 that puts the overlay needle at {@link #needleX}. The needle sits 2dp
     * left of the drawn end of its 4dp-wide nine-patch, so the level starts at 4dp / band width.
     */
    public static float needleLevel(float pos, float bandWidthPx, float density) {
        float min = Math.min(0.5f, 4f * density / Math.max(1f, bandWidthPx));
        return min + clamp01(pos) * (1f - min);
    }

    public Bitmap render(int w, int h, float density, RadioState s) {
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        draw(new Canvas(b), w, h, density, s);
        return b;
    }

    public void draw(Canvas c, int w, int h, float dp, RadioState s) {
        boolean wide = isWide(w, h);
        float light = s.light();
        drawPlate(c, rect(wide ? RadioLayout.W_PLATE : RadioLayout.C_PLATE, w, h), wide);
        drawDial(c, rect(wide ? RadioLayout.W_DIAL : RadioLayout.C_DIAL, w, h), band(w, h), dp, s, light, wide);
        drawKnob(c, rect(wide ? RadioLayout.W_KNOB_L : RadioLayout.C_KNOB_L, w, h), 135f + 270f * clamp01(s.volume));
        drawKnob(c, rect(wide ? RadioLayout.W_KNOB_R : RadioLayout.C_KNOB_R, w, h), 135f + 270f * ((s.seed & 0x3FF) / 1023f));
        if (!wide) {
            drawLampPlate(c, rect(RadioLayout.C_PLATE_L, w, h), s.mode == RadioState.PLAYING);
            drawSourcePlate(c, rect(RadioLayout.C_PLATE_R, w, h), s, light);
            drawKeys(c, rect(RadioLayout.C_KEYS, w, h), s.mode == RadioState.PLAYING);
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Faceplate
    // ---------------------------------------------------------------------------------------------

    private void drawPlate(Canvas c, RectF r, boolean wide) {
        float h = r.height();
        float rr = h * (wide ? 0.13f : 0.075f);
        // Soft drop shadow from stacked translucent shapes (works on every canvas).
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        int layers = 8;
        float spread = h * (wide ? 0.028f : 0.03f);
        for (int i = layers; i >= 1; i--) {
            float o = spread * i / layers;
            tmp.set(r.left - o * 0.3f, r.top + o * 0.25f, r.right + o * 0.3f, r.bottom + o);
            p.setColor(Color.argb(Math.round(255 * 0.075f * (1f - (i - 1f) / layers)), 0, 0, 0));
            c.drawRoundRect(tmp, rr + o, rr + o, p);
        }
        // Chrome trim.
        shade(new LinearGradient(0, r.top, 0, r.bottom,
                new int[]{0xFFF6F7F8, 0xFFCDD1D6, 0xFF8C9299, 0xFFB9BEC4, 0xFF686E75, 0xFF3A3E43},
                new float[]{0f, 0.07f, 0.42f, 0.53f, 0.86f, 1f}, Shader.TileMode.CLAMP));
        c.drawRoundRect(r, rr, rr, p);
        float t = Math.max(2f, h * (wide ? 0.026f : 0.018f));
        tmp.set(r);
        tmp.inset(t * 0.55f, t * 0.55f);
        p.setShader(null);
        p.setColor(0xFF141519);
        c.drawRoundRect(tmp, rr - t * 0.55f, rr - t * 0.55f, p);
        // Brushed black face.
        RectF face = new RectF(r);
        face.inset(t, t);
        float fr = Math.max(1f, rr - t);
        Bitmap tile = res.bitmap("radio/face_tile.png");
        if (tile != null) {
            BitmapShader bs = new BitmapShader(tile, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
            float k = Math.max(1f, h / 380f);
            m.setScale(k, k);
            m.postTranslate(face.left, face.top);
            bs.setLocalMatrix(m);
            shade(bs);
        } else {
            p.setColor(0xFF17181A);
        }
        c.drawRoundRect(face, fr, fr, p);
        shade(new LinearGradient(0, face.top, 0, face.bottom,
                new int[]{0x26FFFFFF, 0x00FFFFFF, 0x00000000, 0x59000000},
                new float[]{0f, 0.2f, 0.6f, 1f}, Shader.TileMode.CLAMP));
        c.drawRoundRect(face, fr, fr, p);
        p.setShader(null);
        // Highlight along the upper inner edge.
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1f, h * 0.004f));
        p.setColor(0x33FFFFFF);
        c.drawLine(face.left + fr, face.top + p.getStrokeWidth() / 2f, face.right - fr, face.top + p.getStrokeWidth() / 2f, p);
        p.setStyle(Paint.Style.FILL);
    }

    // ---------------------------------------------------------------------------------------------
    // Dial
    // ---------------------------------------------------------------------------------------------

    private void drawDial(Canvas c, RectF d, RectF band, float dp, RadioState s, float light, boolean wide) {
        float h = d.height();
        float rr = h * 0.085f;
        // Chrome bezel with a dark lower lip.
        shade(new LinearGradient(0, d.top, 0, d.bottom,
                new int[]{0xFF34373B, 0xFFEDEFF2, 0xFF9AA0A7, 0xFFCDD2D7, 0xFF50555B},
                new float[]{0f, 0.06f, 0.5f, 0.9f, 1f}, Shader.TileMode.CLAMP));
        c.drawRoundRect(d, rr, rr, p);
        float t = Math.max(2f, h * 0.034f);
        RectF g = new RectF(d);
        g.inset(t, t);
        float gr = Math.max(1f, rr - t);
        int lit = s.phosphor ? PHOSPHOR : AMBER;
        int glow = s.phosphor ? PHOSPHOR_GLOW : AMBER_GLOW;

        Path glass = new Path();
        glass.addRoundRect(g, gr, gr, Path.Direction.CW);
        c.save();
        c.clipPath(glass);
        shade(new LinearGradient(0, g.top, 0, g.bottom,
                new int[]{0xFF0B0A08, 0xFF16130E, 0xFF0A0907}, null, Shader.TileMode.CLAMP));
        c.drawRect(g, p);
        if (light > 0f) {
            float rad = Math.max(g.width(), g.height()) * 0.6f;
            shade(new RadialGradient(g.centerX(), g.centerY() + g.height() * 0.12f, rad,
                    new int[]{alpha(glow, 0.30f * light), alpha(glow, 0.11f * light), alpha(glow, 0f)},
                    new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
            c.drawRect(g, p);
        }
        p.setShader(null);
        int ink = mix(UNLIT, lit, light);
        drawScale(c, g, band, dp, ink);
        drawTitles(c, g, band, s, s.mode == RadioState.OFF ? MESSAGE : ink, light, glow);
        // Depth under the bezel and a faint glare across the glass.
        shade(new LinearGradient(0, g.top, 0, g.top + g.height() * 0.16f,
                new int[]{0x99000000, 0x00000000}, null, Shader.TileMode.CLAMP));
        c.drawRect(g, p);
        p.setShader(null);
        Path glare = new Path();
        glare.moveTo(g.left + g.width() * 0.6f, g.top);
        glare.lineTo(g.left + g.width() * 0.75f, g.top);
        glare.lineTo(g.left + g.width() * 0.52f, g.bottom);
        glare.lineTo(g.left + g.width() * 0.37f, g.bottom);
        glare.close();
        p.setColor(0x0DFFFFFF);
        c.drawPath(glare, p);
        c.restore();
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1f, h * 0.008f));
        p.setColor(0xCC000000);
        c.drawRoundRect(g, gr, gr, p);
        p.setStyle(Paint.Style.FILL);
        if (wide) {
            // No plates on the one-row face: the STEREO lamp sits in the dial corner.
            float lr = g.height() * 0.045f;
            drawLamp(c, g.right - g.height() * 0.13f, g.top + g.height() * 0.15f, lr, s.mode == RadioState.PLAYING);
        }
    }

    private void drawScale(Canvas c, RectF g, RectF b, float dp, int ink) {
        float bh = b.height();
        float x0 = b.left + 2f * dp, x1 = b.right - 2f * dp, xw = x1 - x0;
        float sw = Math.max(1f, bh * 0.011f);
        p.setShader(null);
        p.setColor(ink);
        p.setStrokeCap(Paint.Cap.BUTT);
        // UKW 87.5-108.5 MHz, linear.
        float yU = b.top + bh * 0.47f;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(sw);
        c.drawLine(x0, yU, x1, yU, p);
        for (int i = 0; i <= 42; i++) {
            float x = x0 + i * 0.5f / 21f * xw;
            boolean major = i % 4 == 1; // even MHz
            float len = major ? 0.17f : (i % 2 == 1 ? 0.11f : 0.06f);
            p.setStrokeWidth(major ? sw * 1.7f : sw);
            c.drawLine(x, yU - bh * len, x, yU, p);
        }
        p.setStyle(Paint.Style.FILL);
        p.setTypeface(bold);
        p.setLetterSpacing(0f);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(bh * 0.2f);
        float step2 = xw * 2f / 21f;
        int every = p.measureText("108") * 1.3f > step2 ? 4 : 2;
        for (int mhz = 88; mhz <= 108; mhz += every) {
            c.drawText(String.valueOf(mhz), x0 + (mhz - 87.5f) / 21f * xw, b.top + bh * 0.25f, p);
        }
        // MW 520-1620 kHz, logarithmic like the real thing.
        float yM = b.top + bh * 0.6f;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(sw);
        c.drawLine(x0, yM, x1, yM, p);
        for (int k = 550; k <= 1600; k += 50) {
            c.drawLine(x0 + mw(k) * xw, yM, x0 + mw(k) * xw, yM + bh * 0.06f, p);
        }
        int[] major = {530, 600, 700, 800, 900, 1000, 1200, 1400, 1600};
        p.setStrokeWidth(sw * 1.7f);
        for (int k : major) c.drawLine(x0 + mw(k) * xw, yM, x0 + mw(k) * xw, yM + bh * 0.12f, p);
        p.setStyle(Paint.Style.FILL);
        p.setTextSize(bh * 0.17f);
        float lastRight = -1e9f;
        for (int k : major) {
            String label = String.valueOf(k / 10);
            float x = x0 + mw(k) * xw;
            float half = p.measureText(label) / 2f;
            if (x - half < lastRight + bh * 0.06f) continue;
            c.drawText(label, x, b.top + bh * 0.9f, p);
            lastRight = x + half;
        }
        // Band names in the margins when there is room.
        p.setTextSize(bh * 0.14f);
        float lx = (g.left + b.left) / 2f, rx = (b.right + g.right) / 2f;
        float lAvail = b.left - g.left - 2f * dp, rAvail = g.right - b.right - 2f * dp;
        p.setColor(alpha(ink, 0.85f));
        if (p.measureText("UKW") <= lAvail) {
            c.drawText("UKW", lx, b.top + bh * 0.25f, p);
            c.drawText("MW", lx, b.top + bh * 0.9f, p);
        }
        if (p.measureText("MHz") <= rAvail) {
            c.drawText("MHz", rx, b.top + bh * 0.25f, p);
            c.drawText("kHz", rx, b.top + bh * 0.9f, p);
        }
    }

    private static float mw(int kHz) {
        return (float) (Math.log(kHz / 520.0) / Math.log(1620.0 / 520.0));
    }

    private void drawTitles(Canvas c, RectF g, RectF band, RadioState s, int ink, float light, int glow) {
        float top = g.top, th = band.top - g.top;
        float maxW = g.width() - g.height() * 0.2f;
        float cx = g.centerX();
        String title = s.mode == RadioState.OFF ? s.title : s.title.toUpperCase(Locale.ROOT);
        String artist = s.mode == RadioState.OFF ? s.artist : s.artist.toUpperCase(Locale.ROOT);
        p.setStyle(Paint.Style.FILL);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTypeface(bold);
        p.setLetterSpacing(0.03f);
        p.setTextSize(th * 0.36f);
        String t = fit(title, maxW, 0.7f);
        float ty = top + th * 0.5f;
        if (light > 0.05f && s.mode != RadioState.OFF) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(p.getTextSize() * 0.1f);
            p.setColor(alpha(glow, 0.2f * light));
            c.drawText(t, cx, ty, p);
            p.setStyle(Paint.Style.FILL);
        }
        p.setColor(ink);
        c.drawText(t, cx, ty, p);
        p.setTypeface(medium);
        p.setLetterSpacing(0.05f);
        p.setTextSize(th * 0.24f);
        String a = fit(artist, maxW, 0.75f);
        p.setColor(alpha(ink, 0.78f));
        c.drawText(a, cx, top + th * 0.86f, p);
        p.setLetterSpacing(0f);
    }

    // ---------------------------------------------------------------------------------------------
    // Knobs
    // ---------------------------------------------------------------------------------------------

    private void drawKnob(Canvas c, RectF k, float angleDeg) {
        float d = Math.min(k.width(), k.height()) * 0.94f;
        float cx = k.centerX(), cy = k.centerY();
        // Recess in the faceplate with a thin chrome ring.
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFF060607);
        c.drawCircle(cx, cy, d * 0.53f, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1f, d * 0.014f));
        shade(new LinearGradient(cx - d * 0.5f, cy - d * 0.5f, cx + d * 0.5f, cy + d * 0.5f,
                new int[]{0xFFEFF1F3, 0xFF6C7279, 0xFFB9BEC4, 0xFF3A3E43}, null, Shader.TileMode.CLAMP));
        c.drawCircle(cx, cy, d * 0.545f, p);
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
        float size = d / 0.84f;
        Bitmap spr = res.bitmap(size > 200f ? "radio/knob_384.png" : "radio/knob_192.png");
        if (spr != null) {
            m.setScale(size / spr.getWidth(), size / spr.getHeight());
            m.postTranslate(cx - size / 2f, cy - size / 2f);
            c.drawBitmap(spr, m, p);
        }
        // Pointer: engraved line on the spun cap and a white dot on the fluted skirt.
        double a = Math.toRadians(angleDeg);
        float ca = (float) Math.cos(a), sa = (float) Math.sin(a);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(d * 0.026f);
        float off = d * 0.008f;
        p.setColor(0x80FFFFFF);
        c.drawLine(cx + ca * d * 0.16f + off, cy + sa * d * 0.16f + off, cx + ca * d * 0.29f + off, cy + sa * d * 0.29f + off, p);
        p.setColor(0xE61E2124);
        c.drawLine(cx + ca * d * 0.16f, cy + sa * d * 0.16f, cx + ca * d * 0.29f, cy + sa * d * 0.29f, p);
        p.setStrokeCap(Paint.Cap.BUTT);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFFE9E5D9);
        c.drawCircle(cx + ca * d * 0.447f, cy + sa * d * 0.447f, d * 0.019f, p);
    }

    // ---------------------------------------------------------------------------------------------
    // Plates and keys (two-row face only)
    // ---------------------------------------------------------------------------------------------

    private RectF smallPlate(Canvas c, RectF r) {
        float rr = r.height() * 0.14f;
        shade(new LinearGradient(0, r.top, 0, r.bottom,
                new int[]{0xFF2A2C30, 0xFFB4B9BF, 0xFF7D838A, 0xFF3E4247},
                new float[]{0f, 0.12f, 0.6f, 1f}, Shader.TileMode.CLAMP));
        c.drawRoundRect(r, rr, rr, p);
        RectF in = new RectF(r);
        float t = Math.max(1.5f, r.height() * 0.045f);
        in.inset(t, t);
        shade(new LinearGradient(0, in.top, 0, in.bottom, new int[]{0xFF09090A, 0xFF151618}, null, Shader.TileMode.CLAMP));
        c.drawRoundRect(in, Math.max(1f, rr - t), Math.max(1f, rr - t), p);
        p.setShader(null);
        return in;
    }

    private void drawLamp(Canvas c, float lx, float ly, float lr, boolean on) {
        if (on) {
            shade(new RadialGradient(lx, ly, lr * 3.4f, new int[]{0x99FF5A2A, 0x2EFF5A2A, 0x00FF5A2A},
                    new float[]{0f, 0.42f, 1f}, Shader.TileMode.CLAMP));
            c.drawCircle(lx, ly, lr * 3.4f, p);
        }
        shade(new RadialGradient(lx - lr * 0.3f, ly - lr * 0.3f, lr * 1.35f,
                on ? new int[]{0xFFFFE6B8, 0xFFFF6B32, 0xFFB3220F} : new int[]{0xFF6B3229, 0xFF3B1712, 0xFF1F0B08},
                new float[]{0f, 0.45f, 1f}, Shader.TileMode.CLAMP));
        c.drawCircle(lx, ly, lr, p);
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(1f, lr * 0.2f));
        p.setColor(0xFF9AA0A7);
        c.drawCircle(lx, ly, lr * 1.12f, p);
        p.setStyle(Paint.Style.FILL);
    }

    private void drawLampPlate(Canvas c, RectF r, boolean on) {
        RectF in = smallPlate(c, r);
        float h = in.height();
        drawLamp(c, in.centerX(), in.top + h * 0.37f, h * 0.12f, on);
        p.setTypeface(wideFace);
        p.setTextAlign(Paint.Align.CENTER);
        p.setLetterSpacing(0.08f);
        fitSize("STEREO", h * 0.15f, in.width() * 0.8f);
        p.setColor(on ? 0xFFF0D9B5 : 0xFF6F6B63);
        c.drawText("STEREO", in.centerX(), in.top + h * 0.82f, p);
        p.setLetterSpacing(0f);
    }

    private void drawSourcePlate(Canvas c, RectF r, RadioState s, float light) {
        RectF in = smallPlate(c, r);
        float h = in.height();
        p.setTypeface(wideFace);
        p.setTextAlign(Paint.Align.CENTER);
        p.setLetterSpacing(0.08f);
        fitSize("QUELLE", h * 0.13f, in.width() * 0.8f);
        p.setColor(ENGRAVED);
        c.drawText("QUELLE", in.centerX(), in.top + h * 0.34f, p);
        boolean has = s.mode >= RadioState.PAUSED && s.source != null && !s.source.isEmpty();
        String src = has ? s.source.toUpperCase(Locale.ROOT) : "—";
        p.setTypeface(bold);
        p.setLetterSpacing(0.04f);
        p.setTextSize(h * 0.3f);
        src = fit(src, in.width() * 0.86f, 0.6f);
        p.setColor(has ? mix(0xFF8E8A80, CREAM, light) : 0xFF6E6A62);
        c.drawText(src, in.centerX(), in.top + h * 0.76f, p);
        p.setLetterSpacing(0f);
    }

    private void drawKeys(Canvas c, RectF k, boolean playing) {
        float cell = k.width() / KEYS.length;
        float rr = k.height() * 0.08f;
        shade(new LinearGradient(0, k.top, 0, k.bottom, new int[]{0xFF020203, 0xFF0C0C0D}, null, Shader.TileMode.CLAMP));
        tmp.set(k.left + cell * 0.03f, k.top + k.height() * 0.08f, k.right - cell * 0.03f, k.bottom - k.height() * 0.04f);
        c.drawRoundRect(tmp, rr, rr, p);
        p.setShader(null);
        float kw = cell * 0.98f, kh = kw * 120f / 174f;
        if (kh > k.height() * 0.98f) {
            kh = k.height() * 0.98f;
            kw = kh * 174f / 120f;
        }
        String size = kh > 125f ? "240" : "120";
        for (int i = 0; i < KEYS.length; i++) {
            boolean down = playing && i == 1; // the play key latches down while playing
            Bitmap b = res.bitmap("radio/key_" + KEYS[i] + "_" + (down ? "down" : "up") + "_" + size + ".png");
            if (b == null) continue;
            float cx = k.left + cell * (i + 0.5f), cy = k.centerY();
            tmp.set(cx - kw / 2f, cy - kh / 2f, cx + kw / 2f, cy + kh / 2f);
            c.drawBitmap(b, null, tmp, p);
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------------------------------------

    /** Shader fills are modulated by the paint's alpha: reset it so no earlier translucent colour leaks in. */
    private void shade(Shader s) {
        p.setShader(s);
        p.setColor(0xFF000000);
    }

    /** Shrinks the paint's text size down to minScale, then ellipsizes. */
    private String fit(String s, float maxW, float minScale) {
        if (s == null) return "";
        float w = p.measureText(s);
        if (w <= maxW) return s;
        p.setTextSize(p.getTextSize() * Math.max(minScale, maxW / w));
        if (p.measureText(s) <= maxW) return s;
        String ell = "…";
        int lo = 0, hi = s.length();
        while (lo < hi) {
            int mid = (lo + hi + 1) / 2;
            if (p.measureText(s.substring(0, mid) + ell) <= maxW) lo = mid;
            else hi = mid - 1;
        }
        if (lo > 0 && Character.isHighSurrogate(s.charAt(lo - 1))) lo--;
        return s.substring(0, lo).trim() + ell;
    }

    private void fitSize(String s, float size, float maxW) {
        p.setTextSize(size);
        float w = p.measureText(s);
        if (w > maxW) p.setTextSize(size * maxW / w);
    }

    static RectF rect(float[] f, float w, float h) {
        return new RectF(f[0] * w, f[1] * h, f[2] * w, f[3] * h);
    }

    static float clamp01(float v) {
        return v < 0f ? 0f : (v > 1f ? 1f : v);
    }

    static int alpha(int color, float a) {
        return (Math.round(clamp01(a) * Color.alpha(color)) << 24) | (color & 0xFFFFFF);
    }

    static int mix(int c0, int c1, float t) {
        t = clamp01(t);
        return Color.argb(
                Math.round(Color.alpha(c0) + (Color.alpha(c1) - Color.alpha(c0)) * t),
                Math.round(Color.red(c0) + (Color.red(c1) - Color.red(c0)) * t),
                Math.round(Color.green(c0) + (Color.green(c1) - Color.green(c0)) * t),
                Math.round(Color.blue(c0) + (Color.blue(c1) - Color.blue(c0)) * t));
    }
}
