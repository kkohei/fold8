package android.graphics;

import java.awt.geom.AffineTransform;

public class Matrix {
    public AffineTransform t = new AffineTransform();

    public void reset() {
        t = new AffineTransform();
    }

    public void set(Matrix m) {
        t = new AffineTransform(m.t);
    }

    public void setScale(float sx, float sy) {
        t = AffineTransform.getScaleInstance(sx, sy);
    }

    public void setTranslate(float dx, float dy) {
        t = AffineTransform.getTranslateInstance(dx, dy);
    }

    public void setRotate(float deg) {
        t = AffineTransform.getRotateInstance(Math.toRadians(deg));
    }

    public boolean postTranslate(float dx, float dy) {
        return post(AffineTransform.getTranslateInstance(dx, dy));
    }

    public boolean postScale(float sx, float sy) {
        return post(AffineTransform.getScaleInstance(sx, sy));
    }

    public boolean postRotate(float deg) {
        return post(AffineTransform.getRotateInstance(Math.toRadians(deg)));
    }

    public boolean preTranslate(float dx, float dy) {
        t.translate(dx, dy);
        return true;
    }

    private boolean post(AffineTransform a) {
        a.concatenate(t);
        t = a;
        return true;
    }
}
