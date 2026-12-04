package android.graphics;

import java.awt.geom.AffineTransform;

public abstract class Shader {
    public enum TileMode { CLAMP, REPEAT, MIRROR }

    AffineTransform local = new AffineTransform();

    public void setLocalMatrix(Matrix m) {
        local = m == null ? new AffineTransform() : new AffineTransform(m.t);
    }

    abstract java.awt.Paint awt();

    static java.awt.MultipleGradientPaint.CycleMethod cycle(TileMode t) {
        switch (t) {
            case REPEAT: return java.awt.MultipleGradientPaint.CycleMethod.REPEAT;
            case MIRROR: return java.awt.MultipleGradientPaint.CycleMethod.REFLECT;
            default: return java.awt.MultipleGradientPaint.CycleMethod.NO_CYCLE;
        }
    }

    /** AWT gradients need strictly increasing stops in [0, 1]. */
    static float[] stops(int[] colors, float[] positions) {
        int n = colors.length;
        float[] f = new float[n];
        for (int i = 0; i < n; i++) f[i] = positions == null ? (n == 1 ? 0f : i / (float) (n - 1)) : positions[i];
        for (int i = 0; i < n; i++) {
            f[i] = Math.max(0f, Math.min(1f, f[i]));
            if (i > 0 && f[i] <= f[i - 1]) f[i] = Math.min(1f, f[i - 1] + 1e-4f);
        }
        for (int i = n - 2; i >= 0; i--) if (f[i] >= f[i + 1]) f[i] = f[i + 1] - 1e-4f;
        return f;
    }

    static java.awt.Color[] awtColors(int[] colors) {
        java.awt.Color[] c = new java.awt.Color[colors.length];
        for (int i = 0; i < colors.length; i++) c[i] = Color.awt(colors[i]);
        return c;
    }
}
