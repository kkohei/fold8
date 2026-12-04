package android.graphics;

import java.awt.TexturePaint;
import java.awt.geom.Rectangle2D;

/** Repeat tiling with scale + translate local matrices (all the drawing code needs). */
public class BitmapShader extends Shader {
    private final Bitmap bitmap;

    public BitmapShader(Bitmap bitmap, TileMode x, TileMode y) {
        this.bitmap = bitmap;
    }

    @Override
    java.awt.Paint awt() {
        double sx = local.getScaleX(), sy = local.getScaleY();
        return new TexturePaint(bitmap.img, new Rectangle2D.Double(local.getTranslateX(), local.getTranslateY(),
                bitmap.getWidth() * sx, bitmap.getHeight() * sy));
    }
}
