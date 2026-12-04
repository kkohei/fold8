package app.ducktail73.preview;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import app.ducktail73.gfx.Motion;
import app.ducktail73.gfx.RadioRenderer;
import app.ducktail73.gfx.RadioState;
import app.ducktail73.gfx.Scene;

/**
 * Runs the app's own drawing code (app.ducktail73.gfx) on the JVM through a small Java2D version
 * of android.graphics, to make the widget preview image and wallpaper animation previews without
 * a device or emulator.
 *
 * usage: Preview widgets <assets> <outDir>
 *        Preview scene <assets> <framesDir> <kind> <aspect> <variant> <seconds> <fps> <width>
 */
public final class Preview {
    private static final float DENSITY = 2.75f;

    public static void main(String[] args) throws Exception {
        FileRes res = new FileRes(new File(args[1]));
        if ("widgets".equals(args[0])) widgets(res, new File(args[2]));
        else if ("scene".equals(args[0])) {
            scene(res, new File(args[2]), args[3], args[4], args[5], Float.parseFloat(args[6]), Integer.parseInt(args[7]), Integer.parseInt(args[8]));
        } else throw new IllegalArgumentException(args[0]);
    }

    // ---------------------------------------------------------------------------------------------
    // Widget
    // ---------------------------------------------------------------------------------------------

    private static void widgets(FileRes res, File out) throws IOException {
        out.mkdirs();
        RadioRenderer r = new RadioRenderer(res);
        RadioState jp = state(RadioState.PLAYING, "夜明けのアウトバーン", "ダックテイル・トリオ", "Musik", 0.38f, 0.55f);
        widget(r, jp, 1100, 560, new File(out, "widget-playing.png"));
        widget(r, state(RadioState.PLAYING, "Nachtfahrt", "Ducktail Trio", "Musik", 0.71f, 0.8f), 1100, 560, new File(out, "widget-playing-latin.png"));
        widget(r, state(RadioState.PAUSED, "Nachtfahrt", "Ducktail Trio", "Musik", 0.71f, 0.45f), 1100, 560, new File(out, "widget-paused.png"));
        RadioState standby = state(RadioState.STANDBY, "STANDBY", "音楽を再生すると曲名が表示されます", "", -1f, 0.5f);
        widget(r, standby, 1100, 560, new File(out, "widget-standby.png"));
        RadioState off = state(RadioState.OFF, "通知へのアクセスを許可してください", "タップして設定を開く", "", -1f, 0.5f);
        widget(r, off, 1100, 560, new File(out, "widget-no-access.png"));
        RadioState green = state(RadioState.PLAYING, "夜明けのアウトバーン", "ダックテイル・トリオ", "Musik", 0.38f, 0.55f);
        green.phosphor = true;
        widget(r, green, 1100, 560, new File(out, "widget-phosphor.png"));
        widget(r, jp, 1400, 300, new File(out, "widget-wide.png"));
        widget(r, jp, 820, 560, new File(out, "widget-3x2.png"));
        widget(r, jp, 1000, 500, new File(out, "widget_preview.png"));
    }

    private static RadioState state(int mode, String title, String artist, String source, float progress, float volume) {
        RadioState s = new RadioState();
        s.mode = mode;
        s.title = title;
        s.artist = artist;
        s.source = source;
        s.progress = progress;
        s.volume = volume;
        s.seed = mode >= RadioState.PAUSED ? RadioState.seedOf(title + artist) : 0;
        return s;
    }

    private static void widget(RadioRenderer r, RadioState s, int w, int h, File f) throws IOException {
        Bitmap b = r.render(w, h, DENSITY, s);
        if (s.mode >= RadioState.PAUSED) {
            // The live widget draws the needle as a ProgressBar overlay; paint the same here.
            Canvas c = new Canvas(b);
            RectF band = RadioRenderer.band(w, h);
            float x = RadioRenderer.needleX(band, s.needle(), DENSITY);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeWidth(3.4f * DENSITY);
            p.setColor(0x40E63B2E);
            c.drawLine(x, band.top + 2f * DENSITY, x, band.bottom - 2f * DENSITY, p);
            p.setStrokeWidth(1.6f * DENSITY);
            p.setColor(RadioRenderer.NEEDLE_RED);
            c.drawLine(x, band.top + 1.4f * DENSITY, x, band.bottom - 1.4f * DENSITY, p);
        }
        ImageIO.write(b.img, "png", f);
        System.out.println("wrote " + f);
    }

    // ---------------------------------------------------------------------------------------------
    // Wallpaper
    // ---------------------------------------------------------------------------------------------

    private static void scene(FileRes res, File dir, String kind, String aspect, String variant,
                              float seconds, int fps, int outW) throws IOException {
        dir.mkdirs();
        Scene s = Scene.load(res, kind, aspect, variant);
        Motion m = new Motion(1973);
        m.ignition();
        Bitmap frame = Bitmap.createBitmap(s.width, s.height, Bitmap.Config.ARGB_8888);
        int n = Math.round(seconds * fps);
        float t = 0f;
        long t0 = System.currentTimeMillis();
        for (int i = 0; i < n; i++) {
            // Physics at 60 Hz like the device, frames at the requested rate.
            int sub = Math.max(1, Math.round(60f / fps));
            for (int k = 0; k < sub; k++) {
                float dt = 1f / (fps * sub);
                t += dt;
                m.setDriving(t > 1.8f);
                m.setTrackPosition(63_000L + (long) (Math.max(0f, t - 1.8f) * 1000));
                m.step(dt);
            }
            Canvas c = new Canvas(frame);
            c.drawColor(0xFF0B0B0C);
            s.draw(c, m);
            BufferedImage small = downscale(frame.img, outW);
            ImageIO.write(small, "png", new File(dir, String.format("f%04d.png", i)));
        }
        System.out.printf("%s/%s/%s: %d frames in %.1f s (%.0f km/h at end)%n", kind, aspect, variant, n,
                (System.currentTimeMillis() - t0) / 1000f, m.speedKmh());
    }

    /** Progressive halving, then one bilinear step: close to an area filter. */
    static BufferedImage downscale(BufferedImage src, int outW) {
        int outH = Math.round(src.getHeight() * outW / (float) src.getWidth());
        BufferedImage cur = src;
        while (cur.getWidth() / 2 >= outW) {
            cur = resize(cur, cur.getWidth() / 2, cur.getHeight() / 2);
        }
        return resize(cur, outW, outH);
    }

    private static BufferedImage resize(BufferedImage src, int w, int h) {
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return out;
    }
}
