package app.ducktail73.gfx;

import android.graphics.Bitmap;
import android.graphics.Canvas;

/** Rear quarter with the five-spoke wheel: the spoke layer turns, reflections slide over the paint. */
final class FuchsScene extends Scene {
    private final Bitmap spin, top;
    private final float wx, wy, spx, spy, tx, ty, ax, ay, ar;
    private final boolean dark;

    FuchsScene(Res res, String dir, SceneLayout l, String variant) {
        super(l.i("width"), l.i("height"));
        bg = res.bitmap(dir + l.s("bg"));
        spin = res.bitmap(dir + l.s("spin.sprite"));
        top = res.bitmap(dir + l.s("top.sprite"));
        wx = l.f("wheel.x");
        wy = l.f("wheel.y");
        spx = l.f("spin.px");
        spy = l.f("spin.py");
        tx = l.f("top.x");
        ty = l.f("top.y");
        ax = l.f("arch.x");
        ay = l.f("arch.y");
        ar = l.f("arch.r");
        dark = variant != null && variant.startsWith("schwarz");
    }

    @Override
    public boolean animates() {
        return true;
    }

    @Override
    public void draw(Canvas c, Motion m) {
        if (bg != null) c.drawBitmap(bg, 0f, 0f, paint);
        if (spin != null) {
            c.save();
            c.translate(wx, wy);
            if (m != null) c.rotate(m.wheelAngle());
            c.drawBitmap(spin, -spx, -spy, paint);
            c.restore();
        }
        if (top != null) c.drawBitmap(top, tx, ty, paint);
        if (m != null) drawReflections(c, m, dark, ax, ay, ar);
    }
}
