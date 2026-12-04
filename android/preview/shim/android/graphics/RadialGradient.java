package android.graphics;

import java.awt.MultipleGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.geom.Point2D;

public class RadialGradient extends Shader {
    private final float cx, cy, r;
    private final int[] colors;
    private final float[] stops;
    private final TileMode tile;

    public RadialGradient(float cx, float cy, float r, int[] colors, float[] stops, TileMode tile) {
        this.cx = cx;
        this.cy = cy;
        this.r = r;
        this.colors = colors.clone();
        this.stops = stops == null ? null : stops.clone();
        this.tile = tile;
    }

    public RadialGradient(float cx, float cy, float r, int c0, int c1, TileMode tile) {
        this(cx, cy, r, new int[]{c0, c1}, null, tile);
    }

    @Override
    java.awt.Paint awt() {
        return new RadialGradientPaint(new Point2D.Float(cx, cy), Math.max(0.01f, r), new Point2D.Float(cx, cy),
                stops(colors, stops), awtColors(colors), cycle(tile), MultipleGradientPaint.ColorSpaceType.SRGB, local);
    }
}
