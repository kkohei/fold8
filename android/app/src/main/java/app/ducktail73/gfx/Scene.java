package app.ducktail73.gfx;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;

import java.io.IOException;

/**
 * One live-wallpaper scene at one aspect (W: main screen landscape, P: main screen portrait,
 * T: cover screen): a static background plus the parts that move. Drawn in scene pixels; the
 * caller scales it to the surface.
 */
public abstract class Scene {
    public static final String[] KINDS = {"drehzahl", "instrumente", "fuchs", "stripe"};
    public static final String[] ASPECTS = {"W", "P", "T"};
    private static final float[] ASPECT_RATIO = {2448f / 1848f, 1848f / 2448f, 1248f / 1972f};

    public final int width, height;
    protected final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    protected Bitmap bg;

    // Reflection bands: shaders built once, moved with a local matrix.
    private LinearGradient[] bands;
    private final Matrix bandMatrix = new Matrix();
    private boolean bandsDark;

    protected Scene(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public static Scene load(Res res, String kind, String aspect, String variant) throws IOException {
        String dir = "scenes/" + kind + "/" + aspect + "/";
        SceneLayout l = SceneLayout.read(res, dir, variant);
        if ("fuchs".equals(kind)) return new FuchsScene(res, dir, l, variant);
        if ("stripe".equals(kind)) return new StripeScene(res, dir, l, variant);
        return new GaugeScene(res, dir, l);
    }

    /** Asset aspect closest to a surface of w x h. */
    public static String aspectFor(int w, int h) {
        double r = Math.log((double) w / Math.max(1, h));
        int best = 0;
        double bestD = Double.MAX_VALUE;
        for (int i = 0; i < ASPECTS.length; i++) {
            double d = Math.abs(r - Math.log(ASPECT_RATIO[i]));
            if (d < bestD) {
                bestD = d;
                best = i;
            }
        }
        return ASPECTS[best];
    }

    /** The five-gauge cluster has no cover-screen layout; the tachometer stands in. */
    public static String kindFor(String kind, String aspect) {
        if ("instrumente".equals(kind) && "T".equals(aspect)) return "drehzahl";
        for (String k : KINDS) if (k.equals(kind)) return k;
        return "drehzahl";
    }

    public Bitmap background() {
        return bg;
    }

    /** True when the scene shows anything that follows the motion model. */
    public abstract boolean animates();

    public abstract void draw(Canvas c, Motion m);

    /**
     * Soft vertical reflections sliding over the paint (left to right: the car faces left), only
     * while moving. Light streaks on a dark body, faint dark ones on a light body.
     */
    protected void drawReflections(Canvas c, Motion m, boolean darkBody, float holeX, float holeY, float holeR) {
        float a = m.reflectionAlpha();
        if (a <= 0.004f) return;
        if (bands == null || bandsDark != darkBody) {
            bandsDark = darkBody;
            int rgb = darkBody ? 0xFFFFFF : 0x2B2721;
            float peak = darkBody ? 0.085f : 0.07f;
            float[] widths = {0.24f, 0.07f, 0.13f};
            float[] strength = {1f, 0.75f, 0.9f};
            bands = new LinearGradient[widths.length];
            for (int i = 0; i < widths.length; i++) {
                float bw = widths[i] * width;
                int mid = (Math.round(255 * peak * strength[i]) << 24) | rgb;
                bands[i] = new LinearGradient(-bw / 2f, 0f, bw / 2f, 0f, new int[]{rgb, mid, rgb}, null, Shader.TileMode.CLAMP);
            }
        }
        c.save();
        if (holeR > 0f) {
            Path hole = new Path();
            hole.addCircle(holeX, holeY, holeR, Path.Direction.CW);
            c.clipOutPath(hole);
        }
        c.rotate(-7f, width / 2f, height / 2f);
        float span = width * 1.7f;
        float[] offs = {0f, 0.38f, 0.69f};
        float ph = m.reflectionPhase();
        paint.setAlpha(Math.round(255 * a));
        for (int i = 0; i < bands.length; i++) {
            float x = Motion.mod(ph + offs[i], 1f) * span - 0.35f * width;
            bandMatrix.setTranslate(x, 0f);
            bands[i].setLocalMatrix(bandMatrix);
            paint.setShader(bands[i]);
            c.drawRect(x - width * 0.15f, -0.3f * height, x + width * 0.15f, 1.3f * height, paint);
        }
        paint.setShader(null);
        paint.setAlpha(255);
        c.restore();
    }
}
