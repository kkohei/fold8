package app.ducktail73.gfx;

import android.graphics.Bitmap;
import android.graphics.Canvas;

/** Tachometer alone ("drehzahl") or the five-gauge cluster ("instrumente"). */
final class GaugeScene extends Scene {
    private static final class Needle {
        int role;
        float x, y, min, max, a0, sweep, rest;
        Bitmap sprite, shadow;
        float px, py, spx, spy, dx, dy;
        float angle;
    }

    private final Needle[] needles;
    private final Bitmap[] fronts;
    private final float[] fx, fy;

    GaugeScene(Res res, String dir, SceneLayout l) {
        super(l.i("width"), l.i("height"));
        bg = res.bitmap(dir + l.s("bg"));
        int n = l.i("needles");
        needles = new Needle[n];
        for (int i = 0; i < n; i++) {
            String k = "needle." + i + ".";
            Needle nd = new Needle();
            nd.role = Motion.role(l.s(k + "role"));
            nd.x = l.f(k + "x");
            nd.y = l.f(k + "y");
            nd.min = l.f(k + "min");
            nd.max = l.f(k + "max");
            nd.a0 = l.f(k + "a0");
            nd.sweep = l.f(k + "sweep");
            nd.rest = l.f(k + "value");
            nd.sprite = res.bitmap(dir + l.s(k + "sprite"));
            nd.px = l.f(k + "px");
            nd.py = l.f(k + "py");
            if (l.has(k + "shadow.sprite")) {
                nd.shadow = res.bitmap(dir + l.s(k + "shadow.sprite"));
                nd.spx = l.f(k + "shadow.px");
                nd.spy = l.f(k + "shadow.py");
                nd.dx = l.f(k + "shadow.dx");
                nd.dy = l.f(k + "shadow.dy");
            }
            needles[i] = nd;
        }
        int nf = l.i("fronts");
        fronts = new Bitmap[nf];
        fx = new float[nf];
        fy = new float[nf];
        for (int i = 0; i < nf; i++) {
            fronts[i] = res.bitmap(dir + l.s("front." + i + ".sprite"));
            fx[i] = l.f("front." + i + ".x");
            fy[i] = l.f("front." + i + ".y");
        }
    }

    @Override
    public boolean animates() {
        return true;
    }

    @Override
    public void draw(Canvas c, Motion m) {
        if (bg != null) c.drawBitmap(bg, 0f, 0f, paint);
        for (Needle n : needles) {
            float v = n.role >= 0 && m != null ? m.value(n.role) : n.rest;
            float range = n.max - n.min;
            float t;
            if (Math.abs(n.sweep) >= 359f) {
                t = Motion.mod(v - n.min, range) / range; // stopwatch hands wrap around
            } else {
                // Let the needle rest slightly past either stop pin, as real ones do.
                t = Math.max(-0.015f, Math.min(1.015f, (v - n.min) / range));
            }
            n.angle = n.a0 + t * n.sweep;
        }
        for (Needle n : needles) {
            if (n.shadow == null) continue;
            c.save();
            c.translate(n.x + n.dx, n.y + n.dy);
            c.rotate(n.angle);
            c.drawBitmap(n.shadow, -n.spx, -n.spy, paint);
            c.restore();
        }
        for (Needle n : needles) {
            if (n.sprite == null) continue;
            c.save();
            c.translate(n.x, n.y);
            c.rotate(n.angle);
            c.drawBitmap(n.sprite, -n.px, -n.py, paint);
            c.restore();
        }
        for (int i = 0; i < fronts.length; i++) {
            if (fronts[i] != null) c.drawBitmap(fronts[i], fx[i], fy[i], paint);
        }
    }
}
