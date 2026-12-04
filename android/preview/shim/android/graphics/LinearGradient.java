package android.graphics;

import java.awt.LinearGradientPaint;
import java.awt.MultipleGradientPaint;
import java.awt.geom.Point2D;

public class LinearGradient extends Shader {
    private final float x0, y0, x1, y1;
    private final int[] colors;
    private final float[] positions;
    private final TileMode tile;

    public LinearGradient(float x0, float y0, float x1, float y1, int[] colors, float[] positions, TileMode tile) {
        this.x0 = x0;
        this.y0 = y0;
        this.x1 = x1;
        this.y1 = y1;
        this.colors = colors.clone();
        this.positions = positions == null ? null : positions.clone();
        this.tile = tile;
    }

    public LinearGradient(float x0, float y0, float x1, float y1, int c0, int c1, TileMode tile) {
        this(x0, y0, x1, y1, new int[]{c0, c1}, null, tile);
    }

    @Override
    java.awt.Paint awt() {
        float ex = x1, ey = y1;
        if (ex == x0 && ey == y0) ey += 0.01f;
        return new LinearGradientPaint(new Point2D.Float(x0, y0), new Point2D.Float(ex, ey), stops(colors, positions),
                awtColors(colors), cycle(tile), MultipleGradientPaint.ColorSpaceType.SRGB, local);
    }
}
