package android.graphics;

import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

public class Path {
    public enum Direction { CW, CCW }

    public enum FillType { WINDING, EVEN_ODD, INVERSE_WINDING, INVERSE_EVEN_ODD }

    public final Path2D.Float p = new Path2D.Float(Path2D.WIND_NON_ZERO);

    public void reset() {
        p.reset();
    }

    public void setFillType(FillType ft) {
        p.setWindingRule(ft == FillType.EVEN_ODD ? Path2D.WIND_EVEN_ODD : Path2D.WIND_NON_ZERO);
    }

    public void moveTo(float x, float y) {
        p.moveTo(x, y);
    }

    public void lineTo(float x, float y) {
        p.lineTo(x, y);
    }

    public void quadTo(float x1, float y1, float x2, float y2) {
        p.quadTo(x1, y1, x2, y2);
    }

    public void close() {
        p.closePath();
    }

    public void addRect(RectF r, Direction d) {
        p.append(new Rectangle2D.Float(r.left, r.top, r.width(), r.height()), false);
    }

    public void addRoundRect(RectF r, float rx, float ry, Direction d) {
        p.append(new RoundRectangle2D.Float(r.left, r.top, r.width(), r.height(), rx * 2, ry * 2), false);
    }

    public void addCircle(float cx, float cy, float r, Direction d) {
        p.append(new Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2), false);
    }
}
