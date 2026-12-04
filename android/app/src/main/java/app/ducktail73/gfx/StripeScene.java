package app.ducktail73.gfx;

import android.graphics.Canvas;

/** Side-script livery: static panel, reflections slide over it while driving. */
final class StripeScene extends Scene {
    private final boolean dark;

    StripeScene(Res res, String dir, SceneLayout l, String variant) {
        super(l.i("width"), l.i("height"));
        bg = res.bitmap(dir + l.s("bg"));
        dark = variant != null && variant.startsWith("schwarz");
    }

    @Override
    public boolean animates() {
        return true;
    }

    @Override
    public void draw(Canvas c, Motion m) {
        if (bg != null) c.drawBitmap(bg, 0f, 0f, paint);
        if (m != null) drawReflections(c, m, dark, 0f, 0f, 0f);
    }
}
