package app.ducktail73.wallpaper;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.View;
import android.view.WindowManager;

import app.ducktail73.gfx.Motion;
import app.ducktail73.gfx.Scene;

/** Settings-screen preview of the wallpaper on this screen's aspect, looping a short demo drive. */
public class ScenePreviewView extends View implements SceneLoader.Callback {
    private final Motion motion = new Motion(73);
    private final Matrix crop = new Matrix();
    private final Path clip = new Path();
    private int screenW, screenH;
    private Scene scene;
    private String sceneKey = "";
    private String loadingKey;
    private String kind = "drehzahl";
    private String variant = "weiss-rot";
    private float t;
    private long last;
    private boolean attached;

    public ScenePreviewView(Context c) {
        super(c);
        readScreen();
        motion.ignition();
    }

    /** The shape of the screen in use: the cover screen or the main screen on a Fold. */
    private void readScreen() {
        Rect b = getContext().getSystemService(WindowManager.class).getMaximumWindowMetrics().getBounds();
        screenW = Math.max(1, b.width());
        screenH = Math.max(1, b.height());
    }

    @Override
    protected void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        int w = screenW, h = screenH;
        readScreen();
        if (w != screenW || h != screenH) {
            requestLayout();
            setScene(kind, variant);
        }
    }

    public void setScene(String kind, String variant) {
        this.kind = kind;
        this.variant = variant;
        String aspect = Scene.aspectFor(screenW, screenH);
        String k = Scene.kindFor(kind, aspect);
        String key = SceneLoader.key(k, aspect, variant);
        if (key.equals(sceneKey)) {
            loadingKey = null; // back to the scene on screen: drop any load still in flight
            return;
        }
        if (key.equals(loadingKey)) return;
        loadingKey = key;
        SceneLoader.load(getContext(), k, aspect, variant, this);
    }

    @Override
    public void onSceneLoaded(String key, Scene s) {
        if (!key.equals(loadingKey)) return;
        loadingKey = null;
        if (s == null) return;
        scene = s;
        sceneKey = key;
        updateCrop();
        invalidate();
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int w = MeasureSpec.getSize(widthSpec);
        int h = Math.round(w * (float) screenH / screenW);
        int maxH = Math.round(screenH * 0.5f);
        if (h > maxH) {
            h = maxH;
            w = Math.round(h * (float) screenW / screenH);
        }
        setMeasuredDimension(w, h);
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        clip.reset();
        float r = 16f * getResources().getDisplayMetrics().density;
        clip.addRoundRect(new RectF(0, 0, w, h), r, r, Path.Direction.CW);
        updateCrop();
    }

    private void updateCrop() {
        Scene s = scene;
        if (s == null || getWidth() <= 0) return;
        float k = Math.max(getWidth() / (float) s.width, getHeight() / (float) s.height);
        crop.setScale(k, k);
        crop.postTranslate((getWidth() - s.width * k) / 2f, (getHeight() - s.height * k) / 2f);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        attached = true;
        last = 0;
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        attached = false;
        super.onDetachedFromWindow();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        last = 0;
        if (visibility == VISIBLE) invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        long now = SystemClock.uptimeMillis();
        float dt = last == 0 ? 1f / 60f : Math.min(0.1f, (now - last) / 1000f);
        last = now;
        t += dt;
        motion.setDriving(t > 1.8f && t < 15f);
        motion.setTrackPosition((long) (t * 1000));
        if (t > 21f) {
            t = 0f;
            motion.ignition();
        }
        motion.step(dt);
        c.save();
        c.clipPath(clip);
        c.drawColor(0xFF0B0B0C);
        if (scene != null) {
            c.concat(crop);
            scene.draw(c, motion);
        }
        c.restore();
        if (attached && getWindowVisibility() == VISIBLE) postInvalidateOnAnimation();
    }
}
